package ru.galacticube.content.vehicle;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.content.GCItems;

import java.util.UUID;

/**
 * Towable storage cart for {@link PlanetaryRoverEntity}.
 * <ul>
 *   <li>Sneak-interact → 27-slot inventory</li>
 *   <li>Empty-hand interact → hitch / unhitch</li>
 *   <li>Auto-hitches when parked near the rover's rear hitch point</li>
 * </ul>
 */
public class RoverCargoTrailerEntity extends Entity implements Inventory {
	/** Match rover visual weight (slightly smaller flatbed). */
	public static final float MODEL_SCALE = 1.35f;

	/** Distance behind rover center where the trailer should sit. */
	public static final double FOLLOW_DIST = 2.75;
	/** How close to the hitch point to auto-couple. */
	private static final double AUTO_HITCH_DIST = 2.8;
	/** Manual hitch search radius. */
	private static final double HITCH_RANGE = 12.0;
	/** Break hitch if somehow separated farther than this. */
	private static final double MAX_TOW_DIST = 16.0;

	private static final TrackedData<Integer> HITCH_ENTITY_ID =
			DataTracker.registerData(RoverCargoTrailerEntity.class, TrackedDataHandlerRegistry.INTEGER);

	private final DefaultedList<ItemStack> items = DefaultedList.ofSize(27, ItemStack.EMPTY);
	@Nullable
	private UUID hitchUuid;
	private int autoHitchCooldown;
	private float wheelAngle;
	private float prevWheelAngle;

	public RoverCargoTrailerEntity(EntityType<? extends RoverCargoTrailerEntity> type, World world) {
		super(type, world);
		this.intersectionChecked = true;
	}

	@Override
	protected void initDataTracker() {
		this.dataTracker.startTracking(HITCH_ENTITY_ID, 0);
	}

	public boolean isHitched() {
		return this.dataTracker.get(HITCH_ENTITY_ID) > 0;
	}

	/** Client/server: rover currently towing this trailer, if loaded. */
	@Nullable
	public PlanetaryRoverEntity getHitchedRover() {
		int id = this.dataTracker.get(HITCH_ENTITY_ID);
		if (id <= 0) return null;
		Entity e = this.getWorld().getEntityById(id);
		return e instanceof PlanetaryRoverEntity rover && rover.isAlive() ? rover : null;
	}

	/** World position of the tow hitch behind a rover (tick / logic). */
	public static Vec3d hitchPoint(PlanetaryRoverEntity rover) {
		return hitchPoint(rover, 1.0f);
	}

	/** Hitch point using the rover's render-lerped pose (smooth every frame). */
	public static Vec3d hitchPoint(PlanetaryRoverEntity rover, float tickDelta) {
		Vec3d pos = rover.getLerpedPos(tickDelta);
		float yaw = MathHelper.lerpAngleDegrees(tickDelta, rover.prevYaw, rover.getYaw());
		float yawRad = yaw * MathHelper.RADIANS_PER_DEGREE;
		return pos.add(
				MathHelper.sin(yawRad) * FOLLOW_DIST,
				0.0,
				-MathHelper.cos(yawRad) * FOLLOW_DIST
		);
	}

	/** Rigidly attach to the hitch point (no spring stepping — that looked frame-by-frame). */
	private void followHitch(PlanetaryRoverEntity rover) {
		Vec3d target = hitchPoint(rover);
		double dist = this.getPos().distanceTo(target);
		if (dist > MAX_TOW_DIST) {
			setHitch(null);
			autoHitchCooldown = 40;
			idlePhysics();
			return;
		}
		this.noClip = true;
		this.setVelocity(Vec3d.ZERO);
		this.setPosition(target.x, target.y, target.z);
		this.setYaw(rover.getYaw());
		this.setPitch(0.0f);
		// Keep prev* in sync so unhitched lerp doesn't jump after detach
		this.prevX = target.x;
		this.prevY = target.y;
		this.prevZ = target.z;
		this.prevYaw = rover.getYaw();
	}

	private void setHitch(@Nullable PlanetaryRoverEntity rover) {
		if (rover == null) {
			hitchUuid = null;
			this.dataTracker.set(HITCH_ENTITY_ID, 0);
			this.noClip = false;
		} else {
			hitchUuid = rover.getUuid();
			this.dataTracker.set(HITCH_ENTITY_ID, rover.getId());
			this.noClip = true;
		}
	}

	@Nullable
	private PlanetaryRoverEntity findHitchServer() {
		if (hitchUuid == null || this.getWorld().isClient) return null;
		Entity e = ((ServerWorld) this.getWorld()).getEntity(hitchUuid);
		return e instanceof PlanetaryRoverEntity rover && rover.isAlive() ? rover : null;
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		Inventories.readNbt(nbt, items);
		if (nbt.containsUuid("Hitch")) hitchUuid = nbt.getUuid("Hitch");
		else hitchUuid = null;
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		Inventories.writeNbt(nbt, items);
		if (hitchUuid != null) nbt.putUuid("Hitch", hitchUuid);
	}

	public float getWheelAngle(float tickDelta) {
		return MathHelper.lerp(tickDelta, prevWheelAngle, wheelAngle);
	}

	@Override
	public void tick() {
		super.tick();
		prevWheelAngle = wheelAngle;

		if (this.getWorld().isClient) {
			PlanetaryRoverEntity rover = getHitchedRover();
			this.noClip = rover != null;
			if (rover != null) {
				// Client-side kinematic follow — matches rover every tick, no packet stutter.
				double dx = rover.getX() - rover.prevX;
				double dz = rover.getZ() - rover.prevZ;
				wheelAngle += (float) (Math.sqrt(dx * dx + dz * dz) * 2.2);
				followHitch(rover);
			}
			return;
		}

		if (autoHitchCooldown > 0) autoHitchCooldown--;

		PlanetaryRoverEntity rover = findHitchServer();
		if (rover == null && hitchUuid != null) {
			Entity byId = this.getWorld().getEntityById(this.dataTracker.get(HITCH_ENTITY_ID));
			if (byId instanceof PlanetaryRoverEntity still && still.isAlive()) {
				rover = still;
				hitchUuid = still.getUuid();
			}
		}

		if (rover == null) {
			if (hitchUuid != null) {
				setHitch(null);
			}
			idlePhysics();
			tryAutoHitch();
			return;
		}

		if (this.dataTracker.get(HITCH_ENTITY_ID) != rover.getId()) {
			this.dataTracker.set(HITCH_ENTITY_ID, rover.getId());
		}

		double dx = rover.getX() - rover.prevX;
		double dz = rover.getZ() - rover.prevZ;
		wheelAngle += (float) (Math.sqrt(dx * dx + dz * dz) * 2.2);
		followHitch(rover);
	}

	private void idlePhysics() {
		this.noClip = false;
		Vec3d v = this.getVelocity().multiply(0.86, 1.0, 0.86);
		if (!this.isOnGround()) v = v.add(0, -0.08, 0);
		else if (v.y < 0) v = new Vec3d(v.x, 0, v.z);
		this.setVelocity(v);
		this.move(MovementType.SELF, this.getVelocity());
	}

	/** Couple automatically when sitting on the hitch point behind a rover. */
	private void tryAutoHitch() {
		if (autoHitchCooldown > 0 || hitchUuid != null) return;

		PlanetaryRoverEntity best = null;
		double bestDist = AUTO_HITCH_DIST;
		for (PlanetaryRoverEntity r : this.getWorld().getEntitiesByClass(
				PlanetaryRoverEntity.class, this.getBoundingBox().expand(HITCH_RANGE), Entity::isAlive)) {
			if (isRoverAlreadyTowing(r)) continue;
			Vec3d hitch = hitchPoint(r);
			double d = this.getPos().distanceTo(hitch);
			if (d < bestDist) {
				bestDist = d;
				best = r;
			}
		}
		if (best != null) {
			setHitch(best);
		}
	}

	private boolean isRoverAlreadyTowing(PlanetaryRoverEntity rover) {
		for (RoverCargoTrailerEntity t : this.getWorld().getEntitiesByClass(
				RoverCargoTrailerEntity.class, rover.getBoundingBox().expand(HITCH_RANGE + 2.0), Entity::isAlive)) {
			if (t != this && rover.getUuid().equals(t.hitchUuid)) return true;
		}
		return false;
	}

	@Override
	public ActionResult interact(PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);

		// Sneak → inventory (works hitched or not).
		if (player.isSneaking()) {
			if (!this.getWorld().isClient) {
				player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
						(syncId, inv, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, inv, this),
						Text.translatable("entity.galacticube.rover_cargo_trailer")));
			}
			return ActionResult.success(this.getWorld().isClient);
		}

		// Empty hand → hitch / unhitch (any hand empty is enough).
		if (stack.isEmpty()) {
			if (!this.getWorld().isClient) {
				if (hitchUuid != null || isHitched()) {
					setHitch(null);
					autoHitchCooldown = 30;
					player.sendMessage(Text.translatable("message.galacticube.trailer_unhitched"), true);
				} else {
					PlanetaryRoverEntity nearest = findNearestHitchableRover();
					if (nearest != null) {
						setHitch(nearest);
						// Pull onto the hitch immediately so it doesn't feel "half stuck".
						Vec3d hp = hitchPoint(nearest);
						this.refreshPositionAndAngles(hp.x, hp.y, hp.z, nearest.getYaw(), 0.0f);
						player.sendMessage(Text.translatable("message.galacticube.trailer_hitched"), true);
					} else {
						player.sendMessage(Text.translatable("message.galacticube.trailer_no_rover"), true);
					}
				}
			}
			return ActionResult.success(this.getWorld().isClient);
		}

		return ActionResult.PASS;
	}

	@Nullable
	private PlanetaryRoverEntity findNearestHitchableRover() {
		PlanetaryRoverEntity nearest = null;
		double best = HITCH_RANGE * HITCH_RANGE;
		for (PlanetaryRoverEntity r : this.getWorld().getEntitiesByClass(
				PlanetaryRoverEntity.class, this.getBoundingBox().expand(HITCH_RANGE), Entity::isAlive)) {
			if (isRoverAlreadyTowing(r)) continue;
			double d = r.squaredDistanceTo(this);
			if (d < best) {
				best = d;
				nearest = r;
			}
		}
		return nearest;
	}

	@Override
	public void pushAwayFrom(Entity entity) {
		if (isHitched() && entity instanceof PlanetaryRoverEntity) return;
		if (entity instanceof RoverCargoTrailerEntity) return;
		super.pushAwayFrom(entity);
	}

	@Override
	public boolean isPushable() {
		return !isHitched();
	}

	@Override
	public boolean damage(net.minecraft.entity.damage.DamageSource source, float amount) {
		if (this.isInvulnerableTo(source)) return false;
		if (!this.getWorld().isClient && !this.isRemoved()) {
			setHitch(null);
			for (int i = 0; i < this.size(); i++) {
				ItemStack s = this.getStack(i);
				if (!s.isEmpty()) {
					this.dropStack(s);
					this.setStack(i, ItemStack.EMPTY);
				}
			}
			this.dropStack(new ItemStack(GCItems.ROVER_CARGO_TRAILER));
			this.discard();
			return true;
		}
		return false;
	}

	@Override
	public boolean canHit() {
		return !this.isRemoved();
	}

	@Override
	public boolean isCollidable() {
		return !isHitched();
	}

	@Override
	public int size() {
		return items.size();
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack s : items) if (!s.isEmpty()) return false;
		return true;
	}

	@Override
	public ItemStack getStack(int slot) {
		return items.get(slot);
	}

	@Override
	public ItemStack removeStack(int slot, int amount) {
		return Inventories.splitStack(items, slot, amount);
	}

	@Override
	public ItemStack removeStack(int slot) {
		return Inventories.removeStack(items, slot);
	}

	@Override
	public void setStack(int slot, ItemStack stack) {
		items.set(slot, stack);
	}

	@Override
	public void markDirty() {}

	@Override
	public boolean canPlayerUse(PlayerEntity player) {
		return player.squaredDistanceTo(this) < 64.0;
	}

	@Override
	public void clear() {
		items.clear();
	}
}

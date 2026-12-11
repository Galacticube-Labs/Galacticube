package ru.galacticube.content.vehicle;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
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
 * Sneak-interact opens 27 slots. Empty-hand interact near a rover hitch/unhitch.
 */
public class RoverCargoTrailerEntity extends Entity implements Inventory {
	public static final float MODEL_SCALE = 1.2f;
	private static final double HITCH_RANGE = 8.0;
	private static final double FOLLOW_DIST = 3.2;

	private final DefaultedList<ItemStack> items = DefaultedList.ofSize(27, ItemStack.EMPTY);
	@Nullable
	private UUID hitchUuid;

	public RoverCargoTrailerEntity(EntityType<? extends RoverCargoTrailerEntity> type, World world) {
		super(type, world);
		this.intersectionChecked = true;
	}

	@Override
	protected void initDataTracker() {}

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

	@Nullable
	private PlanetaryRoverEntity findHitch() {
		if (hitchUuid == null || this.getWorld().isClient) return null;
		Entity e = ((net.minecraft.server.world.ServerWorld) this.getWorld()).getEntity(hitchUuid);
		return e instanceof PlanetaryRoverEntity rover && rover.isAlive() ? rover : null;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.getWorld().isClient) return;

		PlanetaryRoverEntity rover = findHitch();
		if (rover == null) {
			hitchUuid = null;
			Vec3d v = this.getVelocity().multiply(0.9, 1.0, 0.9);
			if (!this.isOnGround()) v = v.add(0, -0.08, 0);
			this.setVelocity(v);
			this.move(MovementType.SELF, this.getVelocity());
			return;
		}

		Vec3d target = rover.getPos().add(
				MathHelper.sin(rover.getYaw() * MathHelper.RADIANS_PER_DEGREE) * FOLLOW_DIST,
				0.0,
				-MathHelper.cos(rover.getYaw() * MathHelper.RADIANS_PER_DEGREE) * FOLLOW_DIST
		);
		Vec3d delta = target.subtract(this.getPos());
		double dist = delta.horizontalLength();
		if (dist > 0.15) {
			Vec3d step = delta.multiply(Math.min(0.35, dist) / Math.max(dist, 0.001));
			this.setVelocity(step.x, this.isOnGround() ? 0.0 : this.getVelocity().y - 0.08, step.z);
			this.setYaw(rover.getYaw());
		} else {
			this.setVelocity(0, this.isOnGround() ? 0 : this.getVelocity().y - 0.08, 0);
		}
		this.move(MovementType.SELF, this.getVelocity());
	}

	@Override
	public ActionResult interact(PlayerEntity player, Hand hand) {
		if (player.isSneaking()) {
			if (!this.getWorld().isClient) {
				player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
						(syncId, inv, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, inv, this),
						Text.translatable("entity.galacticube.rover_cargo_trailer")));
			}
			return ActionResult.success(this.getWorld().isClient);
		}

		ItemStack stack = player.getStackInHand(hand);
		if (stack.isEmpty() && !this.getWorld().isClient) {
			if (hitchUuid != null) {
				hitchUuid = null;
				player.sendMessage(Text.translatable("message.galacticube.trailer_unhitched"), true);
			} else {
				PlanetaryRoverEntity nearest = null;
				double best = HITCH_RANGE * HITCH_RANGE;
				for (PlanetaryRoverEntity r : this.getWorld().getEntitiesByClass(
						PlanetaryRoverEntity.class, this.getBoundingBox().expand(HITCH_RANGE), Entity::isAlive)) {
					double d = r.squaredDistanceTo(this);
					if (d < best) {
						best = d;
						nearest = r;
					}
				}
				if (nearest != null) {
					hitchUuid = nearest.getUuid();
					player.sendMessage(Text.translatable("message.galacticube.trailer_hitched"), true);
				} else {
					player.sendMessage(Text.translatable("message.galacticube.trailer_no_rover"), true);
				}
			}
			return ActionResult.CONSUME;
		}

		if (player.isSneaking() && stack.isEmpty() && this.getPassengerList().isEmpty()) {
			// pick up handled below via damage / empty
		}
		return ActionResult.PASS;
	}

	@Override
	public boolean damage(net.minecraft.entity.damage.DamageSource source, float amount) {
		if (this.isInvulnerableTo(source)) return false;
		if (!this.getWorld().isClient && !this.isRemoved()) {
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
		return true;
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

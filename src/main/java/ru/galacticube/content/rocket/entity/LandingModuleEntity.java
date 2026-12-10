package ru.galacticube.content.rocket.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.rocket.LunarRocketBlock;
import ru.galacticube.content.rocket.LunarRocketLaunchNetworking;
import ru.galacticube.content.rocket.PlanetArrival;
import ru.galacticube.content.rocket.ServerPause;

import java.util.UUID;

/**
 * Piloted landing capsule: smooth scripted descent (both sides compute Y from
 * synced ticks so the client does not stair-step / bounce between packets).
 */
public class LandingModuleEntity extends Entity {
	private static final int DEFAULT_DESCENT_TICKS = 20 * 14;

	private static final TrackedData<Integer> DESCENT_TICKS_LEFT =
			DataTracker.registerData(LandingModuleEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Integer> DESCENT_TOTAL =
			DataTracker.registerData(LandingModuleEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Integer> LAND_X =
			DataTracker.registerData(LandingModuleEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Integer> LAND_Z =
			DataTracker.registerData(LandingModuleEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Float> START_Y =
			DataTracker.registerData(LandingModuleEntity.class, TrackedDataHandlerRegistry.FLOAT);
	private static final TrackedData<Float> GROUND_Y =
			DataTracker.registerData(LandingModuleEntity.class, TrackedDataHandlerRegistry.FLOAT);

	private BlockState rocketState = GCBlocks.LUNAR_ROCKET.getDefaultState();
	private UUID pilotId;
	private boolean finished;
	private int remountCooldown;

	public LandingModuleEntity(EntityType<? extends LandingModuleEntity> type, World world) {
		super(type, world);
		this.noClip = true;
		this.setNoGravity(true);
		this.setInvulnerable(true);
		this.intersectionChecked = true;
	}

	public static LandingModuleEntity startFor(
			ServerPlayerEntity player,
			ServerWorld world,
			BlockState rocketState,
			int landX,
			int groundY,
			int landZ
	) {
		LandingModuleEntity module = new LandingModuleEntity(
				ru.galacticube.content.GCEntities.LANDING_MODULE, world);

		// Soft ticket for the descent corridor; pad neighborhood was already sync-loaded in PlanetArrival
		PlanetArrival.softLoadLanding(world, landX, landZ, 3);

		double orbitY = MathHelper.clamp(groundY + 72.0, groundY + 48, world.getTopY() - 4);
		module.rocketState = rocketState;
		module.pilotId = player.getUuid();
		module.remountCooldown = 40; // don't fight pause/dismount right after spawn
		module.dataTracker.set(LAND_X, landX);
		module.dataTracker.set(LAND_Z, landZ);
		module.dataTracker.set(START_Y, (float) orbitY);
		module.dataTracker.set(GROUND_Y, (float) groundY);
		module.setDescent(DEFAULT_DESCENT_TICKS, DEFAULT_DESCENT_TICKS);

		module.refreshPositionAndAngles(landX + 0.5, orbitY, landZ + 0.5, player.getYaw(), 0.0f);
		world.spawnEntity(module);

		PlanetArrival.clearPlayerMotion(player);
		// Clear any leftover ascent overlay so pause / sky don't fight the lander
		LunarRocketLaunchNetworking.sendFlightSync(player, BlockPos.ORIGIN, 0);

		player.setNoGravity(true);
		player.setVelocity(Vec3d.ZERO);
		player.startRiding(module, true);
		player.sendMessage(Text.translatable("message.galacticube.arrival.descent"), false);
		world.playSound(null, module.getBlockPos(), SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH,
				SoundCategory.PLAYERS, 0.55f, 0.55f);
		return module;
	}

	private void setDescent(int left, int total) {
		this.dataTracker.set(DESCENT_TICKS_LEFT, left);
		this.dataTracker.set(DESCENT_TOTAL, total);
	}

	public int getTicksLeft() {
		return this.dataTracker.get(DESCENT_TICKS_LEFT);
	}

	public int getTotalTicks() {
		return Math.max(1, this.dataTracker.get(DESCENT_TOTAL));
	}

	private int landX() {
		return this.dataTracker.get(LAND_X);
	}

	private int landZ() {
		return this.dataTracker.get(LAND_Z);
	}

	private float startY() {
		return this.dataTracker.get(START_Y);
	}

	private float groundY() {
		return this.dataTracker.get(GROUND_Y);
	}

	/** 0 at orbit, 1 at touchdown — smooth with tickDelta. */
	public float getDescentProgress(float tickDelta) {
		int left = getTicksLeft();
		int total = getTotalTicks();
		float t = 1.0f - ((left - tickDelta) / (float) total);
		return MathHelper.clamp(t, 0.0f, 1.0f);
	}

	private double computeY(float tickDelta) {
		float progress = getDescentProgress(tickDelta);
		float eased = progress * progress;
		return MathHelper.lerp(eased, startY(), groundY() + 0.05f);
	}

	@Override
	protected void initDataTracker() {
		this.dataTracker.startTracking(DESCENT_TICKS_LEFT, DEFAULT_DESCENT_TICKS);
		this.dataTracker.startTracking(DESCENT_TOTAL, DEFAULT_DESCENT_TICKS);
		this.dataTracker.startTracking(LAND_X, 0);
		this.dataTracker.startTracking(LAND_Z, 0);
		this.dataTracker.startTracking(START_Y, 100.0f);
		this.dataTracker.startTracking(GROUND_Y, 64.0f);
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		finished = nbt.getBoolean("Finished");
		if (nbt.containsUuid("Pilot")) pilotId = nbt.getUuid("Pilot");
		if (nbt.contains("RocketBlock")) {
			Identifier id = Identifier.tryParse(nbt.getString("RocketBlock"));
			if (id != null && Registries.BLOCK.containsId(id)) {
				rocketState = Registries.BLOCK.get(id).getDefaultState();
			}
		}
		this.dataTracker.set(LAND_X, nbt.getInt("LandX"));
		this.dataTracker.set(LAND_Z, nbt.getInt("LandZ"));
		this.dataTracker.set(START_Y, nbt.getFloat("StartY"));
		this.dataTracker.set(GROUND_Y, (float) nbt.getInt("GroundY"));
		if (nbt.contains("StartY", 6)) {
			this.dataTracker.set(START_Y, nbt.getFloat("StartY"));
		} else if (nbt.contains("StartY")) {
			this.dataTracker.set(START_Y, (float) nbt.getDouble("StartY"));
		}
		setDescent(nbt.getInt("TicksLeft"), Math.max(1, nbt.getInt("TicksTotal")));
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		nbt.putBoolean("Finished", finished);
		if (pilotId != null) nbt.putUuid("Pilot", pilotId);
		nbt.putString("RocketBlock", Registries.BLOCK.getId(rocketState.getBlock()).toString());
		nbt.putInt("LandX", landX());
		nbt.putInt("LandZ", landZ());
		nbt.putFloat("StartY", startY());
		nbt.putInt("GroundY", Math.round(groundY()));
		nbt.putInt("TicksLeft", getTicksLeft());
		nbt.putInt("TicksTotal", getTotalTicks());
	}

	@Override
	public void tick() {
		// Keep noClip / noGravity every tick (reload / sync can clear them)
		this.noClip = true;
		this.setNoGravity(true);

		super.tick();

		if (finished) {
			this.setVelocity(Vec3d.ZERO);
			return;
		}

		// Client only receives position/velocity from server — do NOT recompute Y here
		// (that fought packet sync and caused up/down rubber-banding).
		if (this.getWorld().isClient) {
			return;
		}

		if (remountCooldown > 0) remountCooldown--;
		var server = this.getWorld().getServer();
		// startRiding during ESC/pause freezes singleplayer (client↔integrated deadlock).
		if (ServerPause.isPaused(server)) {
			applyDescentPose();
			return;
		}
		trySoftRemount(server);

		int left = getTicksLeft() - 1;

		// Late-loaded terrain: if the real surface is higher than our cached pad, retarget
		if (left > 0 && left % 20 == 0) {
			int surface = this.getWorld().getTopY(
					net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, landX(), landZ());
			float cached = groundY();
			if (surface > cached + 1.5f && surface < this.getWorld().getTopY() - 8) {
				this.dataTracker.set(GROUND_Y, (float) surface);
			}
		}

		if (left <= 0) {
			setDescent(0, getTotalTicks());
			applyDescentPose();
			finishLanding();
			return;
		}
		setDescent(left, getTotalTicks());
		applyDescentPose();
	}

	private void trySoftRemount(net.minecraft.server.MinecraftServer server) {
		if (pilotId == null || !this.getPassengerList().isEmpty() || remountCooldown > 0 || server == null) {
			return;
		}
		ServerPlayerEntity pilot = server.getPlayerManager().getPlayer(pilotId);
		if (pilot == null
				|| pilot.getWorld() != this.getWorld()
				|| pilot.isSneaking()
				|| pilot.isSpectator()
				|| pilot.currentScreenHandler != pilot.playerScreenHandler) {
			return;
		}
		pilot.setNoGravity(true);
		pilot.setVelocity(Vec3d.ZERO);
		// Defer off this tick so GameMenuScreen can finish opening without a ride-sync race.
		remountCooldown = 10;
		final LandingModuleEntity self = this;
		server.execute(() -> {
			if (self.isRemoved() || self.finished || ServerPause.isPaused(server)) return;
			if (!self.getPassengerList().isEmpty()) return;
			ServerPlayerEntity p = server.getPlayerManager().getPlayer(pilotId);
			if (p == null || p.getWorld() != self.getWorld()) return;
			if (p.isSneaking() || p.isSpectator()) return;
			if (p.currentScreenHandler != p.playerScreenHandler) return;
			p.setNoGravity(true);
			p.setVelocity(Vec3d.ZERO);
			p.startRiding(self, true);
		});
	}

	@Override
	protected void removePassenger(Entity passenger) {
		super.removePassenger(passenger);
		// Cooldown before remount — never startRiding on the same tick as ESC/dismount.
		if (!finished && pilotId != null && passenger.getUuid().equals(pilotId)) {
			remountCooldown = Math.max(remountCooldown, 15);
		}
	}

	/** Snap entity to the scripted descent curve; set Y-velocity so clients interpolate smoothly. */
	private void applyDescentPose() {
		double x = landX() + 0.5;
		double y = computeY(0.0f);
		double z = landZ() + 0.5;
		double dy = y - this.getY();
		this.setPosition(x, y, z);
		// Client extrapolates with this between tracking packets (rate=1) — no stair-step / bounce
		this.setVelocity(0.0, dy, 0.0);
		this.velocityModified = true;
		this.fallDistance = 0;
	}

	private void finishLanding() {
		if (finished || !(this.getWorld() instanceof ServerWorld world)) return;
		finished = true;
		this.setVelocity(Vec3d.ZERO);

		Entity rider = this.getFirstPassenger();
		this.removeAllPassengers();

		int gx = Math.round(groundY());
		BlockPos rocketPos = placeRocket(world, landX() - 1, gx, landZ() - 1, rocketState);

		if (rider instanceof ServerPlayerEntity player) {
			PlanetArrival.clearPlayerMotion(player);
			LunarRocketLaunchNetworking.sendFlightSync(player, rocketPos, 0);
			double exitX = rocketPos.getX() + 1.0;
			double exitY = gx + 0.5;
			double exitZ = rocketPos.getZ() + 2.5;
			player.teleport(world, exitX, exitY, exitZ, player.getYaw(), player.getPitch());
			player.fallDistance = 0;
			player.sendMessage(Text.translatable("message.galacticube.arrival.touchdown"), false);
			player.sendMessage(Text.translatable("message.galacticube.arrival.rocket_ready"), false);
		}

		world.playSound(null, new BlockPos(landX(), gx, landZ()),
				SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.BLOCKS, 0.4f, 1.35f);
		this.discard();
	}

	private static BlockPos placeRocket(ServerWorld world, int x, int y, int z, BlockState rocketState) {
		BlockPos base = new BlockPos(x, y, z);
		for (int dx = 0; dx < 2; dx++) {
			for (int dy = 0; dy < 6; dy++) {
				for (int dz = 0; dz < 2; dz++) {
					BlockPos p = base.add(dx, dy, dz);
					if (!world.getBlockState(p).isAir()) {
						world.setBlockState(p, Blocks.AIR.getDefaultState(), 35);
					}
				}
			}
		}
		for (int dx = 0; dx <= 1; dx++) {
			for (int dz = 0; dz <= 1; dz++) {
				BlockPos under = base.add(dx, -1, dz);
				var st = world.getBlockState(under);
				if (st.isAir() || !st.getFluidState().isEmpty()) {
					world.setBlockState(under, Blocks.STONE.getDefaultState(), 3);
				}
			}
		}
		world.setBlockState(base, rocketState, 3);
		LunarRocketBlock.ensureHitboxEntity(world, base);
		return base;
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return this.getPassengerList().isEmpty() && passenger instanceof net.minecraft.entity.player.PlayerEntity;
	}

	@Override
	protected void updatePassengerPosition(Entity passenger, Entity.PositionUpdater positionUpdater) {
		// Kill any residual fall / jump so the cabin does not bob with the rider
		passenger.setVelocity(Vec3d.ZERO);
		passenger.fallDistance = 0;
		passenger.setNoGravity(true);
		positionUpdater.accept(passenger, this.getX(), this.getY() + 0.55, this.getZ());
	}

	@Override
	public Vec3d updatePassengerForDismount(net.minecraft.entity.LivingEntity passenger) {
		return new Vec3d(this.getX(), this.getY() + 0.5, this.getZ() + 1.5);
	}

	@Override
	public boolean shouldRender(double distance) {
		return true;
	}

	@Override
	public boolean canHit() {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean isCollidable() {
		return false;
	}

	@Override
	public boolean hasNoGravity() {
		return true;
	}
}

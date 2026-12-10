package ru.galacticube.content.rocket.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import ru.galacticube.content.rocket.PlanetArrival;
import ru.galacticube.content.rocket.ServerPause;

import java.util.UUID;

/**
 * Player parachute canopy — scripted slow descent (no Slow Falling).
 * noClip + constant fall speed avoids terrain bounce; passenger is locked to harness.
 */
public class ParachuteEntity extends Entity {
	private static final double FALL_SPEED = -0.28;
	private UUID pilotId;
	private boolean finished;
	private int remountCooldown;

	public ParachuteEntity(EntityType<? extends ParachuteEntity> type, World world) {
		super(type, world);
		this.noClip = true;
		this.setNoGravity(true);
		this.setInvulnerable(true);
	}

	public UUID getPilotId() {
		return pilotId;
	}

	public static ParachuteEntity deployFor(ServerPlayerEntity player, ServerWorld world) {
		ParachuteEntity chute = new ParachuteEntity(
				ru.galacticube.content.GCEntities.PARACHUTE, world);
		chute.pilotId = player.getUuid();
		chute.remountCooldown = 40;
		chute.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), player.getYaw(), 0.0f);
		world.spawnEntity(chute);

		PlanetArrival.clearPlayerMotion(player);
		player.setNoGravity(true);
		player.setVelocity(Vec3d.ZERO);
		player.fallDistance = 0;
		player.startRiding(chute, true);
		world.playSound(null, chute.getBlockPos(), SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
				SoundCategory.PLAYERS, 1.0f, 0.75f);
		return chute;
	}

	@Override
	protected void initDataTracker() {
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		finished = nbt.getBoolean("Finished");
		if (nbt.containsUuid("Pilot")) pilotId = nbt.getUuid("Pilot");
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		nbt.putBoolean("Finished", finished);
		if (pilotId != null) nbt.putUuid("Pilot", pilotId);
	}

	@Override
	public void tick() {
		this.noClip = true;
		this.setNoGravity(true);
		super.tick();

		if (finished) {
			this.setVelocity(Vec3d.ZERO);
			return;
		}

		// Client gets position/velocity from server — do not re-simulate (rubber-band)
		if (this.getWorld().isClient) {
			return;
		}

		if (remountCooldown > 0) remountCooldown--;
		var server = this.getWorld().getServer();
		if (ServerPause.isPaused(server)) {
			return;
		}
		if (pilotId != null && this.getPassengerList().isEmpty() && remountCooldown == 0) {
			ServerPlayerEntity pilot = server != null
					? server.getPlayerManager().getPlayer(pilotId) : null;
			if (pilot != null
					&& pilot.getWorld() == this.getWorld()
					&& !pilot.isSneaking()
					&& !pilot.isSpectator()
					&& !pilot.isOnGround()
					&& pilot.currentScreenHandler == pilot.playerScreenHandler) {
				pilot.setNoGravity(true);
				pilot.setVelocity(Vec3d.ZERO);
				remountCooldown = 10;
				final ParachuteEntity self = this;
				server.execute(() -> {
					if (self.isRemoved() || self.finished || ServerPause.isPaused(server)) return;
					if (!self.getPassengerList().isEmpty()) return;
					ServerPlayerEntity p = server.getPlayerManager().getPlayer(pilotId);
					if (p == null || p.getWorld() != self.getWorld()) return;
					if (p.isSneaking() || p.isSpectator() || p.isOnGround()) return;
					if (p.currentScreenHandler != p.playerScreenHandler) return;
					p.setNoGravity(true);
					p.setVelocity(Vec3d.ZERO);
					p.startRiding(self, true);
				});
			} else if (pilot == null || pilot.isOnGround()) {
				finishLanding();
				return;
			}
		}

		Vec3d vel = this.getVelocity();
		double vx = vel.x * 0.9;
		double vz = vel.z * 0.9;
		Entity rider = this.getFirstPassenger();
		if (rider instanceof PlayerEntity player) {
			float yaw = player.getYaw() * ((float) Math.PI / 180.0f);
			double forward = player.forwardSpeed;
			double strafe = player.sidewaysSpeed;
			if (Math.abs(forward) > 0.01 || Math.abs(strafe) > 0.01) {
				vx += (-MathHelper.sin(yaw) * forward + MathHelper.cos(yaw) * strafe) * 0.04;
				vz += (MathHelper.cos(yaw) * forward + MathHelper.sin(yaw) * strafe) * 0.04;
			}
			this.setYaw(player.getYaw());
		}

		vx = MathHelper.clamp(vx, -0.35, 0.35);
		vz = MathHelper.clamp(vz, -0.35, 0.35);
		this.setVelocity(vx, FALL_SPEED, vz);
		this.velocityModified = true;
		this.move(MovementType.SELF, this.getVelocity());
		this.fallDistance = 0;
		if (rider != null) {
			rider.fallDistance = 0;
			rider.setVelocity(Vec3d.ZERO);
		}

		if (hasTouchedGround() || this.getY() < this.getWorld().getBottomY() + 2) {
			finishLanding();
		}
	}

	/** Ray under harness — works with noClip (isOnGround is unreliable). */
	private boolean hasTouchedGround() {
		BlockPos feet = BlockPos.ofFloored(this.getX(), this.getY() - 0.15, this.getZ());
		var state = this.getWorld().getBlockState(feet);
		if (state.isAir() || !state.getFluidState().isEmpty()) {
			return false;
		}
		// Solid-ish block within 0.35 of entity Y
		double top = feet.getY() + 1.0;
		return this.getY() <= top + 0.05;
	}

	private void finishLanding() {
		if (finished || !(this.getWorld() instanceof ServerWorld)) return;
		finished = true;
		this.setVelocity(Vec3d.ZERO);
		Entity rider = this.getFirstPassenger();
		this.removeAllPassengers();
		if (rider instanceof ServerPlayerEntity player) {
			PlanetArrival.clearPlayerMotion(player);
			player.fallDistance = 0;
			double y = this.getY();
			BlockPos under = BlockPos.ofFloored(this.getX(), y - 0.2, this.getZ());
			if (!this.getWorld().getBlockState(under).isAir()) {
				y = under.getY() + 1.01;
			}
			player.teleport((ServerWorld) this.getWorld(), this.getX(), y, this.getZ(),
					player.getYaw(), player.getPitch());
		}
		this.getWorld().playSound(null, this.getBlockPos(), SoundEvents.BLOCK_WOOL_PLACE,
				SoundCategory.PLAYERS, 0.8f, 1.1f);
		this.discard();
	}

	@Override
	protected void removePassenger(Entity passenger) {
		super.removePassenger(passenger);
		if (!finished && pilotId != null && passenger.getUuid().equals(pilotId)) {
			remountCooldown = Math.max(remountCooldown, 15);
		}
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return this.getPassengerList().isEmpty() && passenger instanceof PlayerEntity;
	}

	@Override
	protected void updatePassengerPosition(Entity passenger, Entity.PositionUpdater positionUpdater) {
		passenger.setVelocity(Vec3d.ZERO);
		passenger.fallDistance = 0;
		passenger.setNoGravity(true);
		// Hang under harness (model y=0); canopy is ~2.2 blocks above
		positionUpdater.accept(passenger, this.getX(), this.getY() - 0.1, this.getZ());
	}

	@Override
	public Vec3d updatePassengerForDismount(net.minecraft.entity.LivingEntity passenger) {
		return new Vec3d(this.getX(), this.getY() + 0.2, this.getZ());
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
}

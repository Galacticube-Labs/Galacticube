package ru.galacticube.content.vehicle;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.content.GCItems;
import ru.galacticube.content.GCSounds;

/**
 * Craftable surface rover — 2 seats, WASD via controlling passenger.
 * Movement is client-authoritative while a player drives (same pattern as boats),
 * so server rubber-band / yaw fights do not flicker the model.
 */
public class PlanetaryRoverEntity extends Entity {
	/** Uniform in-world scale (renderer + hitbox + seat offsets). */
	/** ~player-scale LRV: wide enough for 2 seats, not a truck. */
	public static final float MODEL_SCALE = 1.55f;

	private static final float MAX_SPEED = 0.42f;
	private static final float ACCEL = 0.045f;
	private static final float TURN_DEG = 3.0f;
	private static final float FRICTION = 0.88f;
	/** Max auto-climb height (full block + a little slack for carpets / uneven tops). */
	private static final float STEP = 1.05f;
	private static final double GRAVITY = 0.08;
	private static final double MAX_FALL = 0.55;
	/** Pull back onto the ground if a tiny air gap appears after a move. */
	private static final double GROUND_SNAP = 0.35;

	/** Half-track / half-wheelbase in blocks (from model pivots × MODEL_SCALE). */
	private static final float WHEEL_HALF_TRACK = (19.5f / 16.0f) * MODEL_SCALE;
	private static final float WHEEL_FRONT_Z = (16.0f / 16.0f) * MODEL_SCALE;
	private static final float WHEEL_REAR_Z = (15.0f / 16.0f) * MODEL_SCALE;
	/** How quickly the chassis follows the sampled slope (per tick). */
	private static final float TILT_SMOOTH = 0.18f;
	private static final float TILT_AIR_RETURN = 0.08f;

	private static final TrackedData<Float> SPEED =
			DataTracker.registerData(PlanetaryRoverEntity.class, TrackedDataHandlerRegistry.FLOAT);
	private static final TrackedData<Float> STEER =
			DataTracker.registerData(PlanetaryRoverEntity.class, TrackedDataHandlerRegistry.FLOAT);

	private float wheelAngle;
	private float prevSteerAngle;
	private int engineSoundCooldown;
	private int driveSoundCooldown;

	/** Terrain-follow chassis tilt (degrees). Local to both sides — sampled from blocks. */
	private float bodyPitch;
	private float prevBodyPitch;
	private float bodyRoll;
	private float prevBodyRoll;

	public PlanetaryRoverEntity(EntityType<? extends PlanetaryRoverEntity> type, World world) {
		super(type, world);
		this.intersectionChecked = true;
	}

	@Override
	protected void initDataTracker() {
		this.dataTracker.startTracking(SPEED, 0.0f);
		this.dataTracker.startTracking(STEER, 0.0f);
	}

	public float getSpeed() {
		return this.dataTracker.get(SPEED);
	}

	private void setSpeed(float value) {
		this.dataTracker.set(SPEED, value);
	}

	/** Radians — used by client wheel spin animation (radius scales with MODEL_SCALE). */
	public float getWheelAngle(float tickDelta) {
		return wheelAngle + getSpeed() * tickDelta * (2.15f / MODEL_SCALE);
	}

	/** Radians — front wheel & steering-wheel turn angle. */
	public float getSteerAngle(float tickDelta) {
		return MathHelper.lerp(tickDelta, prevSteerAngle, this.dataTracker.get(STEER));
	}

	/** Degrees — nose up/down following the ground under front vs rear wheels. */
	public float getBodyPitch(float tickDelta) {
		return MathHelper.lerp(tickDelta, prevBodyPitch, bodyPitch);
	}

	/** Degrees — lean left/right following the ground under left vs right wheels. */
	public float getBodyRoll(float tickDelta) {
		return MathHelper.lerp(tickDelta, prevBodyRoll, bodyRoll);
	}

	@Override
	@Nullable
	public LivingEntity getControllingPassenger() {
		Entity first = this.getFirstPassenger();
		return first instanceof LivingEntity living ? living : null;
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		setSpeed(nbt.getFloat("Speed"));
		wheelAngle = nbt.getFloat("WheelAngle");
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		nbt.putFloat("Speed", getSpeed());
		nbt.putFloat("WheelAngle", wheelAngle);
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
	protected boolean canAddPassenger(Entity passenger) {
		return this.getPassengerList().size() < 2;
	}

	@Override
	public boolean isPushable() {
		return true;
	}

	@Override
	public void pushAwayFrom(Entity entity) {
		if (entity instanceof RoverCargoTrailerEntity) return;
		super.pushAwayFrom(entity);
	}

	/**
	 * Seat pad skyward face is model y=12. Renderer uses scale({@link #MODEL_SCALE}) with
	 * living Y-down: worldY = scale * (1.501 - modelY/16).
	 */
	private static double seatTopWorldY() {
		return MODEL_SCALE * (1.501 - 12.0 / 16.0);
	}

	@Override
	public double getMountedHeightOffset() {
		// Standing ride pose: slight sink into the cushion (not hover, not under the pad).
		return seatTopWorldY() - 0.42;
	}

	@Override
	protected void updatePassengerPosition(Entity passenger, PositionUpdater positionUpdater) {
		if (!this.hasPassenger(passenger)) return;
		int index = this.getPassengerList().indexOf(passenger);
		// Driver left seat (model x=-7.5), passenger opposite — offsets follow MODEL_SCALE.
		float side = (index == 0 ? -0.47f : 0.47f) * MODEL_SCALE;
		float forward = -0.16f * MODEL_SCALE;
		double y = this.getMountedHeightOffset() + passenger.getHeightOffset();
		// Match chassis tilt so riders lean with the buggy on slopes.
		float pitchRad = bodyPitch * MathHelper.RADIANS_PER_DEGREE;
		float rollRad = bodyRoll * MathHelper.RADIANS_PER_DEGREE;
		Vec3d offset = new Vec3d(side, y, forward)
				.rotateZ(-rollRad)
				.rotateX(-pitchRad)
				.rotateY(-this.getYaw() * MathHelper.RADIANS_PER_DEGREE);
		positionUpdater.accept(passenger, this.getX() + offset.x, this.getY() + offset.y, this.getZ() + offset.z);
		// Keep body facing the rover; do NOT clamp look yaw every tick (that fought A/D turns).
		passenger.setBodyYaw(this.getYaw());
		passenger.setHeadYaw(passenger.getYaw());
	}

	@Override
	public ActionResult interact(PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (player.isSneaking() && stack.isEmpty() && this.getPassengerList().isEmpty()) {
			if (!this.getWorld().isClient) {
				this.dropStack(new ItemStack(GCItems.PLANETARY_ROVER));
				this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
						GCSounds.ROVER_PLACE, SoundCategory.PLAYERS, 0.7f, 1.15f);
				this.discard();
			}
			return ActionResult.success(this.getWorld().isClient);
		}
		if (!this.getWorld().isClient) {
			boolean mounted = player.startRiding(this);
			if (mounted) {
				this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
						GCSounds.ROVER_MOUNT, SoundCategory.PLAYERS, 0.85f, 1.0f);
			}
			return mounted ? ActionResult.CONSUME : ActionResult.PASS;
		}
		return ActionResult.SUCCESS;
	}

	@Override
	public void tick() {
		super.tick();
		prevSteerAngle = this.dataTracker.get(STEER);
		prevBodyPitch = bodyPitch;
		prevBodyRoll = bodyRoll;
		updateTerrainTilt();

		// Empty rover: still fall / friction on server (and client ghost).
		if (!this.isLogicalSideForUpdatingMovement()) {
			wheelAngle += getSpeed() * 2.15f;
			Vec3d v = this.getVelocity().multiply(0.95, 1.0, 0.95);
			if (!this.isOnGround()) {
				v = v.add(0.0, -GRAVITY, 0.0);
			}
			v = new Vec3d(v.x, MathHelper.clamp(v.y, -MAX_FALL, 0.2), v.z);
			this.setVelocity(v);
			this.move(MovementType.SELF, this.getVelocity());
			snapToGroundIfClose();
			return;
		}

		float speed = getSpeed();
		float targetSteer = 0.0f;
		LivingEntity driver = this.getControllingPassenger();
		boolean airborne = !this.isOnGround();
		if (driver != null) {
			float forward = driver.forwardSpeed;
			float strafe = driver.sidewaysSpeed;
			targetSteer = MathHelper.clamp(strafe * 0.42f, -0.42f, 0.42f);

			// Car-style: A/D turns chassis. Do not snap yaw to look (that caused turn flip-flop).
			// Airborne: allow gentle yaw only — no mid-air drifting like a flyer.
			float turnScale = airborne ? 0.35f : 1.0f;
			if (Math.abs(strafe) > 0.02f && Math.abs(speed) > 0.01f) {
				float turn = -strafe * TURN_DEG * turnScale * (speed >= 0.0f ? 1.0f : -1.0f);
				this.setYaw(this.getYaw() + turn);
			} else if (!airborne && Math.abs(strafe) > 0.02f && Math.abs(forward) > 0.02f) {
				// Stationary but pressing turn+gas: allow pivot on the ground only
				this.setYaw(this.getYaw() - strafe * TURN_DEG);
			}

			if (Math.abs(forward) > 0.02f) {
				float accel = airborne ? ACCEL * 0.25f : ACCEL;
				speed = MathHelper.clamp(speed + forward * accel, -MAX_SPEED * 0.45f, MAX_SPEED);
			} else {
				speed *= airborne ? 0.96f : FRICTION;
				if (Math.abs(speed) < 0.008f) speed = 0.0f;
			}
			if (airborne) {
				// Kill leftover lateral “hover slide” while falling
				speed *= 0.92f;
			}
		} else {
			speed *= FRICTION;
			if (Math.abs(speed) < 0.008f) speed = 0.0f;
		}
		float smoothedSteer = MathHelper.lerp(0.35f, prevSteerAngle, targetSteer);
		this.dataTracker.set(STEER, smoothedSteer);
		setSpeed(speed);
		wheelAngle += speed * 2.15f;

		float yawRad = this.getYaw() * MathHelper.RADIANS_PER_DEGREE;
		double mx = -MathHelper.sin(yawRad) * speed;
		double mz = MathHelper.cos(yawRad) * speed;
		double my = this.getVelocity().y;
		if (airborne) {
			my -= GRAVITY;
		} else if (my < 0.0) {
			my = 0.0;
		}
		my = MathHelper.clamp(my, -MAX_FALL, 0.25);
		this.setVelocity(mx, my, mz);
		this.move(MovementType.SELF, this.getVelocity());

		// Climb curbs / full blocks: lift, then retry forward. Revert only if we still hit a wall.
		if (this.isOnGround() && this.horizontalCollision && Math.abs(speed) > 0.05f
				&& Math.abs(driverForward(driver)) > 0.02f) {
			Vec3d before = this.getPos();
			this.move(MovementType.SELF, new Vec3d(0.0, STEP, 0.0));
			this.move(MovementType.SELF, new Vec3d(mx, 0.0, mz));
			boolean cleared = !this.horizontalCollision
					&& (Math.abs(this.getX() - before.x) + Math.abs(this.getZ() - before.z) > 0.001);
			boolean tooHigh = this.getY() > before.y + STEP + 0.05;
			if (!cleared || tooHigh) {
				this.setPosition(before.x, before.y, before.z);
				speed *= 0.55f;
				setSpeed(speed);
				this.setVelocity(0.0, 0.0, 0.0);
			} else {
				// Settled onto the step — kill residual upward float so snap/gravity don't fight.
				Vec3d v = this.getVelocity();
				this.setVelocity(v.x, Math.min(v.y, 0.0), v.z);
				this.setOnGround(true);
			}
		}

		snapToGroundIfClose();

		if (!this.getWorld().isClient) {
			tickDriveSounds(speed);
		}
	}

	private static float driverForward(@Nullable LivingEntity driver) {
		return driver != null ? driver.forwardSpeed : 0.0f;
	}

	/** If the chassis is a few pixels above solid ground, settle it instead of hovering. */
	private void snapToGroundIfClose() {
		if (this.isOnGround()) return;
		double groundY = sampleGroundY(this.getX(), this.getY() + 0.2, this.getZ());
		double gap = this.getY() - groundY;
		if (gap > 0.01 && gap <= GROUND_SNAP) {
			this.setPosition(this.getX(), groundY, this.getZ());
			Vec3d v = this.getVelocity();
			if (v.y < 0.0) {
				this.setVelocity(v.x, 0.0, v.z);
			}
			this.setOnGround(true);
		}
	}

	/**
	 * Sample ground under the four wheels and smoothly lean the chassis
	 * (pitch / roll) so climbs, descents and side slopes look physical.
	 */
	private void updateTerrainTilt() {
		if (!this.isOnGround()) {
			bodyPitch = MathHelper.lerp(TILT_AIR_RETURN, bodyPitch, 0.0f);
			bodyRoll = MathHelper.lerp(TILT_AIR_RETURN, bodyRoll, 0.0f);
			return;
		}

		float yawRad = this.getYaw() * MathHelper.RADIANS_PER_DEGREE;
		// Drive forward (yaw 0 → +Z) and right-hand lateral.
		double fx = -MathHelper.sin(yawRad);
		double fz = MathHelper.cos(yawRad);
		double rx = MathHelper.cos(yawRad);
		double rz = MathHelper.sin(yawRad);
		double cx = this.getX();
		double cy = this.getY() + 0.35;
		double cz = this.getZ();

		double flY = sampleGroundY(cx - WHEEL_HALF_TRACK * rx + WHEEL_FRONT_Z * fx,
				cy, cz - WHEEL_HALF_TRACK * rz + WHEEL_FRONT_Z * fz);
		double frY = sampleGroundY(cx + WHEEL_HALF_TRACK * rx + WHEEL_FRONT_Z * fx,
				cy, cz + WHEEL_HALF_TRACK * rz + WHEEL_FRONT_Z * fz);
		double blY = sampleGroundY(cx - WHEEL_HALF_TRACK * rx - WHEEL_REAR_Z * fx,
				cy, cz - WHEEL_HALF_TRACK * rz - WHEEL_REAR_Z * fz);
		double brY = sampleGroundY(cx + WHEEL_HALF_TRACK * rx - WHEEL_REAR_Z * fx,
				cy, cz + WHEEL_HALF_TRACK * rz - WHEEL_REAR_Z * fz);

		double frontAvg = (flY + frY) * 0.5;
		double rearAvg = (blY + brY) * 0.5;
		double leftAvg = (flY + blY) * 0.5;
		double rightAvg = (frY + brY) * 0.5;

		float wheelbase = WHEEL_FRONT_Z + WHEEL_REAR_Z;
		float track = WHEEL_HALF_TRACK * 2.0f;
		// Nose up when front ground is higher than rear.
		float targetPitch = (float) Math.toDegrees(Math.atan2(frontAvg - rearAvg, wheelbase));
		// Positive roll = right side down / lean left when left ground is higher.
		float targetRoll = (float) Math.toDegrees(Math.atan2(leftAvg - rightAvg, track));

		// Slightly faster response while moving so bumps read as suspension travel.
		float speedFactor = MathHelper.clamp(Math.abs(getSpeed()) / MAX_SPEED, 0.0f, 1.0f);
		float smooth = TILT_SMOOTH + 0.10f * speedFactor;
		bodyPitch = MathHelper.lerp(smooth, bodyPitch, targetPitch);
		bodyRoll = MathHelper.lerp(smooth, bodyRoll, targetRoll);
	}

	/** Raycast down from {@code fromY} to find solid ground under a wheel. */
	private double sampleGroundY(double x, double fromY, double z) {
		World world = this.getWorld();
		Vec3d start = new Vec3d(x, fromY + 2.5, z);
		Vec3d end = new Vec3d(x, fromY - 5.0, z);
		BlockHitResult hit = world.raycast(new RaycastContext(
				start, end,
				RaycastContext.ShapeType.COLLIDER,
				RaycastContext.FluidHandling.NONE,
				this));
		if (hit.getType() == HitResult.Type.BLOCK) {
			return hit.getPos().y;
		}
		// Fallback: walk down a few blocks looking for a solid top face
		BlockPos.Mutable m = new BlockPos.Mutable(MathHelper.floor(x), MathHelper.floor(fromY + 1.0), MathHelper.floor(z));
		for (int i = 0; i < 8; i++) {
			BlockState state = world.getBlockState(m);
			var shape = state.getCollisionShape(world, m);
			if (!state.isAir() && !shape.isEmpty()) {
				return m.getY() + shape.getMax(Direction.Axis.Y);
			}
			m.move(Direction.DOWN);
		}
		return this.getY();
	}

	private void tickDriveSounds(float speed) {
		if (engineSoundCooldown > 0) engineSoundCooldown--;
		if (driveSoundCooldown > 0) driveSoundCooldown--;
		float abs = Math.abs(speed);
		if (this.getControllingPassenger() == null) return;
		if (abs > 0.04f && engineSoundCooldown == 0) {
			float pitch = 0.85f + MathHelper.clamp(abs / MAX_SPEED, 0.0f, 1.0f) * 0.35f;
			this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
					GCSounds.ROVER_ENGINE, SoundCategory.NEUTRAL, 0.35f, pitch);
			engineSoundCooldown = 18;
		}
		if (abs > 0.08f && this.isOnGround() && driveSoundCooldown == 0) {
			float pitch = 0.9f + this.random.nextFloat() * 0.2f;
			this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
					GCSounds.ROVER_DRIVE, SoundCategory.NEUTRAL, 0.25f, pitch);
			driveSoundCooldown = 8;
		}
	}

	@Override
	public boolean damage(net.minecraft.entity.damage.DamageSource source, float amount) {
		if (this.isInvulnerableTo(source)) return false;
		if (!this.getWorld().isClient && !this.isRemoved()) {
			this.dropStack(new ItemStack(GCItems.PLANETARY_ROVER));
			this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
					GCSounds.ROVER_PLACE, SoundCategory.PLAYERS, 0.7f, 0.8f);
			this.discard();
			return true;
		}
		return false;
	}
}

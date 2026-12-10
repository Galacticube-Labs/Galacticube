package ru.galacticube.content.rocket.entity;

import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * Supply crate under its own parachute — descends beside the player chute.
 * Follows mate via smooth velocity (not hard setPosition) to avoid client bounce.
 */
public class ParachuteCargoEntity extends Entity {
	private static final double FALL_SPEED = -0.28;
	private static final TrackedData<Integer> MATE_ID =
			DataTracker.registerData(ParachuteCargoEntity.class, TrackedDataHandlerRegistry.INTEGER);

	private UUID followPilotId;
	private ItemStack cargo = ItemStack.EMPTY;
	private double offsetX = 3.0;
	private double offsetZ = 2.0;
	private boolean finished;

	public ParachuteCargoEntity(EntityType<? extends ParachuteCargoEntity> type, World world) {
		super(type, world);
		this.noClip = true;
		this.setNoGravity(true);
		this.setInvulnerable(true);
	}

	public static ParachuteCargoEntity spawnBeside(
			ServerWorld world,
			ParachuteEntity playerChute,
			UUID pilotId,
			ItemStack rocketStack,
			double offsetX,
			double offsetZ
	) {
		ParachuteCargoEntity cargo = new ParachuteCargoEntity(
				ru.galacticube.content.GCEntities.PARACHUTE_CARGO, world);
		cargo.followPilotId = pilotId;
		cargo.cargo = rocketStack.copy();
		cargo.offsetX = offsetX;
		cargo.offsetZ = offsetZ;
		cargo.dataTracker.set(MATE_ID, playerChute.getId());
		cargo.refreshPositionAndAngles(
				playerChute.getX() + offsetX,
				playerChute.getY(),
				playerChute.getZ() + offsetZ,
				playerChute.getYaw(),
				0.0f);
		world.spawnEntity(cargo);
		return cargo;
	}

	@Override
	protected void initDataTracker() {
		this.dataTracker.startTracking(MATE_ID, -1);
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		finished = nbt.getBoolean("Finished");
		offsetX = nbt.getDouble("OffsetX");
		offsetZ = nbt.getDouble("OffsetZ");
		if (nbt.containsUuid("Pilot")) followPilotId = nbt.getUuid("Pilot");
		if (nbt.contains("Cargo", 10)) {
			cargo = ItemStack.fromNbt(nbt.getCompound("Cargo"));
		} else if (nbt.contains("RocketBlock")) {
			Identifier id = Identifier.tryParse(nbt.getString("RocketBlock"));
			if (id != null && Registries.BLOCK.containsId(id)) {
				cargo = new ItemStack(Registries.BLOCK.get(id).asItem());
			}
		}
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		nbt.putBoolean("Finished", finished);
		nbt.putDouble("OffsetX", offsetX);
		nbt.putDouble("OffsetZ", offsetZ);
		if (followPilotId != null) nbt.putUuid("Pilot", followPilotId);
		if (!cargo.isEmpty()) {
			nbt.put("Cargo", cargo.writeNbt(new NbtCompound()));
		}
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
		if (this.getWorld().isClient) {
			return;
		}

		ParachuteEntity mate = findPilotChute();
		if (mate != null && !mate.isRemoved()) {
			this.dataTracker.set(MATE_ID, mate.getId());
			double tx = mate.getX() + offsetX;
			double ty = mate.getY();
			double tz = mate.getZ() + offsetZ;
			// Soft follow — velocity toward target (avoids setPosition rubber-band)
			double dx = tx - this.getX();
			double dy = ty - this.getY();
			double dz = tz - this.getZ();
			this.setVelocity(
					MathHelper.clamp(dx, -0.6, 0.6),
					MathHelper.clamp(dy + FALL_SPEED * 0.15, -0.45, 0.45),
					MathHelper.clamp(dz, -0.6, 0.6));
			this.velocityModified = true;
			this.setYaw(mate.getYaw());
			this.move(MovementType.SELF, this.getVelocity());
			// Snap if drifted too far (chunk lag / teleport)
			if (dx * dx + dy * dy + dz * dz > 36.0) {
				this.setPosition(tx, ty, tz);
			}
		} else {
			this.setVelocity(this.getVelocity().x * 0.92, FALL_SPEED, this.getVelocity().z * 0.92);
			this.velocityModified = true;
			this.move(MovementType.SELF, this.getVelocity());
		}

		this.fallDistance = 0;
		if (hasTouchedGround() || this.getY() < this.getWorld().getBottomY() + 2) {
			finishLanding();
		}
	}

	private boolean hasTouchedGround() {
		BlockPos feet = BlockPos.ofFloored(this.getX(), this.getY() - 0.15, this.getZ());
		var state = this.getWorld().getBlockState(feet);
		if (state.isAir() || !state.getFluidState().isEmpty()) return false;
		return this.getY() <= feet.getY() + 1.05;
	}

	private ParachuteEntity findPilotChute() {
		int mateId = this.dataTracker.get(MATE_ID);
		if (mateId >= 0) {
			Entity e = this.getWorld().getEntityById(mateId);
			if (e instanceof ParachuteEntity p && !p.isRemoved()) {
				if (followPilotId == null || followPilotId.equals(p.getPilotId())) return p;
			}
		}
		if (followPilotId == null) return null;
		for (Entity e : this.getWorld().getOtherEntities(this, this.getBoundingBox().expand(48.0),
				ent -> ent instanceof ParachuteEntity)) {
			ParachuteEntity p = (ParachuteEntity) e;
			if (followPilotId.equals(p.getPilotId())) return p;
		}
		return null;
	}

	private void finishLanding() {
		if (finished || !(this.getWorld() instanceof ServerWorld world)) return;
		finished = true;
		this.setVelocity(Vec3d.ZERO);

		BlockPos chestPos = BlockPos.ofFloored(this.getX(), this.getY(), this.getZ());
		// Prefer air; scan up a few blocks so we don't overwrite another arrival
		for (int i = 0; i < 6; i++) {
			BlockPos tryPos = chestPos.up(i);
			if (world.getBlockState(tryPos).isAir()) {
				chestPos = tryPos;
				break;
			}
		}
		BlockPos under = chestPos.down();
		if (world.getBlockState(under).isAir() || !world.getBlockState(under).getFluidState().isEmpty()) {
			world.setBlockState(under, Blocks.STONE.getDefaultState(), 3);
		}
		if (!world.getBlockState(chestPos).isAir()) {
			// Last resort: offset sideways so we never clobber another chest
			chestPos = chestPos.add(1, 0, 0);
			if (!world.getBlockState(chestPos).isAir()) {
				this.discard();
				return;
			}
			under = chestPos.down();
			if (world.getBlockState(under).isAir()) {
				world.setBlockState(under, Blocks.STONE.getDefaultState(), 3);
			}
		}
		world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 3);
		if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
			if (!cargo.isEmpty()) {
				chest.setStack(0, cargo.copy());
			}
			chest.setCustomName(Text.translatable("container.galacticube.cargo_drop"));
		}
		world.playSound(null, chestPos, SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 0.8f, 0.9f);
		this.discard();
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

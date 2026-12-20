package ru.galacticube.content.rocket.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import ru.galacticube.content.GCItems;
import ru.galacticube.content.rocket.LunarRocketBlockEntity;
import ru.galacticube.content.rocket.RocketFuelScreenHandler;

/**
 * Tall solid hitbox for the rocket (2×2×5.5) — collision + right-click seat / fuel UI.
 * Proxies break damage to the base rocket block.
 */
public class RocketHitboxEntity extends Entity {
	private static final String NBT_BASE_POS = "BasePos";
	private static final TrackedData<Long> BASE_POS_LONG = DataTracker.registerData(RocketHitboxEntity.class, TrackedDataHandlerRegistry.LONG);

	private BlockPos basePos = BlockPos.ORIGIN;

	public RocketHitboxEntity(EntityType<? extends RocketHitboxEntity> type, World world) {
		super(type, world);
		this.noClip = false;
		this.setNoGravity(true);
		this.setInvulnerable(true);
	}

	public BlockPos getBasePos() {
		if (this.dataTracker != null) {
			return BlockPos.fromLong(this.dataTracker.get(BASE_POS_LONG));
		}
		return basePos;
	}

	public void setBasePos(BlockPos basePos) {
		this.basePos = basePos;
		if (this.dataTracker != null) {
			this.dataTracker.set(BASE_POS_LONG, basePos.asLong());
		}
	}

	@Override
	protected void initDataTracker() {
		this.dataTracker.startTracking(BASE_POS_LONG, BlockPos.ORIGIN.asLong());
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		if (nbt.contains(NBT_BASE_POS)) {
			this.basePos = BlockPos.fromLong(nbt.getLong(NBT_BASE_POS));
			if (this.dataTracker != null) {
				this.dataTracker.set(BASE_POS_LONG, this.basePos.asLong());
			}
		}
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		nbt.putLong(NBT_BASE_POS, this.basePos.asLong());
	}

	@Override
	public void tick() {
		super.tick();

		// Re-assert solid hitbox (older worlds may have spawned with noClip=true).
		this.noClip = false;
		this.setNoGravity(true);
		this.setVelocity(Vec3d.ZERO);
		this.move(MovementType.SELF, Vec3d.ZERO);

		if (this.getWorld().isClient) return;

		this.basePos = BlockPos.fromLong(this.dataTracker.get(BASE_POS_LONG));

		if (!(this.getWorld().getBlockEntity(basePos) instanceof LunarRocketBlockEntity)) {
			this.discard();
			return;
		}

		var state = this.getWorld().getBlockState(basePos);
		var facing = ru.galacticube.content.rocket.LunarRocketBlock.facingOf(state);
		var center = ru.galacticube.content.rocket.LunarRocketBlock.footprintCenter(facing);
		double cx = basePos.getX() + center.x;
		double cy = basePos.getY();
		double cz = basePos.getZ() + center.z;
		if (this.squaredDistanceTo(cx, cy, cz) > 0.001) {
			this.refreshPositionAndAngles(cx, cy, cz, facing.asRotation(), this.getPitch());
		}
	}

	/** Required so crosshair / right-click target the tall body, not only the 1×1 base block. */
	@Override
	public boolean canHit() {
		return !this.isRemoved();
	}

	/** Blocks walking through the rocket volume. */
	@Override
	public boolean isCollidable() {
		return true;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean collidesWith(Entity other) {
		return other instanceof PlayerEntity || super.collidesWith(other);
	}

	@Override
	public ActionResult interact(PlayerEntity player, Hand hand) {
		if (this.getWorld().isClient) return ActionResult.SUCCESS;
		if (!(player instanceof ServerPlayerEntity sp)) return ActionResult.PASS;

		BlockPos pos = getBasePos();
		var be = this.getWorld().getBlockEntity(pos);
		if (!(be instanceof LunarRocketBlockEntity rocketBe)) return ActionResult.PASS;

		ItemStack held = player.getStackInHand(hand);
		if (player.isSneaking() || held.isOf(GCItems.ROCKET_FUEL)) {
			sp.openHandledScreen(new net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory() {
				@Override
				public void writeScreenOpeningData(ServerPlayerEntity p, net.minecraft.network.PacketByteBuf buf) {
					buf.writeBlockPos(pos);
				}

				@Override
				public net.minecraft.text.Text getDisplayName() {
					return net.minecraft.text.Text.translatable("gui.galacticube.rocket_fuel");
				}

				@Override
				public net.minecraft.screen.ScreenHandler createMenu(int syncId, net.minecraft.entity.player.PlayerInventory inv, net.minecraft.entity.player.PlayerEntity p) {
					return new RocketFuelScreenHandler(syncId, inv, rocketBe,
							new net.minecraft.screen.ArrayPropertyDelegate(2));
				}
			});
			return ActionResult.CONSUME;
		}

		rocketBe.seatPlayer(sp);
		return ActionResult.CONSUME;
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		if (this.getWorld().isClient) return false;
		if (source.getAttacker() instanceof ServerPlayerEntity player) {
			this.getWorld().breakBlock(getBasePos(), true, player);
			return true;
		}
		return false;
	}

	@Override
	public boolean handleAttack(Entity attacker) {
		return attacker instanceof PlayerEntity;
	}
}

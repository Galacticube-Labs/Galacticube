package ru.galacticube.content.entities;

import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

/** Shared peaceful planetary critter: wander, flee, home-world spawn. */
public abstract class PlanetCritterEntity extends PathAwareEntity {
	protected PlanetCritterEntity(EntityType<? extends PathAwareEntity> type, World world) {
		super(type, world);
	}

	public static DefaultAttributeContainer.Builder createCritterAttributes(double speed, double health) {
		return MobEntity.createMobAttributes()
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, speed)
				.add(EntityAttributes.GENERIC_MAX_HEALTH, health)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 12.0);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(1, new EscapeDangerGoal(this, 1.35));
		this.goalSelector.add(2, new FleeEntityGoal<>(this, PlayerEntity.class, 7.0f, 1.15, 1.4));
		this.goalSelector.add(3, new WanderAroundFarGoal(this, 0.9));
		this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
		this.goalSelector.add(5, new LookAroundGoal(this));
	}

	protected abstract RegistryKey<World> homeWorld();

	/** Peaceful planet fauna never catch fire from daylight. Lava and fire blocks still burn. */
	private boolean sunlitAndDry() {
		if (this.isInLava()) return false;
		BlockPos pos = this.getBlockPos();
		var state = this.getWorld().getBlockState(pos);
		if (state.isOf(Blocks.FIRE) || state.isOf(Blocks.SOUL_FIRE)) return false;
		return this.getWorld().isDay() && this.getWorld().isSkyVisible(pos);
	}

	@Override
	public void setOnFireFor(int seconds) {
		if (sunlitAndDry()) return;
		super.setOnFireFor(seconds);
	}

	@Override
	public void setFireTicks(int ticks) {
		if (ticks > 0 && sunlitAndDry()) return;
		super.setFireTicks(ticks);
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.getWorld().isClient && this.isOnFire() && sunlitAndDry()) {
			this.extinguish();
		}
	}

	public boolean canSpawnHere(ServerWorldAccess world, BlockPos pos) {
		if (!world.toServerWorld().getRegistryKey().equals(homeWorld())) return false;
		return world.getBlockState(pos.down()).isSolidBlock(world, pos.down())
				&& world.getBlockState(pos).isAir();
	}

	public static boolean solidGround(ServerWorldAccess world, BlockPos pos) {
		return world.getBlockState(pos.down()).isSolidBlock(world, pos.down());
	}

	protected static boolean homeSpawn(RegistryKey<World> home, ServerWorldAccess world,
			SpawnReason reason, BlockPos pos, Random random) {
		if (!world.toServerWorld().getRegistryKey().equals(home)) return false;
		return solidGround(world, pos);
	}
}

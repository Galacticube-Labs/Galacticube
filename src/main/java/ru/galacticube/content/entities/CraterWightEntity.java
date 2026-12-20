package ru.galacticube.content.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import ru.galacticube.content.GCDimensions;

/**
 * Moon night predator — squat cratered regolith hunter.
 * Spawns only on the Moon after dusk; melee rush, slowness on hit. No teleport.
 */
public class CraterWightEntity extends HostileEntity {

	public CraterWightEntity(EntityType<? extends CraterWightEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 14;
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28.0)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0)
				.add(EntityAttributes.GENERIC_ARMOR, 5.0)
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.55);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(2, new MeleeAttackGoal(this, 1.2, false));
		this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
		this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 10.0f));
		this.goalSelector.add(6, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.getWorld().isClient) return;

		if (this.getWorld().isDay() && this.getWorld().isSkyVisible(this.getBlockPos())) {
			this.damage(this.getDamageSources().generic(), 2.0f);
			return;
		}

		if (this.age % 18 == 0 && this.getWorld() instanceof ServerWorld sw) {
			sw.spawnParticles(ParticleTypes.ASH, this.getX(), this.getY() + 0.4, this.getZ(), 2, 0.35, 0.15, 0.35, 0.0);
		}
	}

	@Override
	public boolean tryAttack(Entity target) {
		boolean ok = super.tryAttack(target);
		if (ok && target instanceof LivingEntity living) {
			living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 0));
		}
		return ok;
	}

	public static boolean canSpawn(EntityType<CraterWightEntity> type, ServerWorldAccess world, SpawnReason reason, BlockPos pos, Random random) {
		if (!(world.toServerWorld().getRegistryKey().equals(GCDimensions.MOON_WORLD))) return false;
		if (world.toServerWorld().isDay()) return false;
		return world.getLightLevel(pos) <= 7
				&& HostileEntity.canSpawnInDark(type, world, reason, pos, random);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_IRON_GOLEM_STEP;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_IRON_GOLEM_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_IRON_GOLEM_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 0.7f;
	}

	@Override
	public float getSoundPitch() {
		return 1.35f;
	}
}

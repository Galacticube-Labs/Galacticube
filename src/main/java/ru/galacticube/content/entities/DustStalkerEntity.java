package ru.galacticube.content.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.PounceAtTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.gameplay.weather.MarsDustStormManager;

/**
 * Mars surface predator — hunched dust-cloaked stalker that pounces through ochre storms.
 */
public class DustStalkerEntity extends HostileEntity {
	private int leapCooldown;

	public DustStalkerEntity(EntityType<? extends DustStalkerEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 12;
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5.5)
				.add(EntityAttributes.GENERIC_ARMOR, 4.0)
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 32.0)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.25);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(1, new SwimGoal(this));
		this.goalSelector.add(2, new PounceAtTargetGoal(this, 0.45f));
		this.goalSelector.add(3, new MeleeAttackGoal(this, 1.2, true));
		this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.9));
		this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 10.0f));
		this.goalSelector.add(6, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.getWorld().isClient) return;

		if (leapCooldown > 0) leapCooldown--;

		LivingEntity target = this.getTarget();
		boolean storm = false;
		if (this.getWorld() instanceof ServerWorld sw && sw.getRegistryKey().equals(GCDimensions.MARS_WORLD)) {
			storm = MarsDustStormManager.get(sw).isActive();
		}
		if (storm) {
			this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED)
					.setBaseValue(0.40);
		} else {
			this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED)
					.setBaseValue(0.34);
		}

		if (target != null && leapCooldown <= 0 && this.isOnGround()
				&& this.squaredDistanceTo(target) > 6.0 && this.squaredDistanceTo(target) < 64.0
				&& this.getRandom().nextInt(storm ? 25 : 45) == 0) {
			Vec3d to = new Vec3d(target.getX() - this.getX(), 0, target.getZ() - this.getZ()).normalize();
			this.setVelocity(to.x * 1.15, 0.55, to.z * 1.15);
			this.velocityModified = true;
			this.playSound(SoundEvents.ENTITY_RAVAGER_ROAR, 0.55f, 1.6f);
			leapCooldown = storm ? 50 : 90;
		}

		if (this.age % 8 == 0 && this.getWorld() instanceof ServerWorld sw) {
			sw.spawnParticles(
					new BlockStateParticleEffect(ParticleTypes.BLOCK, GCBlocks.MARS_DUST.getDefaultState()),
					this.getX(), this.getY() + 0.2, this.getZ(),
					4, 0.25, 0.1, 0.25, 0.02);
		}
	}

	@Override
	public boolean tryAttack(Entity target) {
		boolean ok = super.tryAttack(target);
		if (ok && target instanceof LivingEntity living) {
			living.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 100, 0));
			living.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 60, 0));
		}
		return ok;
	}

	public static boolean canSpawn(EntityType<DustStalkerEntity> type, ServerWorldAccess world, SpawnReason reason, BlockPos pos, Random random) {
		if (!(world.toServerWorld().getRegistryKey().equals(GCDimensions.MARS_WORLD))) return false;
		return world.getLightLevel(pos) <= 10
				&& HostileEntity.canSpawnInDark(type, world, reason, pos, random);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_HOGLIN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_HOGLIN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_HOGLIN_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 0.65f;
	}
}

package ru.galacticube.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Set;

/**
 * Инферний — босс Венерианской Цитадели Пламени.
 * Огромный лавовый титан из обсидиана и магмы. Огнеупорный.
 */
public class InferniumEntity extends HostileEntity {
	private final ServerBossBar bossBar;
	private final Set<ServerPlayerEntity> playersTracking = new HashSet<>();

	public InferniumEntity(EntityType<? extends HostileEntity> entityType, World world) {
		super(entityType, world);
		this.bossBar = (ServerBossBar) new ServerBossBar(
				Text.translatable("entity.galacticube.infernium"),
				BossBar.Color.RED, BossBar.Style.PROGRESS)
				.setDarkenSky(true);
		this.experiencePoints = 100;
		this.setFireTicks(Integer.MAX_VALUE); // Always on fire visually
	}

	public static DefaultAttributeContainer.Builder createInferniumAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 45.0)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14.0)
				.add(EntityAttributes.GENERIC_ARMOR, 10.0)
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 350.0)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 3.0);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(1, new SwimGoal(this));
		this.goalSelector.add(2, new MeleeAttackGoal(this, 1.1, false));
		this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.5));
		this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 14.0f));
		this.goalSelector.add(6, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	public boolean isFireImmune() {
		return true;
	}

	@Override
	public boolean hurtByWater() {
		return false;
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		this.bossBar.setPercent(this.getHealth() / this.getMaxHealth());
		// Set target on fire
		if (this.getTarget() != null && this.squaredDistanceTo(this.getTarget()) < 4.0) {
			this.getTarget().setOnFireFor(5);
		}
	}

	@Override
	public void onStartedTrackingBy(ServerPlayerEntity player) {
		super.onStartedTrackingBy(player);
		this.bossBar.addPlayer(player);
	}

	@Override
	public void onStoppedTrackingBy(ServerPlayerEntity player) {
		super.onStoppedTrackingBy(player);
		this.bossBar.removePlayer(player);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_BLAZE_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource damageSource) {
		return SoundEvents.ENTITY_BLAZE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_IRON_GOLEM_DEATH;
	}

	@Override
	protected float getActiveEyeHeight(net.minecraft.entity.EntityPose pose, net.minecraft.entity.EntityDimensions dimensions) {
		return 3.0f;
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		if (this.hasCustomName()) this.bossBar.setName(this.getDisplayName());
	}

	@Override
	public void setCustomName(Text name) {
		super.setCustomName(name);
		this.bossBar.setName(this.getDisplayName());
	}
}

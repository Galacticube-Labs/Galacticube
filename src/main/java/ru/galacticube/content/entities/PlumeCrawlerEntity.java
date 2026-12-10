package ru.galacticube.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * Enceladus surface crawler near tiger stripes / cryovolcanoes.
 * Applies brief slowness (cold bite) on hit.
 */
public class PlumeCrawlerEntity extends SpiderEntity {
	public PlumeCrawlerEntity(EntityType<? extends SpiderEntity> entityType, World world) {
		super(entityType, world);
		this.experiencePoints = 12;
	}

	public static DefaultAttributeContainer.Builder createPlumeCrawlerAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28.0)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.5)
				.add(EntityAttributes.GENERIC_ARMOR, 2.0)
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 28.0);
	}

	@Override
	public boolean tryAttack(net.minecraft.entity.Entity target) {
		boolean ok = super.tryAttack(target);
		if (ok && target instanceof PlayerEntity player) {
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0));
		}
		return ok;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_SPIDER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource damageSource) {
		return SoundEvents.ENTITY_SPIDER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_SPIDER_DEATH;
	}
}

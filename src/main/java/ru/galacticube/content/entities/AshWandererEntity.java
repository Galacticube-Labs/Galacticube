package ru.galacticube.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * Пепельный Скиталец — страж Венерианской Цитадели Пламени.
 * Пепельное существо, рождённое из вулканического пепла. Огнеупорный.
 */
public class AshWandererEntity extends ZombieEntity {
	public AshWandererEntity(EntityType<? extends ZombieEntity> entityType, World world) {
		super(entityType, world);
		this.experiencePoints = 18;
	}

	public static DefaultAttributeContainer.Builder createAshWandererAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28.0)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0)
				.add(EntityAttributes.GENERIC_ARMOR, 3.0)
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 28.0)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.1)
				.add(EntityAttributes.ZOMBIE_SPAWN_REINFORCEMENTS, 0.0);
	}

	@Override
	public boolean isFireImmune() {
		return true;
	}

	@Override
	protected boolean burnsInDaylight() {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_STRAY_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource damageSource) {
		return SoundEvents.BLOCK_BASALT_BREAK;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_STRAY_DEATH;
	}

	@Override
	protected SoundEvent getStepSound() {
		return SoundEvents.BLOCK_BASALT_STEP;
	}
}

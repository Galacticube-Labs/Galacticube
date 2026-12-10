package ru.galacticube.content.entities.dungeon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.world.World;

/** Alpha Centauri guard — Alien Drone: technological being. */
public class AlienDroneEntity extends DungeonGuardEntity {
	public AlienDroneEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 75).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14)
				.add(EntityAttributes.GENERIC_ARMOR, 10).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32);
	}
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_GUARDIAN_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_GUARDIAN_HURT; }
}

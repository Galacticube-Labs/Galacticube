package ru.galacticube.content.entities.dungeon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.world.World;

/** DeeDee guard — Void Parasite: small dark creatures from the void. */
public class VoidParasiteEntity extends DungeonGuardEntity {
	public VoidParasiteEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 28).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8)
				.add(EntityAttributes.GENERIC_ARMOR, 3).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 34).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.1)
				.add(EntityAttributes.ZOMBIE_SPAWN_REINFORCEMENTS, 0);
	}
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_ENDERMITE_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_ENDERMITE_HURT; }
	@Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_ENDERMITE_DEATH; }
}

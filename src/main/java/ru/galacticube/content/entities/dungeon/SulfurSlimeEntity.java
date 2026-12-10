package ru.galacticube.content.entities.dungeon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.world.World;

/** Io guard — Sulfur Slime. */
public class SulfurSlimeEntity extends DungeonGuardEntity {
	public SulfurSlimeEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 25).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5)
				.add(EntityAttributes.GENERIC_ARMOR, 2).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.26)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0)
				.add(EntityAttributes.ZOMBIE_SPAWN_REINFORCEMENTS, 0);
	}
	@Override public boolean isFireImmune() { return true; }
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_SLIME_SQUISH; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_SLIME_HURT; }
}

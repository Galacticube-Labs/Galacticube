package ru.galacticube.content.entities.dungeon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.world.World;

/** Titan boss — Methane Leviathan: colossal beast from Titan's methane seas. */
public class MethaneLeviathanEntity extends DungeonBossEntity {
	public MethaneLeviathanEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w, BossBar.Color.GREEN); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 350).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14)
				.add(EntityAttributes.GENERIC_ARMOR, 9).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 45)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 2.5);
	}
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_GUARDIAN_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_GUARDIAN_HURT; }
	@Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_ELDER_GUARDIAN_DEATH; }
}

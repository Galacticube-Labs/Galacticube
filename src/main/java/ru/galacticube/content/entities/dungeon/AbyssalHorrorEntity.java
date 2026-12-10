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

/** Nereid boss — Abyssal Horror: creature from the depths of space. */
public class AbyssalHorrorEntity extends DungeonBossEntity {
	public AbyssalHorrorEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w, BossBar.Color.BLUE); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 460).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 18)
				.add(EntityAttributes.GENERIC_ARMOR, 12).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.75).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 2.0);
	}
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_ELDER_GUARDIAN_HURT; }
}

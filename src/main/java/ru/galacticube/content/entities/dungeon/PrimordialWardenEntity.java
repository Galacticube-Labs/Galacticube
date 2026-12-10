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

/** Oberon boss — Primordial Warden: ancient being of stone and ice. */
public class PrimordialWardenEntity extends DungeonBossEntity {
	public PrimordialWardenEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w, BossBar.Color.PURPLE); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 480).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 19)
				.add(EntityAttributes.GENERIC_ARMOR, 16).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.18)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.92).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 3.2);
	}
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_WARDEN_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.BLOCK_DEEPSLATE_HIT; }
}

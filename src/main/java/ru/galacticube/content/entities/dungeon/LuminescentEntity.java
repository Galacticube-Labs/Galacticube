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

/** Ariel boss — Luminescent: a radiant ice entity emanating blinding light. */
public class LuminescentEntity extends DungeonBossEntity {
	public LuminescentEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w, BossBar.Color.BLUE); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 340).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 12)
				.add(EntityAttributes.GENERIC_ARMOR, 10).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.8).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 42)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 2.0);
	}
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.BLOCK_GLASS_BREAK; }
	@Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_ALLAY_DEATH; }
}

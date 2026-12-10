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

/** Triton boss — Cryogen: an entity of absolute zero, freezing everything nearby. */
public class CryogenEntity extends DungeonBossEntity {
	public CryogenEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w, BossBar.Color.BLUE); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 420).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 16)
				.add(EntityAttributes.GENERIC_ARMOR, 12).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.18)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 2.5);
	}
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.BLOCK_POWDER_SNOW_STEP; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.BLOCK_GLASS_BREAK; }
	@Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_ELDER_GUARDIAN_DEATH; }
}

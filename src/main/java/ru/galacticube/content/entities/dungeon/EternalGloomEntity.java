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

/** DeeDee boss — Eternal Gloom: the strongest boss, an entity of pure darkness. */
public class EternalGloomEntity extends DungeonBossEntity {
	public EternalGloomEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w, BossBar.Color.PURPLE); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 500).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 18)
				.add(EntityAttributes.GENERIC_ARMOR, 16).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.95).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 52)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 3.5);
	}
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_WITHER_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_WITHER_HURT; }
	@Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_WITHER_DEATH; }
}

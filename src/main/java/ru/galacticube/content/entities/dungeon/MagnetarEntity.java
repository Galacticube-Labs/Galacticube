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

/** Ganymede boss — Magnetar: electromagnetic entity pulsing with magnetic energy. */
public class MagnetarEntity extends DungeonBossEntity {
	public MagnetarEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w, BossBar.Color.PURPLE); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 300).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 12)
				.add(EntityAttributes.GENERIC_ARMOR, 10).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 50)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 3.0);
	}
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.BLOCK_BEACON_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.BLOCK_ANVIL_LAND; }
}

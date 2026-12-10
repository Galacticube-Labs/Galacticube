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

/** Pluto boss — Heart Keeper: the ancient guardian of Pluto's core. */
public class HeartKeeperEntity extends DungeonBossEntity {
	public HeartKeeperEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w, BossBar.Color.PINK); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 450).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 16)
				.add(EntityAttributes.GENERIC_ARMOR, 14).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.20)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.95).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 50)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 3.0);
	}
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_WARDEN_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_WARDEN_HURT; }
	@Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_WARDEN_DEATH; }
}

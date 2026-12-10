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

/** Mercury boss — Solar Warden: crystal-fire golem powered by solar energy. */
public class SolarWardenEntity extends DungeonBossEntity {
	public SolarWardenEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w, BossBar.Color.YELLOW); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 400).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 15)
				.add(EntityAttributes.GENERIC_ARMOR, 12).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.85).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 2.5);
	}
	@Override public boolean isFireImmune() { return true; }
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_BLAZE_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.BLOCK_AMETHYST_BLOCK_HIT; }
}

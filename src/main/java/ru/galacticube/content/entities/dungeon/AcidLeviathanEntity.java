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

/** Venus boss — Acid Leviathan: massive creature from acid clouds. */
public class AcidLeviathanEntity extends DungeonBossEntity {
	public AcidLeviathanEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w, BossBar.Color.GREEN); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 500).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 20)
				.add(EntityAttributes.GENERIC_ARMOR, 10).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.85).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 2.5);
	}
	@Override public boolean isFireImmune() { return true; }
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_GHAST_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_SLIME_HURT; }
}

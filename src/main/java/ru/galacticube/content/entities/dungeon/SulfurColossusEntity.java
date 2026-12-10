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

/** Io boss — Sulfur Colossus: massive sulfur-lava beast. */
public class SulfurColossusEntity extends DungeonBossEntity {
	public SulfurColossusEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w, BossBar.Color.YELLOW); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 320).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 13)
				.add(EntityAttributes.GENERIC_ARMOR, 8).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.8).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 2.0);
	}
	@Override public boolean isFireImmune() { return true; }
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_MAGMA_CUBE_SQUISH; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_MAGMA_CUBE_HURT; }
}

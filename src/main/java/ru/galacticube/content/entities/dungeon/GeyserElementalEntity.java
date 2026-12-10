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

/** Enceladus boss — Geyser Elemental: ice-water entity born from geysers. */
public class GeyserElementalEntity extends DungeonBossEntity {
	public GeyserElementalEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w, BossBar.Color.BLUE); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 280).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 11)
				.add(EntityAttributes.GENERIC_ARMOR, 6).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.5).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 38)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 2.5);
	}
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.BLOCK_BUBBLE_COLUMN_UPWARDS_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENTITY_ELDER_GUARDIAN_HURT; }
}

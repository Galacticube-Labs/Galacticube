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

/** Miranda boss — Tectonic Titan: a stone colossus born from Miranda's fractures. */
public class TectonicTitanEntity extends DungeonBossEntity {
	public TectonicTitanEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w, BossBar.Color.WHITE); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 380).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14)
				.add(EntityAttributes.GENERIC_ARMOR, 14).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.20)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40)
				.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 3.0);
	}
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_IRON_GOLEM_REPAIR; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.BLOCK_STONE_BREAK; }
	@Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_IRON_GOLEM_DEATH; }
}

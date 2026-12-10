package ru.galacticube.content.entities.dungeon;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.world.World;

/** Rhea guard — Snow Wraith: semi-transparent ice creature. */
public class SnowWraithEntity extends DungeonGuardEntity {
	public SnowWraithEntity(EntityType<? extends HostileEntity> t, World w) { super(t, w); }
	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 45).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 9)
				.add(EntityAttributes.GENERIC_ARMOR, 4).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.26)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32);
	}
	@Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_VEX_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.BLOCK_SNOW_HIT; }
}

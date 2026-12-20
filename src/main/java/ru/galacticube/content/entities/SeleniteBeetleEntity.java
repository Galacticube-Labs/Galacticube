package ru.galacticube.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.RegistryKey;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import ru.galacticube.content.GCDimensions;

/** Moon — plated selenite beetle that skitters over regolith. */
public class SeleniteBeetleEntity extends PlanetCritterEntity {
	public SeleniteBeetleEntity(EntityType<? extends SeleniteBeetleEntity> type, World world) {
		super(type, world);
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return createCritterAttributes(0.22, 6.0);
	}

	@Override
	protected RegistryKey<World> homeWorld() {
		return GCDimensions.MOON_WORLD;
	}

	public static boolean canSpawn(EntityType<SeleniteBeetleEntity> type, ServerWorldAccess world,
			SpawnReason reason, BlockPos pos, Random random) {
		return homeSpawn(GCDimensions.MOON_WORLD, world, reason, pos, random);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_SILVERFISH_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_SILVERFISH_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_SILVERFISH_DEATH;
	}

	@Override
	public float getSoundPitch() {
		return 1.45f;
	}
}

package ru.galacticube.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.RegistryKey;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import ru.galacticube.content.GCDimensions;

/** Moon — tall thin crystal strider. Peaceful, long-legged, hops in low gravity. */
public class LunarGrazerEntity extends PlanetCritterEntity {
	public LunarGrazerEntity(EntityType<? extends LunarGrazerEntity> type, World world) {
		super(type, world);
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return createCritterAttributes(0.24, 22.0)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.2);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.isOnGround() && this.getRandom().nextInt(36) == 0) {
			this.setVelocity(this.getVelocity().x, 0.42, this.getVelocity().z);
			this.velocityModified = true;
		}
	}

	@Override
	protected RegistryKey<World> homeWorld() {
		return GCDimensions.MOON_WORLD;
	}

	public static boolean canSpawn(EntityType<LunarGrazerEntity> type, ServerWorldAccess world,
			SpawnReason reason, BlockPos pos, Random random) {
		return homeSpawn(GCDimensions.MOON_WORLD, world, reason, pos, random);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_ALLAY_AMBIENT_WITHOUT_ITEM;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_ALLAY_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_ALLAY_DEATH;
	}

	@Override
	public float getSoundPitch() {
		return 0.62f;
	}
}

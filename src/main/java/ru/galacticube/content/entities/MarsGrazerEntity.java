package ru.galacticube.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.gameplay.weather.MarsDustStormManager;

/** Mars — low wide six-legged carapace. Slow, armored, waits out dust storms. */
public class MarsGrazerEntity extends PlanetCritterEntity {
	public MarsGrazerEntity(EntityType<? extends MarsGrazerEntity> type, World world) {
		super(type, world);
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return createCritterAttributes(0.14, 36.0)
				.add(EntityAttributes.GENERIC_ARMOR, 8.0)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.7);
	}

	@Override
	protected RegistryKey<World> homeWorld() {
		return GCDimensions.MARS_WORLD;
	}

	public static boolean canSpawn(EntityType<MarsGrazerEntity> type, ServerWorldAccess world,
			SpawnReason reason, BlockPos pos, Random random) {
		return homeSpawn(GCDimensions.MARS_WORLD, world, reason, pos, random);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.getWorld() instanceof ServerWorld sw
				&& MarsDustStormManager.get(sw).isActive()
				&& this.age % 40 == 0) {
			this.getNavigation().stop();
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_TURTLE_AMBIENT_LAND;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_TURTLE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_TURTLE_DEATH;
	}

	@Override
	public float getSoundPitch() {
		return 0.68f;
	}
}

package ru.galacticube.content.entities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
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

/** Mars — ochre hare that bolts when a dust storm rises. */
public class DustHareEntity extends PlanetCritterEntity {
	public DustHareEntity(EntityType<? extends DustHareEntity> type, World world) {
		super(type, world);
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return createCritterAttributes(0.32, 8.0);
	}

	@Override
	protected RegistryKey<World> homeWorld() {
		return GCDimensions.MARS_WORLD;
	}

	public static boolean canSpawn(EntityType<DustHareEntity> type, ServerWorldAccess world,
			SpawnReason reason, BlockPos pos, Random random) {
		return homeSpawn(GCDimensions.MARS_WORLD, world, reason, pos, random);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.getWorld() instanceof ServerWorld sw
				&& MarsDustStormManager.get(sw).isActive()
				&& this.isOnGround()
				&& this.age % 18 == 0) {
			this.setVelocity(this.getVelocity().x, 0.32, this.getVelocity().z);
			this.velocityModified = true;
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_FOX_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_FOX_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_FOX_DEATH;
	}

	@Override
	public float getSoundPitch() {
		return 1.4f;
	}
}

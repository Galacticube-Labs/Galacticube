package ru.galacticube.valpha.content;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.world.Heightmap;
import ru.galacticube.valpha.ValphaMod;

public final class ValphaEntities {
	private ValphaEntities() {}

	public static final EntityType<BobEntity> BOB = Registry.register(
			Registries.ENTITY_TYPE,
			ValphaMod.id("bob"),
			FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, BobEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f))
					.trackRangeChunks(8)
					.build()
	);

	public static void register() {
		FabricDefaultAttributeRegistry.register(BOB, BobEntity.createBobAttributes());
		SpawnRestriction.register(BOB, SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn);

		// Spawn on Astra's custom biome only
		BiomeModifications.addSpawn(
				BiomeSelectors.includeByKey(
						net.minecraft.registry.RegistryKey.of(
								net.minecraft.registry.RegistryKeys.BIOME,
								ValphaMod.id("astra")
						)
				),
				SpawnGroup.CREATURE,
				BOB,
				80,
				1,
				3
		);
	}
}

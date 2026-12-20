package ru.galacticube.content.entities;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCEntities;
import ru.galacticube.content.entities.DustHareEntity;
import ru.galacticube.content.entities.LunarGrazerEntity;
import ru.galacticube.content.entities.LunarHopperEntity;
import ru.galacticube.content.entities.MarsGrazerEntity;
import ru.galacticube.content.entities.OchreSkinkEntity;
import ru.galacticube.content.entities.SeleniteBeetleEntity;

/** Fabric biome spawn + spawn restrictions for Moon/Mars surface hostiles. */
public final class PlanetHostileSpawns {
	private PlanetHostileSpawns() {}

	public static void register() {
		RegistryKey<Biome> moon = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("moon"));
		RegistryKey<Biome> mars = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("mars"));
		RegistryKey<Biome> marsIce = RegistryKey.of(RegistryKeys.BIOME, GalacticubeMod.id("mars_ice_spikes"));

		BiomeModifications.addSpawn(
				BiomeSelectors.includeByKey(moon),
				SpawnGroup.MONSTER,
				GCEntities.CRATER_WIGHT,
				90, 1, 2
		);
		BiomeModifications.addSpawn(
				BiomeSelectors.includeByKey(mars, marsIce),
				SpawnGroup.MONSTER,
				GCEntities.DUST_STALKER,
				70, 1, 2
		);

		SpawnRestriction.register(
				GCEntities.CRATER_WIGHT,
				SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				CraterWightEntity::canSpawn
		);
		SpawnRestriction.register(
				GCEntities.DUST_STALKER,
				SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				DustStalkerEntity::canSpawn
		);

		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(moon), SpawnGroup.CREATURE,
				GCEntities.LUNAR_HOPPER, 40, 1, 3);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(moon), SpawnGroup.CREATURE,
				GCEntities.SELENITE_BEETLE, 35, 1, 2);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(mars, marsIce), SpawnGroup.CREATURE,
				GCEntities.DUST_HARE, 38, 1, 3);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(mars, marsIce), SpawnGroup.CREATURE,
				GCEntities.OCHRE_SKINK, 32, 1, 2);

		SpawnRestriction.register(GCEntities.LUNAR_HOPPER, SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, LunarHopperEntity::canSpawn);
		SpawnRestriction.register(GCEntities.SELENITE_BEETLE, SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, SeleniteBeetleEntity::canSpawn);
		SpawnRestriction.register(GCEntities.DUST_HARE, SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, DustHareEntity::canSpawn);
		SpawnRestriction.register(GCEntities.OCHRE_SKINK, SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, OchreSkinkEntity::canSpawn);

		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(moon), SpawnGroup.CREATURE,
				GCEntities.LUNAR_GRAZER, 12, 1, 2);
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(mars, marsIce), SpawnGroup.CREATURE,
				GCEntities.MARS_GRAZER, 10, 1, 2);
		SpawnRestriction.register(GCEntities.LUNAR_GRAZER, SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, LunarGrazerEntity::canSpawn);
		SpawnRestriction.register(GCEntities.MARS_GRAZER, SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MarsGrazerEntity::canSpawn);
	}
}

package ru.galacticube.forge;

import net.minecraft.entity.SpawnRestriction;
import net.minecraft.world.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCEntities;
import ru.galacticube.content.entities.DustStalkerEntity;
import ru.galacticube.content.entities.CraterWightEntity;
import ru.galacticube.content.entities.DustHareEntity;
import ru.galacticube.content.entities.LunarGrazerEntity;
import ru.galacticube.content.entities.LunarHopperEntity;
import ru.galacticube.content.entities.MarsGrazerEntity;
import ru.galacticube.content.entities.OchreSkinkEntity;
import ru.galacticube.content.entities.SeleniteBeetleEntity;

/** NeoForge spawn placements for Lunar Shade / Dust Stalker (biome entries via datapack modifiers). */
@Mod.EventBusSubscriber(modid = GalacticubeMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PlanetHostileSpawnEvents {
	private PlanetHostileSpawnEvents() {}

	@SubscribeEvent
	public static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
		event.register(
				GCEntities.CRATER_WIGHT,
				SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				CraterWightEntity::canSpawn,
				SpawnPlacementRegisterEvent.Operation.OR
		);
		event.register(
				GCEntities.DUST_STALKER,
				SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				DustStalkerEntity::canSpawn,
				SpawnPlacementRegisterEvent.Operation.OR
		);
		event.register(GCEntities.LUNAR_HOPPER, SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, LunarHopperEntity::canSpawn, SpawnPlacementRegisterEvent.Operation.OR);
		event.register(GCEntities.SELENITE_BEETLE, SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, SeleniteBeetleEntity::canSpawn, SpawnPlacementRegisterEvent.Operation.OR);
		event.register(GCEntities.DUST_HARE, SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, DustHareEntity::canSpawn, SpawnPlacementRegisterEvent.Operation.OR);
		event.register(GCEntities.OCHRE_SKINK, SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, OchreSkinkEntity::canSpawn, SpawnPlacementRegisterEvent.Operation.OR);
		event.register(GCEntities.LUNAR_GRAZER, SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, LunarGrazerEntity::canSpawn, SpawnPlacementRegisterEvent.Operation.OR);
		event.register(GCEntities.MARS_GRAZER, SpawnRestriction.Location.ON_GROUND,
				Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MarsGrazerEntity::canSpawn, SpawnPlacementRegisterEvent.Operation.OR);
	}
}

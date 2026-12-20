package ru.galacticube.content;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.AshWandererEntity;
import ru.galacticube.content.entities.DustStalkerEntity;
import ru.galacticube.content.entities.InferniumEntity;
import ru.galacticube.content.entities.LunarBossEntity;
import ru.galacticube.content.entities.LunarGuardianEntity;
import ru.galacticube.content.entities.CraterWightEntity;
import ru.galacticube.content.entities.DustHareEntity;
import ru.galacticube.content.entities.LunarGrazerEntity;
import ru.galacticube.content.entities.LunarHopperEntity;
import ru.galacticube.content.entities.MarsGrazerEntity;
import ru.galacticube.content.entities.OchreSkinkEntity;
import ru.galacticube.content.entities.SeleniteBeetleEntity;
import ru.galacticube.content.entities.MummyEntity;
import ru.galacticube.content.entities.PlumeCrawlerEntity;
import ru.galacticube.content.entities.SandGolemEntity;
import ru.galacticube.content.entities.SpaceWorkerEntity;
import ru.galacticube.content.entities.dungeon.*;
import ru.galacticube.content.rocket.entity.LandingModuleEntity;
import ru.galacticube.content.rocket.entity.ParachuteCargoEntity;
import ru.galacticube.content.rocket.entity.ParachuteEntity;
import ru.galacticube.content.rocket.entity.RocketHitboxEntity;
import ru.galacticube.content.vehicle.PlanetaryRoverEntity;
import ru.galacticube.forge.ForgeRegistryCollector;

public final class GCEntities {
	private GCEntities() {}

	private static <T extends Entity> EntityType<T> reg(String path, EntityType.Builder<T> builder) {
		return ForgeRegistryCollector.register(
				Registries.ENTITY_TYPE,
				GalacticubeMod.id(path),
				builder.build(GalacticubeMod.id(path).toString())
		);
	}

	private static <T extends Entity> EntityType<T> monster(String path, EntityType.EntityFactory<T> factory, float w, float h, boolean fireImmune) {
		EntityType.Builder<T> b = EntityType.Builder.create(factory, SpawnGroup.MONSTER).setDimensions(w, h);
		if (fireImmune) b.makeFireImmune();
		return reg(path, b);
	}

	private static <T extends Entity> EntityType<T> creature(String path, EntityType.EntityFactory<T> factory, float w, float h) {
		return reg(path, EntityType.Builder.create(factory, SpawnGroup.CREATURE).setDimensions(w, h));
	}

	public static final EntityType<LunarGuardianEntity> LUNAR_GUARDIAN = monster("lunar_guardian", LunarGuardianEntity::new, 0.6f, 2.1f, false);
	public static final EntityType<LunarBossEntity> LUNAR_BOSS = monster("lunar_boss", LunarBossEntity::new, 1.35f, 3.4f, true);
	public static final EntityType<SpaceWorkerEntity> SPACE_WORKER = reg("space_worker",
			EntityType.Builder.create(SpaceWorkerEntity::new, SpawnGroup.CREATURE).setDimensions(0.8f, 2.4f));
	public static final EntityType<SandGolemEntity> SAND_GOLEM = monster("sand_golem", SandGolemEntity::new, 1.4f, 3.2f, true);
	public static final EntityType<MummyEntity> MUMMY = monster("mummy", MummyEntity::new, 0.6f, 1.95f, false);
	public static final EntityType<InferniumEntity> INFERNIUM = monster("infernium", InferniumEntity::new, 1.5f, 3.4f, true);
	public static final EntityType<AshWandererEntity> ASH_WANDERER = monster("ash_wanderer", AshWandererEntity::new, 0.6f, 1.95f, true);

	public static final EntityType<SolarWardenEntity> SOLAR_WARDEN = monster("solar_warden", SolarWardenEntity::new, 1.4f, 3.2f, true);
	public static final EntityType<CrystalDroneEntity> CRYSTAL_DRONE = monster("crystal_drone", CrystalDroneEntity::new, 0.6f, 1.95f, true);
	public static final EntityType<SulfurColossusEntity> SULFUR_COLOSSUS = monster("sulfur_colossus", SulfurColossusEntity::new, 1.5f, 3.0f, true);
	public static final EntityType<SulfurSlimeEntity> SULFUR_SLIME = monster("sulfur_slime", SulfurSlimeEntity::new, 0.6f, 1.95f, true);
	public static final EntityType<CryomancerEntity> CRYOMANCER = monster("cryomancer", CryomancerEntity::new, 1.3f, 3.0f, false);
	public static final EntityType<IcePhantomEntity> ICE_PHANTOM = monster("ice_phantom", IcePhantomEntity::new, 0.6f, 1.95f, false);
	public static final EntityType<MagnetarEntity> MAGNETAR = monster("magnetar", MagnetarEntity::new, 1.4f, 3.2f, false);
	public static final EntityType<MagneticGolemEntity> MAGNETIC_GOLEM = monster("magnetic_golem", MagneticGolemEntity::new, 0.6f, 1.95f, false);
	public static final EntityType<AncientKeeperEntity> ANCIENT_KEEPER = monster("ancient_keeper", AncientKeeperEntity::new, 1.3f, 3.0f, false);
	public static final EntityType<BoneGuardEntity> BONE_GUARD = monster("bone_guard", BoneGuardEntity::new, 0.6f, 1.95f, false);
	public static final EntityType<GeyserElementalEntity> GEYSER_ELEMENTAL = monster("geyser_elemental", GeyserElementalEntity::new, 1.3f, 3.0f, false);
	public static final EntityType<IceParasiteEntity> ICE_PARASITE = monster("ice_parasite", IceParasiteEntity::new, 0.6f, 1.5f, false);
	public static final EntityType<PlumeCrawlerEntity> PLUME_CRAWLER = monster("plume_crawler", PlumeCrawlerEntity::new, 1.2f, 0.8f, false);
	public static final EntityType<MethaneLeviathanEntity> METHANE_LEVIATHAN = monster("methane_leviathan", MethaneLeviathanEntity::new, 1.6f, 3.4f, false);
	public static final EntityType<FogWandererEntity> FOG_WANDERER = monster("fog_wanderer", FogWandererEntity::new, 0.6f, 1.95f, false);

	public static final EntityType<TectonicTitanEntity> TECTONIC_TITAN = monster("tectonic_titan", TectonicTitanEntity::new, 1.4f, 3.2f, false);
	public static final EntityType<ShardWraithEntity> SHARD_WRAITH = monster("shard_wraith", ShardWraithEntity::new, 0.6f, 1.95f, false);
	public static final EntityType<LuminescentEntity> LUMINESCENT = monster("luminescent", LuminescentEntity::new, 1.3f, 3.0f, false);
	public static final EntityType<FrostSentinelEntity> FROST_SENTINEL = monster("frost_sentinel", FrostSentinelEntity::new, 0.6f, 1.95f, false);
	public static final EntityType<CryogenEntity> CRYOGEN = monster("cryogen", CryogenEntity::new, 1.5f, 3.4f, false);
	public static final EntityType<NitrogenPhantomEntity> NITROGEN_PHANTOM = monster("nitrogen_phantom", NitrogenPhantomEntity::new, 0.6f, 1.95f, false);
	public static final EntityType<HeartKeeperEntity> HEART_KEEPER = monster("heart_keeper", HeartKeeperEntity::new, 1.5f, 3.4f, false);
	public static final EntityType<ShadowDrifterEntity> SHADOW_DRIFTER = monster("shadow_drifter", ShadowDrifterEntity::new, 0.6f, 1.95f, false);
	public static final EntityType<EternalGloomEntity> ETERNAL_GLOOM = monster("eternal_gloom", EternalGloomEntity::new, 1.6f, 3.6f, false);
	public static final EntityType<VoidParasiteEntity> VOID_PARASITE = monster("void_parasite", VoidParasiteEntity::new, 0.6f, 1.5f, false);
	public static final EntityType<DustTitanEntity> DUST_TITAN = monster("dust_titan", DustTitanEntity::new, 1.5f, 3.5f, true);
	public static final EntityType<DustDroneEntity> DUST_DRONE = monster("dust_drone", DustDroneEntity::new, 0.8f, 1.2f, true);
	public static final EntityType<AcidLeviathanEntity> ACID_LEVIATHAN = monster("acid_leviathan", AcidLeviathanEntity::new, 1.8f, 3.8f, true);
	public static final EntityType<PressureWardenEntity> PRESSURE_WARDEN = monster("pressure_warden", PressureWardenEntity::new, 0.7f, 2.2f, true);
	public static final EntityType<IceColossusEntity> ICE_COLOSSUS = monster("ice_colossus", IceColossusEntity::new, 1.5f, 3.4f, false);
	public static final EntityType<SnowWraithEntity> SNOW_WRAITH = monster("snow_wraith", SnowWraithEntity::new, 0.6f, 1.95f, false);
	public static final EntityType<PrimordialWardenEntity> PRIMORDIAL_WARDEN = monster("primordial_warden", PrimordialWardenEntity::new, 1.5f, 3.6f, false);
	public static final EntityType<StoneSentinelEntity> STONE_SENTINEL = monster("stone_sentinel", StoneSentinelEntity::new, 0.7f, 2.1f, false);
	public static final EntityType<AtmosphericLeviathanEntity> ATMOSPHERIC_LEVIATHAN = monster("atmospheric_leviathan", AtmosphericLeviathanEntity::new, 1.6f, 3.2f, false);
	public static final EntityType<GasSpiritEntity> GAS_SPIRIT = monster("gas_spirit", GasSpiritEntity::new, 0.6f, 1.8f, false);
	public static final EntityType<AbyssalHorrorEntity> ABYSSAL_HORROR = monster("abyssal_horror", AbyssalHorrorEntity::new, 1.5f, 3.5f, false);
	public static final EntityType<VoidWardenEntity> VOID_WARDEN = monster("void_warden", VoidWardenEntity::new, 0.7f, 2.0f, false);
	public static final EntityType<AsteroidGolemEntity> ASTEROID_GOLEM = monster("asteroid_golem", AsteroidGolemEntity::new, 1.4f, 3.2f, false);
	public static final EntityType<RockDroneEntity> ROCK_DRONE = monster("rock_drone", RockDroneEntity::new, 0.6f, 1.0f, false);
	public static final EntityType<MeteoriteLeviathanEntity> METEORITE_LEVIATHAN = monster("meteorite_leviathan", MeteoriteLeviathanEntity::new, 2.0f, 4.0f, false);
	public static final EntityType<SpacePirateEntity> SPACE_PIRATE = monster("space_pirate", SpacePirateEntity::new, 0.6f, 1.95f, false);
	public static final EntityType<StellarDevastatorEntity> STELLAR_DEVASTATOR = monster("stellar_devastator", StellarDevastatorEntity::new, 1.6f, 3.6f, true);
	public static final EntityType<AlienDroneEntity> ALIEN_DRONE = monster("alien_drone", AlienDroneEntity::new, 0.7f, 2.0f, false);
	public static final EntityType<AbyssalKrakenEntity> ABYSSAL_KRAKEN = monster("abyssal_kraken", AbyssalKrakenEntity::new, 1.8f, 3.8f, false);
	public static final EntityType<WaterSpiritEntity> WATER_SPIRIT = monster("water_spirit", WaterSpiritEntity::new, 0.6f, 1.8f, false);

	public static final EntityType<RocketHitboxEntity> ROCKET_HITBOX = reg("rocket_hitbox_entity",
			EntityType.Builder.create(RocketHitboxEntity::new, SpawnGroup.MISC).setDimensions(2.0f, 5.5f));

	public static final EntityType<LandingModuleEntity> LANDING_MODULE = reg("landing_module",
			EntityType.Builder.create(LandingModuleEntity::new, SpawnGroup.MISC)
					.setDimensions(2.8f, 3.5f).maxTrackingRange(10).trackingTickInterval(1));

	public static final EntityType<ParachuteEntity> PARACHUTE = reg("parachute",
			EntityType.Builder.create(ParachuteEntity::new, SpawnGroup.MISC)
					.setDimensions(1.8f, 3.2f).maxTrackingRange(10).trackingTickInterval(1));

	public static final EntityType<ParachuteCargoEntity> PARACHUTE_CARGO = reg("parachute_cargo",
			EntityType.Builder.create(ParachuteCargoEntity::new, SpawnGroup.MISC)
					.setDimensions(1.2f, 2.2f).maxTrackingRange(10).trackingTickInterval(1));

	public static final EntityType<PlanetaryRoverEntity> PLANETARY_ROVER = reg("planetary_rover",
			EntityType.Builder.create(PlanetaryRoverEntity::new, SpawnGroup.MISC)
					.setDimensions(
							2.4f * PlanetaryRoverEntity.MODEL_SCALE,
							1.5f * PlanetaryRoverEntity.MODEL_SCALE)
					.maxTrackingRange(10).trackingTickInterval(1));

	public static final EntityType<ru.galacticube.content.vehicle.RoverCargoTrailerEntity> ROVER_CARGO_TRAILER = reg("rover_cargo_trailer",
			EntityType.Builder.create(ru.galacticube.content.vehicle.RoverCargoTrailerEntity::new, SpawnGroup.MISC)
					.setDimensions(1.6f, 1.1f)
					.maxTrackingRange(10).trackingTickInterval(3));

	public static final EntityType<CraterWightEntity> CRATER_WIGHT = monster("crater_wight", CraterWightEntity::new, 1.7f, 1.45f, false);
	public static final EntityType<DustStalkerEntity> DUST_STALKER = monster("dust_stalker", DustStalkerEntity::new, 1.35f, 1.2f, false);

	public static final EntityType<LunarHopperEntity> LUNAR_HOPPER = creature("lunar_hopper", LunarHopperEntity::new, 0.55f, 0.7f);
	public static final EntityType<SeleniteBeetleEntity> SELENITE_BEETLE = creature("selenite_beetle", SeleniteBeetleEntity::new, 0.7f, 0.4f);
	public static final EntityType<DustHareEntity> DUST_HARE = creature("dust_hare", DustHareEntity::new, 0.5f, 0.7f);
	public static final EntityType<OchreSkinkEntity> OCHRE_SKINK = creature("ochre_skink", OchreSkinkEntity::new, 0.7f, 0.25f);
	public static final EntityType<LunarGrazerEntity> LUNAR_GRAZER = creature("lunar_grazer", LunarGrazerEntity::new, 0.95f, 2.45f);
	public static final EntityType<MarsGrazerEntity> MARS_GRAZER = creature("mars_grazer", MarsGrazerEntity::new, 1.9f, 1.2f);

	public static void register() {
		// Class load collects all EntityTypes into ForgeRegistryCollector.
	}

	public static void registerAttributes(EntityAttributeCreationEvent event) {
		event.put(LUNAR_GUARDIAN, LunarGuardianEntity.createLunarGuardianAttributes().build());
		event.put(LUNAR_BOSS, LunarBossEntity.createLunarBossAttributes().build());
		event.put(SPACE_WORKER, SpaceWorkerEntity.createSpaceWorkerAttributes().build());
		event.put(SAND_GOLEM, SandGolemEntity.createSandGolemAttributes().build());
		event.put(MUMMY, MummyEntity.createMummyAttributes().build());
		event.put(INFERNIUM, InferniumEntity.createInferniumAttributes().build());
		event.put(ASH_WANDERER, AshWandererEntity.createAshWandererAttributes().build());
		event.put(CRATER_WIGHT, CraterWightEntity.createAttributes().build());
		event.put(DUST_STALKER, DustStalkerEntity.createAttributes().build());
		event.put(LUNAR_HOPPER, LunarHopperEntity.createAttributes().build());
		event.put(SELENITE_BEETLE, SeleniteBeetleEntity.createAttributes().build());
		event.put(DUST_HARE, DustHareEntity.createAttributes().build());
		event.put(OCHRE_SKINK, OchreSkinkEntity.createAttributes().build());
		event.put(LUNAR_GRAZER, LunarGrazerEntity.createAttributes().build());
		event.put(MARS_GRAZER, MarsGrazerEntity.createAttributes().build());
	}
}

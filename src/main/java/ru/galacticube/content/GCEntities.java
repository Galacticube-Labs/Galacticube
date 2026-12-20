package ru.galacticube.content;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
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
import ru.galacticube.content.entities.MummyEntity;
import ru.galacticube.content.entities.OchreSkinkEntity;
import ru.galacticube.content.entities.SeleniteBeetleEntity;
import ru.galacticube.content.entities.SandGolemEntity;
import ru.galacticube.content.entities.PlumeCrawlerEntity;
import ru.galacticube.content.entities.SpaceWorkerEntity;
import ru.galacticube.content.entities.dungeon.*;
import ru.galacticube.content.rocket.entity.RocketHitboxEntity;

public final class GCEntities {
	private GCEntities() {}

	public static final EntityType<LunarGuardianEntity> LUNAR_GUARDIAN = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("lunar_guardian"),
			FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, LunarGuardianEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 2.1f))
					.build()
	);

	public static final EntityType<LunarBossEntity> LUNAR_BOSS = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("lunar_boss"),
			FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, LunarBossEntity::new)
					.dimensions(EntityDimensions.fixed(1.35f, 3.4f))
					.fireImmune()
					.build()
	);

	public static final EntityType<SpaceWorkerEntity> SPACE_WORKER = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("space_worker"),
			FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, SpaceWorkerEntity::new)
					.dimensions(EntityDimensions.fixed(0.8f, 2.4f))
					.build()
	);

	public static final EntityType<SandGolemEntity> SAND_GOLEM = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("sand_golem"),
			FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, SandGolemEntity::new)
					.dimensions(EntityDimensions.fixed(1.4f, 3.2f))
					.fireImmune()
					.build()
	);

	public static final EntityType<MummyEntity> MUMMY = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("mummy"),
			FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, MummyEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f))
					.build()
	);

	public static final EntityType<InferniumEntity> INFERNIUM = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("infernium"),
			FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, InferniumEntity::new)
					.dimensions(EntityDimensions.fixed(1.5f, 3.4f))
					.fireImmune()
					.build()
	);

	public static final EntityType<AshWandererEntity> ASH_WANDERER = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("ash_wanderer"),
			FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, AshWandererEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f))
					.fireImmune()
					.build()
	);

	// ═══ Mercury ═══
	public static final EntityType<SolarWardenEntity> SOLAR_WARDEN = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("solar_warden"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, SolarWardenEntity::new)
					.dimensions(EntityDimensions.fixed(1.4f, 3.2f)).fireImmune().build());
	public static final EntityType<CrystalDroneEntity> CRYSTAL_DRONE = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("crystal_drone"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, CrystalDroneEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f)).fireImmune().build());
	// ═══ Io ═══
	public static final EntityType<SulfurColossusEntity> SULFUR_COLOSSUS = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("sulfur_colossus"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, SulfurColossusEntity::new)
					.dimensions(EntityDimensions.fixed(1.5f, 3.0f)).fireImmune().build());
	public static final EntityType<SulfurSlimeEntity> SULFUR_SLIME = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("sulfur_slime"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, SulfurSlimeEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f)).fireImmune().build());
	// ═══ Europa ═══
	public static final EntityType<CryomancerEntity> CRYOMANCER = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("cryomancer"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, CryomancerEntity::new)
					.dimensions(EntityDimensions.fixed(1.3f, 3.0f)).build());
	public static final EntityType<IcePhantomEntity> ICE_PHANTOM = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("ice_phantom"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, IcePhantomEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());
	// ═══ Ganymede ═══
	public static final EntityType<MagnetarEntity> MAGNETAR = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("magnetar"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, MagnetarEntity::new)
					.dimensions(EntityDimensions.fixed(1.4f, 3.2f)).build());
	public static final EntityType<MagneticGolemEntity> MAGNETIC_GOLEM = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("magnetic_golem"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, MagneticGolemEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());
	// ═══ Callisto ═══
	public static final EntityType<AncientKeeperEntity> ANCIENT_KEEPER = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("ancient_keeper"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, AncientKeeperEntity::new)
					.dimensions(EntityDimensions.fixed(1.3f, 3.0f)).build());
	public static final EntityType<BoneGuardEntity> BONE_GUARD = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("bone_guard"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, BoneGuardEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());
	// ═══ Enceladus ═══
	public static final EntityType<GeyserElementalEntity> GEYSER_ELEMENTAL = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("geyser_elemental"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, GeyserElementalEntity::new)
					.dimensions(EntityDimensions.fixed(1.3f, 3.0f)).build());
	public static final EntityType<IceParasiteEntity> ICE_PARASITE = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("ice_parasite"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, IceParasiteEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.5f)).build());
	public static final EntityType<PlumeCrawlerEntity> PLUME_CRAWLER = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("plume_crawler"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, PlumeCrawlerEntity::new)
					.dimensions(EntityDimensions.fixed(1.2f, 0.8f)).build());
	// ═══ Titan ═══
	public static final EntityType<MethaneLeviathanEntity> METHANE_LEVIATHAN = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("methane_leviathan"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, MethaneLeviathanEntity::new)
					.dimensions(EntityDimensions.fixed(1.6f, 3.4f)).build());
	public static final EntityType<FogWandererEntity> FOG_WANDERER = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("fog_wanderer"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, FogWandererEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());

	// ═══ Miranda ═══
	public static final EntityType<TectonicTitanEntity> TECTONIC_TITAN = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("tectonic_titan"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, TectonicTitanEntity::new)
					.dimensions(EntityDimensions.fixed(1.4f, 3.2f)).build());
	public static final EntityType<ShardWraithEntity> SHARD_WRAITH = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("shard_wraith"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, ShardWraithEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());
	// ═══ Ariel ═══
	public static final EntityType<LuminescentEntity> LUMINESCENT = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("luminescent"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, LuminescentEntity::new)
					.dimensions(EntityDimensions.fixed(1.3f, 3.0f)).build());
	public static final EntityType<FrostSentinelEntity> FROST_SENTINEL = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("frost_sentinel"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, FrostSentinelEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());
	// ═══ Triton ═══
	public static final EntityType<CryogenEntity> CRYOGEN = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("cryogen"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, CryogenEntity::new)
					.dimensions(EntityDimensions.fixed(1.5f, 3.4f)).build());
	public static final EntityType<NitrogenPhantomEntity> NITROGEN_PHANTOM = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("nitrogen_phantom"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, NitrogenPhantomEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());
	// ═══ Pluto ═══
	public static final EntityType<HeartKeeperEntity> HEART_KEEPER = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("heart_keeper"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, HeartKeeperEntity::new)
					.dimensions(EntityDimensions.fixed(1.5f, 3.4f)).build());
	public static final EntityType<ShadowDrifterEntity> SHADOW_DRIFTER = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("shadow_drifter"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, ShadowDrifterEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());
	// ═══ DeeDee ═══
	public static final EntityType<EternalGloomEntity> ETERNAL_GLOOM = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("eternal_gloom"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, EternalGloomEntity::new)
					.dimensions(EntityDimensions.fixed(1.6f, 3.6f)).build());
	public static final EntityType<VoidParasiteEntity> VOID_PARASITE = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("void_parasite"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, VoidParasiteEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.5f)).build());
	// ═══ Mars ═══
	public static final EntityType<DustTitanEntity> DUST_TITAN = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("dust_titan"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, DustTitanEntity::new)
					.dimensions(EntityDimensions.fixed(1.5f, 3.5f)).fireImmune().build());
	public static final EntityType<DustDroneEntity> DUST_DRONE = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("dust_drone"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, DustDroneEntity::new)
					.dimensions(EntityDimensions.fixed(0.8f, 1.2f)).fireImmune().build());
	// ═══ Venus ═══
	public static final EntityType<AcidLeviathanEntity> ACID_LEVIATHAN = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("acid_leviathan"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, AcidLeviathanEntity::new)
					.dimensions(EntityDimensions.fixed(1.8f, 3.8f)).fireImmune().build());
	public static final EntityType<PressureWardenEntity> PRESSURE_WARDEN = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("pressure_warden"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, PressureWardenEntity::new)
					.dimensions(EntityDimensions.fixed(0.7f, 2.2f)).fireImmune().build());
	// ═══ Rhea ═══
	public static final EntityType<IceColossusEntity> ICE_COLOSSUS = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("ice_colossus"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, IceColossusEntity::new)
					.dimensions(EntityDimensions.fixed(1.5f, 3.4f)).build());
	public static final EntityType<SnowWraithEntity> SNOW_WRAITH = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("snow_wraith"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, SnowWraithEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());
	// ═══ Oberon ═══
	public static final EntityType<PrimordialWardenEntity> PRIMORDIAL_WARDEN = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("primordial_warden"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, PrimordialWardenEntity::new)
					.dimensions(EntityDimensions.fixed(1.5f, 3.6f)).build());
	public static final EntityType<StoneSentinelEntity> STONE_SENTINEL = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("stone_sentinel"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, StoneSentinelEntity::new)
					.dimensions(EntityDimensions.fixed(0.7f, 2.1f)).build());
	// ═══ Titania ═══
	public static final EntityType<AtmosphericLeviathanEntity> ATMOSPHERIC_LEVIATHAN = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("atmospheric_leviathan"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, AtmosphericLeviathanEntity::new)
					.dimensions(EntityDimensions.fixed(1.6f, 3.2f)).build());
	public static final EntityType<GasSpiritEntity> GAS_SPIRIT = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("gas_spirit"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, GasSpiritEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.8f)).build());
	// ═══ Nereid ═══
	public static final EntityType<AbyssalHorrorEntity> ABYSSAL_HORROR = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("abyssal_horror"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, AbyssalHorrorEntity::new)
					.dimensions(EntityDimensions.fixed(1.5f, 3.5f)).build());
	public static final EntityType<VoidWardenEntity> VOID_WARDEN = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("void_warden"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, VoidWardenEntity::new)
					.dimensions(EntityDimensions.fixed(0.7f, 2.0f)).build());
	// ═══ Ceres ═══
	public static final EntityType<AsteroidGolemEntity> ASTEROID_GOLEM = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("asteroid_golem"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, AsteroidGolemEntity::new)
					.dimensions(EntityDimensions.fixed(1.4f, 3.2f)).build());
	public static final EntityType<RockDroneEntity> ROCK_DRONE = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("rock_drone"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, RockDroneEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.0f)).build());
	// ═══ Asteroid Belt ═══
	public static final EntityType<MeteoriteLeviathanEntity> METEORITE_LEVIATHAN = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("meteorite_leviathan"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, MeteoriteLeviathanEntity::new)
					.dimensions(EntityDimensions.fixed(2.0f, 4.0f)).build());
	public static final EntityType<SpacePirateEntity> SPACE_PIRATE = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("space_pirate"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, SpacePirateEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.95f)).build());
	// ═══ Alpha Centauri ═══
	public static final EntityType<StellarDevastatorEntity> STELLAR_DEVASTATOR = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("stellar_devastator"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, StellarDevastatorEntity::new)
					.dimensions(EntityDimensions.fixed(1.6f, 3.6f)).fireImmune().build());
	public static final EntityType<AlienDroneEntity> ALIEN_DRONE = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("alien_drone"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, AlienDroneEntity::new)
					.dimensions(EntityDimensions.fixed(0.7f, 2.0f)).build());
	// ═══ Exoplanets ═══
	public static final EntityType<AbyssalKrakenEntity> ABYSSAL_KRAKEN = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("abyssal_kraken"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, AbyssalKrakenEntity::new)
					.dimensions(EntityDimensions.fixed(1.8f, 3.8f)).build());
	public static final EntityType<WaterSpiritEntity> WATER_SPIRIT = Registry.register(Registries.ENTITY_TYPE,
			GalacticubeMod.id("water_spirit"), FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, WaterSpiritEntity::new)
					.dimensions(EntityDimensions.fixed(0.6f, 1.8f)).build());

	public static final EntityType<RocketHitboxEntity> ROCKET_HITBOX = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("rocket_hitbox_entity"),
			FabricEntityTypeBuilder.create(SpawnGroup.MISC, RocketHitboxEntity::new)
					.dimensions(EntityDimensions.fixed(2.0f, 5.5f))
					.trackRangeChunks(10)
					.trackedUpdateRate(3)
					.build()
	);

	/** Piloted descent capsule (planet arrival). */
	public static final EntityType<ru.galacticube.content.rocket.entity.LandingModuleEntity> LANDING_MODULE = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("landing_module"),
			FabricEntityTypeBuilder.create(SpawnGroup.MISC, ru.galacticube.content.rocket.entity.LandingModuleEntity::new)
					.dimensions(EntityDimensions.fixed(2.8f, 3.5f))
					.trackRangeChunks(10)
					.trackedUpdateRate(1)
					.build()
	);

	/** Earth parachute canopy. */
	public static final EntityType<ru.galacticube.content.rocket.entity.ParachuteEntity> PARACHUTE = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("parachute"),
			FabricEntityTypeBuilder.create(SpawnGroup.MISC, ru.galacticube.content.rocket.entity.ParachuteEntity::new)
					.dimensions(EntityDimensions.fixed(1.8f, 3.2f))
					.trackRangeChunks(10)
					.trackedUpdateRate(1)
					.build()
	);

	/** Cargo chest descending under its own parachute (holds packed rocket). */
	public static final EntityType<ru.galacticube.content.rocket.entity.ParachuteCargoEntity> PARACHUTE_CARGO = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("parachute_cargo"),
			FabricEntityTypeBuilder.create(SpawnGroup.MISC, ru.galacticube.content.rocket.entity.ParachuteCargoEntity::new)
					.dimensions(EntityDimensions.fixed(1.2f, 2.2f))
					.trackRangeChunks(10)
					.trackedUpdateRate(1)
					.build()
	);

	/** Craftable surface rover (2 seats). */
	public static final EntityType<ru.galacticube.content.vehicle.PlanetaryRoverEntity> PLANETARY_ROVER = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("planetary_rover"),
			FabricEntityTypeBuilder.create(SpawnGroup.MISC, ru.galacticube.content.vehicle.PlanetaryRoverEntity::new)
					.dimensions(EntityDimensions.fixed(
							2.4f * ru.galacticube.content.vehicle.PlanetaryRoverEntity.MODEL_SCALE,
							1.5f * ru.galacticube.content.vehicle.PlanetaryRoverEntity.MODEL_SCALE))
					.trackRangeChunks(10)
					.trackedUpdateRate(1)
					.build()
	);

	/** Towable storage trailer for the Planetary Rover. */
	public static final EntityType<ru.galacticube.content.vehicle.RoverCargoTrailerEntity> ROVER_CARGO_TRAILER = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("rover_cargo_trailer"),
			FabricEntityTypeBuilder.create(SpawnGroup.MISC, ru.galacticube.content.vehicle.RoverCargoTrailerEntity::new)
					.dimensions(EntityDimensions.fixed(1.6f, 1.1f))
					.trackRangeChunks(10)
					.trackedUpdateRate(1)
					.build()
	);

	/** Moon night predator — squat cratered regolith hunter. */
	public static final EntityType<CraterWightEntity> CRATER_WIGHT = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("crater_wight"),
			FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, CraterWightEntity::new)
					.dimensions(EntityDimensions.fixed(1.7f, 1.45f))
					.build()
	);

	/** Mars surface predator — hunched dust stalker. */
	public static final EntityType<DustStalkerEntity> DUST_STALKER = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("dust_stalker"),
			FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, DustStalkerEntity::new)
					.dimensions(EntityDimensions.fixed(1.35f, 1.2f))
					.build()
	);

	public static final EntityType<LunarHopperEntity> LUNAR_HOPPER = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("lunar_hopper"),
			FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, LunarHopperEntity::new)
					.dimensions(EntityDimensions.fixed(0.55f, 0.7f))
					.build()
	);
	public static final EntityType<SeleniteBeetleEntity> SELENITE_BEETLE = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("selenite_beetle"),
			FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, SeleniteBeetleEntity::new)
					.dimensions(EntityDimensions.fixed(0.7f, 0.4f))
					.build()
	);
	public static final EntityType<DustHareEntity> DUST_HARE = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("dust_hare"),
			FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, DustHareEntity::new)
					.dimensions(EntityDimensions.fixed(0.5f, 0.7f))
					.build()
	);
	public static final EntityType<OchreSkinkEntity> OCHRE_SKINK = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("ochre_skink"),
			FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, OchreSkinkEntity::new)
					.dimensions(EntityDimensions.fixed(0.7f, 0.25f))
					.build()
	);
	public static final EntityType<LunarGrazerEntity> LUNAR_GRAZER = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("lunar_grazer"),
			FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, LunarGrazerEntity::new)
					.dimensions(EntityDimensions.fixed(0.95f, 2.45f))
					.build()
	);
	public static final EntityType<MarsGrazerEntity> MARS_GRAZER = Registry.register(
			Registries.ENTITY_TYPE,
			GalacticubeMod.id("mars_grazer"),
			FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, MarsGrazerEntity::new)
					.dimensions(EntityDimensions.fixed(1.9f, 1.2f))
					.build()
	);

	public static void register() {
		FabricDefaultAttributeRegistry.register(LUNAR_GUARDIAN, LunarGuardianEntity.createLunarGuardianAttributes());
		FabricDefaultAttributeRegistry.register(LUNAR_BOSS, LunarBossEntity.createLunarBossAttributes());
		FabricDefaultAttributeRegistry.register(SPACE_WORKER, SpaceWorkerEntity.createSpaceWorkerAttributes());
		FabricDefaultAttributeRegistry.register(SAND_GOLEM, SandGolemEntity.createSandGolemAttributes());
		FabricDefaultAttributeRegistry.register(MUMMY, MummyEntity.createMummyAttributes());
		FabricDefaultAttributeRegistry.register(INFERNIUM, InferniumEntity.createInferniumAttributes());
		FabricDefaultAttributeRegistry.register(ASH_WANDERER, AshWandererEntity.createAshWandererAttributes());
		FabricDefaultAttributeRegistry.register(CRATER_WIGHT, CraterWightEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(DUST_STALKER, DustStalkerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(LUNAR_HOPPER, LunarHopperEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SELENITE_BEETLE, SeleniteBeetleEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(DUST_HARE, DustHareEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(OCHRE_SKINK, OchreSkinkEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(LUNAR_GRAZER, LunarGrazerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(MARS_GRAZER, MarsGrazerEntity.createAttributes());
		// Dungeon entities - TEMPORARILY DISABLED FOR DEBUGGING
		/*
		FabricDefaultAttributeRegistry.register(SOLAR_WARDEN, SolarWardenEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CRYSTAL_DRONE, CrystalDroneEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SULFUR_COLOSSUS, SulfurColossusEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SULFUR_SLIME, SulfurSlimeEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CRYOMANCER, CryomancerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ICE_PHANTOM, IcePhantomEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(MAGNETAR, MagnetarEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(MAGNETIC_GOLEM, MagneticGolemEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ANCIENT_KEEPER, AncientKeeperEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(BONE_GUARD, BoneGuardEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GEYSER_ELEMENTAL, GeyserElementalEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ICE_PARASITE, IceParasiteEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(PLUME_CRAWLER, PlumeCrawlerEntity.createPlumeCrawlerAttributes());
		FabricDefaultAttributeRegistry.register(METHANE_LEVIATHAN, MethaneLeviathanEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(FOG_WANDERER, FogWandererEntity.createAttributes());
		// Wave 2 dungeons
		FabricDefaultAttributeRegistry.register(TECTONIC_TITAN, TectonicTitanEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SHARD_WRAITH, ShardWraithEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(LUMINESCENT, LuminescentEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(FROST_SENTINEL, FrostSentinelEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CRYOGEN, CryogenEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(NITROGEN_PHANTOM, NitrogenPhantomEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(HEART_KEEPER, HeartKeeperEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SHADOW_DRIFTER, ShadowDrifterEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ETERNAL_GLOOM, EternalGloomEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(VOID_PARASITE, VoidParasiteEntity.createAttributes());
		// Wave 3 - Mars & Venus
		FabricDefaultAttributeRegistry.register(DUST_TITAN, DustTitanEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(DUST_DRONE, DustDroneEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ACID_LEVIATHAN, AcidLeviathanEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(PRESSURE_WARDEN, PressureWardenEntity.createAttributes());
		// Wave 4 - More moons
		FabricDefaultAttributeRegistry.register(ICE_COLOSSUS, IceColossusEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SNOW_WRAITH, SnowWraithEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(PRIMORDIAL_WARDEN, PrimordialWardenEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(STONE_SENTINEL, StoneSentinelEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ATMOSPHERIC_LEVIATHAN, AtmosphericLeviathanEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GAS_SPIRIT, GasSpiritEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ABYSSAL_HORROR, AbyssalHorrorEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(VOID_WARDEN, VoidWardenEntity.createAttributes());
		// Wave 5 - Dwarf planets & asteroid belt
		FabricDefaultAttributeRegistry.register(ASTEROID_GOLEM, AsteroidGolemEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ROCK_DRONE, RockDroneEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(METEORITE_LEVIATHAN, MeteoriteLeviathanEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SPACE_PIRATE, SpacePirateEntity.createAttributes());
		// Wave 6 - Interstellar
		FabricDefaultAttributeRegistry.register(STELLAR_DEVASTATOR, StellarDevastatorEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ALIEN_DRONE, AlienDroneEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ABYSSAL_KRAKEN, AbyssalKrakenEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(WATER_SPIRIT, WaterSpiritEntity.createAttributes());
		*/
	}
}







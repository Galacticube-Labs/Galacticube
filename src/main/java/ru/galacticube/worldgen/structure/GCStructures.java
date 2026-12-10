package ru.galacticube.worldgen.structure;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.world.gen.structure.StructureType;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.worldgen.structure.dungeon.*;

public final class GCStructures {
	private GCStructures() {}

	public static StructureType<LunarDungeonStructure> LUNAR_DUNGEON_TYPE;
	public static StructureType<WorkerOutpostStructure> WORKER_OUTPOST_TYPE;
	public static StructureType<CrashedProbeStructure> CRASHED_PROBE_TYPE;
	public static StructureType<SpaceStationStructure> SPACE_STATION_TYPE;
	public static StructureType<LunarStationStructure> LUNAR_STATION_TYPE;
	public static StructureType<MarsPyramidStructure> MARS_PYRAMID_TYPE;
	public static StructureType<VenusCitadelStructure> VENUS_CITADEL_TYPE;
	public static StructureType<AbandonedLunarBaseStructure> ABANDONED_LUNAR_BASE_TYPE;
	public static StructureType<AbandonedMarsOutpostStructure> ABANDONED_MARS_OUTPOST_TYPE;
	public static StructureType<MarsWeatherStationStructure> MARS_WEATHER_STATION_TYPE;
	public static StructureType<MarsMannedWeatherStationStructure> MARS_MANNED_WEATHER_STATION_TYPE;
	public static StructureType<MarsDustArenaStructure> MARS_DUST_ARENA_TYPE;
	public static StructureType<MercuryResearchStationStructure> MERCURY_RESEARCH_STATION_TYPE;
	public static StructureType<AbandonedMercuryOutpostStructure> ABANDONED_MERCURY_OUTPOST_TYPE;
	public static StructureType<SolarObservatoryStructure> SOLAR_OBSERVATORY_TYPE;
	public static StructureType<MercuryImpactSiteStructure> MERCURY_IMPACT_SITE_TYPE;
	public static StructureType<EnceladusPlumeOutpostStructure> ENCELADUS_PLUME_OUTPOST_TYPE;
	public static StructureType<EnceladusIceResearchHabStructure> ENCELADUS_ICE_RESEARCH_HAB_TYPE;
	public static StructureType<TitanHydrocarbonDepotStructure> TITAN_HYDROCARBON_DEPOT_TYPE;
	public static StructureType<IapetusCassiniRuinStructure> IAPETUS_CASSINI_RUIN_TYPE;
	public static StructureType<EuropaBoreholeComplexStructure> EUROPA_BOREHOLE_COMPLEX_TYPE;
	public static StructureType<EuropaCrashSiteStructure> EUROPA_CRASH_SITE_TYPE;
	public static StructureType<IoLavaCalderaStructure> IO_LAVA_CALDERA_TYPE;
	public static StructureType<IoSulfurFieldsStructure> IO_SULFUR_FIELDS_TYPE;
	public static StructureType<GanymedeFurrowComplexStructure> GANYMEDE_FURROW_COMPLEX_TYPE;
	public static StructureType<GanymedeAncientCraterStructure> GANYMEDE_ANCIENT_CRATER_TYPE;
	public static StructureType<CallistoDeepSurveyStructure> CALLISTO_DEEP_SURVEY_TYPE;
	public static StructureType<CallistoRingBasinOutpostStructure> CALLISTO_RING_BASIN_OUTPOST_TYPE;
	public static StructureType<MirandaCoronaStationStructure> MIRANDA_CORONA_STATION_TYPE;
	public static StructureType<ArielFaultOutpostStructure> ARIEL_FAULT_OUTPOST_TYPE;
	public static StructureType<ArielSurveyBeaconStructure> ARIEL_SURVEY_BEACON_TYPE;
	public static StructureType<UmbrielResearchProbeStructure> UMBRIEL_RESEARCH_PROBE_TYPE;
	public static StructureType<UmbrielScanBeaconStructure> UMBRIEL_SCAN_BEACON_TYPE;
	public static StructureType<TitaniaResearchProbeStructure> TITANIA_RESEARCH_PROBE_TYPE;
	public static StructureType<TitaniaCanyonScanStructure> TITANIA_CANYON_SCAN_TYPE;
	public static StructureType<TitaniaGeologicalArchiveStructure> TITANIA_GEOLOGICAL_ARCHIVE_TYPE;
	public static StructureType<OberonResearchProbeStructure> OBERON_RESEARCH_PROBE_TYPE;
	public static StructureType<OberonHamletScanStructure> OBERON_HAMLET_SCAN_TYPE;
	public static StructureType<OberonOthelloArchiveStructure> OBERON_OTHELLO_ARCHIVE_TYPE;
	public static StructureType<TritonResearchStationStructure> TRITON_RESEARCH_STATION_TYPE;
	public static StructureType<TritonCryovolcanicSiteStructure> TRITON_CRYOVOLCANIC_SITE_TYPE;
	public static StructureType<TritonAbandonedProbeStructure> TRITON_ABANDONED_PROBE_TYPE;
	public static StructureType<TritonGeologicalArchiveStructure> TRITON_GEOLOGICAL_ARCHIVE_TYPE;
	public static StructureType<NereidSurveyStationStructure> NEREID_SURVEY_STATION_TYPE;
	public static StructureType<NereidImpactSiteStructure> NEREID_IMPACT_SITE_TYPE;
	public static StructureType<NereidResearchProbeStructure> NEREID_RESEARCH_PROBE_TYPE;
	public static StructureType<NereidGeologicalArchiveStructure> NEREID_GEOLOGICAL_ARCHIVE_TYPE;
	public static StructureType<CeresGeologicalStationStructure> CERES_GEOLOGICAL_STATION_TYPE;
	public static StructureType<CeresOccatorOutpostStructure> CERES_OCCATOR_OUTPOST_TYPE;
	public static StructureType<DeedeeExpeditionCampStructure> DEEDEE_EXPEDITION_CAMP_TYPE;
	public static StructureType<DeedeeVoidSpireStructure> DEEDEE_VOID_SPIRE_TYPE;
	// Dungeon structures
	public static StructureType<MercuryCryptStructure> MERCURY_CRYPT_TYPE;
	public static StructureType<IoForgeStructure> IO_FORGE_TYPE;
	public static StructureType<EuropaTempleStructure> EUROPA_TEMPLE_TYPE;
	public static StructureType<GanymedeFortStructure> GANYMEDE_FORT_TYPE;
	public static StructureType<CallistoTombStructure> CALLISTO_TOMB_TYPE;
	public static StructureType<EnceladusLabyrinthStructure> ENCELADUS_LAB_TYPE;
	public static StructureType<TitanCitadelStructure> TITAN_CITADEL_TYPE;
	// Wave 2 dungeons
	public static StructureType<MirandaAbyssStructure> MIRANDA_ABYSS_TYPE;
	public static StructureType<ArielBastionStructure> ARIEL_BASTION_TYPE;
	public static StructureType<TritonCryptStructure> TRITON_CRYPT_TYPE;
	public static StructureType<PlutoHeartStructure> PLUTO_HEART_TYPE;
	public static StructureType<DeedeeAbyssStructure> DEEDEE_ABYSS_TYPE;
	/** 2.1 data-driven sites (Proxima + Alpha Centauri outposts). */
	public static StructureType<SiteStructure> SITE_TYPE;

	public static void register() {
		// Register structure pieces first (required for structures)
		GCStructurePieces.register();
		ru.galacticube.worldgen.structure.dungeon.GCStructurePieces.register();

		// Register structure types
		LUNAR_DUNGEON_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("lunar_dungeon"), () -> LunarDungeonStructure.CODEC);
		WORKER_OUTPOST_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("worker_outpost"), () -> WorkerOutpostStructure.CODEC);
		CRASHED_PROBE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("crashed_probe"), () -> CrashedProbeStructure.CODEC);
		SPACE_STATION_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("space_station"), () -> SpaceStationStructure.CODEC);
		LUNAR_STATION_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("lunar_station"), () -> LunarStationStructure.CODEC);
		MARS_PYRAMID_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("mars_pyramid"), () -> MarsPyramidStructure.CODEC);
		VENUS_CITADEL_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("venus_citadel"), () -> VenusCitadelStructure.CODEC);
		ABANDONED_LUNAR_BASE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("abandoned_lunar_base"), () -> AbandonedLunarBaseStructure.CODEC);
		ABANDONED_MARS_OUTPOST_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("abandoned_mars_outpost"), () -> AbandonedMarsOutpostStructure.CODEC);
		MARS_WEATHER_STATION_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("mars_weather_station"), () -> MarsWeatherStationStructure.CODEC);
		MARS_MANNED_WEATHER_STATION_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("mars_manned_weather_station"), () -> MarsMannedWeatherStationStructure.CODEC);
		MARS_DUST_ARENA_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("mars_dust_arena"), () -> MarsDustArenaStructure.CODEC);
		MERCURY_RESEARCH_STATION_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("mercury_research_station"), () -> MercuryResearchStationStructure.CODEC);
		ABANDONED_MERCURY_OUTPOST_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("abandoned_mercury_outpost"), () -> AbandonedMercuryOutpostStructure.CODEC);
		SOLAR_OBSERVATORY_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("solar_observatory"), () -> SolarObservatoryStructure.CODEC);
		MERCURY_IMPACT_SITE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("mercury_impact_site"), () -> MercuryImpactSiteStructure.CODEC);
		ENCELADUS_PLUME_OUTPOST_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("enceladus_plume_outpost"), () -> EnceladusPlumeOutpostStructure.CODEC);
		ENCELADUS_ICE_RESEARCH_HAB_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("enceladus_ice_research_hab"), () -> EnceladusIceResearchHabStructure.CODEC);
		TITAN_HYDROCARBON_DEPOT_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("titan_hydrocarbon_depot"), () -> TitanHydrocarbonDepotStructure.CODEC);
		IAPETUS_CASSINI_RUIN_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("iapetus_cassini_ruin"), () -> IapetusCassiniRuinStructure.CODEC);
		EUROPA_BOREHOLE_COMPLEX_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("europa_borehole_complex"), () -> EuropaBoreholeComplexStructure.CODEC);
		EUROPA_CRASH_SITE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("europa_crash_site"), () -> EuropaCrashSiteStructure.CODEC);
		IO_LAVA_CALDERA_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("io_lava_caldera"), () -> IoLavaCalderaStructure.CODEC);
		IO_SULFUR_FIELDS_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("io_sulfur_fields"), () -> IoSulfurFieldsStructure.CODEC);
		GANYMEDE_FURROW_COMPLEX_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("ganymede_furrow_complex"), () -> GanymedeFurrowComplexStructure.CODEC);
		GANYMEDE_ANCIENT_CRATER_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("ganymede_ancient_crater"), () -> GanymedeAncientCraterStructure.CODEC);
		CALLISTO_DEEP_SURVEY_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("callisto_deep_survey"), () -> CallistoDeepSurveyStructure.CODEC);
		CALLISTO_RING_BASIN_OUTPOST_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("callisto_ring_basin_outpost"), () -> CallistoRingBasinOutpostStructure.CODEC);
		MIRANDA_CORONA_STATION_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("miranda_corona_station"), () -> MirandaCoronaStationStructure.CODEC);
		ARIEL_FAULT_OUTPOST_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("ariel_fault_outpost"), () -> ArielFaultOutpostStructure.CODEC);
		ARIEL_SURVEY_BEACON_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("ariel_survey_beacon"), () -> ArielSurveyBeaconStructure.CODEC);
		UMBRIEL_RESEARCH_PROBE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("umbriel_research_probe"), () -> UmbrielResearchProbeStructure.CODEC);
		UMBRIEL_SCAN_BEACON_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("umbriel_scan_beacon"), () -> UmbrielScanBeaconStructure.CODEC);
		TITANIA_RESEARCH_PROBE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("titania_research_probe"), () -> TitaniaResearchProbeStructure.CODEC);
		TITANIA_CANYON_SCAN_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("titania_canyon_scan"), () -> TitaniaCanyonScanStructure.CODEC);
		TITANIA_GEOLOGICAL_ARCHIVE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("titania_geological_archive"), () -> TitaniaGeologicalArchiveStructure.CODEC);
		OBERON_RESEARCH_PROBE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("oberon_research_probe"), () -> OberonResearchProbeStructure.CODEC);
		OBERON_HAMLET_SCAN_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("oberon_hamlet_scan"), () -> OberonHamletScanStructure.CODEC);
		OBERON_OTHELLO_ARCHIVE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("oberon_othello_archive"), () -> OberonOthelloArchiveStructure.CODEC);
		TRITON_RESEARCH_STATION_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("triton_research_station"), () -> TritonResearchStationStructure.CODEC);
		TRITON_CRYOVOLCANIC_SITE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("triton_cryovolcanic_site"), () -> TritonCryovolcanicSiteStructure.CODEC);
		TRITON_ABANDONED_PROBE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("triton_abandoned_probe"), () -> TritonAbandonedProbeStructure.CODEC);
		TRITON_GEOLOGICAL_ARCHIVE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("triton_geological_archive"), () -> TritonGeologicalArchiveStructure.CODEC);
		NEREID_SURVEY_STATION_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("nereid_survey_station"), () -> NereidSurveyStationStructure.CODEC);
		NEREID_IMPACT_SITE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("nereid_impact_site"), () -> NereidImpactSiteStructure.CODEC);
		NEREID_RESEARCH_PROBE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("nereid_research_probe"), () -> NereidResearchProbeStructure.CODEC);
		NEREID_GEOLOGICAL_ARCHIVE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("nereid_geological_archive"), () -> NereidGeologicalArchiveStructure.CODEC);
		CERES_GEOLOGICAL_STATION_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("ceres_geological_station"), () -> CeresGeologicalStationStructure.CODEC);
		CERES_OCCATOR_OUTPOST_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("ceres_occator_outpost"), () -> CeresOccatorOutpostStructure.CODEC);
		DEEDEE_EXPEDITION_CAMP_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("deedee_expedition_camp"), () -> DeedeeExpeditionCampStructure.CODEC);
		DEEDEE_VOID_SPIRE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("deedee_void_spire"), () -> DeedeeVoidSpireStructure.CODEC);
		// Dungeons
		MERCURY_CRYPT_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("mercury_crypt"), () -> MercuryCryptStructure.CODEC);
		IO_FORGE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("io_forge"), () -> IoForgeStructure.CODEC);
		EUROPA_TEMPLE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("europa_temple"), () -> EuropaTempleStructure.CODEC);
		GANYMEDE_FORT_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("ganymede_fort"), () -> GanymedeFortStructure.CODEC);
		CALLISTO_TOMB_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("callisto_tomb"), () -> CallistoTombStructure.CODEC);
		ENCELADUS_LAB_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("enceladus_lab"), () -> EnceladusLabyrinthStructure.CODEC);
		TITAN_CITADEL_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("titan_citadel"), () -> TitanCitadelStructure.CODEC);
		// Wave 2
		MIRANDA_ABYSS_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("miranda_abyss"), () -> MirandaAbyssStructure.CODEC);
		ARIEL_BASTION_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("ariel_bastion"), () -> ArielBastionStructure.CODEC);
		TRITON_CRYPT_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("triton_crypt"), () -> TritonCryptStructure.CODEC);
		PLUTO_HEART_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("pluto_heart"), () -> PlutoHeartStructure.CODEC);
		DEEDEE_ABYSS_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("deedee_abyss"), () -> DeedeeAbyssStructure.CODEC);
		SITE_TYPE = Registry.register(Registries.STRUCTURE_TYPE, GalacticubeMod.id("site"), () -> SiteStructure.CODEC);
	}
}


package ru.galacticube.worldgen.structure;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.structure.StructurePieceType;
import ru.galacticube.GalacticubeMod;

public final class GCStructurePieces {
	private GCStructurePieces() {}

	public static StructurePieceType LUNAR_DUNGEON_PIECE;
	public static StructurePieceType WORKER_OUTPOST_PIECE;
	public static StructurePieceType CRASHED_PROBE_PIECE;
	public static StructurePieceType SPACE_STATION_PIECE;
	public static StructurePieceType LUNAR_STATION_PIECE;
	public static StructurePieceType MARS_PYRAMID_PIECE;
	public static StructurePieceType VENUS_CITADEL_PIECE;
	public static StructurePieceType ABANDONED_LUNAR_BASE_PIECE;
	public static StructurePieceType ABANDONED_MARS_OUTPOST_PIECE;
	public static StructurePieceType MARS_WEATHER_STATION_PIECE;
	public static StructurePieceType MARS_MANNED_WEATHER_STATION_PIECE;
	public static StructurePieceType MARS_DUST_ARENA_PIECE;
	public static StructurePieceType MERCURY_RESEARCH_STATION_PIECE;
	public static StructurePieceType ABANDONED_MERCURY_OUTPOST_PIECE;
	public static StructurePieceType SOLAR_OBSERVATORY_PIECE;
	public static StructurePieceType MERCURY_IMPACT_SITE_PIECE;
	public static StructurePieceType ENCELADUS_PLUME_OUTPOST_PIECE;
	public static StructurePieceType ENCELADUS_ICE_RESEARCH_HAB_PIECE;
	public static StructurePieceType TITAN_HYDROCARBON_DEPOT_PIECE;
	public static StructurePieceType IAPETUS_CASSINI_RUIN_PIECE;
	public static StructurePieceType EUROPA_BOREHOLE_COMPLEX_PIECE;
	public static StructurePieceType EUROPA_CRASH_SITE_PIECE;
	public static StructurePieceType IO_LAVA_CALDERA_PIECE;
	public static StructurePieceType IO_SULFUR_FIELDS_PIECE;
	public static StructurePieceType GANYMEDE_FURROW_COMPLEX_PIECE;
	public static StructurePieceType GANYMEDE_ANCIENT_CRATER_PIECE;
	public static StructurePieceType CALLISTO_DEEP_SURVEY_PIECE;
	public static StructurePieceType CALLISTO_RING_BASIN_OUTPOST_PIECE;
	public static StructurePieceType MIRANDA_CORONA_STATION_PIECE;
	public static StructurePieceType ARIEL_FAULT_OUTPOST_PIECE;
	public static StructurePieceType ARIEL_SURVEY_BEACON_PIECE;
	public static StructurePieceType UMBRIEL_RESEARCH_PROBE_PIECE;
	public static StructurePieceType UMBRIEL_SCAN_BEACON_PIECE;
	public static StructurePieceType TITANIA_RESEARCH_PROBE_PIECE;
	public static StructurePieceType TITANIA_CANYON_SCAN_PIECE;
	public static StructurePieceType TITANIA_GEOLOGICAL_ARCHIVE_PIECE;
	public static StructurePieceType OBERON_RESEARCH_PROBE_PIECE;
	public static StructurePieceType OBERON_HAMLET_SCAN_PIECE;
	public static StructurePieceType OBERON_OTHELLO_ARCHIVE_PIECE;
	public static StructurePieceType TRITON_RESEARCH_STATION_PIECE;
	public static StructurePieceType TRITON_CRYOVOLCANIC_SITE_PIECE;
	public static StructurePieceType TRITON_ABANDONED_PROBE_PIECE;
	public static StructurePieceType TRITON_GEOLOGICAL_ARCHIVE_PIECE;
	public static StructurePieceType NEREID_SURVEY_STATION_PIECE;
	public static StructurePieceType NEREID_IMPACT_SITE_PIECE;
	public static StructurePieceType NEREID_RESEARCH_PROBE_PIECE;
	public static StructurePieceType NEREID_GEOLOGICAL_ARCHIVE_PIECE;
	public static StructurePieceType CERES_GEOLOGICAL_STATION_PIECE;
	public static StructurePieceType CERES_OCCATOR_OUTPOST_PIECE;
	public static StructurePieceType DEEDEE_EXPEDITION_CAMP_PIECE;
	public static StructurePieceType DEEDEE_VOID_SPIRE_PIECE;
	public static StructurePieceType SITE_PIECE;

	public static void register() {
		LUNAR_DUNGEON_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("lunar_dungeon_piece"),
				(context, nbt) -> new LunarDungeonStructure.LunarDungeonPiece(context.structureTemplateManager(), nbt)
		);

		WORKER_OUTPOST_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("worker_outpost_piece"),
				(context, nbt) -> new WorkerOutpostStructure.WorkerOutpostPiece(context.structureTemplateManager(), nbt)
		);

		CRASHED_PROBE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("crashed_probe_piece"),
				(context, nbt) -> new CrashedProbeStructure.CrashedProbePiece(context.structureTemplateManager(), nbt)
		);

		SPACE_STATION_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("space_station_piece"),
				(context, nbt) -> new SpaceStationStructure.SpaceStationPiece(context.structureTemplateManager(), nbt)
		);

		LUNAR_STATION_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("lunar_station_piece"),
				(context, nbt) -> new LunarStationStructure.LunarStationPiece(context.structureTemplateManager(), nbt)
		);

		MARS_PYRAMID_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("mars_pyramid_piece"),
				(context, nbt) -> new MarsPyramidStructure.MarsPyramidPiece(context.structureTemplateManager(), nbt)
		);

		VENUS_CITADEL_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("venus_citadel_piece"),
				(context, nbt) -> new VenusCitadelStructure.VenusCitadelPiece(context.structureTemplateManager(), nbt)
		);

		ABANDONED_LUNAR_BASE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("abandoned_lunar_base_piece"),
				(context, nbt) -> new AbandonedLunarBaseStructure.AbandonedLunarBasePiece(context.structureTemplateManager(), nbt)
		);

		ABANDONED_MARS_OUTPOST_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("abandoned_mars_outpost_piece"),
				(context, nbt) -> new AbandonedMarsOutpostStructure.AbandonedMarsOutpostPiece(context.structureTemplateManager(), nbt)
		);

		MARS_WEATHER_STATION_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("mars_weather_station_piece"),
				(context, nbt) -> new MarsWeatherStationStructure.MarsWeatherStationPiece(context.structureTemplateManager(), nbt)
		);

		MARS_MANNED_WEATHER_STATION_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("mars_manned_weather_station_piece"),
				(context, nbt) -> new MarsMannedWeatherStationStructure.MarsMannedWeatherStationPiece(context.structureTemplateManager(), nbt)
		);

		MARS_DUST_ARENA_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("mars_dust_arena_piece"),
				(context, nbt) -> new MarsDustArenaStructure.MarsDustArenaPiece(context.structureTemplateManager(), nbt)
		);

		MERCURY_RESEARCH_STATION_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("mercury_research_station_piece"),
				(context, nbt) -> new MercuryResearchStationStructure.Piece(context.structureTemplateManager(), nbt)
		);
		ABANDONED_MERCURY_OUTPOST_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("abandoned_mercury_outpost_piece"),
				(context, nbt) -> new AbandonedMercuryOutpostStructure.Piece(context.structureTemplateManager(), nbt)
		);
		SOLAR_OBSERVATORY_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("solar_observatory_piece"),
				(context, nbt) -> new SolarObservatoryStructure.Piece(context.structureTemplateManager(), nbt)
		);
		MERCURY_IMPACT_SITE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("mercury_impact_site_piece"),
				(context, nbt) -> new MercuryImpactSiteStructure.Piece(context.structureTemplateManager(), nbt)
		);
		ENCELADUS_PLUME_OUTPOST_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("enceladus_plume_outpost_piece"),
				(context, nbt) -> new EnceladusPlumeOutpostStructure.Piece(context.structureTemplateManager(), nbt)
		);
		ENCELADUS_ICE_RESEARCH_HAB_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("enceladus_ice_research_hab_piece"),
				(context, nbt) -> new EnceladusIceResearchHabStructure.Piece(context.structureTemplateManager(), nbt)
		);
		TITAN_HYDROCARBON_DEPOT_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("titan_hydrocarbon_depot_piece"),
				(context, nbt) -> new TitanHydrocarbonDepotStructure.Piece(context.structureTemplateManager(), nbt)
		);
		IAPETUS_CASSINI_RUIN_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("iapetus_cassini_ruin_piece"),
				(context, nbt) -> new IapetusCassiniRuinStructure.Piece(context.structureTemplateManager(), nbt)
		);
		EUROPA_BOREHOLE_COMPLEX_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("europa_borehole_complex_piece"),
				(context, nbt) -> new EuropaBoreholeComplexStructure.Piece(context.structureTemplateManager(), nbt)
		);
		EUROPA_CRASH_SITE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("europa_crash_site_piece"),
				(context, nbt) -> new EuropaCrashSiteStructure.Piece(context.structureTemplateManager(), nbt)
		);
		IO_LAVA_CALDERA_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("io_lava_caldera_piece"),
				(context, nbt) -> new IoLavaCalderaStructure.Piece(context.structureTemplateManager(), nbt)
		);
		IO_SULFUR_FIELDS_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("io_sulfur_fields_piece"),
				(context, nbt) -> new IoSulfurFieldsStructure.Piece(context.structureTemplateManager(), nbt)
		);
		GANYMEDE_FURROW_COMPLEX_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("ganymede_furrow_complex_piece"),
				(context, nbt) -> new GanymedeFurrowComplexStructure.Piece(context.structureTemplateManager(), nbt)
		);
		GANYMEDE_ANCIENT_CRATER_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("ganymede_ancient_crater_piece"),
				(context, nbt) -> new GanymedeAncientCraterStructure.Piece(context.structureTemplateManager(), nbt)
		);
		CALLISTO_DEEP_SURVEY_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("callisto_deep_survey_piece"),
				(context, nbt) -> new CallistoDeepSurveyStructure.Piece(context.structureTemplateManager(), nbt)
		);
		CALLISTO_RING_BASIN_OUTPOST_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("callisto_ring_basin_outpost_piece"),
				(context, nbt) -> new CallistoRingBasinOutpostStructure.Piece(context.structureTemplateManager(), nbt)
		);
		MIRANDA_CORONA_STATION_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("miranda_corona_station_piece"),
				(context, nbt) -> new MirandaCoronaStationStructure.Piece(context.structureTemplateManager(), nbt)
		);
		ARIEL_FAULT_OUTPOST_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("ariel_fault_outpost_piece"),
				(context, nbt) -> new ArielFaultOutpostStructure.Piece(context.structureTemplateManager(), nbt)
		);
		ARIEL_SURVEY_BEACON_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("ariel_survey_beacon_piece"),
				(context, nbt) -> new ArielSurveyBeaconStructure.Piece(context.structureTemplateManager(), nbt)
		);
		UMBRIEL_RESEARCH_PROBE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("umbriel_research_probe_piece"),
				(context, nbt) -> new UmbrielResearchProbeStructure.Piece(context.structureTemplateManager(), nbt)
		);
		UMBRIEL_SCAN_BEACON_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("umbriel_scan_beacon_piece"),
				(context, nbt) -> new UmbrielScanBeaconStructure.Piece(context.structureTemplateManager(), nbt)
		);
		TITANIA_RESEARCH_PROBE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("titania_research_probe_piece"),
				(context, nbt) -> new TitaniaResearchProbeStructure.Piece(context.structureTemplateManager(), nbt)
		);
		TITANIA_CANYON_SCAN_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("titania_canyon_scan_piece"),
				(context, nbt) -> new TitaniaCanyonScanStructure.Piece(context.structureTemplateManager(), nbt)
		);
		TITANIA_GEOLOGICAL_ARCHIVE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("titania_geological_archive_piece"),
				(context, nbt) -> new TitaniaGeologicalArchiveStructure.Piece(context.structureTemplateManager(), nbt)
		);
		OBERON_RESEARCH_PROBE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("oberon_research_probe_piece"),
				(context, nbt) -> new OberonResearchProbeStructure.Piece(context.structureTemplateManager(), nbt)
		);
		OBERON_HAMLET_SCAN_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("oberon_hamlet_scan_piece"),
				(context, nbt) -> new OberonHamletScanStructure.Piece(context.structureTemplateManager(), nbt)
		);
		OBERON_OTHELLO_ARCHIVE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("oberon_othello_archive_piece"),
				(context, nbt) -> new OberonOthelloArchiveStructure.Piece(context.structureTemplateManager(), nbt)
		);
		TRITON_RESEARCH_STATION_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("triton_research_station_piece"),
				(context, nbt) -> new TritonResearchStationStructure.Piece(context.structureTemplateManager(), nbt)
		);
		TRITON_CRYOVOLCANIC_SITE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("triton_cryovolcanic_site_piece"),
				(context, nbt) -> new TritonCryovolcanicSiteStructure.Piece(context.structureTemplateManager(), nbt)
		);
		TRITON_ABANDONED_PROBE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("triton_abandoned_probe_piece"),
				(context, nbt) -> new TritonAbandonedProbeStructure.Piece(context.structureTemplateManager(), nbt)
		);
		TRITON_GEOLOGICAL_ARCHIVE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("triton_geological_archive_piece"),
				(context, nbt) -> new TritonGeologicalArchiveStructure.Piece(context.structureTemplateManager(), nbt)
		);
		NEREID_SURVEY_STATION_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("nereid_survey_station_piece"),
				(context, nbt) -> new NereidSurveyStationStructure.Piece(context.structureTemplateManager(), nbt)
		);
		NEREID_IMPACT_SITE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("nereid_impact_site_piece"),
				(context, nbt) -> new NereidImpactSiteStructure.Piece(context.structureTemplateManager(), nbt)
		);
		NEREID_RESEARCH_PROBE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("nereid_research_probe_piece"),
				(context, nbt) -> new NereidResearchProbeStructure.Piece(context.structureTemplateManager(), nbt)
		);
		NEREID_GEOLOGICAL_ARCHIVE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("nereid_geological_archive_piece"),
				(context, nbt) -> new NereidGeologicalArchiveStructure.Piece(context.structureTemplateManager(), nbt)
		);
		CERES_GEOLOGICAL_STATION_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("ceres_geological_station_piece"),
				(context, nbt) -> new CeresGeologicalStationStructure.Piece(context.structureTemplateManager(), nbt)
		);
		CERES_OCCATOR_OUTPOST_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("ceres_occator_outpost_piece"),
				(context, nbt) -> new CeresOccatorOutpostStructure.Piece(context.structureTemplateManager(), nbt)
		);
		DEEDEE_EXPEDITION_CAMP_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("deedee_expedition_camp_piece"),
				(context, nbt) -> new DeedeeExpeditionCampStructure.Piece(context.structureTemplateManager(), nbt)
		);
		DEEDEE_VOID_SPIRE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("deedee_void_spire_piece"),
				(context, nbt) -> new DeedeeVoidSpireStructure.Piece(context.structureTemplateManager(), nbt)
		);
		SITE_PIECE = Registry.register(
				Registries.STRUCTURE_PIECE,
				GalacticubeMod.id("site_piece"),
				(context, nbt) -> new SiteStructure.Piece(context.structureTemplateManager(), nbt)
		);
	}
}



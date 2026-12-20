package ru.galacticube.content;

import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.items.BatteryItem;
import ru.galacticube.content.items.OxygenTankItem;

public final class GCItems {
	private GCItems() {}

	public static final Item SPACE_HELMET = new ArmorItem(GCArmorMaterials.SPACE_SUIT, ArmorItem.Type.HELMET, new Item.Settings());
	public static final Item SPACE_PLATE = new ArmorItem(GCArmorMaterials.SPACE_SUIT, ArmorItem.Type.CHESTPLATE, new Item.Settings());
	public static final Item SPACE_LEGS = new ArmorItem(GCArmorMaterials.SPACE_SUIT, ArmorItem.Type.LEGGINGS, new Item.Settings());
	public static final Item SPACE_BOOTS = new ArmorItem(GCArmorMaterials.SPACE_SUIT, ArmorItem.Type.BOOTS, new Item.Settings());
	public static final Item RETURN_CAPSULE = new ReturnCapsuleItem(new Item.Settings().maxCount(16));
	public static final Item PARACHUTE = new ru.galacticube.content.rocket.ParachuteItem(new Item.Settings().maxCount(8));
	public static final Item PLANETARY_ROVER = new ru.galacticube.content.vehicle.PlanetaryRoverItem(new Item.Settings().maxCount(1));
	public static final Item ROVER_CARGO_TRAILER = new ru.galacticube.content.vehicle.RoverCargoTrailerItem(new Item.Settings().maxCount(1));
	/** Research journal for crossing Iapetus' bright/dark terminus. */
	public static final Item IAPETUS_RIDGE_SURVEY_LOG = new Item(new Item.Settings().maxCount(16));
	public static final Item STATION_MODULE = new ru.galacticube.content.station.StationModuleItem(new Item.Settings().maxCount(16));
	public static final Item LUNAR_BOSS_HEAD = new Item(new Item.Settings());
	
	// Lunar Iron
	public static final Item LUNAR_IRON_INGOT = new Item(new Item.Settings());
	public static final Item LUNAR_STICK = new Item(new Item.Settings());
	
	// Mars Iron
	public static final Item MARS_IRON_INGOT = new Item(new Item.Settings());
	/** Plant fiber from martian shrubs — crafting material for future recipes. */
	public static final Item MARTIAN_FIBER = new Item(new Item.Settings());
	public static final Item TURQUOISE = new Item(new Item.Settings());
	public static final Item SOLAR_CRYSTAL = new Item(new Item.Settings());
	public static final Item ANCIENT_ALLOY = new Item(new Item.Settings());

	// Global Ores Ingots
	public static final Item TITANIUM_INGOT = new Item(new Item.Settings());
	public static final Item NICKEL_INGOT = new Item(new Item.Settings());
	public static final Item URANIUM_INGOT = new Item(new Item.Settings());
	
	// Enceladus unique resource
	public static final Item ENCELADUS_ICE_CRYSTAL = new Item(new Item.Settings());
	public static final Item PLUME_SALT = new Item(new Item.Settings());
	public static final Item ORGANIC_ICE_SHARD = new Item(new Item.Settings());
	public static final Item HYDROCARBON_SLUDGE = new Item(new Item.Settings());
	public static final Item THOLINS = new Item(new Item.Settings());
	public static final Item CASSINI_REGOLITH = new Item(new Item.Settings());
	public static final Item METHANE_BUCKET = new BucketItem(GCFluids.STILL_METHANE,
			new Item.Settings().recipeRemainder(Items.BUCKET).maxCount(1));
	public static final Item CRUDE_OIL_BUCKET = new BucketItem(GCFluids.STILL_CRUDE_OIL,
			new Item.Settings().recipeRemainder(Items.BUCKET).maxCount(1));
	/** Refined rocket fuel canister — one unit fuels one launch when requireRocketFuel is on. */
	public static final Item ROCKET_FUEL = new Item(new Item.Settings().maxCount(16));

	// Mars Tech (resources system)
	public static final Item BATTERY = new BatteryItem(new Item.Settings());
	/** High-capacity pack (crafted from Energy Matrix + Battery). */
	public static final Item BATTERY_PACK = new BatteryItem(new Item.Settings(), 2500);
	public static final Item OXYGEN_TANK = new OxygenTankItem(new Item.Settings());
	/** Empty until charged next to an oxygen tank; right-click animals to equip. */
	public static final Item ANIMAL_SPACE_SUIT = new ru.galacticube.content.items.AnimalSpaceSuitItem(new Item.Settings());
	public static final Item CHEVRON_CRYSTAL = new Item(new Item.Settings());
	public static final Item ENERGY_MATRIX = new Item(new Item.Settings());
	public static final Item MIRANDA_WORKER_LOG = new Item(new Item.Settings().maxCount(16));
	/** Science survey data recovered from Ariel research sites. */
	public static final Item ARIEL_SURVEY_LOG = new Item(new Item.Settings().maxCount(16));
	public static final Item UMBRIEL_PROBE_LOG = new Item(new Item.Settings().maxCount(16));
	public static final Item UMBRIEL_SAMPLE = new Item(new Item.Settings().maxCount(64));
	/** Terrain survey data recovered from Titania research sites. */
	public static final Item TITANIA_PROBE_LOG = new Item(new Item.Settings().maxCount(16));
	/** Ice-rock sample from Titania geological archive / Messina surveys. */
	public static final Item TITANIA_SAMPLE = new Item(new Item.Settings().maxCount(64));
	/** Survey data recovered from Oberon crater expeditions. */
	public static final Item OBERON_PROBE_LOG = new Item(new Item.Settings().maxCount(16));
	/** Dark ice-rock sample from Hamlet / Othello crater floors. */
	public static final Item OBERON_SAMPLE = new Item(new Item.Settings().maxCount(64));
	/** Nitrogen frost sample from Triton geyser vents. */
	public static final Item TRITON_FROST_SAMPLE = new Item(new Item.Settings().maxCount(64));
	/** Ice shard from Triton's nitrogen plains. */
	public static final Item TRITON_ICE_SHARD = new Item(new Item.Settings().maxCount(64));
	/** Research log from Triton stations / probes. */
	public static final Item TRITON_PROBE_LOG = new Item(new Item.Settings().maxCount(16));
	/** Geological rock sample from Nereid's dark surface. */
	public static final Item NEREID_ROCK_SAMPLE = new Item(new Item.Settings().maxCount(64));
	/** Rare fragment from Nereid impact / archive sites. */
	public static final Item NEREID_ANCIENT_FRAGMENT = new Item(new Item.Settings().maxCount(64));
	/** Research journal recovered on Nereid. */
	public static final Item NEREID_RESEARCH_LOG = new Item(new Item.Settings().maxCount(16));
	/** Bright Occator salt sample from Ceres. */
	public static final Item CERES_SALT_SAMPLE = new Item(new Item.Settings().maxCount(64));
	/** Ice core drilled on Ceres geological surveys. */
	public static final Item CERES_ICE_CORE = new Item(new Item.Settings().maxCount(64));
	/** Survey log from Ceres research stations. */
	public static final Item CERES_SURVEY_LOG = new Item(new Item.Settings().maxCount(16));
	/** Dark ice sample from DeeDee crater floors / ridges. */
	public static final Item DEEDEE_ICE_SAMPLE = new Item(new Item.Settings().maxCount(64));
	/** Fragment recovered from DeeDee Abyss / void spires. */
	public static final Item DEEDEE_VOID_FRAGMENT = new Item(new Item.Settings().maxCount(64));
	/** Expedition journal from the 92 AU campaign. */
	public static final Item DEEDEE_EXPEDITION_LOG = new Item(new Item.Settings().maxCount(16));

	// Rocket schematic parts (Ship Constructor)
	public static final Item ROCKET_NOSE_CONE = new Item(new Item.Settings());
	public static final Item ROCKET_FIN = new Item(new Item.Settings());
	public static final Item ROCKET_TANK = new Item(new Item.Settings());
	public static final Item ROCKET_ENGINE = new Item(new Item.Settings());

	// Spawn eggs
	public static final Item SPACE_WORKER_SPAWN_EGG = new SpawnEggItem(GCEntities.SPACE_WORKER, 0x3a4558, 0x7ad4ff, new Item.Settings());
	public static final Item CRATER_WIGHT_SPAWN_EGG = new SpawnEggItem(GCEntities.CRATER_WIGHT, 0xb8c0cc, 0x5aa8c8, new Item.Settings());
	public static final Item DUST_STALKER_SPAWN_EGG = new SpawnEggItem(GCEntities.DUST_STALKER, 0x8a4a28, 0xd4a060, new Item.Settings());
	public static final Item LUNAR_HOPPER_SPAWN_EGG = new SpawnEggItem(GCEntities.LUNAR_HOPPER, 0xc8ccd8, 0x5ad0e0, new Item.Settings());
	public static final Item SELENITE_BEETLE_SPAWN_EGG = new SpawnEggItem(GCEntities.SELENITE_BEETLE, 0x6a7880, 0xb8d070, new Item.Settings());
	public static final Item DUST_HARE_SPAWN_EGG = new SpawnEggItem(GCEntities.DUST_HARE, 0xa86034, 0xe0c090, new Item.Settings());
	public static final Item OCHRE_SKINK_SPAWN_EGG = new SpawnEggItem(GCEntities.OCHRE_SKINK, 0xb06c30, 0xf0c850, new Item.Settings());
	public static final Item LUNAR_GRAZER_SPAWN_EGG = new SpawnEggItem(GCEntities.LUNAR_GRAZER, 0xd0d6e0, 0x4ec8e0, new Item.Settings());
	public static final Item MARS_GRAZER_SPAWN_EGG = new SpawnEggItem(GCEntities.MARS_GRAZER, 0x8a4a24, 0xd4924a, new Item.Settings());
	public static final Item MISSION_LOG = new ru.galacticube.content.items.MissionLogItem(new Item.Settings());
	
	// Lunar Iron Tools (armor replaced by specialized EVA suits)
	public static final Item LUNAR_IRON_SWORD = new SwordItem(GCToolMaterials.LUNAR_IRON, 3, -2.4f, new Item.Settings());
	public static final Item LUNAR_IRON_PICKAXE = new PickaxeItem(GCToolMaterials.LUNAR_IRON, 1, -2.8f, new Item.Settings());
	public static final Item LUNAR_IRON_AXE = new AxeItem(GCToolMaterials.LUNAR_IRON, 6.0f, -3.0f, new Item.Settings());
	public static final Item LUNAR_IRON_SHOVEL = new ShovelItem(GCToolMaterials.LUNAR_IRON, 1.5f, -3.0f, new Item.Settings());
	public static final Item LUNAR_IRON_HOE = new HoeItem(GCToolMaterials.LUNAR_IRON, -2, -1.0f, new Item.Settings());
	public static final Item LUNAR_IRON_SPEAR = new LunarIronSpearItem(new Item.Settings());

	// Thermal suit (ex-titanium armor) — Mercury / heat
	public static final Item THERMAL_HELMET = new ArmorItem(GCArmorMaterials.THERMAL_SUIT, ArmorItem.Type.HELMET, new Item.Settings());
	public static final Item THERMAL_CHESTPLATE = new ArmorItem(GCArmorMaterials.THERMAL_SUIT, ArmorItem.Type.CHESTPLATE, new Item.Settings());
	public static final Item THERMAL_LEGGINGS = new ArmorItem(GCArmorMaterials.THERMAL_SUIT, ArmorItem.Type.LEGGINGS, new Item.Settings());
	public static final Item THERMAL_BOOTS = new ArmorItem(GCArmorMaterials.THERMAL_SUIT, ArmorItem.Type.BOOTS, new Item.Settings());
	public static final Item TITANIUM_SWORD = new SwordItem(GCToolMaterials.TITANIUM, 3, -2.4f, new Item.Settings());
	public static final Item TITANIUM_PICKAXE = new PickaxeItem(GCToolMaterials.TITANIUM, 1, -2.8f, new Item.Settings());
	public static final Item TITANIUM_AXE = new AxeItem(GCToolMaterials.TITANIUM, 6.5f, -3.0f, new Item.Settings());
	public static final Item TITANIUM_SHOVEL = new ShovelItem(GCToolMaterials.TITANIUM, 1.5f, -3.0f, new Item.Settings());
	public static final Item TITANIUM_HOE = new HoeItem(GCToolMaterials.TITANIUM, -2, -1.0f, new Item.Settings());
	public static final Item TITANIUM_SPEAR = new GCSpearItem(new Item.Settings());

	// Acid suit (ex-nickel armor) — Venus
	public static final Item ACID_HELMET = new ArmorItem(GCArmorMaterials.ACID_SUIT, ArmorItem.Type.HELMET, new Item.Settings());
	public static final Item ACID_CHESTPLATE = new ArmorItem(GCArmorMaterials.ACID_SUIT, ArmorItem.Type.CHESTPLATE, new Item.Settings());
	public static final Item ACID_LEGGINGS = new ArmorItem(GCArmorMaterials.ACID_SUIT, ArmorItem.Type.LEGGINGS, new Item.Settings());
	public static final Item ACID_BOOTS = new ArmorItem(GCArmorMaterials.ACID_SUIT, ArmorItem.Type.BOOTS, new Item.Settings());
	public static final Item NICKEL_SWORD = new SwordItem(GCToolMaterials.NICKEL, 3, -2.4f, new Item.Settings());
	public static final Item NICKEL_PICKAXE = new PickaxeItem(GCToolMaterials.NICKEL, 1, -2.8f, new Item.Settings());
	public static final Item NICKEL_AXE = new AxeItem(GCToolMaterials.NICKEL, 6.0f, -3.0f, new Item.Settings());
	public static final Item NICKEL_SHOVEL = new ShovelItem(GCToolMaterials.NICKEL, 1.5f, -3.0f, new Item.Settings());
	public static final Item NICKEL_HOE = new HoeItem(GCToolMaterials.NICKEL, -2, -1.0f, new Item.Settings());
	public static final Item NICKEL_SPEAR = new GCSpearItem(new Item.Settings());

	// Cryo suit (ex-uranium armor) — Pluto
	public static final Item CRYO_HELMET = new ArmorItem(GCArmorMaterials.CRYO_SUIT, ArmorItem.Type.HELMET, new Item.Settings());
	public static final Item CRYO_CHESTPLATE = new ArmorItem(GCArmorMaterials.CRYO_SUIT, ArmorItem.Type.CHESTPLATE, new Item.Settings());
	public static final Item CRYO_LEGGINGS = new ArmorItem(GCArmorMaterials.CRYO_SUIT, ArmorItem.Type.LEGGINGS, new Item.Settings());
	public static final Item CRYO_BOOTS = new ArmorItem(GCArmorMaterials.CRYO_SUIT, ArmorItem.Type.BOOTS, new Item.Settings());
	public static final Item URANIUM_SWORD = new SwordItem(GCToolMaterials.URANIUM, 3, -2.4f, new Item.Settings());
	public static final Item URANIUM_PICKAXE = new PickaxeItem(GCToolMaterials.URANIUM, 1, -2.8f, new Item.Settings());
	public static final Item URANIUM_AXE = new AxeItem(GCToolMaterials.URANIUM, 6.8f, -3.0f, new Item.Settings());
	public static final Item URANIUM_SHOVEL = new ShovelItem(GCToolMaterials.URANIUM, 1.5f, -3.0f, new Item.Settings());
	public static final Item URANIUM_HOE = new HoeItem(GCToolMaterials.URANIUM, -2, -1.0f, new Item.Settings());
	public static final Item URANIUM_SPEAR = new GCSpearItem(new Item.Settings());

	// Flight suit (ex-lunar armor) — jetpack
	public static final Item FLIGHT_HELMET = new ArmorItem(GCArmorMaterials.FLIGHT_SUIT, ArmorItem.Type.HELMET, new Item.Settings());
	public static final Item FLIGHT_CHESTPLATE = new ArmorItem(GCArmorMaterials.FLIGHT_SUIT, ArmorItem.Type.CHESTPLATE, new Item.Settings());
	public static final Item FLIGHT_LEGGINGS = new ArmorItem(GCArmorMaterials.FLIGHT_SUIT, ArmorItem.Type.LEGGINGS, new Item.Settings());
	public static final Item FLIGHT_BOOTS = new ArmorItem(GCArmorMaterials.FLIGHT_SUIT, ArmorItem.Type.BOOTS, new Item.Settings());

	// Mars Iron Tools
	public static final Item MARS_IRON_SWORD = new SwordItem(GCToolMaterials.MARS_IRON, 3, -2.4f, new Item.Settings());
	public static final Item MARS_IRON_PICKAXE = new PickaxeItem(GCToolMaterials.MARS_IRON, 1, -2.8f, new Item.Settings());
	public static final Item MARS_IRON_AXE = new AxeItem(GCToolMaterials.MARS_IRON, 6.0f, -3.0f, new Item.Settings());
	public static final Item MARS_IRON_SHOVEL = new ShovelItem(GCToolMaterials.MARS_IRON, 1.5f, -3.0f, new Item.Settings());
	public static final Item MARS_IRON_HOE = new HoeItem(GCToolMaterials.MARS_IRON, -2, -1.0f, new Item.Settings());

	public static void register() {
		registerItem("mission_log", MISSION_LOG);
		registerItem("space_helmet", SPACE_HELMET);
		registerItem("space_plate", SPACE_PLATE);
		registerItem("space_legs", SPACE_LEGS);
		registerItem("space_boots", SPACE_BOOTS);
		registerItem("return_capsule", RETURN_CAPSULE);
		registerItem("parachute", PARACHUTE);
		registerItem("planetary_rover", PLANETARY_ROVER);
		registerItem("rover_cargo_trailer", ROVER_CARGO_TRAILER);
		registerItem("iapetus_ridge_survey_log", IAPETUS_RIDGE_SURVEY_LOG);
		registerItem("station_module", STATION_MODULE);
		registerItem("lunar_boss_head", LUNAR_BOSS_HEAD);
		
		registerItem("lunar_iron_ingot", LUNAR_IRON_INGOT);
		registerItem("lunar_stick", LUNAR_STICK);
		registerItem("mars_iron_ingot", MARS_IRON_INGOT);
		registerItem("martian_fiber", MARTIAN_FIBER);
		registerItem("turquoise", TURQUOISE);
		registerItem("solar_crystal", SOLAR_CRYSTAL);
		registerItem("ancient_alloy", ANCIENT_ALLOY);
		registerItem("titanium_ingot", TITANIUM_INGOT);
		registerItem("nickel_ingot", NICKEL_INGOT);
		registerItem("uranium_ingot", URANIUM_INGOT);
		registerItem("enceladus_ice_crystal", ENCELADUS_ICE_CRYSTAL);
		registerItem("plume_salt", PLUME_SALT);
		registerItem("organic_ice_shard", ORGANIC_ICE_SHARD);
		registerItem("hydrocarbon_sludge", HYDROCARBON_SLUDGE);
		registerItem("tholins", THOLINS);
		registerItem("methane_bucket", METHANE_BUCKET);
		registerItem("crude_oil_bucket", CRUDE_OIL_BUCKET);
		registerItem("rocket_fuel", ROCKET_FUEL);
		registerItem("cassini_regolith", CASSINI_REGOLITH);
		registerItem("battery", BATTERY);
		registerItem("battery_pack", BATTERY_PACK);
		registerItem("chevron_crystal", CHEVRON_CRYSTAL);
		registerItem("energy_matrix", ENERGY_MATRIX);
		registerItem("miranda_worker_log", MIRANDA_WORKER_LOG);
		registerItem("ariel_survey_log", ARIEL_SURVEY_LOG);
		registerItem("umbriel_probe_log", UMBRIEL_PROBE_LOG);
		registerItem("umbriel_sample", UMBRIEL_SAMPLE);
		registerItem("titania_probe_log", TITANIA_PROBE_LOG);
		registerItem("titania_sample", TITANIA_SAMPLE);
		registerItem("oberon_probe_log", OBERON_PROBE_LOG);
		registerItem("oberon_sample", OBERON_SAMPLE);
		registerItem("triton_frost_sample", TRITON_FROST_SAMPLE);
		registerItem("triton_ice_shard", TRITON_ICE_SHARD);
		registerItem("triton_probe_log", TRITON_PROBE_LOG);
		registerItem("nereid_rock_sample", NEREID_ROCK_SAMPLE);
		registerItem("nereid_ancient_fragment", NEREID_ANCIENT_FRAGMENT);
		registerItem("nereid_research_log", NEREID_RESEARCH_LOG);
		registerItem("ceres_salt_sample", CERES_SALT_SAMPLE);
		registerItem("ceres_ice_core", CERES_ICE_CORE);
		registerItem("ceres_survey_log", CERES_SURVEY_LOG);
		registerItem("deedee_ice_sample", DEEDEE_ICE_SAMPLE);
		registerItem("deedee_void_fragment", DEEDEE_VOID_FRAGMENT);
		registerItem("deedee_expedition_log", DEEDEE_EXPEDITION_LOG);
		registerItem("oxygen_tank", OXYGEN_TANK);
		registerItem("animal_space_suit", ANIMAL_SPACE_SUIT);
		registerItem("rocket_nose_cone", ROCKET_NOSE_CONE);
		registerItem("rocket_fin", ROCKET_FIN);
		registerItem("rocket_tank", ROCKET_TANK);
		registerItem("rocket_engine", ROCKET_ENGINE);
		registerItem("space_worker_spawn_egg", SPACE_WORKER_SPAWN_EGG);
		registerItem("crater_wight_spawn_egg", CRATER_WIGHT_SPAWN_EGG);
		registerItem("dust_stalker_spawn_egg", DUST_STALKER_SPAWN_EGG);
		registerItem("lunar_hopper_spawn_egg", LUNAR_HOPPER_SPAWN_EGG);
		registerItem("selenite_beetle_spawn_egg", SELENITE_BEETLE_SPAWN_EGG);
		registerItem("dust_hare_spawn_egg", DUST_HARE_SPAWN_EGG);
		registerItem("ochre_skink_spawn_egg", OCHRE_SKINK_SPAWN_EGG);
		registerItem("lunar_grazer_spawn_egg", LUNAR_GRAZER_SPAWN_EGG);
		registerItem("mars_grazer_spawn_egg", MARS_GRAZER_SPAWN_EGG);
		registerItem("lunar_iron_sword", LUNAR_IRON_SWORD);
		registerItem("lunar_iron_pickaxe", LUNAR_IRON_PICKAXE);
		registerItem("lunar_iron_axe", LUNAR_IRON_AXE);
		registerItem("lunar_iron_shovel", LUNAR_IRON_SHOVEL);
		registerItem("lunar_iron_hoe", LUNAR_IRON_HOE);
		registerItem("lunar_iron_spear", LUNAR_IRON_SPEAR);

		registerItem("thermal_helmet", THERMAL_HELMET);
		registerItem("thermal_chestplate", THERMAL_CHESTPLATE);
		registerItem("thermal_leggings", THERMAL_LEGGINGS);
		registerItem("thermal_boots", THERMAL_BOOTS);
		registerItem("titanium_sword", TITANIUM_SWORD);
		registerItem("titanium_pickaxe", TITANIUM_PICKAXE);
		registerItem("titanium_axe", TITANIUM_AXE);
		registerItem("titanium_shovel", TITANIUM_SHOVEL);
		registerItem("titanium_hoe", TITANIUM_HOE);
		registerItem("titanium_spear", TITANIUM_SPEAR);

		registerItem("acid_helmet", ACID_HELMET);
		registerItem("acid_chestplate", ACID_CHESTPLATE);
		registerItem("acid_leggings", ACID_LEGGINGS);
		registerItem("acid_boots", ACID_BOOTS);
		registerItem("nickel_sword", NICKEL_SWORD);
		registerItem("nickel_pickaxe", NICKEL_PICKAXE);
		registerItem("nickel_axe", NICKEL_AXE);
		registerItem("nickel_shovel", NICKEL_SHOVEL);
		registerItem("nickel_hoe", NICKEL_HOE);
		registerItem("nickel_spear", NICKEL_SPEAR);

		registerItem("cryo_helmet", CRYO_HELMET);
		registerItem("cryo_chestplate", CRYO_CHESTPLATE);
		registerItem("cryo_leggings", CRYO_LEGGINGS);
		registerItem("cryo_boots", CRYO_BOOTS);
		registerItem("uranium_sword", URANIUM_SWORD);
		registerItem("uranium_pickaxe", URANIUM_PICKAXE);
		registerItem("uranium_axe", URANIUM_AXE);
		registerItem("uranium_shovel", URANIUM_SHOVEL);
		registerItem("uranium_hoe", URANIUM_HOE);
		registerItem("uranium_spear", URANIUM_SPEAR);

		registerItem("flight_helmet", FLIGHT_HELMET);
		registerItem("flight_chestplate", FLIGHT_CHESTPLATE);
		registerItem("flight_leggings", FLIGHT_LEGGINGS);
		registerItem("flight_boots", FLIGHT_BOOTS);
		
		registerItem("mars_iron_sword", MARS_IRON_SWORD);
		registerItem("mars_iron_pickaxe", MARS_IRON_PICKAXE);
		registerItem("mars_iron_axe", MARS_IRON_AXE);
		registerItem("mars_iron_shovel", MARS_IRON_SHOVEL);
		registerItem("mars_iron_hoe", MARS_IRON_HOE);
	}

	private static void registerItem(String path, Item item) {
		Registry.register(Registries.ITEM, GalacticubeMod.id(path), item);
	}
}



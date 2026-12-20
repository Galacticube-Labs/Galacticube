package ru.galacticube.content;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.BlockItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.items.AnimalSpaceSuitItem;

import java.util.HashSet;
import java.util.Set;
// GCGlobes used for main tab icon (Earth desk globe)

public final class GCItemGroup {
	private GCItemGroup() {}

	public static ItemGroup MAIN;
	public static ItemGroup ROCKETS;

	private static void addUnique(ItemGroup.Entries entries, Set<Item> added, ItemConvertible item) {
		Item i = item.asItem();
		if (added.add(i)) {
			entries.add(item);
		}
	}

	public static void register() {
		MAIN = Registry.register(
				Registries.ITEM_GROUP,
				GalacticubeMod.id("main"),
				FabricItemGroup.builder()
						.displayName(Text.translatable("itemGroup.galacticube.main"))
						.icon(() -> new ItemStack(GCGlobes.EARTH))
						.entries((context, entries) -> {
							Set<Item> added = new HashSet<>();
							addUnique(entries, added, GCBlocks.LUNAR_STONE);
							addUnique(entries, added, GCBlocks.LUNAR_DUST);
							addUnique(entries, added, GCBlocks.MOON_ROCK);
							addUnique(entries, added, GCBlocks.LUNAR_BRICKS);
							addUnique(entries, added, GCBlocks.LUNAR_BRICKS_CRACKED);
							addUnique(entries, added, GCBlocks.LUNAR_BRICKS_MOSSY);
							addUnique(entries, added, GCBlocks.LUNAR_SANCTUM_CHISELED);
							addUnique(entries, added, GCBlocks.MARS_STONE);
							addUnique(entries, added, GCBlocks.MARS_DUST);
							addUnique(entries, added, GCBlocks.MARS_SNOW);
							addUnique(entries, added, GCBlocks.MARTIAN_SHRUB);
							addUnique(entries, added, GCItems.MARTIAN_FIBER);
							addUnique(entries, added, GCBlocks.MARS_IRON_ORE);
							addUnique(entries, added, GCBlocks.VENUS_STONE);
							addUnique(entries, added, GCBlocks.VENUS_DUST);
							addUnique(entries, added, GCBlocks.MERCURY_STONE);
							addUnique(entries, added, GCBlocks.MERCURY_DUST);
							addUnique(entries, added, GCBlocks.MERCURY_ICE);
							addUnique(entries, added, GCBlocks.TURQUOISE_ORE);
							addUnique(entries, added, GCBlocks.SOLAR_CRYSTAL_ORE);
							addUnique(entries, added, GCItems.TURQUOISE);
							addUnique(entries, added, GCItems.SOLAR_CRYSTAL);
							addUnique(entries, added, GCItems.ANCIENT_ALLOY);
							// Jupiter Moons
							addUnique(entries, added, GCBlocks.IO_STONE);
							addUnique(entries, added, GCBlocks.IO_DUST);
							addUnique(entries, added, GCBlocks.IO_SULFUR_YELLOW);
							addUnique(entries, added, GCBlocks.IO_SULFUR_ORANGE);
							addUnique(entries, added, GCBlocks.IO_SULFUR_DARK);
							addUnique(entries, added, GCBlocks.IO_BASALT);
							addUnique(entries, added, GCBlocks.IO_LAVA_ROCK);
							addUnique(entries, added, GCBlocks.EUROPA_STONE);
							addUnique(entries, added, GCBlocks.EUROPA_DUST);
							addUnique(entries, added, GCBlocks.EUROPA_ICE);
							addUnique(entries, added, GCBlocks.EUROPA_PACKED_ICE);
							addUnique(entries, added, GCBlocks.EUROPA_FROST);
							addUnique(entries, added, GCBlocks.EUROPA_LINEAE);
							addUnique(entries, added, GCBlocks.EUROPA_CHAOS);
							// Saturn Moons
							addUnique(entries, added, GCBlocks.TITAN_STONE);
							addUnique(entries, added, GCBlocks.TITAN_DUST);
							addUnique(entries, added, GCBlocks.TITAN_THOLINS);
							addUnique(entries, added, GCItems.METHANE_BUCKET);
							addUnique(entries, added, GCBlocks.METHANE_ICE);
							addUnique(entries, added, GCItems.THOLINS);
							addUnique(entries, added, GCItems.HYDROCARBON_SLUDGE);
							addUnique(entries, added, GCBlocks.ENCELADUS_STONE);
							addUnique(entries, added, GCBlocks.ENCELADUS_DUST);
							addUnique(entries, added, GCBlocks.ENCELADUS_ICE);
							addUnique(entries, added, GCBlocks.ENCELADUS_PACKED_ICE);
							addUnique(entries, added, GCBlocks.ENCELADUS_FROST);
							addUnique(entries, added, GCBlocks.ENCELADUS_FISSURE);
							addUnique(entries, added, GCBlocks.ENCELADUS_PLUME);
							addUnique(entries, added, GCBlocks.PLUME_SALT_ORE);
							addUnique(entries, added, GCBlocks.ORGANIC_ICE);
							addUnique(entries, added, GCItems.PLUME_SALT);
							addUnique(entries, added, GCItems.ORGANIC_ICE_SHARD);
							addUnique(entries, added, GCBlocks.IAPETUS_BRIGHT_ICE);
							addUnique(entries, added, GCBlocks.IAPETUS_DARK_REGOLITH);
							addUnique(entries, added, GCBlocks.IAPETUS_STONE);
							addUnique(entries, added, GCBlocks.IAPETUS_RIDGE_ROCK);
							addUnique(entries, added, GCBlocks.CASSINI_REGOLITH_ORE);
							addUnique(entries, added, GCItems.CASSINI_REGOLITH);
							// Uranus Moons
							addUnique(entries, added, GCBlocks.MIRANDA_STONE);
							addUnique(entries, added, GCBlocks.MIRANDA_DUST);
							addUnique(entries, added, GCBlocks.ARIEL_STONE);
							addUnique(entries, added, GCBlocks.ARIEL_DUST);
							addUnique(entries, added, GCBlocks.ARIEL_ICE);
							addUnique(entries, added, GCBlocks.ARIEL_BRIGHT_ICE);
							addUnique(entries, added, GCBlocks.UMBRIEL_STONE);
							addUnique(entries, added, GCBlocks.UMBRIEL_DUST);
							addUnique(entries, added, GCBlocks.UMBRIEL_DARK_ICE);
							addUnique(entries, added, GCBlocks.UMBRIEL_WUNDA_ICE);
							// Neptune Moons
							addUnique(entries, added, GCBlocks.TRITON_STONE);
							addUnique(entries, added, GCBlocks.TRITON_DUST);
							addUnique(entries, added, GCBlocks.TRITON_ICE);
							addUnique(entries, added, GCBlocks.TRITON_FROST);
							addUnique(entries, added, GCBlocks.TRITON_DARK_DEPOSIT);
							addUnique(entries, added, GCBlocks.TRITON_GEYSER);
							addUnique(entries, added, GCItems.TRITON_FROST_SAMPLE);
							addUnique(entries, added, GCItems.TRITON_ICE_SHARD);
							addUnique(entries, added, GCItems.TRITON_PROBE_LOG);
							addUnique(entries, added, GCBlocks.NEREID_STONE);
							addUnique(entries, added, GCBlocks.NEREID_DUST);
							addUnique(entries, added, GCItems.NEREID_ROCK_SAMPLE);
							addUnique(entries, added, GCItems.NEREID_ANCIENT_FRAGMENT);
							addUnique(entries, added, GCItems.NEREID_RESEARCH_LOG);
							// Dwarf Planets
							addUnique(entries, added, GCBlocks.PLUTO_STONE);
							addUnique(entries, added, GCBlocks.PLUTO_ICE);
							addUnique(entries, added, GCBlocks.NITROGEN_ICE);
							addUnique(entries, added, GCBlocks.CERES_STONE);
							addUnique(entries, added, GCBlocks.CERES_DUST);
							addUnique(entries, added, GCBlocks.CERES_ICE);
							addUnique(entries, added, GCBlocks.CERES_SALT);
							addUnique(entries, added, GCBlocks.CERES_BRICKS);
							addUnique(entries, added, GCBlocks.CERES_SALT_ORE);
							addUnique(entries, added, GCItems.CERES_SALT_SAMPLE);
							addUnique(entries, added, GCItems.CERES_ICE_CORE);
							addUnique(entries, added, GCItems.CERES_SURVEY_LOG);
							// DeeDee (Kuiper Belt)
							addUnique(entries, added, GCBlocks.DEEDEE_STONE);
							addUnique(entries, added, GCBlocks.DEEDEE_DUST);
							addUnique(entries, added, GCBlocks.DEEDEE_ICE);
							addUnique(entries, added, GCBlocks.DEEDEE_RIDGE);
							addUnique(entries, added, GCBlocks.DEEDEE_CRATER_ICE);
							addUnique(entries, added, GCItems.DEEDEE_ICE_SAMPLE);
							addUnique(entries, added, GCItems.DEEDEE_VOID_FRAGMENT);
							addUnique(entries, added, GCItems.DEEDEE_EXPEDITION_LOG);
							// Proxima Centauri + Alpha Centauri resources (2.1)
							ProximaContent.fillGroup(entries, added);
							// Additional Jupiter Moons
							addUnique(entries, added, GCBlocks.GANYMEDE_STONE);
							addUnique(entries, added, GCBlocks.GANYMEDE_ICE);
							addUnique(entries, added, GCBlocks.GANYMEDE_BRIGHT_ICE);
							addUnique(entries, added, GCBlocks.GANYMEDE_DARK);
							addUnique(entries, added, GCBlocks.GANYMEDE_GROOVE);
							addUnique(entries, added, GCBlocks.GANYMEDE_RIDGE);
							addUnique(entries, added, GCBlocks.GANYMEDE_FROST);
							addUnique(entries, added, GCBlocks.CALLISTO_STONE);
							addUnique(entries, added, GCBlocks.CALLISTO_ICE);
							addUnique(entries, added, GCBlocks.CALLISTO_DARK_CRUST);
							addUnique(entries, added, GCBlocks.CALLISTO_EJECTA);
							addUnique(entries, added, GCBlocks.CALLISTO_RIM);
							addUnique(entries, added, GCBlocks.CALLISTO_FROST);
							// Additional Saturn Moons
							addUnique(entries, added, GCBlocks.RHEA_STONE);
							addUnique(entries, added, GCBlocks.RHEA_ICE);
							// Additional Uranus Moons
							addUnique(entries, added, GCBlocks.OBERON_STONE);
							addUnique(entries, added, GCBlocks.OBERON_DUST);
							addUnique(entries, added, GCBlocks.OBERON_ICE);
							addUnique(entries, added, GCBlocks.OBERON_DARK_DEPOSIT);
							addUnique(entries, added, GCBlocks.OBERON_RIM_ICE);
							addUnique(entries, added, GCBlocks.TITANIA_STONE);
							addUnique(entries, added, GCBlocks.TITANIA_DUST);
							addUnique(entries, added, GCBlocks.TITANIA_ICE);
							addUnique(entries, added, GCBlocks.TITANIA_CHASMA_ICE);
							addUnique(entries, added, GCBlocks.TITANIA_URIEL_ICE);
							// Asteroid Belt / Saturn Rings
							addUnique(entries, added, GCBlocks.ASTEROID_STONE);
							addUnique(entries, added, GCBlocks.ASTEROID_DUST);
							addUnique(entries, added, GCBlocks.SATURN_RING_STONE);
							addUnique(entries, added, GCBlocks.SATURN_RING_DUST);
							// Planet Bricks
							addUnique(entries, added, GCBlocks.MARS_BRICKS);
							addUnique(entries, added, GCBlocks.VENUS_BRICKS);
							addUnique(entries, added, GCBlocks.MERCURY_BRICKS);
							// Moon Bricks
							addUnique(entries, added, GCBlocks.IO_BRICKS);
							addUnique(entries, added, GCBlocks.EUROPA_BRICKS);
							addUnique(entries, added, GCBlocks.TITAN_BRICKS);
							addUnique(entries, added, GCBlocks.ENCELADUS_BRICKS);
							addUnique(entries, added, GCBlocks.MIRANDA_BRICKS);
							addUnique(entries, added, GCBlocks.ARIEL_BRICKS);
							addUnique(entries, added, GCBlocks.TRITON_BRICKS);
							addUnique(entries, added, GCBlocks.NEREID_BRICKS);
							
							// Rocket Construction Blocks
							addUnique(entries, added, GCBlocks.ROCKET_DARK);
							addUnique(entries, added, GCBlocks.ROCKET_METAL);
							addUnique(entries, added, GCBlocks.ROCKET_PANEL);
							addUnique(entries, added, GCBlocks.ROCKET_RED);
							// Worker blocks
							addUnique(entries, added, GCBlocks.WORKER_CONSOLE);
							addUnique(entries, added, GCBlocks.WORKER_CRATE);

							addUnique(entries, added, GCItems.MISSION_LOG);
							addUnique(entries, added, GCItems.SPACE_HELMET);
							addUnique(entries, added, GCItems.SPACE_PLATE);
							addUnique(entries, added, GCItems.SPACE_LEGS);
							addUnique(entries, added, GCItems.SPACE_BOOTS);
							addUnique(entries, added, GCItems.RETURN_CAPSULE);
							addUnique(entries, added, GCItems.PARACHUTE);
							addUnique(entries, added, GCItems.PLANETARY_ROVER);
							addUnique(entries, added, GCItems.STATION_MODULE);
							addUnique(entries, added, GCBlocks.STATION_CORE);
							addUnique(entries, added, GCItems.LUNAR_BOSS_HEAD);
							
							// Lunar Iron
							addUnique(entries, added, GCBlocks.LUNAR_IRON_ORE);
							addUnique(entries, added, GCItems.LUNAR_IRON_INGOT);
							addUnique(entries, added, GCItems.LUNAR_STICK);
							
							// Mars Tech (survival resources)
							addUnique(entries, added, GCItems.BATTERY);
							addUnique(entries, added, GCItems.BATTERY_PACK);
							addUnique(entries, added, GCItems.CHEVRON_CRYSTAL);
							addUnique(entries, added, GCItems.ENERGY_MATRIX);
							addUnique(entries, added, GCItems.MIRANDA_WORKER_LOG);
							addUnique(entries, added, GCItems.ARIEL_SURVEY_LOG);
							addUnique(entries, added, GCItems.UMBRIEL_PROBE_LOG);
							addUnique(entries, added, GCItems.UMBRIEL_SAMPLE);
							addUnique(entries, added, GCItems.TITANIA_PROBE_LOG);
							addUnique(entries, added, GCItems.TITANIA_SAMPLE);
							addUnique(entries, added, GCItems.OBERON_PROBE_LOG);
							addUnique(entries, added, GCItems.OBERON_SAMPLE);
							addUnique(entries, added, GCBlocks.MIRANDA_ICE);
							addUnique(entries, added, GCBlocks.CHEVRON_CRYSTAL_ORE);
							addUnique(entries, added, GCBlocks.MIRANDA_DENSE_TITANIUM_ORE);
							addUnique(entries, added, GCItems.OXYGEN_TANK);
							addUnique(entries, added, GCItems.ANIMAL_SPACE_SUIT);
							entries.add(AnimalSpaceSuitItem.createChargedStack(GCItems.ANIMAL_SPACE_SUIT));

							addUnique(entries, added, GCItems.THERMAL_HELMET);
							addUnique(entries, added, GCItems.THERMAL_CHESTPLATE);
							addUnique(entries, added, GCItems.THERMAL_LEGGINGS);
							addUnique(entries, added, GCItems.THERMAL_BOOTS);
							addUnique(entries, added, GCItems.ACID_HELMET);
							addUnique(entries, added, GCItems.ACID_CHESTPLATE);
							addUnique(entries, added, GCItems.ACID_LEGGINGS);
							addUnique(entries, added, GCItems.ACID_BOOTS);
							addUnique(entries, added, GCItems.CRYO_HELMET);
							addUnique(entries, added, GCItems.CRYO_CHESTPLATE);
							addUnique(entries, added, GCItems.CRYO_LEGGINGS);
							addUnique(entries, added, GCItems.CRYO_BOOTS);
							addUnique(entries, added, GCItems.FLIGHT_HELMET);
							addUnique(entries, added, GCItems.FLIGHT_CHESTPLATE);
							addUnique(entries, added, GCItems.FLIGHT_LEGGINGS);
							addUnique(entries, added, GCItems.FLIGHT_BOOTS);
							addUnique(entries, added, GCItems.LUNAR_IRON_SWORD);
							addUnique(entries, added, GCItems.LUNAR_IRON_PICKAXE);
							addUnique(entries, added, GCItems.LUNAR_IRON_AXE);
							addUnique(entries, added, GCItems.LUNAR_IRON_SHOVEL);
							addUnique(entries, added, GCItems.LUNAR_IRON_HOE);
							addUnique(entries, added, GCItems.LUNAR_IRON_SPEAR);
							
							// Mars Iron
							addUnique(entries, added, GCItems.MARS_IRON_INGOT);
							addUnique(entries, added, GCItems.MARS_IRON_SWORD);
							addUnique(entries, added, GCItems.MARS_IRON_PICKAXE);
							addUnique(entries, added, GCItems.MARS_IRON_AXE);
							addUnique(entries, added, GCItems.MARS_IRON_SHOVEL);
							addUnique(entries, added, GCItems.MARS_IRON_HOE);

							// Global ores
							addUnique(entries, added, GCBlocks.TITANIUM_ORE);
							addUnique(entries, added, GCBlocks.NICKEL_ORE);
							addUnique(entries, added, GCBlocks.URANIUM_ORE);
							addUnique(entries, added, GCItems.TITANIUM_INGOT);
							addUnique(entries, added, GCItems.NICKEL_INGOT);
							addUnique(entries, added, GCItems.URANIUM_INGOT);
							addUnique(entries, added, GCItems.ENCELADUS_ICE_CRYSTAL);
							addUnique(entries, added, GCItems.TITANIUM_SWORD);
							addUnique(entries, added, GCItems.TITANIUM_PICKAXE);
							addUnique(entries, added, GCItems.TITANIUM_AXE);
							addUnique(entries, added, GCItems.TITANIUM_SHOVEL);
							addUnique(entries, added, GCItems.TITANIUM_HOE);
							addUnique(entries, added, GCItems.TITANIUM_SPEAR);
							addUnique(entries, added, GCItems.NICKEL_SWORD);
							addUnique(entries, added, GCItems.NICKEL_PICKAXE);
							addUnique(entries, added, GCItems.NICKEL_AXE);
							addUnique(entries, added, GCItems.NICKEL_SHOVEL);
							addUnique(entries, added, GCItems.NICKEL_HOE);
							addUnique(entries, added, GCItems.NICKEL_SPEAR);
							addUnique(entries, added, GCItems.URANIUM_SWORD);
							addUnique(entries, added, GCItems.URANIUM_PICKAXE);
							addUnique(entries, added, GCItems.URANIUM_AXE);
							addUnique(entries, added, GCItems.URANIUM_SHOVEL);
							addUnique(entries, added, GCItems.URANIUM_HOE);
							addUnique(entries, added, GCItems.URANIUM_SPEAR);
							addUnique(entries, added, GCItems.SPACE_WORKER_SPAWN_EGG);
							addUnique(entries, added, GCItems.CRATER_WIGHT_SPAWN_EGG);
							addUnique(entries, added, GCItems.DUST_STALKER_SPAWN_EGG);
							addUnique(entries, added, GCItems.LUNAR_HOPPER_SPAWN_EGG);
							addUnique(entries, added, GCItems.SELENITE_BEETLE_SPAWN_EGG);
							addUnique(entries, added, GCItems.DUST_HARE_SPAWN_EGG);
							addUnique(entries, added, GCItems.OCHRE_SKINK_SPAWN_EGG);
							addUnique(entries, added, GCItems.LUNAR_GRAZER_SPAWN_EGG);
							addUnique(entries, added, GCItems.MARS_GRAZER_SPAWN_EGG);

							// Auto-add missing Galacticube blocks so the tab always contains every block in the mod.
							for (Item item : Registries.ITEM) {
								Identifier id = Registries.ITEM.getId(item);
								if (!GalacticubeMod.MOD_ID.equals(id.getNamespace())) continue;
								if (!(item instanceof BlockItem)) continue;
								// Rockets live in the Rocket tab
								if (item == GCBlocks.LUNAR_ROCKET.asItem()
										|| item == GCBlocks.LUNAR_ROCKET_LEVEL_2.asItem()
										|| item == GCBlocks.LUNAR_ROCKET_LEVEL_3.asItem()
										|| item == GCBlocks.LUNAR_ROCKET_LEVEL_4.asItem()
										|| item == GCBlocks.CLASSIC_LUNAR_ROCKET.asItem()) {
									continue;
								}
								if (added.add(item)) {
									entries.add(item);
								}
							}
						})
						.build()
		);
		
		ROCKETS = Registry.register(
				Registries.ITEM_GROUP,
				GalacticubeMod.id("rockets"),
				FabricItemGroup.builder()
						.displayName(Text.translatable("itemGroup.galacticube.rockets"))
						.icon(() -> new ItemStack(GCBlocks.LUNAR_ROCKET))
						.entries((context, entries) -> {
							Set<Item> added = new HashSet<>();
							// Rockets
							addUnique(entries, added, GCBlocks.LUNAR_ROCKET);
							addUnique(entries, added, GCBlocks.LUNAR_ROCKET_LEVEL_2);
							addUnique(entries, added, GCBlocks.LUNAR_ROCKET_LEVEL_3);
							addUnique(entries, added, GCBlocks.LUNAR_ROCKET_LEVEL_4);
							addUnique(entries, added, GCBlocks.CLASSIC_LUNAR_ROCKET);
							addUnique(entries, added, GCBlocks.SHIP_CONSTRUCTOR);
							addUnique(entries, added, GCBlocks.OIL_REFINERY);
							addUnique(entries, added, GCBlocks.COAL_GENERATOR);
							addUnique(entries, added, GCBlocks.SOLAR_PANEL);
							addUnique(entries, added, GCBlocks.ENERGY_CABLE);
							addUnique(entries, added, GCBlocks.CHARGER);
							addUnique(entries, added, GCBlocks.OXYGEN_DISTRIBUTOR);
							addUnique(entries, added, GCBlocks.OXYGEN_DOME);
							// Desk globes stay in the main Galacticube tab only
							addUnique(entries, added, GCItems.CRUDE_OIL_BUCKET);
							addUnique(entries, added, GCItems.ROCKET_FUEL);
							addUnique(entries, added, GCItems.ROCKET_NOSE_CONE);
							addUnique(entries, added, GCItems.ROCKET_FIN);
							addUnique(entries, added, GCItems.ROCKET_TANK);
							addUnique(entries, added, GCItems.ROCKET_ENGINE);
							addUnique(entries, added, GCItems.PLANETARY_ROVER);
							addUnique(entries, added, GCItems.ROVER_CARGO_TRAILER);
							addUnique(entries, added, GCBlocks.TITAN_METHANE_REFINERY);
							// Rocket Construction Blocks
							addUnique(entries, added, GCBlocks.ROCKET_DARK);
							addUnique(entries, added, GCBlocks.ROCKET_METAL);
							addUnique(entries, added, GCBlocks.ROCKET_PANEL);
							addUnique(entries, added, GCBlocks.ROCKET_RED);
						})
						.build()
		);
	}
}

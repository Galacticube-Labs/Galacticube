package ru.galacticube.content;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.TransparentBlock;
import net.minecraft.block.enums.Instrument;
import ru.galacticube.content.blocks.MartianShrubBlock;
import ru.galacticube.content.blocks.TritonGeyserBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.rocket.LunarRocketBlock;
import ru.galacticube.content.rocket.RocketHitboxBlock;
import ru.galacticube.content.ship.ShipConstructorBlock;

public final class GCBlocks {
	private GCBlocks() {}

	public static final Block LUNAR_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block LUNAR_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	public static final Block MOON_ROCK = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.requiresTool()
			.strength(3.0f, 9.0f)
			.sounds(BlockSoundGroup.DEEPSLATE));

	public static final Block LUNAR_ROCKET = new LunarRocketBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.IRON_GRAY)
			.requiresTool()
			.strength(4.0f, 1200.0f)
			.nonOpaque()
			.sounds(BlockSoundGroup.METAL));
	
	// Ракеты уровней 2 и 3
	public static final Block LUNAR_ROCKET_LEVEL_2 = new LunarRocketBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.IRON_GRAY)
			.requiresTool()
			.strength(5.0f, 1500.0f)
			.nonOpaque()
			.sounds(BlockSoundGroup.METAL));
	
	public static final Block LUNAR_ROCKET_LEVEL_3 = new LunarRocketBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.IRON_GRAY)
			.requiresTool()
			.strength(6.0f, 1800.0f)
			.nonOpaque()
			.sounds(BlockSoundGroup.METAL));
	
	// Ракета уровня 4 (межзвёздные полёты)
	public static final Block LUNAR_ROCKET_LEVEL_4 = new LunarRocketBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.IRON_GRAY)
			.requiresTool()
			.strength(7.0f, 2200.0f)
			.nonOpaque()
			.sounds(BlockSoundGroup.METAL));

	/** Old pre–Ad-Astra look (Mk I stats), kept as a separate item. */
	public static final Block CLASSIC_LUNAR_ROCKET = new LunarRocketBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.IRON_GRAY)
			.requiresTool()
			.strength(4.0f, 1200.0f)
			.nonOpaque()
			.sounds(BlockSoundGroup.METAL));

	// Lunar Dungeon Bricks
	public static final Block LUNAR_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block LUNAR_BRICKS_CRACKED = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.8f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block LUNAR_BRICKS_MOSSY = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.8f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	/** Glowing chiseled brick used in the Selene Sanctum (lunar dungeon). */
	public static final Block LUNAR_SANCTUM_CHISELED = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.PURPLE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.5f, 8.0f)
			.luminance(s -> 8)
			.sounds(BlockSoundGroup.STONE));

	// Rocket Construction Blocks
	public static final Block ROCKET_DARK = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.BLACK)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(3.0f, 6.0f)
			.sounds(BlockSoundGroup.METAL));

	public static final Block ROCKET_METAL = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.IRON_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(3.5f, 6.0f)
			.sounds(BlockSoundGroup.METAL));

	public static final Block ROCKET_PANEL = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.5f, 6.0f)
			.sounds(BlockSoundGroup.METAL));

	/** @see GCGlobes */
	public static final Block[] ALL_GLOBES = GCGlobes.all();
	public static final Block GLOBE_MERCURY = GCGlobes.MERCURY;
	public static final Block GLOBE_VENUS = GCGlobes.VENUS;
	public static final Block GLOBE_EARTH = GCGlobes.EARTH;
	public static final Block GLOBE_MOON = GCGlobes.MOON;
	public static final Block GLOBE_MARS = GCGlobes.MARS;
	public static final Block GLOBE_JUPITER = GCGlobes.JUPITER;
	public static final Block GLOBE_SATURN = GCGlobes.SATURN;
	public static final Block GLOBE_URANUS = GCGlobes.URANUS;
	public static final Block GLOBE_NEPTUNE = GCGlobes.NEPTUNE;
	public static final Block GLOBE_PLUTO = GCGlobes.PLUTO;
	public static final Block GLOBE_CERES = GCGlobes.CERES;
	public static final Block GLOBE_PHOBOS = GCGlobes.PHOBOS;
	public static final Block GLOBE_DEIMOS = GCGlobes.DEIMOS;

	public static final Block ROCKET_RED = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.RED)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(3.0f, 6.0f)
			.sounds(BlockSoundGroup.METAL));

	// Worker structures blocks
	public static final Block WORKER_CONSOLE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.CYAN)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(3.0f, 6.0f)
			.sounds(BlockSoundGroup.METAL));

	public static final Block WORKER_CRATE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.BROWN)
			.instrument(Instrument.BASS)
			.strength(2.0f, 3.0f)
			.sounds(BlockSoundGroup.WOOD));

	// Ship Constructor — large shipyard pad model (one block entity, non-opaque)
	public static final Block SHIP_CONSTRUCTOR = new ShipConstructorBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.IRON_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(4.0f, 6.0f)
			.sounds(BlockSoundGroup.METAL)
			.luminance(s -> 8)
			.nonOpaque()
			.solidBlock((state, world, pos) -> false));

	/** Full-block space glass for structure windows (wide panes, not thin strips). */
	public static final Block SPACE_GLASS = new TransparentBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.CLEAR)
			.strength(0.3f)
			.sounds(BlockSoundGroup.GLASS)
			.nonOpaque()
			.allowsSpawning((state, world, pos, type) -> false)
			.solidBlock((state, world, pos) -> false)
			.suffocates((state, world, pos) -> false)
			.blockVision((state, world, pos) -> false));

	// Space Glass Pane (player-placed thin pane)
	public static final Block SPACE_GLASS_PANE = new PaneBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.CLEAR)
			.strength(0.3f)
			.sounds(BlockSoundGroup.GLASS)
			.nonOpaque()
			.allowsSpawning((state, world, pos, type) -> false)
			.solidBlock((state, world, pos) -> false)
			.suffocates((state, world, pos) -> false)
			.blockVision((state, world, pos) -> false));

	// Lunar Iron Ore
	public static final Block LUNAR_IRON_ORE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create()
					.mapColor(MapColor.STONE_GRAY)
					.instrument(Instrument.BASEDRUM)
					.requiresTool()
					.strength(3.0f, 3.0f)
					.sounds(BlockSoundGroup.STONE),
			UniformIntProvider.create(0, 2));

	// Mars Blocks
	public static final Block MARS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_RED)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block MARS_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.ORANGE)
			.strength(0.6f)
			.sounds(GCSounds.MARS_DUST));

	public static final Block MARS_SNOW = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.ORANGE)
			.strength(0.1f)
			.sounds(BlockSoundGroup.SNOW));

	/** Low red-brown scrub on Mars plains; drops martian fiber. */
	public static final Block MARTIAN_SHRUB = new MartianShrubBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_BROWN)
			.noCollision()
			.breakInstantly()
			.sounds(BlockSoundGroup.GRASS)
			.nonOpaque()
			.offset(AbstractBlock.OffsetType.XZ));

	// Mars Iron Ore
	public static final Block MARS_IRON_ORE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create()
					.mapColor(MapColor.TERRACOTTA_RED)
					.instrument(Instrument.BASEDRUM)
					.requiresTool()
					.strength(3.0f, 3.0f)
					.sounds(BlockSoundGroup.STONE),
			UniformIntProvider.create(0, 2));

	// Global Ores (generate on all planets/moons)
	public static final Block TITANIUM_ORE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create()
					.mapColor(MapColor.LIGHT_BLUE)
					.instrument(Instrument.BASEDRUM)
					.requiresTool()
					.strength(3.0f, 3.0f)
					.sounds(BlockSoundGroup.STONE),
			UniformIntProvider.create(1, 3));

	public static final Block NICKEL_ORE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create()
					.mapColor(MapColor.STONE_GRAY)
					.instrument(Instrument.BASEDRUM)
					.requiresTool()
					.strength(3.0f, 3.0f)
					.sounds(BlockSoundGroup.STONE),
			UniformIntProvider.create(1, 3));

	public static final Block URANIUM_ORE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create()
					.mapColor(MapColor.GREEN)
					.instrument(Instrument.BASEDRUM)
					.requiresTool()
					.strength(3.0f, 3.0f)
					.sounds(BlockSoundGroup.STONE),
			UniformIntProvider.create(2, 5));

	// Venus Blocks
	public static final Block VENUS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_ORANGE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block VENUS_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.YELLOW)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	// Mercury Blocks
	public static final Block MERCURY_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block MERCURY_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	/** Polar crater ice (permanently shadowed). */
	public static final Block MERCURY_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.strength(0.7f)
			.sounds(BlockSoundGroup.GLASS)
			.slipperiness(0.98f));

	/** Turquoise ore — Mercury-only. */
	public static final Block TURQUOISE_ORE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create()
					.mapColor(MapColor.DIAMOND_BLUE)
					.instrument(Instrument.BASEDRUM)
					.requiresTool()
					.strength(3.0f, 3.0f)
					.sounds(BlockSoundGroup.STONE),
			UniformIntProvider.create(1, 3));

	/** Solar crystal ore — rare Mercury mineral. */
	public static final Block SOLAR_CRYSTAL_ORE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create()
					.mapColor(MapColor.YELLOW)
					.instrument(Instrument.BASEDRUM)
					.requiresTool()
					.strength(3.5f, 3.0f)
					.luminance(s -> 6)
					.sounds(BlockSoundGroup.STONE),
			UniformIntProvider.create(2, 5));

	// Jupiter Moons Blocks
	public static final Block IO_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.YELLOW)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block IO_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.ORANGE)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	/** Bright yellow sulfur crust — classic Io plains. */
	public static final Block IO_SULFUR_YELLOW = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.YELLOW).strength(0.5f).sounds(BlockSoundGroup.SAND));
	/** Orange sulfur / SO₂ frost deposits. */
	public static final Block IO_SULFUR_ORANGE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.ORANGE).strength(0.5f).sounds(BlockSoundGroup.SAND));
	/** Dark sulfur / silicate ash. */
	public static final Block IO_SULFUR_DARK = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_BROWN).strength(0.55f).sounds(BlockSoundGroup.SAND));
	/** Dense volcanic basalt. */
	public static final Block IO_BASALT = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.BLACK).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.8f, 7.0f).sounds(BlockSoundGroup.BASALT));
	/** Cooled lava crust / pahoehoe. */
	public static final Block IO_LAVA_ROCK = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_RED).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.4f, 6.0f).sounds(BlockSoundGroup.STONE));

	public static final Block EUROPA_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block EUROPA_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.OFF_WHITE)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	/** Bright icy crust — Europa ice shell. */
	public static final Block EUROPA_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE).strength(0.6f).slipperiness(0.98f).sounds(BlockSoundGroup.GLASS));
	public static final Block EUROPA_PACKED_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE).requiresTool().strength(1.1f).slipperiness(0.98f).sounds(BlockSoundGroup.GLASS));
	public static final Block EUROPA_FROST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.WHITE).strength(0.3f).sounds(BlockSoundGroup.SNOW));
	/** Red-brown linea / salt-stained fracture (Europa's iconic dark lines). */
	public static final Block EUROPA_LINEAE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_BROWN).requiresTool().strength(1.6f, 6.0f).sounds(BlockSoundGroup.STONE));
	/** Chaos terrain — broken, jumbled ice slabs. */
	public static final Block EUROPA_CHAOS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.PALE_PURPLE).requiresTool().strength(1.2f, 6.0f).slipperiness(0.96f).sounds(BlockSoundGroup.GLASS));

	// Saturn Moons Blocks
	public static final Block TITAN_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.ORANGE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block TITAN_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_ORANGE)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	public static final Block ENCELADUS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block ENCELADUS_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));
	
	// Enceladus Ice Crystal Ore (drops ice crystals)
	public static final Block ENCELADUS_ICE_CRYSTAL_ORE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create()
					.mapColor(MapColor.LIGHT_BLUE)
					.instrument(Instrument.BASEDRUM)
					.requiresTool()
					.strength(2.0f, 6.0f)
					.sounds(BlockSoundGroup.STONE)
			,
			UniformIntProvider.create(1, 3)
	);
	
	// Enceladus Ice Crystal Block (decorative / placed by worldgen feature)
	public static final Block ENCELADUS_ICE_CRYSTAL_BLOCK = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.instrument(Instrument.CHIME)
			.requiresTool()
			.strength(0.4f, 0.8f)
			.nonOpaque()
			.sounds(BlockSoundGroup.GLASS));

	// Saturn Moons Update — Enceladus ice shell / plumes
	public static final Block ENCELADUS_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE).strength(0.6f).slipperiness(0.98f).sounds(BlockSoundGroup.GLASS));
	public static final Block ENCELADUS_PACKED_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE).requiresTool().strength(1.0f).slipperiness(0.98f).sounds(BlockSoundGroup.GLASS));
	public static final Block ENCELADUS_FROST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.WHITE).strength(0.3f).sounds(BlockSoundGroup.SNOW));
	public static final Block ENCELADUS_FISSURE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DARK_AQUA).requiresTool().strength(1.8f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block ENCELADUS_PLUME = new TransparentBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE).nonOpaque().strength(0.2f).luminance(s -> 8)
			.sounds(BlockSoundGroup.GLASS).noCollision());
	public static final Block PLUME_SALT_ORE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create().mapColor(MapColor.LIGHT_BLUE).requiresTool().strength(2.0f, 6.0f)
					.sounds(BlockSoundGroup.STONE), UniformIntProvider.create(0, 2));
	public static final Block ORGANIC_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.EMERALD_GREEN).strength(0.5f).slipperiness(0.95f).sounds(BlockSoundGroup.GLASS));

	// Titan methane / tholins — METHANE_LAKE is a real fluid block (like water)
	public static final Block METHANE_LAKE = new FluidBlock(GCFluids.STILL_METHANE, AbstractBlock.Settings.copy(Blocks.WATER)
			.mapColor(MapColor.YELLOW).replaceable().noCollision().strength(100.0f).dropsNothing()
			.sounds(BlockSoundGroup.SLIME).luminance(s -> 1));
	public static final Block METHANE_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.PALE_YELLOW).strength(0.6f).sounds(BlockSoundGroup.GLASS));
	public static final Block TITAN_THOLINS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_ORANGE).strength(0.5f).sounds(BlockSoundGroup.SAND));

	/** Crude oil — black opaque fluid, high viscosity. */
	public static final Block CRUDE_OIL = new FluidBlock(GCFluids.STILL_CRUDE_OIL, AbstractBlock.Settings.copy(Blocks.WATER)
			.mapColor(MapColor.BLACK).replaceable().noCollision().strength(100.0f).dropsNothing()
			.sounds(BlockSoundGroup.HONEY).luminance(s -> 0));
	public static final Block OIL_REFINERY = new ru.galacticube.content.oil.OilRefineryBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.IRON_GRAY).requiresTool().strength(3.5f, 6.0f).sounds(BlockSoundGroup.METAL));
	/** Titan on-site methane → rocket fuel (same BE/UI family as oil refinery). */
	public static final Block TITAN_METHANE_REFINERY = new ru.galacticube.content.oil.OilRefineryBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_ORANGE).requiresTool().strength(3.5f, 6.0f).sounds(BlockSoundGroup.METAL));

	// ===== Energy network (phase: machines & power) =====
	public static final Block COAL_GENERATOR = new ru.galacticube.content.energy.CoalGeneratorBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.IRON_GRAY).requiresTool().strength(3.5f, 6.0f).sounds(BlockSoundGroup.METAL)
			.luminance(s -> 0));
	public static final Block SOLAR_PANEL = new ru.galacticube.content.energy.SolarPanelBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.BLUE).requiresTool().strength(2.5f, 6.0f).sounds(BlockSoundGroup.METAL).nonOpaque());
	public static final Block ENERGY_CABLE = new ru.galacticube.content.energy.EnergyCableBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.GRAY).requiresTool().strength(1.5f, 6.0f).sounds(BlockSoundGroup.METAL).nonOpaque());
	public static final Block CHARGER = new ru.galacticube.content.energy.ChargerBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.IRON_GRAY).requiresTool().strength(3.5f, 6.0f).sounds(BlockSoundGroup.METAL));
	public static final Block OXYGEN_DISTRIBUTOR = new ru.galacticube.content.oxygen.OxygenDistributorBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.CYAN).requiresTool().strength(3.5f, 6.0f).sounds(BlockSoundGroup.METAL));
	public static final Block OXYGEN_DOME = new ru.galacticube.content.oxygen.OxygenDomeBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.DIAMOND_BLUE).requiresTool().strength(3.0f, 6.0f).sounds(BlockSoundGroup.GLASS).nonOpaque());
	public static final Block STATION_CORE = new ru.galacticube.content.station.StationCoreBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.CYAN).requiresTool().strength(4.0f, 12.0f).sounds(BlockSoundGroup.METAL).luminance(s -> 8).nonOpaque());

	// Iapetus dual hemispheres
	public static final Block IAPETUS_BRIGHT_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.WHITE).strength(0.6f).slipperiness(0.98f).sounds(BlockSoundGroup.GLASS));
	public static final Block IAPETUS_DARK_REGOLITH = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.BLACK).strength(0.6f).sounds(BlockSoundGroup.SAND));
	public static final Block IAPETUS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).requiresTool().strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block IAPETUS_RIDGE_ROCK = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY).requiresTool().strength(2.0f, 8.0f).sounds(BlockSoundGroup.DEEPSLATE));
	public static final Block CASSINI_REGOLITH_ORE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create().mapColor(MapColor.BLACK).requiresTool().strength(2.2f, 6.0f)
					.sounds(BlockSoundGroup.STONE), UniformIntProvider.create(1, 3));

	// Mars moons — Phobos & Deimos
	public static final Block PHOBOS_REGOLITH = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_BROWN).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block PHOBOS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).requiresTool().strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block PHOBOS_CRATER_ROCK = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY).requiresTool().strength(1.8f, 6.0f).sounds(BlockSoundGroup.DEEPSLATE));
	public static final Block DEIMOS_REGOLITH = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.GRAY).strength(0.45f).sounds(BlockSoundGroup.SAND));
	public static final Block DEIMOS_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_GRAY).strength(0.35f).sounds(BlockSoundGroup.SAND));
	public static final Block DEIMOS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY).requiresTool().strength(1.4f, 6.0f).sounds(BlockSoundGroup.STONE));

	// Rocket multipart hitbox block (invisible, no item)
	public static final Block ROCKET_HITBOX = new RocketHitboxBlock(AbstractBlock.Settings.create()
			.dropsNothing()
			.noCollision()
			.nonOpaque());

	// Uranus Moons Blocks
	public static final Block MIRANDA_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block MIRANDA_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	/** Dense water ice — chevron canyon wall strata on Miranda. */
	public static final Block MIRANDA_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.requiresTool()
			.strength(1.0f, 6.0f)
			.slipperiness(0.98f)
			.sounds(BlockSoundGroup.GLASS));

	/** Glowing chevron crystals — spawn on sheer canyon walls. */
	public static final Block CHEVRON_CRYSTAL_ORE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create()
					.mapColor(MapColor.DIAMOND_BLUE)
					.instrument(Instrument.CHIME)
					.requiresTool()
					.strength(2.8f, 6.0f)
					.luminance(s -> 12)
					.sounds(BlockSoundGroup.AMETHYST_BLOCK),
			UniformIntProvider.create(2, 5)
	);

	/** Anomalous high-density titanium under canyon-floor ice. */
	public static final Block MIRANDA_DENSE_TITANIUM_ORE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create()
					.mapColor(MapColor.IRON_GRAY)
					.instrument(Instrument.BASEDRUM)
					.requiresTool()
					.strength(4.5f, 8.0f)
					.sounds(BlockSoundGroup.STONE),
			UniformIntProvider.create(2, 4)
	);

	public static final Block ARIEL_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	/** Bright icy regolith — Ariel's high-albedo plains (vs dark Umbriel). */
	public static final Block ARIEL_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.OFF_WHITE)
			.strength(0.55f)
			.sounds(BlockSoundGroup.SAND));

	/** Dense crustal ice — crater floors and chasma walls. */
	public static final Block ARIEL_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.WHITE)
			.requiresTool()
			.strength(1.0f, 6.0f)
			.slipperiness(0.98f)
			.sounds(BlockSoundGroup.GLASS));

	/** High-albedo frost lenses along faults / bright terrain. */
	public static final Block ARIEL_BRIGHT_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.WHITE)
			.requiresTool()
			.strength(0.9f, 5.0f)
			.slipperiness(0.99f)
			.luminance(s -> 2)
			.sounds(BlockSoundGroup.GLASS));

	/** Umbriel bedrock crust — near-black compared with Ariel. */
	public static final Block UMBRIEL_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.BLACK)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.6f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	/** Dark powdered regolith of Umbriel's crater plains. */
	public static final Block UMBRIEL_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.BLACK)
			.strength(0.5f)
			.sounds(BlockSoundGroup.SAND));

	/** Almost-black surface ice — old crater floors. */
	public static final Block UMBRIEL_DARK_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.GRAY)
			.requiresTool()
			.strength(1.0f, 6.0f)
			.slipperiness(0.98f)
			.sounds(BlockSoundGroup.GLASS));

	/** Bright Wunda crater rim ice — the landmark of Umbriel. */
	public static final Block UMBRIEL_WUNDA_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.WHITE)
			.requiresTool()
			.strength(0.9f, 5.0f)
			.slipperiness(0.99f)
			.luminance(s -> 3)
			.sounds(BlockSoundGroup.GLASS));

	// Neptune Moons Blocks
	public static final Block TRITON_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block TRITON_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	public static final Block TRITON_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.strength(0.6f)
			.slipperiness(0.98f)
			.sounds(BlockSoundGroup.GLASS));

	public static final Block TRITON_FROST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.WHITE)
			.strength(0.3f)
			.sounds(BlockSoundGroup.SNOW));

	public static final Block TRITON_DARK_DEPOSIT = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DARK_AQUA)
			.requiresTool()
			.strength(1.2f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block TRITON_GEYSER = new TritonGeyserBlock(AbstractBlock.Settings.create()
			.mapColor(MapColor.CYAN)
			.requiresTool()
			.strength(1.0f, 4.0f)
			.luminance(s -> 6)
			.sounds(BlockSoundGroup.GLASS));

	public static final Block NEREID_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block NEREID_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	// Dwarf Planets Blocks
	public static final Block PLUTO_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block PLUTO_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.strength(0.5f)
			.sounds(BlockSoundGroup.GLASS));

	public static final Block NITROGEN_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.CYAN)
			.strength(0.3f)
			.sounds(BlockSoundGroup.GLASS));

	public static final Block CERES_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block CERES_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_WHITE)
			.strength(0.5f)
			.sounds(BlockSoundGroup.SAND));

	public static final Block CERES_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.strength(0.5f)
			.slipperiness(0.98f)
			.sounds(BlockSoundGroup.GLASS));

	/** Bright Occator crater salts. */
	public static final Block CERES_SALT = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.OFF_WHITE)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	public static final Block CERES_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	/** Underground salt veins — drop salt samples. */
	public static final Block CERES_SALT_ORE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create()
					.mapColor(MapColor.STONE_GRAY)
					.instrument(Instrument.BASEDRUM)
					.requiresTool()
					.strength(2.5f, 6.0f)
					.sounds(BlockSoundGroup.STONE),
			UniformIntProvider.create(1, 3));

	// Additional Jupiter Moons Blocks
	public static final Block GANYMEDE_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block GANYMEDE_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.strength(0.5f)
			.slipperiness(0.98f)
			.sounds(BlockSoundGroup.GLASS));

	/** Bright young ice plains (grooved terrain). */
	public static final Block GANYMEDE_BRIGHT_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.OFF_WHITE).strength(0.55f).slipperiness(0.98f).sounds(BlockSoundGroup.GLASS));
	/** Dark ancient cratered terrain. */
	public static final Block GANYMEDE_DARK = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY).requiresTool().strength(1.4f, 6.0f).sounds(BlockSoundGroup.STONE));
	/** Sulcus / groove trough floor. */
	public static final Block GANYMEDE_GROOVE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE).requiresTool().strength(1.2f, 6.0f).slipperiness(0.97f).sounds(BlockSoundGroup.GLASS));
	/** Parallel ice ridge crest. */
	public static final Block GANYMEDE_RIDGE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.WHITE).requiresTool().strength(1.3f, 6.0f).slipperiness(0.98f).sounds(BlockSoundGroup.GLASS));
	public static final Block GANYMEDE_FROST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.WHITE).strength(0.3f).sounds(BlockSoundGroup.SNOW));

	public static final Block CALLISTO_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block CALLISTO_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.strength(0.5f)
			.slipperiness(0.98f)
			.sounds(BlockSoundGroup.GLASS));

	/** Dark ancient crust — Callisto's dominant surface. */
	public static final Block CALLISTO_DARK_CRUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.BLACK).requiresTool().strength(1.4f, 6.0f).sounds(BlockSoundGroup.STONE));
	/** Bright ejecta from fresh impacts. */
	public static final Block CALLISTO_EJECTA = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.OFF_WHITE).strength(0.5f).sounds(BlockSoundGroup.SAND));
	/** Raised crater / multi-ring rim rock. */
	public static final Block CALLISTO_RIM = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY).requiresTool().strength(1.6f, 7.0f).sounds(BlockSoundGroup.STONE));
	public static final Block CALLISTO_FROST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.WHITE).strength(0.3f).sounds(BlockSoundGroup.SNOW));

	// Additional Saturn Moons Blocks
	public static final Block RHEA_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block RHEA_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.strength(0.5f)
			.sounds(BlockSoundGroup.GLASS));

	// Additional Uranus Moons Blocks
	/** Oberon crust — darker icy rock than Titania. */
	public static final Block OBERON_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.55f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	/** Mid-dark powdered regolith of Oberon's ancient plains. */
	public static final Block OBERON_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.GRAY)
			.strength(0.55f)
			.sounds(BlockSoundGroup.SAND));

	/** Crustal ice — crater walls and highland frost. */
	public static final Block OBERON_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_GRAY)
			.requiresTool()
			.strength(1.0f, 6.0f)
			.slipperiness(0.98f)
			.sounds(BlockSoundGroup.GLASS));

	/** Dark crater-floor deposits — Hamlet / Othello floors and albedo patches. */
	public static final Block OBERON_DARK_DEPOSIT = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.BLACK)
			.requiresTool()
			.strength(1.1f, 6.0f)
			.slipperiness(0.97f)
			.sounds(BlockSoundGroup.STONE));

	/** Raised crater-rim ice / cliff frost — mountain walls of Hamlet & Othello. */
	public static final Block OBERON_RIM_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.OFF_WHITE)
			.requiresTool()
			.strength(0.95f, 5.5f)
			.slipperiness(0.99f)
			.luminance(s -> 1)
			.sounds(BlockSoundGroup.GLASS));

	/** Titania crust — light gray icy rock of ancient plains. */
	public static final Block TITANIA_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	/** Light-gray regolith of Titania's cratered ice plains. */
	public static final Block TITANIA_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_GRAY)
			.strength(0.55f)
			.sounds(BlockSoundGroup.SAND));

	/** Surface ice of plains and Uriel floor. */
	public static final Block TITANIA_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.OFF_WHITE)
			.requiresTool()
			.strength(1.0f, 6.0f)
			.slipperiness(0.98f)
			.sounds(BlockSoundGroup.GLASS));

	/** Steep Messina Chasmata walls, terraces, and crack floors. */
	public static final Block TITANIA_CHASMA_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.GRAY)
			.requiresTool()
			.strength(1.2f, 6.5f)
			.slipperiness(0.97f)
			.sounds(BlockSoundGroup.GLASS));

	/** Bright Uriel crater rim ice — Titania landing landmark. */
	public static final Block TITANIA_URIEL_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.WHITE)
			.requiresTool()
			.strength(0.9f, 5.0f)
			.slipperiness(0.99f)
			.luminance(s -> 2)
			.sounds(BlockSoundGroup.GLASS));

	// Asteroid Belt Blocks
	public static final Block ASTEROID_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block ASTEROID_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	// Saturn Rings
	public static final Block SATURN_RING_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.OFF_WHITE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.4f, 5.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block SATURN_RING_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.WHITE_GRAY)
			.strength(0.5f)
			.sounds(BlockSoundGroup.SAND));

	// Alpha Centauri A Blocks
	public static final Block ALPHA_CENTAURI_A_B_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_BLUE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block ALPHA_CENTAURI_A_B_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.BLUE)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	public static final Block ALPHA_CENTAURI_A_C_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_ORANGE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block ALPHA_CENTAURI_A_C_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.ORANGE)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	public static final Block ALPHA_CENTAURI_A_D_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block ALPHA_CENTAURI_A_D_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	// Alpha Centauri B Blocks
	public static final Block ALPHA_CENTAURI_B_B_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_YELLOW)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block ALPHA_CENTAURI_B_B_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.YELLOW)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	public static final Block ALPHA_CENTAURI_B_C_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_RED)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block ALPHA_CENTAURI_B_C_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.RED)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	// Kepler-138 b Blocks (ocean world - underwater stone)
	public static final Block KEPLER_138B_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block KEPLER_138B_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	// Kepler-22 b Blocks (ocean world - underwater floor)
	public static final Block KEPLER_22B_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));
	public static final Block KEPLER_22B_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	// Kepler-138 c/d Blocks (water worlds - underwater floor)
	public static final Block KEPLER_138C_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));
	public static final Block KEPLER_138C_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));
	public static final Block KEPLER_138D_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));
	public static final Block KEPLER_138D_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	// K2-18 b Blocks (Hycean - underwater floor)
	public static final Block K2_18B_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));
	public static final Block K2_18B_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	// K2-18 c Blocks (ocean world - underwater stone)
	public static final Block K2_18C_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block K2_18C_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	// GJ 1214 b Blocks (mini-Neptune - underwater floor)
	public static final Block GJ_1214B_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));
	public static final Block GJ_1214B_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	// TOI-1452 b Blocks (water world - underwater floor)
	public static final Block TOI_1452B_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));
	public static final Block TOI_1452B_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	// Barnard's Star planets (rocky M-dwarf worlds)
	public static final Block BARNARD_B_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_RED).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block BARNARD_B_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_ORANGE).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block BARNARD_C_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DIRT_BROWN).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block BARNARD_C_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_BROWN).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block BARNARD_D_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DEEPSLATE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block BARNARD_D_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block BARNARD_D_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE).strength(0.6f).slipperiness(0.98f).sounds(BlockSoundGroup.GLASS));

	// K2V b Blocks (Super Earth - warm planet with forests, jungles, deserts)
	public static final Block K2V_B_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_GREEN)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(1.5f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block K2V_B_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_YELLOW)
			.strength(0.6f)
			.sounds(BlockSoundGroup.SAND));

	// Planet Bricks (crafted from stone)
	public static final Block MARS_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_RED)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block VENUS_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_ORANGE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block MERCURY_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	// Moon Bricks (crafted from moon stone)
	public static final Block IO_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.YELLOW)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block EUROPA_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block TITAN_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.ORANGE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block ENCELADUS_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block MIRANDA_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block ARIEL_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block TRITON_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block NEREID_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	// ═══════════════════════════════════════════
	// Mars Pyramid Blocks (Янинская Пирамида)
	// ═══════════════════════════════════════════
	public static final Block MARS_PYRAMID_SANDSTONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_ORANGE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.5f, 8.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block MARS_PYRAMID_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_ORANGE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.5f, 8.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block MARS_PYRAMID_BRICKS_CRACKED = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_ORANGE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.0f, 6.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block MARS_PYRAMID_CHISELED = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_ORANGE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.5f, 8.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block MARS_PYRAMID_PILLAR = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_ORANGE)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(3.0f, 9.0f)
			.sounds(BlockSoundGroup.STONE));

	// ═══════════════════════════════════════════
	// Venus Citadel Blocks (Цитадель Пламени)
	// ═══════════════════════════════════════════
	public static final Block VENUS_CITADEL_OBSIDIAN = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.BLACK)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(4.0f, 12.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block VENUS_CITADEL_BRICKS = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DARK_RED)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(3.0f, 9.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block VENUS_CITADEL_BRICKS_CRACKED = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DARK_RED)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(2.5f, 7.0f)
			.sounds(BlockSoundGroup.STONE));

	public static final Block VENUS_CITADEL_CHISELED = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.DARK_RED)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(3.0f, 9.0f)
			.luminance(state -> 3)
			.sounds(BlockSoundGroup.STONE));

	public static final Block VENUS_CITADEL_BASALT = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_GRAY)
			.instrument(Instrument.BASEDRUM)
			.requiresTool()
			.strength(3.5f, 10.0f)
			.sounds(BlockSoundGroup.BASALT));

	// ═══ Mercury Solar Crypt ═══
	public static final Block MERCURY_CRYPT_BRICKS = new Block(AbstractBlock.Settings.create().mapColor(MapColor.ORANGE).instrument(Instrument.BASEDRUM).requiresTool().strength(4.0f, 10.0f).sounds(BlockSoundGroup.STONE));
	public static final Block MERCURY_CRYPT_CRACKED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.ORANGE).instrument(Instrument.BASEDRUM).requiresTool().strength(3.5f, 8.0f).sounds(BlockSoundGroup.STONE));
	public static final Block MERCURY_CRYPT_CHISELED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.YELLOW).instrument(Instrument.BASEDRUM).requiresTool().strength(4.0f, 10.0f).luminance(s -> 10).sounds(BlockSoundGroup.STONE));
	// ═══ Io Sulfur Forge ═══
	public static final Block IO_FORGE_BRICKS = new Block(AbstractBlock.Settings.create().mapColor(MapColor.TERRACOTTA_YELLOW).instrument(Instrument.BASEDRUM).requiresTool().strength(4.0f, 10.0f).sounds(BlockSoundGroup.STONE));
	public static final Block IO_FORGE_CRACKED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.TERRACOTTA_YELLOW).instrument(Instrument.BASEDRUM).requiresTool().strength(3.5f, 8.0f).sounds(BlockSoundGroup.STONE));
	public static final Block IO_FORGE_CHISELED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.YELLOW).instrument(Instrument.BASEDRUM).requiresTool().strength(4.0f, 10.0f).luminance(s -> 8).sounds(BlockSoundGroup.STONE));
	// ═══ Europa Ice Temple ═══
	public static final Block EUROPA_TEMPLE_BRICKS = new Block(AbstractBlock.Settings.create().mapColor(MapColor.LIGHT_BLUE).instrument(Instrument.BASEDRUM).requiresTool().strength(3.0f, 8.0f).sounds(BlockSoundGroup.GLASS).slipperiness(0.98f));
	public static final Block EUROPA_TEMPLE_CRACKED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.LIGHT_BLUE).instrument(Instrument.BASEDRUM).requiresTool().strength(2.5f, 6.0f).sounds(BlockSoundGroup.GLASS).slipperiness(0.98f));
	public static final Block EUROPA_TEMPLE_CHISELED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.CYAN).instrument(Instrument.BASEDRUM).requiresTool().strength(3.0f, 8.0f).luminance(s -> 7).sounds(BlockSoundGroup.GLASS));
	// ═══ Ganymede Magnetic Fortress ═══
	public static final Block GANYMEDE_FORT_BRICKS = new Block(AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).instrument(Instrument.BASEDRUM).requiresTool().strength(4.5f, 12.0f).sounds(BlockSoundGroup.DEEPSLATE_BRICKS));
	public static final Block GANYMEDE_FORT_CRACKED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.PURPLE).instrument(Instrument.BASEDRUM).requiresTool().strength(4.0f, 10.0f).sounds(BlockSoundGroup.DEEPSLATE_BRICKS));
	public static final Block GANYMEDE_FORT_CHISELED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.MAGENTA).instrument(Instrument.BASEDRUM).requiresTool().strength(4.5f, 12.0f).luminance(s -> 6).sounds(BlockSoundGroup.DEEPSLATE_BRICKS));
	// ═══ Callisto Crater Tomb ═══
	public static final Block CALLISTO_TOMB_BRICKS = new Block(AbstractBlock.Settings.create().mapColor(MapColor.BROWN).instrument(Instrument.BASEDRUM).requiresTool().strength(3.5f, 9.0f).sounds(BlockSoundGroup.STONE));
	public static final Block CALLISTO_TOMB_CRACKED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.BROWN).instrument(Instrument.BASEDRUM).requiresTool().strength(3.0f, 7.0f).sounds(BlockSoundGroup.STONE));
	public static final Block CALLISTO_TOMB_CHISELED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.TERRACOTTA_BROWN).instrument(Instrument.BASEDRUM).requiresTool().strength(3.5f, 9.0f).luminance(s -> 4).sounds(BlockSoundGroup.STONE));
	// ═══ Enceladus Geyser Labyrinth ═══
	public static final Block ENCELADUS_LAB_BRICKS = new Block(AbstractBlock.Settings.create().mapColor(MapColor.WHITE).instrument(Instrument.BASEDRUM).requiresTool().strength(3.0f, 8.0f).sounds(BlockSoundGroup.GLASS).slipperiness(0.98f));
	public static final Block ENCELADUS_LAB_CRACKED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.WHITE).instrument(Instrument.BASEDRUM).requiresTool().strength(2.5f, 6.0f).sounds(BlockSoundGroup.GLASS).slipperiness(0.98f));
	public static final Block ENCELADUS_LAB_CHISELED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.PALE_YELLOW).instrument(Instrument.BASEDRUM).requiresTool().strength(3.0f, 8.0f).luminance(s -> 6).sounds(BlockSoundGroup.GLASS));
	// ═══ DeeDee (Kuiper Belt) ═══
	public static final Block DEEDEE_STONE = new Block(AbstractBlock.Settings.create().mapColor(MapColor.BLACK).instrument(Instrument.BASEDRUM).requiresTool().strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block DEEDEE_DUST = new Block(AbstractBlock.Settings.create().mapColor(MapColor.TERRACOTTA_BLACK).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block DEEDEE_ICE = new Block(AbstractBlock.Settings.create().mapColor(MapColor.BLUE).strength(0.55f).slipperiness(0.98f).sounds(BlockSoundGroup.GLASS));
	/** Raised geological ridge / formation rock. */
	public static final Block DEEDEE_RIDGE = new Block(AbstractBlock.Settings.create().mapColor(MapColor.BLACK).instrument(Instrument.BASEDRUM).requiresTool().strength(1.8f, 7.0f).sounds(BlockSoundGroup.DEEPSLATE));
	/** Pale ice patches inside ancient crater floors. */
	public static final Block DEEDEE_CRATER_ICE = new Block(AbstractBlock.Settings.create().mapColor(MapColor.LIGHT_BLUE).strength(0.5f).slipperiness(0.98f).sounds(BlockSoundGroup.GLASS));
	// ═══ Miranda Fracture Abyss ═══
	public static final Block MIRANDA_ABYSS_BRICKS = new Block(AbstractBlock.Settings.create().mapColor(MapColor.LIGHT_GRAY).instrument(Instrument.BASEDRUM).requiresTool().strength(3.5f, 8.0f).sounds(BlockSoundGroup.STONE));
	public static final Block MIRANDA_ABYSS_CRACKED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.LIGHT_GRAY).instrument(Instrument.BASEDRUM).requiresTool().strength(3.0f, 7.0f).sounds(BlockSoundGroup.STONE));
	public static final Block MIRANDA_ABYSS_CHISELED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.WHITE).instrument(Instrument.BASEDRUM).requiresTool().strength(3.5f, 8.0f).luminance(s -> 4).sounds(BlockSoundGroup.STONE));
	// ═══ Ariel Radiant Bastion ═══
	public static final Block ARIEL_BASTION_BRICKS = new Block(AbstractBlock.Settings.create().mapColor(MapColor.PALE_PURPLE).instrument(Instrument.BASEDRUM).requiresTool().strength(3.5f, 8.0f).sounds(BlockSoundGroup.GLASS));
	public static final Block ARIEL_BASTION_CRACKED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.PALE_PURPLE).instrument(Instrument.BASEDRUM).requiresTool().strength(3.0f, 7.0f).sounds(BlockSoundGroup.GLASS));
	public static final Block ARIEL_BASTION_CHISELED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.WHITE).instrument(Instrument.BASEDRUM).requiresTool().strength(3.5f, 8.0f).luminance(s -> 10).sounds(BlockSoundGroup.GLASS));
	// ═══ Triton Nitrogen Crypt ═══
	public static final Block TRITON_CRYPT_BRICKS = new Block(AbstractBlock.Settings.create().mapColor(MapColor.TEAL).instrument(Instrument.BASEDRUM).requiresTool().strength(3.5f, 8.0f).sounds(BlockSoundGroup.GLASS).slipperiness(0.98f));
	public static final Block TRITON_CRYPT_CRACKED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.TEAL).instrument(Instrument.BASEDRUM).requiresTool().strength(3.0f, 7.0f).sounds(BlockSoundGroup.GLASS).slipperiness(0.98f));
	public static final Block TRITON_CRYPT_CHISELED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.CYAN).instrument(Instrument.BASEDRUM).requiresTool().strength(3.5f, 8.0f).luminance(s -> 6).sounds(BlockSoundGroup.GLASS));
	// ═══ Pluto Heart ═══
	public static final Block PLUTO_HEART_BRICKS = new Block(AbstractBlock.Settings.create().mapColor(MapColor.LIGHT_BLUE).instrument(Instrument.BASEDRUM).requiresTool().strength(4.0f, 10.0f).sounds(BlockSoundGroup.STONE));
	public static final Block PLUTO_HEART_CRACKED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.LIGHT_BLUE).instrument(Instrument.BASEDRUM).requiresTool().strength(3.5f, 8.0f).sounds(BlockSoundGroup.STONE));
	public static final Block PLUTO_HEART_CHISELED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.PALE_YELLOW).instrument(Instrument.BASEDRUM).requiresTool().strength(4.0f, 10.0f).luminance(s -> 8).sounds(BlockSoundGroup.STONE));
	// ═══ DeeDee Abyss of Oblivion ═══
	public static final Block DEEDEE_ABYSS_BRICKS = new Block(AbstractBlock.Settings.create().mapColor(MapColor.BLACK).instrument(Instrument.BASEDRUM).requiresTool().strength(5.0f, 12.0f).sounds(BlockSoundGroup.DEEPSLATE));
	public static final Block DEEDEE_ABYSS_CRACKED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.BLACK).instrument(Instrument.BASEDRUM).requiresTool().strength(4.5f, 10.0f).sounds(BlockSoundGroup.DEEPSLATE));
	public static final Block DEEDEE_ABYSS_CHISELED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.DARK_RED).instrument(Instrument.BASEDRUM).requiresTool().strength(5.0f, 12.0f).luminance(s -> 3).sounds(BlockSoundGroup.DEEPSLATE));
	// ═══ Titan Methane Citadel ═══
	public static final Block TITAN_CITADEL_BRICKS = new Block(AbstractBlock.Settings.create().mapColor(MapColor.TERRACOTTA_GREEN).instrument(Instrument.BASEDRUM).requiresTool().strength(4.0f, 10.0f).sounds(BlockSoundGroup.STONE));
	public static final Block TITAN_CITADEL_CRACKED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.TERRACOTTA_GREEN).instrument(Instrument.BASEDRUM).requiresTool().strength(3.5f, 8.0f).sounds(BlockSoundGroup.STONE));
	public static final Block TITAN_CITADEL_CHISELED = new Block(AbstractBlock.Settings.create().mapColor(MapColor.DARK_GREEN).instrument(Instrument.BASEDRUM).requiresTool().strength(4.0f, 10.0f).luminance(s -> 5).sounds(BlockSoundGroup.STONE));

	public static void register() {
		registerBlock("lunar_stone", LUNAR_STONE);
		registerBlock("lunar_dust", LUNAR_DUST);
		registerBlock("moon_rock", MOON_ROCK);
		registerBlock("lunar_rocket", LUNAR_ROCKET);
		registerBlock("lunar_rocket_level_2", LUNAR_ROCKET_LEVEL_2);
		registerBlock("lunar_rocket_level_3", LUNAR_ROCKET_LEVEL_3);
		registerBlock("lunar_rocket_level_4", LUNAR_ROCKET_LEVEL_4);
		registerBlock("classic_lunar_rocket", CLASSIC_LUNAR_ROCKET);
		registerBlockNoItem("rocket_hitbox", ROCKET_HITBOX);
		registerBlock("lunar_bricks", LUNAR_BRICKS);
		registerBlock("lunar_bricks_cracked", LUNAR_BRICKS_CRACKED);
		registerBlock("lunar_bricks_mossy", LUNAR_BRICKS_MOSSY);
		registerBlock("lunar_sanctum_chiseled", LUNAR_SANCTUM_CHISELED);
		registerBlock("rocket_dark", ROCKET_DARK);
		registerBlock("rocket_metal", ROCKET_METAL);
		GCGlobes.register();
		registerBlock("rocket_panel", ROCKET_PANEL);
		registerBlock("rocket_red", ROCKET_RED);
		registerBlock("worker_console", WORKER_CONSOLE);
		registerBlock("worker_crate", WORKER_CRATE);
		registerBlock("ship_constructor", SHIP_CONSTRUCTOR);
		registerBlock("space_glass", SPACE_GLASS);
		registerBlock("space_glass_pane", SPACE_GLASS_PANE);
		registerBlock("lunar_iron_ore", LUNAR_IRON_ORE);
		registerBlock("mars_stone", MARS_STONE);
		registerBlock("mars_dust", MARS_DUST);
		registerBlock("mars_snow", MARS_SNOW);
		registerBlock("martian_shrub", MARTIAN_SHRUB);
		registerBlock("mars_iron_ore", MARS_IRON_ORE);
		registerBlock("titanium_ore", TITANIUM_ORE);
		registerBlock("nickel_ore", NICKEL_ORE);
		registerBlock("uranium_ore", URANIUM_ORE);
		registerBlock("venus_stone", VENUS_STONE);
		registerBlock("venus_dust", VENUS_DUST);
		registerBlock("mercury_stone", MERCURY_STONE);
		registerBlock("mercury_dust", MERCURY_DUST);
		registerBlock("mercury_ice", MERCURY_ICE);
		registerBlock("turquoise_ore", TURQUOISE_ORE);
		registerBlock("solar_crystal_ore", SOLAR_CRYSTAL_ORE);
		// Jupiter Moons
		registerBlock("io_stone", IO_STONE);
		registerBlock("io_dust", IO_DUST);
		registerBlock("io_sulfur_yellow", IO_SULFUR_YELLOW);
		registerBlock("io_sulfur_orange", IO_SULFUR_ORANGE);
		registerBlock("io_sulfur_dark", IO_SULFUR_DARK);
		registerBlock("io_basalt", IO_BASALT);
		registerBlock("io_lava_rock", IO_LAVA_ROCK);
		registerBlock("europa_stone", EUROPA_STONE);
		registerBlock("europa_dust", EUROPA_DUST);
		registerBlock("europa_ice", EUROPA_ICE);
		registerBlock("europa_packed_ice", EUROPA_PACKED_ICE);
		registerBlock("europa_frost", EUROPA_FROST);
		registerBlock("europa_lineae", EUROPA_LINEAE);
		registerBlock("europa_chaos", EUROPA_CHAOS);
		// Saturn Moons
		registerBlock("titan_stone", TITAN_STONE);
		registerBlock("titan_dust", TITAN_DUST);
		registerBlock("enceladus_stone", ENCELADUS_STONE);
		registerBlock("enceladus_dust", ENCELADUS_DUST);
		registerBlock("enceladus_ice_crystal_ore", ENCELADUS_ICE_CRYSTAL_ORE);
		registerBlock("enceladus_ice_crystal_block", ENCELADUS_ICE_CRYSTAL_BLOCK);
		registerBlock("enceladus_ice", ENCELADUS_ICE);
		registerBlock("enceladus_packed_ice", ENCELADUS_PACKED_ICE);
		registerBlock("enceladus_frost", ENCELADUS_FROST);
		registerBlock("enceladus_fissure", ENCELADUS_FISSURE);
		registerBlock("enceladus_plume", ENCELADUS_PLUME);
		registerBlock("plume_salt_ore", PLUME_SALT_ORE);
		registerBlock("organic_ice", ORGANIC_ICE);
		registerBlockNoItem("methane_lake", METHANE_LAKE);
		registerBlock("methane_ice", METHANE_ICE);
		registerBlock("titan_tholins", TITAN_THOLINS);
		registerBlockNoItem("crude_oil", CRUDE_OIL);
		registerBlock("oil_refinery", OIL_REFINERY);
		registerBlock("titan_methane_refinery", TITAN_METHANE_REFINERY);
		registerBlock("coal_generator", COAL_GENERATOR);
		registerBlock("solar_panel", SOLAR_PANEL);
		registerBlock("energy_cable", ENERGY_CABLE);
		registerBlock("charger", CHARGER);
		registerBlock("oxygen_distributor", OXYGEN_DISTRIBUTOR);
		registerBlock("station_core", STATION_CORE);
		registerBlock("oxygen_dome", OXYGEN_DOME);
		registerBlock("iapetus_bright_ice", IAPETUS_BRIGHT_ICE);
		registerBlock("iapetus_dark_regolith", IAPETUS_DARK_REGOLITH);
		registerBlock("iapetus_stone", IAPETUS_STONE);
		registerBlock("iapetus_ridge_rock", IAPETUS_RIDGE_ROCK);
		registerBlock("phobos_regolith", PHOBOS_REGOLITH);
		registerBlock("phobos_stone", PHOBOS_STONE);
		registerBlock("phobos_crater_rock", PHOBOS_CRATER_ROCK);
		registerBlock("deimos_regolith", DEIMOS_REGOLITH);
		registerBlock("deimos_dust", DEIMOS_DUST);
		registerBlock("deimos_stone", DEIMOS_STONE);
		registerBlock("cassini_regolith_ore", CASSINI_REGOLITH_ORE);
		// Uranus Moons
		registerBlock("miranda_stone", MIRANDA_STONE);
		registerBlock("miranda_dust", MIRANDA_DUST);
		registerBlock("miranda_ice", MIRANDA_ICE);
		registerBlock("chevron_crystal_ore", CHEVRON_CRYSTAL_ORE);
		registerBlock("miranda_dense_titanium_ore", MIRANDA_DENSE_TITANIUM_ORE);
		registerBlock("ariel_stone", ARIEL_STONE);
		registerBlock("ariel_dust", ARIEL_DUST);
		registerBlock("ariel_ice", ARIEL_ICE);
		registerBlock("ariel_bright_ice", ARIEL_BRIGHT_ICE);
		registerBlock("umbriel_stone", UMBRIEL_STONE);
		registerBlock("umbriel_dust", UMBRIEL_DUST);
		registerBlock("umbriel_dark_ice", UMBRIEL_DARK_ICE);
		registerBlock("umbriel_wunda_ice", UMBRIEL_WUNDA_ICE);
		// Neptune Moons
		registerBlock("triton_stone", TRITON_STONE);
		registerBlock("triton_dust", TRITON_DUST);
		registerBlock("triton_ice", TRITON_ICE);
		registerBlock("triton_frost", TRITON_FROST);
		registerBlock("triton_dark_deposit", TRITON_DARK_DEPOSIT);
		registerBlock("triton_geyser", TRITON_GEYSER);
		registerBlock("nereid_stone", NEREID_STONE);
		registerBlock("nereid_dust", NEREID_DUST);
		// Dwarf Planets
		registerBlock("pluto_stone", PLUTO_STONE);
		registerBlock("pluto_ice", PLUTO_ICE);
		registerBlock("nitrogen_ice", NITROGEN_ICE);
		registerBlock("ceres_stone", CERES_STONE);
		registerBlock("ceres_dust", CERES_DUST);
		registerBlock("ceres_ice", CERES_ICE);
		registerBlock("ceres_salt", CERES_SALT);
		registerBlock("ceres_bricks", CERES_BRICKS);
		registerBlock("ceres_salt_ore", CERES_SALT_ORE);
		// Additional Jupiter Moons
		registerBlock("ganymede_stone", GANYMEDE_STONE);
		registerBlock("ganymede_ice", GANYMEDE_ICE);
		registerBlock("ganymede_bright_ice", GANYMEDE_BRIGHT_ICE);
		registerBlock("ganymede_dark", GANYMEDE_DARK);
		registerBlock("ganymede_groove", GANYMEDE_GROOVE);
		registerBlock("ganymede_ridge", GANYMEDE_RIDGE);
		registerBlock("ganymede_frost", GANYMEDE_FROST);
		registerBlock("callisto_stone", CALLISTO_STONE);
		registerBlock("callisto_ice", CALLISTO_ICE);
		registerBlock("callisto_dark_crust", CALLISTO_DARK_CRUST);
		registerBlock("callisto_ejecta", CALLISTO_EJECTA);
		registerBlock("callisto_rim", CALLISTO_RIM);
		registerBlock("callisto_frost", CALLISTO_FROST);
		// Additional Saturn Moons
		registerBlock("rhea_stone", RHEA_STONE);
		registerBlock("rhea_ice", RHEA_ICE);
		// Additional Uranus Moons
		registerBlock("oberon_stone", OBERON_STONE);
		registerBlock("oberon_dust", OBERON_DUST);
		registerBlock("oberon_ice", OBERON_ICE);
		registerBlock("oberon_dark_deposit", OBERON_DARK_DEPOSIT);
		registerBlock("oberon_rim_ice", OBERON_RIM_ICE);
		registerBlock("titania_stone", TITANIA_STONE);
		registerBlock("titania_dust", TITANIA_DUST);
		registerBlock("titania_ice", TITANIA_ICE);
		registerBlock("titania_chasma_ice", TITANIA_CHASMA_ICE);
		registerBlock("titania_uriel_ice", TITANIA_URIEL_ICE);
		// Asteroid Belt
		registerBlock("asteroid_stone", ASTEROID_STONE);
		registerBlock("asteroid_dust", ASTEROID_DUST);
		// Saturn Rings
		registerBlock("saturn_ring_stone", SATURN_RING_STONE);
		registerBlock("saturn_ring_dust", SATURN_RING_DUST);
		// Planet Bricks
		registerBlock("mars_bricks", MARS_BRICKS);
		registerBlock("venus_bricks", VENUS_BRICKS);
		registerBlock("mercury_bricks", MERCURY_BRICKS);
		// Alpha Centauri A Blocks
		registerBlock("alpha_centauri_a_b_stone", ALPHA_CENTAURI_A_B_STONE);
		registerBlock("alpha_centauri_a_b_dust", ALPHA_CENTAURI_A_B_DUST);
		registerBlock("alpha_centauri_a_c_stone", ALPHA_CENTAURI_A_C_STONE);
		registerBlock("alpha_centauri_a_c_dust", ALPHA_CENTAURI_A_C_DUST);
		registerBlock("alpha_centauri_a_d_stone", ALPHA_CENTAURI_A_D_STONE);
		registerBlock("alpha_centauri_a_d_dust", ALPHA_CENTAURI_A_D_DUST);
		// Alpha Centauri B Blocks
		registerBlock("alpha_centauri_b_b_stone", ALPHA_CENTAURI_B_B_STONE);
		registerBlock("alpha_centauri_b_b_dust", ALPHA_CENTAURI_B_B_DUST);
		registerBlock("alpha_centauri_b_c_stone", ALPHA_CENTAURI_B_C_STONE);
		registerBlock("alpha_centauri_b_c_dust", ALPHA_CENTAURI_B_C_DUST);
		// Kepler-138 b Blocks
		registerBlock("kepler_138b_stone", KEPLER_138B_STONE);
		registerBlock("kepler_138b_dust", KEPLER_138B_DUST);
		// Water worlds floor blocks
		registerBlock("kepler_22b_stone", KEPLER_22B_STONE);
		registerBlock("kepler_22b_dust", KEPLER_22B_DUST);
		registerBlock("kepler_138c_stone", KEPLER_138C_STONE);
		registerBlock("kepler_138c_dust", KEPLER_138C_DUST);
		registerBlock("kepler_138d_stone", KEPLER_138D_STONE);
		registerBlock("kepler_138d_dust", KEPLER_138D_DUST);
		registerBlock("k2_18b_stone", K2_18B_STONE);
		registerBlock("k2_18b_dust", K2_18B_DUST);
		// K2-18 c Blocks
		registerBlock("k2_18c_stone", K2_18C_STONE);
		registerBlock("k2_18c_dust", K2_18C_DUST);
		registerBlock("gj_1214b_stone", GJ_1214B_STONE);
		registerBlock("gj_1214b_dust", GJ_1214B_DUST);
		registerBlock("toi_1452b_stone", TOI_1452B_STONE);
		registerBlock("toi_1452b_dust", TOI_1452B_DUST);
		registerBlock("barnard_b_stone", BARNARD_B_STONE);
		registerBlock("barnard_b_dust", BARNARD_B_DUST);
		registerBlock("barnard_c_stone", BARNARD_C_STONE);
		registerBlock("barnard_c_dust", BARNARD_C_DUST);
		registerBlock("barnard_d_stone", BARNARD_D_STONE);
		registerBlock("barnard_d_dust", BARNARD_D_DUST);
		registerBlock("barnard_d_ice", BARNARD_D_ICE);
		// K2V b Blocks (Super Earth)
		registerBlock("k2v_b_stone", K2V_B_STONE);
		registerBlock("k2v_b_dust", K2V_B_DUST);
		// Moon Bricks
		registerBlock("io_bricks", IO_BRICKS);
		registerBlock("europa_bricks", EUROPA_BRICKS);
		registerBlock("titan_bricks", TITAN_BRICKS);
		registerBlock("enceladus_bricks", ENCELADUS_BRICKS);
		registerBlock("miranda_bricks", MIRANDA_BRICKS);
		registerBlock("ariel_bricks", ARIEL_BRICKS);
		registerBlock("triton_bricks", TRITON_BRICKS);
		registerBlock("nereid_bricks", NEREID_BRICKS);
		// Mars Pyramid
		registerBlock("mars_pyramid_sandstone", MARS_PYRAMID_SANDSTONE);
		registerBlock("mars_pyramid_bricks", MARS_PYRAMID_BRICKS);
		registerBlock("mars_pyramid_bricks_cracked", MARS_PYRAMID_BRICKS_CRACKED);
		registerBlock("mars_pyramid_chiseled", MARS_PYRAMID_CHISELED);
		registerBlock("mars_pyramid_pillar", MARS_PYRAMID_PILLAR);
		// Venus Citadel
		registerBlock("venus_citadel_obsidian", VENUS_CITADEL_OBSIDIAN);
		registerBlock("venus_citadel_bricks", VENUS_CITADEL_BRICKS);
		registerBlock("venus_citadel_bricks_cracked", VENUS_CITADEL_BRICKS_CRACKED);
		registerBlock("venus_citadel_chiseled", VENUS_CITADEL_CHISELED);
		registerBlock("venus_citadel_basalt", VENUS_CITADEL_BASALT);
		// Mercury Crypt
		registerBlock("mercury_crypt_bricks", MERCURY_CRYPT_BRICKS);
		registerBlock("mercury_crypt_cracked", MERCURY_CRYPT_CRACKED);
		registerBlock("mercury_crypt_chiseled", MERCURY_CRYPT_CHISELED);
		// Io Forge
		registerBlock("io_forge_bricks", IO_FORGE_BRICKS);
		registerBlock("io_forge_cracked", IO_FORGE_CRACKED);
		registerBlock("io_forge_chiseled", IO_FORGE_CHISELED);
		// Europa Temple
		registerBlock("europa_temple_bricks", EUROPA_TEMPLE_BRICKS);
		registerBlock("europa_temple_cracked", EUROPA_TEMPLE_CRACKED);
		registerBlock("europa_temple_chiseled", EUROPA_TEMPLE_CHISELED);
		// Ganymede Fortress
		registerBlock("ganymede_fort_bricks", GANYMEDE_FORT_BRICKS);
		registerBlock("ganymede_fort_cracked", GANYMEDE_FORT_CRACKED);
		registerBlock("ganymede_fort_chiseled", GANYMEDE_FORT_CHISELED);
		// Callisto Tomb
		registerBlock("callisto_tomb_bricks", CALLISTO_TOMB_BRICKS);
		registerBlock("callisto_tomb_cracked", CALLISTO_TOMB_CRACKED);
		registerBlock("callisto_tomb_chiseled", CALLISTO_TOMB_CHISELED);
		// Enceladus Labyrinth
		registerBlock("enceladus_lab_bricks", ENCELADUS_LAB_BRICKS);
		registerBlock("enceladus_lab_cracked", ENCELADUS_LAB_CRACKED);
		registerBlock("enceladus_lab_chiseled", ENCELADUS_LAB_CHISELED);
		// Titan Citadel
		registerBlock("titan_citadel_bricks", TITAN_CITADEL_BRICKS);
		registerBlock("titan_citadel_cracked", TITAN_CITADEL_CRACKED);
		registerBlock("titan_citadel_chiseled", TITAN_CITADEL_CHISELED);
		// DeeDee
		registerBlock("deedee_stone", DEEDEE_STONE);
		registerBlock("deedee_dust", DEEDEE_DUST);
		registerBlock("deedee_ice", DEEDEE_ICE);
		registerBlock("deedee_ridge", DEEDEE_RIDGE);
		registerBlock("deedee_crater_ice", DEEDEE_CRATER_ICE);
		// Miranda Abyss
		registerBlock("miranda_abyss_bricks", MIRANDA_ABYSS_BRICKS);
		registerBlock("miranda_abyss_cracked", MIRANDA_ABYSS_CRACKED);
		registerBlock("miranda_abyss_chiseled", MIRANDA_ABYSS_CHISELED);
		// Ariel Bastion
		registerBlock("ariel_bastion_bricks", ARIEL_BASTION_BRICKS);
		registerBlock("ariel_bastion_cracked", ARIEL_BASTION_CRACKED);
		registerBlock("ariel_bastion_chiseled", ARIEL_BASTION_CHISELED);
		// Triton Crypt
		registerBlock("triton_crypt_bricks", TRITON_CRYPT_BRICKS);
		registerBlock("triton_crypt_cracked", TRITON_CRYPT_CRACKED);
		registerBlock("triton_crypt_chiseled", TRITON_CRYPT_CHISELED);
		// Pluto Heart
		registerBlock("pluto_heart_bricks", PLUTO_HEART_BRICKS);
		registerBlock("pluto_heart_cracked", PLUTO_HEART_CRACKED);
		registerBlock("pluto_heart_chiseled", PLUTO_HEART_CHISELED);
		// DeeDee Abyss
		registerBlock("deedee_abyss_bricks", DEEDEE_ABYSS_BRICKS);
		registerBlock("deedee_abyss_cracked", DEEDEE_ABYSS_CRACKED);
		registerBlock("deedee_abyss_chiseled", DEEDEE_ABYSS_CHISELED);
		PlanetOreVariants.register();
	}

	static void registerBlock(String path, Block block) {
		Identifier id = GalacticubeMod.id(path);
		Registry.register(Registries.BLOCK, id, block);
		Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
	}

	private static void registerBlockNoItem(String path, Block block) {
		Identifier id = GalacticubeMod.id(path);
		Registry.register(Registries.BLOCK, id, block);
	}
}

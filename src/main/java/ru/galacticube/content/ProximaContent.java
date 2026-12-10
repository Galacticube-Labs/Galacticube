package ru.galacticube.content;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.enums.Instrument;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import ru.galacticube.GalacticubeMod;

import java.util.Set;

/**
 * 2.1 content: Proxima Centauri worlds (b / d / c) and Alpha Centauri unique resources.
 * Blocks + items live here so the (very large) GCBlocks / GCItems stay untouched.
 */
public final class ProximaContent {
	private ProximaContent() {}

	private static AbstractBlock.Settings rock(MapColor color, float hardness) {
		return AbstractBlock.Settings.create()
				.mapColor(color)
				.instrument(Instrument.BASEDRUM)
				.requiresTool()
				.strength(hardness, 6.0f)
				.sounds(BlockSoundGroup.STONE);
	}

	private static AbstractBlock.Settings soil(MapColor color) {
		return AbstractBlock.Settings.create().mapColor(color).strength(0.5f).sounds(BlockSoundGroup.SAND);
	}

	private static Block vein(MapColor color, int light) {
		return new ExperienceDroppingBlock(
				rock(color, 3.0f).luminance(s -> light),
				UniformIntProvider.create(1, 4));
	}

	// ---- Proxima b (temperate, flare-swept, anomaly fields) ----
	public static final Block PROXIMA_B_STONE = new Block(rock(MapColor.TERRACOTTA_BROWN, 1.5f));
	public static final Block PROXIMA_B_DUST = new Block(soil(MapColor.RED));
	public static final Block PROXIMA_B_BRICKS = new Block(rock(MapColor.TERRACOTTA_BROWN, 2.0f));
	public static final Block PROXIMA_B_ANOMALY = vein(MapColor.PINK, 9);

	// ---- Proxima d (scorched, short day) ----
	public static final Block PROXIMA_D_STONE = new Block(rock(MapColor.BROWN, 1.5f));
	public static final Block PROXIMA_D_DUST = new Block(soil(MapColor.ORANGE));
	public static final Block PROXIMA_D_BRICKS = new Block(rock(MapColor.BROWN, 2.0f));
	public static final Block PROXIMA_D_SLAG = vein(MapColor.ORANGE, 8);

	// ---- Proxima c (frozen, dark) ----
	public static final Block PROXIMA_C_STONE = new Block(rock(MapColor.BLUE, 1.5f));
	public static final Block PROXIMA_C_DUST = new Block(soil(MapColor.LIGHT_BLUE));
	public static final Block PROXIMA_C_BRICKS = new Block(rock(MapColor.BLUE, 2.0f));
	public static final Block PROXIMA_C_ICE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.LIGHT_BLUE).strength(0.6f).slipperiness(0.98f).sounds(BlockSoundGroup.GLASS));
	public static final Block PROXIMA_C_DARK_ICE = new ExperienceDroppingBlock(
			AbstractBlock.Settings.create().mapColor(MapColor.BLACK).strength(2.5f, 6.0f)
					.requiresTool().sounds(BlockSoundGroup.GLASS),
			UniformIntProvider.create(1, 4));

	// ---- Alpha Centauri unique resource veins ----
	public static final Block AC_A_B_VERDANT_VEIN = vein(MapColor.EMERALD_GREEN, 3);
	public static final Block AC_A_C_SOLAR_VEIN = vein(MapColor.YELLOW, 7);
	public static final Block AC_A_D_FROST_VEIN = vein(MapColor.LIGHT_BLUE, 2);
	public static final Block AC_B_B_OXIDE_VEIN = vein(MapColor.ORANGE, 0);
	public static final Block AC_B_C_SCORCHED_VEIN = vein(MapColor.BROWN, 4);

	// ---- Items ----
	public static final Item PROXIMA_FLARE_SHARD = new Item(new Item.Settings().maxCount(64));
	public static final Item PROXIMA_SURVEY_LOG = new Item(new Item.Settings().maxCount(16));
	public static final Item PROXIMA_STELLAR_SLAG = new Item(new Item.Settings().maxCount(64));
	public static final Item PROXIMA_D_PROBE_LOG = new Item(new Item.Settings().maxCount(16));
	public static final Item PROXIMA_DARK_ICE_SHARD = new Item(new Item.Settings().maxCount(64));
	public static final Item PROXIMA_C_ARCHIVE_LOG = new Item(new Item.Settings().maxCount(16));
	public static final Item CENTAURI_VERDANT_CRYSTAL = new Item(new Item.Settings().maxCount(64));
	public static final Item CENTAURI_SOLAR_GLASS = new Item(new Item.Settings().maxCount(64));
	public static final Item CENTAURI_FROST_ALLOY_SAMPLE = new Item(new Item.Settings().maxCount(64));
	public static final Item TOLIMAN_OXIDE = new Item(new Item.Settings().maxCount(64));
	public static final Item TOLIMAN_SCORCHED_ORE = new Item(new Item.Settings().maxCount(64));

	private static void block(String path, Block block) {
		GCBlocks.registerBlock(path, block);
	}

	private static void item(String path, Item item) {
		Registry.register(Registries.ITEM, GalacticubeMod.id(path), item);
	}

	public static void register() {
		block("proxima_b_stone", PROXIMA_B_STONE);
		block("proxima_b_dust", PROXIMA_B_DUST);
		block("proxima_b_bricks", PROXIMA_B_BRICKS);
		block("proxima_b_anomaly", PROXIMA_B_ANOMALY);
		block("proxima_d_stone", PROXIMA_D_STONE);
		block("proxima_d_dust", PROXIMA_D_DUST);
		block("proxima_d_bricks", PROXIMA_D_BRICKS);
		block("proxima_d_slag", PROXIMA_D_SLAG);
		block("proxima_c_stone", PROXIMA_C_STONE);
		block("proxima_c_dust", PROXIMA_C_DUST);
		block("proxima_c_bricks", PROXIMA_C_BRICKS);
		block("proxima_c_ice", PROXIMA_C_ICE);
		block("proxima_c_dark_ice", PROXIMA_C_DARK_ICE);
		block("alpha_centauri_a_b_verdant_vein", AC_A_B_VERDANT_VEIN);
		block("alpha_centauri_a_c_solar_vein", AC_A_C_SOLAR_VEIN);
		block("alpha_centauri_a_d_frost_vein", AC_A_D_FROST_VEIN);
		block("alpha_centauri_b_b_oxide_vein", AC_B_B_OXIDE_VEIN);
		block("alpha_centauri_b_c_scorched_vein", AC_B_C_SCORCHED_VEIN);

		item("proxima_flare_shard", PROXIMA_FLARE_SHARD);
		item("proxima_survey_log", PROXIMA_SURVEY_LOG);
		item("proxima_stellar_slag", PROXIMA_STELLAR_SLAG);
		item("proxima_d_probe_log", PROXIMA_D_PROBE_LOG);
		item("proxima_dark_ice_shard", PROXIMA_DARK_ICE_SHARD);
		item("proxima_c_archive_log", PROXIMA_C_ARCHIVE_LOG);
		item("centauri_verdant_crystal", CENTAURI_VERDANT_CRYSTAL);
		item("centauri_solar_glass", CENTAURI_SOLAR_GLASS);
		item("centauri_frost_alloy_sample", CENTAURI_FROST_ALLOY_SAMPLE);
		item("toliman_oxide", TOLIMAN_OXIDE);
		item("toliman_scorched_ore", TOLIMAN_SCORCHED_ORE);
	}

	private static void add(ItemGroup.Entries entries, Set<Item> added, ItemConvertible c) {
		if (added.add(c.asItem())) entries.add(c);
	}

	/** Creative-tab entries (called from {@link GCItemGroup}). */
	public static void fillGroup(ItemGroup.Entries entries, Set<Item> added) {
		for (ItemConvertible c : new ItemConvertible[]{
				PROXIMA_B_STONE, PROXIMA_B_DUST, PROXIMA_B_BRICKS, PROXIMA_B_ANOMALY,
				PROXIMA_FLARE_SHARD, PROXIMA_SURVEY_LOG,
				PROXIMA_D_STONE, PROXIMA_D_DUST, PROXIMA_D_BRICKS, PROXIMA_D_SLAG,
				PROXIMA_STELLAR_SLAG, PROXIMA_D_PROBE_LOG,
				PROXIMA_C_STONE, PROXIMA_C_DUST, PROXIMA_C_BRICKS, PROXIMA_C_ICE, PROXIMA_C_DARK_ICE,
				PROXIMA_DARK_ICE_SHARD, PROXIMA_C_ARCHIVE_LOG,
				AC_A_B_VERDANT_VEIN, CENTAURI_VERDANT_CRYSTAL,
				AC_A_C_SOLAR_VEIN, CENTAURI_SOLAR_GLASS,
				AC_A_D_FROST_VEIN, CENTAURI_FROST_ALLOY_SAMPLE,
				AC_B_B_OXIDE_VEIN, TOLIMAN_OXIDE,
				AC_B_C_SCORCHED_VEIN, TOLIMAN_SCORCHED_ORE
		}) {
			add(entries, added, c);
		}
	}
}

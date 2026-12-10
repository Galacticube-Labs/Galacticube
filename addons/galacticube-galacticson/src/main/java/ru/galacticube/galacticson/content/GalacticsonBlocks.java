package ru.galacticube.galacticson.content;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.enums.Instrument;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import ru.galacticube.galacticson.GalacticsonMod;

public final class GalacticsonBlocks {
	private GalacticsonBlocks() {}

	public static final Block VALARIS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block VALARIS_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block SERLIS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block SERLIS_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block FERNA_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block FERNA_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block SAERIS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block SAERIS_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block LIORA_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block LIORA_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block NIRIA_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block NIRIA_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block TALMAR_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block TALMAR_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block KVION_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block KVION_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block KARTOS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block KARTOS_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block FIFTH_BELT_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block FIFTH_BELT_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block ENVERA_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block ENVERA_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block NEVARIA_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block NEVARIA_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block EFIRIUM_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block EFIRIUM_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block ARGENIS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block ARGENIS_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block SAIROS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block SAIROS_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block FIRES_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block FIRES_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block DALOR_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block DALOR_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block KEARIS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block KEARIS_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block SEIRN_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block SEIRN_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block TOREN_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block TOREN_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block RENIS_BELT_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block RENIS_BELT_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block ERLIS_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block ERLIS_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));
	public static final Block VION_STONE = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()
			.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));
	public static final Block VION_DUST = new Block(AbstractBlock.Settings.create()
			.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));

	public static void register() {
		register("valaris_stone", VALARIS_STONE);
		register("valaris_dust", VALARIS_DUST);
		register("serlis_stone", SERLIS_STONE);
		register("serlis_dust", SERLIS_DUST);
		register("ferna_stone", FERNA_STONE);
		register("ferna_dust", FERNA_DUST);
		register("saeris_stone", SAERIS_STONE);
		register("saeris_dust", SAERIS_DUST);
		register("liora_stone", LIORA_STONE);
		register("liora_dust", LIORA_DUST);
		register("niria_stone", NIRIA_STONE);
		register("niria_dust", NIRIA_DUST);
		register("talmar_stone", TALMAR_STONE);
		register("talmar_dust", TALMAR_DUST);
		register("kvion_stone", KVION_STONE);
		register("kvion_dust", KVION_DUST);
		register("kartos_stone", KARTOS_STONE);
		register("kartos_dust", KARTOS_DUST);
		register("fifth_belt_stone", FIFTH_BELT_STONE);
		register("fifth_belt_dust", FIFTH_BELT_DUST);
		register("envera_stone", ENVERA_STONE);
		register("envera_dust", ENVERA_DUST);
		register("nevaria_stone", NEVARIA_STONE);
		register("nevaria_dust", NEVARIA_DUST);
		register("efirium_stone", EFIRIUM_STONE);
		register("efirium_dust", EFIRIUM_DUST);
		register("argenis_stone", ARGENIS_STONE);
		register("argenis_dust", ARGENIS_DUST);
		register("sairos_stone", SAIROS_STONE);
		register("sairos_dust", SAIROS_DUST);
		register("fires_stone", FIRES_STONE);
		register("fires_dust", FIRES_DUST);
		register("dalor_stone", DALOR_STONE);
		register("dalor_dust", DALOR_DUST);
		register("kearis_stone", KEARIS_STONE);
		register("kearis_dust", KEARIS_DUST);
		register("seirn_stone", SEIRN_STONE);
		register("seirn_dust", SEIRN_DUST);
		register("toren_stone", TOREN_STONE);
		register("toren_dust", TOREN_DUST);
		register("renis_belt_stone", RENIS_BELT_STONE);
		register("renis_belt_dust", RENIS_BELT_DUST);
		register("erlis_stone", ERLIS_STONE);
		register("erlis_dust", ERLIS_DUST);
		register("vion_stone", VION_STONE);
		register("vion_dust", VION_DUST);
	}

	private static void register(String path, Block block) {
		Registry.register(Registries.BLOCK, GalacticsonMod.id(path), block);
		Registry.register(Registries.ITEM, GalacticsonMod.id(path), new BlockItem(block, new Item.Settings()));
	}
}

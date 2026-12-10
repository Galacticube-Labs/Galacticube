package ru.galacticube.content;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.enums.Instrument;
import net.minecraft.sound.BlockSoundGroup;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.blocks.PlanetGlobeBlock;

import java.util.ArrayList;
import java.util.List;

/** All planet/moon desk globes. Registered via {@link #register()}. */
public final class GCGlobes {
	private GCGlobes() {}

	private static AbstractBlock.Settings settings() {
		return AbstractBlock.Settings.create()
				.mapColor(MapColor.IRON_GRAY)
				.instrument(Instrument.BASEDRUM)
				.strength(1.2f, 3.0f)
				.sounds(BlockSoundGroup.METAL)
				.nonOpaque();
	}

	private static final List<Block> ALL = new ArrayList<>();

	private static Block create(String id) {
		Block block = new PlanetGlobeBlock(settings(), GalacticubeMod.id("textures/block/globe/" + id + ".png"));
		ALL.add(block);
		return block;
	}

	public static final Block MERCURY = create("mercury");
	public static final Block VENUS = create("venus");
	public static final Block EARTH = create("earth");
	public static final Block MOON = create("moon");
	public static final Block MARS = create("mars");
	public static final Block JUPITER = create("jupiter");
	public static final Block SATURN = create("saturn");
	public static final Block URANUS = create("uranus");
	public static final Block NEPTUNE = create("neptune");
	public static final Block PLUTO = create("pluto");
	public static final Block CERES = create("ceres");
	public static final Block PHOBOS = create("phobos");
	public static final Block DEIMOS = create("deimos");
	public static final Block IO = create("io");
	public static final Block EUROPA = create("europa");
	public static final Block GANYMEDE = create("ganymede");
	public static final Block CALLISTO = create("callisto");
	public static final Block TITAN = create("titan");
	public static final Block ENCELADUS = create("enceladus");
	public static final Block RHEA = create("rhea");
	public static final Block IAPETUS = create("iapetus");
	public static final Block MIRANDA = create("miranda");
	public static final Block ARIEL = create("ariel");
	public static final Block UMBRIEL = create("umbriel");
	public static final Block TITANIA = create("titania");
	public static final Block OBERON = create("oberon");
	public static final Block TRITON = create("triton");
	public static final Block NEREID = create("nereid");
	public static final Block ASTEROID_BELT = create("asteroid_belt");
	public static final Block SATURN_RINGS = create("saturn_rings");
	public static final Block DEEDEE = create("deedee");
	public static final Block PROXIMA_B = create("proxima_b");
	public static final Block PROXIMA_C = create("proxima_c");
	public static final Block PROXIMA_D = create("proxima_d");
	public static final Block ALPHA_CENTAURI_A_B = create("alpha_centauri_a_b");
	public static final Block ALPHA_CENTAURI_A_C = create("alpha_centauri_a_c");
	public static final Block ALPHA_CENTAURI_A_D = create("alpha_centauri_a_d");
	public static final Block ALPHA_CENTAURI_B_B = create("alpha_centauri_b_b");
	public static final Block ALPHA_CENTAURI_B_C = create("alpha_centauri_b_c");
	public static final Block BARNARD_B = create("barnard_b");
	public static final Block BARNARD_C = create("barnard_c");
	public static final Block BARNARD_D = create("barnard_d");
	public static final Block KEPLER_22B = create("kepler_22b");
	public static final Block KEPLER_138B = create("kepler_138b");
	public static final Block KEPLER_138C = create("kepler_138c");
	public static final Block KEPLER_138D = create("kepler_138d");
	public static final Block K2_18B = create("k2_18b");
	public static final Block K2_18C = create("k2_18c");
	public static final Block GJ_1214B = create("gj_1214b");
	public static final Block TOI_1452B = create("toi_1452b");
	public static final Block K2V_B = create("k2v_b");
	public static final Block K2V_C = create("k2v_c");
	public static final Block K2V_D_E = create("k2v_d_e");

	/** Every globe block, in registration order. */
	public static Block[] all() {
		return ALL.toArray(Block[]::new);
	}

	public static void register() {
		GCBlocks.registerBlock("globe_mercury", MERCURY);
		GCBlocks.registerBlock("globe_venus", VENUS);
		GCBlocks.registerBlock("globe_earth", EARTH);
		GCBlocks.registerBlock("globe_moon", MOON);
		GCBlocks.registerBlock("globe_mars", MARS);
		GCBlocks.registerBlock("globe_jupiter", JUPITER);
		GCBlocks.registerBlock("globe_saturn", SATURN);
		GCBlocks.registerBlock("globe_uranus", URANUS);
		GCBlocks.registerBlock("globe_neptune", NEPTUNE);
		GCBlocks.registerBlock("globe_pluto", PLUTO);
		GCBlocks.registerBlock("globe_ceres", CERES);
		GCBlocks.registerBlock("globe_phobos", PHOBOS);
		GCBlocks.registerBlock("globe_deimos", DEIMOS);
		GCBlocks.registerBlock("globe_io", IO);
		GCBlocks.registerBlock("globe_europa", EUROPA);
		GCBlocks.registerBlock("globe_ganymede", GANYMEDE);
		GCBlocks.registerBlock("globe_callisto", CALLISTO);
		GCBlocks.registerBlock("globe_titan", TITAN);
		GCBlocks.registerBlock("globe_enceladus", ENCELADUS);
		GCBlocks.registerBlock("globe_rhea", RHEA);
		GCBlocks.registerBlock("globe_iapetus", IAPETUS);
		GCBlocks.registerBlock("globe_miranda", MIRANDA);
		GCBlocks.registerBlock("globe_ariel", ARIEL);
		GCBlocks.registerBlock("globe_umbriel", UMBRIEL);
		GCBlocks.registerBlock("globe_titania", TITANIA);
		GCBlocks.registerBlock("globe_oberon", OBERON);
		GCBlocks.registerBlock("globe_triton", TRITON);
		GCBlocks.registerBlock("globe_nereid", NEREID);
		GCBlocks.registerBlock("globe_asteroid_belt", ASTEROID_BELT);
		GCBlocks.registerBlock("globe_saturn_rings", SATURN_RINGS);
		GCBlocks.registerBlock("globe_deedee", DEEDEE);
		GCBlocks.registerBlock("globe_proxima_b", PROXIMA_B);
		GCBlocks.registerBlock("globe_proxima_c", PROXIMA_C);
		GCBlocks.registerBlock("globe_proxima_d", PROXIMA_D);
		GCBlocks.registerBlock("globe_alpha_centauri_a_b", ALPHA_CENTAURI_A_B);
		GCBlocks.registerBlock("globe_alpha_centauri_a_c", ALPHA_CENTAURI_A_C);
		GCBlocks.registerBlock("globe_alpha_centauri_a_d", ALPHA_CENTAURI_A_D);
		GCBlocks.registerBlock("globe_alpha_centauri_b_b", ALPHA_CENTAURI_B_B);
		GCBlocks.registerBlock("globe_alpha_centauri_b_c", ALPHA_CENTAURI_B_C);
		GCBlocks.registerBlock("globe_barnard_b", BARNARD_B);
		GCBlocks.registerBlock("globe_barnard_c", BARNARD_C);
		GCBlocks.registerBlock("globe_barnard_d", BARNARD_D);
		GCBlocks.registerBlock("globe_kepler_22b", KEPLER_22B);
		GCBlocks.registerBlock("globe_kepler_138b", KEPLER_138B);
		GCBlocks.registerBlock("globe_kepler_138c", KEPLER_138C);
		GCBlocks.registerBlock("globe_kepler_138d", KEPLER_138D);
		GCBlocks.registerBlock("globe_k2_18b", K2_18B);
		GCBlocks.registerBlock("globe_k2_18c", K2_18C);
		GCBlocks.registerBlock("globe_gj_1214b", GJ_1214B);
		GCBlocks.registerBlock("globe_toi_1452b", TOI_1452B);
		GCBlocks.registerBlock("globe_k2v_b", K2V_B);
		GCBlocks.registerBlock("globe_k2v_c", K2V_C);
		GCBlocks.registerBlock("globe_k2v_d_e", K2V_D_E);
	}
}

package ru.galacticube.content;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.enums.Instrument;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.intprovider.UniformIntProvider;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Per-planet variants of iron / nickel / titanium / uranium ore.
 * Existing {@code lunar_iron_ore} and {@code mars_iron_ore} are reused.
 */
public final class PlanetOreVariants {
	public static final String[] PLANETS = {
			"lunar", "mars", "venus", "mercury", "io", "europa", "ganymede", "callisto",
			"titan", "enceladus", "rhea", "iapetus", "phobos", "deimos", "miranda", "ariel", "umbriel",
			"oberon", "titania", "triton", "nereid", "pluto", "ceres", "asteroid", "deedee",
			"alpha_centauri_a_b", "alpha_centauri_a_c", "alpha_centauri_a_d",
			"alpha_centauri_b_b", "alpha_centauri_b_c",
			"proxima_b", "proxima_d", "proxima_c",
			"kepler_22b", "kepler_138b", "kepler_138c", "kepler_138d",
			"k2_18b", "k2_18c", "gj_1214b", "toi_1452b", "k2v_b",
			"barnard_b", "barnard_c", "barnard_d"
	};

	public static final String[] KINDS = {"iron", "nickel", "titanium", "uranium"};

	private static final Map<String, Block> BLOCKS = new LinkedHashMap<>();

	private PlanetOreVariants() {}

	public static Block get(String planet, String kind) {
		return BLOCKS.get(planet + "_" + kind + "_ore");
	}

	public static Block asteroid(String kind) {
		return get("asteroid", kind);
	}

	public static void register() {
		BLOCKS.put("lunar_iron_ore", GCBlocks.LUNAR_IRON_ORE);
		BLOCKS.put("mars_iron_ore", GCBlocks.MARS_IRON_ORE);

		for (String planet : PLANETS) {
			for (String kind : KINDS) {
				String id = planet + "_" + kind + "_ore";
				if (BLOCKS.containsKey(id)) continue;
				int minXp = kind.equals("uranium") ? 2 : (kind.equals("titanium") ? 1 : 0);
				int maxXp = kind.equals("uranium") ? 5 : (kind.equals("titanium") ? 3 : 2);
				Block block = new ExperienceDroppingBlock(
						AbstractBlock.Settings.create()
								.mapColor(colorFor(kind))
								.instrument(Instrument.BASEDRUM)
								.requiresTool()
								.strength(3.0f, 3.0f)
								.sounds(BlockSoundGroup.STONE),
						UniformIntProvider.create(minXp, maxXp));
				GCBlocks.registerBlock(id, block);
				BLOCKS.put(id, block);
			}
		}
	}

	private static MapColor colorFor(String kind) {
		return switch (kind) {
			case "uranium" -> MapColor.GREEN;
			case "titanium" -> MapColor.LIGHT_BLUE;
			case "nickel" -> MapColor.GOLD;
			default -> MapColor.STONE_GRAY;
		};
	}
}

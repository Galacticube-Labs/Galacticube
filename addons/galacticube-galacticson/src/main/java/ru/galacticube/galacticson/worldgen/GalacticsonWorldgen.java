package ru.galacticube.galacticson.worldgen;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.PlacedFeature;
import ru.galacticube.galacticson.GalacticsonMod;
import ru.galacticube.galacticson.content.GalacticsonBlocks;

public final class GalacticsonWorldgen {
	private GalacticsonWorldgen() {}

	public static void register() {
		Registry.register(Registries.FEATURE, GalacticsonMod.id("valaris_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.VALARIS_DUST, () -> GalacticsonBlocks.VALARIS_STONE));
		RegistryKey<PlacedFeature> VALARIS_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("valaris_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("valaris"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, VALARIS_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("serlis_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.SERLIS_DUST, () -> GalacticsonBlocks.SERLIS_STONE));
		RegistryKey<PlacedFeature> SERLIS_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("serlis_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("serlis"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, SERLIS_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("ferna_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.FERNA_DUST, () -> GalacticsonBlocks.FERNA_STONE));
		RegistryKey<PlacedFeature> FERNA_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("ferna_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("ferna"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, FERNA_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("saeris_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.SAERIS_DUST, () -> GalacticsonBlocks.SAERIS_STONE));
		RegistryKey<PlacedFeature> SAERIS_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("saeris_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("saeris"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, SAERIS_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("liora_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.LIORA_DUST, () -> GalacticsonBlocks.LIORA_STONE));
		RegistryKey<PlacedFeature> LIORA_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("liora_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("liora"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, LIORA_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("niria_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.NIRIA_DUST, () -> GalacticsonBlocks.NIRIA_STONE));
		RegistryKey<PlacedFeature> NIRIA_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("niria_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("niria"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, NIRIA_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("talmar_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.TALMAR_DUST, () -> GalacticsonBlocks.TALMAR_STONE));
		RegistryKey<PlacedFeature> TALMAR_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("talmar_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("talmar"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, TALMAR_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("kvion_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.KVION_DUST, () -> GalacticsonBlocks.KVION_STONE));
		RegistryKey<PlacedFeature> KVION_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("kvion_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("kvion"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, KVION_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("kartos_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.KARTOS_DUST, () -> GalacticsonBlocks.KARTOS_STONE));
		RegistryKey<PlacedFeature> KARTOS_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("kartos_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("kartos"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, KARTOS_SURF);
		Feature<DefaultFeatureConfig> FIFTH_BELT_AST = Registry.register(Registries.FEATURE, GalacticsonMod.id("fifth_belt_asteroids"),
				new GalacticsonAsteroidFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.FIFTH_BELT_STONE, () -> GalacticsonBlocks.FIFTH_BELT_DUST));
		RegistryKey<PlacedFeature> FIFTH_BELT_PLACED = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("fifth_belt_asteroids"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("fifth_belt"))),
				GenerationStep.Feature.LOCAL_MODIFICATIONS, FIFTH_BELT_PLACED);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("envera_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.ENVERA_DUST, () -> GalacticsonBlocks.ENVERA_STONE));
		RegistryKey<PlacedFeature> ENVERA_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("envera_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("envera"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, ENVERA_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("nevaria_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.NEVARIA_DUST, () -> GalacticsonBlocks.NEVARIA_STONE));
		RegistryKey<PlacedFeature> NEVARIA_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("nevaria_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("nevaria"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, NEVARIA_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("efirium_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.EFIRIUM_DUST, () -> GalacticsonBlocks.EFIRIUM_STONE));
		RegistryKey<PlacedFeature> EFIRIUM_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("efirium_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("efirium"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, EFIRIUM_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("argenis_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.ARGENIS_DUST, () -> GalacticsonBlocks.ARGENIS_STONE));
		RegistryKey<PlacedFeature> ARGENIS_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("argenis_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("argenis"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, ARGENIS_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("sairos_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.SAIROS_DUST, () -> GalacticsonBlocks.SAIROS_STONE));
		RegistryKey<PlacedFeature> SAIROS_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("sairos_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("sairos"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, SAIROS_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("fires_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.FIRES_DUST, () -> GalacticsonBlocks.FIRES_STONE));
		RegistryKey<PlacedFeature> FIRES_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("fires_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("fires"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, FIRES_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("dalor_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.DALOR_DUST, () -> GalacticsonBlocks.DALOR_STONE));
		RegistryKey<PlacedFeature> DALOR_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("dalor_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("dalor"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, DALOR_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("kearis_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.KEARIS_DUST, () -> GalacticsonBlocks.KEARIS_STONE));
		RegistryKey<PlacedFeature> KEARIS_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("kearis_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("kearis"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, KEARIS_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("seirn_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.SEIRN_DUST, () -> GalacticsonBlocks.SEIRN_STONE));
		RegistryKey<PlacedFeature> SEIRN_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("seirn_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("seirn"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, SEIRN_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("toren_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.TOREN_DUST, () -> GalacticsonBlocks.TOREN_STONE));
		RegistryKey<PlacedFeature> TOREN_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("toren_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("toren"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, TOREN_SURF);
		Feature<DefaultFeatureConfig> RENIS_BELT_AST = Registry.register(Registries.FEATURE, GalacticsonMod.id("renis_belt_asteroids"),
				new GalacticsonAsteroidFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.RENIS_BELT_STONE, () -> GalacticsonBlocks.RENIS_BELT_DUST));
		RegistryKey<PlacedFeature> RENIS_BELT_PLACED = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("renis_belt_asteroids"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("renis_belt"))),
				GenerationStep.Feature.LOCAL_MODIFICATIONS, RENIS_BELT_PLACED);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("erlis_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.ERLIS_DUST, () -> GalacticsonBlocks.ERLIS_STONE));
		RegistryKey<PlacedFeature> ERLIS_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("erlis_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("erlis"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, ERLIS_SURF);
		Registry.register(Registries.FEATURE, GalacticsonMod.id("vion_surface"),
				new DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.VION_DUST, () -> GalacticsonBlocks.VION_STONE));
		RegistryKey<PlacedFeature> VION_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("vion_surface"));
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("vion"))),
				GenerationStep.Feature.TOP_LAYER_MODIFICATION, VION_SURF);
	}
}

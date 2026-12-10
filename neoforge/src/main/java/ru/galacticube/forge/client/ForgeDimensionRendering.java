package ru.galacticube.forge.client;

import net.minecraft.client.render.DimensionEffects;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Forge counterpart of Fabric's {@code DimensionRenderingRegistry}.
 * Stores per-world sky/cloud/weather renderers (dispatched from {@code ForgeWorldRendererMixin})
 * and dimension effects (registered via {@link RegisterDimensionSpecialEffectsEvent}).
 */
public final class ForgeDimensionRendering {
	private ForgeDimensionRendering() {}

	@FunctionalInterface
	public interface SkyRenderer {
		void render(ForgeWorldRenderContext context);
	}

	@FunctionalInterface
	public interface CloudRenderer {
		void render(ForgeWorldRenderContext context);
	}

	@FunctionalInterface
	public interface WeatherRenderer {
		void render(ForgeWorldRenderContext context);
	}

	private static final Map<Identifier, DimensionEffects> EFFECTS = new LinkedHashMap<>();
	private static final Map<RegistryKey<World>, SkyRenderer> SKY = new LinkedHashMap<>();
	private static final Map<RegistryKey<World>, CloudRenderer> CLOUDS = new LinkedHashMap<>();
	private static final Map<RegistryKey<World>, WeatherRenderer> WEATHER = new LinkedHashMap<>();

	public static void registerDimensionEffects(Identifier id, DimensionEffects effects) {
		EFFECTS.put(id, effects);
	}

	public static void registerSkyRenderer(RegistryKey<World> key, SkyRenderer renderer) {
		SKY.put(key, renderer);
	}

	public static void registerCloudRenderer(RegistryKey<World> key, CloudRenderer renderer) {
		CLOUDS.put(key, renderer);
	}

	public static void registerWeatherRenderer(RegistryKey<World> key, WeatherRenderer renderer) {
		WEATHER.put(key, renderer);
	}

	public static SkyRenderer getSkyRenderer(RegistryKey<World> key) {
		return SKY.get(key);
	}

	public static CloudRenderer getCloudRenderer(RegistryKey<World> key) {
		return CLOUDS.get(key);
	}

	public static WeatherRenderer getWeatherRenderer(RegistryKey<World> key) {
		return WEATHER.get(key);
	}

	public static void onRegisterDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
		for (Map.Entry<Identifier, DimensionEffects> e : EFFECTS.entrySet()) {
			event.register(e.getKey(), e.getValue());
		}
	}
}

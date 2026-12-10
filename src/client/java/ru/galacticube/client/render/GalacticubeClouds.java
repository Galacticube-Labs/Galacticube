package ru.galacticube.client.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;

/**
 * No clouds in vacuum / thin-atmosphere Galacticube worlds.
 * Thick atmospheres (Venus, Titan, Hycean) keep their cloud passes.
 */
public final class GalacticubeClouds {
	private GalacticubeClouds() {}

	public static boolean shouldDisableClouds() {
		ClientWorld world = MinecraftClient.getInstance().world;
		if (world == null) {
			return false;
		}
		Identifier id = world.getRegistryKey().getValue();
		String ns = id.getNamespace();
		if (!"galacticube".equals(ns) && !ns.startsWith("galacticube_")) {
			return false;
		}
		return switch (id.getPath()) {
			case "venus", "titan", "k2_18b", "gj_1214b", "europa" -> false;
			default -> true;
		};
	}
}

package ru.galacticube.content;

import net.minecraft.world.GameRules;

public final class GCGameRules {
	private GCGameRules() {}

	public static final GameRules.Key<GameRules.BooleanRule> REQUIRE_ROCKET_FUEL =
			GameRules.register(
					"requireRocketFuel",
					GameRules.Category.PLAYER,
					GameRules.BooleanRule.create(false));

	public static void register() {
		// Keys are registered by static init; method exists so callers can force class load.
	}

	public static void forceDisabled(net.minecraft.server.MinecraftServer server) {
		server.getGameRules().get(REQUIRE_ROCKET_FUEL).set(false, server);
	}
}

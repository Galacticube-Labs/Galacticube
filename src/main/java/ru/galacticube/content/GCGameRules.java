package ru.galacticube.content;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.world.GameRules;

/**
 * Galacticube gamerules.
 * <p>
 * {@code requireRocketFuel}: when true, rockets need {@link GCItems#ROCKET_FUEL} to launch.
 */
public final class GCGameRules {
	private GCGameRules() {}

	/**
	 * Always {@code false}: rockets launch without fuel.
	 * Kept as a gamerule key for datapack/compat; server start forces it off.
	 */
	public static final GameRules.Key<GameRules.BooleanRule> REQUIRE_ROCKET_FUEL =
			GameRuleRegistry.register(
					"requireRocketFuel",
					GameRules.Category.PLAYER,
					GameRuleFactory.createBooleanRule(false));

	public static void register() {
		// Keys are registered by static init; method exists so callers can force class load.
	}

	/** Force {@code requireRocketFuel false} on every world (overrides saved value). */
	public static void forceDisabled(net.minecraft.server.MinecraftServer server) {
		server.getGameRules().get(REQUIRE_ROCKET_FUEL).set(false, server);
	}
}

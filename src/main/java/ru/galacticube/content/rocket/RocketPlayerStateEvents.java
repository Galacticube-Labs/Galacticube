package ru.galacticube.content.rocket;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.GalacticubeMod;

/**
 * Fixes player / rocket state when leaving/joining:
 * - clears NoGravity and pose so players don't relog as "random blocks"
 * - frees the pad if the pilot disconnects mid-countdown / mid-flight / mid-map
 * - clears stuck client rocket overlay on join
 */
public final class RocketPlayerStateEvents {
	private RocketPlayerStateEvents() {}

	public static void register() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			server.execute(() -> {
				// If BE still thinks this UUID is piloting (crash mid-flight), free the pad
				LunarRocketBlockEntity.releaseAllOwnedBy(player);
				RocketSeatTracker.unseat(player.getUuid());
				PlanetArrival.clearPlayerMotion(player);
				LunarRocketLaunchNetworking.sendFlightSync(player, BlockPos.ORIGIN, 0);
				LunarRocketLaunchNetworking.sendCountdown(player, BlockPos.ORIGIN, 0);
				LunarRocketLaunchNetworking.sendSeatSync(player, false, null);
				ru.galacticube.gameplay.MissionLogGift.giveIfNeeded(player);
				GalacticubeMod.LOGGER.info("Player join cleanup applied for {}", player.getName().getString());
			});
		});

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			server.execute(() -> {
				LunarRocketBlockEntity.releaseAllOwnedBy(player);
				RocketSeatTracker.unseat(player.getUuid());
				PlanetArrival.clearPlayerMotion(player);
				GalacticubeMod.LOGGER.info("Player disconnect rocket release for {}", player.getName().getString());
			});
		});
	}
}

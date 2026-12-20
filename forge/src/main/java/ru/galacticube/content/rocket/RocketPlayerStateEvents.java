package ru.galacticube.content.rocket;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import ru.galacticube.GalacticubeMod;

public final class RocketPlayerStateEvents {
	private RocketPlayerStateEvents() {}

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
			if (!(event.getEntity() instanceof ServerPlayerEntity player)) return;
			MinecraftServer server = player.getServer();
			if (server == null) return;
			server.execute(() -> {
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

		MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
			if (!(event.getEntity() instanceof ServerPlayerEntity player)) return;
			MinecraftServer server = player.getServer();
			if (server == null) return;
			server.execute(() -> {
				LunarRocketBlockEntity.releaseAllOwnedBy(player);
				RocketSeatTracker.unseat(player.getUuid());
				PlanetArrival.clearPlayerMotion(player);
				GalacticubeMod.LOGGER.info("Player disconnect rocket release for {}", player.getName().getString());
			});
		});
	}
}

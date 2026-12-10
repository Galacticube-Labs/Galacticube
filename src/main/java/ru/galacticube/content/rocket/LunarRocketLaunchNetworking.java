package ru.galacticube.content.rocket;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.GalacticubeMod;

public final class LunarRocketLaunchNetworking {
	private LunarRocketLaunchNetworking() {}

	public static final Identifier LAUNCH = GalacticubeMod.id("lunar_rocket_launch");
	public static final Identifier UNSEAT = GalacticubeMod.id("lunar_rocket_unseat");
	public static final Identifier COUNTDOWN_SYNC = GalacticubeMod.id("lunar_rocket_countdown_sync");
	public static final Identifier FLIGHT_SYNC = GalacticubeMod.id("lunar_rocket_flight_sync");
	public static final Identifier SEAT_SYNC = GalacticubeMod.id("lunar_rocket_seat_sync");
	public static final Identifier SELECT_DESTINATION = GalacticubeMod.id("select_destination");
	public static final Identifier OPEN_DESTINATION_SCREEN = GalacticubeMod.id("open_destination_screen");

	public static void registerC2S() {
		ServerPlayNetworking.registerGlobalReceiver(LAUNCH, (server, player, handler, buf, responseSender) -> {
			BlockPos pos = buf.readBlockPos();
			server.execute(() -> handleLaunch(player, pos));
		});
		
		ServerPlayNetworking.registerGlobalReceiver(UNSEAT, (server, player, handler, buf, responseSender) -> {
			BlockPos pos = buf.readBlockPos();
			server.execute(() -> handleUnseat(player, pos));
		});
		
		ServerPlayNetworking.registerGlobalReceiver(SELECT_DESTINATION, (server, player, handler, buf, responseSender) -> {
			BlockPos pos = buf.readBlockPos();
			String destination = buf.readString();
			server.execute(() -> handleDestinationSelect(player, pos, destination));
		});
	}
	
	public static void registerS2C() {
		// Client-side registration will be in client package
	}

	/** Seat is at base + (1, 1, 1) for the 2×2 rocket footprint. */
	private static boolean isNearRocketSeat(ServerPlayerEntity player, BlockPos pos) {
		return player.squaredDistanceTo(pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0) <= 8.0 * 8.0;
	}

	private static void handleLaunch(ServerPlayerEntity player, BlockPos pos) {
		if (player.getWorld() == null) {
			ru.galacticube.GalacticubeMod.LOGGER.warn("handleLaunch: player world is null");
			player.sendMessage(net.minecraft.text.Text.translatable("message.galacticube.rocket_launch_failed"), true);
			return;
		}
		if (!isNearRocketSeat(player, pos)) {
			ru.galacticube.GalacticubeMod.LOGGER.warn("handleLaunch: player too far from rocket seat");
			player.sendMessage(net.minecraft.text.Text.translatable("message.galacticube.rocket_not_found"), true);
			return;
		}

		BlockEntity be = player.getWorld().getBlockEntity(pos);
		if (!(be instanceof LunarRocketBlockEntity rocketBe)) {
			ru.galacticube.GalacticubeMod.LOGGER.warn("handleLaunch: block entity at {} is not a rocket", pos);
			player.sendMessage(net.minecraft.text.Text.translatable("message.galacticube.rocket_not_found"), true);
			return;
		}

		ru.galacticube.GalacticubeMod.LOGGER.info("handleLaunch: calling tryStartLaunch for player {} at {}",
			player.getName().getString(), pos);
		rocketBe.tryStartLaunch(player);
	}
	
	private static void handleUnseat(ServerPlayerEntity player, BlockPos pos) {
		if (player.getWorld() == null) return;
		if (!isNearRocketSeat(player, pos)) return;

		BlockEntity be = player.getWorld().getBlockEntity(pos);
		if (!(be instanceof LunarRocketBlockEntity rocketBe)) return;

		rocketBe.unseatPlayer(player);
	}
	
	private static void handleDestinationSelect(ServerPlayerEntity player, BlockPos pos, String destination) {
		if (player.getWorld() == null || player.getServer() == null) {
			ru.galacticube.GalacticubeMod.LOGGER.error("handleDestinationSelect: player world or server is null");
			return;
		}

		ru.galacticube.GalacticubeMod.LOGGER.info("handleDestinationSelect: player={}, pos={}, destination={}",
				player.getName().getString(), pos, destination);

		// Prefer server seat tracker over client packet (anti-desync / wrong pad in multiplayer)
		BlockPos tracked = RocketSeatTracker.getRocketPos(player.getUuid());
		if (tracked != null) {
			pos = tracked;
		}

		LunarRocketBlockEntity rocketBe = findOwnedRocketWaiting(player, pos);
		if (rocketBe == null) {
			ru.galacticube.GalacticubeMod.LOGGER.error(
					"Rocket not found/owned for {} at {} (player world {})",
					player.getName().getString(), pos, player.getWorld().getRegistryKey());
			player.sendMessage(net.minecraft.text.Text.translatable("message.galacticube.rocket_not_found"), false);
			PlanetArrival.clearPlayerMotion(player);
			RocketSeatTracker.unseat(player.getUuid());
			sendSeatSync(player, false, null);
			sendFlightSync(player, BlockPos.ORIGIN, 0);
			return;
		}

		ru.galacticube.GalacticubeMod.LOGGER.info("Found owned rocket at {}, teleporting to {}",
				rocketBe.getPos(), destination);
		rocketBe.teleportPlayer(player, destination);
	}

	/**
	 * Resolve the rocket this player actually launched — never grab another world's pad
	 * at the same BlockPos (classic multiplayer bug when Overworld was searched first).
	 */
	private static LunarRocketBlockEntity findOwnedRocketWaiting(ServerPlayerEntity player, BlockPos pos) {
		java.util.UUID id = player.getUuid();
		LunarRocketBlockEntity fallback = null;
		for (net.minecraft.server.world.ServerWorld world : player.getServer().getWorlds()) {
			BlockEntity be = world.getBlockEntity(pos);
			if (!(be instanceof LunarRocketBlockEntity rocket)) continue;
			if (!id.equals(rocket.getLaunchingPlayerId())) continue;
			if (rocket.isWaitingForDestination()) {
				return rocket;
			}
			fallback = rocket;
		}
		return fallback;
	}
	
	public static void openDestinationScreen(ServerPlayerEntity player, BlockPos pos) {
		// Получаем уровень ракеты из BlockEntity
		int rocketLevel = 1;
		if (player.getWorld() != null) {
			BlockEntity be = player.getWorld().getBlockEntity(pos);
			if (be instanceof LunarRocketBlockEntity rocketBe) {
				rocketLevel = rocketBe.getRocketLevel();
			}
		}
		
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeBlockPos(pos);
		buf.writeInt(rocketLevel);
		ServerPlayNetworking.send(player, OPEN_DESTINATION_SCREEN, buf);
	}
	
	public static void sendCountdown(ServerPlayerEntity player, BlockPos pos, int countdown) {
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeBlockPos(pos);
		buf.writeInt(countdown);
		ServerPlayNetworking.send(player, COUNTDOWN_SYNC, buf);
	}
	
	/**
	 * First-person ascent overlay (sky + rocket glued to camera).
	 * Must go ONLY to the pilot — broadcasting makes every nearby player "become the rocket".
	 */
	public static void sendFlightSync(ServerPlayerEntity player, BlockPos originalPos, int flightTicksRemaining) {
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeBlockPos(originalPos);
		buf.writeInt(flightTicksRemaining);
		ServerPlayNetworking.send(player, FLIGHT_SYNC, buf);
	}

	/** Clear stuck ascent overlays for everyone in the world (ticks=0 only). */
	public static void clearFlightOverlayInWorld(net.minecraft.server.world.ServerWorld world) {
		if (world == null) return;
		for (ServerPlayerEntity p : world.getPlayers()) {
			sendFlightSync(p, BlockPos.ORIGIN, 0);
		}
	}

	/** Tell the client whether this player is seated (so Space launches instead of jumping). */
	public static void sendSeatSync(ServerPlayerEntity player, boolean seated, BlockPos rocketPos) {
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeBoolean(seated);
		buf.writeBoolean(rocketPos != null);
		if (rocketPos != null) {
			buf.writeBlockPos(rocketPos);
		}
		ServerPlayNetworking.send(player, SEAT_SYNC, buf);
	}
}




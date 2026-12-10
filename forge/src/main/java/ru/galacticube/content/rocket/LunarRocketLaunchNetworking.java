package ru.galacticube.content.rocket;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.forge.ForgeNetwork;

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
		ForgeNetwork.registerC2S(LAUNCH, (player, buf) -> {
			BlockPos pos = buf.readBlockPos();
			handleLaunch(player, pos);
		});

		ForgeNetwork.registerC2S(UNSEAT, (player, buf) -> {
			BlockPos pos = buf.readBlockPos();
			handleUnseat(player, pos);
		});

		ForgeNetwork.registerC2S(SELECT_DESTINATION, (player, buf) -> {
			BlockPos pos = buf.readBlockPos();
			String destination = buf.readString();
			handleDestinationSelect(player, pos, destination);
		});
	}

	public static void registerS2C() {
	}

	private static boolean isNearRocketSeat(ServerPlayerEntity player, BlockPos pos) {
		return player.squaredDistanceTo(pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0) <= 8.0 * 8.0;
	}

	private static void handleLaunch(ServerPlayerEntity player, BlockPos pos) {
		if (player.getWorld() == null) {
			GalacticubeMod.LOGGER.warn("handleLaunch: player world is null");
			player.sendMessage(net.minecraft.text.Text.translatable("message.galacticube.rocket_launch_failed"), true);
			return;
		}
		if (!isNearRocketSeat(player, pos)) {
			GalacticubeMod.LOGGER.warn("handleLaunch: player too far from rocket seat");
			player.sendMessage(net.minecraft.text.Text.translatable("message.galacticube.rocket_not_found"), true);
			return;
		}

		BlockEntity be = player.getWorld().getBlockEntity(pos);
		if (!(be instanceof LunarRocketBlockEntity rocketBe)) {
			GalacticubeMod.LOGGER.warn("handleLaunch: block entity at {} is not a rocket", pos);
			player.sendMessage(net.minecraft.text.Text.translatable("message.galacticube.rocket_not_found"), true);
			return;
		}

		GalacticubeMod.LOGGER.info("handleLaunch: calling tryStartLaunch for player {} at {}",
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
			GalacticubeMod.LOGGER.error("handleDestinationSelect: player world or server is null");
			return;
		}

		GalacticubeMod.LOGGER.info("handleDestinationSelect: player={}, pos={}, destination={}",
				player.getName().getString(), pos, destination);

		BlockPos tracked = RocketSeatTracker.getRocketPos(player.getUuid());
		if (tracked != null) {
			pos = tracked;
		}

		LunarRocketBlockEntity rocketBe = findOwnedRocketWaiting(player, pos);
		if (rocketBe == null) {
			GalacticubeMod.LOGGER.error(
					"Rocket not found/owned for {} at {} (player world {})",
					player.getName().getString(), pos, player.getWorld().getRegistryKey());
			player.sendMessage(net.minecraft.text.Text.translatable("message.galacticube.rocket_not_found"), false);
			PlanetArrival.clearPlayerMotion(player);
			RocketSeatTracker.unseat(player.getUuid());
			sendSeatSync(player, false, null);
			sendFlightSync(player, BlockPos.ORIGIN, 0);
			return;
		}

		GalacticubeMod.LOGGER.info("Found owned rocket at {}, teleporting to {}",
				rocketBe.getPos(), destination);
		rocketBe.teleportPlayer(player, destination);
	}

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
		int rocketLevel = 1;
		if (player.getWorld() != null) {
			BlockEntity be = player.getWorld().getBlockEntity(pos);
			if (be instanceof LunarRocketBlockEntity rocketBe) {
				rocketLevel = rocketBe.getRocketLevel();
			}
		}

		PacketByteBuf buf = ForgeNetwork.createBuf();
		buf.writeBlockPos(pos);
		buf.writeInt(rocketLevel);
		ForgeNetwork.sendToPlayer(player, OPEN_DESTINATION_SCREEN, buf);
	}

	public static void sendCountdown(ServerPlayerEntity player, BlockPos pos, int countdown) {
		PacketByteBuf buf = ForgeNetwork.createBuf();
		buf.writeBlockPos(pos);
		buf.writeInt(countdown);
		ForgeNetwork.sendToPlayer(player, COUNTDOWN_SYNC, buf);
	}

	public static void sendFlightSync(ServerPlayerEntity player, BlockPos originalPos, int flightTicksRemaining) {
		PacketByteBuf buf = ForgeNetwork.createBuf();
		buf.writeBlockPos(originalPos);
		buf.writeInt(flightTicksRemaining);
		ForgeNetwork.sendToPlayer(player, FLIGHT_SYNC, buf);
	}

	public static void clearFlightOverlayInWorld(net.minecraft.server.world.ServerWorld world) {
		if (world == null) return;
		for (ServerPlayerEntity p : world.getPlayers()) {
			sendFlightSync(p, BlockPos.ORIGIN, 0);
		}
	}

	public static void sendSeatSync(ServerPlayerEntity player, boolean seated, BlockPos rocketPos) {
		PacketByteBuf buf = ForgeNetwork.createBuf();
		buf.writeBoolean(seated);
		buf.writeBoolean(rocketPos != null);
		if (rocketPos != null) {
			buf.writeBlockPos(rocketPos);
		}
		ForgeNetwork.sendToPlayer(player, SEAT_SYNC, buf);
	}
}

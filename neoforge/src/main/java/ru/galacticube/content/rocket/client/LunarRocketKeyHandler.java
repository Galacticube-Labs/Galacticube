package ru.galacticube.content.rocket.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import ru.galacticube.content.rocket.LunarRocketLaunchNetworking;
import ru.galacticube.content.rocket.RocketSeatTracker;
import ru.galacticube.forge.ForgeNetwork;

public class LunarRocketKeyHandler {
	private static boolean wasSneaking;
	private static boolean wasJumping;

	public static boolean isLocalPlayerSeated() {
		MinecraftClient client = MinecraftClient.getInstance();
		return client.player != null && RocketSeatTracker.isSeated(client.player.getUuid());
	}

	public static BlockPos getSeatedRocketPos() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null) return null;
		return RocketSeatTracker.getRocketPos(client.player.getUuid());
	}

	public static void register() {
		ForgeNetwork.registerS2C(LunarRocketLaunchNetworking.COUNTDOWN_SYNC, (client, buf) -> {
			BlockPos pos = buf.readBlockPos();
			int countdown = buf.readInt();
			LunarRocketBlockEntityClient.setCountdown(pos, countdown);
		});

		ForgeNetwork.registerS2C(LunarRocketLaunchNetworking.SEAT_SYNC, (client, buf) -> {
			boolean seated = buf.readBoolean();
			boolean hasPos = buf.readBoolean();
			BlockPos pos = hasPos ? buf.readBlockPos() : null;
			if (client.player == null) return;
			if (seated && pos != null) {
				RocketSeatTracker.seat(client.player.getUuid(), pos);
				client.player.setNoGravity(true);
				client.player.setVelocity(0, 0, 0);
			} else {
				RocketSeatTracker.unseat(client.player.getUuid());
				client.player.setNoGravity(false);
				client.player.setVelocity(0, 0, 0);
				FlyingRocketRenderer.clear();
			}
		});

		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
			MinecraftClient client = MinecraftClient.getInstance();
			if (client == null) return;
			if (event.phase == TickEvent.Phase.START) {
				if (client.player == null || client.world == null || client.isPaused() || client.currentScreen != null) {
					return;
				}
				if (!isLocalPlayerSeated()) {
					return;
				}
				BlockPos rocketPos = getSeatedRocketPos();
				boolean sneak = client.options.sneakKey.isPressed();
				boolean jump = client.options.jumpKey.isPressed();

				if (sneak && !wasSneaking && rocketPos != null) {
					PacketByteBuf buf = ForgeNetwork.createBuf();
					buf.writeBlockPos(rocketPos);
					ForgeNetwork.sendToServer(LunarRocketLaunchNetworking.UNSEAT, buf);
				}

				if (jump && !wasJumping && rocketPos != null) {
					PacketByteBuf buf = ForgeNetwork.createBuf();
					buf.writeBlockPos(rocketPos);
					ForgeNetwork.sendToServer(LunarRocketLaunchNetworking.LAUNCH, buf);
				}

				wasSneaking = sneak;
				wasJumping = jump;
			} else if (event.phase == TickEvent.Phase.END) {
				if (client.player == null || client.world == null || client.isPaused()) {
					wasSneaking = false;
					wasJumping = false;
					return;
				}
				if (client.currentScreen != null) {
					wasSneaking = client.options.sneakKey.isPressed();
					wasJumping = client.options.jumpKey.isPressed();
					return;
				}
				if (!isLocalPlayerSeated()) {
					wasSneaking = client.options.sneakKey.isPressed();
					wasJumping = client.options.jumpKey.isPressed();
					return;
				}
				while (client.options.jumpKey.wasPressed()) {}
				while (client.options.sneakKey.wasPressed()) {}
			}
		});
	}
}

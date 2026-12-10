package ru.galacticube.content.rocket.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.content.rocket.LunarRocketLaunchNetworking;
import ru.galacticube.content.rocket.RocketSeatTracker;

/**
 * Rocket controls while seated:
 * <ul>
 *   <li>Space (jump) — launch (jump itself is cancelled by {@code ClientPlayerEntityMixin})</li>
 *   <li>Shift (sneak) — exit</li>
 * </ul>
 * Seating is driven by {@link LunarRocketLaunchNetworking#SEAT_SYNC}, not pose/noGravity.
 */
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
		ClientPlayNetworking.registerGlobalReceiver(LunarRocketLaunchNetworking.COUNTDOWN_SYNC, (client, handler, buf, responseSender) -> {
			BlockPos pos = buf.readBlockPos();
			int countdown = buf.readInt();
			LunarRocketBlockEntityClient.setCountdown(pos, countdown);
		});

		ClientPlayNetworking.registerGlobalReceiver(LunarRocketLaunchNetworking.SEAT_SYNC, (client, handler, buf, responseSender) -> {
			boolean seated = buf.readBoolean();
			boolean hasPos = buf.readBoolean();
			BlockPos pos = hasPos ? buf.readBlockPos() : null;
			client.execute(() -> {
				if (client.player == null) return;
				if (seated && pos != null) {
					RocketSeatTracker.seat(client.player.getUuid(), pos);
					client.player.setNoGravity(true);
					client.player.setVelocity(0, 0, 0);
				} else {
					RocketSeatTracker.unseat(client.player.getUuid());
					client.player.setNoGravity(false);
					client.player.setVelocity(0, 0, 0);
					// Bail-out during countdown must cancel ascent sky / flying rocket overlay
					FlyingRocketRenderer.clear();
				}
			});
		});

		// START: detect Space/Shift before movement applies jump
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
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
				PacketByteBuf buf = PacketByteBufs.create();
				buf.writeBlockPos(rocketPos);
				ClientPlayNetworking.send(LunarRocketLaunchNetworking.UNSEAT, buf);
			}

			if (jump && !wasJumping && rocketPos != null) {
				PacketByteBuf buf = PacketByteBufs.create();
				buf.writeBlockPos(rocketPos);
				ClientPlayNetworking.send(LunarRocketLaunchNetworking.LAUNCH, buf);
			}

			wasSneaking = sneak;
			wasJumping = jump;
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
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
			// Drain wasPressed so vanilla doesn't keep edge-triggers
			while (client.options.jumpKey.wasPressed()) {}
			while (client.options.sneakKey.wasPressed()) {}
		});
	}
}

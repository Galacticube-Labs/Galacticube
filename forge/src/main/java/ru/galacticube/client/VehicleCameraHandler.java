package ru.galacticube.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import ru.galacticube.content.rocket.client.LunarRocketKeyHandler;
import ru.galacticube.content.vehicle.PlanetaryRoverEntity;

public final class VehicleCameraHandler {
	private static boolean wasMounted;
	private static float zoomMul = 1.0f;
	private static float prevZoomMul = 1.0f;
	private static float targetZoomMul = 1.0f;

	private static final float ZOOM_LERP = 0.065f;
	private static final float ROCKET_ZOOM = 2.8f;
	private static final float ROVER_ZOOM = 2.35f;

	private VehicleCameraHandler() {}

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
			if (event.phase != TickEvent.Phase.END) return;
			MinecraftClient client = MinecraftClient.getInstance();
			if (client != null) tick(client);
		});
	}

	public static float zoomMultiplier() {
		MinecraftClient client = MinecraftClient.getInstance();
		float td = client != null ? client.getTickDelta() : 1.0f;
		return MathHelper.lerp(td, prevZoomMul, zoomMul);
	}

	public static boolean shouldBoostCamera() {
		return zoomMultiplier() > 1.01f;
	}

	private static void tick(MinecraftClient client) {
		prevZoomMul = zoomMul;

		if (client.player == null || client.world == null) {
			wasMounted = false;
			targetZoomMul = 1.0f;
			zoomMul += (1.0f - zoomMul) * ZOOM_LERP;
			snapIfClose();
			return;
		}

		boolean rocket = LunarRocketKeyHandler.isLocalPlayerSeated();
		boolean rover = client.player.getVehicle() instanceof PlanetaryRoverEntity;
		boolean mounted = rocket || rover;

		if (mounted && !wasMounted) {
			client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
			targetZoomMul = rover ? ROVER_ZOOM : ROCKET_ZOOM;
		} else if (!mounted) {
			targetZoomMul = 1.0f;
		} else {
			targetZoomMul = rover ? ROVER_ZOOM : ROCKET_ZOOM;
		}

		zoomMul += (targetZoomMul - zoomMul) * ZOOM_LERP;
		snapIfClose();
		wasMounted = mounted;
	}

	private static void snapIfClose() {
		if (Math.abs(zoomMul - targetZoomMul) < 0.004f) {
			zoomMul = targetZoomMul;
		}
	}
}

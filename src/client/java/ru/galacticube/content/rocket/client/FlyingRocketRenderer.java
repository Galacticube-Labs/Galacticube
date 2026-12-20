package ru.galacticube.content.rocket.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.galacticube.content.GCBlocks;

public class FlyingRocketRenderer {
	private static final Logger LOGGER = LoggerFactory.getLogger("Galacticube/FlyingRocketRenderer");
	private static BlockPos originalRocketPos = null;
	private static int flightTicksRemaining = 0;
	private static final int IN_SPACE = -1;
	/** World the player launched from (for ascent planet disc). */
	private static net.minecraft.registry.RegistryKey<net.minecraft.world.World> departureWorld = null;

	public static void setFlightState(BlockPos originalPos, int ticksRemaining) {
		if (ticksRemaining == 0) {
			originalRocketPos = null;
			flightTicksRemaining = 0;
			departureWorld = null;
			return;
		}
		boolean newAscent = flightTicksRemaining <= 0 && ticksRemaining > 0;
		boolean changed = flightTicksRemaining != ticksRemaining
				|| originalRocketPos == null
				|| !originalRocketPos.equals(originalPos);
		originalRocketPos = originalPos;
		flightTicksRemaining = ticksRemaining;
		if (newAscent || (changed && departureWorld == null)) {
			MinecraftClient client = MinecraftClient.getInstance();
			if (client.world != null) {
				departureWorld = client.world.getRegistryKey();
			}
			RocketAscentSky.onDepartureWorldChanged();
		}
		if (changed && (ticksRemaining > 0 || ticksRemaining == IN_SPACE)) {
			LOGGER.debug("Flight state set: pos={}, ticks={}, departure={}", originalPos, ticksRemaining, departureWorld);
		}
	}

	public static void clear() {
		originalRocketPos = null;
		flightTicksRemaining = 0;
		departureWorld = null;
		RocketAscentSky.onDepartureWorldChanged();
	}

	public static net.minecraft.registry.RegistryKey<net.minecraft.world.World> getDepartureWorld() {
		return departureWorld;
	}

	public static void tick() {
		// If the local player left the seat, never keep the "I am the rocket" overlay.
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player != null
				&& !ru.galacticube.content.rocket.RocketSeatTracker.isSeated(client.player.getUuid())
				&& (flightTicksRemaining > 0 || flightTicksRemaining == IN_SPACE)) {
			clear();
			return;
		}
		if (flightTicksRemaining > 0) {
			flightTicksRemaining--;
			if (flightTicksRemaining <= 0 && flightTicksRemaining != IN_SPACE) {
				originalRocketPos = null;
			}
		}
	}

	public static void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, float tickDelta) {
		if (originalRocketPos == null || (flightTicksRemaining <= 0 && flightTicksRemaining != IN_SPACE)) {
			return;
		}

		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) {
			return;
		}
		// Only the seated pilot may look like the ascending rocket
		if (!ru.galacticube.content.rocket.RocketSeatTracker.isSeated(client.player.getUuid())) {
			clear();
			return;
		}

		double playerX = client.player.prevX + (client.player.getX() - client.player.prevX) * tickDelta;
		double playerY = client.player.prevY + (client.player.getY() - client.player.prevY) * tickDelta;
		double playerZ = client.player.prevZ + (client.player.getZ() - client.player.prevZ) * tickDelta;

		net.minecraft.block.BlockState rocketState = client.world.getBlockState(originalRocketPos);
		if (rocketState.isAir()) {
			rocketState = GCBlocks.LUNAR_ROCKET.getDefaultState();
		}
		var facing = ru.galacticube.content.rocket.LunarRocketBlock.facingOf(rocketState);
		var center = ru.galacticube.content.rocket.LunarRocketBlock.footprintCenter(facing);

		// Anchor so the pilot sits at the footprint center (same as seated pad).
		double rocketX = playerX - center.x;
		double rocketY = playerY - 1.0;
		double rocketZ = playerZ - center.z;

		matrices.push();
		net.minecraft.util.math.Vec3d cameraPos = client.gameRenderer.getCamera().getPos();
		matrices.translate(rocketX - cameraPos.x, rocketY - cameraPos.y, rocketZ - cameraPos.z);

		if (rocketState.isOf(GCBlocks.CLASSIC_LUNAR_ROCKET)) {
			// Legacy block model path (fullbright — void lightmap reads as invisible with Iris)
			matrices.translate(center.x, 0.0, center.z);
			matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(facing.asRotation() - 180.0f));
			matrices.translate(-1.0, 0.0, -1.0);
			matrices.scale(2.0f, 5.5f, 2.0f);
			var brm = client.getBlockRenderManager();
			var model = brm.getModel(rocketState);
			var buffer = vertexConsumers.getBuffer(net.minecraft.client.render.RenderLayers.getBlockLayer(rocketState));
			brm.getModelRenderer().render(
					client.world, model, rocketState, BlockPos.ofFloored(rocketX, rocketY, rocketZ),
					matrices, buffer, false, net.minecraft.util.math.random.Random.create(),
					rocketState.getRenderingSeed(BlockPos.ofFloored(rocketX, rocketY, rocketZ)),
					net.minecraft.client.render.OverlayTexture.DEFAULT_UV);
		} else {
			// Fullbright during ascent — void/sky lightmap is near-black; Iris makes that look "transparent"
			int light = 0xF000F0;
			RocketRenderHelper.renderAtBlockCorner(rocketState, matrices, vertexConsumers, light,
					net.minecraft.client.render.OverlayTexture.DEFAULT_UV);
		}

		matrices.pop();
	}

	public static boolean isFlying() {
		return originalRocketPos != null && (flightTicksRemaining > 0 || flightTicksRemaining == IN_SPACE);
	}

	/** Remaining ascent ticks; {@code -1} = waiting in space; {@code 0} = not flying. */
	public static int getFlightTicksRemaining() {
		return flightTicksRemaining;
	}

	public static BlockPos getOriginalPos() {
		return originalRocketPos;
	}
}

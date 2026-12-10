package ru.galacticube.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import ru.galacticube.gameplay.PlanetGravity;

/**
 * Client-side gravity so low-g feels correct without waiting for server rubber-band.
 * Applies to all local-world entities (items, mobs, projectiles, player).
 * Must not run while paused — otherwise anti-g stacks with no physics and you rocket on unpause.
 */
public final class ClientPlanetGravity {
	private static boolean prevOnGround = true;

	private ClientPlanetGravity() {}

	public static void tick(MinecraftClient client) {
		if (client.isPaused()) return;
		if (client.world == null) {
			prevOnGround = true;
			return;
		}

		Double factor = PlanetGravity.factorFor(client.world.getRegistryKey());
		if (factor == null) {
			ClientPlayerEntity player = client.player;
			prevOnGround = player == null || player.isOnGround();
			return;
		}

		ClientPlayerEntity player = client.player;
		boolean seated = player != null && (
				ru.galacticube.content.rocket.client.LunarRocketKeyHandler.isLocalPlayerSeated()
						|| player.getVehicle() instanceof ru.galacticube.content.rocket.entity.LandingModuleEntity
						|| player.getVehicle() instanceof ru.galacticube.content.rocket.entity.ParachuteEntity
						|| player.getVehicle() instanceof ru.galacticube.content.vehicle.PlanetaryRoverEntity);

		if (player != null && !seated) {
			boolean onGround = player.isOnGround();
			if (prevOnGround && !onGround && player.getVelocity().y > 0.1) {
				PlanetGravity.onLeftGround(player);
			}
			prevOnGround = onGround;
		} else if (player != null) {
			prevOnGround = player.isOnGround();
		}

		PlanetGravity.tickEntities(client.world.getEntities(), factor);
	}
}

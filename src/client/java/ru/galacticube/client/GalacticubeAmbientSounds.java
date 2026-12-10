package ru.galacticube.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundCategory;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.GCSounds;
import ru.galacticube.content.rocket.client.FlyingRocketRenderer;

/**
 * Soft planet ambience + rocket idle while ascending.
 */
public final class GalacticubeAmbientSounds {
	private GalacticubeAmbientSounds() {}

	private static int moonCooldown;
	private static int rocketCooldown;

	public static void tick(MinecraftClient client) {
		if (client.player == null || client.world == null || client.isPaused()) return;

		if (FlyingRocketRenderer.isFlying()) {
			if (rocketCooldown <= 0) {
				client.getSoundManager().play(new PositionedSoundInstance(
						GCSounds.ROCKET_IDLE,
						SoundCategory.PLAYERS,
						0.4f,
						0.9f,
						client.world.random,
						client.player.getX(),
						client.player.getY(),
						client.player.getZ()));
				rocketCooldown = 35;
			} else {
				rocketCooldown--;
			}
			return;
		}
		rocketCooldown = 0;

		var key = client.world.getRegistryKey();
		boolean quietVacuum = key.equals(GCDimensions.MOON_WORLD)
				|| key.equals(GCDimensions.MARS_WORLD)
				|| key.equals(GCDimensions.MERCURY_WORLD)
				|| key.equals(GCDimensions.PHOBOS_WORLD)
				|| key.equals(GCDimensions.DEIMOS_WORLD);
		if (!quietVacuum) {
			moonCooldown = 0;
			return;
		}
		if (moonCooldown <= 0) {
			client.getSoundManager().play(new PositionedSoundInstance(
					GCSounds.MOON_AMBIENCE,
					SoundCategory.AMBIENT,
					0.3f,
					1.0f,
					client.world.random,
					client.player.getX(),
					client.player.getY(),
					client.player.getZ()));
			moonCooldown = 70 + client.world.random.nextInt(40);
		} else {
			moonCooldown--;
		}
	}
}

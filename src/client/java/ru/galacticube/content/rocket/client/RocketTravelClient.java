package ru.galacticube.content.rocket.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.text.Text;

/**
 * Client feedback for destination select → dimension swap.
 * Closes the map immediately with a preparing screen so the player is not left
 * standing in space while the server warms landing chunks.
 */
public final class RocketTravelClient {
	private RocketTravelClient() {}

	public static void beginTravelUi() {
		FlyingRocketRenderer.clear();
		MinecraftClient client = MinecraftClient.getInstance();
		if (client != null) {
			client.setScreen(new MessageScreen(Text.translatable("message.galacticube.travel.preparing")));
		}
	}
}

package ru.galacticube.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.content.rocket.LunarRocketBlock;
import ru.galacticube.content.rocket.client.LunarRocketBlockEntityClient;

public class RocketCountdownHud {
	public static void render(DrawContext context, float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) return;
		
		// Check if player is near a rocket
		BlockPos playerPos = client.player.getBlockPos();
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				BlockPos checkPos = playerPos.add(dx, 0, dz);
				if (client.world.getBlockState(checkPos).getBlock() instanceof LunarRocketBlock) {
					int countdown = LunarRocketBlockEntityClient.getCountdown(checkPos);
					if (countdown > 0) {
						// Render countdown in center of screen
						int width = context.getScaledWindowWidth();
						int height = context.getScaledWindowHeight();
						String countdownText = String.valueOf(countdown);
						int textWidth = client.textRenderer.getWidth(countdownText);
						
						// Large countdown text
						context.drawText(
							client.textRenderer,
							Text.literal(countdownText),
							(width - textWidth) / 2,
							height / 2 - 40,
							0xFFFFFF,
							true
						);
					}
					return;
				}
			}
		}
	}
}


package ru.galacticube.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.client.render.weather.ProximaFlareClientState;
import ru.galacticube.content.GCDimensions;

/** Flare vignette + warning bar for Proxima b / d. */
public final class ProximaFlareHud {
	private ProximaFlareHud() {}

	public static void render(DrawContext context, float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) return;
		var key = client.world.getRegistryKey();
		if (!key.equals(GCDimensions.PROXIMA_B_WORLD) && !key.equals(GCDimensions.PROXIMA_D_WORLD)) return;

		float strength = ProximaFlareClientState.getVisualStrength();
		if (strength < 0.02f) return;
		boolean warn = ProximaFlareClientState.isWarning();
		float intensity = ProximaFlareClientState.getIntensity();

		int w = client.getWindow().getScaledWidth();
		int h = client.getWindow().getScaledHeight();
		long t = client.world.getTime();
		float pulse = 0.6f + 0.4f * MathHelper.sin((t + tickDelta) * (warn ? 0.3f : 0.6f));

		int edge = MathHelper.clamp((int) (26 + strength * 60 * pulse), 8, 95);
		int a = MathHelper.clamp((int) (strength * pulse * (warn ? 80 : 150)), 0, 190);
		int col = warn ? (a << 24) | 0xFF6A22 : (a << 24) | 0xFF2A18;
		context.fill(0, 0, w, edge, col);
		context.fill(0, h - edge, w, h, col);
		context.fill(0, 0, edge, h, col);
		context.fill(w - edge, 0, w, h, col);

		Text line = warn
				? Text.translatable("hud.galacticube.proxima.flare_warning")
				: Text.translatable("hud.galacticube.proxima.flare_active");
		int textColor = warn ? 0xFFFFAA44 : 0xFFFF4433;
		if ((t / 8) % 2 == 0 || !warn) {
			context.drawCenteredTextWithShadow(client.textRenderer, line, w / 2, 22, textColor);
		}
		int barW = 140;
		int x = (w - barW) / 2;
		int y = 36;
		float fill = warn ? ProximaFlareClientState.getWarningProgress() : intensity;
		context.fill(x - 1, y - 1, x + barW + 1, y + 6, 0xAA000000);
		context.fill(x, y, x + (int) (barW * MathHelper.clamp(fill, 0f, 1f)), y + 5,
				warn ? 0xFFFFAA22 : 0xFFFF3322);
	}
}

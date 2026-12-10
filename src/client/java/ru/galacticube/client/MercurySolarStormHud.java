package ru.galacticube.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.client.render.weather.MercurySolarStormClientState;
import ru.galacticube.content.GCDimensions;

/** Instrument overlay + screen burn so storms are felt, not just text. */
public final class MercurySolarStormHud {
	private MercurySolarStormHud() {}

	public static void render(DrawContext context, float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) return;
		if (!client.world.getRegistryKey().equals(GCDimensions.MERCURY_WORLD)) return;

		float strength = MercurySolarStormClientState.getVisualStrength();
		boolean warn = MercurySolarStormClientState.isWarning();
		float intensity = MercurySolarStormClientState.getIntensity();
		if (strength < 0.02f) return;

		int w = client.getWindow().getScaledWidth();
		int h = client.getWindow().getScaledHeight();
		long t = client.world.getTime();
		float pulse = 0.6f + 0.4f * MathHelper.sin((t + tickDelta) * (warn ? 0.3f : 0.55f));

		// Edge vignette / solar burn
		int edge = MathHelper.clamp((int) (28 + strength * 55 * pulse), 8, 90);
		int a = MathHelper.clamp((int) (strength * pulse * (warn ? 90 : 140)), 0, 180);
		int col = warn ? (a << 24) | 0xFF8800 : (a << 24) | 0xFF5522;
		context.fill(0, 0, w, edge, col);
		context.fill(0, h - edge, w, h, col);
		context.fill(0, 0, edge, h, col);
		context.fill(w - edge, 0, w, h, col);

		Text line = warn
				? Text.translatable("hud.galacticube.mercury.solar_storm_warning")
				: Text.translatable("hud.galacticube.mercury.solar_storm_active");
		int textColor = warn ? 0xFFFFCC44 : 0xFFFF6633;
		if ((t / 8) % 2 == 0 || !warn) {
			context.drawCenteredTextWithShadow(client.textRenderer, line, w / 2, 22, textColor);
		}

		int barW = 140;
		int x = (w - barW) / 2;
		int y = 36;
		float fill = warn ? MercurySolarStormClientState.getWarningProgress() : intensity;
		context.fill(x - 1, y - 1, x + barW + 1, y + 6, 0xAA000000);
		context.fill(x, y, x + (int) (barW * MathHelper.clamp(fill, 0f, 1f)), y + 5,
				warn ? 0xFFFFAA22 : 0xFFFF4411);
		String label = warn ? "APPROACHING" : "STORM";
		context.drawCenteredTextWithShadow(client.textRenderer, Text.literal(label), w / 2, y + 8, 0xFFDDDDDD);
	}
}

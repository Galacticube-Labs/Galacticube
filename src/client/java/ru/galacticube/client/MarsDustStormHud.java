package ru.galacticube.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.client.render.weather.MarsDustStormClientState;
import ru.galacticube.content.GCDimensions;

/** Ochre vignette + warning line during a Martian dust storm. */
public final class MarsDustStormHud {
	private MarsDustStormHud() {}

	public static void render(DrawContext context, float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) return;
		if (!client.world.getRegistryKey().equals(GCDimensions.MARS_WORLD)) return;

		float intensity = MarsDustStormClientState.getIntensity();
		if (intensity < 0.04f) return;

		int w = client.getWindow().getScaledWidth();
		int h = client.getWindow().getScaledHeight();
		long t = client.world.getTime();
		float pulse = 0.65f + 0.35f * MathHelper.sin((t + tickDelta) * 0.18f);
		boolean warn = intensity < 0.35f;

		int edge = MathHelper.clamp((int) (18 + intensity * 48 * pulse), 8, 78);
		int a = MathHelper.clamp((int) (intensity * pulse * (warn ? 70 : 130)), 0, 170);
		int col = (a << 24) | (warn ? 0xC87830 : 0xA84820);
		context.fill(0, 0, w, edge, col);
		context.fill(0, h - edge, w, h, col);
		context.fill(0, 0, edge, h, col);
		context.fill(w - edge, 0, w, h, col);

		Text line = warn
				? Text.translatable("hud.galacticube.mars.dust_storm_warning")
				: Text.translatable("hud.galacticube.mars.dust_storm_active");
		int tw = client.textRenderer.getWidth(line);
		context.drawTextWithShadow(client.textRenderer, line, (w - tw) / 2, 12, warn ? 0xF0C070 : 0xFFB060);
	}
}

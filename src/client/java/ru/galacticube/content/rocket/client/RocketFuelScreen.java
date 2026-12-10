package ru.galacticube.content.rocket.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.rocket.RocketFuelScreenHandler;

public class RocketFuelScreen extends HandledScreen<RocketFuelScreenHandler> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/gui/rocket_fuel.png");

	public RocketFuelScreen(RocketFuelScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.titleX = 8;
		this.titleY = 6;
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		int x = (width - backgroundWidth) / 2;
		int y = (height - backgroundHeight) / 2;
		context.drawTexture(TEXTURE, x, y, 0, 0, backgroundWidth, backgroundHeight);

		int fuel = handler.getFuel();
		int max = handler.getMaxFuel();
		int fill = Math.max(0, Math.min(44, fuel * 44 / Math.max(1, max)));
		if (fill > 0) {
			// Draw from bottom of tank (y=20..64 → 44 px)
			int tankTop = y + 20 + (44 - fill);
			context.drawTexture(TEXTURE, x + 22, tankTop, 176, 44 - fill, 18, fill);
		}
	}

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
		super.drawForeground(context, mouseX, mouseY);
		context.drawText(textRenderer, Text.translatable("gui.galacticube.rocket_fuel.insert"), 60, 22, 0x404040, false);
		context.drawText(textRenderer,
				Text.translatable("gui.galacticube.rocket_fuel.status", handler.getFuel(), handler.getMaxFuel()),
				48, 56, 0x404040, false);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		renderBackground(context);
		super.render(context, mouseX, mouseY, delta);
		drawMouseoverTooltip(context, mouseX, mouseY);
	}
}

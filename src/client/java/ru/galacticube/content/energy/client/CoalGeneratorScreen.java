package ru.galacticube.content.energy.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.energy.CoalGeneratorScreenHandler;

public class CoalGeneratorScreen extends HandledScreen<CoalGeneratorScreenHandler> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/gui/coal_generator.png");

	public CoalGeneratorScreen(CoalGeneratorScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.titleX = 8;
		this.titleY = 6;
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		int x = (width - backgroundWidth) / 2;
		int y = (height - backgroundHeight) / 2;
		context.drawTexture(TEXTURE, x, y, 0, 0, backgroundWidth, backgroundHeight);

		if (handler.isBurning()) {
			int fh = handler.getBurnTime() * 13 / handler.getBurnTotal();
			context.drawTexture(TEXTURE, x + 56, y + 36 + 12 - fh, 176, 54 + 12 - fh, 14, fh + 1);
		}
		int fill = (int) (52L * handler.getEnergy() / handler.getCapacity());
		if (fill > 0) {
			context.drawTexture(TEXTURE, x + 151, y + 16 + (52 - fill), 176, 52 - fill, 14, fill);
		}
	}

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
		super.drawForeground(context, mouseX, mouseY);
		context.drawText(textRenderer, Text.translatable("gui.galacticube.fuel_slot"), 48, 42, 0x404040, false);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		renderBackground(context);
		super.render(context, mouseX, mouseY, delta);
		drawMouseoverTooltip(context, mouseX, mouseY);
		int x = (width - backgroundWidth) / 2;
		int y = (height - backgroundHeight) / 2;
		if (mouseX >= x + 151 && mouseX < x + 165 && mouseY >= y + 16 && mouseY < y + 68) {
			context.drawTooltip(textRenderer,
					Text.translatable("gui.galacticube.energy", handler.getEnergy(), handler.getCapacity()),
					mouseX, mouseY);
		}
	}
}

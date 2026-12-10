package ru.galacticube.content.oil;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;

public class OilRefineryScreen extends HandledScreen<OilRefineryScreenHandler> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/gui/oil_refinery.png");

	public OilRefineryScreen(OilRefineryScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.titleX = 8;
		this.titleY = 6;
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		int x = (width - backgroundWidth) / 2;
		int y = (height - backgroundHeight) / 2;
		context.drawTexture(TEXTURE, x, y, 0, 0, backgroundWidth, backgroundHeight);

		int progress = handler.getProcessTime() * 24 / handler.getProcessTotal();
		if (progress > 0) {
			// Filled arrow from atlas u=176
			context.drawTexture(TEXTURE, x + 76, y + 35, 176, 0, progress + 1, 17);
		}
	}

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
		super.drawForeground(context, mouseX, mouseY);
		// Slot hints under the machine title
		context.drawText(textRenderer, Text.translatable("gui.galacticube.oil_refinery.input"), 28, 22, 0x404040, false);
		context.drawText(textRenderer, Text.translatable("gui.galacticube.oil_refinery.fuel"), 112, 10, 0x404040, false);
		context.drawText(textRenderer, Text.translatable("gui.galacticube.oil_refinery.bucket"), 104, 68, 0x404040, false);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		renderBackground(context);
		super.render(context, mouseX, mouseY, delta);
		drawMouseoverTooltip(context, mouseX, mouseY);
	}
}

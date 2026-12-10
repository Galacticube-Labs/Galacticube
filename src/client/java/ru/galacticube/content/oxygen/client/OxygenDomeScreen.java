package ru.galacticube.content.oxygen.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.oxygen.OxygenDomeScreenHandler;

public class OxygenDomeScreen extends HandledScreen<OxygenDomeScreenHandler> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/gui/oxygen_dome.png");

	public OxygenDomeScreen(OxygenDomeScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.titleX = 8;
		this.titleY = 6;
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		int x = (width - backgroundWidth) / 2;
		int y = (height - backgroundHeight) / 2;
		context.drawTexture(TEXTURE, x, y, 0, 0, backgroundWidth, backgroundHeight);

		int fill = (int) (52L * handler.getEnergy() / handler.getCapacity());
		if (fill > 0) {
			context.drawTexture(TEXTURE, x + 151, y + 16 + (52 - fill), 176, 52 - fill, 14, fill);
		}
		// Active bubble indicator
		if (handler.isActive()) {
			context.drawTexture(TEXTURE, x + 56, y + 32, 190, 0, 18, 18);
		}
	}

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
		super.drawForeground(context, mouseX, mouseY);
		context.drawText(textRenderer, Text.translatable("gui.galacticube.oxygen_tank_slot"), 70, 22, 0x3A4050, false);
		Text status = handler.isActive()
				? Text.translatable("message.galacticube.oxygen_dome.active", handler.getVolume())
				: Text.translatable("message.galacticube.oxygen_dome.inactive");
		context.drawText(textRenderer, status, 8, 64, handler.isActive() ? 0x1A8A9A : 0x8A3030, false);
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

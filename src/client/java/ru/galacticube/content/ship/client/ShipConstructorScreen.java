package ru.galacticube.content.ship.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.ship.ShipConstructorRecipes;
import ru.galacticube.content.ship.ShipConstructorScreenHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ShipConstructorScreen extends HandledScreen<ShipConstructorScreenHandler> {
	private static final Identifier TEX = GalacticubeMod.id("textures/gui/ship_constructor.png");
	private static final int TEX_W = 256;
	private static final int TEX_H = 256;

	private static final int OUT_X = 129;
	private static final int OUT_Y = 56;
	private static final int GUIDE_X = 118;
	private static final int GUIDE_Y = 18;

	private int selectedRecipe;
	private ButtonWidget btnPrev;
	private ButtonWidget btnNext;

	public ShipConstructorScreen(ShipConstructorScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.backgroundWidth = 177;
		this.backgroundHeight = 224;
		this.titleX = 8;
		this.titleY = 6;
		this.playerInventoryTitleY = this.backgroundHeight - 94;
		this.selectedRecipe = 0;
	}

	@Override
	protected void init() {
		super.init();
		int x = this.x;
		int y = this.y;

		btnPrev = ButtonWidget.builder(Text.literal("<"), b -> cycle(-1))
				.dimensions(x + GUIDE_X, y + GUIDE_Y, 12, 12).build();
		btnNext = ButtonWidget.builder(Text.literal(">"), b -> cycle(1))
				.dimensions(x + GUIDE_X + 40, y + GUIDE_Y, 12, 12).build();
		addDrawableChild(btnPrev);
		addDrawableChild(btnNext);
	}

	private void cycle(int delta) {
		int n = ShipConstructorRecipes.count();
		selectedRecipe = (selectedRecipe + delta + n) % n;
	}

	private ShipConstructorRecipes.Recipe selected() {
		int match = this.handler.getMatchingRecipeIndex();
		if (match >= 0) return ShipConstructorRecipes.get(match);
		return ShipConstructorRecipes.get(selectedRecipe);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		this.renderBackground(context);
		super.render(context, mouseX, mouseY, delta);
		drawGhostIngredients(context);
		drawTooltips(context, mouseX, mouseY);
		this.drawMouseoverTooltip(context, mouseX, mouseY);
	}

	private void drawGhostIngredients(DrawContext context) {
		ShipConstructorRecipes.Recipe recipe = selected();
		Item[] need = recipe.ingredients();

		RenderSystem.enableBlend();
		RenderSystem.setShaderColor(1f, 1f, 1f, 0.35f);
		for (int i = 0; i < ShipConstructorRecipes.INPUT_SLOTS; i++) {
			Slot slot = this.handler.getSlot(i);
			if (slot.hasStack()) continue;
			ItemStack ghost = new ItemStack(need[i]);
			context.drawItem(ghost, this.x + slot.x, this.y + slot.y);
		}

		// Ghost result when no craftable output yet
		if (this.handler.getSlot(ShipConstructorRecipes.INPUT_SLOTS).getStack().isEmpty()) {
			context.drawItem(recipe.result(), this.x + OUT_X, this.y + OUT_Y);
		}
		RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
		RenderSystem.disableBlend();
	}

	private void drawTooltips(DrawContext context, int mouseX, int mouseY) {
		// Hover empty input slot → role + needed item
		for (int i = 0; i < ShipConstructorRecipes.INPUT_SLOTS; i++) {
			Slot slot = this.handler.getSlot(i);
			if (slot.hasStack()) continue;
			if (!isPointWithinBounds(slot.x, slot.y, 16, 16, mouseX, mouseY)) continue;

			ShipConstructorRecipes.Recipe recipe = selected();
			ItemStack need = new ItemStack(recipe.ingredients()[i]);
			List<Text> tip = new ArrayList<>();
			tip.add(Text.translatable(ShipConstructorRecipes.SLOT_HINT_KEYS[i]).formatted(Formatting.GOLD));
			tip.add(need.getName().copy().formatted(Formatting.WHITE));
			tip.add(Text.translatable("gui.galacticube.ship_constructor.hint.for", recipe.resultName())
					.formatted(Formatting.DARK_GRAY));
			context.drawTooltip(this.textRenderer, tip, mouseX, mouseY);
			return;
		}

		// Hover empty output or Mk label → full recipe
		boolean overOut = isPointWithinBounds(OUT_X, OUT_Y, 16, 16, mouseX, mouseY)
				&& this.handler.getSlot(ShipConstructorRecipes.INPUT_SLOTS).getStack().isEmpty();
		boolean overGuide = isPointWithinBounds(GUIDE_X + 12, GUIDE_Y, 28, 12, mouseX, mouseY);
		if (overOut || overGuide) {
			context.drawTooltip(this.textRenderer, buildRecipeTooltip(selected()), mouseX, mouseY);
		}
	}

	private List<Text> buildRecipeTooltip(ShipConstructorRecipes.Recipe recipe) {
		List<Text> lines = new ArrayList<>();
		lines.add(recipe.blueprintName().copy().formatted(Formatting.AQUA));
		lines.add(recipe.resultName().copy().formatted(Formatting.YELLOW));
		lines.add(Text.translatable("gui.galacticube.ship_constructor.requires").formatted(Formatting.GRAY));
		for (Map.Entry<Item, Integer> e : recipe.summary()) {
			MutableText name = new ItemStack(e.getKey()).getName().copy();
			lines.add(Text.literal("×" + e.getValue() + " ").formatted(Formatting.GREEN).append(name.formatted(Formatting.WHITE)));
		}
		lines.add(Text.translatable("gui.galacticube.ship_constructor.hint.cycle").formatted(Formatting.DARK_GRAY));
		return lines;
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		context.drawTexture(TEX, this.x, this.y, 0, 0, this.backgroundWidth, this.backgroundHeight, TEX_W, TEX_H);
	}

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
		context.drawText(this.textRenderer, this.title, this.titleX, this.titleY, 0xE0E0E0, false);
		context.drawText(this.textRenderer, this.playerInventoryTitle, 8, this.playerInventoryTitleY, 0xE0E0E0, false);

		ShipConstructorRecipes.Recipe recipe = selected();
		Text bp = recipe.blueprintName();
		int bw = this.textRenderer.getWidth(bp);
		context.drawText(this.textRenderer, bp, GUIDE_X + 26 - bw / 2, GUIDE_Y + 2, 0xE0E0E0, false);
	}
}

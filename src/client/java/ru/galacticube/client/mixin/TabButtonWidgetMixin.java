package ru.galacticube.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TabButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replace vanilla dirt {@code tab_button.png} nine-slice with Galacticube space tabs.
 */
@Mixin(TabButtonWidget.class)
public abstract class TabButtonWidgetMixin extends ClickableWidget {

	@Shadow
	protected abstract boolean isCurrentTab();

	@Shadow
	public abstract void drawMessage(DrawContext context, TextRenderer textRenderer, int color);

	@Shadow
	protected abstract void drawCurrentTabLine(DrawContext context, TextRenderer textRenderer, int color);

	public TabButtonWidgetMixin(int x, int y, int width, int height, net.minecraft.text.Text message) {
		super(x, y, width, height, message);
	}

	@Inject(method = "renderButton(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"), cancellable = true)
	private void galacticube$spaceTabButton(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		int x = this.getX();
		int y = this.getY();
		int w = this.width;
		int h = this.height;
		boolean current = this.isCurrentTab();
		boolean hover = this.isSelected();

		int fill;
		int top;
		int bottom;
		if (current && hover) {
			fill = 0xF01C2434;
			top = 0xFF48C8E8;
			bottom = 0xFF004488;
		} else if (current) {
			fill = 0xF0141824;
			top = 0xFF2A88B0;
			bottom = 0xFF003366;
		} else if (hover) {
			fill = 0xE0161A28;
			top = 0xFF3A6A90;
			bottom = 0xFF10141C;
		} else {
			fill = 0xD00C1018;
			top = 0xFF2A3040;
			bottom = 0xFF06080C;
		}

		ctx.fill(x, y, x + w, y + h, fill);
		ctx.fill(x, y, x + w, y + 1, top);
		ctx.fill(x, y + h - 1, x + w, y + h, bottom);
		ctx.fill(x, y, x + 1, y + h, top);
		ctx.fill(x + w - 1, y, x + w, y + h, bottom);

		// soft star speckles (deterministic, tiny)
		int seed = x * 73856093 ^ y * 19349663 ^ w * 83492791;
		for (int i = 0; i < 6; i++) {
			seed = seed * 1103515245 + 12345;
			int sx = x + 2 + Math.floorMod(seed >>> 8, Math.max(1, w - 4));
			int sy = y + 2 + Math.floorMod(seed >>> 16, Math.max(1, h - 4));
			int bright = 0x28 + ((seed >>> 24) & 0x40);
			ctx.fill(sx, sy, sx + 1, sy + 1, (bright << 24) | 0xE8F0FF);
		}

		TextRenderer tr = MinecraftClient.getInstance().textRenderer;
		int color = this.active ? 0xFFFFFF : 0xA0A0A0;
		this.drawMessage(ctx, tr, color);
		if (current) {
			this.drawCurrentTabLine(ctx, tr, color);
		}
		ci.cancel();
	}
}

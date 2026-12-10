package ru.galacticube.client.mixin;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.widget.TabNavigationWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the grass/dirt tab header (Create World etc.) with a dark space header.
 */
@Mixin(TabNavigationWidget.class)
public class TabNavigationWidgetMixin {

	@Shadow private int tabNavWidth;
	@Shadow private ImmutableList<?> tabButtons;

	@Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"), cancellable = true)
	private void galacticube$renderSpaceTabHeader(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		int headerH = 24;

		// Same deep-space strip as SpaceBackgroundRenderer menus (no dirt).
		ctx.fill(0, 0, this.tabNavWidth, headerH, 0xF0080A14);
		ctx.fill(0, headerH - 1, this.tabNavWidth, headerH, 0xFF2A88B0);
		ctx.fill(0, 0, this.tabNavWidth, 1, 0x28FFFFFF);

		for (Object btn : this.tabButtons) {
			if (btn instanceof Drawable drawable) {
				drawable.render(ctx, mouseX, mouseY, delta);
			}
		}

		ci.cancel();
	}
}

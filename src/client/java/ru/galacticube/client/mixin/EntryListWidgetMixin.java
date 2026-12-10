package ru.galacticube.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.EntryListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * EntryListWidget draws OPTIONS_BACKGROUND (dirt) inline inside render(),
 * not via the empty renderBackground() stub. Disable that dirt so the
 * space background from Screen / ScreenEvents shows through.
 */
@Mixin(EntryListWidget.class)
public abstract class EntryListWidgetMixin {

	@Shadow public abstract void setRenderBackground(boolean renderBackground);

	@Shadow public abstract void setRenderHorizontalShadows(boolean renderHorizontalShadows);

	@Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"))
	private void galacticube$disableDirtListBackground(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		this.setRenderBackground(false);
		this.setRenderHorizontalShadows(false);
	}
}

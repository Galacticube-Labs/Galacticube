package ru.galacticube.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.galacticube.client.SpaceBackgroundRenderer;

/**
 * Replaces vanilla dirt backgrounds on ALL screens.
 * Menu screens (world == null): space background with stars.
 * In-game overlays: semi-transparent dark overlay.
 */
@Mixin(Screen.class)
public class ScreenBackgroundMixin {
	@Shadow public int width;
	@Shadow public int height;

	@Inject(method = "renderBackground(Lnet/minecraft/client/gui/DrawContext;)V", at = @At("HEAD"), cancellable = true)
	private void galacticube$replaceRenderBackground(DrawContext context, CallbackInfo ci) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world != null) {
			context.fill(0, 0, this.width, this.height, 0xC0101018);
		} else {
			// Secondary menus get a dim veil; title/splash draw their own bright scene.
			SpaceBackgroundRenderer.render(context, this.width, this.height, true);
		}
		ci.cancel();
	}

	@Inject(method = "renderBackgroundTexture(Lnet/minecraft/client/gui/DrawContext;)V", at = @At("HEAD"), cancellable = true)
	private void galacticube$replaceRenderBackgroundTexture(DrawContext context, CallbackInfo ci) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world != null) {
			context.fill(0, 0, this.width, this.height, 0xC0101018);
		} else {
			SpaceBackgroundRenderer.render(context, this.width, this.height, true);
		}
		ci.cancel();
	}
}

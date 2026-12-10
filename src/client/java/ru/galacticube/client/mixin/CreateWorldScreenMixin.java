package ru.galacticube.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.galacticube.client.SpaceBackgroundRenderer;

/**
 * CreateWorldScreen overrides renderBackgroundTexture with light_dirt —
 * Screen mixin does not apply to that override, so replace it here.
 */
@Mixin(CreateWorldScreen.class)
public class CreateWorldScreenMixin {

	@Inject(method = "renderBackgroundTexture(Lnet/minecraft/client/gui/DrawContext;)V", at = @At("HEAD"), cancellable = true)
	private void galacticube$spaceCreateWorldBg(DrawContext context, CallbackInfo ci) {
		CreateWorldScreen self = (CreateWorldScreen) (Object) this;
		SpaceBackgroundRenderer.render(context, self.width, self.height, true);
		ci.cancel();
	}
}

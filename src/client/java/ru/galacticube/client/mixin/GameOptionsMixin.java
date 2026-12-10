package ru.galacticube.client.mixin;

import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.galacticube.client.render.GalacticubeClouds;

/**
 * Force vanilla/Sodium cloud geometry off. Iris also injects here — run at RETURN
 * with high priority so we win after Iris's CloudSetting override.
 */
@Mixin(value = GameOptions.class, priority = 2000)
public abstract class GameOptionsMixin {
	@Inject(method = "getCloudRenderModeValue", at = @At("RETURN"), cancellable = true)
	private void galacticube$forceCloudsOff(CallbackInfoReturnable<CloudRenderMode> cir) {
		if (GalacticubeClouds.shouldDisableClouds()) {
			cir.setReturnValue(CloudRenderMode.OFF);
		}
	}
}

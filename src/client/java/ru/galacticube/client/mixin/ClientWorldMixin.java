package ru.galacticube.client.mixin;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.galacticube.client.render.weather.MercurySolarStormClientState;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.rocket.client.RocketAscentSky;

@Mixin(ClientWorld.class)
public abstract class ClientWorldMixin {
	@Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
	private void galacticube$skyColor(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Vec3d> cir) {
		ClientWorld self = (ClientWorld) (Object) this;

		if (RocketAscentSky.isAscending()) {
			RocketAscentSky.ensureHomeSky();
			float[] rgb = RocketAscentSky.ascentSkyRgb(tickDelta);
			cir.setReturnValue(new Vec3d(rgb[0], rgb[1], rgb[2]));
			return;
		}

		if (self.getRegistryKey().equals(GCDimensions.VENUS_WORLD)) {
			cir.setReturnValue(new Vec3d(0.88, 0.72, 0.28));
			return;
		}
		if (self.getRegistryKey().equals(GCDimensions.MARS_WORLD)) {
			cir.setReturnValue(new Vec3d(0.32, 0.12, 0.08));
			return;
		}
		if (self.getRegistryKey().equals(GCDimensions.TITAN_WORLD)) {
			cir.setReturnValue(new Vec3d(0.88, 0.52, 0.20));
			return;
		}

		if (self.getRegistryKey().equals(GCDimensions.MERCURY_WORLD)) {
			float s = MercurySolarStormClientState.getVisualStrength();
			if (s > 0.02f) {
				boolean warn = MercurySolarStormClientState.isWarning();
				double r = warn ? MathHelper.lerp(s, 0.05, 0.95) : MathHelper.lerp(s, 0.05, 1.0);
				double g = warn ? MathHelper.lerp(s, 0.02, 0.45) : MathHelper.lerp(s, 0.02, 0.55);
				double b = warn ? MathHelper.lerp(s, 0.0, 0.08) : MathHelper.lerp(s, 0.0, 0.18);
				cir.setReturnValue(new Vec3d(r, g, b));
			}
		}
	}
}

package ru.galacticube.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.CameraSubmersionType;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.client.render.weather.MarsDustStormClientState;
import ru.galacticube.client.render.weather.MercurySolarStormClientState;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.GCFluidTags;
import ru.galacticube.content.rocket.client.RocketAscentSky;

@Mixin(value = BackgroundRenderer.class, priority = 1200)
public abstract class BackgroundRendererMixin {
	@Inject(method = "applyFog", at = @At("TAIL"))
	private static void galacticube$ascentFog(Camera camera, BackgroundRenderer.FogType fogType,
											  float viewDistance, boolean thickFog, float tickDelta,
											  CallbackInfo ci) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world != null && camera.getSubmersionType() == CameraSubmersionType.WATER) {
			FluidState atCam = mc.world.getFluidState(BlockPos.ofFloored(camera.getPos()));
			if (atCam.isIn(GCFluidTags.CRUDE_OIL)) {
				RenderSystem.setShaderFogStart(0.1f);
				RenderSystem.setShaderFogEnd(1.2f);
				RenderSystem.setShaderFogColor(0.04f, 0.025f, 0.01f);
				return;
			}
		}

		if (RocketAscentSky.isAscending()) {
			float space = RocketAscentSky.spaceFactor(tickDelta);
			if (space >= 0.05f) {
				float near = MathHelper.lerp(space, viewDistance * 0.55f, viewDistance * 0.9f);
				float far = MathHelper.lerp(space, viewDistance, viewDistance * 1.25f);
				RenderSystem.setShaderFogStart(near);
				RenderSystem.setShaderFogEnd(far);
				float[] rgb = RocketAscentSky.ascentSkyRgb(tickDelta);
				RenderSystem.setShaderFogColor(rgb[0], rgb[1], rgb[2]);
			}
			return;
		}

		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null) return;

		if (client.world.getRegistryKey().equals(GCDimensions.VENUS_WORLD)) {
			RenderSystem.setShaderFogStart(viewDistance * 0.25f);
			RenderSystem.setShaderFogEnd(viewDistance * 0.85f);
			RenderSystem.setShaderFogColor(0.82f, 0.68f, 0.22f);
			return;
		}
		if (client.world.getRegistryKey().equals(GCDimensions.MARS_WORLD)) {
			float storm = MarsDustStormClientState.getIntensity();
			if (storm > 0.02f) {
				// Very dense red dust fog (near-zero start = thick wall of haze)
				float near = MathHelper.lerp(storm, viewDistance * 0.35f, 0.0f);
				float far = MathHelper.lerp(storm, viewDistance * 0.75f, viewDistance * 0.12f);
				RenderSystem.setShaderFogStart(near);
				RenderSystem.setShaderFogEnd(Math.max(far, 8.0f));
				RenderSystem.setShaderFogColor(
						MathHelper.lerp(storm, 0.45f, 0.78f),
						MathHelper.lerp(storm, 0.18f, 0.28f),
						MathHelper.lerp(storm, 0.10f, 0.12f));
			} else {
				RenderSystem.setShaderFogStart(viewDistance * 0.55f);
				RenderSystem.setShaderFogEnd(viewDistance * 1.05f);
				RenderSystem.setShaderFogColor(0.40f, 0.16f, 0.10f);
			}
			return;
		}
		if (client.world.getRegistryKey().equals(GCDimensions.TITAN_WORLD)) {
			RenderSystem.setShaderFogStart(viewDistance * 0.12f);
			RenderSystem.setShaderFogEnd(viewDistance * 0.65f);
			RenderSystem.setShaderFogColor(0.85f, 0.48f, 0.18f);
			return;
		}

		var proxKey = client.world.getRegistryKey();
		if (proxKey.equals(GCDimensions.PROXIMA_B_WORLD) || proxKey.equals(GCDimensions.PROXIMA_D_WORLD)) {
			float s = ru.galacticube.client.render.weather.ProximaFlareClientState.getVisualStrength();
			if (s > 0.02f) {
				boolean d = proxKey.equals(GCDimensions.PROXIMA_D_WORLD);
				RenderSystem.setShaderFogStart(viewDistance * (0.2f + (1f - s) * 0.4f));
				RenderSystem.setShaderFogEnd(viewDistance * (0.65f + (1f - s) * 0.4f));
				RenderSystem.setShaderFogColor(MathHelper.lerp(s, 0.12f, 0.95f),
						MathHelper.lerp(s, d ? 0.05f : 0.02f, d ? 0.42f : 0.28f),
						MathHelper.lerp(s, 0.02f, 0.08f));
			}
			return;
		}

		if (client.world.getRegistryKey().equals(GCDimensions.MERCURY_WORLD)) {
			float s = MercurySolarStormClientState.getVisualStrength();
			if (s > 0.02f) {
				boolean warn = MercurySolarStormClientState.isWarning();
				RenderSystem.setShaderFogStart(viewDistance * (0.15f + (1f - s) * 0.4f));
				RenderSystem.setShaderFogEnd(viewDistance * (0.55f + (1f - s) * 0.45f));
				float r = warn ? MathHelper.lerp(s, 0.05f, 0.95f) : MathHelper.lerp(s, 0.05f, 1.0f);
				float g = warn ? MathHelper.lerp(s, 0.02f, 0.40f) : MathHelper.lerp(s, 0.02f, 0.50f);
				float b = warn ? MathHelper.lerp(s, 0.0f, 0.06f) : MathHelper.lerp(s, 0.0f, 0.12f);
				RenderSystem.setShaderFogColor(r, g, b);
			}
		}
	}
}

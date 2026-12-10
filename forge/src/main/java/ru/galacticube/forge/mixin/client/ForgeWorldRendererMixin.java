package ru.galacticube.forge.mixin.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.galacticube.forge.client.ForgeDimensionRendering;
import ru.galacticube.forge.client.ForgeWorldRenderContext;

@Mixin(WorldRenderer.class)
public abstract class ForgeWorldRendererMixin {
	@Shadow
	@Nullable
	private ClientWorld world;

	@Shadow
	@Final
	private MinecraftClient client;

	@Inject(method = "renderSky(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FLnet/minecraft/client/render/Camera;ZLjava/lang/Runnable;)V",
			at = @At("HEAD"), cancellable = true)
	private void galacticube$forgeRenderSky(MatrixStack matrices, Matrix4f projectionMatrix, float tickDelta,
			Camera camera, boolean thickFog, Runnable fogCallback, CallbackInfo ci) {
		if (this.world == null) return;
		ForgeDimensionRendering.SkyRenderer renderer = ForgeDimensionRendering.getSkyRenderer(this.world.getRegistryKey());
		if (renderer != null) {
			fogCallback.run();
			renderer.render(new ForgeWorldRenderContext(this.world, camera, matrices, projectionMatrix, tickDelta));
			ci.cancel();
		}
	}

	@Inject(method = "renderClouds(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FDDD)V",
			at = @At("HEAD"), cancellable = true)
	private void galacticube$forgeRenderClouds(MatrixStack matrices, Matrix4f projectionMatrix, float tickDelta,
			double cameraX, double cameraY, double cameraZ, CallbackInfo ci) {
		if (this.world == null) return;
		ForgeDimensionRendering.CloudRenderer renderer = ForgeDimensionRendering.getCloudRenderer(this.world.getRegistryKey());
		if (renderer != null) {
			Camera camera = this.client.gameRenderer.getCamera();
			renderer.render(new ForgeWorldRenderContext(this.world, camera, matrices, projectionMatrix, tickDelta));
			ci.cancel();
		}
	}

	@Inject(method = "renderWeather(Lnet/minecraft/client/render/LightmapTextureManager;FDDD)V",
			at = @At("HEAD"), cancellable = true)
	private void galacticube$forgeRenderWeather(LightmapTextureManager manager, float tickDelta,
			double cameraX, double cameraY, double cameraZ, CallbackInfo ci) {
		if (this.world == null) return;
		ForgeDimensionRendering.WeatherRenderer renderer = ForgeDimensionRendering.getWeatherRenderer(this.world.getRegistryKey());
		if (renderer != null) {
			Camera camera = this.client.gameRenderer.getCamera();
			MatrixStack matrices = new MatrixStack();
			renderer.render(new ForgeWorldRenderContext(this.world, camera, matrices, new Matrix4f(), tickDelta));
			ci.cancel();
		}
	}
}

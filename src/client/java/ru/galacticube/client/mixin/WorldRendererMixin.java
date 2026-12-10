package ru.galacticube.client.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.galacticube.client.render.GalacticubeClouds;
import ru.galacticube.client.render.sky.SkyCelestialRegistry;
import ru.galacticube.content.rocket.client.RocketAscentSky;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
	@Inject(method = "renderClouds(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FDDD)V", at = @At("HEAD"), cancellable = true)
	private void galacticube$noClouds(MatrixStack matrices, Matrix4f projectionMatrix, float tickDelta,
			double cameraX, double cameraY, double cameraZ, CallbackInfo ci) {
		if (GalacticubeClouds.shouldDisableClouds() || RocketAscentSky.isAscending()) {
			ci.cancel();
		}
	}

	@Inject(method = "renderSky(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FLnet/minecraft/client/render/Camera;ZLjava/lang/Runnable;)V",
			at = @At("HEAD"), cancellable = true)
	private void galacticube$ascentSky(MatrixStack matrices, Matrix4f projectionMatrix, float tickDelta,
			Camera camera, boolean thickFog, Runnable fogCallback, CallbackInfo ci) {
		if (!RocketAscentSky.isAscending()) return;
		// Off-world: always cancel vanilla (prevents Earth-blue leak). Earth: only when tryRender takes over.
		if (RocketAscentSky.tryRender(matrices, projectionMatrix, tickDelta)) {
			ci.cancel();
		} else if (!RocketAscentSky.isEarthAscent()) {
			ci.cancel();
		}
	}

	/** Swap vanilla sun.png → red dwarf disc while Iris/vanilla draws the celestial sun. */
	@Redirect(
			method = "renderSky(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FLnet/minecraft/client/render/Camera;ZLjava/lang/Runnable;)V",
			at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/WorldRenderer;SUN:Lnet/minecraft/util/Identifier;", opcode = Opcodes.GETSTATIC)
	)
	private Identifier galacticube$redDwarfSun() {
		Identifier override = SkyCelestialRegistry.redDwarfSunOverride();
		return override != null ? override : new Identifier("textures/environment/sun.png");
	}
}

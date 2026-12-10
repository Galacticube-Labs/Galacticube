package ru.galacticube.client.mixin;

import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.galacticube.client.VehicleCameraHandler;

/**
 * Lengthens third-person camera boom while seated in a rocket or driving the rover.
 */
@Mixin(Camera.class)
public class CameraMixin {
	@ModifyVariable(method = "clipToSpace", at = @At("HEAD"), argsOnly = true)
	private double galacticube$vehicleZoom(double desiredCameraDistance) {
		if (!VehicleCameraHandler.shouldBoostCamera()) {
			return desiredCameraDistance;
		}
		return desiredCameraDistance * VehicleCameraHandler.zoomMultiplier();
	}
}

package ru.galacticube.client.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.galacticube.content.rocket.client.LunarRocketKeyHandler;

/**
 * While seated in a rocket: Space must not jump — it launches via {@link LunarRocketKeyHandler}.
 */
@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
	@Inject(method = "tickMovement", at = @At("HEAD"))
	private void galacticube$suppressJumpInRocket(CallbackInfo ci) {
		ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
		boolean seatedRocket = LunarRocketKeyHandler.isLocalPlayerSeated();
		boolean inCapsule = self.getVehicle() instanceof ru.galacticube.content.rocket.entity.LandingModuleEntity
				|| self.getVehicle() instanceof ru.galacticube.content.rocket.entity.ParachuteEntity;
		if (!seatedRocket && !inCapsule) {
			return;
		}
		if (self.input != null) {
			if (seatedRocket) {
				self.input.jumping = false;
			}
			self.input.sneaking = false; // exit is packet-only; don't crouch-clip out of seat
		}
		if (seatedRocket || inCapsule) {
			self.setNoGravity(true);
			self.fallDistance = 0.0f;
		}
		if (seatedRocket) {
			Vec3d v = self.getVelocity();
			if (v.y != 0.0 || Math.abs(v.x) > 0.01 || Math.abs(v.z) > 0.01) {
				self.setVelocity(0.0, 0.0, 0.0);
			}
		}
	}
}

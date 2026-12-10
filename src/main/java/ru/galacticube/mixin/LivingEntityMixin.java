package ru.galacticube.mixin;

import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.galacticube.gameplay.PlanetGravity;

/**
 * Low-g worlds: vanilla fall damage uses fall height as if g = Earth.
 * Jump apex is much higher on the Moon, so a normal hop deals lethal damage.
 * Scale the fall distance by planetary g (impact severity ≈ height × g).
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@ModifyVariable(method = "computeFallDamage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private float galacticube$scaleFallByGravity(float fallDistance) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self.getWorld() == null) return fallDistance;
		Double g = PlanetGravity.factorFor(self.getWorld().getRegistryKey());
		if (g == null || g >= 0.99) return fallDistance;
		// Soft floor so micro-g never divides weirdly; still nearly zero damage from hops
		return fallDistance * (float) Math.max(0.05, g);
	}
}

package ru.galacticube.client.mixin;

import net.minecraft.client.render.DimensionEffects;
import net.minecraft.util.Identifier;
import net.minecraft.world.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.galacticube.client.render.GalacticubeClouds;
import ru.galacticube.client.render.MarsDimensionEffects;
import ru.galacticube.client.render.TitanDimensionEffects;
import ru.galacticube.client.render.VacuumDimensionEffects;
import ru.galacticube.client.render.VenusDimensionEffects;

/**
 * Vanilla {@link DimensionEffects#byDimensionType} defaults unknown effects ids to Overworld
 * (cloud Y=192). Fabric registry should cover this, but Iris/shader paths still hit the
 * fallback — so we bind Galacticube effect ids explicitly.
 */
@Mixin(DimensionEffects.class)
public abstract class DimensionEffectsMixin {
	private static final DimensionEffects VACUUM = new VacuumDimensionEffects();
	private static final DimensionEffects VENUS = new VenusDimensionEffects();
	private static final DimensionEffects MARS = new MarsDimensionEffects();
	private static final DimensionEffects TITAN = new TitanDimensionEffects();

	@Inject(method = "byDimensionType", at = @At("HEAD"), cancellable = true)
	private static void galacticube$byEffectsId(DimensionType type, CallbackInfoReturnable<DimensionEffects> cir) {
		Identifier effects = type.effects();
		if (!"galacticube".equals(effects.getNamespace())) {
			return;
		}
		cir.setReturnValue(switch (effects.getPath()) {
			case "venus" -> VENUS;
			case "mars" -> MARS;
			case "titan" -> TITAN;
			default -> VACUUM;
		});
	}

	@Inject(method = "getCloudsHeight", at = @At("HEAD"), cancellable = true)
	private void galacticube$shaderCloudHeight(CallbackInfoReturnable<Float> cir) {
		// Iris feeds this into shader uniform {@code cloudHeight}. Negative = no volumetric clouds.
		if (GalacticubeClouds.shouldDisableClouds()) {
			cir.setReturnValue(-1.0f);
		}
	}
}

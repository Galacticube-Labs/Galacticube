package ru.galacticube.client.render;

import net.minecraft.client.render.DimensionEffects;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

/**
 * Space/vacuum dimension effects: no clouds for vanilla, Sodium and Iris.
 * {@link Float#NaN} cloud height is exposed to Iris as {@code cloudHeight} so
 * shader packs skip volumetric clouds without switching to the End shader.
 */
public final class VacuumDimensionEffects extends DimensionEffects {
	public VacuumDimensionEffects() {
		super(Float.NaN, false, SkyType.NORMAL, false, false);
	}

	@Override
	public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
		return color;
	}

	@Override
	public boolean useThickFog(int camX, int camY) {
		return false;
	}

	@Nullable
	@Override
	public float[] getFogColorOverride(float skyAngle, float tickDelta) {
		return null;
	}
}

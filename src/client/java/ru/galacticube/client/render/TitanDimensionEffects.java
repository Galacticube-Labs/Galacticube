package ru.galacticube.client.render;

import net.minecraft.client.render.DimensionEffects;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.client.render.sky.DayCycleSkyColors;

/** Titan: dense orange haze with day-cycle color shifts. */
public final class TitanDimensionEffects extends DimensionEffects {
	public TitanDimensionEffects() {
		super(160.0f, true, SkyType.NORMAL, false, true);
	}

	@Override
	public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
		return MarsDimensionEffects.fogFromSunHeight(DayCycleSkyColors.TITAN, sunHeight);
	}

	@Override
	public boolean useThickFog(int camX, int camY) {
		return true;
	}

	@Nullable
	@Override
	public float[] getFogColorOverride(float skyAngle, float tickDelta) {
		DayCycleSkyColors.Rgb c = DayCycleSkyColors.TITAN.sample(skyAngle);
		return new float[]{c.r(), c.g(), c.b(), 1.0f};
	}
}

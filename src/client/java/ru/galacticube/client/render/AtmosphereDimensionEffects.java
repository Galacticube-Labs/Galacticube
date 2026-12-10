package ru.galacticube.client.render;

import net.minecraft.client.render.DimensionEffects;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.client.render.sky.DayCycleSkyColors;

/**
 * Generic thin-atmosphere dimension effects driven by a {@link DayCycleSkyColors.Palette}.
 * Gives fog a full dawn / day / dusk / night cycle that matches the sky colour, so
 * horizon haze tracks the sun instead of staying a flat vacuum tone.
 */
public final class AtmosphereDimensionEffects extends DimensionEffects {
	private final DayCycleSkyColors.Palette palette;

	public AtmosphereDimensionEffects(DayCycleSkyColors.Palette palette) {
		super(Float.NaN, true, SkyType.NORMAL, false, false);
		this.palette = palette;
	}

	@Override
	public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
		return MarsDimensionEffects.fogFromSunHeight(palette, sunHeight);
	}

	@Override
	public boolean useThickFog(int camX, int camY) {
		return false;
	}

	@Nullable
	@Override
	public float[] getFogColorOverride(float skyAngle, float tickDelta) {
		DayCycleSkyColors.Rgb c = palette.sample(skyAngle);
		float sunH = MathHelper.cos(skyAngle * MathHelper.TAU);
		float day = MathHelper.clamp(sunH * 0.5f + 0.5f, 0f, 1f);
		float alpha = MathHelper.lerp(day, 0.45f, 0.20f);
		return new float[]{c.r(), c.g(), c.b(), alpha};
	}
}

package ru.galacticube.client.render;

import net.minecraft.client.render.DimensionEffects;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.client.render.sky.DayCycleSkyColors;

/**
 * Thin Martian atmosphere with day-cycle fog (dawn / day / dusk / night).
 * {@link Float#NaN} cloud height = no volumetric clouds for Iris.
 */
public final class MarsDimensionEffects extends DimensionEffects {
	public MarsDimensionEffects() {
		super(Float.NaN, true, SkyType.NORMAL, false, false);
	}

	@Override
	public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
		return fogFromSunHeight(DayCycleSkyColors.MARS, sunHeight);
	}

	@Override
	public boolean useThickFog(int camX, int camY) {
		return false;
	}

	@Nullable
	@Override
	public float[] getFogColorOverride(float skyAngle, float tickDelta) {
		DayCycleSkyColors.Rgb c = DayCycleSkyColors.MARS.sample(skyAngle);
		float sunH = MathHelper.cos(skyAngle * MathHelper.TAU);
		float day = MathHelper.clamp(sunH * 0.5f + 0.5f, 0f, 1f);
		float alpha = MathHelper.lerp(day, 0.55f, 0.28f);
		return new float[]{c.r(), c.g(), c.b(), alpha};
	}

	static Vec3d fogFromSunHeight(DayCycleSkyColors.Palette pal, float sunHeight) {
		float day = MathHelper.clamp(sunHeight * 0.5f + 0.5f, 0f, 1f);
		float twilight = MathHelper.clamp(1.0f - Math.abs(sunHeight) / 0.32f, 0f, 1f);
		DayCycleSkyColors.Rgb base = lerp(pal.night(), pal.day(), day);
		// Mild dusk blend only — never pull fog toward a blue sky wash.
		DayCycleSkyColors.Rgb mixed = lerp(base, pal.dusk(), twilight * 0.45f);
		return new Vec3d(mixed.r(), mixed.g(), mixed.b());
	}

	private static DayCycleSkyColors.Rgb lerp(DayCycleSkyColors.Rgb a, DayCycleSkyColors.Rgb b, float t) {
		t = MathHelper.clamp(t, 0f, 1f);
		return new DayCycleSkyColors.Rgb(
				MathHelper.lerp(t, a.r(), b.r()),
				MathHelper.lerp(t, a.g(), b.g()),
				MathHelper.lerp(t, a.b(), b.b()));
	}
}

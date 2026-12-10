package ru.galacticube.client.render;

import net.minecraft.client.render.DimensionEffects;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.client.render.sky.DayCycleSkyColors;

/**
 * Venus atmosphere: yellow sky/fog that shifts through dawn / day / dusk / night.
 */
public final class VenusDimensionEffects extends DimensionEffects {
	public VenusDimensionEffects() {
		// cloudHeight 192 — enables cloud pass; SkyType.NORMAL for atmospheric look
		super(192.0f, true, SkyType.NORMAL, false, true);
	}

	@Override
	public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
		return MarsDimensionEffects.fogFromSunHeight(DayCycleSkyColors.VENUS, sunHeight);
	}

	@Override
	public boolean useThickFog(int camX, int camY) {
		return true;
	}

	@Nullable
	@Override
	public float[] getFogColorOverride(float skyAngle, float tickDelta) {
		DayCycleSkyColors.Rgb c = DayCycleSkyColors.VENUS.sample(skyAngle);
		return new float[]{c.r(), c.g(), c.b(), 1.0f};
	}
}

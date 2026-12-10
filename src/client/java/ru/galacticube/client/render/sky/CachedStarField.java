package ru.galacticube.client.render.sky;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;

import java.util.Random;

/**
 * CPU-baked star directions so we only pay for RNG once per (seed,count) pair, not every frame.
 * Stars are origin-facing quads so they stay visible from every look angle.
 */
public final class CachedStarField {
	private final long seed;
	private final int count;
	private volatile boolean built;
	private float[] px, py, pz;
	private int[] br, bg, bb;
	private float[] size;
	private float[] twPhase, twSpeed, twAmp;

	public CachedStarField(long seed, int count) {
		this.seed = seed;
		this.count = count;
		this.built = false;
	}

	private void ensureBuilt() {
		if (built) {
			return;
		}
		synchronized (this) {
			if (built) {
				return;
			}
			px = new float[count];
			py = new float[count];
			pz = new float[count];
			br = new int[count];
			bg = new int[count];
			bb = new int[count];
			size = new float[count];
			twPhase = new float[count];
			twSpeed = new float[count];
			twAmp = new float[count];

			Random rng = new Random(seed);
			float rad = GcSkyMath.SKY_RADIUS * 0.98f;
			for (int i = 0; i < count; i++) {
				rng.setSeed(seed + i * 999L);
				double theta = rng.nextDouble() * 2.0 * Math.PI;
				double phi = Math.acos(2.0 * rng.nextDouble() - 1.0);
				px[i] = (float) (rad * Math.sin(phi) * Math.cos(theta));
				py[i] = (float) (rad * Math.sin(phi) * Math.sin(theta));
				pz[i] = (float) (rad * Math.cos(phi));

				int baseBrightness = rng.nextInt(100) + 140;
				// Small pixel stars — Minecraft look, not huge squares
				size[i] = (0.08f + rng.nextFloat() * 0.22f) * (GcSkyMath.SKY_RADIUS / 100.0f);

				int tint = rng.nextInt(12);
				int tr, tg, tb;
				if (tint <= 5) {
					tr = tg = tb = baseBrightness;
				} else if (tint <= 7) {
					tr = (int) (baseBrightness * 0.75f);
					tg = (int) (baseBrightness * 0.88f);
					tb = baseBrightness;
				} else if (tint <= 9) {
					tr = baseBrightness;
					tg = (int) (baseBrightness * 0.92f);
					tb = (int) (baseBrightness * 0.70f);
				} else {
					tr = baseBrightness;
					tg = (int) (baseBrightness * 0.78f);
					tb = (int) (baseBrightness * 0.62f);
				}
				br[i] = Math.min(255, tr);
				bg[i] = Math.min(255, tg);
				bb[i] = Math.min(255, tb);

				twPhase[i] = (float) ((seed * 127 + i * 311) % 6283) * 0.001f;
				twSpeed[i] = 0.018f + (i % 11) * 0.004f;
				twAmp[i] = 0.08f + (i % 7) * 0.025f;
			}
			built = true;
		}
	}

	public void render(Matrix4f mat, BufferBuilder buffer, Tessellator tessellator, float twinkleTime) {
		ensureBuilt();
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);
		buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
		for (int i = 0; i < count; i++) {
			float tw = 1.0f - twAmp[i] + twAmp[i] * MathHelper.sin(twinkleTime * twSpeed[i] + twPhase[i]);
			tw = MathHelper.clamp(tw, 0.55f, 1.0f);
			int tr = Math.max(40, (int) (br[i] * tw));
			int tg = Math.max(40, (int) (bg[i] * tw));
			int tb = Math.max(40, (int) (bb[i] * tw));
			GcSkyMath.quadFacingOrigin(buffer, mat, px[i], py[i], pz[i], size[i], tr, tg, tb, 255);
		}
		tessellator.draw();
	}
}

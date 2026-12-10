package ru.galacticube.client.render.sky;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import org.joml.Matrix4f;

/**
 * Deep-space backdrop: ink-black celestial sphere plus an optional ultra-faint Milky Way dust pass.
 * <p>
 * The Moon has no air scatter — never draw a blue zenith gradient here. Any “color” must be
 * additive starlight/dust on top of {@code #000000}.
 */
public final class GcSkyBackground {
	private GcSkyBackground() {}

	private static double fract(double x) {
		return x - Math.floor(x);
	}

	private static double softGrain(double mx, double my, double mz) {
		double n = Math.sin(mx * 127.1 + my * 311.7 + mz * 74.7) * 43758.5453123;
		return fract(n);
	}

	/**
	 * Procedural Milky Way band: strongest near the galactic plane, almost invisible toward the poles.
	 * Returns opaque ARGB; caller applies intensity and blend mode.
	 */
	private static int milkyWaySampleDirection(double mx, double my, double mz) {
		double gnx = 0.28;
		double gny = 0.14;
		double gnz = 0.95;
		double gl = Math.sqrt(gnx * gnx + gny * gny + gnz * gnz);
		gnx /= gl;
		gny /= gl;
		gnz /= gl;
		double dotGal = mx * gnx + my * gny + mz * gnz;
		double inGalacticPlane = Math.exp(-dotGal * dotGal * 7.5);
		double ux = mx - dotGal * gnx;
		double uy = my - dotGal * gny;
		double uz = mz - dotGal * gnz;
		double ulen = Math.sqrt(ux * ux + uy * uy + uz * uz);
		if (ulen > 1e-6) {
			ux /= ulen;
			uy /= ulen;
			uz /= ulen;
		}
		double along = Math.atan2(uy, ux);
		double dustLanes = 0.62 + 0.38 * Math.pow(Math.abs(Math.sin(along * 4.8 + uz * 2.1)), 0.85);
		double grain = 0.88 + 0.12 * softGrain(mx * 3.2, my * 3.2, mz * 3.2);
		double bandGlow = inGalacticPlane * dustLanes * grain;
		double skyBase = 0.19 + 0.07 * softGrain(mx * 1.1 + 0.3, my * 1.1, mz * 1.1);
		double v = net.minecraft.util.math.MathHelper.clamp(skyBase + bandGlow * 0.82, 0.0, 1.0);
		int baseR = 5;
		int baseG = 6;
		int baseB = 14;
		int add = (int) (v * 52);
		int warm = (int) (inGalacticPlane * 18);
		int r = Math.min(52, baseR + warm / 3 + (int) (add * 0.95));
		int g = Math.min(48, baseG + warm / 4 + (int) (add * 0.92));
		int b = Math.min(56, baseB + (int) (add * 0.84));
		return 0xFF000000 | (r << 16) | (g << 8) | b;
	}

	private static void vertexMilkyWay(BufferBuilder buffer, Matrix4f mat, double phi, double theta, float intensity) {
		float y = (float) (Math.sin(phi) * GcSkyMath.SKY_RADIUS);
		double cPhi = Math.cos(phi);
		float x = (float) (Math.cos(theta) * cPhi * GcSkyMath.SKY_RADIUS);
		float z = (float) (Math.sin(theta) * cPhi * GcSkyMath.SKY_RADIUS);
		double mx = Math.cos(phi) * Math.cos(theta);
		double my = Math.sin(phi);
		double mz = Math.cos(phi) * Math.sin(theta);
		int c = milkyWaySampleDirection(mx, my, mz);
		int cr = (c >> 16) & 0xFF;
		int cg = (c >> 8) & 0xFF;
		int cb = c & 0xFF;
		float s = intensity * 0.14f;
		buffer.vertex(mat, x, y, z).color((int) (cr * s), (int) (cg * s), (int) (cb * s), 255).next();
	}

	private static void milkyWayPolarCaps(BufferBuilder buffer, Tessellator tessellator, Matrix4f mat, int lonSegments, int latSegments, float intensity) {
		int seg = Math.min(96, Math.max(lonSegments, 48));
		double eps = Math.PI / (2.0 * (latSegments + 4));
		int cNorth = milkyWaySampleDirection(0.0, 1.0, 0.0);
		int cnR = (cNorth >> 16) & 0xFF;
		int cnG = (cNorth >> 8) & 0xFF;
		int cnB = cNorth & 0xFF;
		int cSouth = milkyWaySampleDirection(0.0, -1.0, 0.0);
		int csR = (cSouth >> 16) & 0xFF;
		int csG = (cSouth >> 8) & 0xFF;
		int csB = cSouth & 0xFF;
		float s = intensity * 0.14f;
		double phiN = Math.PI / 2.0 - eps;
		float yN = (float) (Math.sin(phiN) * GcSkyMath.SKY_RADIUS);
		float rN = (float) (Math.cos(phiN) * GcSkyMath.SKY_RADIUS);
		double phiS = -Math.PI / 2.0 + eps;
		float yS = (float) (Math.sin(phiS) * GcSkyMath.SKY_RADIUS);
		float rS = (float) (Math.cos(phiS) * GcSkyMath.SKY_RADIUS);

		RenderSystem.setShader(GameRenderer::getPositionColorProgram);
		buffer.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
		for (int i = 0; i < seg; i++) {
			double t0 = (i / (double) seg) * Math.PI * 2.0;
			double t1 = ((i + 1) / (double) seg) * Math.PI * 2.0;
			float x0 = (float) (Math.cos(t0) * rN);
			float z0 = (float) (Math.sin(t0) * rN);
			float x1 = (float) (Math.cos(t1) * rN);
			float z1 = (float) (Math.sin(t1) * rN);
			double mxa = Math.cos(phiN) * Math.cos(t0);
			double mya = Math.sin(phiN);
			double mza = Math.cos(phiN) * Math.sin(t0);
			double mxb = Math.cos(phiN) * Math.cos(t1);
			double myb = Math.sin(phiN);
			double mzb = Math.cos(phiN) * Math.sin(t1);
			int ca = milkyWaySampleDirection(mxa, mya, mza);
			int cb = milkyWaySampleDirection(mxb, myb, mzb);
			int car = (int) (((ca >> 16) & 0xFF) * s);
			int cag = (int) (((ca >> 8) & 0xFF) * s);
			int cab = (int) ((ca & 0xFF) * s);
			int cbr = (int) (((cb >> 16) & 0xFF) * s);
			int cbg = (int) (((cb >> 8) & 0xFF) * s);
			int cbb = (int) ((cb & 0xFF) * s);
			buffer.vertex(mat, 0.0f, GcSkyMath.SKY_RADIUS, 0.0f).color((int) (cnR * s), (int) (cnG * s), (int) (cnB * s), 255).next();
			buffer.vertex(mat, x0, yN, z0).color(car, cag, cab, 255).next();
			buffer.vertex(mat, x1, yN, z1).color(cbr, cbg, cbb, 255).next();
		}
		tessellator.draw();

		buffer.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
		for (int i = 0; i < seg; i++) {
			double t0 = (i / (double) seg) * Math.PI * 2.0;
			double t1 = ((i + 1) / (double) seg) * Math.PI * 2.0;
			float x0 = (float) (Math.cos(t0) * rS);
			float z0 = (float) (Math.sin(t0) * rS);
			float x1 = (float) (Math.cos(t1) * rS);
			float z1 = (float) (Math.sin(t1) * rS);
			double mxa = Math.cos(phiS) * Math.cos(t0);
			double mya = Math.sin(phiS);
			double mza = Math.cos(phiS) * Math.sin(t0);
			double mxb = Math.cos(phiS) * Math.cos(t1);
			double myb = Math.sin(phiS);
			double mzb = Math.cos(phiS) * Math.sin(t1);
			int ca = milkyWaySampleDirection(mxa, mya, mza);
			int cb = milkyWaySampleDirection(mxb, myb, mzb);
			int car = (int) (((ca >> 16) & 0xFF) * s);
			int cag = (int) (((ca >> 8) & 0xFF) * s);
			int cab = (int) ((ca & 0xFF) * s);
			int cbr = (int) (((cb >> 16) & 0xFF) * s);
			int cbg = (int) (((cb >> 8) & 0xFF) * s);
			int cbb = (int) ((cb & 0xFF) * s);
			buffer.vertex(mat, x0, yS, z0).color(car, cag, cab, 255).next();
			buffer.vertex(mat, x1, yS, z1).color(cbr, cbg, cbb, 255).next();
			buffer.vertex(mat, 0.0f, -GcSkyMath.SKY_RADIUS, 0.0f).color((int) (csR * s), (int) (csG * s), (int) (csB * s), 255).next();
		}
		tessellator.draw();
	}

	/**
	 * Absolute black sphere — kills vanilla fog tint leaking through and guarantees a void-like backdrop.
	 */
	public static void renderBlackSphere(BufferBuilder buffer, Tessellator tessellator, Matrix4f mat, int lonSegments, int latSegments) {
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);
		for (int lat = 0; lat < latSegments; lat++) {
			double v0 = (double) lat / latSegments;
			double v1 = (double) (lat + 1) / latSegments;
			double phi0 = (v0 - 0.5) * Math.PI;
			double phi1 = (v1 - 0.5) * Math.PI;

			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
			for (int lon = 0; lon < lonSegments; lon++) {
				double u0 = (double) lon / lonSegments;
				double u1 = (double) (lon + 1) / lonSegments;
				double theta0 = u0 * Math.PI * 2.0;
				double theta1 = u1 * Math.PI * 2.0;

				float y0 = (float) (Math.sin(phi0) * GcSkyMath.SKY_RADIUS);
				float y1 = (float) (Math.sin(phi1) * GcSkyMath.SKY_RADIUS);
				float r0 = (float) (Math.cos(phi0) * GcSkyMath.SKY_RADIUS);
				float r1 = (float) (Math.cos(phi1) * GcSkyMath.SKY_RADIUS);

				float x00 = (float) (Math.cos(theta0) * r0);
				float z00 = (float) (Math.sin(theta0) * r0);
				float x01 = (float) (Math.cos(theta1) * r0);
				float z01 = (float) (Math.sin(theta1) * r0);

				float x10 = (float) (Math.cos(theta0) * r1);
				float z10 = (float) (Math.sin(theta0) * r1);
				float x11 = (float) (Math.cos(theta1) * r1);
				float z11 = (float) (Math.sin(theta1) * r1);

				buffer.vertex(mat, x00, y0, z00).color(0, 0, 0, 255).next();
				buffer.vertex(mat, x01, y0, z01).color(0, 0, 0, 255).next();
				buffer.vertex(mat, x11, y1, z11).color(0, 0, 0, 255).next();
				buffer.vertex(mat, x10, y1, z10).color(0, 0, 0, 255).next();
			}
			tessellator.draw();
		}
	}

	/**
	 * Additive Milky Way haze. Call with blend {@code SRC_ALPHA, ONE} or {@code ONE, ONE} as set externally.
	 */
	public static void renderMilkyWayDust(BufferBuilder buffer, Tessellator tessellator, Matrix4f mat, float intensity, int lonSegments, int latSegments) {
		if (intensity <= 1.0e-4f) {
			return;
		}
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);
		for (int lat = 0; lat < latSegments; lat++) {
			double v0 = (double) lat / latSegments;
			double v1 = (double) (lat + 1) / latSegments;
			double phi0 = (v0 - 0.5) * Math.PI;
			double phi1 = (v1 - 0.5) * Math.PI;

			buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
			for (int lon = 0; lon < lonSegments; lon++) {
				double u0 = (double) lon / lonSegments;
				double u1 = (double) (lon + 1) / lonSegments;
				double theta0 = u0 * Math.PI * 2.0;
				double theta1 = u1 * Math.PI * 2.0;

				vertexMilkyWay(buffer, mat, phi0, theta0, intensity);
				vertexMilkyWay(buffer, mat, phi0, theta1, intensity);
				vertexMilkyWay(buffer, mat, phi1, theta1, intensity);
				vertexMilkyWay(buffer, mat, phi1, theta0, intensity);
			}
			tessellator.draw();
		}
		milkyWayPolarCaps(buffer, tessellator, mat, lonSegments, latSegments, intensity);
	}
}

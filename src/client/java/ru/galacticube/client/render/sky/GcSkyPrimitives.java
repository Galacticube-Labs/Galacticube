package ru.galacticube.client.render.sky;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/**
 * Low-level GPU helpers shared by airless skies: oriented disks, solar corona fans, zodiacal light.
 */
public final class GcSkyPrimitives {
	private GcSkyPrimitives() {}

	/**
	 * Triangle fan in the plane orthogonal to {@code normal}, centered at {@code center}.
	 */
	public static void drawOrientedDisk(Matrix4f mat, Tessellator tessellator, BufferBuilder buffer,
			Vec3d center, Vec3d normal, float radius,
			int coreColorArgb, int rimColorArgb, int alpha, int segments) {
		Vec3d n = normal.normalize();
		Vec3d aux = Math.abs(n.y) > 0.998 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0);
		Vec3d tan1 = n.crossProduct(aux).normalize();
		Vec3d tan2 = n.crossProduct(tan1).normalize();

		int cr = (coreColorArgb >> 16) & 0xFF;
		int cg = (coreColorArgb >> 8) & 0xFF;
		int cb = coreColorArgb & 0xFF;
		int rr = (rimColorArgb >> 16) & 0xFF;
		int rg = (rimColorArgb >> 8) & 0xFF;
		int rb = rimColorArgb & 0xFF;
		int a = Math.min(255, Math.max(0, alpha));
		int seg = Math.max(12, Math.min(256, segments));

		double cx = center.x, cy = center.y, cz = center.z;
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);
		buffer.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
		for (int i = 0; i < seg; i++) {
			double a0 = (i / (double) seg) * Math.PI * 2.0;
			double a1 = ((i + 1) / (double) seg) * Math.PI * 2.0;
			double c0 = Math.cos(a0) * radius;
			double s0 = Math.sin(a0) * radius;
			double c1 = Math.cos(a1) * radius;
			double s1 = Math.sin(a1) * radius;
			Vec3d p0 = center.add(tan1.multiply(c0)).add(tan2.multiply(s0));
			Vec3d p1 = center.add(tan1.multiply(c1)).add(tan2.multiply(s1));

			buffer.vertex(mat, (float) cx, (float) cy, (float) cz).color(cr, cg, cb, a).next();
			buffer.vertex(mat, (float) p0.x, (float) p0.y, (float) p0.z).color(rr, rg, rb, a).next();
			buffer.vertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).color(rr, rg, rb, a).next();
		}
		tessellator.draw();
	}

	private static void drawSunDiskFan(Matrix4f mat, BufferBuilder buffer, Tessellator tessellator,
			Vec3d center, Vec3d right, Vec3d up, float radius,
			int r, int g, int b, int a, int segments) {
		buffer.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
		int seg = Math.max(16, Math.min(64, segments));
		for (int i = 0; i < seg; i++) {
			double t0 = (i / (double) seg) * Math.PI * 2.0;
			double t1 = ((i + 1) / (double) seg) * Math.PI * 2.0;
			double c0 = Math.cos(t0) * radius;
			double s0 = Math.sin(t0) * radius;
			double c1 = Math.cos(t1) * radius;
			double s1 = Math.sin(t1) * radius;
			Vec3d p0 = center.add(right.multiply(c0)).add(up.multiply(s0));
			Vec3d p1 = center.add(right.multiply(c1)).add(up.multiply(s1));
			buffer.vertex(mat, (float) center.x, (float) center.y, (float) center.z).color(r, g, b, a).next();
			buffer.vertex(mat, (float) p0.x, (float) p0.y, (float) p0.z).color(r, g, b, a).next();
			buffer.vertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).color(r, g, b, a).next();
		}
		tessellator.draw();
	}

	/**
	 * In-space solar disk with chromatic corona rings (triangle fans, not stacked quads).
	 */
	public static void renderSunCorona(Matrix4f mat, Tessellator tessellator, BufferBuilder buffer,
			float sunX, float sunY, float sunZ, float diskRadius, float intensity) {
		Vec3d center = new Vec3d(sunX, sunY, sunZ);
		Vec3d dir = center.normalize();
		Vec3d aux = Math.abs(dir.y) > 0.998 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0);
		Vec3d right = dir.crossProduct(aux).normalize();
		Vec3d up = right.crossProduct(dir).normalize();
		float k = intensity;
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);
		drawSunDiskFan(mat, buffer, tessellator, center, right, up, diskRadius * 4.2f, (int) (255 * k), (int) (210 * k), (int) (150 * k), 22, 40);
		drawSunDiskFan(mat, buffer, tessellator, center, right, up, diskRadius * 2.6f, (int) (255 * k), (int) (230 * k), (int) (175 * k), 48, 44);
		drawSunDiskFan(mat, buffer, tessellator, center, right, up, diskRadius * 1.45f, (int) (255 * k), (int) (245 * k), (int) (210 * k), 115, 48);
		drawSunDiskFan(mat, buffer, tessellator, center, right, up, diskRadius, 255, 252, 245, 255, 56);
	}

	/**
	 * Forward-scattered interplanetary dust cone toward the Sun + extremely faint counter-glow and airglow patches.
	 */
	public static void renderZodiacalLight(Matrix4f mat, BufferBuilder buffer, Tessellator tessellator,
			float sunX, float sunY, float sunZ, float strength) {
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);
		RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		float sl = (float) Math.sqrt(sunX * sunX + sunY * sunY + sunZ * sunZ);
		if (sl < 1.0e-3f) {
			RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			return;
		}
		float sux = sunX / sl;
		float suy = sunY / sl;
		float suz = sunZ / sl;
		Vec3d sunDir = new Vec3d(sux, suy, suz);
		for (int k = 0; k < 10; k++) {
			float t = (k + 1) / 11.0f;
			Vec3d c = sunDir.multiply(GcSkyMath.SKY_RADIUS * (0.10 + 0.86 * t));
			float rad = GcSkyMath.SKY_RADIUS * (0.38f - 0.024f * k);
			int a = (int) (strength * 14 * (1.0f - t * 0.82f));
			drawOrientedDisk(mat, tessellator, buffer, c, sunDir, rad, 0x221C12, 0x6E5C3E, a, 36);
		}
		Vec3d g = sunDir.multiply(-GcSkyMath.SKY_RADIUS * 0.62);
		drawOrientedDisk(mat, tessellator, buffer, g, sunDir.negate(), GcSkyMath.SKY_RADIUS * 0.17f, 0x0C0C0C, 0x262624, (int) (strength * 6), 24);
		java.util.Random rg = new java.util.Random(4242L);
		for (int h = 0; h < 5; h++) {
			rg.setSeed(4242L + h * 313L);
			double th = rg.nextDouble() * Math.PI * 2.0;
			double ph = (rg.nextDouble() - 0.5) * 0.42;
			float rr = GcSkyMath.SKY_RADIUS;
			float ax = (float) (rr * Math.cos(ph) * Math.cos(th));
			float ay = (float) (rr * Math.sin(ph));
			float az = (float) (rr * Math.cos(ph) * Math.sin(th));
			Vec3d pos = new Vec3d(ax, ay, az);
			drawOrientedDisk(mat, tessellator, buffer, pos, pos.normalize(), GcSkyMath.SKY_RADIUS * 0.11f, 0x061208, 0x1A3820, (int) (strength * 8), 20);
		}
		RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
	}

	/** Large additive wisps — keep alpha tiny so FPS stays stable. */
	public static void renderNebulaWisps(Matrix4f mat, BufferBuilder buffer, Tessellator tessellator, int count, long seed, float strength) {
		if (count <= 0) {
			return;
		}
		java.util.Random r = new java.util.Random(seed);
		RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);
		for (int i = 0; i < count; i++) {
			r.setSeed(seed + i * 100003L);
			double th = r.nextDouble() * Math.PI * 2.0;
			double ph = (r.nextDouble() - 0.5) * Math.PI * 0.55;
			float rad = GcSkyMath.SKY_RADIUS;
			float ax = (float) (rad * Math.cos(ph) * Math.cos(th));
			float ay = (float) (rad * Math.sin(ph));
			float az = (float) (rad * Math.cos(ph) * Math.sin(th));
			Vec3d pos = new Vec3d(ax, ay, az);
			Vec3d n = pos.normalize();
			float size = GcSkyMath.SKY_RADIUS * (0.22f + r.nextFloat() * 0.18f);
			int hue = r.nextInt(3);
			int cr = hue == 0 ? 0x4A : 0x2A;
			int cg = hue == 1 ? 0x38 : 0x22;
			int cb = 0x55;
			int a = (int) (strength * (7 + r.nextInt(6)));
			drawOrientedDisk(mat, tessellator, buffer, pos, n, size, (cr << 16) | (cg << 8) | cb, (cr << 16) | (cg << 8) | cb, a, 28);
		}
		RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
	}
}

package ru.galacticube.client.render.sky;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * Shared sky geometry constants and camera alignment helpers.
 */
public final class GcSkyMath {
	private GcSkyMath() {}

	/**
	 * Radius of the celestial sphere in arbitrary units. Must match other sky renderers in this mod
	 * so apparent sizes stay consistent if a player travels between dimensions in one session.
	 */
	public static final float SKY_RADIUS = 100.0f;

	/**
	 * Centers the sky dome on the camera so parallax is eliminated (same idea as vanilla end sky).
	 */
	public static void translateToCamera(MatrixStack stack, Camera camera) {
		Vec3d p = camera.getPos();
		stack.translate(p.x, p.y, p.z);
	}

	/**
	 * Undo {@link net.minecraft.client.render.GameRenderer} view rotation so celestial geometry
	 * stays fixed in world space when the player looks around.
	 * <p>
	 * GameRenderer applies {@code X(pitch)} then {@code Y(yaw + 180)}. Conjugating
	 * {@link Camera#getRotation()} is <em>not</em> enough — that quaternion omits the +180° yaw
	 * offset, which makes the sky appear to stick to the cursor.
	 */
	public static void rotateSkyWithCamera(MatrixStack stack, Camera camera) {
		stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-(camera.getYaw() + 180.0f)));
		stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-camera.getPitch()));
	}

	/** Translate to camera, then cancel view rotation. */
	public static void alignSkyToWorld(MatrixStack stack, Camera camera) {
		translateToCamera(stack, camera);
		rotateSkyWithCamera(stack, camera);
	}

	/**
	 * Emit a camera-facing (origin-facing) colored quad at a point on the celestial sphere.
	 * Celestial space has the viewer at the origin after {@link #alignSkyToWorld}.
	 */
	public static void quadFacingOrigin(BufferBuilder buffer, Matrix4f mat,
	                                    float cx, float cy, float cz, float half,
	                                    int r, int g, int b, int a) {
		float[] c = facingCorners(cx, cy, cz, half);
		buffer.vertex(mat, c[0], c[1], c[2]).color(r, g, b, a).next();
		buffer.vertex(mat, c[3], c[4], c[5]).color(r, g, b, a).next();
		buffer.vertex(mat, c[6], c[7], c[8]).color(r, g, b, a).next();
		buffer.vertex(mat, c[9], c[10], c[11]).color(r, g, b, a).next();
	}

	/**
	 * Same as {@link #quadFacingOrigin} with UV corners (u0,v0)–(u1,v1).
	 */
	public static void texturedQuadFacingOrigin(BufferBuilder buffer, Matrix4f mat,
	                                            float cx, float cy, float cz, float half,
	                                            float u0, float v0, float u1, float v1,
	                                            int r, int g, int b, int a) {
		float[] c = facingCorners(cx, cy, cz, half);
		buffer.vertex(mat, c[0], c[1], c[2]).texture(u0, v1).color(r, g, b, a).next();
		buffer.vertex(mat, c[3], c[4], c[5]).texture(u1, v1).color(r, g, b, a).next();
		buffer.vertex(mat, c[6], c[7], c[8]).texture(u1, v0).color(r, g, b, a).next();
		buffer.vertex(mat, c[9], c[10], c[11]).texture(u0, v0).color(r, g, b, a).next();
	}

	/** 4 corners × xyz for a quad facing the origin. */
	private static float[] facingCorners(float cx, float cy, float cz, float half) {
		Vec3d d = new Vec3d(cx, cy, cz);
		double len = d.length();
		if (len < 1e-6) {
			d = new Vec3d(0, 0, -1);
		} else {
			d = d.multiply(1.0 / len);
		}
		Vec3d aux = Math.abs(d.y) > 0.98 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0);
		Vec3d right = d.crossProduct(aux).normalize();
		Vec3d up = d.crossProduct(right).normalize();
		float rx = (float) (right.x * half), ry = (float) (right.y * half), rz = (float) (right.z * half);
		float ux = (float) (up.x * half), uy = (float) (up.y * half), uz = (float) (up.z * half);
		return new float[]{
				cx - rx - ux, cy - ry - uy, cz - rz - uz,
				cx + rx - ux, cy + ry - uy, cz + rz - uz,
				cx + rx + ux, cy + ry + uy, cz + rz + uz,
				cx - rx + ux, cy - ry + uy, cz - rz + uz
		};
	}
}

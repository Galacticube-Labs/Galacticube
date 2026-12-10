package ru.galacticube.content.blocks.client;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.blocks.PlanetGlobeBlock;
import ru.galacticube.content.blocks.PlanetGlobeBlockEntity;

/**
 * Desk display: side metal stand + spinning textured cube (Galacticube = cube, not sphere).
 */
public class PlanetGlobeBlockEntityRenderer implements BlockEntityRenderer<PlanetGlobeBlockEntity> {
	private static final Identifier STAND_TEX = GalacticubeMod.id("textures/block/rocket_metal.png");
	private static final float CUBE = 0.26f;

	public PlanetGlobeBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {}

	@Override
	public void render(PlanetGlobeBlockEntity entity, float tickDelta, MatrixStack matrices,
					   VertexConsumerProvider vertices, int light, int overlay) {
		Identifier planet = STAND_TEX;
		if (entity.getCachedState().getBlock() instanceof PlanetGlobeBlock globe) {
			planet = globe.getPlanetTexture();
		}
		matrices.push();
		matrices.translate(0.5, 0.0, 0.5);
		renderGlobeAtOrigin(planet, matrices, vertices, light, overlay,
				entity.getWorld() != null ? entity.getWorld().getTime() + tickDelta : 0f);
		matrices.pop();
	}

	/** @deprecated use {@link #renderGlobeItem} — kept for any old call sites */
	@Deprecated
	public static void renderGlobe(Identifier planetTex, MatrixStack matrices,
								   VertexConsumerProvider vertices, int light, int overlay, float time) {
		matrices.push();
		matrices.translate(0.5, 0.0, 0.5);
		renderGlobeAtOrigin(planetTex, matrices, vertices, light, overlay, time);
		matrices.pop();
	}

	/** Inventory / hand / ground — mode-aware centering (no double 0.5 translate). */
	public static void renderGlobeItem(Identifier planetTex, MatrixStack matrices,
									   VertexConsumerProvider vertices, int light, int overlay,
									   ModelTransformationMode mode) {
		matrices.push();
		switch (mode) {
			case GUI -> {
				matrices.translate(0.5f, 0.50f, 0.5f);
				matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(28f));
				matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(35f));
				matrices.scale(0.96f, 0.96f, 0.96f);
				matrices.translate(0.0f, -0.40f, 0.0f);
			}
			case GROUND -> {
				matrices.translate(0.5f, 0.0f, 0.5f);
				matrices.scale(0.55f, 0.55f, 0.55f);
			}
			case FIXED -> {
				matrices.translate(0.5f, 0.05f, 0.5f);
				matrices.scale(0.7f, 0.7f, 0.7f);
			}
			case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> {
				matrices.translate(0.5f, 0.12f, 0.45f);
				matrices.scale(0.7f, 0.7f, 0.7f);
			}
			case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> {
				matrices.translate(0.5f, 0.2f, 0.5f);
				matrices.scale(0.45f, 0.45f, 0.45f);
			}
			case HEAD -> {
				matrices.translate(0.5f, 0.35f, 0.5f);
				matrices.scale(0.85f, 0.85f, 0.85f);
			}
			default -> matrices.translate(0.5f, 0.0f, 0.5f);
		}
		float time = (Util.getMeasuringTimeMs() % 3_600_000L) * 0.08f;
		renderGlobeAtOrigin(planetTex, matrices, vertices, light, overlay, time);
		matrices.pop();
	}

	/** Draw stand + cube with local origin at base center (XZ) / floor (Y). */
	public static void renderGlobeAtOrigin(Identifier planetTex, MatrixStack matrices,
										   VertexConsumerProvider vertices, int light, int overlay, float time) {
		VertexConsumer metal = vertices.getBuffer(RenderLayer.getEntityCutout(STAND_TEX));
		drawSideStand(matrices, metal, light, overlay);

		matrices.push();
		matrices.translate(0.0, 0.56, 0.0);
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 0.35f));
		VertexConsumer planet = vertices.getBuffer(RenderLayer.getEntityCutout(planetTex));
		drawCube(matrices, planet, light, overlay);
		matrices.pop();
	}

	/** Classic desk globe: base + vertical post on +X + inward arm holding the cube. */
	private static void drawSideStand(MatrixStack matrices, VertexConsumer buf, int light, int overlay) {
		// Base plate
		cuboid(matrices, buf, -0.26f, 0.00f, -0.26f, 0.30f, 0.05f, 0.26f, light, overlay);
		// Base step
		cuboid(matrices, buf, -0.18f, 0.05f, -0.18f, 0.22f, 0.08f, 0.18f, light, overlay);
		// Side post (right)
		cuboid(matrices, buf, 0.20f, 0.08f, -0.04f, 0.28f, 0.58f, 0.04f, light, overlay);
		// Inward arm to cube
		cuboid(matrices, buf, 0.02f, 0.52f, -0.035f, 0.24f, 0.60f, 0.035f, light, overlay);
		// Small cradle under cube
		cuboid(matrices, buf, -0.07f, 0.48f, -0.07f, 0.07f, 0.52f, 0.07f, light, overlay);
	}

	private static void drawCube(MatrixStack matrices, VertexConsumer buf, int light, int overlay) {
		float s = CUBE;
		cuboidTextured(matrices, buf, -s, -s, -s, s, s, s, light, overlay);
	}

	private static void cuboid(MatrixStack matrices, VertexConsumer buf,
							   float x0, float y0, float z0, float x1, float y1, float z1,
							   int light, int overlay) {
		Matrix4f mat = matrices.peek().getPositionMatrix();
		Matrix3f norm = matrices.peek().getNormalMatrix();
		face(buf, mat, norm, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, light, overlay);
		face(buf, mat, norm, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, light, overlay);
		face(buf, mat, norm, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, 0, 1, 0, light, overlay);
		face(buf, mat, norm, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, 0, -1, 0, light, overlay);
		face(buf, mat, norm, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, light, overlay);
		face(buf, mat, norm, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, light, overlay);
	}

	private static void cuboidTextured(MatrixStack matrices, VertexConsumer buf,
									   float x0, float y0, float z0, float x1, float y1, float z1,
									   int light, int overlay) {
		cuboid(matrices, buf, x0, y0, z0, x1, y1, z1, light, overlay);
	}

	private static void face(VertexConsumer buf, Matrix4f mat, Matrix3f norm,
							 float x0, float y0, float z0, float x1, float y1, float z1,
							 float x2, float y2, float z2, float x3, float y3, float z3,
							 float nx, float ny, float nz, int light, int overlay) {
		vert(buf, mat, norm, x0, y0, z0, 0f, 1f, nx, ny, nz, light, overlay);
		vert(buf, mat, norm, x1, y1, z1, 1f, 1f, nx, ny, nz, light, overlay);
		vert(buf, mat, norm, x2, y2, z2, 1f, 0f, nx, ny, nz, light, overlay);
		vert(buf, mat, norm, x3, y3, z3, 0f, 0f, nx, ny, nz, light, overlay);
	}

	private static void vert(VertexConsumer buf, Matrix4f mat, Matrix3f norm,
							 float x, float y, float z, float u, float v,
							 float nx, float ny, float nz, int light, int overlay) {
		buf.vertex(mat, x, y, z)
				.color(255, 255, 255, 255)
				.texture(u, v)
				.overlay(overlay)
				.light(light)
				.normal(norm, nx, ny, nz)
				.next();
	}
}

package ru.galacticube.client.render;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.QuadrupedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.client.mixin.QuadrupedEntityModelAccessor;
import ru.galacticube.gameplay.AnimalSuits;

/**
 * Worn EVA look: translucent shell following the animal model, plus helmet/tanks
 * parented to quadruped head/body bones (not a flat item on the back).
 */
public class AnimalSuitFeatureRenderer<T extends LivingEntity, M extends EntityModel<T>>
		extends FeatureRenderer<T, M> {

	private static final Identifier SHELL = GalacticubeMod.id("textures/entity/animal_space_suit_shell.png");
	private static final Identifier OVERLAY = GalacticubeMod.id("textures/entity/animal_space_suit_overlay.png");
	private static final float ATLAS = 64f;

	public AnimalSuitFeatureRenderer(FeatureRendererContext<T, M> context) {
		super(context);
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
			T entity, float limbAngle, float limbDistance, float tickDelta,
			float animationProgress, float headYaw, float headPitch) {
		if (!AnimalSuits.hasSuit(entity)) return;
		if (entity.isInvisible()) return;

		M model = this.getContextModel();

		// Full-body suit shell that follows every limb (looks equipped, not placed on top)
		matrices.push();
		float inflate = 1.07f;
		matrices.scale(inflate, inflate, inflate);
		VertexConsumer shellVc = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(SHELL));
		model.render(matrices, shellVc, light, OverlayTexture.DEFAULT_UV, 0.92f, 0.96f, 1.0f, 0.55f);
		matrices.pop();

		VertexConsumer solid = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(OVERLAY));
		VertexConsumer glass = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(OVERLAY));

		float w = Math.max(0.35f, entity.getWidth());
		float h = Math.max(0.45f, entity.getHeight());

		if (model instanceof QuadrupedEntityModel<?> quad) {
			QuadrupedEntityModelAccessor access = (QuadrupedEntityModelAccessor) quad;
			ModelPart head = access.galacticube$getHead();
			ModelPart body = access.galacticube$getBody();

			// Helmet dome — locked to head bone (turns with look)
			matrices.push();
			head.rotate(matrices);
			float hs = Math.max(0.28f, w * 0.42f);
			texturedBox(matrices, glass, light, -hs * 0.5f, -hs * 0.85f, -hs * 0.55f,
					hs, hs * 0.95f, hs * 1.05f, 0, 0, 16, 16, 210);
			texturedBox(matrices, solid, light, -hs * 0.55f, -hs * 0.12f, -hs * 0.58f,
					hs * 1.1f, hs * 0.18f, hs * 1.12f, 16, 16, 16, 8, 255);
			matrices.pop();

			// Dual O₂ pack — locked to body bone (moves with torso)
			matrices.push();
			body.rotate(matrices);
			// Quadruped body is pitched ~90°: local -Y is toward the back
			float tw = Math.max(0.12f, w * 0.18f);
			float th = Math.max(0.22f, h * 0.28f);
			float td = Math.max(0.10f, w * 0.16f);
			texturedBox(matrices, solid, light, -tw * 1.05f, -th * 0.15f, -td * 0.2f,
					tw * 2.1f, th * 0.18f, td * 0.7f, 0, 16, 16, 8, 255);
			texturedBox(matrices, solid, light, -tw * 1.0f, -th * 0.05f, -td * 0.15f,
					tw * 0.85f, th, td, 32, 0, 16, 16, 255);
			texturedBox(matrices, solid, light, tw * 0.15f, -th * 0.05f, -td * 0.15f,
					tw * 0.85f, th, td, 32, 0, 16, 16, 255);
			matrices.pop();
		} else {
			// Non-quadrupeds: small pack/helmet in entity space (shell still wraps the body)
			matrices.push();
			matrices.translate(0.0, h * 0.78, w * 0.12);
			float hs = Math.max(0.26f, w * 0.40f);
			texturedBox(matrices, glass, light, -hs * 0.48f, -hs * 0.5f, -hs * 0.48f,
					hs * 0.96f, hs * 0.9f, hs * 0.96f, 0, 0, 16, 16, 200);
			matrices.pop();

			matrices.push();
			matrices.translate(0.0, h * 0.48, -w * 0.42f);
			float tw = Math.max(0.12f, w * 0.18f);
			float th = Math.max(0.22f, h * 0.28f);
			float td = Math.max(0.10f, w * 0.16f);
			texturedBox(matrices, solid, light, -tw * 1.0f, -th * 0.35f, -td * 0.35f,
					tw * 0.85f, th, td, 32, 0, 16, 16, 255);
			texturedBox(matrices, solid, light, tw * 0.15f, -th * 0.35f, -td * 0.35f,
					tw * 0.85f, th, td, 32, 0, 16, 16, 255);
			matrices.pop();
		}
	}

	private static void texturedBox(MatrixStack matrices, VertexConsumer vc, int light,
			float x0, float y0, float z0, float sx, float sy, float sz,
			int u, int v, int uw, int vh, int alpha) {
		MatrixStack.Entry entry = matrices.peek();
		Matrix4f pose = entry.getPositionMatrix();
		Matrix3f normal = entry.getNormalMatrix();
		float x1 = x0 + sx;
		float y1 = y0 + sy;
		float z1 = z0 + sz;
		float u0 = u / ATLAS;
		float v0 = v / ATLAS;
		float u1 = (u + uw) / ATLAS;
		float v1 = (v + vh) / ATLAS;

		quad(vc, pose, normal, light, alpha, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, u0, v1, u1, v1, u1, v0, u0, v0, 0, 0, -1);
		quad(vc, pose, normal, light, alpha, x0, y0, z1, x0, y1, z1, x1, y1, z1, x1, y0, z1, u0, v1, u0, v0, u1, v0, u1, v1, 0, 0, 1);
		quad(vc, pose, normal, light, alpha, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, u0, v0, u1, v0, u1, v1, u0, v1, 0, 1, 0);
		quad(vc, pose, normal, light, alpha, x0, y0, z0, x0, y0, z1, x1, y0, z1, x1, y0, z0, u0, v0, u0, v1, u1, v1, u1, v0, 0, -1, 0);
		quad(vc, pose, normal, light, alpha, x0, y0, z0, x0, y1, z0, x0, y1, z1, x0, y0, z1, u1, v1, u1, v0, u0, v0, u0, v1, -1, 0, 0);
		quad(vc, pose, normal, light, alpha, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, u0, v1, u1, v1, u1, v0, u0, v0, 1, 0, 0);
	}

	private static void quad(VertexConsumer vc, Matrix4f pose, Matrix3f normal, int light, int a,
			float x0, float y0, float z0,
			float x1, float y1, float z1,
			float x2, float y2, float z2,
			float x3, float y3, float z3,
			float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3,
			float nx, float ny, float nz) {
		vc.vertex(pose, x0, y0, z0).color(255, 255, 255, a).texture(u0, v0)
				.overlay(OverlayTexture.DEFAULT_UV).light(light).normal(normal, nx, ny, nz).next();
		vc.vertex(pose, x1, y1, z1).color(255, 255, 255, a).texture(u1, v1)
				.overlay(OverlayTexture.DEFAULT_UV).light(light).normal(normal, nx, ny, nz).next();
		vc.vertex(pose, x2, y2, z2).color(255, 255, 255, a).texture(u2, v2)
				.overlay(OverlayTexture.DEFAULT_UV).light(light).normal(normal, nx, ny, nz).next();
		vc.vertex(pose, x3, y3, z3).color(255, 255, 255, a).texture(u3, v3)
				.overlay(OverlayTexture.DEFAULT_UV).light(light).normal(normal, nx, ny, nz).next();
	}
}

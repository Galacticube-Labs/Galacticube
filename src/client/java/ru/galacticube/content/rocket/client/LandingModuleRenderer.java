package ru.galacticube.content.rocket.client;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.rocket.entity.LandingModuleEntity;

/** Renders original Galacticube lander; model is Y-up from feet. */
public class LandingModuleRenderer extends EntityRenderer<LandingModuleEntity> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/entity/rocket/landing_module.png");
	private final LandingModuleModel model;

	public LandingModuleRenderer(EntityRendererFactory.Context ctx) {
		super(ctx);
		this.model = new LandingModuleModel(ctx.getPart(LandingModuleModel.LAYER));
		this.shadowRadius = 1.2f;
	}

	@Override
	public void render(LandingModuleEntity entity, float yaw, float tickDelta, MatrixStack matrices,
					   VertexConsumerProvider vertices, int light) {
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
		// Gentle nose-up early, fades out — no bobbing
		float progress = entity.getDescentProgress(tickDelta);
		float tilt = (1.0f - progress) * (1.0f - progress) * 4.0f;
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(tilt));

		VertexConsumer buffer = vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
		this.model.setAngles(entity, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
		this.model.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, 1.0f, 1.0f, 1.0f, 1.0f);
		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertices, light);
	}

	@Override
	public Identifier getTexture(LandingModuleEntity entity) {
		return TEXTURE;
	}
}

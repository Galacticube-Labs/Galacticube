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
import ru.galacticube.content.rocket.entity.ParachuteEntity;

public class ParachuteRenderer extends EntityRenderer<ParachuteEntity> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/entity/rocket/parachute.png");
	private final ParachuteModel model;

	public ParachuteRenderer(EntityRendererFactory.Context ctx) {
		super(ctx);
		this.model = new ParachuteModel(ctx.getPart(ParachuteModel.LAYER));
		this.shadowRadius = 0.9f;
	}

	@Override
	public void render(ParachuteEntity entity, float yaw, float tickDelta, MatrixStack matrices,
					   VertexConsumerProvider vertices, int light) {
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
		// Gentle yaw sway only (X tilt read as vertical bounce)
		float t = entity.age + tickDelta;
		float swayZ = (float) Math.sin(t * 0.07) * 1.8f;
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(swayZ));

		VertexConsumer buffer = vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
		this.model.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, 1.0f, 1.0f, 1.0f, 1.0f);
		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertices, light);
	}

	@Override
	public Identifier getTexture(ParachuteEntity entity) {
		return TEXTURE;
	}
}

package ru.galacticube.content.vehicle.client;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.vehicle.PlanetaryRoverEntity;

public class PlanetaryRoverRenderer extends EntityRenderer<PlanetaryRoverEntity> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/entity/vehicle/planetary_rover.png");
	private final PlanetaryRoverModel model;

	public PlanetaryRoverRenderer(EntityRendererFactory.Context ctx) {
		super(ctx);
		this.model = new PlanetaryRoverModel(ctx.getPart(PlanetaryRoverModel.LAYER));
		this.shadowRadius = 1.6f * PlanetaryRoverEntity.MODEL_SCALE;
	}

	@Override
	public void render(PlanetaryRoverEntity entity, float yaw, float tickDelta, MatrixStack matrices,
					   VertexConsumerProvider vertices, int light) {
		matrices.push();
		float y = MathHelper.lerpAngleDegrees(tickDelta, entity.prevYaw, entity.getYaw());
		float pitch = entity.getBodyPitch(tickDelta);
		float roll = entity.getBodyRoll(tickDelta);
		float s = PlanetaryRoverEntity.MODEL_SCALE;
		// Living-entity Y-down transform with uniform scale baked into the flip
		// (scale-after-translate buried the wheels under the terrain).
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - y));
		// Terrain follow: pitch = climb/descent, roll = side lean (after yaw = local axes).
		// Signs flipped with the subsequent (-s,-s,s) so nose-up / lean match the slope.
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-roll));
		matrices.scale(-s, -s, s);
		matrices.translate(0.0f, -1.501f, 0.0f);
		this.model.setAngles(entity, 0.0f, 0.0f, tickDelta, 0.0f, 0.0f);
		VertexConsumer buffer = vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
		this.model.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, 1.0f, 1.0f, 1.0f, 1.0f);
		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertices, light);
	}

	@Override
	public Identifier getTexture(PlanetaryRoverEntity entity) {
		return TEXTURE;
	}
}

package ru.galacticube.content.rocket.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.block.Blocks;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.rocket.entity.ParachuteCargoEntity;

/** Chest crate + small parachute canopy flying beside the player. */
public class ParachuteCargoRenderer extends EntityRenderer<ParachuteCargoEntity> {
	private static final Identifier CHUTE_TEX = GalacticubeMod.id("textures/entity/rocket/parachute.png");
	private final ParachuteModel chuteModel;

	public ParachuteCargoRenderer(EntityRendererFactory.Context ctx) {
		super(ctx);
		this.chuteModel = new ParachuteModel(ctx.getPart(ParachuteModel.LAYER));
		this.shadowRadius = 0.6f;
	}

	@Override
	public void render(ParachuteCargoEntity entity, float yaw, float tickDelta, MatrixStack matrices,
					   VertexConsumerProvider vertices, int light) {
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));

		// Compact canopy above the chest (taller model — scale down, sit just above lid)
		matrices.push();
		matrices.translate(0.0f, -0.05f, 0.0f);
		matrices.scale(0.4f, 0.4f, 0.4f);
		float t = entity.age + tickDelta;
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) Math.sin(t * 0.1) * 2.0f));
		VertexConsumer chuteBuf = vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(CHUTE_TEX));
		this.chuteModel.render(matrices, chuteBuf, light, OverlayTexture.DEFAULT_UV, 1.0f, 1.0f, 1.0f, 1.0f);
		matrices.pop();

		// Chest at harness height
		matrices.push();
		matrices.translate(-0.5f, -0.05f, -0.5f);
		BlockRenderManager brm = MinecraftClient.getInstance().getBlockRenderManager();
		brm.renderBlockAsEntity(Blocks.CHEST.getDefaultState(), matrices, vertices, light, OverlayTexture.DEFAULT_UV);
		matrices.pop();

		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertices, light);
	}

	@Override
	public Identifier getTexture(ParachuteCargoEntity entity) {
		return CHUTE_TEX;
	}
}

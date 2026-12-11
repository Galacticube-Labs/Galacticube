package ru.galacticube.content.vehicle.client;

import net.minecraft.block.Blocks;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.vehicle.RoverCargoTrailerEntity;

/** Simple chest-on-frame placeholder until a dedicated model ships. */
public class RoverCargoTrailerRenderer extends EntityRenderer<RoverCargoTrailerEntity> {
	private final BlockRenderManager blocks;

	public RoverCargoTrailerRenderer(EntityRendererFactory.Context ctx) {
		super(ctx);
		this.blocks = ctx.getBlockRenderManager();
		this.shadowRadius = 0.8f;
	}

	@Override
	public void render(RoverCargoTrailerEntity entity, float yaw, float tickDelta, MatrixStack matrices,
			VertexConsumerProvider vertices, int light) {
		matrices.push();
		matrices.translate(0.0, 0.05, 0.0);
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
		matrices.scale(1.15f, 0.85f, 1.4f);
		matrices.translate(-0.5, 0.0, -0.5);
		blocks.renderBlockAsEntity(Blocks.CHEST.getDefaultState(), matrices, vertices, light, 0);
		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertices, light);
	}

	@Override
	public Identifier getTexture(RoverCargoTrailerEntity entity) {
		return GalacticubeMod.id("textures/entity/planetary_rover.png");
	}
}

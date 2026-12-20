package ru.galacticube.content.rocket.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.random.Random;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.rocket.LunarRocketBlockEntity;

public class LunarRocketBlockEntityRenderer implements BlockEntityRenderer<LunarRocketBlockEntity> {
	private final BlockRenderManager blockRenderManager;

	public LunarRocketBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
		this.blockRenderManager = ctx.getRenderManager();
	}

	@Override
	public void render(LunarRocketBlockEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
		if (FlyingRocketRenderer.isFlying() && FlyingRocketRenderer.getOriginalPos() != null
				&& FlyingRocketRenderer.getOriginalPos().equals(entity.getPos())) {
			return;
		}

		// Classic rocket keeps the old block model
		if (entity.getCachedState().isOf(GCBlocks.CLASSIC_LUNAR_ROCKET)) {
			renderClassic(entity, matrices, vertexConsumers, overlay);
			return;
		}

		RocketRenderHelper.renderAtBlockCorner(entity.getCachedState(), matrices, vertexConsumers, light, overlay);
	}

	/** Model extends well above/around the 1-block pad — do not cull to the pad AABB. */
	@Override
	public boolean rendersOutsideBoundingBox(LunarRocketBlockEntity entity) {
		return true;
	}

	@Override
	public int getRenderDistance() {
		return 128;
	}

	private void renderClassic(LunarRocketBlockEntity entity, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int overlay) {
		var facing = ru.galacticube.content.rocket.LunarRocketBlock.facingOf(entity.getCachedState());
		var center = ru.galacticube.content.rocket.LunarRocketBlock.footprintCenter(facing);

		matrices.push();
		matrices.translate(center.x, 0.0, center.z);
		matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(facing.asRotation() - 180.0f));
		matrices.translate(-1.0, 0.0, -1.0);
		matrices.scale(2.0f, 5.5f, 2.0f);

		MinecraftClient client = MinecraftClient.getInstance();
		BakedModel missing = client.getBakedModelManager().getMissingModel();
		BakedModel model = blockRenderManager.getModel(entity.getCachedState());
		if (model == missing) {
			model = client.getBakedModelManager().getModel(new ModelIdentifier("galacticube", "block/classic_lunar_rocket_scaled", ""));
		}
		if (model != missing) {
			VertexConsumer buffer = vertexConsumers.getBuffer(
					net.minecraft.client.render.RenderLayers.getBlockLayer(entity.getCachedState()));
			blockRenderManager.getModelRenderer().render(
					entity.getWorld(),
					model,
					entity.getCachedState(),
					entity.getPos(),
					matrices,
					buffer,
					false,
					Random.create(),
					entity.getCachedState().getRenderingSeed(entity.getPos()),
					overlay
			);
		}
		matrices.pop();
	}
}

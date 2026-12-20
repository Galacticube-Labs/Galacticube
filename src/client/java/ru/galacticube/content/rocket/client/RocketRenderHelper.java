package ru.galacticube.content.rocket.client;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.rocket.LunarRocketBlock;

/**
 * Shared Ad Astra–style rocket rendering (entity model + 128² skin).
 */
public final class RocketRenderHelper {
	public static final Identifier TEX_T1 = GalacticubeMod.id("textures/entity/rocket/tier_1_rocket.png");
	public static final Identifier TEX_T2 = GalacticubeMod.id("textures/entity/rocket/tier_2_rocket.png");
	public static final Identifier TEX_T3 = GalacticubeMod.id("textures/entity/rocket/tier_3_rocket.png");
	public static final Identifier TEX_T4 = GalacticubeMod.id("textures/entity/rocket/tier_4_rocket.png");

	private static GalacticubeRocketModel modelT1;
	private static GalacticubeRocketModel modelT2;
	private static GalacticubeRocketModel modelT3;
	private static GalacticubeRocketModel modelT4;

	private RocketRenderHelper() {}

	public static void ensureModels() {
		if (modelT1 != null) return;
		modelT1 = new GalacticubeRocketModel(GalacticubeRocketModel.getTier1TexturedModelData().createModel());
		modelT2 = new GalacticubeRocketModel(GalacticubeRocketModel.getTier2TexturedModelData().createModel());
		modelT3 = new GalacticubeRocketModel(GalacticubeRocketModel.getTier3TexturedModelData().createModel());
		modelT4 = new GalacticubeRocketModel(GalacticubeRocketModel.getTier4TexturedModelData().createModel());
	}

	public static void clearCache() {
		modelT1 = modelT2 = modelT3 = modelT4 = null;
	}

	public static int tierOf(BlockState state) {
		Block b = state.getBlock();
		if (b == GCBlocks.LUNAR_ROCKET_LEVEL_2) return 2;
		if (b == GCBlocks.LUNAR_ROCKET_LEVEL_3) return 3;
		if (b == GCBlocks.LUNAR_ROCKET_LEVEL_4) return 4;
		return 1;
	}

	public static GalacticubeRocketModel modelForTier(int tier) {
		ensureModels();
		return switch (tier) {
			case 2 -> modelT2;
			case 3 -> modelT3;
			case 4 -> modelT4;
			default -> modelT1;
		};
	}

	public static Identifier textureForTier(int tier) {
		return switch (tier) {
			case 2 -> TEX_T2;
			case 3 -> TEX_T3;
			case 4 -> TEX_T4;
			default -> TEX_T1;
		};
	}

	private static void renderModel(GalacticubeRocketModel model, Identifier tex, MatrixStack matrices,
			VertexConsumerProvider vertices, int light, int overlay) {
		VertexConsumer buffer = vertices.getBuffer(GalacticubeRenderLayers.rocketCutout(tex));
		model.render(matrices, buffer, light, overlay == 0 ? OverlayTexture.DEFAULT_UV : overlay);
	}

	/**
	 * Render rocket centered on a 2×2 footprint starting at the matrix origin (block corner).
	 * Yaw follows {@link LunarRocketBlock#FACING}.
	 */
	public static void renderAtBlockCorner(BlockState state, MatrixStack matrices, VertexConsumerProvider vertices, int light, int overlay) {
		int tier = tierOf(state);
		GalacticubeRocketModel model = modelForTier(tier);
		Identifier tex = textureForTier(tier);
		Direction facing = LunarRocketBlock.facingOf(state);
		Vec3d center = LunarRocketBlock.footprintCenter(facing);

		matrices.push();
		matrices.translate(center.x, 0.0, center.z);
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(facing.asRotation()));
		matrices.scale(-1.0f, -1.0f, 1.0f);
		matrices.translate(0.0, -1.501, 0.0);
		renderModel(model, tex, matrices, vertices, light, overlay);
		matrices.pop();
	}

	public static void renderItem(int tier, MatrixStack matrices, VertexConsumerProvider vertices, int light, int overlay) {
		GalacticubeRocketModel model = modelForTier(tier);
		Identifier tex = textureForTier(tier);
		matrices.push();
		matrices.scale(1.0f, -1.0f, -1.0f);
		matrices.translate(0.0, -1.501, 0.0);
		renderModel(model, tex, matrices, vertices, light, overlay);
		matrices.pop();
	}
}

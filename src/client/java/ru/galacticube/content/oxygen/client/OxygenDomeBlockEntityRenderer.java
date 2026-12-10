package ru.galacticube.content.oxygen.client;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import ru.galacticube.content.oxygen.OxygenDomeBlock;
import ru.galacticube.content.oxygen.OxygenDomeBlockEntity;

/**
 * Translucent sphere while the dome is powered — the breathable bubble, not a glass box.
 */
public class OxygenDomeBlockEntityRenderer implements BlockEntityRenderer<OxygenDomeBlockEntity> {
	private static final float RADIUS = 4.0f;
	private static final int STACKS = 12;
	private static final int SLICES = 16;

	public OxygenDomeBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {}

	@Override
	public void render(OxygenDomeBlockEntity entity, float tickDelta, MatrixStack matrices,
					   VertexConsumerProvider vertices, int light, int overlay) {
		if (!entity.getCachedState().get(OxygenDomeBlock.ACTIVE)) return;

		matrices.push();
		matrices.translate(0.5, 0.15, 0.5);
		Matrix4f mat = matrices.peek().getPositionMatrix();
		VertexConsumer buf = vertices.getBuffer(RenderLayer.getTranslucent());

		for (int i = 0; i < STACKS; i++) {
			float phi0 = (float) (Math.PI * i / STACKS);
			float phi1 = (float) (Math.PI * (i + 1) / STACKS);
			float y0 = (float) Math.cos(phi0) * RADIUS;
			float y1 = (float) Math.cos(phi1) * RADIUS;
			float r0 = (float) Math.sin(phi0) * RADIUS;
			float r1 = (float) Math.sin(phi1) * RADIUS;
			for (int j = 0; j < SLICES; j++) {
				float th0 = (float) (Math.PI * 2 * j / SLICES);
				float th1 = (float) (Math.PI * 2 * (j + 1) / SLICES);
				float x00 = (float) Math.cos(th0) * r0;
				float z00 = (float) Math.sin(th0) * r0;
				float x01 = (float) Math.cos(th1) * r0;
				float z01 = (float) Math.sin(th1) * r0;
				float x10 = (float) Math.cos(th0) * r1;
				float z10 = (float) Math.sin(th0) * r1;
				float x11 = (float) Math.cos(th1) * r1;
				float z11 = (float) Math.sin(th1) * r1;
				vert(buf, mat, x00, y0, z00, light, overlay);
				vert(buf, mat, x01, y0, z01, light, overlay);
				vert(buf, mat, x11, y1, z11, light, overlay);
				vert(buf, mat, x10, y1, z10, light, overlay);
			}
		}
		matrices.pop();
	}

	private static void vert(VertexConsumer buf, Matrix4f mat, float x, float y, float z, int light, int overlay) {
		buf.vertex(mat, x, y, z).color(120, 220, 255, 48).texture(0f, 0f).overlay(overlay).light(light).normal(0, 1, 0).next();
	}

	@Override
	public boolean rendersOutsideBoundingBox(OxygenDomeBlockEntity entity) {
		return true;
	}

	@Override
	public int getRenderDistance() {
		return 48;
	}
}

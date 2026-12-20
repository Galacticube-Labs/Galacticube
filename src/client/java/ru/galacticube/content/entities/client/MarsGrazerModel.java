package ru.galacticube.content.entities.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.content.entities.MarsGrazerEntity;

/** Mars — low wide six-legged carapace. Texture 128×128. */
public class MarsGrazerModel extends EntityModel<MarsGrazerEntity> {
	private final ModelPart root;
	private final ModelPart shell;
	private final ModelPart head;
	private final ModelPart[] legs = new ModelPart[6];

	public MarsGrazerModel(ModelPart root) {
		this.root = root;
		this.shell = root.getChild("shell");
		this.head = root.getChild("head");
		for (int i = 0; i < 6; i++) {
			this.legs[i] = root.getChild("leg" + i);
		}
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();
		ModelPartData shell = root.addChild("shell", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-8.0f, -6.0f, -10.0f, 16.0f, 6.0f, 20.0f),
				ModelTransform.pivot(0.0f, 18.0f, 0.0f));
		shell.addChild("ridge", ModelPartBuilder.create()
						.uv(0, 28).cuboid(-5.0f, -8.5f, -7.0f, 10.0f, 3.0f, 14.0f),
				ModelTransform.NONE);
		shell.addChild("plate_r", ModelPartBuilder.create()
						.uv(52, 28).cuboid(-10.0f, -4.0f, -6.0f, 2.0f, 4.0f, 12.0f),
				ModelTransform.NONE);
		shell.addChild("plate_l", ModelPartBuilder.create()
						.uv(80, 28).cuboid(8.0f, -4.0f, -6.0f, 2.0f, 4.0f, 12.0f),
				ModelTransform.NONE);
		root.addChild("belly", ModelPartBuilder.create()
						.uv(0, 48).cuboid(-6.0f, -3.0f, -7.0f, 12.0f, 3.0f, 14.0f),
				ModelTransform.pivot(0.0f, 21.0f, 0.0f));
		root.addChild("head", ModelPartBuilder.create()
						.uv(72, 0).cuboid(-3.0f, -2.5f, -6.0f, 6.0f, 4.0f, 6.0f)
						.uv(72, 12).cuboid(-2.0f, -1.0f, -8.5f, 4.0f, 2.0f, 3.0f),
				ModelTransform.pivot(0.0f, 19.5f, -10.0f));
		float[][] piv = {
				{-7.2f, 20.0f, -6.0f}, {7.2f, 20.0f, -6.0f},
				{-7.6f, 20.0f, 0.0f}, {7.6f, 20.0f, 0.0f},
				{-7.2f, 20.0f, 6.0f}, {7.2f, 20.0f, 6.0f}
		};
		int[] uvx = {0, 16, 32, 48, 64, 80};
		for (int i = 0; i < 6; i++) {
			root.addChild("leg" + i, ModelPartBuilder.create()
							.uv(uvx[i], 68).cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 4.0f, 3.0f),
					ModelTransform.pivot(piv[i][0], piv[i][1], piv[i][2]));
		}
		return TexturedModelData.of(data, 128, 128);
	}

	@Override
	public void setAngles(MarsGrazerEntity entity, float limbAngle, float limbDistance,
						  float animationProgress, float headYaw, float headPitch) {
		this.head.yaw = headYaw * ((float) Math.PI / 180F) * 0.55f;
		this.head.pitch = headPitch * ((float) Math.PI / 180F) * 0.35f;
		for (int i = 0; i < 6; i++) {
			float phase = (i % 2 == 0) ? 0f : (float) Math.PI;
			this.legs[i].pitch = MathHelper.cos(limbAngle * 1.1f + phase) * 0.55f * limbDistance;
			this.legs[i].roll = (i % 2 == 0 ? -0.35f : 0.35f);
		}
		this.shell.pitch = MathHelper.sin(limbAngle * 0.7f) * 0.03f * limbDistance;
		this.head.pivotY = 19.5f + MathHelper.sin(animationProgress * 0.12f) * 0.15f;
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
					   float red, float green, float blue, float alpha) {
		root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}

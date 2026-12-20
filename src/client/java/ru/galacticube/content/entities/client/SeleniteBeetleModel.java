package ru.galacticube.content.entities.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.content.entities.SeleniteBeetleEntity;

public class SeleniteBeetleModel extends EntityModel<SeleniteBeetleEntity> {
	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart[] legs = new ModelPart[6];

	public SeleniteBeetleModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		for (int i = 0; i < 6; i++) {
			this.legs[i] = root.getChild("leg" + i);
		}
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();
		ModelPartData body = root.addChild("body", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-3.5f, -3.0f, -4.5f, 7.0f, 3.0f, 9.0f),
				ModelTransform.pivot(0.0f, 22.0f, 0.0f));
		body.addChild("shell", ModelPartBuilder.create()
						.uv(0, 16).cuboid(-3.0f, -4.4f, -4.0f, 6.0f, 2.0f, 8.0f),
				ModelTransform.NONE);
		body.addChild("glow", ModelPartBuilder.create()
						.uv(0, 28).cuboid(-1.0f, -4.8f, 1.5f, 2.0f, 1.0f, 3.0f),
				ModelTransform.NONE);
		root.addChild("head", ModelPartBuilder.create()
						.uv(32, 0).cuboid(-2.0f, -2.0f, -3.5f, 4.0f, 3.0f, 4.0f),
				ModelTransform.pivot(0.0f, 21.2f, -4.5f));
		float[][] piv = {
				{-3.6f, 22.2f, -2.5f}, {3.6f, 22.2f, -2.5f},
				{-3.6f, 22.2f, 0.0f}, {3.6f, 22.2f, 0.0f},
				{-3.6f, 22.2f, 2.5f}, {3.6f, 22.2f, 2.5f}
		};
		for (int i = 0; i < 6; i++) {
			root.addChild("leg" + i, ModelPartBuilder.create()
							.uv(48, 0).cuboid(-0.5f, 0.0f, -0.5f, 1.0f, 2.0f, 1.0f),
					ModelTransform.pivot(piv[i][0], piv[i][1], piv[i][2]));
		}
		return TexturedModelData.of(data, 64, 64);
	}

	@Override
	public void setAngles(SeleniteBeetleEntity entity, float limbAngle, float limbDistance,
						  float animationProgress, float headYaw, float headPitch) {
		this.head.yaw = headYaw * ((float) Math.PI / 180F) * 0.6f;
		this.head.pitch = headPitch * ((float) Math.PI / 180F) * 0.4f;
		for (int i = 0; i < 6; i++) {
			float phase = (i % 2 == 0) ? 0f : (float) Math.PI;
			this.legs[i].pitch = MathHelper.cos(limbAngle * 1.4f + phase) * 0.8f * limbDistance;
			this.legs[i].roll = (i % 2 == 0 ? -0.4f : 0.4f);
		}
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
					   float red, float green, float blue, float alpha) {
		root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}

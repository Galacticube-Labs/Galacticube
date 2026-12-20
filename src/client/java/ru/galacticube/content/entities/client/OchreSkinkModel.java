package ru.galacticube.content.entities.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.content.entities.OchreSkinkEntity;

public class OchreSkinkModel extends EntityModel<OchreSkinkEntity> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart legFR;
	private final ModelPart legFL;
	private final ModelPart legBR;
	private final ModelPart legBL;

	public OchreSkinkModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.tail = root.getChild("tail");
		this.legFR = root.getChild("leg_fr");
		this.legFL = root.getChild("leg_fl");
		this.legBR = root.getChild("leg_br");
		this.legBL = root.getChild("leg_bl");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();
		root.addChild("body", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-2.0f, -2.0f, -5.0f, 4.0f, 2.0f, 10.0f),
				ModelTransform.pivot(0.0f, 23.0f, 0.0f));
		root.addChild("head", ModelPartBuilder.create()
						.uv(28, 0).cuboid(-1.5f, -1.5f, -3.0f, 3.0f, 2.0f, 3.0f),
				ModelTransform.pivot(0.0f, 22.4f, -5.0f));
		root.addChild("tail", ModelPartBuilder.create()
						.uv(0, 16).cuboid(-1.0f, -0.8f, 0.0f, 2.0f, 1.0f, 8.0f),
				ModelTransform.pivot(0.0f, 22.6f, 5.0f));
		root.addChild("leg_fr", ModelPartBuilder.create()
						.uv(24, 16).cuboid(-0.5f, 0.0f, -1.0f, 1.0f, 1.0f, 2.0f),
				ModelTransform.pivot(-2.0f, 23.0f, -3.0f));
		root.addChild("leg_fl", ModelPartBuilder.create()
						.uv(24, 16).cuboid(-0.5f, 0.0f, -1.0f, 1.0f, 1.0f, 2.0f),
				ModelTransform.pivot(2.0f, 23.0f, -3.0f));
		root.addChild("leg_br", ModelPartBuilder.create()
						.uv(24, 16).cuboid(-0.5f, 0.0f, -1.0f, 1.0f, 1.0f, 2.0f),
				ModelTransform.pivot(-2.0f, 23.0f, 3.0f));
		root.addChild("leg_bl", ModelPartBuilder.create()
						.uv(24, 16).cuboid(-0.5f, 0.0f, -1.0f, 1.0f, 1.0f, 2.0f),
				ModelTransform.pivot(2.0f, 23.0f, 3.0f));
		return TexturedModelData.of(data, 64, 64);
	}

	@Override
	public void setAngles(OchreSkinkEntity entity, float limbAngle, float limbDistance,
						  float animationProgress, float headYaw, float headPitch) {
		this.head.yaw = headYaw * ((float) Math.PI / 180F) * 0.7f;
		this.head.pitch = headPitch * ((float) Math.PI / 180F) * 0.4f;
		float swing = MathHelper.cos(limbAngle * 1.3f) * 0.7f * limbDistance;
		this.legFR.yaw = swing;
		this.legBL.yaw = swing;
		this.legFL.yaw = -swing;
		this.legBR.yaw = -swing;
		this.tail.yaw = MathHelper.sin(animationProgress * 0.25f) * 0.25f
				+ MathHelper.cos(limbAngle * 0.6f) * 0.2f * limbDistance;
		this.body.yaw = MathHelper.sin(limbAngle * 0.5f) * 0.08f * limbDistance;
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
					   float red, float green, float blue, float alpha) {
		root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}

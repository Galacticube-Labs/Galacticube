package ru.galacticube.content.entities.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.content.entities.DustHareEntity;

public class DustHareModel extends EntityModel<DustHareEntity> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart earR;
	private final ModelPart earL;
	private final ModelPart legFR;
	private final ModelPart legFL;
	private final ModelPart legBR;
	private final ModelPart legBL;
	private final ModelPart tail;

	public DustHareModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.earR = this.head.getChild("ear_r");
		this.earL = this.head.getChild("ear_l");
		this.legFR = root.getChild("leg_fr");
		this.legFL = root.getChild("leg_fl");
		this.legBR = root.getChild("leg_br");
		this.legBL = root.getChild("leg_bl");
		this.tail = root.getChild("tail");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();
		root.addChild("body", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-2.5f, -5.0f, -4.5f, 5.0f, 5.0f, 9.0f),
				ModelTransform.pivot(0.0f, 20.5f, 0.0f));
		ModelPartData head = root.addChild("head", ModelPartBuilder.create()
						.uv(28, 0).cuboid(-2.0f, -3.0f, -4.0f, 4.0f, 4.0f, 4.0f),
				ModelTransform.pivot(0.0f, 17.8f, -4.2f));
		head.addChild("ear_r", ModelPartBuilder.create()
						.uv(0, 20).cuboid(-0.5f, -5.0f, -1.0f, 1.0f, 5.0f, 2.0f),
				ModelTransform.pivot(-1.3f, -3.0f, -1.2f));
		head.addChild("ear_l", ModelPartBuilder.create()
						.uv(8, 20).cuboid(-0.5f, -5.0f, -1.0f, 1.0f, 5.0f, 2.0f),
				ModelTransform.pivot(1.3f, -3.0f, -1.2f));
		root.addChild("leg_fr", ModelPartBuilder.create()
						.uv(16, 20).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f),
				ModelTransform.pivot(-1.6f, 20.0f, -2.8f));
		root.addChild("leg_fl", ModelPartBuilder.create()
						.uv(16, 20).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f),
				ModelTransform.pivot(1.6f, 20.0f, -2.8f));
		root.addChild("leg_br", ModelPartBuilder.create()
						.uv(16, 20).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f),
				ModelTransform.pivot(-1.6f, 20.0f, 2.8f));
		root.addChild("leg_bl", ModelPartBuilder.create()
						.uv(16, 20).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f),
				ModelTransform.pivot(1.6f, 20.0f, 2.8f));
		root.addChild("tail", ModelPartBuilder.create()
						.uv(32, 20).cuboid(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 2.0f),
				ModelTransform.pivot(0.0f, 18.2f, 4.5f));
		return TexturedModelData.of(data, 64, 64);
	}

	@Override
	public void setAngles(DustHareEntity entity, float limbAngle, float limbDistance,
						  float animationProgress, float headYaw, float headPitch) {
		this.head.yaw = headYaw * ((float) Math.PI / 180F);
		this.head.pitch = headPitch * ((float) Math.PI / 180F);
		float swing = MathHelper.cos(limbAngle * 1.0f) * 1.2f * limbDistance;
		this.legFR.pitch = swing;
		this.legBL.pitch = swing;
		this.legFL.pitch = -swing;
		this.legBR.pitch = -swing;
		this.earR.pitch = -0.2f + MathHelper.sin(animationProgress * 0.1f) * 0.1f;
		this.earL.pitch = -0.2f + MathHelper.sin(animationProgress * 0.1f + 0.4f) * 0.1f;
		this.tail.pitch = 0.4f;
		this.body.pitch = entity.isOnGround() ? 0.05f : -0.2f;
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
					   float red, float green, float blue, float alpha) {
		root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}

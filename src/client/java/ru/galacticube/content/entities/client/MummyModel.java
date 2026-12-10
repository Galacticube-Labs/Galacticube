package ru.galacticube.content.entities.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.content.entities.MummyEntity;

/** Mars mummy — biped with bandage overlays and classic outstretched arms. */
public class MummyModel extends EntityModel<MummyEntity> {
	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public MummyModel(ModelPart root) {
		this.head = root.getChild("head");
		this.body = root.getChild("body");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData root = modelData.getRoot();

		root.addChild("head", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f)
						.uv(32, 0).cuboid(-4.5f, -8.5f, -4.5f, 9.0f, 9.0f, 9.0f, new Dilation(-0.05f)),
				ModelTransform.pivot(0.0f, 0.0f, 0.0f));

		root.addChild("body", ModelPartBuilder.create()
						.uv(16, 16).cuboid(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f)
						.uv(16, 32).cuboid(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, new Dilation(0.25f)),
				ModelTransform.pivot(0.0f, 0.0f, 0.0f));

		root.addChild("right_arm", ModelPartBuilder.create()
						.uv(40, 16).cuboid(-3.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f)
						.uv(40, 32).cuboid(-3.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, new Dilation(0.2f)),
				ModelTransform.pivot(-5.0f, 2.0f, 0.0f));

		root.addChild("left_arm", ModelPartBuilder.create()
						.uv(32, 48).cuboid(-1.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f)
						.uv(48, 48).cuboid(-1.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, new Dilation(0.2f)),
				ModelTransform.pivot(5.0f, 2.0f, 0.0f));

		root.addChild("right_leg", ModelPartBuilder.create()
						.uv(0, 16).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f)
						.uv(0, 32).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, new Dilation(0.2f)),
				ModelTransform.pivot(-1.9f, 12.0f, 0.0f));

		root.addChild("left_leg", ModelPartBuilder.create()
						.uv(16, 48).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f)
						.uv(0, 48).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, new Dilation(0.2f)),
				ModelTransform.pivot(1.9f, 12.0f, 0.0f));

		return TexturedModelData.of(modelData, 64, 64);
	}

	@Override
	public void setAngles(MummyEntity entity, float limbAngle, float limbDistance,
						  float animationProgress, float headYaw, float headPitch) {
		this.head.yaw = headYaw * ((float) Math.PI / 180F);
		this.head.pitch = headPitch * ((float) Math.PI / 180F);
		float baseArmPitch = -1.4f;
		this.rightArm.pitch = baseArmPitch + MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 0.3f * limbDistance;
		this.leftArm.pitch = baseArmPitch + MathHelper.cos(limbAngle * 0.6662f) * 0.3f * limbDistance;
		this.rightArm.yaw = 0.0f;
		this.leftArm.yaw = 0.0f;
		this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662f) * 0.6f * limbDistance;
		this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 0.6f * limbDistance;
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
					   float red, float green, float blue, float alpha) {
		head.render(matrices, vertices, light, overlay, red, green, blue, alpha);
		body.render(matrices, vertices, light, overlay, red, green, blue, alpha);
		rightArm.render(matrices, vertices, light, overlay, red, green, blue, alpha);
		leftArm.render(matrices, vertices, light, overlay, red, green, blue, alpha);
		rightLeg.render(matrices, vertices, light, overlay, red, green, blue, alpha);
		leftLeg.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}

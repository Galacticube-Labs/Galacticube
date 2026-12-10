package ru.galacticube.content.entities.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.content.entities.SandGolemEntity;

/** Mars sand golem — bulky frame with pauldrons and chest plate. */
public class SandGolemModel extends EntityModel<SandGolemEntity> {
	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart chestPlate;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public SandGolemModel(ModelPart root) {
		this.head = root.getChild("head");
		this.body = root.getChild("body");
		this.chestPlate = this.body.getChild("chest_plate");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData root = modelData.getRoot();

		root.addChild("head", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-5.0f, -8.0f, -5.0f, 10.0f, 8.0f, 10.0f)
						.uv(40, 48).cuboid(-2.0f, -11.0f, -3.0f, 4.0f, 3.0f, 6.0f),
				ModelTransform.pivot(0.0f, -4.0f, 0.0f));

		ModelPartData body = root.addChild("body", ModelPartBuilder.create()
						.uv(0, 18).cuboid(-7.0f, 0.0f, -4.0f, 14.0f, 16.0f, 8.0f),
				ModelTransform.pivot(0.0f, -4.0f, 0.0f));
		body.addChild("chest_plate", ModelPartBuilder.create()
						.uv(0, 18).cuboid(-6.0f, 2.0f, -5.0f, 12.0f, 8.0f, 2.0f),
				ModelTransform.NONE);

		ModelPartData rightArm = root.addChild("right_arm", ModelPartBuilder.create()
						.uv(44, 0).cuboid(-5.0f, -2.0f, -3.0f, 6.0f, 18.0f, 6.0f),
				ModelTransform.pivot(-10.0f, -2.0f, 0.0f));
		rightArm.addChild("pauldron", ModelPartBuilder.create()
						.uv(44, 0).cuboid(-6.5f, -4.0f, -4.0f, 8.0f, 4.0f, 8.0f),
				ModelTransform.NONE);

		ModelPartData leftArm = root.addChild("left_arm", ModelPartBuilder.create()
						.uv(44, 24).cuboid(-1.0f, -2.0f, -3.0f, 6.0f, 18.0f, 6.0f),
				ModelTransform.pivot(10.0f, -2.0f, 0.0f));
		leftArm.addChild("pauldron", ModelPartBuilder.create()
						.uv(44, 24).cuboid(-1.5f, -4.0f, -4.0f, 8.0f, 4.0f, 8.0f),
				ModelTransform.NONE);

		root.addChild("right_leg", ModelPartBuilder.create()
						.uv(0, 42).cuboid(-3.0f, 0.0f, -3.0f, 6.0f, 14.0f, 6.0f),
				ModelTransform.pivot(-4.0f, 12.0f, 0.0f));
		root.addChild("left_leg", ModelPartBuilder.create()
						.uv(24, 42).cuboid(-3.0f, 0.0f, -3.0f, 6.0f, 14.0f, 6.0f),
				ModelTransform.pivot(4.0f, 12.0f, 0.0f));

		return TexturedModelData.of(modelData, 64, 64);
	}

	@Override
	public void setAngles(SandGolemEntity entity, float limbAngle, float limbDistance,
						  float animationProgress, float headYaw, float headPitch) {
		this.head.yaw = headYaw * ((float) Math.PI / 180F);
		this.head.pitch = headPitch * ((float) Math.PI / 180F);
		this.rightArm.pitch = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 1.2f * limbDistance;
		this.leftArm.pitch = MathHelper.cos(limbAngle * 0.6662f) * 1.2f * limbDistance;
		this.rightArm.roll = 0.1f;
		this.leftArm.roll = -0.1f;
		this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662f) * 0.8f * limbDistance;
		this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 0.8f * limbDistance;
		this.chestPlate.pivotZ = MathHelper.sin(animationProgress * 0.12f) * 0.03f;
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

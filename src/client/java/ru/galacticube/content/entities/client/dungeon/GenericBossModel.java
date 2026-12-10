package ru.galacticube.content.entities.client.dungeon;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.math.MathHelper;

/**
 * Detailed dungeon boss — bulky humanoid with crest, pauldrons and chest core.
 * Texture size 64×64 (same UV regions as before + overlays reusing body/arm).
 */
public class GenericBossModel extends EntityModel<HostileEntity> {
	private final ModelPart head;
	private final ModelPart crest;
	private final ModelPart body;
	private final ModelPart chestPlate;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightPauldron;
	private final ModelPart leftPauldron;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public GenericBossModel(ModelPart root) {
		this.head = root.getChild("head");
		this.crest = this.head.getChild("crest");
		this.body = root.getChild("body");
		this.chestPlate = this.body.getChild("chest_plate");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightPauldron = this.rightArm.getChild("pauldron");
		this.leftPauldron = this.leftArm.getChild("pauldron");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData root = modelData.getRoot();

		ModelPartData head = root.addChild("head", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-5.0f, -10.0f, -5.0f, 10.0f, 10.0f, 10.0f),
				ModelTransform.pivot(0.0f, -6.0f, 0.0f));
		head.addChild("crest", ModelPartBuilder.create()
						.uv(40, 48).cuboid(-1.5f, -14.0f, -6.0f, 3.0f, 5.0f, 8.0f),
				ModelTransform.NONE);

		ModelPartData body = root.addChild("body", ModelPartBuilder.create()
						.uv(0, 20).cuboid(-8.0f, 0.0f, -5.0f, 16.0f, 18.0f, 10.0f),
				ModelTransform.pivot(0.0f, -6.0f, 0.0f));
		body.addChild("chest_plate", ModelPartBuilder.create()
						.uv(0, 20).cuboid(-7.0f, 2.0f, -6.0f, 14.0f, 10.0f, 2.0f),
				ModelTransform.NONE);

		ModelPartData rightArm = root.addChild("right_arm", ModelPartBuilder.create()
						.uv(44, 0).cuboid(-6.0f, -3.0f, -3.5f, 7.0f, 20.0f, 7.0f),
				ModelTransform.pivot(-11.0f, -3.0f, 0.0f));
		rightArm.addChild("pauldron", ModelPartBuilder.create()
						.uv(44, 0).cuboid(-7.5f, -5.0f, -4.5f, 9.0f, 5.0f, 9.0f),
				ModelTransform.NONE);

		ModelPartData leftArm = root.addChild("left_arm", ModelPartBuilder.create()
						.uv(44, 27).cuboid(-1.0f, -3.0f, -3.5f, 7.0f, 20.0f, 7.0f),
				ModelTransform.pivot(11.0f, -3.0f, 0.0f));
		leftArm.addChild("pauldron", ModelPartBuilder.create()
						.uv(44, 27).cuboid(-1.5f, -5.0f, -4.5f, 9.0f, 5.0f, 9.0f),
				ModelTransform.NONE);

		root.addChild("right_leg", ModelPartBuilder.create()
						.uv(0, 48).cuboid(-3.5f, 0.0f, -3.5f, 7.0f, 14.0f, 7.0f),
				ModelTransform.pivot(-4.5f, 12.0f, 0.0f));

		root.addChild("left_leg", ModelPartBuilder.create()
						.uv(28, 48).cuboid(-3.5f, 0.0f, -3.5f, 7.0f, 14.0f, 7.0f),
				ModelTransform.pivot(4.5f, 12.0f, 0.0f));

		return TexturedModelData.of(modelData, 64, 64);
	}

	@Override
	public void setAngles(HostileEntity entity, float limbAngle, float limbDistance,
						  float animationProgress, float headYaw, float headPitch) {
		this.head.yaw = headYaw * ((float) Math.PI / 180F);
		this.head.pitch = headPitch * ((float) Math.PI / 180F);
		this.crest.pitch = -0.15f;
		this.rightArm.pitch = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 1.0f * limbDistance;
		this.leftArm.pitch = MathHelper.cos(limbAngle * 0.6662f) * 1.0f * limbDistance;
		this.rightArm.roll = 0.12f;
		this.leftArm.roll = -0.12f;
		this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662f) * 0.6f * limbDistance;
		this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 0.6f * limbDistance;
		float pulse = MathHelper.sin(animationProgress * 0.15f) * 0.03f;
		this.chestPlate.pivotZ = pulse;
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

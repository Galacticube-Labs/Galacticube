package ru.galacticube.content.entities.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.content.entities.LunarBossEntity;

/**
 * Selene Guardian — lunar stone colossus on a full 128×128 atlas
 * (no UV overflow / empty faces).
 *
 * Atlas map (pixels):
 *  Head 10³     @ 0,0
 *  Body 16×18×10 @ 0,32
 *  RArm 7×20×7  @ 64,0
 *  LArm 7×20×7  @ 96,0
 *  RLeg 7×14×7  @ 64,48
 *  LLeg 7×14×7  @ 96,48
 *  Horns         @ 0,80
 *  Moon disk     @ 16,80
 *  Cape 14×20×1  @ 32,80
 *  Hood overlay  @ 0,96
 */
public class LunarBossModel extends EntityModel<LunarBossEntity> {
	private final ModelPart head;
	private final ModelPart leftHorn;
	private final ModelPart rightHorn;
	private final ModelPart hood;
	private final ModelPart body;
	private final ModelPart chestMoon;
	private final ModelPart cape;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public LunarBossModel(ModelPart root) {
		this.head = root.getChild("head");
		this.leftHorn = this.head.getChild("left_horn");
		this.rightHorn = this.head.getChild("right_horn");
		this.hood = this.head.getChild("hood");
		this.body = root.getChild("body");
		this.chestMoon = this.body.getChild("chest_moon");
		this.cape = this.body.getChild("cape");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData root = modelData.getRoot();

		ModelPartData head = root.addChild("head", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-5.0f, -10.0f, -5.0f, 10.0f, 10.0f, 10.0f),
				ModelTransform.pivot(0.0f, -6.0f, 0.0f));

		head.addChild("left_horn", ModelPartBuilder.create()
						.uv(0, 80).cuboid(-1.0f, -7.0f, -1.0f, 2.0f, 7.0f, 2.0f)
						.uv(0, 80).cuboid(-1.0f, -8.0f, -4.0f, 2.0f, 2.0f, 4.0f),
				ModelTransform.of(4.5f, -9.0f, 1.0f, 0.25f, 0.0f, 0.4f));
		head.addChild("right_horn", ModelPartBuilder.create()
						.uv(8, 80).cuboid(-1.0f, -7.0f, -1.0f, 2.0f, 7.0f, 2.0f)
						.uv(8, 80).cuboid(-1.0f, -8.0f, -4.0f, 2.0f, 2.0f, 4.0f),
				ModelTransform.of(-4.5f, -9.0f, 1.0f, 0.25f, 0.0f, -0.4f));

		head.addChild("hood", ModelPartBuilder.create()
						.uv(0, 96).cuboid(-6.0f, -11.0f, -3.0f, 12.0f, 8.0f, 9.0f, new Dilation(0.35f)),
				ModelTransform.NONE);

		ModelPartData body = root.addChild("body", ModelPartBuilder.create()
						.uv(0, 32).cuboid(-8.0f, 0.0f, -5.0f, 16.0f, 18.0f, 10.0f),
				ModelTransform.pivot(0.0f, -6.0f, 0.0f));

		body.addChild("chest_moon", ModelPartBuilder.create()
						.uv(52, 32).cuboid(-6.0f, 3.0f, -6.5f, 12.0f, 10.0f, 2.0f)
						.uv(16, 80).cuboid(-3.0f, 5.0f, -7.5f, 6.0f, 6.0f, 1.0f),
				ModelTransform.NONE);

		body.addChild("cape", ModelPartBuilder.create()
						.uv(32, 80).cuboid(-7.0f, 0.0f, 0.0f, 14.0f, 20.0f, 1.0f),
				ModelTransform.pivot(0.0f, 1.0f, 5.5f));

		ModelPartData rightArm = root.addChild("right_arm", ModelPartBuilder.create()
						.uv(64, 0).cuboid(-6.0f, -3.0f, -3.5f, 7.0f, 20.0f, 7.0f),
				ModelTransform.pivot(-11.0f, -3.0f, 0.0f));
		rightArm.addChild("pauldron", ModelPartBuilder.create()
						.uv(64, 0).cuboid(-7.5f, -5.5f, -4.5f, 9.0f, 5.0f, 9.0f),
				ModelTransform.NONE);

		ModelPartData leftArm = root.addChild("left_arm", ModelPartBuilder.create()
						.uv(96, 0).cuboid(-1.0f, -3.0f, -3.5f, 7.0f, 20.0f, 7.0f),
				ModelTransform.pivot(11.0f, -3.0f, 0.0f));
		leftArm.addChild("pauldron", ModelPartBuilder.create()
						.uv(96, 0).cuboid(-1.5f, -5.5f, -4.5f, 9.0f, 5.0f, 9.0f),
				ModelTransform.NONE);

		root.addChild("right_leg", ModelPartBuilder.create()
						.uv(64, 48).cuboid(-3.5f, 0.0f, -3.5f, 7.0f, 14.0f, 7.0f),
				ModelTransform.pivot(-4.5f, 12.0f, 0.0f));
		root.addChild("left_leg", ModelPartBuilder.create()
						.uv(96, 48).cuboid(-3.5f, 0.0f, -3.5f, 7.0f, 14.0f, 7.0f),
				ModelTransform.pivot(4.5f, 12.0f, 0.0f));

		return TexturedModelData.of(modelData, 128, 128);
	}

	@Override
	public void setAngles(LunarBossEntity entity, float limbAngle, float limbDistance,
						  float animationProgress, float headYaw, float headPitch) {
		this.head.yaw = headYaw * ((float) Math.PI / 180F);
		this.head.pitch = headPitch * ((float) Math.PI / 180F);

		float sway = MathHelper.sin(animationProgress * 0.06f) * 0.03f;
		this.leftHorn.roll = 0.4f + sway;
		this.rightHorn.roll = -0.4f - sway;
		this.hood.pitch = -0.05f;

		this.rightArm.pitch = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 1.05f * limbDistance;
		this.leftArm.pitch = MathHelper.cos(limbAngle * 0.6662f) * 1.05f * limbDistance;
		this.rightArm.roll = 0.14f;
		this.leftArm.roll = -0.14f;

		this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662f) * 0.7f * limbDistance;
		this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 0.7f * limbDistance;

		this.chestMoon.pivotZ = MathHelper.sin(animationProgress * 0.12f) * 0.04f;
		this.cape.pitch = 0.18f + MathHelper.sin(animationProgress * 0.09f) * 0.05f
				+ MathHelper.cos(limbAngle * 0.45f) * 0.06f * limbDistance;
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

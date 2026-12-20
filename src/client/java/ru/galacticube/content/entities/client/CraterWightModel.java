package ru.galacticube.content.entities.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.content.entities.CraterWightEntity;

/**
 * Heavy lunar regolith hunter — low, wide, cratered plates + pick-claws.
 * Texture 128×128 house atlas (see texture_drafts/mobs/_build_hostiles.py).
 */
public class CraterWightModel extends EntityModel<CraterWightEntity> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart clawRight;
	private final ModelPart clawLeft;
	private final ModelPart frontRight;
	private final ModelPart frontLeft;
	private final ModelPart hindRight;
	private final ModelPart hindLeft;

	public CraterWightModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.clawRight = root.getChild("claw_right");
		this.clawLeft = root.getChild("claw_left");
		this.frontRight = root.getChild("front_right");
		this.frontLeft = root.getChild("front_left");
		this.hindRight = root.getChild("hind_right");
		this.hindLeft = root.getChild("hind_left");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();

		// Chassis — wide + hunched (UV 0,0 / 0,26)
		ModelPartData body = root.addChild("body", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-8.0f, -7.0f, -8.0f, 16.0f, 8.0f, 18.0f)
						.uv(0, 26).cuboid(-7.0f, -10.0f, -6.0f, 14.0f, 4.0f, 14.0f),
				ModelTransform.pivot(0.0f, 14.0f, 0.0f));
		body.addChild("plate_r", ModelPartBuilder.create()
						.uv(68, 0).cuboid(-2.0f, -4.0f, -5.0f, 3.0f, 7.0f, 12.0f),
				ModelTransform.pivot(-8.0f, -2.0f, 0.0f));
		body.addChild("plate_l", ModelPartBuilder.create()
						.uv(98, 0).cuboid(-1.0f, -4.0f, -5.0f, 3.0f, 7.0f, 12.0f),
				ModelTransform.pivot(8.0f, -2.0f, 0.0f));
		body.addChild("crater_a", ModelPartBuilder.create()
						.uv(68, 20).cuboid(-3.0f, -2.0f, -3.0f, 6.0f, 2.0f, 6.0f),
				ModelTransform.pivot(-3.5f, -10.0f, -1.0f));
		body.addChild("crater_b", ModelPartBuilder.create()
						.uv(92, 20).cuboid(-2.5f, -1.5f, -2.5f, 5.0f, 2.0f, 5.0f),
				ModelTransform.pivot(3.5f, -10.0f, 3.0f));
		body.addChild("crater_c", ModelPartBuilder.create()
						.uv(112, 20).cuboid(-2.0f, -1.0f, -2.0f, 4.0f, 1.0f, 4.0f),
				ModelTransform.pivot(0.0f, -10.0f, -4.5f));
		body.addChild("rump", ModelPartBuilder.create()
						.uv(0, 44).cuboid(-6.0f, -5.0f, 0.0f, 12.0f, 6.0f, 5.0f),
				ModelTransform.pivot(0.0f, -1.0f, 9.0f));

		// Head sunk into shoulders
		ModelPartData head = root.addChild("head", ModelPartBuilder.create()
						.uv(0, 56).cuboid(-5.5f, -6.0f, -7.0f, 11.0f, 9.0f, 9.0f),
				ModelTransform.pivot(0.0f, 7.0f, -7.5f));
		head.addChild("brow", ModelPartBuilder.create()
						.uv(40, 56).cuboid(-5.0f, -6.5f, -7.6f, 10.0f, 3.0f, 2.0f),
				ModelTransform.NONE);
		head.addChild("visor", ModelPartBuilder.create()
						.uv(40, 61).cuboid(-4.0f, -3.2f, -7.9f, 8.0f, 3.0f, 1.0f),
				ModelTransform.NONE);
		head.addChild("cheek_r", ModelPartBuilder.create()
						.uv(40, 66).cuboid(-6.2f, -2.0f, -5.0f, 2.0f, 4.0f, 5.0f),
				ModelTransform.NONE);
		head.addChild("cheek_l", ModelPartBuilder.create()
						.uv(54, 66).cuboid(4.2f, -2.0f, -5.0f, 2.0f, 4.0f, 5.0f),
				ModelTransform.NONE);
		head.addChild("jaw", ModelPartBuilder.create()
						.uv(96, 56).cuboid(-4.0f, 2.0f, -6.5f, 8.0f, 2.0f, 6.0f),
				ModelTransform.NONE);

		// Pick-arms + multi-prong hooks
		ModelPartData clawR = root.addChild("claw_right", ModelPartBuilder.create()
						.uv(34, 44).cuboid(-2.5f, -1.5f, -2.5f, 4.0f, 9.0f, 4.0f),
				ModelTransform.pivot(-8.5f, 10.0f, -5.5f));
		clawR.addChild("hook_r1", ModelPartBuilder.create()
						.uv(50, 44).cuboid(-1.0f, -1.0f, -7.0f, 2.0f, 2.0f, 8.0f),
				ModelTransform.of(-1.2f, 7.5f, -1.0f, 0.55f, 0.15f, 0.0f));
		clawR.addChild("hook_r2", ModelPartBuilder.create()
						.uv(50, 54).cuboid(-0.5f, -0.5f, -6.0f, 1.0f, 1.0f, 7.0f),
				ModelTransform.of(0.6f, 8.0f, -1.0f, 0.75f, -0.1f, 0.0f));
		clawR.addChild("hook_r3", ModelPartBuilder.create()
						.uv(66, 54).cuboid(-0.5f, -0.5f, -5.0f, 1.0f, 1.0f, 6.0f),
				ModelTransform.of(-0.3f, 8.5f, 0.5f, 0.35f, 0.35f, 0.0f));

		ModelPartData clawL = root.addChild("claw_left", ModelPartBuilder.create()
						.uv(70, 44).cuboid(-1.5f, -1.5f, -2.5f, 4.0f, 9.0f, 4.0f),
				ModelTransform.pivot(8.5f, 10.0f, -5.5f));
		clawL.addChild("hook_l1", ModelPartBuilder.create()
						.uv(50, 44).cuboid(-1.0f, -1.0f, -7.0f, 2.0f, 2.0f, 8.0f),
				ModelTransform.of(1.2f, 7.5f, -1.0f, 0.55f, -0.15f, 0.0f));
		clawL.addChild("hook_l2", ModelPartBuilder.create()
						.uv(50, 54).cuboid(-0.5f, -0.5f, -6.0f, 1.0f, 1.0f, 7.0f),
				ModelTransform.of(-0.6f, 8.0f, -1.0f, 0.75f, 0.1f, 0.0f));
		clawL.addChild("hook_l3", ModelPartBuilder.create()
						.uv(66, 54).cuboid(-0.5f, -0.5f, -5.0f, 1.0f, 1.0f, 6.0f),
				ModelTransform.of(0.3f, 8.5f, 0.5f, 0.35f, -0.35f, 0.0f));

		// Pillar legs + foot pads
		root.addChild("front_right", ModelPartBuilder.create()
						.uv(0, 76).cuboid(-3.0f, 0.0f, -3.0f, 6.0f, 10.0f, 6.0f)
						.uv(24, 76).cuboid(-3.5f, 8.0f, -4.0f, 7.0f, 2.0f, 7.0f),
				ModelTransform.pivot(-5.5f, 14.0f, -4.5f));
		root.addChild("front_left", ModelPartBuilder.create()
						.uv(52, 76).cuboid(-3.0f, 0.0f, -3.0f, 6.0f, 10.0f, 6.0f)
						.uv(76, 76).cuboid(-3.5f, 8.0f, -4.0f, 7.0f, 2.0f, 7.0f),
				ModelTransform.pivot(5.5f, 14.0f, -4.5f));
		root.addChild("hind_right", ModelPartBuilder.create()
						.uv(0, 100).cuboid(-3.0f, 0.0f, -3.0f, 6.0f, 10.0f, 6.0f)
						.uv(24, 100).cuboid(-3.5f, 8.0f, -3.5f, 7.0f, 2.0f, 7.0f),
				ModelTransform.pivot(-6.0f, 14.0f, 6.5f));
		root.addChild("hind_left", ModelPartBuilder.create()
						.uv(52, 100).cuboid(-3.0f, 0.0f, -3.0f, 6.0f, 10.0f, 6.0f)
						.uv(76, 100).cuboid(-3.5f, 8.0f, -3.5f, 7.0f, 2.0f, 7.0f),
				ModelTransform.pivot(6.0f, 14.0f, 6.5f));

		return TexturedModelData.of(data, 128, 128);
	}

	@Override
	public void setAngles(CraterWightEntity entity, float limbAngle, float limbDistance,
			float animationProgress, float headYaw, float headPitch) {
		this.head.yaw = headYaw * ((float) Math.PI / 180F);
		this.head.pitch = headPitch * ((float) Math.PI / 180F) * 0.45f;

		float fr = MathHelper.cos(limbAngle * 0.6662f) * 1.2f * limbDistance;
		float fl = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 1.2f * limbDistance;
		this.frontRight.pitch = fr;
		this.hindLeft.pitch = fr * 0.92f;
		this.frontLeft.pitch = fl;
		this.hindRight.pitch = fl * 0.92f;

		boolean hunting = entity.getTarget() != null;
		float clawBase = hunting ? -0.85f : -0.55f;
		this.clawRight.pitch = clawBase + MathHelper.sin(animationProgress * 0.25f) * 0.1f;
		this.clawLeft.pitch = clawBase - MathHelper.sin(animationProgress * 0.25f) * 0.1f;
		this.clawRight.roll = 0.18f;
		this.clawLeft.roll = -0.18f;
		this.body.pitch = -0.12f;
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
			float red, float green, float blue, float alpha) {
		root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}

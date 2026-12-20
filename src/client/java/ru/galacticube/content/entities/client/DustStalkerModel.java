package ru.galacticube.content.entities.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.content.entities.DustStalkerEntity;

/** Mars dust predator. Texture 128×128. */
public class DustStalkerModel extends EntityModel<DustStalkerEntity> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart frontRight;
	private final ModelPart frontLeft;
	private final ModelPart hindRight;
	private final ModelPart hindLeft;
	private final ModelPart plume;
	private final ModelPart crest;

	public DustStalkerModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.frontRight = root.getChild("front_right");
		this.frontLeft = root.getChild("front_left");
		this.hindRight = root.getChild("hind_right");
		this.hindLeft = root.getChild("hind_left");
		this.plume = root.getChild("plume");
		this.crest = this.head.getChild("crest");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();

		ModelPartData body = root.addChild("body", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-5.0f, -5.0f, -8.0f, 10.0f, 7.0f, 16.0f),
				ModelTransform.pivot(0.0f, 15.0f, 0.0f));
		body.addChild("ridge", ModelPartBuilder.create()
						.uv(0, 40).cuboid(-3.5f, -7.2f, -6.0f, 7.0f, 3.0f, 12.0f),
				ModelTransform.NONE);
		body.addChild("sack_r", ModelPartBuilder.create()
						.uv(52, 40).cuboid(-6.8f, -3.0f, -2.0f, 2.0f, 4.0f, 7.0f),
				ModelTransform.NONE);
		body.addChild("sack_l", ModelPartBuilder.create()
						.uv(72, 40).cuboid(4.8f, -3.0f, -2.0f, 2.0f, 4.0f, 7.0f),
				ModelTransform.NONE);

		ModelPartData head = root.addChild("head", ModelPartBuilder.create()
						.uv(0, 64).cuboid(-4.0f, -4.0f, -9.0f, 8.0f, 6.0f, 9.0f),
				ModelTransform.pivot(0.0f, 13.0f, -7.0f));
		head.addChild("snout", ModelPartBuilder.create()
						.uv(40, 64).cuboid(-2.5f, -1.5f, -13.0f, 5.0f, 3.0f, 4.0f),
				ModelTransform.NONE);
		head.addChild("jaw", ModelPartBuilder.create()
						.uv(64, 64).cuboid(-2.5f, 0.0f, -8.0f, 5.0f, 2.0f, 8.0f)
						.uv(96, 64).cuboid(-2.0f, -1.2f, -7.6f, 1.0f, 2.0f, 1.0f)
						.uv(100, 64).cuboid(1.0f, -1.2f, -7.6f, 1.0f, 2.0f, 1.0f)
						.uv(104, 64).cuboid(-0.5f, -1.4f, -7.9f, 1.0f, 2.0f, 1.0f),
				ModelTransform.pivot(0.0f, 2.0f, -1.0f));
		head.addChild("crest", ModelPartBuilder.create()
						.uv(0, 96).cuboid(-1.0f, -7.5f, -6.0f, 2.0f, 4.0f, 9.0f)
						.uv(24, 96).cuboid(-0.5f, -9.0f, -4.0f, 1.0f, 2.0f, 2.0f)
						.uv(28, 96).cuboid(-0.5f, -8.5f, -1.0f, 1.0f, 2.0f, 2.0f),
				ModelTransform.NONE);

		root.addChild("front_right", ModelPartBuilder.create()
						.uv(64, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 9.0f, 4.0f)
						.uv(80, 0).cuboid(-2.5f, 7.0f, -3.2f, 5.0f, 2.0f, 5.0f),
				ModelTransform.pivot(-4.0f, 15.0f, -5.0f));
		root.addChild("front_left", ModelPartBuilder.create()
						.uv(96, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 9.0f, 4.0f)
						.uv(112, 0).cuboid(-2.5f, 7.0f, -3.2f, 5.0f, 2.0f, 5.0f),
				ModelTransform.pivot(4.0f, 15.0f, -5.0f));
		root.addChild("hind_right", ModelPartBuilder.create()
						.uv(64, 24).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 9.0f, 4.0f)
						.uv(80, 24).cuboid(-2.5f, 7.0f, -2.5f, 5.0f, 2.0f, 5.0f),
				ModelTransform.pivot(-4.0f, 15.0f, 5.5f));
		root.addChild("hind_left", ModelPartBuilder.create()
						.uv(96, 24).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 9.0f, 4.0f)
						.uv(112, 24).cuboid(-2.5f, 7.0f, -2.5f, 5.0f, 2.0f, 5.0f),
				ModelTransform.pivot(4.0f, 15.0f, 5.5f));

		root.addChild("plume", ModelPartBuilder.create()
						.uv(40, 96).cuboid(-3.5f, -3.5f, 0.0f, 7.0f, 7.0f, 9.0f)
						.uv(80, 96).cuboid(-2.5f, -1.5f, 8.0f, 5.0f, 5.0f, 6.0f),
				ModelTransform.pivot(0.0f, 13.0f, 8.0f));

		return TexturedModelData.of(data, 128, 128);
	}

	@Override
	public void setAngles(DustStalkerEntity entity, float limbAngle, float limbDistance,
						  float animationProgress, float headYaw, float headPitch) {
		this.head.yaw = headYaw * ((float) Math.PI / 180F);
		this.head.pitch = headPitch * ((float) Math.PI / 180F) * 0.65f;
		boolean hunting = entity.getTarget() != null;
		this.jaw.pitch = 0.28f + MathHelper.sin(animationProgress * 0.35f) * 0.12f + (hunting ? 0.22f : 0.0f);
		this.crest.pitch = -0.28f + MathHelper.sin(animationProgress * 0.18f) * 0.06f;
		float fr = MathHelper.cos(limbAngle * 0.6662f) * 1.25f * limbDistance;
		float fl = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 1.25f * limbDistance;
		this.frontRight.pitch = fr;
		this.hindLeft.pitch = fr * 0.95f;
		this.frontLeft.pitch = fl;
		this.hindRight.pitch = fl * 0.95f;
		this.body.pitch = -0.1f;
		this.plume.pitch = 0.38f + MathHelper.sin(animationProgress * 0.22f) * 0.1f;
		this.plume.yaw = MathHelper.sin(animationProgress * 0.15f) * 0.1f;
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
					   float red, float green, float blue, float alpha) {
		root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}

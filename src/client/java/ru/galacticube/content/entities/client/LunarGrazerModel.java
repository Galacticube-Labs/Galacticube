package ru.galacticube.content.entities.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.content.entities.LunarGrazerEntity;

/** Moon — tall thin crystal strider. Texture 128×128. */
public class LunarGrazerModel extends EntityModel<LunarGrazerEntity> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart neck;
	private final ModelPart head;
	private final ModelPart antlerR;
	private final ModelPart antlerL;
	private final ModelPart legFR;
	private final ModelPart legFL;
	private final ModelPart legBR;
	private final ModelPart legBL;

	public LunarGrazerModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.neck = root.getChild("neck");
		this.head = this.neck.getChild("head");
		this.antlerR = this.head.getChild("antler_r");
		this.antlerL = this.head.getChild("antler_l");
		this.legFR = root.getChild("leg_fr");
		this.legFL = root.getChild("leg_fl");
		this.legBR = root.getChild("leg_br");
		this.legBL = root.getChild("leg_bl");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();
		ModelPartData body = root.addChild("body", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-3.5f, -7.0f, -6.0f, 7.0f, 6.0f, 12.0f),
				ModelTransform.pivot(0.0f, 8.0f, 0.0f));
		body.addChild("crystal_r", ModelPartBuilder.create()
						.uv(0, 36).cuboid(-5.2f, -5.5f, -1.5f, 2.0f, 3.0f, 3.0f),
				ModelTransform.NONE);
		body.addChild("crystal_l", ModelPartBuilder.create()
						.uv(12, 36).cuboid(3.2f, -5.5f, -1.5f, 2.0f, 3.0f, 3.0f),
				ModelTransform.NONE);
		ModelPartData neck = root.addChild("neck", ModelPartBuilder.create()
						.uv(40, 0).cuboid(-1.5f, -10.0f, -1.5f, 3.0f, 10.0f, 3.0f),
				ModelTransform.pivot(0.0f, 2.0f, -5.0f));
		ModelPartData head = neck.addChild("head", ModelPartBuilder.create()
						.uv(54, 0).cuboid(-2.5f, -4.0f, -5.5f, 5.0f, 4.0f, 6.0f)
						.uv(54, 12).cuboid(-1.5f, -2.0f, -8.0f, 3.0f, 2.0f, 3.0f),
				ModelTransform.pivot(0.0f, -10.0f, -0.5f));
		head.addChild("antler_r", ModelPartBuilder.create()
						.uv(78, 0).cuboid(-0.5f, -8.0f, -0.5f, 1.0f, 8.0f, 1.0f)
						.uv(84, 0).cuboid(-2.5f, -6.5f, -0.5f, 2.0f, 1.0f, 1.0f)
						.uv(84, 4).cuboid(-0.5f, -8.0f, -2.5f, 1.0f, 1.0f, 2.0f),
				ModelTransform.pivot(-1.8f, -4.0f, -1.5f));
		head.addChild("antler_l", ModelPartBuilder.create()
						.uv(90, 0).cuboid(-0.5f, -8.0f, -0.5f, 1.0f, 8.0f, 1.0f)
						.uv(96, 0).cuboid(0.5f, -6.5f, -0.5f, 2.0f, 1.0f, 1.0f)
						.uv(96, 4).cuboid(-0.5f, -8.0f, -2.5f, 1.0f, 1.0f, 2.0f),
				ModelTransform.pivot(1.8f, -4.0f, -1.5f));
		root.addChild("leg_fr", ModelPartBuilder.create()
						.uv(40, 20).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 16.0f, 2.0f),
				ModelTransform.pivot(-2.4f, 8.0f, -4.0f));
		root.addChild("leg_fl", ModelPartBuilder.create()
						.uv(50, 20).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 16.0f, 2.0f),
				ModelTransform.pivot(2.4f, 8.0f, -4.0f));
		root.addChild("leg_br", ModelPartBuilder.create()
						.uv(60, 20).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 16.0f, 2.0f),
				ModelTransform.pivot(-2.4f, 8.0f, 4.0f));
		root.addChild("leg_bl", ModelPartBuilder.create()
						.uv(70, 20).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 16.0f, 2.0f),
				ModelTransform.pivot(2.4f, 8.0f, 4.0f));
		return TexturedModelData.of(data, 128, 128);
	}

	@Override
	public void setAngles(LunarGrazerEntity entity, float limbAngle, float limbDistance,
						  float animationProgress, float headYaw, float headPitch) {
		this.neck.yaw = headYaw * ((float) Math.PI / 180F) * 0.45f;
		this.head.yaw = headYaw * ((float) Math.PI / 180F) * 0.4f;
		this.head.pitch = headPitch * ((float) Math.PI / 180F) * 0.45f;
		float swing = MathHelper.cos(limbAngle * 0.45f) * 0.7f * limbDistance;
		this.legFR.pitch = swing;
		this.legBL.pitch = swing;
		this.legFL.pitch = -swing;
		this.legBR.pitch = -swing;
		this.neck.pitch = 0.18f + MathHelper.sin(animationProgress * 0.08f) * 0.04f;
		this.antlerR.roll = -0.18f + MathHelper.sin(animationProgress * 0.1f) * 0.04f;
		this.antlerL.roll = 0.18f - MathHelper.sin(animationProgress * 0.1f) * 0.04f;
		this.body.pitch = MathHelper.sin(limbAngle * 0.45f) * 0.03f * limbDistance;
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
					   float red, float green, float blue, float alpha) {
		root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}

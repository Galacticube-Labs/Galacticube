package ru.galacticube.content.rocket.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.rocket.entity.LandingModuleEntity;

/**
 * Detailed Galacticube lander. UV atlas: textures/entity/rocket/landing_module.png (128²).
 * Rider sits on cabin floor (~y=0.5 block).
 */
public class LandingModuleModel extends EntityModel<LandingModuleEntity> {
	public static final EntityModelLayer LAYER = new EntityModelLayer(GalacticubeMod.id("landing_module"), "main");

	private final ModelPart root;

	public LandingModuleModel(ModelPart root) {
		this.root = root.getChild("root");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create(), ModelTransform.NONE);

		// Heat shield — uv(0,0) ceramic tiles
		root.addChild("shield", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-13.0f, 0.0f, -13.0f, 26.0f, 2.5f, 26.0f, new Dilation(0.0f)),
				ModelTransform.NONE);
		root.addChild("shield_rim", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-14.0f, 1.5f, -14.0f, 28.0f, 1.0f, 28.0f, new Dilation(0.0f)),
				ModelTransform.NONE);

		// Lower hull — uv(56,0) white metal
		root.addChild("hull_low", ModelPartBuilder.create()
						.uv(56, 0).cuboid(-10.0f, 2.5f, -10.0f, 20.0f, 5.0f, 20.0f, new Dilation(0.0f)),
				ModelTransform.NONE);

		// Cabin shell — uv(56,14) + hazard uv(24,52)
		root.addChild("cabin", ModelPartBuilder.create()
						.uv(56, 0).cuboid(-9.0f, 7.5f, -9.0f, 18.0f, 26.0f, 18.0f, new Dilation(0.0f)),
				ModelTransform.NONE);
		root.addChild("cabin_band", ModelPartBuilder.create()
						.uv(24, 52).cuboid(-9.2f, 18.0f, -9.2f, 18.4f, 4.0f, 18.4f, new Dilation(0.0f)),
				ModelTransform.NONE);

		// Floor — uv(72,28)
		root.addChild("floor", ModelPartBuilder.create()
						.uv(72, 28).cuboid(-8.0f, 7.5f, -8.0f, 16.0f, 1.2f, 16.0f, new Dilation(0.0f)),
				ModelTransform.NONE);

		// Seat bench inside
		root.addChild("seat", ModelPartBuilder.create()
						.uv(72, 28).cuboid(-4.0f, 8.7f, -3.0f, 8.0f, 2.0f, 6.0f, new Dilation(0.0f))
						.uv(72, 28).cuboid(-4.0f, 10.7f, 1.0f, 8.0f, 5.0f, 2.0f, new Dilation(0.0f)),
				ModelTransform.NONE);

		// Windows — uv(0,28)
		root.addChild("window_n", ModelPartBuilder.create()
						.uv(0, 28).cuboid(-5.0f, 14.0f, -9.35f, 10.0f, 8.0f, 1.0f, new Dilation(0.0f)),
				ModelTransform.NONE);
		root.addChild("window_s", ModelPartBuilder.create()
						.uv(0, 28).cuboid(-5.0f, 14.0f, 8.35f, 10.0f, 8.0f, 1.0f, new Dilation(0.0f)),
				ModelTransform.NONE);
		root.addChild("window_e", ModelPartBuilder.create()
						.uv(0, 28).cuboid(8.35f, 14.0f, -5.0f, 1.0f, 8.0f, 10.0f, new Dilation(0.0f)),
				ModelTransform.NONE);
		root.addChild("window_w", ModelPartBuilder.create()
						.uv(0, 28).cuboid(-9.35f, 14.0f, -5.0f, 1.0f, 8.0f, 10.0f, new Dilation(0.0f)),
				ModelTransform.NONE);
		// Upper portholes
		root.addChild("port_n", ModelPartBuilder.create()
						.uv(40, 90).cuboid(-3.0f, 26.0f, -9.3f, 6.0f, 4.0f, 1.0f, new Dilation(0.0f)),
				ModelTransform.NONE);

		// Hatch — uv(112,28)
		root.addChild("hatch", ModelPartBuilder.create()
						.uv(112, 28).cuboid(-4.5f, 10.0f, -9.55f, 9.0f, 10.0f, 1.2f, new Dilation(0.0f)),
				ModelTransform.NONE);

		// Nose stack — uv(72,52) + teal tip uv(72,68)
		root.addChild("nose", ModelPartBuilder.create()
						.uv(72, 52).cuboid(-6.5f, 33.5f, -6.5f, 13.0f, 5.0f, 13.0f, new Dilation(0.0f))
						.uv(72, 68).cuboid(-4.0f, 38.5f, -4.0f, 8.0f, 5.0f, 8.0f, new Dilation(0.0f))
						.uv(40, 28).cuboid(-2.0f, 43.5f, -2.0f, 4.0f, 4.0f, 4.0f, new Dilation(0.0f)),
				ModelTransform.NONE);

		// Antenna / beacon
		root.addChild("antenna", ModelPartBuilder.create()
						.uv(112, 84).cuboid(-0.6f, 47.5f, -0.6f, 1.2f, 6.0f, 1.2f, new Dilation(0.0f))
						.uv(40, 28).cuboid(-1.5f, 53.0f, -1.5f, 3.0f, 2.0f, 3.0f, new Dilation(0.0f)),
				ModelTransform.NONE);

		// Reaction thrusters — uv(0,52)
		addThruster(root, "thr_fl", -8.0f, 5.0f, -10.5f);
		addThruster(root, "thr_fr", 8.0f, 5.0f, -10.5f);
		addThruster(root, "thr_bl", -8.0f, 5.0f, 10.5f);
		addThruster(root, "thr_br", 8.0f, 5.0f, 10.5f);

		// Legs with joints + pads
		addLeg(root, "leg_fl", -11.5f, -11.5f, 0.38f, -0.38f);
		addLeg(root, "leg_fr", 11.5f, -11.5f, 0.38f, 0.38f);
		addLeg(root, "leg_bl", -11.5f, 11.5f, -0.38f, -0.38f);
		addLeg(root, "leg_br", 11.5f, 11.5f, -0.38f, 0.38f);

		return TexturedModelData.of(data, 128, 128);
	}

	private static void addThruster(ModelPartData root, String name, float x, float y, float z) {
		root.addChild(name, ModelPartBuilder.create()
						.uv(0, 52).cuboid(-2.0f, -2.0f, -2.5f, 4.0f, 4.0f, 5.0f, new Dilation(0.0f))
						.uv(0, 74).cuboid(-1.5f, -1.5f, -3.5f, 3.0f, 3.0f, 1.5f, new Dilation(0.0f)),
				ModelTransform.pivot(x, y, z));
	}

	private static void addLeg(ModelPartData root, String name, float x, float z, float pitch, float roll) {
		ModelPartData leg = root.addChild(name, ModelPartBuilder.create(),
				ModelTransform.of(x, 2.0f, z, pitch, 0.0f, roll));
		// strut
		leg.addChild("strut", ModelPartBuilder.create()
						.uv(0, 84).cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 12.0f, 3.0f, new Dilation(0.0f)),
				ModelTransform.NONE);
		// knee joint
		leg.addChild("joint", ModelPartBuilder.create()
						.uv(16, 84).cuboid(-2.2f, 5.0f, -2.2f, 4.4f, 3.0f, 4.4f, new Dilation(0.0f)),
				ModelTransform.NONE);
		// foot pad
		leg.addChild("pad", ModelPartBuilder.create()
						.uv(0, 118).cuboid(-4.0f, 12.0f, -4.0f, 8.0f, 2.0f, 8.0f, new Dilation(0.0f)),
				ModelTransform.NONE);
	}

	@Override
	public void setAngles(LandingModuleEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
		root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}

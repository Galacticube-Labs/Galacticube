package ru.galacticube.content.rocket.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.rocket.entity.ParachuteEntity;

/**
 * Canopy sits well above the rider's head; harness at y=0 = entity origin / hang point.
 * Atlas: textures/entity/rocket/parachute.png (128²)
 * Units: 16 = 1 block. Canopy underside ~2.2 blocks up (above ~1.8 player).
 */
public class ParachuteModel extends EntityModel<ParachuteEntity> {
	public static final EntityModelLayer LAYER = new EntityModelLayer(GalacticubeMod.id("parachute"), "main");

	private final ModelPart root;

	public ParachuteModel(ModelPart root) {
		this.root = root.getChild("root");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create(), ModelTransform.NONE);

		// --- Dome high above rider (underside ~ y=35 → 2.2 blocks) ---
		root.addChild("apex", ModelPartBuilder.create()
						.uv(24, 0).cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 1.0f, 4.0f, new Dilation(0.0f)),
				ModelTransform.pivot(0.0f, 44.0f, 0.0f));

		root.addChild("dome_top", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-6.0f, 0.0f, -6.0f, 12.0f, 2.0f, 12.0f, new Dilation(0.0f)),
				ModelTransform.pivot(0.0f, 42.0f, 0.0f));

		root.addChild("dome_mid", ModelPartBuilder.create()
						.uv(0, 8).cuboid(-9.0f, 0.0f, -9.0f, 18.0f, 2.0f, 18.0f, new Dilation(0.0f)),
				ModelTransform.pivot(0.0f, 40.0f, 0.0f));

		root.addChild("dome_wide", ModelPartBuilder.create()
						.uv(0, 0).cuboid(-11.0f, 0.0f, -11.0f, 22.0f, 2.0f, 22.0f, new Dilation(0.0f)),
				ModelTransform.pivot(0.0f, 38.0f, 0.0f));

		root.addChild("rim", ModelPartBuilder.create()
						.uv(0, 16).cuboid(-12.0f, 0.0f, -12.0f, 24.0f, 3.0f, 24.0f, new Dilation(0.0f)),
				ModelTransform.pivot(0.0f, 35.5f, 0.0f));

		root.addChild("underside", ModelPartBuilder.create()
						.uv(0, 40).cuboid(-10.0f, 0.0f, -10.0f, 20.0f, 1.0f, 20.0f, new Dilation(0.0f)),
				ModelTransform.pivot(0.0f, 35.0f, 0.0f));

		// --- Long suspension lines: harness (~y=3) → canopy (~y=35) ---
		addCord(root, "c0", -8.0f, -8.0f);
		addCord(root, "c1", 8.0f, -8.0f);
		addCord(root, "c2", -8.0f, 8.0f);
		addCord(root, "c3", 8.0f, 8.0f);
		addCord(root, "c4", 0.0f, -10.0f);
		addCord(root, "c5", 0.0f, 10.0f);
		addCord(root, "c6", -10.0f, 0.0f);
		addCord(root, "c7", 10.0f, 0.0f);

		root.addChild("riser", ModelPartBuilder.create()
						.uv(80, 0).cuboid(-1.5f, 0.0f, -1.5f, 3.0f, 2.0f, 3.0f, new Dilation(0.0f)),
				ModelTransform.pivot(0.0f, 2.5f, 0.0f));

		// Harness at entity origin — rider hangs here, canopy above
		root.addChild("harness", ModelPartBuilder.create()
						.uv(80, 0).cuboid(-3.0f, 0.0f, -2.5f, 6.0f, 3.0f, 5.0f, new Dilation(0.0f))
						.uv(112, 0).cuboid(-1.5f, -1.5f, -1.5f, 3.0f, 1.5f, 3.0f, new Dilation(0.0f)),
				ModelTransform.NONE);

		return TexturedModelData.of(data, 128, 128);
	}

	private static void addCord(ModelPartData root, String name, float x, float z) {
		root.addChild(name, ModelPartBuilder.create()
						.uv(64, 0).cuboid(-0.3f, 0.0f, -0.3f, 0.6f, 32.0f, 0.6f, new Dilation(0.0f)),
				ModelTransform.pivot(x, 3.0f, z));
	}

	@Override
	public void setAngles(ParachuteEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
		root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}

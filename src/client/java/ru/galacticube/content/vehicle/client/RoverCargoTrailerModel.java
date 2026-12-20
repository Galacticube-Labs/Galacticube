package ru.galacticube.content.vehicle.client;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.vehicle.RoverCargoTrailerEntity;

/**
 * Cargo flatbed trailer matching {@link PlanetaryRoverModel} (same 256² atlas UVs).
 * Y-down living coords; hitch tongue toward -Z (front).
 */
public class RoverCargoTrailerModel extends EntityModel<RoverCargoTrailerEntity> {
	public static final EntityModelLayer LAYER = new EntityModelLayer(GalacticubeMod.id("rover_cargo_trailer"), "main");

	private final ModelPart root;
	private final ModelPart wLSpin;
	private final ModelPart wRSpin;

	public RoverCargoTrailerModel(ModelPart root) {
		this.root = root.getChild("root");
		this.wLSpin = this.root.getChild("w_l_spin");
		this.wRSpin = this.root.getChild("w_r_spin");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create(), ModelTransform.NONE);

		// Flatbed deck + chassis (reuse rover metal / deck UVs)
		root.addChild("chassis", ModelPartBuilder.create().uv(56, 40)
				.cuboid(-11.0f, 18.0f, -10.0f, 22.0f, 2.0f, 28.0f, new Dilation(0.0f)), ModelTransform.NONE);
		root.addChild("deck", ModelPartBuilder.create().uv(0, 86)
				.cuboid(-12.0f, 16.5f, -9.0f, 24.0f, 2.0f, 26.0f, new Dilation(0.0f)), ModelTransform.NONE);
		root.addChild("skirt_l", ModelPartBuilder.create().uv(101, 86)
				.cuboid(-14.0f, 15.0f, -6.0f, 3.0f, 4.0f, 20.0f, new Dilation(0.0f)), ModelTransform.NONE);
		root.addChild("skirt_r", ModelPartBuilder.create().uv(101, 86)
				.cuboid(11.0f, 15.0f, -6.0f, 3.0f, 4.0f, 20.0f, new Dilation(0.0f)), ModelTransform.NONE);

		// Hitch tongue toward rover (-Z)
		root.addChild("tongue", ModelPartBuilder.create().uv(112, 0)
				.cuboid(-2.0f, 17.5f, -22.0f, 4.0f, 2.0f, 14.0f, new Dilation(0.0f)), ModelTransform.NONE);
		root.addChild("hitch_ring", ModelPartBuilder.create().uv(33, 40)
				.cuboid(-2.5f, 16.5f, -24.0f, 5.0f, 3.0f, 3.0f, new Dilation(0.0f)), ModelTransform.NONE);
		root.addChild("axle", ModelPartBuilder.create().uv(112, 0)
				.cuboid(-16.0f, 17.0f, 2.0f, 32.0f, 2.0f, 3.0f, new Dilation(0.0f)), ModelTransform.NONE);

		// Cargo crate stack (metal tanks / rear deck UVs — not chest)
		root.addChild("crate_base", ModelPartBuilder.create().uv(0, 156)
				.cuboid(-10.0f, 10.0f, -4.0f, 20.0f, 7.0f, 18.0f, new Dilation(0.0f)), ModelTransform.NONE);
		root.addChild("crate_lid", ModelPartBuilder.create().uv(79, 156)
				.cuboid(-9.0f, 7.5f, -3.0f, 18.0f, 3.0f, 16.0f, new Dilation(0.0f)), ModelTransform.NONE);
		root.addChild("crate_band", ModelPartBuilder.create().uv(188, 156)
				.cuboid(-10.5f, 12.5f, -4.5f, 21.0f, 2.0f, 3.0f, new Dilation(0.0f)), ModelTransform.NONE);
		root.addChild("tank_l", ModelPartBuilder.create().uv(122, 156)
				.cuboid(-11.5f, 8.5f, 10.0f, 5.0f, 5.0f, 8.0f, new Dilation(0.0f)), ModelTransform.NONE);
		root.addChild("tank_r", ModelPartBuilder.create().uv(155, 156)
				.cuboid(6.5f, 8.5f, 10.0f, 5.0f, 5.0f, 8.0f, new Dilation(0.0f)), ModelTransform.NONE);

		// Side rails / cage posts
		root.addChild("rail_l", ModelPartBuilder.create().uv(9, 0)
				.cuboid(-1.0f, -1.0f, -8.0f, 2.0f, 2.0f, 16.0f, new Dilation(0.0f)),
				ModelTransform.pivot(-12.0f, 9.0f, 4.0f));
		root.addChild("rail_r", ModelPartBuilder.create().uv(9, 0)
				.cuboid(-1.0f, -1.0f, -8.0f, 2.0f, 2.0f, 16.0f, new Dilation(0.0f)),
				ModelTransform.pivot(12.0f, 9.0f, 4.0f));
		root.addChild("post_fl", ModelPartBuilder.create().uv(0, 0)
				.cuboid(-1.0f, -8.0f, -1.0f, 2.0f, 8.0f, 2.0f, new Dilation(0.0f)),
				ModelTransform.pivot(-12.0f, 16.5f, -4.0f));
		root.addChild("post_fr", ModelPartBuilder.create().uv(0, 0)
				.cuboid(-1.0f, -8.0f, -1.0f, 2.0f, 8.0f, 2.0f, new Dilation(0.0f)),
				ModelTransform.pivot(12.0f, 16.5f, -4.0f));
		root.addChild("post_bl", ModelPartBuilder.create().uv(0, 0)
				.cuboid(-1.0f, -8.0f, -1.0f, 2.0f, 8.0f, 2.0f, new Dilation(0.0f)),
				ModelTransform.pivot(-12.0f, 16.5f, 12.0f));
		root.addChild("post_br", ModelPartBuilder.create().uv(0, 0)
				.cuboid(-1.0f, -8.0f, -1.0f, 2.0f, 8.0f, 2.0f, new Dilation(0.0f)),
				ModelTransform.pivot(12.0f, 16.5f, 12.0f));
		root.addChild("rail_rear", ModelPartBuilder.create().uv(46, 0)
				.cuboid(-13.0f, -1.0f, -1.0f, 26.0f, 2.0f, 2.0f, new Dilation(0.0f)),
				ModelTransform.pivot(0.0f, 9.0f, 13.0f));

		// Bumper + marker lights
		root.addChild("bumper_rear", ModelPartBuilder.create().uv(188, 156)
				.cuboid(-12.0f, 16.0f, 17.5f, 24.0f, 3.0f, 3.0f, new Dilation(0.0f)), ModelTransform.NONE);
		root.addChild("light_l", ModelPartBuilder.create().uv(42, 19)
				.cuboid(-11.0f, 13.5f, 17.2f, 4.0f, 2.0f, 2.0f, new Dilation(0.0f)), ModelTransform.NONE);
		root.addChild("light_r", ModelPartBuilder.create().uv(42, 19)
				.cuboid(7.0f, 13.5f, 17.2f, 4.0f, 2.0f, 2.0f, new Dilation(0.0f)), ModelTransform.NONE);

		// Wheels (same mesh as rover)
		ModelPartData wL = root.addChild("w_l_spin", ModelPartBuilder.create()
						.uv(183, 19).cuboid(-3.0f, -7.0f, -3.0f, 6.0f, 14.0f, 6.0f, new Dilation(0.0f))
						.uv(208, 19).cuboid(-2.95f, -3.0f, -7.0f, 5.9f, 6.0f, 14.0f, new Dilation(0.0f))
						.uv(0, 40).cuboid(-3.15f, -5.0f, -5.0f, 6.3f, 10.0f, 10.0f, new Dilation(0.0f))
						.uv(33, 40).cuboid(-3.5f, -2.0f, -2.0f, 7.0f, 4.0f, 4.0f, new Dilation(0.0f)),
				ModelTransform.pivot(-16.0f, 17.0f, 3.5f));
		wL.addChild("w_l_diag", ModelPartBuilder.create()
						.uv(183, 19).cuboid(-2.9f, -7.0f, -3.0f, 5.8f, 14.0f, 6.0f, new Dilation(0.0f))
						.uv(208, 19).cuboid(-2.85f, -3.0f, -7.0f, 5.7f, 6.0f, 14.0f, new Dilation(0.0f)),
				ModelTransform.of(0.0f, 0.0f, 0.0f, 0.7854f, 0.0f, 0.0f));

		ModelPartData wR = root.addChild("w_r_spin", ModelPartBuilder.create()
						.uv(183, 19).cuboid(-3.0f, -7.0f, -3.0f, 6.0f, 14.0f, 6.0f, new Dilation(0.0f))
						.uv(208, 19).cuboid(-2.95f, -3.0f, -7.0f, 5.9f, 6.0f, 14.0f, new Dilation(0.0f))
						.uv(0, 40).cuboid(-3.15f, -5.0f, -5.0f, 6.3f, 10.0f, 10.0f, new Dilation(0.0f))
						.uv(33, 40).cuboid(-3.5f, -2.0f, -2.0f, 7.0f, 4.0f, 4.0f, new Dilation(0.0f)),
				ModelTransform.pivot(16.0f, 17.0f, 3.5f));
		wR.addChild("w_r_diag", ModelPartBuilder.create()
						.uv(183, 19).cuboid(-2.9f, -7.0f, -3.0f, 5.8f, 14.0f, 6.0f, new Dilation(0.0f))
						.uv(208, 19).cuboid(-2.85f, -3.0f, -7.0f, 5.7f, 6.0f, 14.0f, new Dilation(0.0f)),
				ModelTransform.of(0.0f, 0.0f, 0.0f, 0.7854f, 0.0f, 0.0f));

		// Small fenders over wheels
		root.addChild("fend_l", ModelPartBuilder.create().uv(195, 0)
				.cuboid(-4.0f, -1.0f, -5.0f, 8.0f, 2.0f, 10.0f, new Dilation(0.0f)),
				ModelTransform.pivot(-16.0f, 9.5f, 3.5f));
		root.addChild("fend_r", ModelPartBuilder.create().uv(195, 0)
				.cuboid(-4.0f, -1.0f, -5.0f, 8.0f, 2.0f, 10.0f, new Dilation(0.0f)),
				ModelTransform.pivot(16.0f, 9.5f, 3.5f));

		return TexturedModelData.of(data, 256, 256);
	}

	@Override
	public void setAngles(RoverCargoTrailerEntity entity, float limbAngle, float limbDistance,
			float animationProgress, float headYaw, float headPitch) {
		float spin = entity.getWheelAngle(animationProgress);
		wLSpin.pitch = spin;
		wRSpin.pitch = spin;
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
			float red, float green, float blue, float alpha) {
		root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}

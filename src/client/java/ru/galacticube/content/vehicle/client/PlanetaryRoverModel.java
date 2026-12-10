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
import ru.galacticube.content.vehicle.PlanetaryRoverEntity;

/**
 * Galacticube Planetary Rover — detailed 2-seat exploration buggy.
 * Standard Y-down Minecraft model coordinates (ground = y 24, nose = -Z).
 * Generated with exact non-overlapping box-UV atlas (256x256).
 */
public class PlanetaryRoverModel extends EntityModel<PlanetaryRoverEntity> {
	public static final EntityModelLayer LAYER = new EntityModelLayer(GalacticubeMod.id("planetary_rover"), "main");

	private final ModelPart root;
	private final ModelPart wFlSteer;
	private final ModelPart wFrSteer;
	private final ModelPart wFlSpin;
	private final ModelPart wFrSpin;
	private final ModelPart wBlSpin;
	private final ModelPart wBrSpin;
	private final ModelPart steeringWheel;
	private final ModelPart radarDish;

	public PlanetaryRoverModel(ModelPart root) {
		this.root = root.getChild("root");
		this.wFlSteer = this.root.getChild("w_fl_steer");
		this.wFrSteer = this.root.getChild("w_fr_steer");
		this.wFlSpin = this.wFlSteer.getChild("w_fl_spin");
		this.wFrSpin = this.wFrSteer.getChild("w_fr_spin");
		this.wBlSpin = this.root.getChild("w_bl_spin");
		this.wBrSpin = this.root.getChild("w_br_spin");
		this.steeringWheel = this.root.getChild("steering_wheel");
		this.radarDish = this.root.getChild("radar_dish");
	}

	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot().addChild("root", ModelPartBuilder.create(), ModelTransform.NONE);

		root.addChild("chassis_base", ModelPartBuilder.create().uv(56, 40).cuboid(-12.00f, 17.00f, -21.00f, 24.00f, 3.00f, 42.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("floor_deck", ModelPartBuilder.create().uv(0, 86).cuboid(-13.00f, 15.50f, -14.00f, 26.00f, 2.00f, 24.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("skirt_l", ModelPartBuilder.create().uv(101, 86).cuboid(-15.00f, 14.00f, -12.00f, 3.00f, 5.00f, 24.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("skirt_r", ModelPartBuilder.create().uv(101, 86).cuboid(12.00f, 14.00f, -12.00f, 3.00f, 5.00f, 24.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("skid_front", ModelPartBuilder.create().uv(156, 86).cuboid(-10.00f, -1.00f, -3.00f, 20.00f, 2.00f, 6.00f, new Dilation(0.00f)), ModelTransform.of(0.00f, 19.20f, -22.50f, -0.3800f, 0.0000f, 0.0000f));
		root.addChild("axle_front", ModelPartBuilder.create().uv(112, 0).cuboid(-19.00f, 16.00f, -17.50f, 38.00f, 2.00f, 3.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("axle_rear", ModelPartBuilder.create().uv(112, 0).cuboid(-19.00f, 16.00f, 13.50f, 38.00f, 2.00f, 3.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("strut_fl", ModelPartBuilder.create().uv(103, 0).cuboid(-1.00f, -3.00f, -1.00f, 2.00f, 6.00f, 2.00f, new Dilation(0.00f)), ModelTransform.of(-14.50f, 14.50f, -16.00f, 0.0000f, 0.0000f, -0.6500f));
		root.addChild("strut_fr", ModelPartBuilder.create().uv(103, 0).cuboid(-1.00f, -3.00f, -1.00f, 2.00f, 6.00f, 2.00f, new Dilation(0.00f)), ModelTransform.of(14.50f, 14.50f, -16.00f, 0.0000f, 0.0000f, 0.6500f));
		root.addChild("strut_bl", ModelPartBuilder.create().uv(103, 0).cuboid(-1.00f, -3.00f, -1.00f, 2.00f, 6.00f, 2.00f, new Dilation(0.00f)), ModelTransform.of(-14.50f, 14.50f, 15.00f, 0.0000f, 0.0000f, -0.6500f));
		root.addChild("strut_br", ModelPartBuilder.create().uv(103, 0).cuboid(-1.00f, -3.00f, -1.00f, 2.00f, 6.00f, 2.00f, new Dilation(0.00f)), ModelTransform.of(14.50f, 14.50f, 15.00f, 0.0000f, 0.0000f, 0.6500f));
		root.addChild("hood_main", ModelPartBuilder.create().uv(0, 116).cuboid(-13.00f, 12.00f, -25.00f, 26.00f, 5.00f, 11.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("hood_slope", ModelPartBuilder.create().uv(75, 116).cuboid(-11.00f, -1.50f, -5.00f, 22.00f, 3.00f, 10.00f, new Dilation(0.00f)), ModelTransform.of(0.00f, 11.50f, -19.50f, 0.2000f, 0.0000f, 0.0000f));
		root.addChild("bumper_front", ModelPartBuilder.create().uv(140, 116).cuboid(-15.00f, 15.50f, -27.50f, 30.00f, 3.00f, 3.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("bull_l", ModelPartBuilder.create().uv(207, 116).cuboid(-7.00f, 11.20f, -28.00f, 2.00f, 5.00f, 2.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("bull_r", ModelPartBuilder.create().uv(207, 116).cuboid(5.00f, 11.20f, -28.00f, 2.00f, 5.00f, 2.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("bull_t", ModelPartBuilder.create().uv(216, 116).cuboid(-7.00f, 10.60f, -28.00f, 14.00f, 2.00f, 2.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("lamp_fl", ModelPartBuilder.create().uv(29, 19).cuboid(-12.50f, 12.20f, -26.40f, 4.00f, 3.00f, 2.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("lamp_fr", ModelPartBuilder.create().uv(29, 19).cuboid(8.50f, 12.20f, -26.40f, 4.00f, 3.00f, 2.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("fend_fl_t", ModelPartBuilder.create().uv(195, 0).cuboid(-4.00f, -1.00f, -5.00f, 8.00f, 2.00f, 10.00f, new Dilation(0.00f)), ModelTransform.pivot(-19.50f, 8.40f, -16.00f));
		root.addChild("fend_fl_f", ModelPartBuilder.create().uv(0, 19).cuboid(-4.00f, -1.00f, -3.00f, 8.00f, 2.00f, 6.00f, new Dilation(0.00f)), ModelTransform.of(-19.50f, 10.20f, -22.80f, 0.6200f, 0.0000f, 0.0000f));
		root.addChild("fend_fl_b", ModelPartBuilder.create().uv(0, 19).cuboid(-4.00f, -1.00f, -3.00f, 8.00f, 2.00f, 6.00f, new Dilation(0.00f)), ModelTransform.of(-19.50f, 10.20f, -9.20f, -0.6200f, 0.0000f, 0.0000f));
		root.addChild("fend_fr_t", ModelPartBuilder.create().uv(195, 0).cuboid(-4.00f, -1.00f, -5.00f, 8.00f, 2.00f, 10.00f, new Dilation(0.00f)), ModelTransform.pivot(19.50f, 8.40f, -16.00f));
		root.addChild("fend_fr_f", ModelPartBuilder.create().uv(0, 19).cuboid(-4.00f, -1.00f, -3.00f, 8.00f, 2.00f, 6.00f, new Dilation(0.00f)), ModelTransform.of(19.50f, 10.20f, -22.80f, 0.6200f, 0.0000f, 0.0000f));
		root.addChild("fend_fr_b", ModelPartBuilder.create().uv(0, 19).cuboid(-4.00f, -1.00f, -3.00f, 8.00f, 2.00f, 6.00f, new Dilation(0.00f)), ModelTransform.of(19.50f, 10.20f, -9.20f, -0.6200f, 0.0000f, 0.0000f));
		root.addChild("fend_bl_t", ModelPartBuilder.create().uv(195, 0).cuboid(-4.00f, -1.00f, -5.00f, 8.00f, 2.00f, 10.00f, new Dilation(0.00f)), ModelTransform.pivot(-19.50f, 8.40f, 15.00f));
		root.addChild("fend_bl_f", ModelPartBuilder.create().uv(0, 19).cuboid(-4.00f, -1.00f, -3.00f, 8.00f, 2.00f, 6.00f, new Dilation(0.00f)), ModelTransform.of(-19.50f, 10.20f, 8.20f, 0.6200f, 0.0000f, 0.0000f));
		root.addChild("fend_bl_b", ModelPartBuilder.create().uv(0, 19).cuboid(-4.00f, -1.00f, -3.00f, 8.00f, 2.00f, 6.00f, new Dilation(0.00f)), ModelTransform.of(-19.50f, 10.20f, 21.80f, -0.6200f, 0.0000f, 0.0000f));
		root.addChild("fend_br_t", ModelPartBuilder.create().uv(195, 0).cuboid(-4.00f, -1.00f, -5.00f, 8.00f, 2.00f, 10.00f, new Dilation(0.00f)), ModelTransform.pivot(19.50f, 8.40f, 15.00f));
		root.addChild("fend_br_f", ModelPartBuilder.create().uv(0, 19).cuboid(-4.00f, -1.00f, -3.00f, 8.00f, 2.00f, 6.00f, new Dilation(0.00f)), ModelTransform.of(19.50f, 10.20f, 8.20f, 0.6200f, 0.0000f, 0.0000f));
		root.addChild("fend_br_b", ModelPartBuilder.create().uv(0, 19).cuboid(-4.00f, -1.00f, -3.00f, 8.00f, 2.00f, 6.00f, new Dilation(0.00f)), ModelTransform.of(19.50f, 10.20f, 21.80f, -0.6200f, 0.0000f, 0.0000f));
		root.addChild("dashboard", ModelPartBuilder.create().uv(0, 133).cuboid(-13.00f, 8.50f, -15.00f, 26.00f, 7.00f, 5.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("visor_glass", ModelPartBuilder.create().uv(63, 133).cuboid(-11.00f, -3.00f, -0.50f, 22.00f, 5.00f, 1.00f, new Dilation(0.00f)), ModelTransform.of(0.00f, 7.50f, -12.20f, -0.4400f, 0.0000f, 0.0000f));
		root.addChild("center_console", ModelPartBuilder.create().uv(110, 133).cuboid(-2.00f, 11.50f, -10.00f, 4.00f, 4.00f, 18.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("steering_wheel", ModelPartBuilder.create().uv(174, 133).cuboid(-1.00f, -1.00f, -4.00f, 2.00f, 2.00f, 5.00f, new Dilation(0.00f)).uv(155, 133).cuboid(-3.50f, -3.50f, 0.00f, 7.00f, 1.50f, 1.50f, new Dilation(0.00f)).uv(155, 133).cuboid(-3.50f, 2.00f, 0.00f, 7.00f, 1.50f, 1.50f, new Dilation(0.00f)).uv(155, 133).cuboid(-3.50f, -2.00f, 0.00f, 1.50f, 4.00f, 1.50f, new Dilation(0.00f)).uv(155, 133).cuboid(2.00f, -2.00f, 0.00f, 1.50f, 4.00f, 1.50f, new Dilation(0.00f)), ModelTransform.of(-7.50f, 10.50f, -9.50f, -0.4500f, 0.0000f, 0.0000f));
		root.addChild("seat_l_pad", ModelPartBuilder.create().uv(55, 19).cuboid(-6.00f, 12.00f, -5.00f, 12.00f, 4.00f, 12.00f, new Dilation(0.00f)), ModelTransform.pivot(-7.50f, 0.00f, 2.00f));
		root.addChild("seat_l_bck", ModelPartBuilder.create().uv(104, 19).cuboid(-6.00f, -14.00f, -1.50f, 12.00f, 14.00f, 3.00f, new Dilation(0.00f)), ModelTransform.of(-7.50f, 14.00f, 7.50f, -0.1400f, 0.0000f, 0.0000f));
		root.addChild("seat_l_hd", ModelPartBuilder.create().uv(135, 19).cuboid(-4.00f, -17.50f, -1.50f, 8.00f, 4.00f, 3.00f, new Dilation(0.00f)), ModelTransform.of(-7.50f, 14.00f, 7.50f, -0.1400f, 0.0000f, 0.0000f));
		root.addChild("seat_l_arm", ModelPartBuilder.create().uv(158, 19).cuboid(-1.00f, 11.00f, -4.50f, 2.00f, 3.00f, 10.00f, new Dilation(0.00f)), ModelTransform.pivot(-14.00f, 0.00f, 2.00f));
		root.addChild("seat_r_pad", ModelPartBuilder.create().uv(55, 19).cuboid(-6.00f, 12.00f, -5.00f, 12.00f, 4.00f, 12.00f, new Dilation(0.00f)), ModelTransform.pivot(7.50f, 0.00f, 2.00f));
		root.addChild("seat_r_bck", ModelPartBuilder.create().uv(104, 19).cuboid(-6.00f, -14.00f, -1.50f, 12.00f, 14.00f, 3.00f, new Dilation(0.00f)), ModelTransform.of(7.50f, 14.00f, 7.50f, -0.1400f, 0.0000f, 0.0000f));
		root.addChild("seat_r_hd", ModelPartBuilder.create().uv(135, 19).cuboid(-4.00f, -17.50f, -1.50f, 8.00f, 4.00f, 3.00f, new Dilation(0.00f)), ModelTransform.of(7.50f, 14.00f, 7.50f, -0.1400f, 0.0000f, 0.0000f));
		root.addChild("seat_r_arm", ModelPartBuilder.create().uv(158, 19).cuboid(-1.00f, 11.00f, -4.50f, 2.00f, 3.00f, 10.00f, new Dilation(0.00f)), ModelTransform.pivot(14.00f, 0.00f, 2.00f));
		root.addChild("cage_a_l", ModelPartBuilder.create().uv(0, 0).cuboid(-1.00f, -14.10f, -1.00f, 2.00f, 14.10f, 2.00f, new Dilation(0.00f)), ModelTransform.of(-12.50f, 9.50f, -12.20f, -0.4410f, 0.0000f, 0.0000f));
		root.addChild("cage_a_r", ModelPartBuilder.create().uv(0, 0).cuboid(-1.00f, -14.10f, -1.00f, 2.00f, 14.10f, 2.00f, new Dilation(0.00f)), ModelTransform.of(12.50f, 9.50f, -12.20f, -0.4410f, 0.0000f, 0.0000f));
		root.addChild("cage_b_l", ModelPartBuilder.create().uv(0, 0).cuboid(-1.00f, -15.30f, -1.00f, 2.00f, 15.30f, 2.00f, new Dilation(0.00f)), ModelTransform.of(-12.50f, 12.00f, 10.00f, 0.0980f, 0.0000f, 0.0000f));
		root.addChild("cage_b_r", ModelPartBuilder.create().uv(0, 0).cuboid(-1.00f, -15.30f, -1.00f, 2.00f, 15.30f, 2.00f, new Dilation(0.00f)), ModelTransform.of(12.50f, 12.00f, 10.00f, 0.0980f, 0.0000f, 0.0000f));
		root.addChild("cage_top_l", ModelPartBuilder.create().uv(9, 0).cuboid(-1.00f, -1.00f, -8.00f, 2.00f, 2.00f, 16.00f, new Dilation(0.00f)), ModelTransform.pivot(-12.50f, -3.20f, 1.20f));
		root.addChild("cage_top_r", ModelPartBuilder.create().uv(9, 0).cuboid(-1.00f, -1.00f, -8.00f, 2.00f, 2.00f, 16.00f, new Dilation(0.00f)), ModelTransform.pivot(12.50f, -3.20f, 1.20f));
		root.addChild("cage_xf", ModelPartBuilder.create().uv(46, 0).cuboid(-13.00f, -1.00f, -1.00f, 26.00f, 2.00f, 2.00f, new Dilation(0.00f)), ModelTransform.pivot(0.00f, -3.20f, -6.20f));
		root.addChild("cage_xb", ModelPartBuilder.create().uv(46, 0).cuboid(-13.00f, -1.00f, -1.00f, 26.00f, 2.00f, 2.00f, new Dilation(0.00f)), ModelTransform.pivot(0.00f, -3.20f, 8.50f));
		root.addChild("roof_lamp_l", ModelPartBuilder.create().uv(29, 19).cuboid(-8.00f, -5.20f, -7.80f, 4.00f, 3.00f, 2.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("roof_lamp_m", ModelPartBuilder.create().uv(29, 19).cuboid(-2.00f, -5.20f, -7.80f, 4.00f, 3.00f, 2.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("roof_lamp_r", ModelPartBuilder.create().uv(29, 19).cuboid(4.00f, -5.20f, -7.80f, 4.00f, 3.00f, 2.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("rear_deck", ModelPartBuilder.create().uv(0, 156).cuboid(-13.00f, 12.00f, 10.00f, 26.00f, 5.00f, 13.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("gold_core", ModelPartBuilder.create().uv(79, 156).cuboid(-6.00f, 6.50f, 11.00f, 12.00f, 6.00f, 9.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("tank_fuel", ModelPartBuilder.create().uv(122, 156).cuboid(-12.50f, 7.50f, 11.00f, 5.00f, 5.00f, 11.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("tank_oxy", ModelPartBuilder.create().uv(155, 156).cuboid(7.50f, 7.50f, 11.00f, 5.00f, 5.00f, 11.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("bumper_rear", ModelPartBuilder.create().uv(188, 156).cuboid(-14.00f, 15.50f, 22.50f, 28.00f, 3.00f, 3.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("taillight_l", ModelPartBuilder.create().uv(42, 19).cuboid(-12.00f, 12.50f, 22.20f, 4.00f, 2.00f, 2.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("taillight_r", ModelPartBuilder.create().uv(42, 19).cuboid(8.00f, 12.50f, 22.20f, 4.00f, 2.00f, 2.00f, new Dilation(0.00f)), ModelTransform.NONE);
		root.addChild("ant_mast", ModelPartBuilder.create().uv(0, 0).cuboid(-1.00f, -15.00f, -1.00f, 2.00f, 15.00f, 2.00f, new Dilation(0.00f)), ModelTransform.pivot(11.00f, 12.00f, 20.00f));
		root.addChild("radar_dish", ModelPartBuilder.create().uv(0, 175).cuboid(-5.50f, -1.00f, -5.50f, 11.00f, 2.00f, 11.00f, new Dilation(0.00f)).uv(45, 175).cuboid(-1.00f, -5.50f, -1.00f, 2.00f, 5.00f, 2.00f, new Dilation(0.00f)), ModelTransform.of(11.00f, -3.00f, 20.00f, -0.5500f, 0.3500f, 0.0000f));
		root.addChild("cam_mast", ModelPartBuilder.create().uv(103, 0).cuboid(-1.00f, -7.00f, -1.00f, 2.00f, 7.00f, 2.00f, new Dilation(0.00f)), ModelTransform.pivot(-10.50f, 11.50f, -17.50f));
		root.addChild("cam_head", ModelPartBuilder.create().uv(54, 175).cuboid(-3.00f, -2.00f, -2.00f, 6.00f, 3.00f, 4.00f, new Dilation(0.00f)), ModelTransform.pivot(-10.50f, 4.00f, -17.50f));
		ModelPartData p_w_fl_steer = root.addChild("w_fl_steer", ModelPartBuilder.create(), ModelTransform.pivot(-19.50f, 17.00f, -16.00f));
		ModelPartData p_w_fl_spin = p_w_fl_steer.addChild("w_fl_spin", ModelPartBuilder.create().uv(183, 19).cuboid(-3.00f, -7.00f, -3.00f, 6.00f, 14.00f, 6.00f, new Dilation(0.00f)).uv(208, 19).cuboid(-2.95f, -3.00f, -7.00f, 5.90f, 6.00f, 14.00f, new Dilation(0.00f)).uv(0, 40).cuboid(-3.15f, -5.00f, -5.00f, 6.30f, 10.00f, 10.00f, new Dilation(0.00f)).uv(33, 40).cuboid(-3.50f, -2.00f, -2.00f, 7.00f, 4.00f, 4.00f, new Dilation(0.00f)), ModelTransform.NONE);
		p_w_fl_spin.addChild("w_fl_diag", ModelPartBuilder.create().uv(183, 19).cuboid(-2.90f, -7.00f, -3.00f, 5.80f, 14.00f, 6.00f, new Dilation(0.00f)).uv(208, 19).cuboid(-2.85f, -3.00f, -7.00f, 5.70f, 6.00f, 14.00f, new Dilation(0.00f)), ModelTransform.of(0.00f, 0.00f, 0.00f, 0.7854f, 0.0000f, 0.0000f));
		ModelPartData p_w_fr_steer = root.addChild("w_fr_steer", ModelPartBuilder.create(), ModelTransform.pivot(19.50f, 17.00f, -16.00f));
		ModelPartData p_w_fr_spin = p_w_fr_steer.addChild("w_fr_spin", ModelPartBuilder.create().uv(183, 19).cuboid(-3.00f, -7.00f, -3.00f, 6.00f, 14.00f, 6.00f, new Dilation(0.00f)).uv(208, 19).cuboid(-2.95f, -3.00f, -7.00f, 5.90f, 6.00f, 14.00f, new Dilation(0.00f)).uv(0, 40).cuboid(-3.15f, -5.00f, -5.00f, 6.30f, 10.00f, 10.00f, new Dilation(0.00f)).uv(33, 40).cuboid(-3.50f, -2.00f, -2.00f, 7.00f, 4.00f, 4.00f, new Dilation(0.00f)), ModelTransform.NONE);
		p_w_fr_spin.addChild("w_fr_diag", ModelPartBuilder.create().uv(183, 19).cuboid(-2.90f, -7.00f, -3.00f, 5.80f, 14.00f, 6.00f, new Dilation(0.00f)).uv(208, 19).cuboid(-2.85f, -3.00f, -7.00f, 5.70f, 6.00f, 14.00f, new Dilation(0.00f)), ModelTransform.of(0.00f, 0.00f, 0.00f, 0.7854f, 0.0000f, 0.0000f));
		ModelPartData p_w_bl_spin = root.addChild("w_bl_spin", ModelPartBuilder.create().uv(183, 19).cuboid(-3.00f, -7.00f, -3.00f, 6.00f, 14.00f, 6.00f, new Dilation(0.00f)).uv(208, 19).cuboid(-2.95f, -3.00f, -7.00f, 5.90f, 6.00f, 14.00f, new Dilation(0.00f)).uv(0, 40).cuboid(-3.15f, -5.00f, -5.00f, 6.30f, 10.00f, 10.00f, new Dilation(0.00f)).uv(33, 40).cuboid(-3.50f, -2.00f, -2.00f, 7.00f, 4.00f, 4.00f, new Dilation(0.00f)), ModelTransform.pivot(-19.50f, 17.00f, 15.00f));
		p_w_bl_spin.addChild("w_bl_diag", ModelPartBuilder.create().uv(183, 19).cuboid(-2.90f, -7.00f, -3.00f, 5.80f, 14.00f, 6.00f, new Dilation(0.00f)).uv(208, 19).cuboid(-2.85f, -3.00f, -7.00f, 5.70f, 6.00f, 14.00f, new Dilation(0.00f)), ModelTransform.of(0.00f, 0.00f, 0.00f, 0.7854f, 0.0000f, 0.0000f));
		ModelPartData p_w_br_spin = root.addChild("w_br_spin", ModelPartBuilder.create().uv(183, 19).cuboid(-3.00f, -7.00f, -3.00f, 6.00f, 14.00f, 6.00f, new Dilation(0.00f)).uv(208, 19).cuboid(-2.95f, -3.00f, -7.00f, 5.90f, 6.00f, 14.00f, new Dilation(0.00f)).uv(0, 40).cuboid(-3.15f, -5.00f, -5.00f, 6.30f, 10.00f, 10.00f, new Dilation(0.00f)).uv(33, 40).cuboid(-3.50f, -2.00f, -2.00f, 7.00f, 4.00f, 4.00f, new Dilation(0.00f)), ModelTransform.pivot(19.50f, 17.00f, 15.00f));
		p_w_br_spin.addChild("w_br_diag", ModelPartBuilder.create().uv(183, 19).cuboid(-2.90f, -7.00f, -3.00f, 5.80f, 14.00f, 6.00f, new Dilation(0.00f)).uv(208, 19).cuboid(-2.85f, -3.00f, -7.00f, 5.70f, 6.00f, 14.00f, new Dilation(0.00f)), ModelTransform.of(0.00f, 0.00f, 0.00f, 0.7854f, 0.0000f, 0.0000f));

		return TexturedModelData.of(data, 256, 256);
	}

	@Override
	public void setAngles(PlanetaryRoverEntity entity, float limbAngle, float limbDistance,
						  float animationProgress, float headYaw, float headPitch) {
		float spin = entity.getWheelAngle(animationProgress);
		wFlSpin.pitch = spin;
		wFrSpin.pitch = spin;
		wBlSpin.pitch = spin;
		wBrSpin.pitch = spin;
		float steer = entity.getSteerAngle(animationProgress);
		wFlSteer.yaw = -steer;
		wFrSteer.yaw = -steer;
		steeringWheel.roll = -steer * 2.0f;
		radarDish.yaw = 0.35f + (float) Math.sin((entity.age + animationProgress) * 0.04f) * 0.55f;
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
					   float red, float green, float blue, float alpha) {
		root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}

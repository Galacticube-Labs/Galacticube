package ru.galacticube.content.rocket.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import ru.galacticube.GalacticubeMod;

/**
 * Rocket entity model ported from Ad Astra {@code RocketModel}
 * (Terrarium License: Code = MIT).
 * Entity skins are original Galacticube art (not based on Ad Astra textures).
 */
public class GalacticubeRocketModel {
	public static final EntityModelLayer TIER_1 = new EntityModelLayer(GalacticubeMod.id("tier_1_rocket"), "main");
	public static final EntityModelLayer TIER_2 = new EntityModelLayer(GalacticubeMod.id("tier_2_rocket"), "main");
	public static final EntityModelLayer TIER_3 = new EntityModelLayer(GalacticubeMod.id("tier_3_rocket"), "main");
	public static final EntityModelLayer TIER_4 = new EntityModelLayer(GalacticubeMod.id("tier_4_rocket"), "main");

	/** Slight outward separation for corner pillars and window frames that sit coplanar with hull walls/collars. */
	private static final Dilation TRIM = new Dilation(0.08f);

	private final ModelPart root;

	public GalacticubeRocketModel(ModelPart root) {
		// Render the full bake root — tier 4 has a sibling "bb_main" (side pods)
		// that must stay parented with "main", not dropped via getChild("main").
		this.root = root;
	}

	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay) {
		this.root.render(matrices, vertices, light, overlay);
	}

	public static TexturedModelData getTier1TexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData modelPartData = modelData.getRoot();
		ModelPartData rocket = modelPartData.addChild("main", ModelPartBuilder.create(), ModelTransform.pivot(0.0f, 25.0f, 0.0f));

		// Nose: collar ±10 @ y=-52 → tip housing ±3 @ y=-75. Panels pivot on the rim;
		// corner beams run tip-corner → base-corner (old struts were off-axis / over-flared).
		ModelPartData top = rocket.addChild("top", ModelPartBuilder.create().uv(0, 48).cuboid(10.0f, -52.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(0, 68).cuboid(-10.0f, -52.0f, -10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(0, 48).cuboid(-10.0f, -52.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(0, 68).cuboid(-10.0f, -52.0f, 10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(104, 67).cuboid(-3.0f, -75.0f, -3.0f, 6.0f, 8.0f, 6.0f, Dilation.NONE).uv(88, 69).cuboid(-2.0f, -77.0f, -2.0f, 4.0f, 2.0f, 4.0f, Dilation.NONE).uv(80, 69).cuboid(-1.0f, -89.0f, -1.0f, 2.0f, 13.0f, 2.0f, Dilation.NONE).uv(64, 69).cuboid(-2.0f, -90.0f, -2.0f, 4.0f, 4.0f, 4.0f, Dilation.NONE), ModelTransform.pivot(0.0f, -1.0f, 0.0f));

		final float nosePitch = 0.2552f;
		final float noseLen = 23.77f;
		final float beamPitch = 0.3534f;
		final float beamLen = 24.52f;

		ModelPartData cube_r1 = top.addChild("cube_r1", ModelPartBuilder.create().uv(120, 37).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, beamLen, 2.0f, Dilation.NONE), ModelTransform.of(3.0f, -75.0f, 3.0f, beamPitch, 0.7854f, 0.0f));

		ModelPartData cube_r2 = top.addChild("cube_r2", ModelPartBuilder.create().uv(120, 37).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, beamLen, 2.0f, Dilation.NONE), ModelTransform.of(-3.0f, -75.0f, 3.0f, beamPitch, 2.3562f, 0.0f));

		ModelPartData cube_r3 = top.addChild("cube_r3", ModelPartBuilder.create().uv(120, 37).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, beamLen, 2.0f, Dilation.NONE), ModelTransform.of(-3.0f, -75.0f, -3.0f, beamPitch, -2.3562f, 0.0f));

		ModelPartData cube_r4 = top.addChild("cube_r4", ModelPartBuilder.create().uv(120, 37).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, beamLen, 2.0f, Dilation.NONE), ModelTransform.of(3.0f, -75.0f, -3.0f, beamPitch, -0.7854f, 0.0f));

		ModelPartData cube_r5 = top.addChild("cube_r5", ModelPartBuilder.create().uv(65, 45).cuboid(-8.0f, -noseLen, 0.0f, 16.0f, noseLen, 0.0f, Dilation.NONE), ModelTransform.of(-9.0f, -52.0f, 0.0f, nosePitch, -1.5708f, 0.0f));

		ModelPartData cube_r6 = top.addChild("cube_r6", ModelPartBuilder.create().uv(65, 45).cuboid(-8.0f, -noseLen, 0.0f, 16.0f, noseLen, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -52.0f, 9.0f, nosePitch, 0.0f, 0.0f));

		ModelPartData cube_r7 = top.addChild("cube_r7", ModelPartBuilder.create().uv(65, 45).cuboid(-8.0f, -noseLen, 0.0f, 16.0f, noseLen, 0.0f, Dilation.NONE), ModelTransform.of(9.0f, -52.0f, 0.0f, nosePitch, 1.5708f, 0.0f));

		ModelPartData cube_r8 = top.addChild("cube_r8", ModelPartBuilder.create().uv(65, 45).cuboid(-8.0f, -noseLen, 0.0f, 16.0f, noseLen, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -52.0f, -9.0f, nosePitch, 3.1416f, 0.0f));

		ModelPartData body = rocket.addChild("body", ModelPartBuilder.create().uv(36, 44).cuboid(-6.0f, -42.0f, -10.0f, 12.0f, 12.0f, 1.0f, TRIM).uv(35, 58).cuboid(-4.0f, -32.0f, -10.0f, 8.0f, 0.0f, 1.0f, Dilation.NONE).uv(63, 43).cuboid(4.0f, -40.0f, -10.0f, 0.0f, 8.0f, 1.0f, Dilation.NONE).uv(35, 58).cuboid(-4.0f, -40.0f, -10.0f, 8.0f, 0.0f, 1.0f, Dilation.NONE).uv(63, 43).cuboid(-4.0f, -40.0f, -10.0f, 0.0f, 8.0f, 1.0f, Dilation.NONE).uv(0, 0).cuboid(-9.0f, -51.0f, -9.0f, 18.0f, 44.0f, 0.0f, Dilation.NONE).uv(0, 77).cuboid(-9.0f, -51.0f, -9.0f, 2.0f, 44.0f, 2.0f, TRIM).uv(36, -18).cuboid(-9.0f, -51.0f, -9.0f, 0.0f, 44.0f, 18.0f, Dilation.NONE).uv(36, 0).cuboid(-9.0f, -51.0f, 9.0f, 18.0f, 44.0f, 0.0f, Dilation.NONE).uv(36, -18).cuboid(9.0f, -51.0f, -9.0f, 0.0f, 44.0f, 18.0f, Dilation.NONE).uv(0, 62).cuboid(-10.0f, -15.0f, -10.0f, 20.0f, 5.0f, 0.0f, Dilation.NONE).uv(0, 42)
		.cuboid(10.0f, -15.0f, -10.0f, 0.0f, 5.0f, 20.0f, Dilation.NONE).uv(0, 62).cuboid(-10.0f, -15.0f, 10.0f, 20.0f, 5.0f, 0.0f, Dilation.NONE).uv(0, 42).cuboid(-10.0f, -15.0f, -10.0f, 0.0f, 5.0f, 20.0f, Dilation.NONE).uv(-18, 44).cuboid(-9.0f, -7.0f, -9.0f, 18.0f, 0.0f, 18.0f, Dilation.NONE).uv(-18, 44).cuboid(-9.0f, -50.0f, -9.0f, 18.0f, 0.0f, 18.0f, Dilation.NONE).uv(88, 0).cuboid(-13.0f, -17.0f, -3.0f, 4.0f, 9.0f, 6.0f, Dilation.NONE).uv(0, 71).cuboid(-12.0f, -20.0f, -1.0f, 3.0f, 3.0f, 2.0f, Dilation.NONE), ModelTransform.pivot(0.0f, -1.0f, 0.0f));

		ModelPartData cube_r9 = body.addChild("cube_r9", ModelPartBuilder.create().uv(0, 71).cuboid(-12.0f, -21.0f, -1.0f, 3.0f, 3.0f, 2.0f, Dilation.NONE).uv(88, 0).cuboid(-13.0f, -18.0f, -3.0f, 4.0f, 9.0f, 6.0f, Dilation.NONE), ModelTransform.of(0.0f, 1.0f, 0.0f, 0.0f, 3.1416f, 0.0f));

		ModelPartData cube_r10 = body.addChild("cube_r10", ModelPartBuilder.create().uv(0, 77).cuboid(-1.0f, -22.0f, -1.0f, 2.0f, 44.0f, 2.0f, TRIM), ModelTransform.of(-8.0f, -29.0f, 8.0f, 0.0f, 1.5708f, 0.0f));

		ModelPartData cube_r11 = body.addChild("cube_r11", ModelPartBuilder.create().uv(0, 77).cuboid(-1.0f, -22.0f, -1.0f, 2.0f, 44.0f, 2.0f, TRIM), ModelTransform.of(8.0f, -29.0f, 8.0f, 0.0f, 3.1416f, 0.0f));

		ModelPartData cube_r12 = body.addChild("cube_r12", ModelPartBuilder.create().uv(0, 77).cuboid(-1.0f, -22.0f, -1.0f, 2.0f, 44.0f, 2.0f, TRIM), ModelTransform.of(8.0f, -29.0f, -8.0f, 0.0f, -1.5708f, 0.0f));

		ModelPartData bottom = body.addChild("bottom", ModelPartBuilder.create().uv(94, 15).cuboid(-8.0f, -4.0f, -8.0f, 16.0f, 4.0f, 0.0f, Dilation.NONE).uv(94, -1).cuboid(-8.0f, -4.0f, -8.0f, 0.0f, 4.0f, 16.0f, Dilation.NONE).uv(94, 15).cuboid(-8.0f, -4.0f, 8.0f, 16.0f, 4.0f, 0.0f, Dilation.NONE).uv(94, -1).cuboid(8.0f, -4.0f, -8.0f, 0.0f, 4.0f, 16.0f, Dilation.NONE).uv(78, 22).cuboid(-8.0f, -4.0f, -8.0f, 16.0f, 0.0f, 16.0f, Dilation.NONE).uv(80, 81).cuboid(-8.0f, 0.0f, -8.0f, 16.0f, 0.0f, 16.0f, Dilation.NONE).uv(94, 19).cuboid(-6.0f, -7.0f, 6.0f, 12.0f, 3.0f, 0.0f, Dilation.NONE).uv(94, 19).cuboid(-6.0f, -7.0f, -6.0f, 12.0f, 3.0f, 0.0f, Dilation.NONE).uv(94, 7).cuboid(6.0f, -7.0f, -6.0f, 0.0f, 3.0f, 12.0f, Dilation.NONE).uv(94, 7).cuboid(-6.0f, -7.0f, -6.0f, 0.0f, 3.0f, 12.0f, Dilation.NONE), ModelTransform.pivot(0.0f, 0.0f, 0.0f));

		ModelPartData fins = rocket.addChild("fins", ModelPartBuilder.create(), ModelTransform.pivot(0.0f, -1.0f, 0.0f));

		ModelPartData cube_r13 = fins.addChild("cube_r13", ModelPartBuilder.create().uv(72, 21).cuboid(-1.0f, 1.0f, 13.0f, 2.0f, 15.0f, 9.0f, Dilation.NONE), ModelTransform.of(1.0f, 2.0f, -1.0f, 1.1345f, 2.3562f, 0.0f));

		ModelPartData cube_r14 = fins.addChild("cube_r14", ModelPartBuilder.create().uv(72, 0).cuboid(-2.0f, -17.0f, 20.0f, 4.0f, 17.0f, 4.0f, Dilation.NONE), ModelTransform.of(1.0f, 1.0f, -1.0f, 0.0f, 2.3562f, 0.0f));

		ModelPartData cube_r15 = fins.addChild("cube_r15", ModelPartBuilder.create().uv(72, 0).cuboid(-2.0f, -17.0f, 20.0f, 4.0f, 17.0f, 4.0f, Dilation.NONE), ModelTransform.of(-1.0f, 1.0f, -1.0f, 0.0f, -2.3562f, 0.0f));

		ModelPartData cube_r16 = fins.addChild("cube_r16", ModelPartBuilder.create().uv(72, 21).cuboid(-1.0f, 1.0f, 13.0f, 2.0f, 15.0f, 9.0f, Dilation.NONE), ModelTransform.of(-1.0f, 2.0f, -1.0f, 1.1345f, -2.3562f, 0.0f));

		ModelPartData cube_r17 = fins.addChild("cube_r17", ModelPartBuilder.create().uv(72, 0).cuboid(-2.0f, -17.0f, 20.0f, 4.0f, 17.0f, 4.0f, Dilation.NONE), ModelTransform.of(-1.0f, 1.0f, 1.0f, 0.0f, -0.7854f, 0.0f));

		ModelPartData cube_r18 = fins.addChild("cube_r18", ModelPartBuilder.create().uv(72, 21).cuboid(-1.0f, 1.0f, 13.0f, 2.0f, 15.0f, 9.0f, Dilation.NONE), ModelTransform.of(-1.0f, 2.0f, 1.0f, 1.1345f, -0.7854f, 0.0f));

		ModelPartData cube_r19 = fins.addChild("cube_r19", ModelPartBuilder.create().uv(72, 0).cuboid(-2.0f, -17.0f, 20.0f, 4.0f, 17.0f, 4.0f, Dilation.NONE), ModelTransform.of(1.0f, 1.0f, 1.0f, 0.0f, 0.7854f, 0.0f));

		ModelPartData cube_r20 = fins.addChild("cube_r20", ModelPartBuilder.create().uv(72, 21).cuboid(-1.0f, 1.0f, 13.0f, 2.0f, 15.0f, 9.0f, Dilation.NONE), ModelTransform.of(1.0f, 2.0f, 1.0f, 1.1345f, 0.7854f, 0.0f));
		return TexturedModelData.of(modelData, 128, 128);
	}

	public static TexturedModelData getTier2TexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData modelPartData = modelData.getRoot();
		ModelPartData rocket2 = modelPartData.addChild("main", ModelPartBuilder.create(), ModelTransform.pivot(0.0f, 24.0f, 0.0f));

		ModelPartData top = rocket2.addChild("top", ModelPartBuilder.create().uv(0, 98).cuboid(-10.0f, -47.0f, 10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(0, 78).cuboid(-10.0f, -47.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(0, 98).cuboid(-10.0f, -47.0f, -10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(0, 78).cuboid(10.0f, -47.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(120, 39).cuboid(-1.0f, -85.0f, -1.0f, 2.0f, 14.0f, 2.0f, Dilation.NONE).uv(112, 18).cuboid(-2.0f, -89.0f, -2.0f, 4.0f, 4.0f, 4.0f, Dilation.NONE), ModelTransform.pivot(0.0f, -8.0f, 0.0f));

		ModelPartData cube_r1 = top.addChild("cube_r1", ModelPartBuilder.create().uv(90, 22).cuboid(-2.0f, -6.5f, -2.0f, 4.0f, 2.0f, 4.0f, Dilation.NONE).uv(90, 22).cuboid(-2.0f, -3.5f, -2.0f, 4.0f, 2.0f, 4.0f, Dilation.NONE).uv(72, 26).cuboid(-3.0f, -1.5f, -3.0f, 6.0f, 11.0f, 6.0f, Dilation.NONE).uv(32, 57).cuboid(0.0f, 4.5f, -12.0f, 0.0f, 17.0f, 8.0f, Dilation.NONE).uv(32, 65).mirrored().cuboid(-12.0f, 4.5f, 0.0f, 8.0f, 17.0f, 0.0f, Dilation.NONE).mirrored(false).uv(32, 65).cuboid(4.0f, 4.5f, 0.0f, 8.0f, 17.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -68.5f, 0.0f, 0.0f, -0.7854f, 0.0f));

		ModelPartData cube_r2 = top.addChild("cube_r2", ModelPartBuilder.create().uv(104, 26).cuboid(-1.0f, -3.5f, -2.5f, 2.0f, 27.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -66.0f, 0.0f, -0.48f, -0.7854f, 0.0f));

		ModelPartData cube_r3 = top.addChild("cube_r3", ModelPartBuilder.create().uv(112, 26).cuboid(-1.0f, -3.5f, -2.5f, 2.0f, 19.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -66.0f, 0.0f, -0.829f, 0.7854f, 0.0f));

		ModelPartData cube_r4 = top.addChild("cube_r4", ModelPartBuilder.create().uv(120, 26).cuboid(-1.0f, -65.4f, -13.0779f, 2.0f, 11.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, 8.0f, 0.0f, 0.0f, 0.7854f, 0.0f));

		ModelPartData cube_r5 = top.addChild("cube_r5", ModelPartBuilder.create().uv(104, 26).cuboid(-1.0f, -3.5f, -2.5f, 2.0f, 27.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -66.0f, 0.0f, -0.48f, 0.7854f, 0.0f));

		ModelPartData cube_r6 = top.addChild("cube_r6", ModelPartBuilder.create().uv(112, 26).cuboid(-1.0f, -3.5f, -2.5f, 2.0f, 19.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -66.0f, 0.0f, 2.3126f, 0.7854f, 3.1416f));

		ModelPartData cube_r7 = top.addChild("cube_r7", ModelPartBuilder.create().uv(32, 57).cuboid(0.0f, 24.0f, -12.0f, 0.0f, 17.0f, 8.0f, Dilation.NONE), ModelTransform.of(0.0f, -88.0f, 0.0f, 0.0f, 2.3562f, 0.0f));

		ModelPartData cube_r8 = top.addChild("cube_r8", ModelPartBuilder.create().uv(104, 26).cuboid(-1.0f, -3.5f, -2.5f, 2.0f, 27.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -66.0f, 0.0f, -0.48f, 2.3562f, 0.0f));

		ModelPartData cube_r9 = top.addChild("cube_r9", ModelPartBuilder.create().uv(120, 26).cuboid(-1.0f, -65.4f, -13.0779f, 2.0f, 11.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, 8.0f, 0.0f, 0.0f, 2.3562f, 0.0f));

		ModelPartData cube_r10 = top.addChild("cube_r10", ModelPartBuilder.create().uv(112, 26).cuboid(-1.0f, -3.5f, -2.5f, 2.0f, 19.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -66.0f, 0.0f, 2.3126f, -0.7854f, 3.1416f));

		ModelPartData cube_r11 = top.addChild("cube_r11", ModelPartBuilder.create().uv(120, 26).cuboid(-1.0f, -65.4f, -13.0779f, 2.0f, 11.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, 8.0f, 0.0f, 0.0f, -2.3562f, 0.0f));

		ModelPartData cube_r12 = top.addChild("cube_r12", ModelPartBuilder.create().uv(104, 26).cuboid(-1.0f, -3.5f, -2.5f, 2.0f, 27.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -66.0f, 0.0f, -0.48f, -2.3562f, 0.0f));

		ModelPartData cube_r13 = top.addChild("cube_r13", ModelPartBuilder.create().uv(112, 26).cuboid(-1.0f, -3.5f, -2.5f, 2.0f, 19.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -66.0f, 0.0f, -0.829f, -0.7854f, 0.0f));

		ModelPartData cube_r14 = top.addChild("cube_r14", ModelPartBuilder.create().uv(120, 26).cuboid(-1.0f, -65.4f, -13.0779f, 2.0f, 11.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, 8.0f, 0.0f, 0.0f, -0.7854f, 0.0f));

		ModelPartData cube_r15 = top.addChild("cube_r15", ModelPartBuilder.create().uv(72, 44).cuboid(-8.0f, -20.8f, 8.5175f, 16.0f, 24.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -46.0f, 0.0f, 0.3491f, 1.5708f, 0.0f));

		ModelPartData cube_r16 = top.addChild("cube_r16", ModelPartBuilder.create().uv(72, 44).cuboid(-8.0f, -20.8f, 8.5175f, 16.0f, 24.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -46.0f, 0.0f, 0.3491f, 3.1416f, 0.0f));

		ModelPartData cube_r17 = top.addChild("cube_r17", ModelPartBuilder.create().uv(72, 44).cuboid(-8.0f, -20.8f, 8.5175f, 16.0f, 24.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -46.0f, 0.0f, 0.3491f, -1.5708f, 0.0f));

		ModelPartData cube_r18 = top.addChild("cube_r18", ModelPartBuilder.create().uv(72, 44).cuboid(-8.0f, -20.8f, 8.5175f, 16.0f, 24.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -46.0f, 0.0f, 0.3491f, 0.0f, 0.0f));

		ModelPartData body = rocket2.addChild("body",
		ModelPartBuilder.create().uv(62, 46).cuboid(4.0f, -32.0f, -10.0f, 0.0f, 8.0f, 1.0f, Dilation.NONE).uv(0, 89).cuboid(-10.0f, -9.0f, -10.0f, 20.0f, 8.0f, 0.0f, Dilation.NONE).uv(0, 69).cuboid(-10.0f, -9.0f, -10.0f, 0.0f, 8.0f, 20.0f, Dilation.NONE).uv(0, 89).cuboid(-10.0f, -9.0f, 10.0f, 20.0f, 8.0f, 0.0f, Dilation.NONE).uv(88, 0).cuboid(9.0f, -10.0f, -4.0f, 6.0f, 14.0f, 8.0f, Dilation.NONE).uv(0, 69).cuboid(10.0f, -9.0f, -10.0f, 0.0f, 8.0f, 20.0f, Dilation.NONE).uv(0, 78).cuboid(10.0f, -32.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(0, 78).cuboid(10.0f, -26.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(0, 98).cuboid(-10.0f, -32.0f, 10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(0, 98).cuboid(-10.0f, -26.0f, 10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(36, -18).cuboid(9.0f, -46.0f, -9.0f, 0.0f, 47.0f, 18.0f, Dilation.NONE).uv(36, 0).cuboid(-9.0f, -46.0f, 9.0f, 18.0f, 47.0f, 0.0f, Dilation.NONE).uv(0, 0)
		.cuboid(-9.0f, -46.0f, -9.0f, 18.0f, 47.0f, 0.0f, Dilation.NONE).uv(62, 53).cuboid(-9.0f, -46.0f, -9.0f, 2.0f, 47.0f, 2.0f, TRIM).uv(0, 101).cuboid(-10.0f, -26.0f, -10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(0, 101).cuboid(-10.0f, -32.0f, -10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(36, -18).mirrored().cuboid(-9.0f, -46.0f, -9.0f, 0.0f, 47.0f, 18.0f, Dilation.NONE).mirrored(false).uv(0, 78).cuboid(-10.0f, -26.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(0, 78).cuboid(-10.0f, -32.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(36, 47).cuboid(-6.0f, -34.0f, -10.0f, 12.0f, 12.0f, 1.0f, TRIM).uv(35, 60).cuboid(-4.0f, -24.0f, -10.0f, 8.0f, 0.0f, 1.0f, Dilation.NONE).uv(62, 46).cuboid(-4.0f, -32.0f, -10.0f, 0.0f, 8.0f, 1.0f, Dilation.NONE).uv(35, 60).cuboid(-4.0f, -32.0f, -10.0f, 8.0f, 0.0f, 1.0f, Dilation.NONE).uv(-18, 47).cuboid(-9.0f, 1.0f, -9.0f, 18.0f, 0.0f, 18.0f, Dilation.NONE).uv(-18, 47)
		.cuboid(-9.0f, -46.0f, -9.0f, 18.0f, 0.0f, 18.0f, Dilation.NONE),
		ModelTransform.pivot(0.0f, -8.0f, 0.0f));

		ModelPartData body_r1 = body.addChild("body_r1", ModelPartBuilder.create().uv(62, 53).cuboid(-1.0f, -23.5f, -1.0f, 2.0f, 47.0f, 2.0f, TRIM), ModelTransform.of(-8.0f, -22.5f, 8.0f, 0.0f, 1.5708f, 0.0f));

		ModelPartData body_r2 = body.addChild("body_r2", ModelPartBuilder.create().uv(62, 53).cuboid(-1.0f, -23.5f, -1.0f, 2.0f, 47.0f, 2.0f, TRIM), ModelTransform.of(8.0f, -22.5f, 8.0f, 0.0f, 3.1416f, 0.0f));

		ModelPartData body_r3 = body.addChild("body_r3", ModelPartBuilder.create().uv(62, 53).cuboid(-1.0f, -23.5f, -1.0f, 2.0f, 47.0f, 2.0f, TRIM), ModelTransform.of(8.0f, -22.5f, -8.0f, 0.0f, -1.5708f, 0.0f));

		ModelPartData cube_r19 = body.addChild("cube_r19", ModelPartBuilder.create().uv(88, 0).cuboid(-3.0f, -7.0f, -4.0f, 6.0f, 14.0f, 8.0f, Dilation.NONE), ModelTransform.of(0.0f, -3.0f, 12.0f, 0.0f, -1.5708f, 0.0f));

		ModelPartData cube_r20 = body.addChild("cube_r20", ModelPartBuilder.create().uv(88, 0).cuboid(-3.0f, -7.0f, -4.0f, 6.0f, 14.0f, 8.0f, Dilation.NONE), ModelTransform.of(-12.0f, -3.0f, 0.0f, 0.0f, 3.1416f, 0.0f));

		ModelPartData cube_r21 = body.addChild("cube_r21", ModelPartBuilder.create().uv(88, 0).cuboid(-3.0f, -7.0f, -4.0f, 6.0f, 14.0f, 8.0f, Dilation.NONE), ModelTransform.of(0.0f, -3.0f, -12.0f, 0.0f, 1.5708f, 0.0f));

		ModelPartData bottom = body.addChild("bottom", ModelPartBuilder.create().uv(0, 65).cuboid(-8.0f, 4.0f, 8.0f, 16.0f, 4.0f, 0.0f, Dilation.NONE).uv(-16, 72).cuboid(-8.0f, 4.0f, -8.0f, 16.0f, 0.0f, 16.0f, Dilation.NONE).uv(-16, 103).cuboid(-8.0f, 8.0f, -8.0f, 16.0f, 0.0f, 16.0f, Dilation.NONE).uv(0, 49).cuboid(-8.0f, 4.0f, -8.0f, 0.0f, 4.0f, 16.0f, Dilation.NONE).uv(0, 65).cuboid(-8.0f, 4.0f, -8.0f, 16.0f, 4.0f, 0.0f, Dilation.NONE).uv(0, 49).cuboid(8.0f, 4.0f, -8.0f, 0.0f, 4.0f, 16.0f, Dilation.NONE).uv(0, 69).cuboid(-6.0f, 1.0f, -6.0f, 12.0f, 3.0f, 0.0f, Dilation.NONE).uv(0, 57).cuboid(-6.0f, 1.0f, -6.0f, 0.0f, 3.0f, 12.0f, Dilation.NONE).uv(0, 57).cuboid(6.0f, 1.0f, -6.0f, 0.0f, 3.0f, 12.0f, Dilation.NONE).uv(0, 69).cuboid(-6.0f, 1.0f, 6.0f, 12.0f, 3.0f, 0.0f, Dilation.NONE), ModelTransform.pivot(0.0f, 0.0f, 0.0f));

		ModelPartData fins = rocket2.addChild("fins", ModelPartBuilder.create(), ModelTransform.pivot(0.0f, -8.0f, 0.0f));

		ModelPartData cube_r22 = fins.addChild("cube_r22", ModelPartBuilder.create().uv(72, 0).cuboid(-2.0f, 11.0f, 22.8284f, 4.0f, 22.0f, 4.0f, Dilation.NONE), ModelTransform.of(-1.0f, -24.0f, -1.0f, 0.0f, 0.7854f, 0.0f));

		ModelPartData cube_r23 = fins.addChild("cube_r23", ModelPartBuilder.create().uv(72, 0).cuboid(-0.5858f, 11.0f, 21.4142f, 4.0f, 22.0f, 4.0f, Dilation.NONE), ModelTransform.of(-1.0f, -24.0f, -1.0f, 0.0f, -0.7854f, 0.0f));

		ModelPartData cube_r24 = fins.addChild("cube_r24", ModelPartBuilder.create().uv(72, 0).cuboid(-2.0f, 11.0f, 20.0f, 4.0f, 22.0f, 4.0f, Dilation.NONE), ModelTransform.of(-1.0f, -24.0f, -1.0f, 0.0f, -2.3562f, 0.0f));

		ModelPartData cube_r25 = fins.addChild("cube_r25", ModelPartBuilder.create().uv(72, 0).cuboid(-3.4142f, 11.0f, 21.4142f, 4.0f, 22.0f, 4.0f, Dilation.NONE), ModelTransform.of(-1.0f, -24.0f, -1.0f, 0.0f, 2.3562f, 0.0f));

		ModelPartData cube_r26 = fins.addChild("cube_r26", ModelPartBuilder.create().uv(116, 0).cuboid(-1.0f, 4.25f, 13.0f, 2.0f, 13.0f, 2.0f, Dilation.NONE), ModelTransform.of(-1.0f, 9.0f, -1.0f, 1.1345f, -2.3562f, 0.0f));

		ModelPartData cube_r27 = fins.addChild("cube_r27", ModelPartBuilder.create().uv(116, 0).cuboid(-1.0f, 12.9801f, 1.507f, 2.0f, 13.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -18.0f, 1.0f, -2.0944f, -0.7854f, 3.1416f));

		ModelPartData cube_r28 = fins.addChild("cube_r28", ModelPartBuilder.create().uv(110, 46).cuboid(0.0f, 1.0f, 13.0f, 0.0f, 15.0f, 9.0f, Dilation.NONE), ModelTransform.of(-1.0f, 7.0f, -1.0f, 1.1345f, -2.3562f, 0.0f));

		ModelPartData cube_r29 = fins.addChild("cube_r29", ModelPartBuilder.create().uv(116, 0).cuboid(0.4142f, 11.6984f, 0.9094f, 2.0f, 13.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -18.0f, 1.0f, -2.0944f, 0.7854f, 3.1416f));

		ModelPartData cube_r30 = fins.addChild("cube_r30", ModelPartBuilder.create().uv(116, 0).cuboid(-1.0f, 4.25f, 13.0f, 2.0f, 13.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, 9.0f, -1.0f, 1.1345f, 2.3562f, 0.0f));

		ModelPartData cube_r31 = fins.addChild("cube_r31", ModelPartBuilder.create().uv(110, 46).cuboid(0.0f, 1.0f, 13.0f, 0.0f, 15.0f, 9.0f, Dilation.NONE), ModelTransform.of(1.0f, 7.0f, -1.0f, 1.1345f, 2.3562f, 0.0f));

		ModelPartData cube_r32 = fins.addChild("cube_r32", ModelPartBuilder.create().uv(116, 0).cuboid(-2.4142f, 11.6984f, 0.9094f, 2.0f, 13.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -18.0f, 1.0f, 1.0472f, -0.7854f, 0.0f));

		ModelPartData cube_r33 = fins.addChild("cube_r33", ModelPartBuilder.create().uv(110, 46).cuboid(0.0f, 1.0f, 13.0f, 0.0f, 15.0f, 9.0f, Dilation.NONE), ModelTransform.of(-1.0f, 7.0f, 1.0f, 1.1345f, -0.7854f, 0.0f));

		ModelPartData cube_r34 = fins.addChild("cube_r34", ModelPartBuilder.create().uv(116, 0).cuboid(-1.0f, 4.25f, 13.0f, 2.0f, 13.0f, 2.0f, Dilation.NONE), ModelTransform.of(-1.0f, 9.0f, 1.0f, 1.1345f, -0.7854f, 0.0f));

		ModelPartData cube_r35 = fins.addChild("cube_r35", ModelPartBuilder.create().uv(116, 0).cuboid(-1.0f, 10.4167f, 0.3117f, 2.0f, 13.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -18.0f, 1.0f, 1.0472f, 0.7854f, 0.0f));

		ModelPartData cube_r36 = fins.addChild("cube_r36", ModelPartBuilder.create().uv(110, 46).cuboid(0.0f, 1.0f, 13.0f, 0.0f, 15.0f, 9.0f, Dilation.NONE), ModelTransform.of(1.0f, 7.0f, 1.0f, 1.1345f, 0.7854f, 0.0f));

		ModelPartData cube_r37 = fins.addChild("cube_r37", ModelPartBuilder.create().uv(116, 0).cuboid(-1.0f, 4.25f, 13.0f, 2.0f, 13.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, 9.0f, 1.0f, 1.1345f, 0.7854f, 0.0f));
		return TexturedModelData.of(modelData, 128, 128);
	}

	public static TexturedModelData getTier3TexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData modelPartData = modelData.getRoot();
		ModelPartData rocket3 = modelPartData.addChild("main", ModelPartBuilder.create(), ModelTransform.pivot(0.0f, 25.0f, 0.0f));

		ModelPartData body = rocket3.addChild("body",
		ModelPartBuilder.create().uv(36, -18).cuboid(9.0f, -51.0f, -9.0f, 0.0f, 52.0f, 18.0f, Dilation.NONE).uv(0, 0).cuboid(-9.0f, -51.0f, -9.0f, 18.0f, 52.0f, 0.0f, Dilation.NONE).uv(80, 74).cuboid(-9.0f, -51.0f, -9.0f, 2.0f, 52.0f, 2.0f, TRIM).uv(36, 0).cuboid(-9.0f, -51.0f, 9.0f, 18.0f, 52.0f, 0.0f, Dilation.NONE).uv(36, -18).cuboid(-9.0f, -51.0f, -9.0f, 0.0f, 52.0f, 18.0f, Dilation.NONE).uv(-18, 99).cuboid(-9.0f, 1.0f, -9.0f, 18.0f, 0.0f, 18.0f, Dilation.NONE).uv(-18, 99).cuboid(-9.0f, -51.0f, -9.0f, 18.0f, 0.0f, 18.0f, Dilation.NONE).uv(0, 52).cuboid(-10.0f, -11.0f, -10.0f, 20.0f, 11.0f, 0.0f, Dilation.NONE).uv(0, 32).cuboid(10.0f, -11.0f, -10.0f, 0.0f, 11.0f, 20.0f, Dilation.NONE).uv(0, 52).cuboid(-10.0f, -11.0f, 10.0f, 20.0f, 11.0f, 0.0f, Dilation.NONE).uv(0, 32).cuboid(-10.0f, -11.0f, -10.0f, 0.0f, 11.0f, 20.0f, Dilation.NONE).uv(0, 65).cuboid(-10.0f, -26.0f, -10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(0, 65)
		.cuboid(-10.0f, -32.0f, -10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(0, 43).cuboid(-10.0f, -26.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(0, 43).cuboid(-10.0f, -32.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(88, 83).cuboid(-10.0f, -44.0f, -10.0f, 20.0f, 7.0f, 0.0f, Dilation.NONE).uv(88, 63).cuboid(-10.0f, -44.0f, -10.0f, 0.0f, 7.0f, 20.0f, Dilation.NONE).uv(40, 52).cuboid(-6.0f, -34.0f, -10.0f, 12.0f, 12.0f, 1.0f, TRIM).uv(0, 43).cuboid(10.0f, -32.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(0, 43).cuboid(10.0f, -26.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(88, 63).cuboid(10.0f, -44.0f, -10.0f, 0.0f, 7.0f, 20.0f, Dilation.NONE).uv(88, 83).cuboid(-10.0f, -44.0f, 10.0f, 20.0f, 7.0f, 0.0f, Dilation.NONE).uv(0, 63).cuboid(-10.0f, -32.0f, 10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(0, 63).cuboid(-10.0f, -26.0f, 10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(39, 65)
		.cuboid(-4.0f, -24.0f, -10.0f, 8.0f, 0.0f, 1.0f, Dilation.NONE).uv(66, 51).cuboid(-4.0f, -32.0f, -10.0f, 0.0f, 8.0f, 1.0f, Dilation.NONE).uv(39, 65).cuboid(-4.0f, -32.0f, -10.0f, 8.0f, 0.0f, 1.0f, Dilation.NONE).uv(66, 51).cuboid(4.0f, -32.0f, -10.0f, 0.0f, 8.0f, 1.0f, Dilation.NONE),
		ModelTransform.pivot(0.0f, -9.0f, 0.0f));

		ModelPartData cube_r1 = body.addChild("cube_r1", ModelPartBuilder.create().uv(96, 9).cuboid(-15.0f, -7.0f, -4.0f, 6.0f, 14.0f, 8.0f, Dilation.NONE), ModelTransform.of(0.0f, -3.0f, 0.0f, 0.0f, 1.5708f, 0.0f));

		ModelPartData cube_r2 = body.addChild("cube_r2", ModelPartBuilder.create().uv(96, 9).cuboid(-15.0f, -7.0f, -4.0f, 6.0f, 14.0f, 8.0f, Dilation.NONE), ModelTransform.of(0.0f, -3.0f, 0.0f, 0.0f, -1.5708f, 0.0f));

		ModelPartData body_r1 = body.addChild("body_r1", ModelPartBuilder.create().uv(80, 74).cuboid(-1.0f, -26.0f, -1.0f, 2.0f, 52.0f, 2.0f, TRIM), ModelTransform.of(-8.0f, -25.0f, 8.0f, 0.0f, 1.5708f, 0.0f));

		ModelPartData body_r2 = body.addChild("body_r2", ModelPartBuilder.create().uv(80, 74).cuboid(-1.0f, -26.0f, -1.0f, 2.0f, 52.0f, 2.0f, TRIM), ModelTransform.of(8.0f, -25.0f, 8.0f, 0.0f, 3.1416f, 0.0f));

		ModelPartData body_r3 = body.addChild("body_r3", ModelPartBuilder.create().uv(80, 74).cuboid(-1.0f, -26.0f, -1.0f, 2.0f, 52.0f, 2.0f, TRIM), ModelTransform.of(8.0f, -25.0f, -8.0f, 0.0f, -1.5708f, 0.0f));

		ModelPartData bottom = rocket3.addChild("bottom", ModelPartBuilder.create().uv(0, 117).cuboid(-7.0f, -12.0f, -7.0f, 14.0f, 3.0f, 0.0f, Dilation.NONE).uv(0, 103).cuboid(-7.0f, -12.0f, -7.0f, 0.0f, 3.0f, 14.0f, Dilation.NONE).uv(0, 117).cuboid(-7.0f, -12.0f, 7.0f, 14.0f, 3.0f, 0.0f, Dilation.NONE).uv(0, 103).cuboid(7.0f, -12.0f, -7.0f, 0.0f, 3.0f, 14.0f, Dilation.NONE).uv(18, 92).cuboid(-9.0f, -9.0f, -9.0f, 18.0f, 0.0f, 18.0f, Dilation.NONE).uv(0, 120).cuboid(-9.0f, -9.0f, -9.0f, 18.0f, 4.0f, 0.0f, Dilation.NONE).uv(0, 102).cuboid(9.0f, -9.0f, -9.0f, 0.0f, 4.0f, 18.0f, Dilation.NONE).uv(0, 102).cuboid(-9.0f, -9.0f, -9.0f, 0.0f, 4.0f, 18.0f, Dilation.NONE).uv(0, 120).cuboid(-9.0f, -9.0f, 9.0f, 18.0f, 4.0f, 0.0f, Dilation.NONE).uv(18, 110).cuboid(-9.0f, -5.0f, -9.0f, 18.0f, 0.0f, 18.0f, Dilation.NONE), ModelTransform.pivot(0.0f, 4.0f, 0.0f));

		ModelPartData top = rocket3.addChild("top", ModelPartBuilder.create().uv(72, 18).cuboid(-1.0f, -1.5f, -1.0f, 2.0f, 14.0f, 2.0f, Dilation.NONE).uv(16, 87).cuboid(-2.0f, -5.5f, -2.0f, 4.0f, 4.0f, 4.0f, Dilation.NONE).uv(0, 43).cuboid(10.0f, 41.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(0, 63).cuboid(-10.0f, 41.0f, -10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(0, 63).cuboid(-10.0f, 41.0f, 10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(0, 43).cuboid(-10.0f, 41.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(52, 67).cuboid(-5.0f, 26.0f, 6.0f, 10.0f, 9.0f, 0.0f, Dilation.NONE).uv(52, 57).cuboid(-6.0f, 26.0f, -5.0f, 0.0f, 9.0f, 10.0f, Dilation.NONE).uv(52, 67).cuboid(-5.0f, 26.0f, -6.0f, 10.0f, 9.0f, 0.0f, Dilation.NONE).uv(52, 57).cuboid(6.0f, 26.0f, -5.0f, 0.0f, 9.0f, 10.0f, Dilation.NONE), ModelTransform.pivot(0.0f, -102.5f, 0.0f));

		ModelPartData cube_r3 = top.addChild("cube_r3", ModelPartBuilder.create().uv(16, 67).cuboid(0.0f, -10.0f, -5.0f, 0.0f, 10.0f, 10.0f, Dilation.NONE), ModelTransform.of(-6.0f, 26.0f, 0.0f, 0.0f, 0.0f, 0.3491f));

		ModelPartData cube_r4 = top.addChild("cube_r4", ModelPartBuilder.create().uv(16, 67).cuboid(0.0f, -10.0f, -5.0f, 0.0f, 10.0f, 10.0f, Dilation.NONE), ModelTransform.of(6.0f, 26.0f, 0.0f, 0.0f, 0.0f, -0.3491f));

		ModelPartData cube_r5 = top.addChild("cube_r5", ModelPartBuilder.create().uv(16, 77).cuboid(-5.0f, -10.0f, 0.0f, 10.0f, 10.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, 26.0f, -6.0f, -0.3491f, 0.0f, 0.0f));

		ModelPartData cube_r6 = top.addChild("cube_r6", ModelPartBuilder.create().uv(16, 77).cuboid(-5.0f, -10.0f, 0.0f, 10.0f, 10.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, 26.0f, 6.0f, 0.3491f, 0.0f, 0.0f));

		ModelPartData body_r4 = top.addChild("body_r4", ModelPartBuilder.create().uv(16, 67).cuboid(-9.0f, -10.0f, 0.25f, 18.0f, 10.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, 42.5f, -9.3f, -0.3491f, 0.0f, 0.0f));

		ModelPartData body_r5 = top.addChild("body_r5", ModelPartBuilder.create().uv(16, 49).cuboid(0.0f, -10.0f, -9.0f, 0.0f, 10.0f, 18.0f, Dilation.NONE), ModelTransform.of(-9.0f, 42.5f, 0.0f, 0.0f, 0.0f, 0.3491f));

		ModelPartData body_r6 = top.addChild("body_r6", ModelPartBuilder.create().uv(16, 67).cuboid(-9.0f, -10.0f, 0.0f, 18.0f, 10.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, 42.5f, 9.0f, 0.3491f, 0.0f, 0.0f));

		ModelPartData body_r7 = top.addChild("body_r7", ModelPartBuilder.create().uv(16, 49).cuboid(0.0f, -10.0f, -9.0f, 0.0f, 10.0f, 18.0f, Dilation.NONE), ModelTransform.of(9.0f, 42.5f, -0.3f, 0.0f, 0.0f, -0.3491f));

		ModelPartData body_r8 = top.addChild("body_r8", ModelPartBuilder.create().uv(98, 31).cuboid(-1.0f, -16.0f, -2.0607f, 2.0f, 16.0f, 2.0f, Dilation.NONE), ModelTransform.of(-6.4571f, 26.5f, 6.4571f, 0.4363f, -0.7854f, 0.0f));

		ModelPartData body_r9 = top.addChild("body_r9", ModelPartBuilder.create().uv(76, 54).cuboid(-1.0f, -0.5f, 0.0f, 2.0f, 8.0f, 2.0f, Dilation.NONE), ModelTransform.of(-5.0f, 27.0f, 5.0f, 0.0f, -0.7854f, 0.0f));

		ModelPartData body_r10 = top.addChild("body_r10", ModelPartBuilder.create().uv(98, 31).cuboid(-1.0f, -16.0f, 0.0607f, 2.0f, 16.0f, 2.0f, Dilation.NONE), ModelTransform.of(-6.4571f, 26.5f, -6.4571f, -0.4363f, 0.7854f, 0.0f));

		ModelPartData body_r11 = top.addChild("body_r11", ModelPartBuilder.create().uv(76, 54).cuboid(-1.0f, -0.5f, -2.0f, 2.0f, 8.0f, 2.0f, Dilation.NONE), ModelTransform.of(-5.0f, 27.0f, -5.0f, 0.0f, 0.7854f, 0.0f));

		ModelPartData body_r12 = top.addChild("body_r12", ModelPartBuilder.create().uv(98, 31).cuboid(-2.0607f, -16.0f, -1.0f, 2.0f, 16.0f, 2.0f, Dilation.NONE), ModelTransform.of(6.4571f, 26.5f, -6.4571f, -0.3999f, 0.6956f, -0.583f));

		ModelPartData body_r13 = top.addChild("body_r13", ModelPartBuilder.create().uv(76, 54).cuboid(0.0f, -0.5f, -1.0f, 2.0f, 8.0f, 2.0f, Dilation.NONE), ModelTransform.of(5.0f, 27.0f, -5.0f, 0.0f, 0.7854f, 0.0f));

		ModelPartData body_r14 = top.addChild("body_r14", ModelPartBuilder.create().uv(98, 31).cuboid(-2.0607f, -16.0f, -1.0f, 2.0f, 16.0f, 2.0f, Dilation.NONE), ModelTransform.of(6.4571f, 26.5f, 6.4571f, 0.3999f, -0.6956f, -0.583f));

		ModelPartData body_r15 = top.addChild("body_r15", ModelPartBuilder.create().uv(76, 54).cuboid(0.0f, -0.5f, -1.0f, 2.0f, 8.0f, 2.0f, Dilation.NONE), ModelTransform.of(5.0f, 27.0f, 5.0f, 0.0f, -0.7854f, 0.0f));

		ModelPartData body_r16 = top.addChild("body_r16", ModelPartBuilder.create().uv(68, 54).cuboid(-1.0f, -10.0f, -1.0f, 2.0f, 9.0f, 2.0f, Dilation.NONE), ModelTransform.of(9.0f, 42.5f, -9.0f, -0.4326f, 0.678f, -0.6346f));

		ModelPartData body_r17 = top.addChild("body_r17", ModelPartBuilder.create().uv(68, 54).cuboid(-1.0f, -10.0f, -1.0f, 2.0f, 9.0f, 2.0f, Dilation.NONE), ModelTransform.of(-9.0f, 42.5f, -9.0f, -0.48f, 0.7854f, 0.0f));

		ModelPartData body_r18 = top.addChild("body_r18", ModelPartBuilder.create().uv(68, 54).cuboid(-1.0f, -10.0f, -1.0f, 2.0f, 9.0f, 2.0f, Dilation.NONE), ModelTransform.of(-9.0f, 42.5f, 9.0f, 0.4326f, 0.678f, 0.6346f));

		ModelPartData cube_r7 = top.addChild("cube_r7", ModelPartBuilder.create().uv(80, 17).cuboid(-2.0f, -6.5f, -2.0f, 4.0f, 2.0f, 4.0f, Dilation.NONE).uv(80, 0).cuboid(-3.0f, -1.5f, -3.0f, 6.0f, 11.0f, 6.0f, Dilation.NONE).uv(80, 17).cuboid(-2.0f, -3.5f, -2.0f, 4.0f, 2.0f, 4.0f, Dilation.NONE), ModelTransform.of(0.0f, 12.0f, 0.0f, 0.0f, -0.7854f, 0.0f));

		ModelPartData body_r19 = top.addChild("body_r19", ModelPartBuilder.create().uv(68, 54).cuboid(-1.0f, -10.0f, -1.0f, 2.0f, 9.0f, 2.0f, Dilation.NONE), ModelTransform.of(9.0f, 42.5f, 9.0f, 0.48f, 0.7854f, 0.0f));

		ModelPartData fins = rocket3.addChild("fins", ModelPartBuilder.create(), ModelTransform.pivot(0.0f, -10.0f, 0.0f));

		ModelPartData cube_r8 = fins.addChild("cube_r8", ModelPartBuilder.create().uv(0, 67).cuboid(-2.0f, 5.0f, 23.8284f, 4.0f, 28.0f, 4.0f, Dilation.NONE), ModelTransform.of(-1.0f, -24.0f, -1.0f, 0.0f, 0.7854f, 0.0f));

		ModelPartData cube_r9 = fins.addChild("cube_r9", ModelPartBuilder.create().uv(0, 67).cuboid(-0.5858f, 5.0f, 22.4142f, 4.0f, 28.0f, 4.0f, Dilation.NONE), ModelTransform.of(-1.0f, -24.0f, -1.0f, 0.0f, -0.7854f, 0.0f));

		ModelPartData cube_r10 = fins.addChild("cube_r10", ModelPartBuilder.create().uv(0, 67).cuboid(-2.0f, 5.0f, 21.0f, 4.0f, 28.0f, 4.0f, Dilation.NONE), ModelTransform.of(-1.0f, -24.0f, -1.0f, 0.0f, -2.3562f, 0.0f));

		ModelPartData cube_r11 = fins.addChild("cube_r11", ModelPartBuilder.create().uv(0, 67).cuboid(-3.4142f, 5.0f, 22.4142f, 4.0f, 28.0f, 4.0f, Dilation.NONE), ModelTransform.of(-1.0f, -24.0f, -1.0f, 0.0f, 2.3562f, 0.0f));

		ModelPartData cube_r12 = fins.addChild("cube_r12", ModelPartBuilder.create().uv(72, 21).cuboid(0.0f, 4.9167f, -0.6883f, 0.0f, 20.0f, 13.0f, Dilation.NONE), ModelTransform.of(1.0f, -10.0f, 1.0f, 1.0472f, 0.7854f, 0.0f));

		ModelPartData cube_r13 = fins.addChild("cube_r13", ModelPartBuilder.create().uv(72, 21).cuboid(1.4142f, 6.1984f, -0.0906f, 0.0f, 20.0f, 13.0f, Dilation.NONE), ModelTransform.of(1.0f, -10.0f, 1.0f, -2.0944f, 0.7854f, 3.1416f));

		ModelPartData cube_r14 = fins.addChild("cube_r14", ModelPartBuilder.create().uv(72, 21).cuboid(0.0f, 7.4801f, 0.507f, 0.0f, 20.0f, 13.0f, Dilation.NONE), ModelTransform.of(1.0f, -10.0f, 1.0f, -2.0944f, -0.7854f, 3.1416f));

		ModelPartData cube_r15 = fins.addChild("cube_r15", ModelPartBuilder.create().uv(72, 21).cuboid(-1.4142f, 6.1984f, -0.0906f, 0.0f, 20.0f, 13.0f, Dilation.NONE), ModelTransform.of(1.0f, -10.0f, 1.0f, 1.0472f, -0.7854f, 0.0f));

		ModelPartData cube_r16 = fins.addChild("cube_r16", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 12.9801f, 1.507f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -7.0f, 1.0f, -2.0944f, -0.7854f, 3.1416f));

		ModelPartData cube_r17 = fins.addChild("cube_r17", ModelPartBuilder.create().uv(72, 0).cuboid(-2.4142f, 11.6984f, 0.9094f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -7.0f, 1.0f, 1.0472f, -0.7854f, 0.0f));

		ModelPartData cube_r18 = fins.addChild("cube_r18", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 10.4167f, 0.3117f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -7.0f, 1.0f, 1.0472f, 0.7854f, 0.0f));

		ModelPartData cube_r19 = fins.addChild("cube_r19", ModelPartBuilder.create().uv(72, 0).cuboid(0.4142f, 11.6984f, 0.9094f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -7.0f, 1.0f, -2.0944f, 0.7854f, 3.1416f));

		ModelPartData cube_r20 = fins.addChild("cube_r20", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 10.4167f, 0.3117f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -15.0f, 1.0f, 1.0472f, 0.7854f, 0.0f));

		ModelPartData cube_r21 = fins.addChild("cube_r21", ModelPartBuilder.create().uv(72, 0).cuboid(-2.4142f, 11.6984f, 0.9094f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -15.0f, 1.0f, 1.0472f, -0.7854f, 0.0f));

		ModelPartData cube_r22 = fins.addChild("cube_r22", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 12.9801f, 1.507f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -15.0f, 1.0f, -2.0944f, -0.7854f, 3.1416f));

		ModelPartData cube_r23 = fins.addChild("cube_r23", ModelPartBuilder.create().uv(72, 0).cuboid(0.4142f, 11.6984f, 0.9094f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -15.0f, 1.0f, -2.0944f, 0.7854f, 3.1416f));

		ModelPartData cube_r24 = fins.addChild("cube_r24", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 12.9801f, 1.507f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -23.0f, 1.0f, -2.0944f, -0.7854f, 3.1416f));

		ModelPartData cube_r25 = fins.addChild("cube_r25", ModelPartBuilder.create().uv(72, 0).cuboid(0.4142f, 11.6984f, 0.9094f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -23.0f, 1.0f, -2.0944f, 0.7854f, 3.1416f));

		ModelPartData cube_r26 = fins.addChild("cube_r26", ModelPartBuilder.create().uv(72, 0).cuboid(-2.4142f, 11.6984f, 0.9094f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -23.0f, 1.0f, 1.0472f, -0.7854f, 0.0f));

		ModelPartData cube_r27 = fins.addChild("cube_r27", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 10.4167f, 0.3117f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(1.0f, -23.0f, 1.0f, 1.0472f, 0.7854f, 0.0f));

		ModelPartData boosters = rocket3.addChild("boosters", ModelPartBuilder.create().uv(104, 90).cuboid(-19.0f, -39.0f, -3.0f, 6.0f, 6.0f, 6.0f, Dilation.NONE).uv(96, 49).mirrored().cuboid(-20.0f, -33.0f, -4.0f, 8.0f, 26.0f, 8.0f, Dilation.NONE).mirrored(false).uv(32, 79).mirrored().cuboid(-20.0f, -5.0f, -4.0f, 8.0f, 5.0f, 8.0f, Dilation.NONE).mirrored(false).uv(72, 64).mirrored().cuboid(-19.0f, -7.0f, -3.0f, 6.0f, 2.0f, 6.0f, Dilation.NONE).mirrored(false).uv(110, 32).cuboid(-12.0f, -17.0f, -2.0f, 2.0f, 4.0f, 4.0f, Dilation.NONE).uv(110, 32).cuboid(-12.0f, -27.0f, -2.0f, 2.0f, 4.0f, 4.0f, Dilation.NONE).uv(104, 90).cuboid(11.0f, -39.0f, -3.0f, 6.0f, 6.0f, 6.0f, Dilation.NONE).uv(96, 49).cuboid(10.0f, -33.0f, -4.0f, 8.0f, 26.0f, 8.0f, Dilation.NONE).uv(72, 64).cuboid(11.0f, -7.0f, -3.0f, 6.0f, 2.0f, 6.0f, Dilation.NONE).uv(32, 79).cuboid(10.0f, -5.0f, -4.0f, 8.0f, 5.0f, 8.0f, Dilation.NONE).uv(110, 32)
		.cuboid(8.0f, -27.0f, -2.0f, 2.0f, 4.0f, 4.0f, Dilation.NONE).uv(110, 32).cuboid(8.0f, -17.0f, -2.0f, 2.0f, 4.0f, 4.0f, Dilation.NONE), ModelTransform.pivot(1.0f, -3.0f, 0.0f));
		return TexturedModelData.of(modelData, 128, 128);
	}

	public static TexturedModelData getTier4TexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData modelPartData = modelData.getRoot();
		ModelPartData rocket = modelPartData.addChild("main",
		ModelPartBuilder.create().uv(88, 80).cuboid(10.0f, -28.0f, -10.0f, 0.0f, 8.0f, 20.0f, Dilation.NONE).uv(88, 100).cuboid(-10.0f, -28.0f, 10.0f, 20.0f, 8.0f, 0.0f, Dilation.NONE).uv(88, 80).cuboid(-10.0f, -28.0f, -10.0f, 0.0f, 8.0f, 20.0f, Dilation.NONE).uv(88, 100).cuboid(-10.0f, -28.0f, -10.0f, 20.0f, 8.0f, 0.0f, Dilation.NONE).uv(88, 115).cuboid(-10.0f, -38.0f, -10.0f, 20.0f, 7.0f, 0.0f, Dilation.NONE).uv(88, 95).cuboid(10.0f, -38.0f, -10.0f, 0.0f, 7.0f, 20.0f, Dilation.NONE).uv(88, 115).cuboid(-10.0f, -38.0f, 10.0f, 20.0f, 7.0f, 0.0f, Dilation.NONE).uv(88, 95).cuboid(-10.0f, -38.0f, -10.0f, 0.0f, 7.0f, 20.0f, Dilation.NONE).uv(88, 108).cuboid(-10.0f, -63.0f, -10.0f, 20.0f, 7.0f, 0.0f, Dilation.NONE).uv(88, 88).cuboid(10.0f, -63.0f, -10.0f, 0.0f, 7.0f, 20.0f, Dilation.NONE).uv(88, 108).cuboid(-10.0f, -63.0f, 10.0f, 20.0f, 7.0f, 0.0f, Dilation.NONE).uv(88, 88).cuboid(-10.0f, -63.0f, -10.0f, 0.0f, 7.0f, 20.0f, Dilation.NONE),
		ModelTransform.pivot(0.0f, 24.0f, 0.0f));

		// Pivots kept near body so boosters sit against the hull (strut UVs also painted opaque).
		ModelPartData side_booster_right = rocket.addChild("side_booster_right", ModelPartBuilder.create().uv(104, 16).cuboid(-18.0f, -56.0f, -3.0f, 6.0f, 6.0f, 6.0f, Dilation.NONE).uv(96, 28).mirrored().cuboid(-19.0f, -50.0f, -4.0f, 8.0f, 35.0f, 8.0f, Dilation.NONE).mirrored(false).uv(16, 115).mirrored().cuboid(-19.0f, -13.0f, -4.0f, 8.0f, 5.0f, 8.0f, Dilation.NONE).mirrored(false).uv(72, 30).mirrored().cuboid(-18.0f, -15.0f, -3.0f, 6.0f, 2.0f, 6.0f, Dilation.NONE).mirrored(false), ModelTransform.pivot(0.0f, 0.0f, 0.0f));

		ModelPartData side_booster_left = rocket.addChild("side_booster_left", ModelPartBuilder.create().uv(104, 16).cuboid(11.0f, -56.0f, -3.0f, 6.0f, 6.0f, 6.0f, Dilation.NONE).uv(96, 28).cuboid(10.0f, -50.0f, -4.0f, 8.0f, 35.0f, 8.0f, Dilation.NONE).uv(72, 30).cuboid(11.0f, -15.0f, -3.0f, 6.0f, 2.0f, 6.0f, Dilation.NONE).uv(16, 115).cuboid(10.0f, -13.0f, -4.0f, 8.0f, 5.0f, 8.0f, Dilation.NONE), ModelTransform.pivot(0.0f, 0.0f, 0.0f));

		ModelPartData cube_r1 = side_booster_left.addChild("cube_r1", ModelPartBuilder.create().uv(102, 124).cuboid(0.844f, -11.3692f, -1.0f, 11.0f, 2.0f, 2.0f, Dilation.NONE).uv(102, 124).cuboid(-7.6412f, -19.8544f, -1.0f, 11.0f, 2.0f, 2.0f, Dilation.NONE).uv(82, 85).cuboid(-5.3778f, -18.591f, 0.0f, 23.0f, 15.0f, 0.0f, Dilation.NONE).uv(102, 124).cuboid(8.6222f, -3.591f, -1.0f, 11.0f, 2.0f, 2.0f, Dilation.NONE), ModelTransform.of(-5.0f, -31.75f, 0.0f, 0.0f, 0.0f, 0.7854f));

		ModelPartData cube_r2 = side_booster_left.addChild("cube_r2", ModelPartBuilder.create().uv(102, 124).cuboid(-11.844f, -11.3692f, -1.0f, 11.0f, 2.0f, 2.0f, Dilation.NONE).uv(102, 124).cuboid(-3.3588f, -19.8544f, -1.0f, 11.0f, 2.0f, 2.0f, Dilation.NONE).uv(82, 85).mirrored().cuboid(-17.6222f, -18.591f, 0.05f, 23.0f, 15.0f, 0.0f, Dilation.NONE).mirrored(false).uv(102, 124).cuboid(-19.6222f, -3.591f, -1.0f, 11.0f, 2.0f, 2.0f, Dilation.NONE), ModelTransform.of(-5.0f, -31.75f, 0.0f, 0.0f, 0.0f, -0.7854f));

		ModelPartData main = rocket.addChild("main", ModelPartBuilder.create().uv(36, -18).cuboid(-9.0f, -74.0f, -9.0f, 0.0f, 59.0f, 18.0f, Dilation.NONE).uv(36, -18).cuboid(9.0f, -74.0f, -9.0f, 0.0f, 59.0f, 18.0f, Dilation.NONE).uv(36, 0).cuboid(-9.0f, -74.0f, 9.0f, 18.0f, 59.0f, 0.0f, Dilation.NONE).uv(0, 0).cuboid(-9.0f, -74.0f, -9.0f, 18.0f, 59.0f, 0.0f, Dilation.NONE).uv(73, 67).cuboid(-9.0f, -74.0f, -9.0f, 2.0f, 59.0f, 2.0f, TRIM).uv(75, 69).cuboid(-9.0f, -74.0f, -1.0f, 2.0f, 59.0f, 0.0f, Dilation.NONE).uv(75, 69).cuboid(7.0f, -74.0f, 1.0f, 2.0f, 59.0f, 0.0f, Dilation.NONE).uv(75, 69).cuboid(7.0f, -74.0f, -1.0f, 2.0f, 59.0f, 0.0f, Dilation.NONE).uv(75, 69).cuboid(-9.0f, -74.0f, 1.0f, 2.0f, 59.0f, 0.0f, Dilation.NONE).uv(-18, 59).cuboid(-9.0f, -15.0f, -9.0f, 18.0f, 0.0f, 18.0f, Dilation.NONE).uv(-18, 59).cuboid(-9.0f, -73.0f, -9.0f, 18.0f, 0.0f, 18.0f, Dilation.NONE).uv(35, 72)
		.cuboid(-4.0f, -52.0f, -10.0f, 8.0f, 0.0f, 1.0f, Dilation.NONE).uv(35, 72).cuboid(-4.0f, -44.0f, -10.0f, 8.0f, 0.0f, 1.0f, Dilation.NONE).uv(62, 58).cuboid(-4.0f, -52.0f, -10.0f, 0.0f, 8.0f, 1.0f, Dilation.NONE).uv(36, 59).cuboid(-6.0f, -54.0f, -10.0f, 12.0f, 12.0f, 1.0f, TRIM).uv(62, 58).cuboid(4.0f, -52.0f, -10.0f, 0.0f, 8.0f, 1.0f, Dilation.NONE), ModelTransform.pivot(0.0f, 0.0f, 0.0f));

		ModelPartData main_r1 = main.addChild("main_r1", ModelPartBuilder.create().uv(73, 67).cuboid(-1.0f, -29.5f, -1.0f, 2.0f, 59.0f, 2.0f, TRIM), ModelTransform.of(-8.0f, -44.5f, 8.0f, 0.0f, 1.5708f, 0.0f));

		ModelPartData main_r2 = main.addChild("main_r2", ModelPartBuilder.create().uv(73, 67).cuboid(-1.0f, -29.5f, -1.0f, 2.0f, 59.0f, 2.0f, TRIM), ModelTransform.of(8.0f, -44.5f, 8.0f, 0.0f, 3.1416f, 0.0f));

		ModelPartData main_r3 = main.addChild("main_r3", ModelPartBuilder.create().uv(73, 67).cuboid(-1.0f, -29.5f, -1.0f, 2.0f, 59.0f, 2.0f, TRIM), ModelTransform.of(8.0f, -44.5f, -8.0f, 0.0f, -1.5708f, 0.0f));

		ModelPartData main_r4 = main.addChild("main_r4", ModelPartBuilder.create().uv(75, 69).cuboid(-1.0f, -29.5f, -14.0f, 2.0f, 59.0f, 0.0f, Dilation.NONE).uv(75, 69).cuboid(-1.0f, -29.5f, 0.0f, 2.0f, 59.0f, 0.0f, Dilation.NONE), ModelTransform.of(-7.0f, -44.5f, 0.0f, 0.0f, -1.5708f, 0.0f));

		ModelPartData fins = main.addChild("fins", ModelPartBuilder.create(), ModelTransform.pivot(-2.0f, -8.0f, -2.0f));

		ModelPartData pyramid = main.addChild("pyramid", ModelPartBuilder.create().uv(73, 29).cuboid(-6.0f, -77.5f, -5.0f, 0.0f, 9.0f, 10.0f, Dilation.NONE).uv(73, 29).cuboid(6.0f, -77.5f, -5.0f, 0.0f, 9.0f, 10.0f, Dilation.NONE).uv(88, 102).cuboid(10.0f, -58.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(88, 102).cuboid(-10.0f, -58.0f, -10.0f, 0.0f, 2.0f, 20.0f, Dilation.NONE).uv(88, 122).cuboid(-10.0f, -58.0f, 10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE).uv(88, 122).cuboid(-10.0f, -58.0f, -10.0f, 20.0f, 2.0f, 0.0f, Dilation.NONE), ModelTransform.pivot(0.0f, -17.0f, 0.0f));

		ModelPartData cube_r3 = pyramid.addChild("cube_r3", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 2.6076f, -3.171f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -93.0f, 0.0f, -0.3491f, 0.7854f, 0.0f));

		ModelPartData cube_r4 = pyramid.addChild("cube_r4", ModelPartBuilder.create().uv(27, 77).cuboid(-8.0f, -21.5488f, 8.7536f, 16.0f, 12.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -66.0f, 0.0f, -2.8798f, -1.5708f, 3.1416f));

		ModelPartData cube_r5 = pyramid.addChild("cube_r5", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 2.6076f, -3.171f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -93.0f, 0.0f, -0.3491f, 2.3562f, 0.0f));

		ModelPartData cube_r6 = pyramid.addChild("cube_r6", ModelPartBuilder.create().uv(27, 77).cuboid(-8.0f, -21.5488f, 8.7536f, 16.0f, 12.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -66.0f, 0.0f, -2.8798f, 3.1416f, 3.1416f));

		ModelPartData cube_r7 = pyramid.addChild("cube_r7", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 2.6076f, -3.171f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -93.0f, 0.0f, -0.3491f, -2.3562f, 0.0f));

		ModelPartData cube_r8 = pyramid.addChild("cube_r8", ModelPartBuilder.create().uv(27, 77).cuboid(-8.0f, -21.5488f, 8.7536f, 16.0f, 12.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -66.0f, 0.0f, -2.8798f, 1.5708f, 3.1416f));

		ModelPartData cube_r9 = pyramid.addChild("cube_r9", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 0.01f, 0.0027f, 2.0f, 10.0f, 2.0f, Dilation.NONE), ModelTransform.of(6.3647f, -77.5491f, 4.9353f, 0.0f, -0.7854f, 0.0f));

		ModelPartData cube_r10 = pyramid.addChild("cube_r10", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 0.01f, 0.0027f, 2.0f, 10.0f, 2.0f, Dilation.NONE), ModelTransform.of(6.3647f, -77.5491f, -6.3647f, 0.0f, -0.7854f, 0.0f));

		ModelPartData cube_r11 = pyramid.addChild("cube_r11", ModelPartBuilder.create().uv(72, 0).cuboid(-1.02f, 0.01f, 0.0027f, 2.0f, 10.0f, 2.0f, Dilation.NONE), ModelTransform.of(-4.9353f, -77.5491f, -6.3647f, 0.0f, -0.7854f, 0.0f));

		ModelPartData cube_r12 = pyramid.addChild("cube_r12", ModelPartBuilder.create().uv(73, 29).cuboid(-6.0f, -4.5f, -5.0f, 0.0f, 9.0f, 10.0f, Dilation.NONE).uv(73, 29).cuboid(6.0f, -4.5f, -5.0f, 0.0f, 9.0f, 10.0f, Dilation.NONE), ModelTransform.of(0.0f, -73.0f, 0.0f, 0.0f, -1.5708f, 0.0f));

		ModelPartData cube_r13 = pyramid.addChild("cube_r13", ModelPartBuilder.create().uv(72, 0).cuboid(-1.02f, 0.01f, 0.0027f, 2.0f, 10.0f, 2.0f, Dilation.NONE), ModelTransform.of(-4.9353f, -77.5491f, 4.9353f, 0.0f, -0.7854f, 0.0f));

		ModelPartData cube_r14 = pyramid.addChild("cube_r14", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 2.6076f, -3.171f, 2.0f, 15.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -93.0f, 0.0f, -0.3491f, -0.7854f, 0.0f));

		ModelPartData cube_r15 = pyramid.addChild("cube_r15", ModelPartBuilder.create().uv(27, 77).cuboid(-8.0f, -21.5488f, 8.7536f, 16.0f, 12.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -66.0f, 0.0f, -2.8798f, 0.0f, 3.1416f));

		ModelPartData cube_r16 = pyramid.addChild("cube_r16", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 17.6076f, -3.171f, 2.0f, 12.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -84.0f, 0.0f, -0.3491f, -2.3562f, 0.0f));

		ModelPartData cube_r17 = pyramid.addChild("cube_r17", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 17.6076f, -3.171f, 2.0f, 12.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -84.0f, 0.0f, -0.3491f, 2.3562f, 0.0f));

		ModelPartData cube_r18 = pyramid.addChild("cube_r18", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 17.6076f, -3.171f, 2.0f, 12.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -84.0f, 0.0f, -0.3491f, -0.7854f, 0.0f));

		ModelPartData cube_r19 = pyramid.addChild("cube_r19", ModelPartBuilder.create().uv(72, 0).cuboid(-1.0f, 17.6076f, -3.171f, 2.0f, 12.0f, 2.0f, Dilation.NONE), ModelTransform.of(0.0f, -84.0f, 0.0f, -0.3491f, 0.7854f, 0.0f));

		ModelPartData cube_r20 = pyramid.addChild("cube_r20", ModelPartBuilder.create().uv(27, 89).cuboid(-8.0f, -9.5488f, 8.7536f, 16.0f, 12.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -57.0f, 0.0f, -2.8798f, -1.5708f, 3.1416f));

		ModelPartData cube_r21 = pyramid.addChild("cube_r21", ModelPartBuilder.create().uv(27, 89).cuboid(-8.0f, -9.5488f, 8.7536f, 16.0f, 12.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -57.0f, 0.0f, -2.8798f, 1.5708f, 3.1416f));

		ModelPartData cube_r22 = pyramid.addChild("cube_r22", ModelPartBuilder.create().uv(27, 89).cuboid(-8.0f, -9.5488f, 8.7536f, 16.0f, 12.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -57.0f, 0.0f, -2.8798f, 3.1416f, 3.1416f));

		ModelPartData cube_r23 = pyramid.addChild("cube_r23", ModelPartBuilder.create().uv(27, 89).cuboid(-8.0f, -9.5488f, 8.7536f, 16.0f, 12.0f, 0.0f, Dilation.NONE), ModelTransform.of(0.0f, -57.0f, 0.0f, -2.8798f, 0.0f, 3.1416f));

		ModelPartData booster = main.addChild("booster", ModelPartBuilder.create().uv(0, 114).cuboid(-6.0f, -15.0f, -6.0f, 12.0f, 6.0f, 0.0f, Dilation.NONE).uv(0, 102).cuboid(6.0f, -15.0f, -6.0f, 0.0f, 6.0f, 12.0f, Dilation.NONE).uv(0, 102).cuboid(-6.0f, -15.0f, -6.0f, 0.0f, 6.0f, 12.0f, Dilation.NONE).uv(0, 114).cuboid(-6.0f, -15.0f, 6.0f, 12.0f, 6.0f, 0.0f, Dilation.NONE).uv(0, 91).cuboid(7.0f, -9.0f, -7.0f, 0.0f, 9.0f, 14.0f, Dilation.NONE).uv(0, 105).cuboid(-7.0f, -9.0f, 7.0f, 14.0f, 9.0f, 0.0f, Dilation.NONE).uv(0, 91).cuboid(-7.0f, -9.0f, -7.0f, 0.0f, 9.0f, 14.0f, Dilation.NONE).uv(-14, 77).cuboid(-7.0f, -9.0f, -7.0f, 14.0f, 0.0f, 14.0f, Dilation.NONE).uv(-14, 91).cuboid(-7.0f, 0.0f, -7.0f, 14.0f, 0.0f, 14.0f, Dilation.NONE).uv(0, 105).cuboid(-7.0f, -9.0f, -7.0f, 14.0f, 9.0f, 0.0f, Dilation.NONE), ModelTransform.pivot(0.0f, 0.0f, 0.0f));

		ModelPartData tip = main.addChild("tip", ModelPartBuilder.create().uv(80, 0).cuboid(-4.0f, -110.0f, -4.0f, 8.0f, 8.0f, 8.0f, Dilation.NONE).uv(80, 16).cuboid(-3.0f, -118.0f, -3.0f, 6.0f, 8.0f, 6.0f, Dilation.NONE).uv(104, 0).cuboid(-2.0f, -120.0f, -2.0f, 4.0f, 2.0f, 4.0f, Dilation.NONE).uv(0, 120).cuboid(-2.0f, -135.0f, -2.0f, 4.0f, 4.0f, 4.0f, Dilation.NONE).uv(104, 0).cuboid(-2.0f, -123.0f, -2.0f, 4.0f, 2.0f, 4.0f, Dilation.NONE).uv(120, 0).cuboid(-1.0f, -131.0f, -1.0f, 2.0f, 11.0f, 2.0f, Dilation.NONE), ModelTransform.pivot(0.0f, 0.0f, 0.0f));

		ModelPartData bb_main = modelPartData.addChild("bb_main", ModelPartBuilder.create(), ModelTransform.pivot(0.0f, 24.0f, 0.0f));

		ModelPartData cube_r24 = bb_main.addChild("cube_r24", ModelPartBuilder.create().uv(40, 101).cuboid(-15.0f, -7.0f, -4.0f, 6.0f, 14.0f, 8.0f, Dilation.NONE), ModelTransform.of(0.0f, -24.0f, 0.0f, 0.0f, 1.5708f, 0.0f));

		ModelPartData cube_r25 = bb_main.addChild("cube_r25", ModelPartBuilder.create().uv(40, 101).cuboid(-15.0f, -7.0f, -4.0f, 6.0f, 14.0f, 8.0f, Dilation.NONE), ModelTransform.of(0.0f, -24.0f, 0.0f, 0.0f, -1.5708f, 0.0f));
		return TexturedModelData.of(modelData, 128, 128);
	}
}

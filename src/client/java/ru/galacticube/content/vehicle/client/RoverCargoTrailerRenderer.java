package ru.galacticube.content.vehicle.client;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.vehicle.PlanetaryRoverEntity;
import ru.galacticube.content.vehicle.RoverCargoTrailerEntity;

/**
 * Renders the trailer model. When hitched, pose is taken from the rover's
 * lerped hitch point every frame so motion stays smooth (not tick-stepped).
 */
public class RoverCargoTrailerRenderer extends EntityRenderer<RoverCargoTrailerEntity> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/entity/vehicle/planetary_rover.png");
	private final RoverCargoTrailerModel model;

	public RoverCargoTrailerRenderer(EntityRendererFactory.Context ctx) {
		super(ctx);
		this.model = new RoverCargoTrailerModel(ctx.getPart(RoverCargoTrailerModel.LAYER));
		this.shadowRadius = 1.1f * RoverCargoTrailerEntity.MODEL_SCALE;
	}

	@Override
	public void render(RoverCargoTrailerEntity entity, float yaw, float tickDelta, MatrixStack matrices,
			VertexConsumerProvider vertices, int light) {
		PlanetaryRoverEntity rover = entity.getHitchedRover();

		matrices.push();
		float renderYaw;
		if (rover != null) {
			// Dispatcher already translated to the entity; offset to the lerped hitch
			// so motion matches the rover every frame (no tick stutter).
			Vec3d hitch = RoverCargoTrailerEntity.hitchPoint(rover, tickDelta);
			Vec3d here = entity.getLerpedPos(tickDelta);
			matrices.translate(hitch.x - here.x, hitch.y - here.y, hitch.z - here.z);
			renderYaw = MathHelper.lerpAngleDegrees(tickDelta, rover.prevYaw, rover.getYaw());
		} else {
			renderYaw = MathHelper.lerpAngleDegrees(tickDelta, entity.prevYaw, entity.getYaw());
		}

		float s = RoverCargoTrailerEntity.MODEL_SCALE;
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - renderYaw));
		matrices.scale(-s, -s, s);
		matrices.translate(0.0f, -1.501f, 0.0f);
		this.model.setAngles(entity, 0.0f, 0.0f, tickDelta, 0.0f, 0.0f);
		VertexConsumer buffer = vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
		this.model.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, 1.0f, 1.0f, 1.0f, 1.0f);
		matrices.pop();

		if (rover != null) {
			renderTowBar(entity, rover, tickDelta, matrices, vertices, light);
		}

		super.render(entity, yaw, tickDelta, matrices, vertices, light);
	}

	private void renderTowBar(RoverCargoTrailerEntity trailer, PlanetaryRoverEntity rover,
			float tickDelta, MatrixStack matrices, VertexConsumerProvider vertices, int light) {
		Vec3d from = RoverCargoTrailerEntity.hitchPoint(rover, tickDelta).add(0.0, 0.55, 0.0);
		float ry = MathHelper.lerpAngleDegrees(tickDelta, rover.prevYaw, rover.getYaw())
				* MathHelper.RADIANS_PER_DEGREE;
		Vec3d roverRear = rover.getLerpedPos(tickDelta).add(
				MathHelper.sin(ry) * 1.2,
				0.45,
				-MathHelper.cos(ry) * 1.2
		);

		Vec3d cam = this.dispatcher.camera.getPos();
		matrices.push();
		matrices.translate(-cam.x, -cam.y, -cam.z);

		VertexConsumer buf = vertices.getBuffer(RenderLayer.getLeash());
		Matrix4f mat = matrices.peek().getPositionMatrix();
		int segments = 14;
		for (int i = 0; i < segments; i++) {
			float t0 = i / (float) segments;
			float t1 = (i + 1) / (float) segments;
			Vec3d a = from.lerp(roverRear, t0);
			Vec3d b = from.lerp(roverRear, t1);
			float sag0 = (float) Math.sin(t0 * Math.PI) * 0.07f;
			float sag1 = (float) Math.sin(t1 * Math.PI) * 0.07f;
			float dark = 0.7f + 0.3f * (i % 2);
			leashVertex(buf, mat, a.x, a.y - sag0, a.z, 0.32f * dark, 0.33f * dark, 0.36f * dark, light);
			leashVertex(buf, mat, b.x, b.y - sag1, b.z, 0.32f * dark, 0.33f * dark, 0.36f * dark, light);
		}
		matrices.pop();
	}

	private static void leashVertex(VertexConsumer buf, Matrix4f mat,
			double x, double y, double z, float r, float g, float b, int light) {
		buf.vertex(mat, (float) x, (float) y, (float) z).color(r, g, b, 1.0f).light(light).next();
	}

	@Override
	public Identifier getTexture(RoverCargoTrailerEntity entity) {
		return TEXTURE;
	}
}

package ru.galacticube.content.entities.client.dungeon;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.GalacticubeMod;

/**
 * Guards use the vanilla zombie model layer (same silhouette / arm pose as husk/zombie).
 */
public class DungeonGuardRenderer extends MobEntityRenderer<HostileEntity, BipedEntityModel<HostileEntity>> {
	private final Identifier texture;

	public DungeonGuardRenderer(EntityRendererFactory.Context ctx, String texName) {
		super(ctx, new GuardZombieModel(ctx.getPart(EntityModelLayers.ZOMBIE)), 0.5f);
		this.texture = GalacticubeMod.id("textures/entity/" + texName + ".png");
	}

	@Override
	public Identifier getTexture(HostileEntity entity) {
		return texture;
	}

	/** Biped on zombie layer with zombie-like outstretched arms. */
	private static class GuardZombieModel extends BipedEntityModel<HostileEntity> {
		GuardZombieModel(net.minecraft.client.model.ModelPart root) {
			super(root);
		}

		@Override
		public void setAngles(HostileEntity entity, float limbAngle, float limbDistance,
							  float animationProgress, float headYaw, float headPitch) {
			super.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
			float base = -1.0f;
			this.rightArm.pitch = base + MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 0.35f * limbDistance;
			this.leftArm.pitch = base + MathHelper.cos(limbAngle * 0.6662f) * 0.35f * limbDistance;
			this.rightArm.roll = 0.05f;
			this.leftArm.roll = -0.05f;
		}
	}
}

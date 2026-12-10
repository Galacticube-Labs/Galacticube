package ru.galacticube.content.entities.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.content.entities.AshWandererEntity;

/**
 * Пепельный Скиталец — использует модель зомби с жёсткой походкой.
 */
public class AshWandererModel extends BipedEntityModel<AshWandererEntity> {
	public AshWandererModel(ModelPart modelPart) {
		super(modelPart);
	}

	@Override
	public void setAngles(AshWandererEntity entity, float limbAngle, float limbDistance,
						  float animationProgress, float headYaw, float headPitch) {
		super.setAngles(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
		// Жёсткая походка — руки слегка расставлены
		this.rightArm.pitch = -0.8f + MathHelper.cos(limbAngle * 0.6662f) * 0.3f * limbDistance;
		this.leftArm.pitch = -0.8f + MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 0.3f * limbDistance;
		this.rightArm.roll = 0.15f;
		this.leftArm.roll = -0.15f;
	}
}

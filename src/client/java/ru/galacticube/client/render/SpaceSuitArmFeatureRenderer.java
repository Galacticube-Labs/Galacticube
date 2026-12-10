package ru.galacticube.client.render;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCItems;

/**
 * Arm overlay matching the equipped specialized suit (not a single shared white texture).
 */
public class SpaceSuitArmFeatureRenderer
		extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

	private static final Identifier SPACE_ARMS = GalacticubeMod.id("textures/models/armor/space_suit_arms.png");
	private static final Identifier THERMAL_ARMS = GalacticubeMod.id("textures/models/armor/thermal_suit_arms.png");
	private static final Identifier ACID_ARMS = GalacticubeMod.id("textures/models/armor/acid_suit_arms.png");
	private static final Identifier CRYO_ARMS = GalacticubeMod.id("textures/models/armor/cryo_suit_arms.png");
	private static final Identifier FLIGHT_ARMS = GalacticubeMod.id("textures/models/armor/flight_suit_arms.png");

	public SpaceSuitArmFeatureRenderer(
			FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
		super(context);
	}

	private static Identifier armsTextureFor(Item chestItem) {
		if (chestItem == GCItems.THERMAL_CHESTPLATE) return THERMAL_ARMS;
		if (chestItem == GCItems.ACID_CHESTPLATE) return ACID_ARMS;
		if (chestItem == GCItems.CRYO_CHESTPLATE) return CRYO_ARMS;
		if (chestItem == GCItems.FLIGHT_CHESTPLATE) return FLIGHT_ARMS;
		return SPACE_ARMS;
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
					   int light, AbstractClientPlayerEntity player,
					   float limbAngle, float limbDistance,
					   float tickDelta, float animationProgress,
					   float headYaw, float headPitch) {

		ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
		if (chest.isEmpty()) return;
		Item item = chest.getItem();
		if (item != GCItems.SPACE_PLATE
				&& item != GCItems.THERMAL_CHESTPLATE
				&& item != GCItems.ACID_CHESTPLATE
				&& item != GCItems.CRYO_CHESTPLATE
				&& item != GCItems.FLIGHT_CHESTPLATE) {
			return;
		}

		VertexConsumer vertexConsumer = vertexConsumers.getBuffer(
				RenderLayer.getEntityTranslucent(armsTextureFor(item)));

		PlayerEntityModel<AbstractClientPlayerEntity> model = this.getContextModel();
		model.rightArm.render(matrices, vertexConsumer, light, OverlayTexture.DEFAULT_UV);
		model.leftArm.render(matrices, vertexConsumer, light, OverlayTexture.DEFAULT_UV);
		model.rightSleeve.render(matrices, vertexConsumer, light, OverlayTexture.DEFAULT_UV);
		model.leftSleeve.render(matrices, vertexConsumer, light, OverlayTexture.DEFAULT_UV);
	}
}

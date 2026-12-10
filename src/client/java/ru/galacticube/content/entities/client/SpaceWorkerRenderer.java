package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.SpaceWorkerEntity;

/**
 * Pure white biped + armor feature (entity equips cosmic suit on spawn).
 */
public class SpaceWorkerRenderer extends MobEntityRenderer<SpaceWorkerEntity, BipedEntityModel<SpaceWorkerEntity>> {
	private static final Identifier WHITE_BODY = GalacticubeMod.id("textures/entity/space_worker.png");

	public SpaceWorkerRenderer(EntityRendererFactory.Context context) {
		super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER)), 0.5f);
		BipedEntityModel<SpaceWorkerEntity> inner =
				new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER_INNER_ARMOR));
		BipedEntityModel<SpaceWorkerEntity> outer =
				new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER_OUTER_ARMOR));
		// 1.20.1 ArmorFeatureRenderer(context, inner, outer, modelManager)
		this.addFeature(new ArmorFeatureRenderer<>(this, inner, outer, context.getModelManager()));
	}

	@Override
	public Identifier getTexture(SpaceWorkerEntity entity) {
		return WHITE_BODY;
	}
}

package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.AshWandererEntity;

public class AshWandererRenderer extends MobEntityRenderer<AshWandererEntity, AshWandererModel> {
	public AshWandererRenderer(EntityRendererFactory.Context context) {
		super(context, new AshWandererModel(context.getPart(EntityModelLayers.ZOMBIE)), 0.5f);
	}

	@Override
	public Identifier getTexture(AshWandererEntity entity) {
		return GalacticubeMod.id("textures/entity/ash_wanderer.png");
	}
}

package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.InferniumEntity;

public class InferniumRenderer extends MobEntityRenderer<InferniumEntity, InferniumModel> {
	public InferniumRenderer(EntityRendererFactory.Context context) {
		super(context, new InferniumModel(InferniumModel.getTexturedModelData().createModel()), 0.9f);
	}

	@Override
	protected void scale(InferniumEntity entity, MatrixStack matrices, float amount) {
		matrices.scale(1.7f, 1.7f, 1.7f);
	}

	@Override
	public Identifier getTexture(InferniumEntity entity) {
		return GalacticubeMod.id("textures/entity/infernium.png");
	}
}

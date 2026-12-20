package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.DustStalkerEntity;

public class DustStalkerRenderer extends MobEntityRenderer<DustStalkerEntity, DustStalkerModel> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/entity/dust_stalker.png");

	public DustStalkerRenderer(EntityRendererFactory.Context context) {
		super(context, new DustStalkerModel(DustStalkerModel.getTexturedModelData().createModel()), 0.7f);
	}

	@Override
	protected void scale(DustStalkerEntity entity, MatrixStack matrices, float amount) {
		matrices.scale(1.25f, 1.15f, 1.25f);
	}

	@Override
	public Identifier getTexture(DustStalkerEntity entity) {
		return TEXTURE;
	}
}

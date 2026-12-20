package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.OchreSkinkEntity;

public class OchreSkinkRenderer extends MobEntityRenderer<OchreSkinkEntity, OchreSkinkModel> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/entity/ochre_skink.png");

	public OchreSkinkRenderer(EntityRendererFactory.Context context) {
		super(context, new OchreSkinkModel(OchreSkinkModel.getTexturedModelData().createModel()), 0.28f);
	}

	@Override
	public Identifier getTexture(OchreSkinkEntity entity) {
		return TEXTURE;
	}
}

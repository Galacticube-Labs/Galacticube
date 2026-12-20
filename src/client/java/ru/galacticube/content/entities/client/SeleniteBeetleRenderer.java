package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.SeleniteBeetleEntity;

public class SeleniteBeetleRenderer extends MobEntityRenderer<SeleniteBeetleEntity, SeleniteBeetleModel> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/entity/selenite_beetle.png");

	public SeleniteBeetleRenderer(EntityRendererFactory.Context context) {
		super(context, new SeleniteBeetleModel(SeleniteBeetleModel.getTexturedModelData().createModel()), 0.3f);
	}

	@Override
	public Identifier getTexture(SeleniteBeetleEntity entity) {
		return TEXTURE;
	}
}

package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.MarsGrazerEntity;

public class MarsGrazerRenderer extends MobEntityRenderer<MarsGrazerEntity, MarsGrazerModel> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/entity/mars_grazer.png");

	public MarsGrazerRenderer(EntityRendererFactory.Context context) {
		super(context, new MarsGrazerModel(MarsGrazerModel.getTexturedModelData().createModel()), 1.15f);
	}

	@Override
	public Identifier getTexture(MarsGrazerEntity entity) {
		return TEXTURE;
	}
}

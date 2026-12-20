package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.LunarGrazerEntity;

public class LunarGrazerRenderer extends MobEntityRenderer<LunarGrazerEntity, LunarGrazerModel> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/entity/lunar_grazer.png");

	public LunarGrazerRenderer(EntityRendererFactory.Context context) {
		super(context, new LunarGrazerModel(LunarGrazerModel.getTexturedModelData().createModel()), 0.5f);
	}

	@Override
	public Identifier getTexture(LunarGrazerEntity entity) {
		return TEXTURE;
	}
}

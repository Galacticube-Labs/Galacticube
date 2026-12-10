package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.SpiderEntityRenderer;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.PlumeCrawlerEntity;

public class PlumeCrawlerRenderer extends SpiderEntityRenderer<PlumeCrawlerEntity> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/entity/plume_crawler.png");

	public PlumeCrawlerRenderer(EntityRendererFactory.Context context) {
		super(context);
	}

	@Override
	public Identifier getTexture(PlumeCrawlerEntity entity) {
		return TEXTURE;
	}
}

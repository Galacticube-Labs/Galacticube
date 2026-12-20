package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.DustHareEntity;

public class DustHareRenderer extends MobEntityRenderer<DustHareEntity, DustHareModel> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/entity/dust_hare.png");

	public DustHareRenderer(EntityRendererFactory.Context context) {
		super(context, new DustHareModel(DustHareModel.getTexturedModelData().createModel()), 0.35f);
	}

	@Override
	public Identifier getTexture(DustHareEntity entity) {
		return TEXTURE;
	}
}

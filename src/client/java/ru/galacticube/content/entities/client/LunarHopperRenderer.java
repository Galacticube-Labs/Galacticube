package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.LunarHopperEntity;

public class LunarHopperRenderer extends MobEntityRenderer<LunarHopperEntity, LunarHopperModel> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/entity/lunar_hopper.png");

	public LunarHopperRenderer(EntityRendererFactory.Context context) {
		super(context, new LunarHopperModel(LunarHopperModel.getTexturedModelData().createModel()), 0.35f);
	}

	@Override
	public Identifier getTexture(LunarHopperEntity entity) {
		return TEXTURE;
	}
}

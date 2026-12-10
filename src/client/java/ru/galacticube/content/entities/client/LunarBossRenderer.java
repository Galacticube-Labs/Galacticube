package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.LunarBossEntity;

/** Renders the Selene Guardian as a large stone colossus (custom model). */
public class LunarBossRenderer extends MobEntityRenderer<LunarBossEntity, LunarBossModel> {
	public LunarBossRenderer(EntityRendererFactory.Context context) {
		super(context, new LunarBossModel(LunarBossModel.getTexturedModelData().createModel()), 1.0f);
	}

	@Override
	protected void scale(LunarBossEntity entity, MatrixStack matrices, float amount) {
		matrices.scale(1.65f, 1.65f, 1.65f);
	}

	@Override
	public Identifier getTexture(LunarBossEntity entity) {
		return GalacticubeMod.id("textures/entity/lunar_boss.png");
	}
}

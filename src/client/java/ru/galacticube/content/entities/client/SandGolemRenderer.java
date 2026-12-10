package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.SandGolemEntity;

/**
 * Renderer for the Sand Golem boss entity.
 * Uses the custom SandGolemModel and scales it up for a boss-like presence.
 */
public class SandGolemRenderer extends MobEntityRenderer<SandGolemEntity, SandGolemModel> {
	public SandGolemRenderer(EntityRendererFactory.Context context) {
		super(context, new SandGolemModel(SandGolemModel.getTexturedModelData().createModel()), 0.8f);
	}

	@Override
	protected void scale(SandGolemEntity entity, MatrixStack matrices, float amount) {
		matrices.scale(1.6f, 1.6f, 1.6f); // Make the golem large
	}

	@Override
	public Identifier getTexture(SandGolemEntity entity) {
		return GalacticubeMod.id("textures/entity/sand_golem.png");
	}
}

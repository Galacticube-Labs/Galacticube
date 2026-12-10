package ru.galacticube.valpha.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.VillagerResemblingModel;
import net.minecraft.util.Identifier;
import ru.galacticube.valpha.content.BobEntity;

/** Bob uses the vanilla villager body texture. */
public class BobRenderer extends MobEntityRenderer<BobEntity, VillagerResemblingModel<BobEntity>> {
	private static final Identifier TEXTURE = new Identifier("textures/entity/villager/villager.png");

	public BobRenderer(EntityRendererFactory.Context ctx) {
		super(ctx, new VillagerResemblingModel<>(ctx.getPart(EntityModelLayers.VILLAGER)), 0.5f);
	}

	@Override
	public Identifier getTexture(BobEntity entity) {
		return TEXTURE;
	}
}

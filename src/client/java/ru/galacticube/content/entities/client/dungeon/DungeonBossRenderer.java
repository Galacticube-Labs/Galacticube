package ru.galacticube.content.entities.client.dungeon;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;

/**
 * Generic boss renderer — uses GenericBossModel with per-boss texture and scale.
 */
public class DungeonBossRenderer extends MobEntityRenderer<HostileEntity, GenericBossModel> {
	private final Identifier texture;
	private final float bossScale;

	public DungeonBossRenderer(EntityRendererFactory.Context ctx, String texName, float scale) {
		super(ctx, new GenericBossModel(GenericBossModel.getTexturedModelData().createModel()), 0.9f);
		this.texture = GalacticubeMod.id("textures/entity/" + texName + ".png");
		this.bossScale = scale;
	}

	@Override
	protected void scale(HostileEntity entity, MatrixStack matrices, float amount) {
		matrices.scale(bossScale, bossScale, bossScale);
	}

	@Override
	public Identifier getTexture(HostileEntity entity) { return texture; }
}

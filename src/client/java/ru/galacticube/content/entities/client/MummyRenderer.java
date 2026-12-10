package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.ZombieEntityRenderer;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;

/**
 * Mummy is a ZombieEntity — use vanilla zombie model (fixes broken custom model / UV).
 */
public class MummyRenderer extends ZombieEntityRenderer {
	public MummyRenderer(EntityRendererFactory.Context context) {
		super(context);
	}

	@Override
	public Identifier getTexture(net.minecraft.entity.mob.ZombieEntity entity) {
		return GalacticubeMod.id("textures/entity/mummy.png");
	}
}

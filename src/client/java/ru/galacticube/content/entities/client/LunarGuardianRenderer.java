package ru.galacticube.content.entities.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.ZombieEntityRenderer;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.LunarGuardianEntity;

public class LunarGuardianRenderer extends ZombieEntityRenderer {
	public LunarGuardianRenderer(EntityRendererFactory.Context context) {
		super(context);
	}

	@Override
	public Identifier getTexture(net.minecraft.entity.mob.ZombieEntity entity) {
		return GalacticubeMod.id("textures/entity/lunar_guardian.png");
	}
}


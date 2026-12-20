package ru.galacticube.content.entities.client;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.entities.CraterWightEntity;

public class CraterWightRenderer extends MobEntityRenderer<CraterWightEntity, CraterWightModel> {
	private static final Identifier TEXTURE = GalacticubeMod.id("textures/entity/crater_wight.png");
	private static final Identifier EYES = GalacticubeMod.id("textures/entity/crater_wight_eyes.png");

	public CraterWightRenderer(EntityRendererFactory.Context context) {
		super(context, new CraterWightModel(CraterWightModel.getTexturedModelData().createModel()), 1.0f);
		this.addFeature(new EyesFeatureRenderer<>(this) {
			@Override
			public RenderLayer getEyesTexture() {
				return RenderLayer.getEyes(EYES);
			}
		});
	}

	@Override
	protected void scale(CraterWightEntity entity, MatrixStack matrices, float amount) {
		matrices.scale(1.22f, 1.12f, 1.22f);
	}

	@Override
	public Identifier getTexture(CraterWightEntity entity) {
		return TEXTURE;
	}
}

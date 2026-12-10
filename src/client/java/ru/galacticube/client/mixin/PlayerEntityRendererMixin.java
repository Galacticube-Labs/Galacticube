package ru.galacticube.client.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.galacticube.client.render.SpaceSuitArmFeatureRenderer;

/**
 * Mixin to add a SpaceSuitArmFeatureRenderer to the PlayerEntityRenderer.
 * This renders custom space-suit styled arms when the player wears the space suit chestplate,
 * visible in F5 (third-person) view.
 */
@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin
		extends LivingEntityRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

	// Required dummy constructor — never actually called
	protected PlayerEntityRendererMixin(EntityRendererFactory.Context ctx,
										PlayerEntityModel<AbstractClientPlayerEntity> model,
										float shadowRadius) {
		super(ctx, model, shadowRadius);
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void galacticube$addSpaceSuitArmRenderer(EntityRendererFactory.Context ctx,
													 boolean slim, CallbackInfo ci) {
		this.addFeature(new SpaceSuitArmFeatureRenderer(this));
	}
}

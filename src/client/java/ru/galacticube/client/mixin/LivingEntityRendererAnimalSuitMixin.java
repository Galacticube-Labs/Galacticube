package ru.galacticube.client.mixin;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.galacticube.client.render.AnimalSuitFeatureRenderer;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererAnimalSuitMixin<T extends LivingEntity, M extends EntityModel<T>> {
	@Shadow
	protected abstract boolean addFeature(FeatureRenderer<T, M> feature);

	@Inject(method = "<init>", at = @At("RETURN"))
	private void galacticube$addAnimalSuitFeature(EntityRendererFactory.Context ctx, M model, float shadowRadius, CallbackInfo ci) {
		this.addFeature(new AnimalSuitFeatureRenderer<>((LivingEntityRenderer<T, M>) (Object) this));
	}
}

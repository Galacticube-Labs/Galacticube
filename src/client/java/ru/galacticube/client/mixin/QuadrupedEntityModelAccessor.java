package ru.galacticube.client.mixin;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.QuadrupedEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(QuadrupedEntityModel.class)
public interface QuadrupedEntityModelAccessor {
	@Accessor("head")
	ModelPart galacticube$getHead();

	@Accessor("body")
	ModelPart galacticube$getBody();
}

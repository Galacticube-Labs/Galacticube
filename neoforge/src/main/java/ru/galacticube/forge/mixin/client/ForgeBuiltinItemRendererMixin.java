package ru.galacticube.forge.mixin.client;

import net.minecraft.block.Block;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.BuiltinModelItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.blocks.PlanetGlobeBlock;
import ru.galacticube.content.blocks.client.PlanetGlobeBlockEntityRenderer;
import ru.galacticube.content.rocket.client.RocketRenderHelper;

@Mixin(BuiltinModelItemRenderer.class)
public abstract class ForgeBuiltinItemRendererMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void galacticube$renderCustomItems(ItemStack stack, ModelTransformationMode mode,
			MatrixStack matrices, VertexConsumerProvider vertices, int light, int overlay, CallbackInfo ci) {
		Item item = stack.getItem();
		if (item == GCBlocks.LUNAR_ROCKET.asItem()) {
			RocketRenderHelper.renderItem(1, matrices, vertices, light, overlay);
			ci.cancel();
		} else if (item == GCBlocks.LUNAR_ROCKET_LEVEL_2.asItem()) {
			RocketRenderHelper.renderItem(2, matrices, vertices, light, overlay);
			ci.cancel();
		} else if (item == GCBlocks.LUNAR_ROCKET_LEVEL_3.asItem()) {
			RocketRenderHelper.renderItem(3, matrices, vertices, light, overlay);
			ci.cancel();
		} else if (item == GCBlocks.LUNAR_ROCKET_LEVEL_4.asItem()) {
			RocketRenderHelper.renderItem(4, matrices, vertices, light, overlay);
			ci.cancel();
		} else if (item instanceof BlockItem bi) {
			Block b = bi.getBlock();
			if (b instanceof PlanetGlobeBlock globe) {
				PlanetGlobeBlockEntityRenderer.renderGlobeItem(
						globe.getPlanetTexture(), matrices, vertices, light, overlay, mode);
				ci.cancel();
			}
		}
	}
}

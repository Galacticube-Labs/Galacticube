package ru.galacticube.forge.mixin;

import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.galacticube.forge.ForgeExtendedScreenHandlerFactory;

import java.util.OptionalInt;

@Mixin(ServerPlayerEntity.class)
public abstract class ForgeServerPlayerScreenMixin {
	@Shadow
	private int screenHandlerSyncId;

	@Inject(method = "openHandledScreen", at = @At("HEAD"), cancellable = true)
	private void galacticube$openExtendedScreen(@Nullable NamedScreenHandlerFactory factory,
			CallbackInfoReturnable<OptionalInt> cir) {
		if (factory instanceof ForgeExtendedScreenHandlerFactory ext) {
			ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;
			NetworkHooks.openScreen(self, factory, buf -> ext.writeScreenOpeningData(self, buf));
			cir.setReturnValue(OptionalInt.of(this.screenHandlerSyncId));
		}
	}
}

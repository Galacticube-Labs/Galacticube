package ru.galacticube.client.mixin;

import com.mojang.serialization.Lifecycle;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.server.integrated.IntegratedServerLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Galacticube registers custom dimensions, so vanilla treats every world as
 * {@link Lifecycle#experimental()} and shows the experimental-features confirm
 * (create) / backup prompt (load). After the player clicks Continue, that same
 * warning can still sit under the loading UI — skip both prompts and proceed.
 */
@Mixin(IntegratedServerLoader.class)
public class IntegratedServerLoaderMixin {

	@Inject(method = "tryLoad", at = @At("HEAD"), cancellable = true)
	private static void galacticube$skipCreateConfirm(
			MinecraftClient client,
			CreateWorldScreen parent,
			Lifecycle lifecycle,
			Runnable loader,
			boolean bypassWarnings,
			CallbackInfo ci) {
		loader.run();
		ci.cancel();
	}

	@Inject(method = "showBackupPromptScreen", at = @At("HEAD"), cancellable = true)
	private void galacticube$skipExperimentalBackup(
			Screen parent,
			String levelName,
			boolean customized,
			Runnable callback,
			CallbackInfo ci) {
		// Keep the rare legacy-customized backup dialog; skip experimental only.
		if (customized) {
			return;
		}
		callback.run();
		ci.cancel();
	}
}

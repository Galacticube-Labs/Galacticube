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
 * (create) / backup prompt (load). Skip both prompts and proceed.
 * <p>
 * Load is deferred one client tick: running {@code SessionLock.create} in the same
 * click frame as {@code SelectWorldScreen} races with {@code SessionLock.isLocked}
 * (both open session.lock for WRITE) and Windows returns "file locked".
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
		// Next tick — leave CreateWorldScreen click handling first.
		client.execute(() -> client.execute(loader));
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
		MinecraftClient client = MinecraftClient.getInstance();
		// Double-execute → after SelectWorldScreen finishes this frame's isLocked polls.
		client.execute(() -> client.execute(callback));
		ci.cancel();
	}
}

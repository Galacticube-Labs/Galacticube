package ru.galacticube.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.BackupPromptScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Safety net: if a backup / experimental prompt still opens, auto-continue
 * without creating a backup (same as skipping the warning).
 */
@Mixin(BackupPromptScreen.class)
public abstract class BackupPromptScreenMixin extends Screen {

	@Shadow @Final protected BackupPromptScreen.Callback callback;

	protected BackupPromptScreenMixin(Text title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void galacticube$autoProceed(CallbackInfo ci) {
		MinecraftClient client = MinecraftClient.getInstance();
		client.execute(() -> client.execute(() -> this.callback.proceed(false, false)));
	}
}

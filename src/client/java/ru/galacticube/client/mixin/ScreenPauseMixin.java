package ru.galacticube.client.mixin;

import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Previously forced {@code shouldPause=false} during capsule descent so chunks kept warming.
 * That left the world ticking while ESC was open, and {@code startRiding} remounts deadlocked
 * singleplayer (freeze → Task Manager). Hard pause is safe now: landing chunks are force-loaded
 * before descent, and the capsule skips remount while {@code server.isPaused()}.
 * <p>
 * Mixin kept as a no-op stub so the mixin config entry stays valid.
 */
@Mixin(Screen.class)
public abstract class ScreenPauseMixin {
}

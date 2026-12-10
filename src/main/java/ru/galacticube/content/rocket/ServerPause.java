package ru.galacticube.content.rocket;

import net.minecraft.server.MinecraftServer;

import java.lang.reflect.Method;

/**
 * Integrated-server pause detection without a client compile dependency.
 * Dedicated servers never pause; {@link MinecraftServer} has no {@code isPaused()} in 1.20.1.
 */
public final class ServerPause {
	private static final Method IS_PAUSED;

	static {
		Method m = null;
		try {
			Class<?> integrated = Class.forName("net.minecraft.server.integrated.IntegratedServer");
			m = integrated.getMethod("isPaused");
		} catch (Throwable ignored) {
			m = null;
		}
		IS_PAUSED = m;
	}

	private ServerPause() {}

	public static boolean isPaused(MinecraftServer server) {
		if (server == null || IS_PAUSED == null) return false;
		try {
			return Boolean.TRUE.equals(IS_PAUSED.invoke(server));
		} catch (Throwable t) {
			return false;
		}
	}
}

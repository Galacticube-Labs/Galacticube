package ru.galacticube.client.compat;

import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;

/**
 * Soft Oculus / Iris shader detection on Forge — no compile-time dependency.
 */
public final class IrisCompat {
	private static final Object API;
	private static final Method IS_SHADER_PACK_IN_USE;

	static {
		Object api = null;
		Method method = null;
		if (ModList.get().isLoaded("oculus") || ModList.get().isLoaded("iris")) {
			try {
				Class<?> apiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
				api = apiClass.getMethod("getInstance").invoke(null);
				method = apiClass.getMethod("isShaderPackInUse");
			} catch (Throwable ignored) {
				api = null;
				method = null;
			}
		}
		API = api;
		IS_SHADER_PACK_IN_USE = method;
	}

	private IrisCompat() {}

	public static boolean isShaderPackInUse() {
		if (API == null || IS_SHADER_PACK_IN_USE == null) {
			return false;
		}
		try {
			return Boolean.TRUE.equals(IS_SHADER_PACK_IN_USE.invoke(API));
		} catch (Throwable t) {
			return false;
		}
	}
}

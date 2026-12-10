package ru.galacticube.forge;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import ru.galacticube.GalacticubeMod;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Forge freezes intrusive registries before mod CONSTRUCT. Galacticube still constructs
 * Block/Item/Fluid/EntityType instances in static fields (Fabric style), so those
 * registries must be force-unfrozen first.
 * <p>
 * {@code NamespacedWrapper} is package-private, so we use setAccessible reflection + Unsafe.
 */
public final class ForgeRegistryBootstrap {
	private static final Object UNSAFE;
	private static final Method OBJECT_FIELD_OFFSET;
	private static final Method PUT_BOOLEAN;

	static {
		Object unsafe = null;
		Method offset = null;
		Method putBoolean = null;
		try {
			Class<?> unsafeCl = Class.forName("sun.misc.Unsafe");
			Field theUnsafe = unsafeCl.getDeclaredField("theUnsafe");
			theUnsafe.setAccessible(true);
			unsafe = theUnsafe.get(null);
			offset = unsafeCl.getMethod("objectFieldOffset", Field.class);
			putBoolean = unsafeCl.getMethod("putBoolean", Object.class, long.class, boolean.class);
		} catch (Throwable ignored) {
		}
		UNSAFE = unsafe;
		OBJECT_FIELD_OFFSET = offset;
		PUT_BOOLEAN = putBoolean;
	}

	private ForgeRegistryBootstrap() {}

	public static void unfreezeForConstruction() {
		unfreeze(Registries.BLOCK);
		unfreeze(Registries.ITEM);
		unfreeze(Registries.FLUID);
		unfreeze(Registries.ENTITY_TYPE);
		unfreeze(Registries.BLOCK_ENTITY_TYPE);
		unfreeze(Registries.SOUND_EVENT);
		unfreeze(Registries.SCREEN_HANDLER);
		unfreeze(Registries.ITEM_GROUP);
		unfreeze(Registries.FEATURE);
		unfreeze(Registries.STRUCTURE_TYPE);
		unfreeze(Registries.STRUCTURE_PIECE);
		unfreeze(Registries.PARTICLE_TYPE);
		unfreeze(Registries.PLACEMENT_MODIFIER_TYPE);
		unfreeze(Registries.RECIPE_SERIALIZER);
		unfreeze(Registries.RECIPE_TYPE);
		unfreeze(Registries.ATTRIBUTE);
	}

	private static void unfreeze(Registry<?> registry) {
		if (registry == null) return;

		// 1) Reflective unfreeze() with setAccessible — works across JPMS modules
		try {
			Method m = findMethod(registry.getClass(), "unfreeze");
			if (m != null) {
				m.setAccessible(true);
				m.invoke(registry);
				return;
			}
		} catch (Throwable t) {
			GalacticubeMod.LOGGER.warn("Reflective unfreeze() failed for {}: {}", registry.getKey(), t.toString());
		}

		// 2) Unsafe: force frozen flags to false
		if (forceFrozenFalse(registry)) {
			return;
		}

		GalacticubeMod.LOGGER.error("Could not unfreeze registry {}", registry.getKey());
	}

	private static Method findMethod(Class<?> type, String name) {
		Class<?> c = type;
		while (c != null && c != Object.class) {
			try {
				return c.getDeclaredMethod(name);
			} catch (NoSuchMethodException ignored) {
			}
			try {
				return c.getMethod(name);
			} catch (NoSuchMethodException ignored) {
			}
			c = c.getSuperclass();
		}
		return null;
	}

	private static boolean forceFrozenFalse(Object registry) {
		if (UNSAFE == null || OBJECT_FIELD_OFFSET == null || PUT_BOOLEAN == null) {
			return false;
		}
		boolean touched = false;
		Class<?> c = registry.getClass();
		while (c != null && c != Object.class) {
			for (Field f : c.getDeclaredFields()) {
				if (f.getType() != boolean.class) continue;
				String n = f.getName();
				// Yarn/Mojmap "frozen", SRG MappedRegistry (f_122696_), Forge wrapper fields
				if (!(n.equals("frozen") || n.equals("f_122696_") || n.toLowerCase().contains("frozen"))) {
					continue;
				}
				try {
					long off = (Long) OBJECT_FIELD_OFFSET.invoke(UNSAFE, f);
					PUT_BOOLEAN.invoke(UNSAFE, registry, off, false);
					touched = true;
				} catch (Throwable t) {
					GalacticubeMod.LOGGER.warn("Unsafe unfreeze {}.{} failed: {}", c.getSimpleName(), n, t.toString());
				}
			}
			c = c.getSuperclass();
		}
		return touched;
	}
}

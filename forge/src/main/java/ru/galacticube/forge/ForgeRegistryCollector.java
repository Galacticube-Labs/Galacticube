package ru.galacticube.forge;

import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraftforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Collects {@code Registry.register(...)} calls and flushes them during Forge {@link RegisterEvent}.
 */
public final class ForgeRegistryCollector {
	private ForgeRegistryCollector() {}

	public record Entry(Identifier id, Object value) {}

	private static final Map<RegistryKey<?>, List<Entry>> BUCKETS = new LinkedHashMap<>();

	public static <V, T extends V> T register(Registry<V> registry, Identifier id, T entry) {
		BUCKETS.computeIfAbsent(registry.getKey(), k -> new ArrayList<>()).add(new Entry(id, entry));
		return entry;
	}

	public static <V, T extends V> T register(Registry<V> registry, String id, T entry) {
		return register(registry, new Identifier(id), entry);
	}

	/** Entry point from mod bus — phased content bootstrap + flush. */
	public static void flush(RegisterEvent event) {
		ForgeContentBootstrap.onRegisterEvent(event);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void flushKey(RegisterEvent event, RegistryKey<? extends Registry<?>> key) {
		List<Entry> entries = BUCKETS.get(key);
		if (entries == null || entries.isEmpty()) return;
		for (Entry e : entries) {
			event.register((RegistryKey) key, e.id(), () -> e.value());
		}
		// Prevent double-register if the same key is flushed again
		BUCKETS.put(key, List.of());
	}
}

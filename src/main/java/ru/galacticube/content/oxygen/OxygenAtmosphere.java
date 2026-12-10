package ru.galacticube.content.oxygen;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Server-side registry of oxygenated air cells. Each
 * {@link OxygenDistributorBlockEntity} claims a sealed room via flood-fill;
 * players standing in a claimed cell can breathe without a suit.
 */
public final class OxygenAtmosphere {
	private OxygenAtmosphere() {}

	/** world registry key path → distributor UUID → set of packed BlockPos */
	private static final Map<String, Map<UUID, Set<Long>>> BY_WORLD = new HashMap<>();

	private static String key(World world) {
		return world.getRegistryKey().getValue().toString();
	}

	public static void claim(World world, UUID distributorId, Set<Long> packedAir) {
		if (world.isClient) return;
		BY_WORLD.computeIfAbsent(key(world), k -> new HashMap<>())
				.put(distributorId, packedAir);
	}

	public static void release(World world, UUID distributorId) {
		if (world.isClient) return;
		Map<UUID, Set<Long>> map = BY_WORLD.get(key(world));
		if (map != null) {
			map.remove(distributorId);
			if (map.isEmpty()) BY_WORLD.remove(key(world));
		}
	}

	public static boolean isOxygenated(World world, BlockPos pos) {
		Map<UUID, Set<Long>> map = BY_WORLD.get(key(world));
		if (map == null || map.isEmpty()) return false;
		long packed = pos.asLong();
		for (Set<Long> set : map.values()) {
			if (set.contains(packed)) return true;
		}
		return false;
	}
}

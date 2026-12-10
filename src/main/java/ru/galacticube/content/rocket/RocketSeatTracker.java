package ru.galacticube.content.rocket;

import net.minecraft.util.math.BlockPos;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Server+client: which players are currently seated in a lunar rocket. */
public final class RocketSeatTracker {
	private static final Map<UUID, BlockPos> SEATED = new ConcurrentHashMap<>();

	private RocketSeatTracker() {}

	public static void seat(UUID playerId, BlockPos rocketPos) {
		if (playerId == null || rocketPos == null) return;
		SEATED.put(playerId, rocketPos.toImmutable());
	}

	public static void unseat(UUID playerId) {
		if (playerId == null) return;
		SEATED.remove(playerId);
	}

	public static boolean isSeated(UUID playerId) {
		return playerId != null && SEATED.containsKey(playerId);
	}

	public static BlockPos getRocketPos(UUID playerId) {
		return playerId == null ? null : SEATED.get(playerId);
	}

	public static void clear() {
		SEATED.clear();
	}
}

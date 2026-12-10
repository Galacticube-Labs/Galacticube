package ru.galacticube.gameplay.weather;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.GalacticubeMod;

import java.util.concurrent.ThreadLocalRandom;

public final class MarsDustStormManager {
	private MarsDustStormManager() {}

	public static final Identifier STORM_SYNC = GalacticubeMod.id("mars_storm_sync");

	// Spec: event every 5–15 minutes
	private static final int NEXT_MIN_TICKS = 20 * 60 * 5;
	private static final int NEXT_MAX_TICKS = 20 * 60 * 15;

	// Duration: 30–120 seconds (tunable)
	private static final int STORM_MIN_TICKS = 20 * 30;
	private static final int STORM_MAX_TICKS = 20 * 120;

	public static MarsDustStormState get(ServerWorld world) {
		return world.getPersistentStateManager().getOrCreate(
				MarsDustStormState::fromNbt,
				MarsDustStormState::new,
				MarsDustStormState.KEY
		);
	}

	public static void tick(ServerWorld world, int tickCounter) {
		MarsDustStormState s = get(world);

		// Keep vanilla weather OFF on Mars (we render a custom storm)
		if (world.isRaining() || world.isThundering()) {
			world.setWeather(0, 0, false, false);
		}

		boolean dirty = false;
		if (s.stormTicksRemaining > 0) {
			s.stormTicksRemaining--;
			dirty = true;
		} else {
			s.ticksUntilNext--;
			if (s.ticksUntilNext <= 0) {
				startStorm(s);
				dirty = true;
			}
		}

		if (dirty) s.markDirty();

		// Sync often while active so ramp / command storms stay visible
		if (s.isActive() ? tickCounter % 5 == 0 : tickCounter % 100 == 0) {
			float intensity = s.getIntensity();
			for (ServerPlayerEntity p : world.getPlayers()) {
				sendStorm(p, intensity);
			}
		}
	}

	private static void startStorm(MarsDustStormState s) {
		startStorm(s, ThreadLocalRandom.current().nextInt(STORM_MIN_TICKS, STORM_MAX_TICKS + 1));
	}

	private static void startStorm(MarsDustStormState s, int durationTicks) {
		int dur = MathHelper.clamp(durationTicks, 20 * 5, 20 * 60 * 10); // 5s … 10min
		s.stormTotalTicks = dur;
		s.stormTicksRemaining = dur;
		s.ticksUntilNext = ThreadLocalRandom.current().nextInt(NEXT_MIN_TICKS, NEXT_MAX_TICKS + 1);
	}

	/** Force-start a dust storm on this world (Mars). Syncs to players immediately. */
	public static void forceStart(ServerWorld world, int durationSeconds) {
		MarsDustStormState s = get(world);
		startStorm(s, durationSeconds * 20);
		s.markDirty();
		// Immediate full intensity — getIntensity() is ~0 at the first tick of the ramp
		syncAll(world, 1.0f);
	}

	/** Stop the current storm immediately. */
	public static void forceStop(ServerWorld world) {
		MarsDustStormState s = get(world);
		s.stormTicksRemaining = 0;
		s.stormTotalTicks = 0;
		s.markDirty();
		syncAll(world, 0.0f);
	}

	private static void syncAll(ServerWorld world) {
		syncAll(world, get(world).getIntensity());
	}

	private static void syncAll(ServerWorld world, float intensity) {
		for (ServerPlayerEntity p : world.getPlayers()) {
			sendStorm(p, intensity);
		}
	}

	private static void sendStorm(ServerPlayerEntity player, float intensity) {
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeFloat(MathHelper.clamp(intensity, 0.0f, 1.0f));
		ServerPlayNetworking.send(player, STORM_SYNC, buf);
	}
}


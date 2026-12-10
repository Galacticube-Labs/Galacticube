package ru.galacticube.gameplay.weather;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.GalacticubeMod;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Venus acid rain: independent of vanilla biome precipitation.
 * Rains most of the time (long storms, short clear gaps).
 */
public final class VenusAcidRainManager {
	private VenusAcidRainManager() {}

	public static final Identifier RAIN_SYNC = GalacticubeMod.id("venus_acid_rain_sync");

	/** Clear gaps: 20–90 seconds */
	private static final int CLEAR_MIN_TICKS = 20 * 20;
	private static final int CLEAR_MAX_TICKS = 20 * 90;

	/** Rain spells: 3–8 minutes */
	private static final int RAIN_MIN_TICKS = 20 * 60 * 3;
	private static final int RAIN_MAX_TICKS = 20 * 60 * 8;

	public static VenusAcidRainState get(ServerWorld world) {
		return world.getPersistentStateManager().getOrCreate(
				VenusAcidRainState::fromNbt,
				VenusAcidRainState::new,
				VenusAcidRainState.KEY
		);
	}

	public static void tick(ServerWorld world, int tickCounter) {
		VenusAcidRainState s = get(world);
		boolean dirty = false;

		if (s.rainTicksRemaining > 0) {
			s.rainTicksRemaining--;
			dirty = true;
			if (s.rainTicksRemaining <= 0) {
				s.ticksUntilNext = ThreadLocalRandom.current().nextInt(CLEAR_MIN_TICKS, CLEAR_MAX_TICKS + 1);
			}
		} else {
			s.ticksUntilNext--;
			dirty = true;
			if (s.ticksUntilNext <= 0) {
				startRain(s);
			}
		}

		if (dirty) s.markDirty();

		// Keep vanilla weather in sync so sky-darkening / rain gradient helpers stay consistent
		boolean raining = s.isActive();
		if (world.isRaining() != raining) {
			if (raining) {
				world.setWeather(0, Math.max(1, s.rainTicksRemaining), true, false);
			} else {
				world.setWeather(Math.max(1, s.ticksUntilNext), 0, false, false);
			}
		}

		if (tickCounter % 20 == 0) {
			float intensity = s.getIntensity();
			for (ServerPlayerEntity p : world.getPlayers()) {
				send(p, intensity);
			}
		}
	}

	private static void startRain(VenusAcidRainState s) {
		s.rainTotalTicks = ThreadLocalRandom.current().nextInt(RAIN_MIN_TICKS, RAIN_MAX_TICKS + 1);
		s.rainTicksRemaining = s.rainTotalTicks;
		s.ticksUntilNext = 0;
	}

	private static void send(ServerPlayerEntity player, float intensity) {
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeFloat(MathHelper.clamp(intensity, 0.0f, 1.0f));
		ServerPlayNetworking.send(player, RAIN_SYNC, buf);
	}
}

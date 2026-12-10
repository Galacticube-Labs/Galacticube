package ru.galacticube.gameplay.weather;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.items.BatteryItem;
import ru.galacticube.gameplay.suit.SpaceSuitComponent;

import java.util.concurrent.ThreadLocalRandom;

public final class MercurySolarStormManager {
	private MercurySolarStormManager() {}

	public static final Identifier STORM_SYNC = GalacticubeMod.id("mercury_solar_storm_sync");

	private static final int NEXT_MIN = 20 * 60 * 4;
	private static final int NEXT_MAX = 20 * 60 * 12;
	private static final int STORM_MIN = 20 * 25;
	private static final int STORM_MAX = 20 * 90;
	private static final int WARN_TICKS = 20 * 25;

	public static MercurySolarStormState get(ServerWorld world) {
		return world.getPersistentStateManager().getOrCreate(
				MercurySolarStormState::fromNbt,
				MercurySolarStormState::new,
				MercurySolarStormState.KEY
		);
	}

	public static boolean isActive(ServerWorld world) {
		return get(world).isActive();
	}

	public static void tick(ServerWorld world, int tickCounter) {
		MercurySolarStormState s = get(world);
		if (world.isRaining() || world.isThundering()) {
			world.setWeather(0, 0, false, false);
		}

		boolean dirty = false;
		if (s.warningTicks > 0) {
			s.warningTicks--;
			dirty = true;
			if (s.warningTicks == 0) {
				beginStorm(s);
			}
		} else if (s.stormTicksRemaining > 0) {
			s.stormTicksRemaining--;
			dirty = true;
		} else {
			s.ticksUntilNext--;
			if (s.ticksUntilNext <= 0) {
				s.warningTotalTicks = WARN_TICKS;
				s.warningTicks = WARN_TICKS;
				s.ticksUntilNext = ThreadLocalRandom.current().nextInt(NEXT_MIN, NEXT_MAX + 1);
				dirty = true;
			}
		}
		if (dirty) s.markDirty();

		// Sync every second while anything is happening; also pulse every 5s so clients don't desync
		boolean visual = s.isActive() || s.isWarning();
		if (tickCounter % 20 == 0 && (visual || tickCounter % 100 == 0)) {
			float intensity = s.getIntensity();
			float warnProg = s.getWarningProgress();
			boolean warn = s.isWarning();
			float visualStrength = s.getVisualStrength();
			for (ServerPlayerEntity p : world.getPlayers()) {
				sendStorm(p, intensity, warn, warnProg, visualStrength);
				if (warn && tickCounter % 40 == 0) {
					p.sendMessage(Text.translatable("message.galacticube.mercury.solar_storm_warning"), true);
				}
				if (s.isActive()) {
					applyStormToPlayer(p, intensity, tickCounter);
				}
			}
		}
	}

	private static void beginStorm(MercurySolarStormState s) {
		s.stormTotalTicks = ThreadLocalRandom.current().nextInt(STORM_MIN, STORM_MAX + 1);
		s.stormTicksRemaining = s.stormTotalTicks;
		s.warningTicks = 0;
	}

	private static void applyStormToPlayer(ServerPlayerEntity player, float intensity, int tickCounter) {
		var battery = SpaceSuitComponent.findBattery(player);
		if (!battery.isEmpty() && tickCounter % 20 == 0) {
			int drain = Math.max(1, Math.round(4 * intensity));
			BatteryItem.tryConsumeEnergy(battery, drain);
		}
		if (tickCounter % 60 == 0) {
			player.sendMessage(Text.translatable("message.galacticube.mercury.solar_storm_active"), true);
		}
	}

	private static void sendStorm(ServerPlayerEntity player, float intensity, boolean warning,
								  float warningProgress, float visualStrength) {
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeFloat(MathHelper.clamp(intensity, 0.0f, 1.0f));
		buf.writeBoolean(warning);
		buf.writeFloat(MathHelper.clamp(warningProgress, 0.0f, 1.0f));
		buf.writeFloat(MathHelper.clamp(visualStrength, 0.0f, 1.0f));
		ServerPlayNetworking.send(player, STORM_SYNC, buf);
	}
}

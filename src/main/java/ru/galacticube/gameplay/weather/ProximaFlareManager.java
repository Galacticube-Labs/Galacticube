package ru.galacticube.gameplay.weather;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameRules;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.items.BatteryItem;
import ru.galacticube.gameplay.suit.SpaceSuitComponent;
import ru.galacticube.gameplay.suit.SuitType;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Proxima Centauri flares (Proxima b / Proxima d) — modelled on the Mercury solar storm.
 * <p>
 * Warning countdown → flare. While a flare is active: batteries drain, and players under open sky
 * without a full THERMAL suit are burned. Proxima d flares more often, last longer and hit harder.
 * Proxima d also runs a fast day cycle (no {@code fixed_time}; the manager advances time).
 */
public final class ProximaFlareManager {
	private ProximaFlareManager() {}

	public static final Identifier FLARE_SYNC = GalacticubeMod.id("proxima_flare_sync");

	/** Tick profile of a flare world. */
	private record Profile(int nextMin, int nextMax, int flareMin, int flareMax, int warn,
						   float burn, int drainOpen, int drainCovered) {}

	private static final Profile PROXIMA_B = new Profile(20 * 60 * 3, 20 * 60 * 8, 20 * 20, 20 * 60, 20 * 20, 3.0f, 5, 1);
	private static final Profile PROXIMA_D = new Profile(20 * 90, 20 * 60 * 4, 20 * 25, 20 * 75, 20 * 15, 5.0f, 9, 2);

	/** Extra time-of-day ticks per tick on Proxima d (1/5 day length). */
	private static final int D_DAY_SPEEDUP = 4;

	public static boolean isFlareWorld(RegistryKey<World> key) {
		return key.equals(GCDimensions.PROXIMA_B_WORLD) || key.equals(GCDimensions.PROXIMA_D_WORLD);
	}

	private static Profile profileFor(ServerWorld world) {
		return world.getRegistryKey().equals(GCDimensions.PROXIMA_D_WORLD) ? PROXIMA_D : PROXIMA_B;
	}

	public static State get(ServerWorld world) {
		return world.getPersistentStateManager().getOrCreate(State::fromNbt, State::new, State.KEY);
	}

	public static boolean isActive(ServerWorld world) {
		return get(world).isActive();
	}

	public static void tick(ServerWorld world, int tickCounter) {
		Profile prof = profileFor(world);
		State s = get(world);

		if (world.isRaining() || world.isThundering()) {
			world.setWeather(0, 0, false, false);
		}
		// Proxima d: short day
		if (world.getRegistryKey().equals(GCDimensions.PROXIMA_D_WORLD)
				&& world.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE)) {
			world.setTimeOfDay(world.getTimeOfDay() + D_DAY_SPEEDUP);
		}

		boolean dirty = false;
		if (s.warningTicks > 0) {
			s.warningTicks--;
			dirty = true;
			if (s.warningTicks == 0) {
				s.flareTotalTicks = ThreadLocalRandom.current().nextInt(prof.flareMin(), prof.flareMax() + 1);
				s.flareTicksRemaining = s.flareTotalTicks;
			}
		} else if (s.flareTicksRemaining > 0) {
			s.flareTicksRemaining--;
			dirty = true;
		} else {
			s.ticksUntilNext--;
			if (s.ticksUntilNext <= 0) {
				s.warningTotalTicks = prof.warn();
				s.warningTicks = prof.warn();
				s.ticksUntilNext = ThreadLocalRandom.current().nextInt(prof.nextMin(), prof.nextMax() + 1);
				dirty = true;
			}
		}
		if (dirty) s.markDirty();

		boolean visual = s.isActive() || s.isWarning();
		if (tickCounter % 20 != 0) return;
		if (!visual && tickCounter % 100 != 0) return;

		float intensity = s.getIntensity();
		float warnProg = s.getWarningProgress();
		boolean warn = s.isWarning();
		float visualStrength = s.getVisualStrength();
		for (ServerPlayerEntity p : world.getPlayers()) {
			send(p, intensity, warn, warnProg, visualStrength);
			if (warn && tickCounter % 40 == 0) {
				p.sendMessage(Text.translatable("message.galacticube.proxima.flare_warning"), true);
			}
			if (s.isActive()) applyFlare(world, p, prof, intensity, tickCounter);
		}
	}

	private static void applyFlare(ServerWorld world, ServerPlayerEntity player, Profile prof,
								   float intensity, int tickCounter) {
		boolean open = world.isSkyVisible(player.getBlockPos());
		var battery = SpaceSuitComponent.findBattery(player);
		if (!battery.isEmpty()) {
			int base = open ? prof.drainOpen() : prof.drainCovered();
			BatteryItem.tryConsumeEnergy(battery, Math.max(1, Math.round(base * intensity)));
		}
		if (tickCounter % 60 == 0) {
			player.sendMessage(Text.translatable("message.galacticube.proxima.flare_active"), true);
		}
		if (!open || intensity < 0.25f) return;

		SuitType suit = SuitType.wornFullSet(player);
		if (suit == null || !suit.protectsHeat()) {
			player.damage(player.getDamageSources().magic(), prof.burn() * intensity);
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 60, 0, true, false, false));
			if (tickCounter % 60 == 0) {
				player.sendMessage(Text.translatable("message.galacticube.proxima.flare_burn"), true);
			}
		}
	}

	private static void send(ServerPlayerEntity player, float intensity, boolean warning,
							 float warningProgress, float visualStrength) {
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeFloat(MathHelper.clamp(intensity, 0f, 1f));
		buf.writeBoolean(warning);
		buf.writeFloat(MathHelper.clamp(warningProgress, 0f, 1f));
		buf.writeFloat(MathHelper.clamp(visualStrength, 0f, 1f));
		ServerPlayNetworking.send(player, FLARE_SYNC, buf);
	}

	/** Per-world persistent flare state. */
	public static class State extends PersistentState {
		public static final String KEY = "galacticube_proxima_flare";

		int ticksUntilNext = 20 * 60 * 2;
		int flareTicksRemaining = 0;
		int flareTotalTicks = 0;
		int warningTicks = 0;
		int warningTotalTicks = 0;

		public boolean isActive() {
			return flareTicksRemaining > 0;
		}

		public boolean isWarning() {
			return warningTicks > 0 && !isActive();
		}

		public float getWarningProgress() {
			if (!isWarning() || warningTotalTicks <= 0) return 0f;
			return 1f - (warningTicks / (float) warningTotalTicks);
		}

		public float getIntensity() {
			if (flareTotalTicks <= 0 || flareTicksRemaining <= 0) return 0f;
			int elapsed = flareTotalTicks - flareTicksRemaining;
			int ramp = 20 * 5;
			float in = Math.min(1f, elapsed / (float) ramp);
			float out = Math.min(1f, flareTicksRemaining / (float) ramp);
			return Math.min(in, out);
		}

		public float getVisualStrength() {
			if (isActive()) return getIntensity();
			if (isWarning()) return 0.2f + 0.5f * getWarningProgress();
			return 0f;
		}

		@Override
		public NbtCompound writeNbt(NbtCompound nbt) {
			nbt.putInt("ticksUntilNext", ticksUntilNext);
			nbt.putInt("flareTicksRemaining", flareTicksRemaining);
			nbt.putInt("flareTotalTicks", flareTotalTicks);
			nbt.putInt("warningTicks", warningTicks);
			nbt.putInt("warningTotalTicks", warningTotalTicks);
			return nbt;
		}

		public static State fromNbt(NbtCompound nbt) {
			State s = new State();
			s.ticksUntilNext = nbt.getInt("ticksUntilNext");
			s.flareTicksRemaining = nbt.getInt("flareTicksRemaining");
			s.flareTotalTicks = nbt.getInt("flareTotalTicks");
			s.warningTicks = nbt.getInt("warningTicks");
			s.warningTotalTicks = nbt.getInt("warningTotalTicks");
			return s;
		}
	}
}

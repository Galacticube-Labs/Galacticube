package ru.galacticube.gameplay.weather;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.PersistentState;

public class VenusAcidRainState extends PersistentState {
	public static final String KEY = "galacticube_venus_acid_rain";

	/** Ticks of current rain left (0 = clear). */
	public int rainTicksRemaining;
	public int rainTotalTicks;
	/** Ticks until next rain while clear. */
	public int ticksUntilNext;

	public VenusAcidRainState() {
		// Start raining almost immediately after world load
		this.ticksUntilNext = 20 * 5;
	}

	public boolean isActive() {
		return rainTicksRemaining > 0;
	}

	public float getIntensity() {
		if (rainTicksRemaining <= 0 || rainTotalTicks <= 0) return 0.0f;
		float t = rainTicksRemaining / (float) rainTotalTicks;
		// Soft fade in/out
		float edge = 0.12f;
		if (t > 1.0f - edge) return (1.0f - t) / edge;
		if (t < edge) return t / edge;
		return 1.0f;
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt) {
		nbt.putInt("rainTicksRemaining", rainTicksRemaining);
		nbt.putInt("rainTotalTicks", rainTotalTicks);
		nbt.putInt("ticksUntilNext", ticksUntilNext);
		return nbt;
	}

	public static VenusAcidRainState fromNbt(NbtCompound nbt) {
		VenusAcidRainState s = new VenusAcidRainState();
		s.rainTicksRemaining = nbt.getInt("rainTicksRemaining");
		s.rainTotalTicks = nbt.getInt("rainTotalTicks");
		s.ticksUntilNext = nbt.getInt("ticksUntilNext");
		return s;
	}
}

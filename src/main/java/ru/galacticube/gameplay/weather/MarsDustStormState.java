package ru.galacticube.gameplay.weather;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.PersistentState;

public class MarsDustStormState extends PersistentState {
	public static final String KEY = "galacticube_mars_dust_storm";

	int ticksUntilNext = 20 * 60 * 5; // default 5 min
	int stormTicksRemaining = 0;
	int stormTotalTicks = 0;

	public boolean isActive() {
		return stormTicksRemaining > 0;
	}

	public float getIntensity() {
		if (stormTotalTicks <= 0 || stormTicksRemaining <= 0) return 0.0f;
		int elapsed = stormTotalTicks - stormTicksRemaining;
		// 8s warning ramp so the storm builds instead of popping in
		int ramp = 20 * 8;
		float in = Math.min(1.0f, elapsed / (float) ramp);
		float out = Math.min(1.0f, stormTicksRemaining / (float) ramp);
		return Math.min(in, out);
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt) {
		nbt.putInt("ticksUntilNext", ticksUntilNext);
		nbt.putInt("stormTicksRemaining", stormTicksRemaining);
		nbt.putInt("stormTotalTicks", stormTotalTicks);
		return nbt;
	}

	public static MarsDustStormState fromNbt(NbtCompound nbt) {
		MarsDustStormState s = new MarsDustStormState();
		s.ticksUntilNext = nbt.getInt("ticksUntilNext");
		s.stormTicksRemaining = nbt.getInt("stormTicksRemaining");
		s.stormTotalTicks = nbt.getInt("stormTotalTicks");
		return s;
	}
}


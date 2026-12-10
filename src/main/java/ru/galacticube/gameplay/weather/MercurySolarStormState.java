package ru.galacticube.gameplay.weather;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.PersistentState;

public class MercurySolarStormState extends PersistentState {
	public static final String KEY = "galacticube_mercury_solar_storm";

	int ticksUntilNext = 20 * 60 * 4;
	int stormTicksRemaining = 0;
	int stormTotalTicks = 0;
	int warningTicks = 0;
	int warningTotalTicks = 0;

	public boolean isActive() {
		return stormTicksRemaining > 0;
	}

	public boolean isWarning() {
		return warningTicks > 0 && !isActive();
	}

	/** 0..1 during warning countdown (ramps up as the storm approaches). */
	public float getWarningProgress() {
		if (!isWarning() || warningTotalTicks <= 0) return 0.0f;
		return 1.0f - (warningTicks / (float) warningTotalTicks);
	}

	public float getIntensity() {
		if (stormTotalTicks <= 0 || stormTicksRemaining <= 0) return 0.0f;
		int elapsed = stormTotalTicks - stormTicksRemaining;
		int ramp = 20 * 8;
		float in = Math.min(1.0f, elapsed / (float) ramp);
		float out = Math.min(1.0f, stormTicksRemaining / (float) ramp);
		return Math.min(in, out);
	}

	/** Combined visual strength: warning approach + active storm. */
	public float getVisualStrength() {
		if (isActive()) return getIntensity();
		if (isWarning()) return 0.25f + 0.55f * getWarningProgress();
		return 0.0f;
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt) {
		nbt.putInt("ticksUntilNext", ticksUntilNext);
		nbt.putInt("stormTicksRemaining", stormTicksRemaining);
		nbt.putInt("stormTotalTicks", stormTotalTicks);
		nbt.putInt("warningTicks", warningTicks);
		nbt.putInt("warningTotalTicks", warningTotalTicks);
		return nbt;
	}

	public static MercurySolarStormState fromNbt(NbtCompound nbt) {
		MercurySolarStormState s = new MercurySolarStormState();
		s.ticksUntilNext = nbt.getInt("ticksUntilNext");
		s.stormTicksRemaining = nbt.getInt("stormTicksRemaining");
		s.stormTotalTicks = nbt.getInt("stormTotalTicks");
		s.warningTicks = nbt.getInt("warningTicks");
		s.warningTotalTicks = nbt.getInt("warningTotalTicks");
		return s;
	}
}

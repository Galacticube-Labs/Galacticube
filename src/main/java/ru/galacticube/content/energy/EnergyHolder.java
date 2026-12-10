package ru.galacticube.content.energy;

/**
 * A block entity that can store Galacticube Energy (GE).
 * Generators produce and {@link #canExtract() extract}; machines/chargers {@link #canReceive() receive}.
 */
public interface EnergyHolder {
	int getStoredEnergy();

	int getEnergyCapacity();

	/** @return amount actually inserted (0..max). */
	int insertEnergy(int max);

	/** @return amount actually extracted (0..max). */
	int extractEnergy(int max);

	default boolean canReceive() {
		return true;
	}

	default boolean canExtract() {
		return false;
	}
}

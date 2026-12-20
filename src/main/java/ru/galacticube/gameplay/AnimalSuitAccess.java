package ru.galacticube.gameplay;

/**
 * Duck interface applied to {@link net.minecraft.entity.LivingEntity} via mixin.
 * Must NOT live under {@code ru.galacticube.mixin} (Mixin forbids direct refs there).
 */
public interface AnimalSuitAccess {
	boolean galacticube$hasAnimalSuit();

	int galacticube$getAnimalSuitOxygen();

	int galacticube$getAnimalSuitMaxOxygen();

	void galacticube$setAnimalSuit(boolean equipped, int oxygen, int maxOxygen);

	void galacticube$setAnimalSuitOxygen(int oxygen);
}

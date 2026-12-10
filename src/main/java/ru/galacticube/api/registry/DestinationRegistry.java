package ru.galacticube.api.registry;

import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import ru.galacticube.api.registry.model.Destination;

import java.util.Collection;
import java.util.Optional;

public interface DestinationRegistry {
	Destination register(Destination destination);

	Optional<Destination> find(String rawIdOrShortName);

	Optional<Destination> get(Identifier id);

	Optional<Destination> byWorld(RegistryKey<World> worldKey);

	Collection<Destination> all();

	void freeze();

	boolean isFrozen();
}

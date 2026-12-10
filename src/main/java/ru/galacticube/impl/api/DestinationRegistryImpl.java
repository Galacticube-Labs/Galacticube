package ru.galacticube.impl.api;

import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import ru.galacticube.api.registry.DestinationRegistry;
import ru.galacticube.api.registry.model.Destination;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class DestinationRegistryImpl implements DestinationRegistry {
	private final Map<Identifier, Destination> byId = new LinkedHashMap<>();
	private boolean frozen;

	@Override
	public Destination register(Destination destination) {
		if (frozen) {
			throw new IllegalStateException("DestinationRegistry is frozen");
		}
		byId.put(destination.id(), destination);
		return destination;
	}

	@Override
	public Optional<Destination> find(String rawIdOrShortName) {
		if (rawIdOrShortName == null || rawIdOrShortName.isEmpty()) return Optional.empty();
		Identifier full = Identifier.tryParse(rawIdOrShortName);
		if (full != null && byId.containsKey(full)) {
			return Optional.of(byId.get(full));
		}
		String shortName = rawIdOrShortName.contains(":")
				? rawIdOrShortName.substring(rawIdOrShortName.indexOf(':') + 1)
				: rawIdOrShortName;
		for (Destination d : byId.values()) {
			if (d.shortName().equals(shortName) || d.matches(rawIdOrShortName)) {
				return Optional.of(d);
			}
		}
		return Optional.empty();
	}

	@Override
	public Optional<Destination> get(Identifier id) {
		return Optional.ofNullable(byId.get(id));
	}

	@Override
	public Optional<Destination> byWorld(RegistryKey<World> worldKey) {
		if (worldKey == null) return Optional.empty();
		for (Destination d : byId.values()) {
			if (d.worldKey().equals(worldKey)) return Optional.of(d);
		}
		return Optional.empty();
	}

	@Override
	public Collection<Destination> all() {
		return Collections.unmodifiableCollection(byId.values());
	}

	@Override
	public void freeze() {
		frozen = true;
	}

	@Override
	public boolean isFrozen() {
		return frozen;
	}
}

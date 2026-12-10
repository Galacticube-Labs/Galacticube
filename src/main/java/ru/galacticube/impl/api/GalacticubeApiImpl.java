package ru.galacticube.impl.api;

import ru.galacticube.api.GalacticubeApi;
import ru.galacticube.api.registry.DestinationRegistry;
import ru.galacticube.api.registry.GalaxyRegistry;

public final class GalacticubeApiImpl implements GalacticubeApi {
	private final GalaxyRegistry galaxyRegistry;
	private final DestinationRegistry destinationRegistry;

	public GalacticubeApiImpl(GalaxyRegistry galaxyRegistry, DestinationRegistry destinationRegistry) {
		this.galaxyRegistry = galaxyRegistry;
		this.destinationRegistry = destinationRegistry;
	}

	@Override
	public GalaxyRegistry galaxy() {
		return galaxyRegistry;
	}

	@Override
	public DestinationRegistry destinations() {
		return destinationRegistry;
	}
}



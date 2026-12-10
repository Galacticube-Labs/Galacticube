package ru.galacticube.api;

import ru.galacticube.api.registry.DestinationRegistry;
import ru.galacticube.api.registry.GalaxyRegistry;

/**
 * Stable API surface for addons. Keep changes backward-compatible.
 *
 * <p>Register systems/objects/destinations from a {@code galacticube:addon} entrypoint
 * before registries freeze.
 */
public interface GalacticubeApi {
	/** Semver of this API surface (addons may require a minimum). */
	String API_VERSION = "2.1.0";

	GalaxyRegistry galaxy();

	/** Rocket travel targets (dimension + min rocket level + environment). */
	DestinationRegistry destinations();
}

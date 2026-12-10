package ru.galacticube.api.registry.model;

/**
 * Extra planetary hazards for addon destinations (beyond vacuum / breathable).
 * Core worlds (Mars, Venus, …) keep their dedicated weather managers.
 */
public record PlanetEnvironment(
		boolean mildNightCold,
		boolean extremeCold,
		boolean extremeHeat,
		boolean acid,
		boolean oceanWorld
) {
	public static final PlanetEnvironment NONE =
			new PlanetEnvironment(false, false, false, false, false);

	public static PlanetEnvironment none() {
		return NONE;
	}

	public PlanetEnvironment withMildNightCold(boolean v) {
		return new PlanetEnvironment(v, extremeCold, extremeHeat, acid, oceanWorld);
	}

	public PlanetEnvironment withExtremeCold(boolean v) {
		return new PlanetEnvironment(mildNightCold, v, extremeHeat, acid, oceanWorld);
	}

	public PlanetEnvironment withExtremeHeat(boolean v) {
		return new PlanetEnvironment(mildNightCold, extremeCold, v, acid, oceanWorld);
	}

	public PlanetEnvironment withAcid(boolean v) {
		return new PlanetEnvironment(mildNightCold, extremeCold, extremeHeat, v, oceanWorld);
	}

	public PlanetEnvironment withOceanWorld(boolean v) {
		return new PlanetEnvironment(mildNightCold, extremeCold, extremeHeat, acid, v);
	}

	public boolean hasAnyHazard() {
		return mildNightCold || extremeCold || extremeHeat || acid;
	}
}

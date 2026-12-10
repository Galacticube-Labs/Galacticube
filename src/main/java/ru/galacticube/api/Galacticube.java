package ru.galacticube.api;

/**
 * Static access point for Galacticube API.
 * Used by client code to access the API instance.
 */
public final class Galacticube {
	private static GalacticubeApi apiInstance;

	/**
	 * Sets the API instance (called during mod initialization).
	 * @param api The API instance to use
	 */
	public static void setApi(GalacticubeApi api) {
		apiInstance = api;
	}

	/**
	 * Gets the API instance.
	 * @return The API instance, or null if not initialized yet
	 */
	public static GalacticubeApi api() {
		return apiInstance;
	}

	private Galacticube() {}
}


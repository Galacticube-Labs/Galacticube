package ru.galacticube.api;

/**
 * Addon entrypoint for Galacticube.
 *
 * Register this in your addon's fabric.mod.json:
 *
 * "entrypoints": {
 *   "galacticube:addon": ["your.package.YourAddonEntrypoint"]
 * }
 */
public interface GalacticubeAddon {
	void onInitialize(GalacticubeApi api);
}



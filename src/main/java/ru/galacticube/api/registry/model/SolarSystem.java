package ru.galacticube.api.registry.model;

import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * A star system on the galactic map.
 *
 * @param sortOrder           lower = higher in the systems list (Sol = 0)
 * @param companionSystemId   optional binary companion drawn next to this star
 * @param nameKey             lang key; {@code null} → {@code gui.galacticube.system.<path>}
 * @param shortKey            lang key for map label; {@code null} → {@code ..._short}
 * @param headerKey           lang key for panel header; {@code null} → {@code ..._header}
 * @param listedInNavigator   if false, hidden from the systems dropdown (still on companion maps)
 */
public record SolarSystem(
		Identifier id,
		StarType starType,
		int starColorArgb,
		float radiation,
		float starSize,
		int sortOrder,
		@Nullable Identifier companionSystemId,
		@Nullable String nameKey,
		@Nullable String shortKey,
		@Nullable String headerKey,
		boolean listedInNavigator
) {
	public SolarSystem {
		if (id == null) throw new IllegalArgumentException("SolarSystem id is required");
		if (starType == null) starType = StarType.G;
	}

	/** Backward-compatible constructor (sortOrder 0, no companion, default lang keys). */
	public SolarSystem(Identifier id, StarType starType, int starColorArgb, float radiation, float starSize) {
		this(id, starType, starColorArgb, radiation, starSize, 0, null, null, null, null, true);
	}

	public String resolvedNameKey() {
		return nameKey != null ? nameKey : "gui.galacticube.system." + id.getPath();
	}

	public String resolvedShortKey() {
		return shortKey != null ? shortKey : "gui.galacticube.system." + id.getPath() + "_short";
	}

	public String resolvedHeaderKey() {
		return headerKey != null ? headerKey : "gui.galacticube.system." + id.getPath() + "_header";
	}

	public SolarSystem withSortOrder(int order) {
		return new SolarSystem(id, starType, starColorArgb, radiation, starSize,
				order, companionSystemId, nameKey, shortKey, headerKey, listedInNavigator);
	}

	public SolarSystem withCompanion(@Nullable Identifier companionId) {
		return new SolarSystem(id, starType, starColorArgb, radiation, starSize,
				sortOrder, companionId, nameKey, shortKey, headerKey, listedInNavigator);
	}

	public SolarSystem withDisplayKeys(@Nullable String name, @Nullable String shortName, @Nullable String header) {
		return new SolarSystem(id, starType, starColorArgb, radiation, starSize,
				sortOrder, companionSystemId, name, shortName, header, listedInNavigator);
	}

	/** Hide from the navigator list (e.g. Proxima shown on the Alpha Centauri A/B map). */
	public SolarSystem withListedInNavigator(boolean listed) {
		return new SolarSystem(id, starType, starColorArgb, radiation, starSize,
				sortOrder, companionSystemId, nameKey, shortKey, headerKey, listed);
	}

	public SolarSystem with(
			Identifier newId,
			StarType newStarType,
			Integer newStarColorArgb,
			Float newRadiation,
			Float newStarSize
	) {
		return new SolarSystem(
				newId != null ? newId : this.id,
				newStarType != null ? newStarType : this.starType,
				newStarColorArgb != null ? newStarColorArgb : this.starColorArgb,
				newRadiation != null ? newRadiation : this.radiation,
				newStarSize != null ? newStarSize : this.starSize,
				this.sortOrder,
				this.companionSystemId,
				this.nameKey,
				this.shortKey,
				this.headerKey,
				this.listedInNavigator
		);
	}
}

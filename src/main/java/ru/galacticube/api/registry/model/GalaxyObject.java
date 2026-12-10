package ru.galacticube.api.registry.model;

import net.minecraft.util.Identifier;

/**
 * A planet/moon/belt-like object in a solar system.
 * Client UIs can use these fields for rendering (orbits, icons, etc).
 */
public record GalaxyObject(
		Identifier id,
		Identifier systemId,
		GalaxyObjectType type,
		String translationKey,
		String iconPath,
		int orbitIndex,
		float size,
		boolean selectable,
		Identifier parentId  // ID родительского объекта (для спутников газовых гигантов)
) {
	/**
	 * Создает новый GalaxyObject с указанным parentId.
	 * Для спутников gas giants parentId должен указывать на ID газового гиганта.
	 */
	public GalaxyObject {
		// Compact constructor для валидации
		if (type == GalaxyObjectType.MOON && parentId == null) {
			throw new IllegalArgumentException("MOON objects must have a parentId");
		}
	}
	
	/**
	 * Создает копию объекта с обновленными полями.
	 * Используется для модификации зарегистрированных объектов.
	 * Передайте null для полей, которые не нужно изменять.
	 */
	public GalaxyObject with(
			Identifier newId,
			Identifier newSystemId,
			GalaxyObjectType newType,
			String newTranslationKey,
			String newIconPath,
			Integer newOrbitIndex,
			Float newSize,
			Boolean newSelectable,
			Identifier newParentId
	) {
		return new GalaxyObject(
			newId != null ? newId : this.id,
			newSystemId != null ? newSystemId : this.systemId,
			newType != null ? newType : this.type,
			newTranslationKey != null ? newTranslationKey : this.translationKey,
			newIconPath != null ? newIconPath : this.iconPath,
			newOrbitIndex != null ? newOrbitIndex : this.orbitIndex,
			newSize != null ? newSize : this.size,
			newSelectable != null ? newSelectable : this.selectable,
			newParentId != null ? newParentId : this.parentId
		);
	}
	
	/**
	 * Создает копию объекта с обновленным parentId.
	 */
	public GalaxyObject withParent(Identifier newParentId) {
		return new GalaxyObject(
			this.id, this.systemId, this.type, this.translationKey,
			this.iconPath, this.orbitIndex, this.size, this.selectable,
			newParentId
		);
	}
}



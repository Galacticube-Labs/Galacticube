package ru.galacticube.api.registry;

import net.minecraft.util.Identifier;
import ru.galacticube.api.registry.model.GalaxyObject;
import ru.galacticube.api.registry.model.SolarSystem;

import java.util.List;
import java.util.Optional;

public interface GalaxyRegistry {
	// Регистрация
	SolarSystem registerSystem(SolarSystem system);
	GalaxyObject registerObject(GalaxyObject object);

	// Получение данных
	List<SolarSystem> getSystems();
	List<GalaxyObject> getObjects();
	List<GalaxyObject> getObjects(Identifier systemId);
	Optional<SolarSystem> getSystem(Identifier id);
	Optional<GalaxyObject> getObject(Identifier id);
	
	// Получение спутников
	List<GalaxyObject> getMoons(Identifier parentId);
	
	// Модификация (создает новый объект и заменяет старый)
	SolarSystem updateSystem(Identifier id, SolarSystem newSystem);
	GalaxyObject updateObject(Identifier id, GalaxyObject newObject);
	
	// Удаление
	boolean removeSystem(Identifier id);
	boolean removeObject(Identifier id);

	// Состояние реестра
	void freeze();
	boolean isFrozen();
	void unfreeze(); // Для отладки и специальных случаев
}



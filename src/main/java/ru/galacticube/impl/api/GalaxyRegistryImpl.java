package ru.galacticube.impl.api;

import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.api.event.PlanetRegisterCallback;
import ru.galacticube.api.event.SystemRegisterCallback;
import ru.galacticube.api.registry.GalaxyRegistry;
import ru.galacticube.api.registry.model.GalaxyObject;
import ru.galacticube.api.registry.model.GalaxyObjectType;
import ru.galacticube.api.registry.model.SolarSystem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class GalaxyRegistryImpl implements GalaxyRegistry {
	private final Map<Identifier, SolarSystem> systems = new LinkedHashMap<>();
	private final Map<Identifier, GalaxyObject> objects = new LinkedHashMap<>();
	private boolean frozen = false;

	@Override
	public SolarSystem registerSystem(SolarSystem system) {
		if (frozen) throw new IllegalStateException("GalaxyRegistry is frozen");
		if (system == null) throw new IllegalArgumentException("System cannot be null");
		if (system.id() == null) throw new IllegalArgumentException("System ID cannot be null");
		
		// Проверка на дубликаты
		if (systems.containsKey(system.id())) {
			GalacticubeMod.LOGGER.warn("System {} is already registered, replacing with new system", system.id());
		}
		
		systems.put(system.id(), system);
		SystemRegisterCallback.EVENT.invoker().onSystemRegister(system);
		return system;
	}

	@Override
	public GalaxyObject registerObject(GalaxyObject object) {
		if (frozen) throw new IllegalStateException("GalaxyRegistry is frozen");
		if (object == null) throw new IllegalArgumentException("Object cannot be null");
		if (object.id() == null) throw new IllegalArgumentException("Object ID cannot be null");
		if (object.systemId() == null) throw new IllegalArgumentException("Object systemId cannot be null");
		
		// Валидация: проверка существования системы
		if (!systems.containsKey(object.systemId())) {
			throw new IllegalArgumentException("System " + object.systemId() + " does not exist. Register the system first.");
		}
		
		// Валидация: для спутников проверяем существование родительского объекта
		if (object.type() == GalaxyObjectType.MOON && object.parentId() != null) {
			if (!objects.containsKey(object.parentId())) {
				throw new IllegalArgumentException("Parent object " + object.parentId() + " does not exist for moon " + object.id() + ". Register the parent object first.");
			}
			GalaxyObject parent = objects.get(object.parentId());
			if (parent.type() != GalaxyObjectType.GAS_GIANT && parent.type() != GalaxyObjectType.PLANET) {
				throw new IllegalArgumentException("Parent object " + object.parentId() + " must be a GAS_GIANT or PLANET, but is " + parent.type());
			}
		}
		
		// Проверка на дубликаты
		if (objects.containsKey(object.id())) {
			GalacticubeMod.LOGGER.warn("Object {} is already registered, replacing with new object", object.id());
		}
		
		objects.put(object.id(), object);
		PlanetRegisterCallback.EVENT.invoker().onPlanetRegister(object);
		return object;
	}

	@Override
	public List<SolarSystem> getSystems() {
		ArrayList<SolarSystem> list = new ArrayList<>(systems.values());
		list.sort(Comparator
				.comparingInt(SolarSystem::sortOrder)
				.thenComparing(s -> s.id().toString()));
		return List.copyOf(list);
	}

	@Override
	public List<GalaxyObject> getObjects() {
		return List.copyOf(objects.values());
	}

	@Override
	public List<GalaxyObject> getObjects(Identifier systemId) {
		if (systemId == null) return List.of();
		ArrayList<GalaxyObject> out = new ArrayList<>();
		for (GalaxyObject obj : objects.values()) {
			if (obj.systemId().equals(systemId)) out.add(obj);
		}
		return out;
	}

	@Override
	public Optional<SolarSystem> getSystem(Identifier id) {
		if (id == null) return Optional.empty();
		return Optional.ofNullable(systems.get(id));
	}

	@Override
	public Optional<GalaxyObject> getObject(Identifier id) {
		if (id == null) return Optional.empty();
		return Optional.ofNullable(objects.get(id));
	}
	
	@Override
	public List<GalaxyObject> getMoons(Identifier parentId) {
		if (parentId == null) return List.of();
		ArrayList<GalaxyObject> moons = new ArrayList<>();
		for (GalaxyObject obj : objects.values()) {
			if (obj.type() == GalaxyObjectType.MOON && parentId.equals(obj.parentId())) {
				moons.add(obj);
			}
		}
		return moons;
	}
	
	@Override
	public SolarSystem updateSystem(Identifier id, SolarSystem newSystem) {
		if (frozen) throw new IllegalStateException("GalaxyRegistry is frozen");
		if (id == null) throw new IllegalArgumentException("System ID cannot be null");
		if (newSystem == null) throw new IllegalArgumentException("New system cannot be null");
		if (!systems.containsKey(id)) {
			throw new IllegalArgumentException("System " + id + " does not exist");
		}
		
		// Проверка, что ID совпадает
		if (!id.equals(newSystem.id())) {
			GalacticubeMod.LOGGER.warn("Updating system with different ID: {} -> {}", id, newSystem.id());
		}
		
		systems.put(newSystem.id(), newSystem);
		SystemRegisterCallback.EVENT.invoker().onSystemRegister(newSystem);
		return newSystem;
	}
	
	@Override
	public GalaxyObject updateObject(Identifier id, GalaxyObject newObject) {
		if (frozen) throw new IllegalStateException("GalaxyRegistry is frozen");
		if (id == null) throw new IllegalArgumentException("Object ID cannot be null");
		if (newObject == null) throw new IllegalArgumentException("New object cannot be null");
		if (!objects.containsKey(id)) {
			throw new IllegalArgumentException("Object " + id + " does not exist");
		}
		
		// Валидация новой системы
		if (!systems.containsKey(newObject.systemId())) {
			throw new IllegalArgumentException("System " + newObject.systemId() + " does not exist");
		}
		
		// Валидация родительского объекта для спутников
		if (newObject.type() == GalaxyObjectType.MOON && newObject.parentId() != null) {
			if (!objects.containsKey(newObject.parentId())) {
				throw new IllegalArgumentException("Parent object " + newObject.parentId() + " does not exist");
			}
		}
		
		objects.put(newObject.id(), newObject);
		PlanetRegisterCallback.EVENT.invoker().onPlanetRegister(newObject);
		return newObject;
	}
	
	@Override
	public boolean removeSystem(Identifier id) {
		if (frozen) throw new IllegalStateException("GalaxyRegistry is frozen");
		if (id == null) return false;
		
		// Проверяем, есть ли объекты в этой системе
		List<GalaxyObject> systemObjects = getObjects(id);
		if (!systemObjects.isEmpty()) {
			GalacticubeMod.LOGGER.warn("Removing system {} with {} objects. Objects will remain but may be invalid.", id, systemObjects.size());
		}
		
		return systems.remove(id) != null;
	}
	
	@Override
	public boolean removeObject(Identifier id) {
		if (frozen) throw new IllegalStateException("GalaxyRegistry is frozen");
		if (id == null) return false;
		
		// Проверяем, есть ли спутники у этого объекта
		List<GalaxyObject> moons = getMoons(id);
		if (!moons.isEmpty()) {
			GalacticubeMod.LOGGER.warn("Removing object {} with {} moons. Moons will remain but may be invalid.", id, moons.size());
		}
		
		return objects.remove(id) != null;
	}

	@Override
	public void freeze() {
		this.frozen = true;
	}

	@Override
	public boolean isFrozen() {
		return frozen;
	}
	
	@Override
	public void unfreeze() {
		// Только для отладки и специальных случаев
		// В продакшене использовать с осторожностью
		this.frozen = false;
		GalacticubeMod.LOGGER.warn("GalaxyRegistry has been unfrozen. This should only be used for debugging or special cases.");
	}
}



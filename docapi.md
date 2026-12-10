# Galacticube Addon API Documentation

**Версия API:** 2.0.0-alpha  
**Minecraft:** 1.20.1  
**Fabric Loader:** 0.15.11+

---

## Содержание

1. [Введение](#введение)
2. [Настройка проекта](#настройка-проекта)
3. [Базовый пример аддона](#базовый-пример-аддона)
4. [API Reference](#api-reference)
5. [Регистрация солнечных систем](#регистрация-солнечных-систем)
6. [Регистрация планет и объектов](#регистрация-планет-и-объектов)
7. [События (Callbacks)](#события-callbacks)
8. [Работа с реестром](#работа-с-реестром)
9. [Примеры использования](#примеры-использования)
10. [Лучшие практики](#лучшие-практики)
11. [Ограничения и известные проблемы](#ограничения-и-известные-проблемы)

---

## Введение

Galacticube Addon API позволяет разработчикам создавать собственные аддоны, которые расширяют функциональность Galacticube. Аддоны могут:

- Добавлять новые солнечные системы
- Регистрировать планеты, спутники, газовые гиганты и астероидные пояса
- Подписываться на события регистрации объектов
- Получать доступ к реестру галактики

### Основные принципы

- **Стабильность API**: Все публичные классы в пакете `ru.galacticube.api.*` являются частью стабильного API и не будут изменяться без обратной совместимости
- **Entrypoint система**: Аддоны регистрируются через Fabric entrypoint `galacticube:addon`
- **Реестр замораживается**: После инициализации всех аддонов реестр замораживается, и дальнейшие изменения невозможны

---

## Настройка проекта

### 1. Зависимости в `build.gradle`

```gradle
dependencies {
    minecraft "com.mojang:minecraft:1.20.1"
    mappings "net.fabricmc:yarn:1.20.1+build.10:v2"
    modImplementation "net.fabricmc:fabric-loader:0.15.11"
    modImplementation "net.fabricmc.fabric-api:fabric-api:0.91.0+1.20.1"
    
    // Galacticube API - ОБЯЗАТЕЛЬНАЯ runtime зависимость
    // Аддоны используют entrypoint, который загружается во время выполнения
    modImplementation "ru.galacticube:galacticube-fabric:2.0.0-alpha"
}
```

**Важно:** 
- Galacticube является **runtime зависимостью** (`modImplementation`), а не compile-time (`modCompileOnly`)
- Это необходимо, потому что аддоны используют entrypoint `galacticube:addon`, который загружается Fabric Loader во время выполнения
- API вызывается через `onInitialize(GalacticubeApi api)` во время выполнения игры
- В `fabric.mod.json` также должна быть указана зависимость в секции `depends` (см. ниже)

### 2. Регистрация entrypoint в `fabric.mod.json`

```json
{
  "schemaVersion": 1,
  "id": "my_galacticube_addon",
  "version": "1.0.0",
  "name": "My Galacticube Addon",
  "description": "Описание вашего аддона",
  "authors": ["YourName"],
  "entrypoints": {
    "main": [
      "com.example.MyAddonMod"
    ],
    "galacticube:addon": [
      "com.example.MyGalacticubeAddon"
    ]
  },
  "depends": {
    "fabricloader": ">=0.15.11",
    "minecraft": "1.20.1",
    "fabric-api": "*",
    "galacticube": ">=2.0.0-alpha"  // ОБЯЗАТЕЛЬНАЯ runtime зависимость
  }
```

**Примечание:** Зависимость `"galacticube": ">=2.0.0-alpha"` в секции `depends` гарантирует, что:
- Galacticube будет загружен **до** вашего аддона
- Игра не запустится, если Galacticube не установлен
- Fabric Loader проверит совместимость версий перед загрузкой
}
```

**Важно:** Entrypoint `galacticube:addon` должен указывать на класс, реализующий интерфейс `GalacticubeAddon`.

---

## Базовый пример аддона

### Минимальный пример

```java
package com.example;

import net.minecraft.util.Identifier;
import ru.galacticube.api.GalacticubeAddon;
import ru.galacticube.api.GalacticubeApi;
import ru.galacticube.api.registry.model.GalaxyObject;
import ru.galacticube.api.registry.model.GalaxyObjectType;
import ru.galacticube.api.registry.model.SolarSystem;
import ru.galacticube.api.registry.model.StarType;

public class MyGalacticubeAddon implements GalacticubeAddon {
    public static final String MOD_ID = "my_addon";
    
    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }
    
    @Override
    public void onInitialize(GalacticubeApi api) {
        // Регистрация солнечной системы
        var alphaCentauri = new SolarSystem(
            id("alpha_centauri"),
            StarType.G,           // Тип звезды
            0xFFFFD700,           // Цвет звезды (ARGB)
            1.0f,                 // Радиация
            1.0f                  // Размер звезды
        );
        api.galaxy().registerSystem(alphaCentauri);
        
        // Регистрация планеты
        var newPlanet = new GalaxyObject(
            id("new_planet"),
            alphaCentauri.id(),                    // ID солнечной системы
            GalaxyObjectType.PLANET,               // Тип объекта
            "gui.my_addon.destination.new_planet", // Ключ локализации
            "textures/gui/planet_new.png",         // Путь к иконке (относительно assets/modid/)
            1,                                     // Индекс орбиты (порядок от звезды)
            20.0f,                                 // Размер объекта (для отображения)
            true                                   // Можно ли выбрать для полёта
        );
        api.galaxy().registerObject(newPlanet);
    }
}
```

---

## API Reference

### Интерфейсы и классы

#### `GalacticubeApi`

Главный интерфейс API. Предоставляет доступ к реестру галактики.

```java
public interface GalacticubeApi {
    String API_VERSION = "2.0.0-alpha";
    GalaxyRegistry galaxy();
}
```

**Получение API:**

```java
// В entrypoint аддона
public void onInitialize(GalacticubeApi api) {
    // api уже предоставлен
}

// В клиентском коде (после инициализации)
import ru.galacticube.api.Galacticube;

GalacticubeApi api = Galacticube.api();
if (api != null) {
    // API доступен
}
```

#### `GalaxyRegistry`

Реестр всех солнечных систем и объектов галактики.

```java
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
    void unfreeze();  // Только для отладки и специальных случаев
}
```

**Важно:** 
- После вызова `freeze()` реестр становится неизменяемым. Все регистрации должны происходить до заморозки
- При регистрации объектов API автоматически валидирует:
  - Существование системы для объекта
  - Существование и тип родительского объекта для спутников
  - Корректность всех параметров
- Методы модификации и удаления работают только до заморозки реестра

---

## Регистрация солнечных систем

### Класс `SolarSystem`

```java
public record SolarSystem(
    Identifier id,           // Уникальный идентификатор системы
    StarType starType,      // Тип звезды
    int starColorArgb,      // Цвет звезды (ARGB, например 0xFFFFD700 для жёлтого)
    float radiation,        // Уровень радиации (0.0 - 2.0)
    float starSize          // Размер звезды (для отображения)
) {}
```

### Типы звёзд (`StarType`)

```java
public enum StarType {
    G,              // Жёлтый карлик (как Солнце)
    K,              // Оранжевый карлик
    M,              // Красный карлик
    WHITE_DWARF,    // Белый карлик
    RED_GIANT       // Красный гигант
}
```

### Пример регистрации системы

```java
var proximaCentauri = new SolarSystem(
    id("proxima_centauri"),
    StarType.M,              // Красный карлик
    0xFFFF6347,              // Красноватый цвет
    0.8f,                    // Низкая радиация
    0.5f                     // Маленькая звезда
);
api.galaxy().registerSystem(proximaCentauri);
```

---

## Регистрация планет и объектов

### Класс `GalaxyObject`

```java
public record GalaxyObject(
    Identifier id,              // Уникальный идентификатор объекта
    Identifier systemId,        // ID солнечной системы
    GalaxyObjectType type,      // Тип объекта
    String translationKey,      // Ключ локализации (например, "gui.mod.destination.planet")
    String iconPath,            // Путь к иконке (null для объектов без иконки)
    int orbitIndex,             // Индекс орбиты (1 = ближайшая к звезде)
    float size,                 // Размер для отображения на карте
    boolean selectable,         // Можно ли выбрать для полёта ракетой
    Identifier parentId          // ID родительского объекта (для спутников, null для планет)
) {
    // Методы для создания обновленных версий объекта
    GalaxyObject with(...);     // Создает копию с обновленными полями
    GalaxyObject withParent(Identifier newParentId);  // Создает копию с новым parentId
}
```

**Важно:** 
- Для объектов типа `MOON` поле `parentId` **обязательно** и должно указывать на существующий `GAS_GIANT` или `PLANET`
- Для планет и газовых гигантов `parentId` должен быть `null`
- API автоматически валидирует корректность `parentId` при регистрации

### Типы объектов (`GalaxyObjectType`)

```java
public enum GalaxyObjectType {
    PLANET,         // Планета (можно приземлиться)
    MOON,           // Спутник планеты
    GAS_GIANT,      // Газовый гигант (нельзя приземлиться, но можно выбрать для просмотра спутников)
    ASTEROID_FIELD, // Астероидный пояс
    OTHER           // Другие объекты
}
```

### Примеры регистрации объектов

#### Планета

```java
var mars = new GalaxyObject(
    id("mars"),
    solSystem.id(),
    GalaxyObjectType.PLANET,
    "gui.my_addon.destination.mars",
    "textures/gui/planet_mars.png",
    4,              // 4-я планета от звезды
    20.0f,          // Размер иконки
    true            // Можно выбрать для полёта
);
api.galaxy().registerObject(mars);
```

#### Спутник планеты или газового гиганта

```java
// Сначала регистрируем газовый гигант
var jupiter = new GalaxyObject(
    id("jupiter"),
    solSystem.id(),
    GalaxyObjectType.GAS_GIANT,
    "gui.my_addon.destination.jupiter",
    "textures/gui/planet_jupiter.png",
    6,
    36.0f,
    false,
    null  // Газовые гиганты не имеют родителя
);
api.galaxy().registerObject(jupiter);

// Затем регистрируем спутник с явной ссылкой на родителя
var phobos = new GalaxyObject(
    id("phobos"),
    solSystem.id(),
    GalaxyObjectType.MOON,
    "gui.my_addon.destination.phobos",
    "textures/gui/moon_phobos.png",
    6,              // Индекс орбиты родителя
    8.0f,           // Меньший размер
    true,
    jupiter.id()    // Явная ссылка на родительский объект
);
api.galaxy().registerObject(phobos);
```

**Важно:** 
- Спутники **обязательно** должны иметь `parentId`, указывающий на существующий `GAS_GIANT` или `PLANET`
- Родительский объект должен быть зарегистрирован **до** регистрации спутника
- API автоматически проверяет существование и тип родительского объекта

#### Газовый гигант

```java
var jupiter = new GalaxyObject(
    id("jupiter"),
    solSystem.id(),
    GalaxyObjectType.GAS_GIANT,
    "gui.my_addon.destination.jupiter",
    "textures/gui/planet_jupiter.png",
    6,              // 6-я планета от звезды
    36.0f,          // Большой размер
    false           // Нельзя выбрать для полёта (но можно просмотреть спутники)
);
api.galaxy().registerObject(jupiter);
```

#### Астероидный пояс

```java
var belt = new GalaxyObject(
    id("asteroid_belt"),
    solSystem.id(),
    GalaxyObjectType.ASTEROID_FIELD,
    "gui.my_addon.destination.asteroid_belt",
    null,           // Нет иконки
    5,              // Индекс орбиты
    0.0f,           // Размер не важен
    true
);
api.galaxy().registerObject(belt);
```

### Локализация

Добавьте переводы в файлы локализации:

**`assets/my_addon/lang/en_us.json`:**
```json
{
  "gui.my_addon.destination.mars": "Mars",
  "gui.my_addon.destination.phobos": "Phobos",
  "gui.my_addon.destination.jupiter": "Jupiter"
}
```

**`assets/my_addon/lang/ru_ru.json`:**
```json
{
  "gui.my_addon.destination.mars": "Марс",
  "gui.my_addon.destination.phobos": "Фобос",
  "gui.my_addon.destination.jupiter": "Юпитер"
}
```

### Иконки планет

Иконки должны быть размещены в `assets/<mod_id>/textures/gui/` и иметь размер, подходящий для отображения на галактической карте (рекомендуется 64x64 или 128x128 пикселей).

---

## События (Callbacks)

Galacticube предоставляет систему событий для подписки на различные этапы инициализации.

### `GalaxyInitCallback`

Вызывается один раз во время инициализации Galacticube, **до** заморозки реестра. Используйте для ранней регистрации контента.

```java
import ru.galacticube.api.event.GalaxyInitCallback;

GalaxyInitCallback.EVENT.register(api -> {
    // Регистрация систем и объектов
    var system = new SolarSystem(...);
    api.galaxy().registerSystem(system);
});
```

### `SystemRegisterCallback`

Вызывается каждый раз, когда регистрируется новая солнечная система.

```java
import ru.galacticube.api.event.SystemRegisterCallback;

SystemRegisterCallback.EVENT.register(system -> {
    System.out.println("Зарегистрирована система: " + system.id());
    // Можно выполнить дополнительные действия
});
```

### `PlanetRegisterCallback`

Вызывается каждый раз, когда регистрируется новый объект (планета, спутник и т.д.).

```java
import ru.galacticube.api.event.PlanetRegisterCallback;

PlanetRegisterCallback.EVENT.register(object -> {
    System.out.println("Зарегистрирован объект: " + object.id());
    // Можно выполнить дополнительные действия
});
```

---

## Работа с реестром

### Получение всех систем

```java
List<SolarSystem> allSystems = api.galaxy().getSystems();
for (SolarSystem system : allSystems) {
    System.out.println("Система: " + system.id());
}
```

### Получение всех объектов системы

```java
Identifier systemId = id("sol");
List<GalaxyObject> objects = api.galaxy().getObjects(systemId);
for (GalaxyObject obj : objects) {
    System.out.println("Объект: " + obj.id() + " (тип: " + obj.type() + ")");
}
```

### Поиск системы или объекта по ID

```java
Optional<SolarSystem> system = api.galaxy().getSystem(id("sol"));
if (system.isPresent()) {
    SolarSystem sol = system.get();
    // Работа с системой
}

Optional<GalaxyObject> planet = api.galaxy().getObject(id("mars"));
if (planet.isPresent()) {
    GalaxyObject mars = planet.get();
    // Работа с планетой
}
```

### Получение спутников объекта

```java
Identifier jupiterId = id("jupiter");
List<GalaxyObject> jupiterMoons = api.galaxy().getMoons(jupiterId);
for (GalaxyObject moon : jupiterMoons) {
    System.out.println("Спутник: " + moon.id());
}
```

### Модификация объектов

```java
// Обновление системы
var updatedSystem = system.with(null, StarType.K, 0xFFFF6347, null, null);
api.galaxy().updateSystem(system.id(), updatedSystem);

// Обновление объекта (создание новой версии)
var updatedPlanet = planet.with(
    null,                    // id не меняется
    null,                    // systemId не меняется
    null,                    // type не меняется
    "gui.new.translation",   // новый ключ локализации
    null,                    // iconPath не меняется
    null,                    // orbitIndex не меняется
    null,                    // size не меняется
    false,                   // новый selectable
    null                     // parentId не меняется
);
api.galaxy().updateObject(planet.id(), updatedPlanet);
```

### Удаление объектов

```java
// Удаление системы (с предупреждением, если есть объекты)
boolean removed = api.galaxy().removeSystem(id("old_system"));
if (removed) {
    System.out.println("Система удалена");
}

// Удаление объекта (с предупреждением, если есть спутники)
boolean removed = api.galaxy().removeObject(id("old_planet"));
if (removed) {
    System.out.println("Объект удален");
}
```

### Проверка состояния реестра

```java
if (api.galaxy().isFrozen()) {
    // Реестр заморожен, регистрация невозможна
    System.err.println("Реестр уже заморожен!");
} else {
    // Можно регистрировать новые объекты
    api.galaxy().registerObject(newObject);
}

// Разморозка (только для отладки!)
if (api.galaxy().isFrozen()) {
    api.galaxy().unfreeze();  // Используйте с осторожностью!
}
```

---

## Примеры использования

### Пример 1: Простой аддон с одной планетой

```java
package com.example.simpleaddon;

import net.minecraft.util.Identifier;
import ru.galacticube.api.GalacticubeAddon;
import ru.galacticube.api.GalacticubeApi;
import ru.galacticube.api.registry.model.GalaxyObject;
import ru.galacticube.api.registry.model.GalaxyObjectType;
import ru.galacticube.api.registry.model.SolarSystem;
import ru.galacticube.api.registry.model.StarType;

public class SimpleAddon implements GalacticubeAddon {
    public static final String MOD_ID = "simpleaddon";
    
    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }
    
    @Override
    public void onInitialize(GalacticubeApi api) {
        // Регистрация новой солнечной системы
        var newSystem = new SolarSystem(
            id("new_system"),
            StarType.K,
            0xFFFFA500,
            1.2f,
            1.1f
        );
        api.galaxy().registerSystem(newSystem);
        
        // Регистрация планеты в новой системе
        var newPlanet = new GalaxyObject(
            id("new_planet"),
            newSystem.id(),
            GalaxyObjectType.PLANET,
            "gui.simpleaddon.destination.new_planet",
            "textures/gui/planet_new.png",
            1,
            22.0f,
            true
        );
        api.galaxy().registerObject(newPlanet);
    }
}
```

### Пример 2: Аддон с несколькими объектами

```java
package com.example.complexaddon;

import net.minecraft.util.Identifier;
import ru.galacticube.api.GalacticubeAddon;
import ru.galacticube.api.GalacticubeApi;
import ru.galacticube.api.registry.model.GalaxyObject;
import ru.galacticube.api.registry.model.GalaxyObjectType;
import ru.galacticube.api.registry.model.SolarSystem;
import ru.galacticube.api.registry.model.StarType;

public class ComplexAddon implements GalacticubeAddon {
    public static final String MOD_ID = "complexaddon";
    
    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }
    
    @Override
    public void onInitialize(GalacticubeApi api) {
        // Регистрация системы
        var alphaSystem = new SolarSystem(
            id("alpha_centauri"),
            StarType.G,
            0xFFFFD700,
            1.0f,
            1.0f
        );
        api.galaxy().registerSystem(alphaSystem);
        
        // Регистрация нескольких планет
        registerPlanet(api, alphaSystem, "planet_a", 1, 18.0f);
        registerPlanet(api, alphaSystem, "planet_b", 2, 20.0f);
        registerPlanet(api, alphaSystem, "planet_c", 3, 22.0f);
        
        // Регистрация газового гиганта
        var gasGiant = new GalaxyObject(
            id("gas_giant"),
            alphaSystem.id(),
            GalaxyObjectType.GAS_GIANT,
            "gui.complexaddon.destination.gas_giant",
            "textures/gui/planet_gas_giant.png",
            4,
            32.0f,
            false
        );
        api.galaxy().registerObject(gasGiant);
        
        // Регистрация спутников газового гиганта
        registerMoon(api, alphaSystem, "moon_1", 4, 10.0f);
        registerMoon(api, alphaSystem, "moon_2", 4, 12.0f);
    }
    
    private void registerPlanet(GalacticubeApi api, SolarSystem system, 
                                String name, int orbit, float size) {
        var planet = new GalaxyObject(
            id(name),
            system.id(),
            GalaxyObjectType.PLANET,
            "gui.complexaddon.destination." + name,
            "textures/gui/planet_" + name + ".png",
            orbit,
            size,
            true
        );
        api.galaxy().registerObject(planet);
    }
    
    private void registerMoon(GalacticubeApi api, SolarSystem system,
                              String name, int orbit, float size) {
        var moon = new GalaxyObject(
            id(name),
            system.id(),
            GalaxyObjectType.MOON,
            "gui.complexaddon.destination." + name,
            "textures/gui/moon_" + name + ".png",
            orbit,
            size,
            true
        );
        api.galaxy().registerObject(moon);
    }
}
```

### Пример 3: Использование событий

```java
package com.example.eventaddon;

import ru.galacticube.api.GalacticubeAddon;
import ru.galacticube.api.GalacticubeApi;
import ru.galacticube.api.event.GalaxyInitCallback;
import ru.galacticube.api.event.PlanetRegisterCallback;
import ru.galacticube.api.event.SystemRegisterCallback;

public class EventAddon implements GalacticubeAddon {
    @Override
    public void onInitialize(GalacticubeApi api) {
        // Подписка на событие инициализации
        GalaxyInitCallback.EVENT.register(galaxyApi -> {
            System.out.println("Galacticube инициализирован!");
            // Можно регистрировать контент здесь
        });
        
        // Подписка на регистрацию систем
        SystemRegisterCallback.EVENT.register(system -> {
            System.out.println("Зарегистрирована система: " + system.id() + 
                             " (тип звезды: " + system.starType() + ")");
        });
        
        // Подписка на регистрацию объектов
        PlanetRegisterCallback.EVENT.register(object -> {
            System.out.println("Зарегистрирован объект: " + object.id() + 
                             " (тип: " + object.type() + 
                             ", система: " + object.systemId() + ")");
        });
    }
}
```

### Пример 4: Интеграция с существующей системой

```java
package com.example.integrationaddon;

import net.minecraft.util.Identifier;
import ru.galacticube.api.GalacticubeAddon;
import ru.galacticube.api.GalacticubeApi;
import ru.galacticube.api.registry.model.GalaxyObject;
import ru.galacticube.api.registry.model.GalaxyObjectType;
import ru.galacticube.GalacticubeMod;

public class IntegrationAddon implements GalacticubeAddon {
    @Override
    public void onInitialize(GalacticubeApi api) {
        // Получение существующей системы Солнца
        var solId = GalacticubeMod.id("sol");
        var solSystem = api.galaxy().getSystem(solId);
        
        if (solSystem.isPresent()) {
            // Добавление новой планеты в существующую систему
            var newPlanet = new GalaxyObject(
                new Identifier("integrationaddon", "planet_x"),
                solId,
                GalaxyObjectType.PLANET,
                "gui.integrationaddon.destination.planet_x",
                "textures/gui/planet_x.png",
                10,  // 10-я планета от Солнца
                18.0f,
                true,
                null  // Планеты не имеют родителя
            );
            api.galaxy().registerObject(newPlanet);
        }
    }
}
```

### Пример 5: Использование новых возможностей API

```java
package com.example.advancedaddon;

import net.minecraft.util.Identifier;
import ru.galacticube.api.GalacticubeAddon;
import ru.galacticube.api.GalacticubeApi;
import ru.galacticube.api.registry.model.GalaxyObject;
import ru.galacticube.api.registry.model.GalaxyObjectType;
import ru.galacticube.api.registry.model.SolarSystem;
import ru.galacticube.api.registry.model.StarType;

public class AdvancedAddon implements GalacticubeAddon {
    public static final String MOD_ID = "advancedaddon";
    
    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }
    
    @Override
    public void onInitialize(GalacticubeApi api) {
        // Регистрация системы
        var system = new SolarSystem(
            id("new_system"),
            StarType.G,
            0xFFFFD700,
            1.0f,
            1.0f
        );
        api.galaxy().registerSystem(system);
        
        // Регистрация газового гиганта
        var gasGiant = new GalaxyObject(
            id("gas_giant"),
            system.id(),
            GalaxyObjectType.GAS_GIANT,
            "gui.advancedaddon.destination.gas_giant",
            "textures/gui/planet_gas_giant.png",
            1,
            32.0f,
            false,
            null  // Газовые гиганты не имеют родителя
        );
        api.galaxy().registerObject(gasGiant);
        
        // Регистрация спутников с явной ссылкой на родителя
        var moon1 = new GalaxyObject(
            id("moon_1"),
            system.id(),
            GalaxyObjectType.MOON,
            "gui.advancedaddon.destination.moon_1",
            "textures/gui/moon_1.png",
            1,
            10.0f,
            true,
            gasGiant.id()  // Явная ссылка на родителя
        );
        api.galaxy().registerObject(moon1);
        
        // Получение всех спутников газового гиганта
        var moons = api.galaxy().getMoons(gasGiant.id());
        System.out.println("Спутников у газового гиганта: " + moons.size());
        
        // Модификация объекта (обновление размера)
        var updatedGiant = gasGiant.with(
            null, null, null, null, null, null,
            35.0f,  // новый размер
            null, null
        );
        api.galaxy().updateObject(gasGiant.id(), updatedGiant);
        
        // Удаление объекта (если нужно)
        // api.galaxy().removeObject(moon1.id());
    }
}
```

---

## Лучшие практики

### 1. Используйте уникальные идентификаторы

```java
// ✅ Хорошо: используйте ваш mod ID в идентификаторах
Identifier id = new Identifier("my_addon", "planet");

// ❌ Плохо: не используйте идентификаторы других модов
Identifier id = new Identifier("galacticube", "my_planet"); // Конфликт!
```

### 2. Регистрируйте контент в правильном порядке

```java
// ✅ Хорошо: сначала система, потом объекты
api.galaxy().registerSystem(system);
api.galaxy().registerObject(planet);

// ❌ Плохо: объект без системы
api.galaxy().registerObject(planet); // Ошибка: система не зарегистрирована
```

### 3. Проверяйте состояние реестра

```java
if (!api.galaxy().isFrozen()) {
    api.galaxy().registerObject(object);
} else {
    // Реестр уже заморожен, регистрация невозможна
    throw new IllegalStateException("Реестр уже заморожен!");
}
```

### 4. Используйте события для расширяемости

```java
// ✅ Хорошо: подписка на события для дополнительной логики
PlanetRegisterCallback.EVENT.register(object -> {
    if (object.type() == GalaxyObjectType.PLANET) {
        // Дополнительная обработка планет
    }
});
```

### 5. Предоставляйте локализацию

```json
// assets/my_addon/lang/en_us.json
{
  "gui.my_addon.destination.planet": "My Planet"
}

// assets/my_addon/lang/ru_ru.json
{
  "gui.my_addon.destination.planet": "Моя Планета"
}
```

### 6. Обрабатывайте ошибки

```java
try {
    api.galaxy().registerSystem(system);
} catch (Exception e) {
    // Логирование ошибки
    System.err.println("Ошибка регистрации системы: " + e.getMessage());
    e.printStackTrace();
}
```

---

## Ограничения и известные проблемы

### Устраненные ограничения

✅ **Валидация**: API теперь автоматически проверяет:
- Существование системы при регистрации объекта
- Существование и тип родительского объекта для спутников
- Корректность всех параметров

✅ **Поддержка модификации**: Объекты можно обновлять через методы `updateSystem()` и `updateObject()`

✅ **Поддержка удаления**: Объекты и системы можно удалять через методы `removeSystem()` и `removeObject()`

✅ **Явная связь спутников**: Спутники теперь имеют явное поле `parentId` вместо неявной связи через `orbitIndex`

✅ **Методы получения спутников**: Добавлен метод `getMoons()` для получения всех спутников объекта

### Текущие ограничения

1. **Реестр замораживается**: После инициализации всех аддонов реестр замораживается. Все регистрации должны происходить в методе `onInitialize()`. Используйте `unfreeze()` только для отладки.

2. **Неизменяемость records**: Объекты `GalaxyObject` и `SolarSystem` являются records и неизменяемы. Для модификации используйте методы `with()` или `updateSystem()`/`updateObject()`.

3. **Удаление с зависимостями**: При удалении системы или объекта с зависимостями (объекты в системе, спутники) API выдает предупреждение, но не блокирует удаление.

### Известные проблемы

1. **Клиент-серверная синхронизация**: Реестр синхронизируется между клиентом и сервером, но убедитесь, что все аддоны установлены на обеих сторонах.

2. **Порядок загрузки**: Порядок загрузки аддонов не гарантирован. Не полагайтесь на порядок регистрации.

3. **Валидация при удалении**: API не проверяет все зависимости при удалении. Убедитесь, что удаляете объекты в правильном порядке (сначала спутники, потом родительские объекты).

### Рекомендации

- Всегда проверяйте наличие зависимостей перед использованием API
- Используйте уникальные идентификаторы для избежания конфликтов
- Регистрируйте родительские объекты перед спутниками
- Используйте методы `getMoons()` для проверки зависимостей перед удалением
- Тестируйте аддоны на серверах с несколькими аддонами
- Следите за обновлениями API и мигрируйте код при необходимости

---

## Получение помощи

### Ресурсы

- **GitHub**: [Ссылка на репозиторий Galacticube]
- **Документация**: Этот файл и встроенные JavaDoc комментарии
- **Примеры**: Изучите исходный код Galacticube для примеров использования

### Сообщение об ошибках

При обнаружении проблем в API:

1. Проверьте версию API: `GalacticubeApi.API_VERSION`
2. Убедитесь, что используете актуальную версию мода
3. Создайте issue в репозитории с описанием проблемы и примерами кода

---

## История изменений API

### Версия 2.0.0-alpha (обновлено)

- Первая публичная версия API
- Базовая поддержка регистрации систем и объектов
- Система событий (callbacks)
- Замораживание реестра после инициализации
- **Добавлено**: Автоматическая валидация при регистрации
- **Добавлено**: Поддержка модификации объектов через `updateSystem()` и `updateObject()`
- **Добавлено**: Поддержка удаления через `removeSystem()` и `removeObject()`
- **Добавлено**: Явная связь спутников через поле `parentId` в `GalaxyObject`
- **Добавлено**: Метод `getMoons()` для получения спутников объекта
- **Добавлено**: Методы `with()` для создания обновленных версий объектов
- **Добавлено**: Метод `unfreeze()` для отладки (используйте с осторожностью)

---

**Последнее обновление:** 2026
**Версия документации:** 1.0


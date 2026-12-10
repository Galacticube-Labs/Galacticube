# Galacticube Addon API (2.1.0)

## Entrypoint

`fabric.mod.json`:

```json
"entrypoints": {
  "galacticube:addon": ["your.package.YourAddon"]
},
"depends": {
  "galacticube": "*"
}
```

Implement `GalacticubeAddon.onInitialize(GalacticubeApi api)` — called **before** registries freeze.

## Register a system + planet

```java
var sys = new SolarSystem(id("mysys"), StarType.G, 0xFFFFD700, 1f, 1f)
    .withSortOrder(50)
    .withCompanion(null) // or sibling system id for binary stars
    .withDisplayKeys(
        "gui.mymod.system.mysys",
        "gui.mymod.system.mysys_short",
        "gui.mymod.system.mysys_header");
api.galaxy().registerSystem(sys);

api.galaxy().registerObject(new GalaxyObject(
    id("myplanet"), sys.id(), GalaxyObjectType.PLANET,
    "gui.mymod.destination.myplanet",
    "mymod:textures/gui/planet.png",
    1, 18f, true, null));

api.destinations().register(Destination.of(id("myplanet"), MY_WORLD, 4, true)
    .withGravity(0.9)
    .withLanding(0, 80, 0)           // optional fixed pad
    .withEnvironment(PlanetEnvironment.none()
        .withMildNightCold(true)));  // optional hazards
```

## Lang keys (if display keys omitted)

Defaults: `gui.galacticube.system.<path>`, `..._short`, `..._header`.

## Datapack

For each destination world provide:

- `data/<ns>/dimension/<path>.json`
- `data/<ns>/dimension_type/<path>.json`

On server start Galacticube logs an error if the world failed to load.

## Events

- `PlanetArriveCallback` — after rocket arrival
- `PlanetTickCallback` — per tick while in a registered destination
- `GalaxyInitCallback` / `SystemRegisterCallback` / `PlanetRegisterCallback`

## Ship remapped jars

Use `build/libs/*.jar` (intermediary), **not** `build/devlibs/`.

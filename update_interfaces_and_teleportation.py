#!/usr/bin/env python3
"""Обновление интерфейсов и телепортации"""
import re

# Обновление GasGiantScreen.java
gas_giant_file = "src/client/java/ru/galacticube/content/rocket/client/GasGiantScreen.java"
with open(gas_giant_file, 'r', encoding='utf-8') as f:
    content = f.read()

# Обновляем Юпитер
content = re.sub(
    r'case "jupiter":\s*// Юпитер: Ио и Европа\s*moons\.add\(new MoonInfo\("io".*?moons\.add\(new MoonInfo\("europa".*?break;',
    '''case "jupiter":
				// Юпитер: Ио, Европа, Ганимед, Каллисто
				moons.add(new MoonInfo("io", "gui.galacticube.moon.io", "textures/gui/moon_io.png", 60.0f, 0.025f));
				moons.add(new MoonInfo("europa", "gui.galacticube.moon.europa", "textures/gui/moon_europa.png", 90.0f, 0.020f));
				moons.add(new MoonInfo("ganymede", "gui.galacticube.moon.ganymede", "textures/gui/moon_ganymede.png", 120.0f, 0.015f));
				moons.add(new MoonInfo("callisto", "gui.galacticube.moon.callisto", "textures/gui/moon_callisto.png", 150.0f, 0.012f));
				break;''',
    content,
    flags=re.DOTALL
)

# Обновляем Сатурн
content = re.sub(
    r'case "saturn":\s*// Сатурн: Титан и Энцелад\s*moons\.add\(new MoonInfo\("titan".*?moons\.add\(new MoonInfo\("enceladus".*?break;',
    '''case "saturn":
				// Сатурн: Титан, Энцелад, Рея
				moons.add(new MoonInfo("titan", "gui.galacticube.moon.titan", "textures/gui/moon_titan.png", 70.0f, 0.020f));
				moons.add(new MoonInfo("enceladus", "gui.galacticube.moon.enceladus", "textures/gui/moon_enceladus.png", 100.0f, 0.016f));
				moons.add(new MoonInfo("rhea", "gui.galacticube.moon.rhea", "textures/gui/moon_rhea.png", 130.0f, 0.013f));
				break;''',
    content,
    flags=re.DOTALL
)

# Обновляем Уран
content = re.sub(
    r'case "uranus":\s*// Уран: Миранда и Ариэль\s*moons\.add\(new MoonInfo\("miranda".*?moons\.add\(new MoonInfo\("ariel".*?break;',
    '''case "uranus":
				// Уран: Миранда, Ариэль, Оберон, Титания
				moons.add(new MoonInfo("miranda", "gui.galacticube.moon.miranda", "textures/gui/moon_miranda.png", 60.0f, 0.020f));
				moons.add(new MoonInfo("ariel", "gui.galacticube.moon.ariel", "textures/gui/moon_ariel.png", 90.0f, 0.017f));
				moons.add(new MoonInfo("oberon", "gui.galacticube.moon.oberon", "textures/gui/moon_oberon.png", 120.0f, 0.014f));
				moons.add(new MoonInfo("titania", "gui.galacticube.moon.titania", "textures/gui/moon_titania.png", 150.0f, 0.012f));
				break;''',
    content,
    flags=re.DOTALL
)

with open(gas_giant_file, 'w', encoding='utf-8') as f:
    f.write(content)
print("Updated GasGiantScreen.java")

# Обновление DestinationScreen.java
destination_file = "src/client/java/ru/galacticube/content/rocket/client/DestinationScreen.java"
with open(destination_file, 'r', encoding='utf-8') as f:
    content = f.read()

# Добавляем новые планеты перед закрывающей скобкой
content = re.sub(
    r'PLANETS\.add\(new PlanetInfo\("neptune".*?\);',
    '''PLANETS.add(new PlanetInfo("neptune", "gui.galacticube.destination.neptune", "textures/gui/planet_neptune.png", false));
		// Пояс астероидов - доступен
		PLANETS.add(new PlanetInfo("asteroid_belt", "gui.galacticube.destination.asteroid_belt", "textures/gui/planet_asteroid_belt.png", true));
		// Церера - доступна
		PLANETS.add(new PlanetInfo("ceres", "gui.galacticube.destination.ceres", "textures/gui/planet_ceres.png", true));
		// Плутон - доступен
		PLANETS.add(new PlanetInfo("pluto", "gui.galacticube.destination.pluto", "textures/gui/planet_pluto.png", true));''',
    content,
    flags=re.DOTALL
)

with open(destination_file, 'w', encoding='utf-8') as f:
    f.write(content)
print("Updated DestinationScreen.java")

# Обновление LunarRocketBlockEntity.java
rocket_file = "src/main/java/ru/galacticube/content/rocket/LunarRocketBlockEntity.java"
with open(rocket_file, 'r', encoding='utf-8') as f:
    content = f.read()

# Исправляем существующие назначения
replacements = [
    ('case "mercury":\\s*targetDimension = GCDimensions\\.MOON_WORLD;', 'case "mercury":\n\t\t\t\ttargetDimension = GCDimensions.MERCURY_WORLD;'),
    ('case "venus":\\s*targetDimension = GCDimensions\\.MOON_WORLD;', 'case "venus":\n\t\t\t\ttargetDimension = GCDimensions.VENUS_WORLD;'),
    ('case "mars":\\s*targetDimension = GCDimensions\\.MOON_WORLD;', 'case "mars":\n\t\t\t\ttargetDimension = GCDimensions.MARS_WORLD;'),
    ('case "io":\\s*targetDimension = GCDimensions\\.MOON_WORLD;', 'case "io":\n\t\t\t\ttargetDimension = GCDimensions.IO_WORLD;'),
    ('case "europa":\\s*targetDimension = GCDimensions\\.MOON_WORLD;', 'case "europa":\n\t\t\t\ttargetDimension = GCDimensions.EUROPA_WORLD;'),
    ('case "titan":\\s*targetDimension = GCDimensions\\.MOON_WORLD;', 'case "titan":\n\t\t\t\ttargetDimension = GCDimensions.TITAN_WORLD;'),
    ('case "enceladus":\\s*targetDimension = GCDimensions\\.MOON_WORLD;', 'case "enceladus":\n\t\t\t\ttargetDimension = GCDimensions.ENCELADUS_WORLD;'),
    ('case "miranda":\\s*targetDimension = GCDimensions\\.MOON_WORLD;', 'case "miranda":\n\t\t\t\ttargetDimension = GCDimensions.MIRANDA_WORLD;'),
    ('case "ariel":\\s*targetDimension = GCDimensions\\.MOON_WORLD;', 'case "ariel":\n\t\t\t\ttargetDimension = GCDimensions.ARIEL_WORLD;'),
    ('case "triton":\\s*targetDimension = GCDimensions\\.MOON_WORLD;', 'case "triton":\n\t\t\t\ttargetDimension = GCDimensions.TRITON_WORLD;'),
    ('case "nereid":\\s*targetDimension = GCDimensions\\.MOON_WORLD;', 'case "nereid":\n\t\t\t\ttargetDimension = GCDimensions.NEREID_WORLD;'),
]

for old, new in replacements:
    content = re.sub(old, new, content)

# Добавляем новые назначения перед default
content = re.sub(
    r'case "nereid":\s*targetDimension = GCDimensions\.NEREID_WORLD;\s*targetPos = new BlockPos\(0, 100, 0\);\s*break;\s*default:',
    '''case "nereid":
				targetDimension = GCDimensions.NEREID_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "pluto":
				targetDimension = GCDimensions.PLUTO_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "ceres":
				targetDimension = GCDimensions.CERES_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "ganymede":
				targetDimension = GCDimensions.GANYMEDE_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "callisto":
				targetDimension = GCDimensions.CALLISTO_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "rhea":
				targetDimension = GCDimensions.RHEA_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "oberon":
				targetDimension = GCDimensions.OBERON_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "titania":
				targetDimension = GCDimensions.TITANIA_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "asteroid_belt":
				targetDimension = GCDimensions.ASTEROID_BELT_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			default:''',
    content,
    flags=re.DOTALL
)

with open(rocket_file, 'w', encoding='utf-8') as f:
    f.write(content)
print("Updated LunarRocketBlockEntity.java")

print("\nAll files updated!")


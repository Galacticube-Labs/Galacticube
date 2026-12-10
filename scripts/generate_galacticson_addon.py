# -*- coding: utf-8 -*-
"""Generate Galacticube Galacticson addon (Son + Alpha-Son) from wiki data."""
from __future__ import annotations

import json
import os
import shutil
import tempfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ADDON = ROOT / "addons" / "galacticube_galacticson"
# Use hyphen folder to match valpha style
ADDON = ROOT / "addons" / "galacticube-galacticson"
NS = "galacticube_galacticson"
MARS_STONE = ROOT / "src/main/resources/assets/galacticube/textures/block/mars_stone.png"
MARS_DUST = ROOT / "src/main/resources/assets/galacticube/textures/block/mars_dust.png"

# id, ru, en, type, gravity, breathable, orbit, size, selectable, kind, env flags, dust RGB mid, stone RGB mid
# kind: planet|gas|belt|dwarf
# env: heat,cold,acid,ocean as bits in dict

SON = [
    ("valaris", "Валарис", "Valaris", "planet", 1.3, False, 1, 18, True, "volcanic",
     {"heat": True}, (180, 70, 40), (120, 40, 25)),
    ("serlis", "Серлис", "Serlis", "planet", 1.1, False, 2, 17, True, "desert",
     {}, (210, 160, 90), (160, 110, 60)),
    ("ferna", "Ферна", "Ferna", "planet", 1.0, True, 3, 17, True, "jungle",
     {}, (60, 140, 50), (40, 90, 35)),
    ("saeris", "Саэрис", "Saeris", "planet", 0.9, False, 4, 16, True, "rocky",
     {}, (140, 130, 120), (90, 85, 80)),
    ("liora", "Лиора", "Liora", "planet", 1.0, True, 5, 18, True, "earthlike",
     {}, (90, 140, 70), (100, 100, 110)),
    ("niria", "Нирия", "Niria", "planet", 0.95, True, 6, 16, True, "forest",
     {}, (50, 120, 60), (55, 80, 50)),
    ("talmar", "Талмар", "Talmar", "planet", 0.85, False, 7, 15, True, "mountain",
     {}, (150, 145, 140), (100, 95, 95)),
    ("kvion", "Квион", "Kvion", "planet", 1.05, True, 8, 17, True, "ocean",
     {"ocean": True}, (40, 100, 160), (50, 80, 120)),
    ("kartos", "Картос", "Kartos", "dwarf", 0.45, False, 9, 12, True, "dwarf",
     {}, (130, 120, 100), (90, 80, 70)),
    ("fifth_belt", "Пятый Пояс", "Fifth Belt", "belt", 0.05, False, 10, 0, True, "belt",
     {}, (120, 118, 115), (90, 88, 85)),
    ("envera", "Энвера", "Envera", "planet", 0.7, False, 11, 15, True, "ice",
     {"cold": True}, (200, 220, 235), (150, 180, 205)),
    ("nevaria", "Невария", "Nevaria", "planet", 0.6, False, 12, 14, True, "ice",
     {"cold": True}, (210, 230, 245), (160, 190, 215)),
    ("efirium", "Эфириум", "Efirium", "planet", 1.4, False, 13, 19, True, "dark",
     {"cold": True, "acid": True}, (60, 40, 70), (35, 25, 45)),
    ("ksorin", "Ксорин", "Ksorin", "gas", 2.4, False, 14, 22, False, "gas",
     {}, (180, 140, 80), (140, 100, 50)),
    ("ilsara", "Илсара", "Ilsara", "gas", 1.1, False, 15, 18, False, "gas",
     {}, (120, 160, 90), (80, 110, 60)),
    ("viria", "Вирея", "Viria", "gas", 2.0, False, 16, 20, False, "gas",
     {}, (100, 140, 200), (70, 100, 150)),
]

ALPHA = [
    ("argenis", "Аргенис", "Argenis", "planet", 1.4, False, 1, 18, True, "volcanic",
     {"heat": True}, (220, 60, 30), (140, 35, 20)),
    ("sairos", "Сайрос", "Sairos", "planet", 1.1, False, 2, 17, True, "desert",
     {"heat": True}, (180, 170, 90), (130, 120, 60)),
    ("fires", "Фирес", "Fires", "planet", 1.3, False, 3, 16, True, "metal",
     {"heat": True}, (160, 150, 155), (100, 95, 100)),
    ("dalor", "Далор", "Dalor", "planet", 1.0, False, 4, 16, True, "acid",
     {"heat": True, "acid": True}, (140, 160, 50), (90, 110, 40)),
    ("kearis", "Кеарис", "Kearis", "planet", 0.9, False, 5, 15, True, "ash",
     {}, (90, 90, 95), (60, 60, 65)),
    ("nartis", "Нартис", "Nartis", "gas", 2.3, False, 6, 22, False, "gas",
     {}, (80, 100, 160), (50, 70, 120)),
    ("irfion", "Ирфион", "Irfion", "gas", 2.5, False, 7, 22, False, "gas",
     {}, (40, 40, 50), (25, 25, 35)),
    ("seirn", "Сеирн", "Seirn", "planet", 0.7, False, 8, 14, True, "ice",
     {"cold": True}, (190, 220, 230), (140, 180, 200)),
    ("toren", "Торен", "Toren", "planet", 0.8, False, 9, 15, True, "ice",
     {"cold": True}, (180, 210, 230), (130, 165, 190)),
    ("renis_belt", "Пояс Рениса", "Renis Belt", "belt", 0.05, False, 10, 0, True, "belt",
     {}, (130, 120, 110), (95, 88, 80)),
    ("erlis", "Эрлис", "Erlis", "dwarf", 0.55, False, 11, 12, True, "dwarf",
     {"cold": True}, (70, 65, 80), (45, 40, 55)),
    ("vion", "Вион", "Vion", "dwarf", 0.4, False, 12, 11, True, "dwarf",
     {"cold": True}, (200, 220, 235), (150, 175, 200)),
]


def ensure(p: Path):
    p.mkdir(parents=True, exist_ok=True)


def write(path: Path, text: str):
    ensure(path.parent)
    path.write_text(text, encoding="utf-8")


def write_json(path: Path, obj):
    ensure(path.parent)
    path.write_text(json.dumps(obj, ensure_ascii=False, indent="\t") + "\n", encoding="utf-8")


def load_index_map(path: Path):
    im = Image.open(path).convert("RGBA")
    px = im.load()
    seen = []
    grid = []
    for y in range(16):
        row = []
        for x in range(16):
            c = px[x, y][:3]
            if c not in seen:
                seen.append(c)
            row.append(seen.index(c))
        grid.append(row)
    order = sorted(range(len(seen)), key=lambda i: 0.299 * seen[i][0] + 0.587 * seen[i][1] + 0.114 * seen[i][2])
    rem = {o: n for n, o in enumerate(order)}
    return [[rem[v] for v in row] for row in grid], len(seen)


def shade_palette(mid, n, spread=0.22):
    colors = []
    for k in range(n):
        f = 1.0 - spread + (2 * spread) * (k / max(1, n - 1))
        colors.append(tuple(max(0, min(255, int(mid[i] * f))) for i in range(3)))
    return colors


def save_block_tex(name: str, grid, palette):
    out = Image.new("RGBA", (16, 16))
    op = out.load()
    for y in range(16):
        for x in range(16):
            r, g, b = palette[min(grid[y][x], len(palette) - 1)]
            op[x, y] = (r, g, b, 255)
    dest = ADDON / f"src/main/resources/assets/{NS}/textures/block/{name}.png"
    ensure(dest.parent)
    tmp = Path(tempfile.gettempdir()) / f"gs_{name}"
    out.save(tmp)
    if dest.exists():
        dest.unlink()
    shutil.copy2(tmp, dest)


def save_gui_planet(name: str, mid, accent=None):
    """16x16 soft planet disc in mars-ish cluster style (not noise)."""
    accent = accent or tuple(max(0, c - 40) for c in mid)
    light = tuple(min(255, c + 40) for c in mid)
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    cx, cy, r = 7.5, 7.5, 7.0
    for y in range(16):
        for x in range(16):
            dx, dy = x - cx, y - cy
            d = (dx * dx + dy * dy) ** 0.5
            if d > r:
                continue
            # soft shading + few blotches (deterministic)
            blot = ((x * 3 + y * 7) % 5) == 0
            edge = d > r - 1.2
            if edge:
                c = accent
            elif blot:
                c = accent
            elif dx < -1:
                c = light
            else:
                c = mid
            px[x, y] = (*c, 255)
    dest = ADDON / f"src/main/resources/assets/{NS}/textures/gui/planet_{name}.png"
    ensure(dest.parent)
    tmp = Path(tempfile.gettempdir()) / f"gs_gui_{name}.png"
    im.save(tmp)
    if dest.exists():
        dest.unlink()
    shutil.copy2(tmp, dest)


def biome_json(pid, kind, mid):
    sky = (mid[0] << 16) | (mid[1] << 8) | mid[2]
    fog = sky
    temp = 0.5
    if kind in ("volcanic", "metal", "acid"):
        temp = 2.0
    elif kind in ("ice", "dwarf") and "cold":
        temp = 0.0
    elif kind == "jungle" or kind == "forest":
        temp = 0.9
    elif kind == "ocean":
        temp = 0.5
    elif kind == "belt":
        temp = 0.0
        sky = 0
        fog = 0
    return {
        "has_precipitation": kind in ("earthlike", "jungle", "forest", "ocean"),
        "temperature": temp,
        "downfall": 0.4 if kind in ("jungle", "forest", "ocean", "earthlike") else 0.0,
        "effects": {
            "sky_color": 0 if kind == "belt" else sky,
            "fog_color": 0 if kind == "belt" else fog,
            "water_color": 4159204,
            "water_fog_color": 329011,
        },
        "spawners": {
            "monster": [], "creature": [], "ambient": [], "axolotls": [],
            "underground_water_creature": [], "water_creature": [], "water_ambient": [], "misc": []
        },
        "spawn_costs": {},
        "carvers": {"air": [] if kind == "belt" else ["minecraft:cave", "minecraft:canyon"]},
        "features": [],
    }


def dim_type(kind, breathable):
    return {
        "ultrawarm": kind in ("volcanic", "metal"),
        "natural": False,
        "coordinate_scale": 1.0,
        "has_skylight": True,
        "has_ceiling": False,
        "ambient_light": 0.05 if kind in ("dark", "belt") else 0.1,
        "fixed_time": 18000 if kind == "dark" else None,
        "logical_height": 256 if kind == "belt" else 384,
        "infiniburn": "#minecraft:infiniburn_overworld",
        "effects": "minecraft:overworld" if breathable else "galacticube:vacuum",
        "min_y": 0 if kind == "belt" else -64,
        "height": 256 if kind == "belt" else 384,
        "piglin_safe": False,
        "bed_works": breathable,
        "respawn_anchor_works": False,
        "has_raids": False,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "value": {"min_inclusive": 0, "max_inclusive": 7}},
        "monster_spawn_block_light_limit": 0,
    }


def dimension_json(pid, kind):
    if kind == "belt":
        return {
            "type": f"{NS}:{pid}",
            "generator": {
                "type": "minecraft:noise",
                "settings": f"{NS}:void_belt",
                "biome_source": {"type": "minecraft:fixed", "biome": f"{NS}:{pid}"},
            },
        }
    settings = "minecraft:overworld"
    return {
        "type": f"{NS}:{pid}",
        "generator": {
            "type": "minecraft:noise",
            "settings": settings,
            "biome_source": {"type": "minecraft:fixed", "biome": f"{NS}:{pid}"},
        },
    }


VOID_BELT_NOISE = {
    "aquifers_enabled": False,
    "ore_veins_enabled": False,
    "legacy_random_source": False,
    "disable_mob_generation": True,
    "sea_level": 0,
    "default_block": {"Name": "minecraft:air"},
    "default_fluid": {"Name": "minecraft:air"},
    "noise": {"min_y": 0, "height": 256, "size_horizontal": 2, "size_vertical": 1},
    "noise_router": {
        "barrier": 0.0, "fluid_level_floodedness": 0.0, "fluid_level_spread": 0.0, "lava": 0.0,
        "temperature": 0.0, "vegetation": 0.0, "continents": 0.0, "erosion": 0.0, "depth": 0.0,
        "ridges": 0.0, "initial_density_without_jaggedness": 0.0, "final_density": 0.0,
        "vein_toggle": 0.0, "vein_ridged": 0.0, "vein_gap": 0.0,
    },
    "spawn_target": [],
    "surface_rule": {"type": "minecraft:block", "result_state": {"Name": "minecraft:air"}},
}


def java_const(name: str) -> str:
    return name.upper()


def main():
    if ADDON.exists():
        # keep build dir if any; wipe sources/resources we own
        for sub in ["src", "build.gradle", "gradle.properties", "fabric.mod.json"]:
            p = ADDON / sub if sub != "fabric.mod.json" else ADDON / "src"
        # recreate clean src
        src = ADDON / "src"
        if src.exists():
            shutil.rmtree(src)

    ensure(ADDON)
    stone_grid, stone_n = load_index_map(MARS_STONE)
    dust_grid, dust_n = load_index_map(MARS_DUST)

    all_bodies = [("son", SON), ("alpha_son", ALPHA)]
    landable = []
    for sys, bodies in all_bodies:
        for b in bodies:
            if b[8]:  # selectable landable-ish
                landable.append(b)

    # --- assets / data for each body ---
    en = {}
    ru = {}
    en["modmenu.nameTranslation.galacticube_galacticson"] = "Galacticson"
    ru["modmenu.nameTranslation.galacticube_galacticson"] = "Galacticson"
    en["gui.galacticube.system.son"] = "Son"
    en["gui.galacticube.system.son_short"] = "Son"
    en["gui.galacticube.system.son_header"] = "Son System"
    ru["gui.galacticube.system.son"] = "Сон"
    ru["gui.galacticube.system.son_short"] = "Сон"
    ru["gui.galacticube.system.son_header"] = "Система Сон"
    en["gui.galacticube.system.alpha_son"] = "Alpha-Son"
    en["gui.galacticube.system.alpha_son_short"] = "α-Son"
    en["gui.galacticube.system.alpha_son_header"] = "Alpha-Son System"
    ru["gui.galacticube.system.alpha_son"] = "Альфа-Сон"
    ru["gui.galacticube.system.alpha_son_short"] = "α-Сон"
    ru["gui.galacticube.system.alpha_son_header"] = "Система Альфа-Сон"

    write_json(ADDON / f"src/main/resources/data/{NS}/worldgen/noise_settings/void_belt.json", VOID_BELT_NOISE)

    block_fields = []
    block_regs = []
    dim_fields = []
    worldgen_regs = []

    for pid, ru_name, en_name, typ, grav, breath, orbit, size, selectable, kind, env, dust_mid, stone_mid in (
        [x for _, bodies in all_bodies for x in bodies]
    ):
        en[f"gui.galacticube_galacticson.destination.{pid}"] = en_name
        ru[f"gui.galacticube_galacticson.destination.{pid}"] = ru_name
        save_gui_planet(pid, dust_mid if kind != "gas" else stone_mid, stone_mid)

        if not selectable:
            # gas giants: icon + map only
            continue

        # blocks
        cn = java_const(pid)
        block_fields.append(f'\tpublic static final Block {cn}_STONE = new Block(AbstractBlock.Settings.create()\n'
                            f'\t\t\t.mapColor(MapColor.STONE_GRAY).instrument(Instrument.BASEDRUM).requiresTool()\n'
                            f'\t\t\t.strength(1.5f, 6.0f).sounds(BlockSoundGroup.STONE));')
        block_fields.append(f'\tpublic static final Block {cn}_DUST = new Block(AbstractBlock.Settings.create()\n'
                            f'\t\t\t.mapColor(MapColor.STONE_GRAY).strength(0.5f).sounds(BlockSoundGroup.SAND));')
        block_regs.append(f'\t\tregister("{pid}_stone", {cn}_STONE);')
        block_regs.append(f'\t\tregister("{pid}_dust", {cn}_DUST);')
        en[f"block.{NS}.{pid}_stone"] = f"{en_name} Stone"
        en[f"block.{NS}.{pid}_dust"] = f"{en_name} Dust"
        ru[f"block.{NS}.{pid}_stone"] = f"Камень ({ru_name})"
        ru[f"block.{NS}.{pid}_dust"] = f"Пыль ({ru_name})"

        # textures mars-style
        save_block_tex(f"{pid}_stone", stone_grid, shade_palette(stone_mid, stone_n))
        save_block_tex(f"{pid}_dust", dust_grid, shade_palette(dust_mid, dust_n))

        # models
        for part in ("stone", "dust"):
            write_json(ADDON / f"src/main/resources/assets/{NS}/blockstates/{pid}_{part}.json",
                       {"variants": {"": {"model": f"{NS}:block/{pid}_{part}"}}})
            write_json(ADDON / f"src/main/resources/assets/{NS}/models/block/{pid}_{part}.json",
                       {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{pid}_{part}"}})
            write_json(ADDON / f"src/main/resources/assets/{NS}/models/item/{pid}_{part}.json",
                       {"parent": f"{NS}:block/{pid}_{part}"})
            write_json(ADDON / f"src/main/resources/data/{NS}/loot_tables/blocks/{pid}_{part}.json", {
                "type": "minecraft:block",
                "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:{pid}_{part}"}],
                           "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            })

        # dimension pack
        write_json(ADDON / f"src/main/resources/data/{NS}/dimension_type/{pid}.json", dim_type(kind, breath))
        write_json(ADDON / f"src/main/resources/data/{NS}/dimension/{pid}.json", dimension_json(pid, kind))
        write_json(ADDON / f"src/main/resources/data/{NS}/worldgen/biome/{pid}.json", biome_json(pid, kind, dust_mid))

        if kind != "belt":
            write_json(ADDON / f"src/main/resources/data/{NS}/worldgen/configured_feature/{pid}_surface.json",
                       {"type": f"{NS}:{pid}_surface", "config": {}})
            write_json(ADDON / f"src/main/resources/data/{NS}/worldgen/placed_feature/{pid}_surface.json", {
                "feature": f"{NS}:{pid}_surface",
                "placement": [
                    {"type": "minecraft:count", "count": 1},
                    {"type": "minecraft:in_square"},
                    {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
                    {"type": "minecraft:biome"},
                ],
            })
            worldgen_regs.append(pid)

        dim_fields.append(f'\tpublic static final RegistryKey<World> {cn}_WORLD = RegistryKey.of(RegistryKeys.WORLD, GalacticsonMod.id("{pid}"));')

    write_json(ADDON / f"src/main/resources/assets/{NS}/lang/en_us.json", en)
    write_json(ADDON / f"src/main/resources/assets/{NS}/lang/ru_ru.json", ru)

    # pickaxe/shovel tags
    stones = [f"{NS}:{b[0]}_stone" for b in landable if b[9] != "belt"]
    dusts = [f"{NS}:{b[0]}_dust" for b in landable if b[9] != "belt"]
    write_json(ADDON / "src/main/resources/data/minecraft/tags/blocks/mineable/pickaxe.json",
               {"replace": False, "values": stones})
    write_json(ADDON / "src/main/resources/data/minecraft/tags/blocks/mineable/shovel.json",
               {"replace": False, "values": dusts})

    # --- Java sources ---
    write(ADDON / "gradle.properties", """minecraft_version=1.20.1
yarn_mappings=1.20.1+build.10
loader_version=0.15.11
loom_version=1.10.5
fabric_version=0.92.2+1.20.1
""")

    write(ADDON / "build.gradle", """plugins {
	id 'fabric-loom' version "${loom_version}"
	id 'maven-publish'
}

version = '1.0.0'
group = 'ru.galacticube.galacticson'

base {
	archivesName = 'galacticube-galacticson'
}

repositories {
	mavenCentral()
}

loom {
	splitEnvironmentSourceSets()
	mods {
		"galacticube-galacticson" {
			sourceSet sourceSets.main
			sourceSet sourceSets.client
		}
	}
}

dependencies {
	minecraft "com.mojang:minecraft:${project.minecraft_version}"
	mappings "net.fabricmc:yarn:${project.yarn_mappings}:v2"
	modImplementation "net.fabricmc:fabric-loader:${project.loader_version}"
	modImplementation "net.fabricmc.fabric-api:fabric-api:${project.fabric_version}"
	compileOnly project(':')
}

processResources {
	inputs.property "version", project.version
	filesMatching("fabric.mod.json") {
		expand "version": inputs.properties.version
	}
}

tasks.withType(JavaCompile).configureEach {
	it.options.release = 17
}

java {
	withSourcesJar()
	sourceCompatibility = JavaVersion.VERSION_17
	targetCompatibility = JavaVersion.VERSION_17
}

jar {
	archiveFileName = "galacticube-galacticson-${project.version}-fabric-${project.minecraft_version}.jar"
}
""")

    write(ADDON / "src/main/resources/fabric.mod.json", """{
	"schemaVersion": 1,
	"id": "galacticube_galacticson",
	"version": "${version}",
	"name": "Galacticson",
	"description": "Addon: Son & Alpha-Son solar systems — unique planets, belts, and resources for Galacticube.",
	"authors": ["Galacticube / Galacticson"],
	"license": "CC-BY-NC-ND-4.0",
	"environment": "*",
	"entrypoints": {
		"main": ["ru.galacticube.galacticson.GalacticsonMod"],
		"client": ["ru.galacticube.galacticson.client.GalacticsonClient"],
		"galacticube:addon": ["ru.galacticube.galacticson.GalacticsonAddon"]
	},
	"depends": {
		"fabricloader": ">=0.15.11",
		"minecraft": "1.20.1",
		"java": ">=17",
		"fabric-api": "*",
		"galacticube": "*"
	}
}
""")

    write(ADDON / "src/main/java/ru/galacticube/galacticson/GalacticsonMod.java", f"""package ru.galacticube.galacticson;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.galacticube.galacticson.content.GalacticsonBlocks;
import ru.galacticube.galacticson.worldgen.GalacticsonWorldgen;

public final class GalacticsonMod implements ModInitializer {{
	public static final String MOD_ID = "{NS}";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {{
		return new Identifier(MOD_ID, path);
	}}

	@Override
	public void onInitialize() {{
		GalacticsonBlocks.register();
		GalacticsonWorldgen.register();
		LOGGER.info("Galacticson addon loaded (Son + Alpha-Son).");
	}}
}}
""")

    write(ADDON / "src/main/java/ru/galacticube/galacticson/content/GalacticsonBlocks.java",
          "package ru.galacticube.galacticson.content;\n\n"
          "import net.minecraft.block.AbstractBlock;\n"
          "import net.minecraft.block.Block;\n"
          "import net.minecraft.block.MapColor;\n"
          "import net.minecraft.block.enums.Instrument;\n"
          "import net.minecraft.item.BlockItem;\n"
          "import net.minecraft.item.Item;\n"
          "import net.minecraft.registry.Registries;\n"
          "import net.minecraft.registry.Registry;\n"
          "import net.minecraft.sound.BlockSoundGroup;\n"
          "import ru.galacticube.galacticson.GalacticsonMod;\n\n"
          "public final class GalacticsonBlocks {\n"
          "\tprivate GalacticsonBlocks() {}\n\n"
          + "\n".join(block_fields) + "\n\n"
          "\tpublic static void register() {\n"
          + "\n".join(block_regs) + "\n"
          "\t}\n\n"
          "\tprivate static void register(String path, Block block) {\n"
          "\t\tRegistry.register(Registries.BLOCK, GalacticsonMod.id(path), block);\n"
          "\t\tRegistry.register(Registries.ITEM, GalacticsonMod.id(path), new BlockItem(block, new Item.Settings()));\n"
          "\t}\n"
          "}\n")

    write(ADDON / "src/main/java/ru/galacticube/galacticson/content/GalacticsonDimensions.java",
          "package ru.galacticube.galacticson.content;\n\n"
          "import net.minecraft.registry.RegistryKey;\n"
          "import net.minecraft.registry.RegistryKeys;\n"
          "import net.minecraft.world.World;\n"
          "import ru.galacticube.galacticson.GalacticsonMod;\n\n"
          "public final class GalacticsonDimensions {\n"
          "\tprivate GalacticsonDimensions() {}\n\n"
          + "\n".join(dim_fields) + "\n"
          "}\n")

    # Surface feature class
    write(ADDON / "src/main/java/ru/galacticube/galacticson/worldgen/DustStoneSurfaceFeature.java", """package ru.galacticube.galacticson.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

import java.util.function.Supplier;

/** Mars-style shallow dust/stone surface replace for Galacticson planets. */
public class DustStoneSurfaceFeature extends Feature<DefaultFeatureConfig> {
	private static final int SURFACE_REPLACE_DEPTH = 32;
	private static final int FLUID_CLEAN_DEPTH = 96;

	private final Supplier<Block> dust;
	private final Supplier<Block> stone;

	public DustStoneSurfaceFeature(Codec<DefaultFeatureConfig> codec, Supplier<Block> dust, Supplier<Block> stone) {
		super(codec);
		this.dust = dust;
		this.stone = stone;
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		BlockPos.Mutable m = new BlockPos.Mutable();
		int startX = origin.getX() & ~15;
		int startZ = origin.getZ() & ~15;
		int bottomY = world.getBottomY();
		BlockState dustBlock = dust.get().getDefaultState();
		BlockState stoneBlock = stone.get().getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;
				int minY = Math.max(bottomY + 1, surfaceY - SURFACE_REPLACE_DEPTH);
				int fluidMinY = Math.max(bottomY + 1, surfaceY - FLUID_CLEAN_DEPTH);
				for (int y = surfaceY; y >= fluidMinY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (isFluid(s)) world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
				}
				for (int y = surfaceY; y >= surfaceY - 3 && y >= minY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isAir() || s.isOf(Blocks.BEDROCK)) continue;
					if (s.getBlock().getTranslationKey().startsWith("block." + "galacticube_galacticson")) continue;
					world.setBlockState(m, dustBlock, 2);
				}
				for (int y = surfaceY - 4; y >= minY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isAir() || s.isOf(Blocks.BEDROCK)) continue;
					if (s.getBlock().getTranslationKey().startsWith("block." + "galacticube_galacticson")) continue;
					world.setBlockState(m, stoneBlock, 2);
				}
			}
		}
		return true;
	}

	private static boolean isFluid(BlockState s) {
		return s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA) || !s.getFluidState().isEmpty();
	}
}
""")

    write(ADDON / "src/main/java/ru/galacticube/galacticson/worldgen/GalacticsonAsteroidFeature.java", """package ru.galacticube.galacticson.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

import java.util.function.Supplier;

/** Floating rocks for Son/Alpha-Son asteroid belts. */
public class GalacticsonAsteroidFeature extends Feature<DefaultFeatureConfig> {
	private final Supplier<Block> stone;
	private final Supplier<Block> dust;

	public GalacticsonAsteroidFeature(Codec<DefaultFeatureConfig> codec, Supplier<Block> stone, Supplier<Block> dust) {
		super(codec);
		this.stone = stone;
		this.dust = dust;
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		Random rnd = context.getRandom();
		BlockPos origin = context.getOrigin();
		BlockState stoneS = stone.get().getDefaultState();
		BlockState dustS = dust.get().getDefaultState();
		BlockPos.Mutable m = new BlockPos.Mutable();
		int asteroids = 1 + rnd.nextInt(3);
		for (int i = 0; i < asteroids; i++) {
			int cx = origin.getX() + rnd.nextInt(16);
			int cy = MathHelper.clamp(origin.getY() + rnd.nextInt(17) - 8, 24, 220);
			int cz = origin.getZ() + rnd.nextInt(16);
			int rx = 3 + rnd.nextInt(5);
			int ry = 2 + rnd.nextInt(4);
			int rz = 3 + rnd.nextInt(5);
			for (int dx = -rx; dx <= rx; dx++) {
				for (int dy = -ry; dy <= ry; dy++) {
					for (int dz = -rz; dz <= rz; dz++) {
						double nx = dx / (double) Math.max(1, rx);
						double ny = dy / (double) Math.max(1, ry);
						double nz = dz / (double) Math.max(1, rz);
						if (nx * nx + ny * ny + nz * nz > 1.0) continue;
						m.set(cx + dx, cy + dy, cz + dz);
						if (!world.isChunkLoaded(m) || !world.getBlockState(m).isAir()) continue;
						boolean crust = nx * nx + ny * ny + nz * nz > 0.7;
						world.setBlockState(m, crust ? dustS : stoneS, 2);
					}
				}
			}
		}
		return true;
	}
}
""")

    # Worldgen register
    wg_lines = [
        "package ru.galacticube.galacticson.worldgen;",
        "",
        "import net.fabricmc.fabric.api.biome.v1.BiomeModifications;",
        "import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;",
        "import net.minecraft.registry.Registries;",
        "import net.minecraft.registry.Registry;",
        "import net.minecraft.registry.RegistryKey;",
        "import net.minecraft.registry.RegistryKeys;",
        "import net.minecraft.world.biome.Biome;",
        "import net.minecraft.world.gen.GenerationStep;",
        "import net.minecraft.world.gen.feature.DefaultFeatureConfig;",
        "import net.minecraft.world.gen.feature.Feature;",
        "import net.minecraft.world.gen.feature.PlacedFeature;",
        "import ru.galacticube.galacticson.GalacticsonMod;",
        "import ru.galacticube.galacticson.content.GalacticsonBlocks;",
        "",
        "public final class GalacticsonWorldgen {",
        "\tprivate GalacticsonWorldgen() {}",
        "",
        "\tpublic static void register() {",
    ]
    for pid, *_rest in landable:
        kind = _rest[5] if False else None
    for b in landable:
        pid = b[0]
        kind = b[9]
        cn = java_const(pid)
        if kind == "belt":
            wg_lines.append(f'\t\tFeature<DefaultFeatureConfig> {cn}_AST = Registry.register(Registries.FEATURE, GalacticsonMod.id("{pid}_asteroids"),')
            wg_lines.append(f'\t\t\t\tnew GalacticsonAsteroidFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.{cn}_STONE, () -> GalacticsonBlocks.{cn}_DUST));')
            wg_lines.append(f'\t\tRegistryKey<PlacedFeature> {cn}_PLACED = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("{pid}_asteroids"));')
            # need configured+placed json for belts too
            write_json(ADDON / f"src/main/resources/data/{NS}/worldgen/configured_feature/{pid}_asteroids.json",
                       {"type": f"{NS}:{pid}_asteroids", "config": {}})
            write_json(ADDON / f"src/main/resources/data/{NS}/worldgen/placed_feature/{pid}_asteroids.json", {
                "feature": f"{NS}:{pid}_asteroids",
                "placement": [
                    {"type": "minecraft:count", "count": 8},
                    {"type": "minecraft:in_square"},
                    {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform",
                                                                  "min_inclusive": {"absolute": 32},
                                                                  "max_inclusive": {"absolute": 200}}},
                    {"type": "minecraft:biome"},
                ],
            })
            wg_lines.append(f'\t\tBiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("{pid}"))),')
            wg_lines.append(f'\t\t\t\tGenerationStep.Feature.LOCAL_MODIFICATIONS, {cn}_PLACED);')
        else:
            wg_lines.append(f'\t\tRegistry.register(Registries.FEATURE, GalacticsonMod.id("{pid}_surface"),')
            wg_lines.append(f'\t\t\t\tnew DustStoneSurfaceFeature(DefaultFeatureConfig.CODEC, () -> GalacticsonBlocks.{cn}_DUST, () -> GalacticsonBlocks.{cn}_STONE));')
            wg_lines.append(f'\t\tRegistryKey<PlacedFeature> {cn}_SURF = RegistryKey.of(RegistryKeys.PLACED_FEATURE, GalacticsonMod.id("{pid}_surface"));')
            wg_lines.append(f'\t\tBiomeModifications.addFeature(BiomeSelectors.includeByKey(RegistryKey.of(RegistryKeys.BIOME, GalacticsonMod.id("{pid}"))),')
            wg_lines.append(f'\t\t\t\tGenerationStep.Feature.TOP_LAYER_MODIFICATION, {cn}_SURF);')
    wg_lines.append("\t}")
    wg_lines.append("}")
    write(ADDON / "src/main/java/ru/galacticube/galacticson/worldgen/GalacticsonWorldgen.java", "\n".join(wg_lines) + "\n")

    # Addon registration
    addon_lines = [
        "package ru.galacticube.galacticson;",
        "",
        "import ru.galacticube.api.GalacticubeAddon;",
        "import ru.galacticube.api.GalacticubeApi;",
        "import ru.galacticube.api.registry.model.*;",
        "import ru.galacticube.galacticson.content.GalacticsonDimensions;",
        "",
        "public final class GalacticsonAddon implements GalacticubeAddon {",
        "\t@Override",
        "\tpublic void onInitialize(GalacticubeApi api) {",
        "\t\tvar son = new SolarSystem(GalacticsonMod.id(\"son\"), StarType.G, 0xFFFFE066, 1.15f, 1.2f)",
        "\t\t\t\t.withSortOrder(50)",
        "\t\t\t\t.withDisplayKeys(\"gui.galacticube.system.son\", \"gui.galacticube.system.son_short\", \"gui.galacticube.system.son_header\");",
        "\t\tapi.galaxy().registerSystem(son);",
        "",
        "\t\tvar alpha = new SolarSystem(GalacticsonMod.id(\"alpha_son\"), StarType.A, 0xFFA8D8FF, 1.4f, 1.6f)",
        "\t\t\t\t.withSortOrder(51)",
        "\t\t\t\t.withDisplayKeys(\"gui.galacticube.system.alpha_son\", \"gui.galacticube.system.alpha_son_short\", \"gui.galacticube.system.alpha_son_header\");",
        "\t\tapi.galaxy().registerSystem(alpha);",
        "",
    ]

    def emit_body(sys_var, b):
        pid, ru_n, en_n, typ, grav, breath, orbit, size, selectable, kind, env, dust_mid, stone_mid = b
        cn = java_const(pid)
        gtype = "ASTEROID_FIELD" if kind == "belt" else ("GAS_GIANT" if kind == "gas" else "PLANET")
        icon = f'"{NS}:textures/gui/planet_{pid}.png"'
        addon_lines.append(
            f'\t\tapi.galaxy().registerObject(new GalaxyObject(GalacticsonMod.id("{pid}"), {sys_var}.id(), '
            f'GalaxyObjectType.{gtype}, "gui.galacticube_galacticson.destination.{pid}", {icon}, '
            f'{orbit}, {float(size)}f, {str(selectable).lower()}, null));'
        )
        if not selectable:
            return
        env_expr = "PlanetEnvironment.none()"
        parts = []
        if env.get("heat"):
            parts.append(".withExtremeHeat(true)")
        if env.get("cold"):
            parts.append(".withExtremeCold(true)")
        if env.get("acid"):
            parts.append(".withAcid(true)")
        if env.get("ocean"):
            parts.append(".withOceanWorld(true)")
        if parts:
            env_expr = "PlanetEnvironment.none()" + "".join(parts)
        addon_lines.append(
            f'\t\tapi.destinations().register(Destination.of(GalacticsonMod.id("{pid}"), '
            f'GalacticsonDimensions.{cn}_WORLD, 4, {str(breath).lower()})'
            f'.withGravity({grav}).withEnvironment({env_expr}));'
        )

    for b in SON:
        emit_body("son", b)
    addon_lines.append("")
    for b in ALPHA:
        emit_body("alpha", b)

    addon_lines.append('\t\tGalacticsonMod.LOGGER.info("Registered Galacticson systems Son + Alpha-Son (API {}).", GalacticubeApi.API_VERSION);')
    addon_lines.append("\t}")
    addon_lines.append("}")
    write(ADDON / "src/main/java/ru/galacticube/galacticson/GalacticsonAddon.java", "\n".join(addon_lines) + "\n")

    write(ADDON / "src/client/java/ru/galacticube/galacticson/client/GalacticsonClient.java", """package ru.galacticube.galacticson.client;

import net.fabricmc.api.ClientModInitializer;
import ru.galacticube.galacticson.GalacticsonMod;

public final class GalacticsonClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		GalacticsonMod.LOGGER.info("Galacticson client ready.");
	}
}
""")

    # Check StarType.A exists
    print("Generated addon at", ADDON)
    print("Landable planets:", len([b for b in landable]))
    print("Bodies total:", len(SON) + len(ALPHA))


if __name__ == "__main__":
    main()

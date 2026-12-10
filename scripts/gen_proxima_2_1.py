#!/usr/bin/env python3
"""Galacticube 2.1 — Proxima Centauri system + Alpha Centauri enhancements.

Generates blockstates / models / loot / item textures / dimension + worldgen JSON /
structure JSON / chest loot / advancements / lang entries / mineable tags.

Dust + stone block textures are produced by scripts/recolor_mars_block_textures.py
(Mars recolor only). This script only adds ore-vein speck overlays on top of the
already-recolored planet stone and tints existing item textures.
"""
from __future__ import annotations

import json
import sys
import zlib
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

import generate_planet_ore_variants as ov  # noqa: E402
from gen_ceres_deedee_assets import tint_item  # noqa: E402

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/galacticube"
DATA = RES / "data/galacticube"
MC_DATA = RES / "data/minecraft"
BLOCK_TEX = ASSETS / "textures/block"
ITEM_TEX = ASSETS / "textures/item"
LANG_EN = ASSETS / "lang/en_us.json"
LANG_RU = ASSETS / "lang/ru_ru.json"


def wj(path: Path, data) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


# ----------------------------------------------------------------------------
# Content tables
# ----------------------------------------------------------------------------

# block id -> (EN, RU, loot ("self" | item id), tag ("pickaxe"|"shovel"), tier (None|"iron"))
BLOCKS: dict[str, tuple] = {
    "proxima_b_stone": ("Proxima b Stone", "Камень Проксимы b", "self", "pickaxe", None),
    "proxima_b_dust": ("Proxima b Dust", "Пыль Проксимы b", "self", "shovel", None),
    "proxima_b_bricks": ("Proxima b Bricks", "Кирпичи Проксимы b", "self", "pickaxe", None),
    "proxima_b_anomaly": ("Proxima Anomaly Ore", "Руда аномалии Проксимы", "proxima_flare_shard", "pickaxe", "iron"),
    "proxima_d_stone": ("Proxima d Stone", "Камень Проксимы d", "self", "pickaxe", None),
    "proxima_d_dust": ("Proxima d Dust", "Пыль Проксимы d", "self", "shovel", None),
    "proxima_d_bricks": ("Proxima d Bricks", "Кирпичи Проксимы d", "self", "pickaxe", None),
    "proxima_d_slag": ("Proxima Slag Ore", "Шлаковая руда Проксимы", "proxima_stellar_slag", "pickaxe", "iron"),
    "proxima_c_stone": ("Proxima c Stone", "Камень Проксимы c", "self", "pickaxe", None),
    "proxima_c_dust": ("Proxima c Dust", "Пыль Проксимы c", "self", "shovel", None),
    "proxima_c_bricks": ("Proxima c Bricks", "Кирпичи Проксимы c", "self", "pickaxe", None),
    "proxima_c_ice": ("Proxima c Ice", "Лёд Проксимы c", "self", "pickaxe", None),
    "proxima_c_dark_ice": ("Proxima Dark Ice Ore", "Руда тёмного льда Проксимы", "proxima_dark_ice_shard", "pickaxe", "iron"),
    # Alpha Centauri unique resource veins
    "alpha_centauri_a_b_verdant_vein": ("Verdant Crystal Ore", "Руда зелёного кристалла", "centauri_verdant_crystal", "pickaxe", "iron"),
    "alpha_centauri_a_c_solar_vein": ("Solar Glass Ore", "Руда солнечного стекла", "centauri_solar_glass", "pickaxe", "iron"),
    "alpha_centauri_a_d_frost_vein": ("Frost Alloy Ore", "Руда морозного сплава", "centauri_frost_alloy_sample", "pickaxe", "iron"),
    "alpha_centauri_b_b_oxide_vein": ("Toliman Oxide Ore", "Руда оксида Толимана", "toliman_oxide", "pickaxe", "iron"),
    "alpha_centauri_b_c_scorched_vein": ("Scorched Toliman Ore", "Обожжённая руда Толимана", "toliman_scorched_ore", "pickaxe", "iron"),
}

# AC base blocks that never had loot / mining tags
AC_BASE = ["alpha_centauri_a_b", "alpha_centauri_a_c", "alpha_centauri_a_d", "alpha_centauri_b_b", "alpha_centauri_b_c"]

# vein block -> (stone id, speck colour)
VEINS = {
    "alpha_centauri_a_b_verdant_vein": ("alpha_centauri_a_b_stone", (60, 230, 120)),
    "alpha_centauri_a_c_solar_vein": ("alpha_centauri_a_c_stone", (255, 232, 90)),
    "alpha_centauri_a_d_frost_vein": ("alpha_centauri_a_d_stone", (130, 205, 255)),
    "alpha_centauri_b_b_oxide_vein": ("alpha_centauri_b_b_stone", (232, 112, 58)),
    "alpha_centauri_b_c_scorched_vein": ("alpha_centauri_b_c_stone", (84, 44, 36)),
}

# item id -> (EN, RU, base texture, tint shift)
ITEMS: dict[str, tuple] = {
    "proxima_flare_shard": ("Proxima Flare Shard", "Осколок вспышки Проксимы", "triton_ice_shard.png", (85, -90, -120)),
    "proxima_survey_log": ("Proxima Survey Log", "Журнал съёмки Проксимы", "triton_probe_log.png", (70, -25, -35)),
    "proxima_stellar_slag": ("Stellar Slag", "Звёздный шлак", "nereid_rock_sample.png", (100, 5, -70)),
    "proxima_d_probe_log": ("Proxima d Probe Log", "Журнал зонда Проксимы d", "triton_probe_log.png", (95, 10, -50)),
    "proxima_dark_ice_shard": ("Dark Ice Shard", "Осколок тёмного льда", "triton_ice_shard.png", (-120, -110, -70)),
    "proxima_c_archive_log": ("Proxima c Archive Log", "Журнал архива Проксимы c", "triton_probe_log.png", (-95, -85, 5)),
    "centauri_verdant_crystal": ("Verdant Crystal", "Зелёный кристалл", "triton_ice_shard.png", (-115, 35, -115)),
    "centauri_solar_glass": ("Solar Glass", "Солнечное стекло", "triton_ice_shard.png", (85, 40, -145)),
    "centauri_frost_alloy_sample": ("Frost Alloy Sample", "Образец морозного сплава", "nereid_rock_sample.png", (-25, 30, 75)),
    "toliman_oxide": ("Toliman Oxide", "Оксид Толимана", "nereid_rock_sample.png", (75, -30, -60)),
    "toliman_scorched_ore": ("Scorched Toliman Ore Chunk", "Обожжённый обломок Толимана", "nereid_rock_sample.png", (-10, -60, -110)),
}

WORLDS = {
    # id: (ambient, biome sky colour, fog colour)
    "proxima_b": (0.10, 0x4A1018, 0x2A0A10),
    "proxima_d": (0.12, 0x5A2008, 0x341004),
    "proxima_c": (0.04, 0x050912, 0x050912),
}

# Ore-like resource inside each Proxima world: (block id, stone id, size, count)
WORLD_ORES = {
    "proxima_b": ("proxima_b_anomaly", "proxima_b_stone", 7, 8),
    "proxima_d": ("proxima_d_slag", "proxima_d_stone", 7, 8),
    "proxima_c": ("proxima_c_dark_ice", "proxima_c_stone", 7, 8),
}

# structure site id -> (biome, step, spacing, separation, salt)
SITES = {
    "proxima_research_station": ("galacticube:proxima_b", 34, 14, 2100101),
    "proxima_anomaly_ruin": ("galacticube:proxima_b", 30, 12, 2100102),
    "proxima_radiation_shelter": ("galacticube:proxima_d", 32, 13, 2100201),
    "proxima_scout_probe": ("galacticube:proxima_d", 28, 11, 2100202),
    "proxima_ice_outpost": ("galacticube:proxima_c", 34, 14, 2100301),
    "proxima_dark_archive": ("galacticube:proxima_c", 30, 12, 2100302),
    "centauri_outpost_a_b": ("galacticube:alpha_centauri_a_b", 32, 13, 2100401),
    "centauri_outpost_a_c": ("galacticube:alpha_centauri_a_c", 32, 13, 2100402),
    "centauri_outpost_a_d": ("galacticube:alpha_centauri_a_d", 32, 13, 2100403),
    "centauri_outpost_b_b": ("galacticube:alpha_centauri_b_b", 32, 13, 2100404),
    "centauri_outpost_b_c": ("galacticube:alpha_centauri_b_c", 32, 13, 2100405),
}

SITE_NAMES = {
    "proxima_research_station": ("Proxima Research Station", "Исследовательская станция Проксимы"),
    "proxima_anomaly_ruin": ("Proxima Anomaly Ruin", "Руины аномалии Проксимы"),
    "proxima_radiation_shelter": ("Proxima Radiation Shelter", "Радиационное убежище Проксимы"),
    "proxima_scout_probe": ("Proxima Scout Probe", "Разведзонд Проксимы"),
    "proxima_ice_outpost": ("Proxima Ice Outpost", "Ледяной форпост Проксимы"),
    "proxima_dark_archive": ("Proxima Dark Archive", "Тёмный архив Проксимы"),
}

# chest loot: site -> [(item, weight, min, max)]
LOOT = {
    "proxima_research_station": [
        ("galacticube:proxima_survey_log", 12, 1, 1), ("galacticube:proxima_flare_shard", 10, 1, 4),
        ("galacticube:battery", 5, 1, 1), ("galacticube:oxygen_tank", 4, 1, 1),
        ("minecraft:iron_ingot", 6, 2, 6), ("galacticube:titanium_ingot", 3, 1, 2),
    ],
    "proxima_anomaly_ruin": [
        ("galacticube:proxima_flare_shard", 14, 2, 6), ("galacticube:proxima_survey_log", 6, 1, 1),
        ("minecraft:amethyst_shard", 6, 2, 6), ("galacticube:energy_matrix", 2, 1, 1),
        ("minecraft:gold_ingot", 6, 2, 5),
    ],
    "proxima_radiation_shelter": [
        ("galacticube:proxima_stellar_slag", 12, 1, 4), ("galacticube:proxima_d_probe_log", 8, 1, 1),
        ("galacticube:battery", 6, 1, 1), ("galacticube:oxygen_tank", 5, 1, 1),
        ("minecraft:iron_ingot", 6, 2, 6), ("minecraft:redstone", 6, 4, 10),
    ],
    "proxima_scout_probe": [
        ("galacticube:proxima_d_probe_log", 12, 1, 1), ("galacticube:proxima_stellar_slag", 8, 1, 3),
        ("galacticube:battery", 5, 1, 1), ("minecraft:copper_ingot", 8, 3, 8),
    ],
    "proxima_ice_outpost": [
        ("galacticube:proxima_dark_ice_shard", 12, 1, 4), ("galacticube:proxima_c_archive_log", 6, 1, 1),
        ("galacticube:battery", 5, 1, 1), ("galacticube:oxygen_tank", 5, 1, 1),
        ("minecraft:iron_ingot", 6, 2, 6), ("minecraft:coal", 8, 4, 10),
    ],
    "proxima_dark_archive": [
        ("galacticube:proxima_c_archive_log", 12, 1, 1), ("galacticube:proxima_dark_ice_shard", 10, 1, 4),
        ("galacticube:energy_matrix", 3, 1, 1), ("minecraft:diamond", 3, 1, 2),
        ("minecraft:lapis_lazuli", 8, 3, 9), ("galacticube:uranium_ingot", 3, 1, 3),
    ],
    "centauri_outpost_a_b": [
        ("galacticube:centauri_verdant_crystal", 14, 1, 4), ("galacticube:battery", 5, 1, 1),
        ("galacticube:oxygen_tank", 4, 1, 1), ("minecraft:iron_ingot", 6, 2, 6),
    ],
    "centauri_outpost_a_c": [
        ("galacticube:centauri_solar_glass", 14, 1, 4), ("galacticube:battery", 5, 1, 1),
        ("galacticube:oxygen_tank", 4, 1, 1), ("minecraft:gold_ingot", 6, 2, 5),
    ],
    "centauri_outpost_a_d": [
        ("galacticube:centauri_frost_alloy_sample", 14, 1, 4), ("galacticube:battery", 5, 1, 1),
        ("galacticube:oxygen_tank", 4, 1, 1), ("minecraft:iron_ingot", 6, 2, 6),
    ],
    "centauri_outpost_b_b": [
        ("galacticube:toliman_oxide", 14, 1, 4), ("galacticube:battery", 5, 1, 1),
        ("galacticube:oxygen_tank", 4, 1, 1), ("minecraft:copper_ingot", 8, 3, 8),
    ],
    "centauri_outpost_b_c": [
        ("galacticube:toliman_scorched_ore", 14, 1, 4), ("galacticube:battery", 5, 1, 1),
        ("galacticube:oxygen_tank", 4, 1, 1), ("minecraft:redstone", 6, 4, 10),
    ],
}

# ----------------------------------------------------------------------------
# Blocks: blockstate / models / loot / textures (veins)
# ----------------------------------------------------------------------------


def silk_ore_loot(block: str, drop: str) -> dict:
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "entries": [{
                "type": "minecraft:alternatives",
                "children": [
                    {
                        "type": "minecraft:item",
                        "name": f"galacticube:{block}",
                        "conditions": [{
                            "condition": "minecraft:match_tool",
                            "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]},
                        }],
                    },
                    {
                        "type": "minecraft:item",
                        "name": f"galacticube:{drop}",
                        "functions": [
                            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 2}},
                            {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                            {"function": "minecraft:explosion_decay"},
                        ],
                    },
                ],
            }],
        }],
    }


def self_loot(block: str) -> dict:
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "entries": [{"type": "minecraft:item", "name": f"galacticube:{block}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
    }


def block_assets(b: str, loot: dict) -> None:
    wj(ASSETS / "blockstates" / f"{b}.json", {"variants": {"": {"model": f"galacticube:block/{b}"}}})
    wj(ASSETS / "models/block" / f"{b}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"galacticube:block/{b}"}})
    wj(ASSETS / "models/item" / f"{b}.json", {"parent": f"galacticube:block/{b}"})
    wj(DATA / "loot_tables/blocks" / f"{b}.json", loot)


def gen_blocks(en: dict, ru: dict) -> None:
    # vein textures: speck overlay on the (already Mars-recoloured) AC stone
    for vein, (stone, colour) in VEINS.items():
        base = ov.load_stone(stone)
        tex = ov.add_specks(base, colour, zlib.crc32(vein.encode()) & 0xFFFF)
        tex.save(BLOCK_TEX / f"{vein}.png")
        print("vein tex", vein)

    for b, (n_en, n_ru, drop, _tag, _tier) in BLOCKS.items():
        loot = self_loot(b) if drop == "self" else silk_ore_loot(b, drop)
        block_assets(b, loot)
        en[f"block.galacticube.{b}"] = n_en
        ru[f"block.galacticube.{b}"] = n_ru

    # AC base blocks: loot tables were missing (drop nothing) -> self drop
    for p in AC_BASE:
        for kind in ("stone", "dust"):
            path = DATA / "loot_tables/blocks" / f"{p}_{kind}.json"
            if not path.exists():
                wj(path, self_loot(f"{p}_{kind}"))


def gen_tags() -> None:
    def load(p: Path) -> dict:
        return json.loads(p.read_text(encoding="utf-8")) if p.exists() else {"replace": False, "values": []}

    pick = load(MC_DATA / "tags/blocks/mineable/pickaxe.json")
    shovel = load(MC_DATA / "tags/blocks/mineable/shovel.json")
    iron = load(MC_DATA / "tags/blocks/needs_iron_tool.json")
    pv, sv, iv = set(pick["values"]), set(shovel["values"]), set(iron["values"])
    for b, (_a, _b, _d, tag, tier) in BLOCKS.items():
        (pv if tag == "pickaxe" else sv).add(f"galacticube:{b}")
        if tier == "iron":
            iv.add(f"galacticube:{b}")
    for p in AC_BASE:
        pv.add(f"galacticube:{p}_stone")
        sv.add(f"galacticube:{p}_dust")
    pick["values"], shovel["values"], iron["values"] = sorted(pv), sorted(sv), sorted(iv)
    wj(MC_DATA / "tags/blocks/mineable/pickaxe.json", pick)
    wj(MC_DATA / "tags/blocks/mineable/shovel.json", shovel)
    wj(MC_DATA / "tags/blocks/needs_iron_tool.json", iron)


# ----------------------------------------------------------------------------
# Items
# ----------------------------------------------------------------------------


def gen_items(en: dict, ru: dict) -> None:
    for it, (n_en, n_ru, base, shift) in ITEMS.items():
        src = ITEM_TEX / base
        if not src.exists():
            src = ITEM_TEX / "nereid_rock_sample.png"
        tint_item(src, f"{it}.png", shift)
        wj(ASSETS / "models/item" / f"{it}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"galacticube:item/{it}"},
        })
        en[f"item.galacticube.{it}"] = n_en
        ru[f"item.galacticube.{it}"] = n_ru


# ----------------------------------------------------------------------------
# Dimensions + worldgen
# ----------------------------------------------------------------------------


def dimension_type(ambient: float) -> dict:
    return {
        "ultrawarm": False, "natural": False, "coordinate_scale": 1.0, "has_skylight": True,
        "has_ceiling": False, "ambient_light": ambient, "logical_height": 384,
        "infiniburn": "#minecraft:infiniburn_overworld", "effects": "galacticube:vacuum",
        "min_y": -64, "height": 384, "piglin_safe": False, "bed_works": True,
        "respawn_anchor_works": False, "has_raids": False,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "value": {"min_inclusive": 0, "max_inclusive": 7}},
        "monster_spawn_block_light_limit": 0,
    }


def biome(sky: int, fog: int) -> dict:
    return {
        "precipitation": "none", "temperature": 0.0, "downfall": 0.0,
        "effects": {"sky_color": sky, "fog_color": fog, "water_color": 4159204, "water_fog_color": 329011},
        "spawners": {k: [] for k in ("monster", "creature", "ambient", "axolotls", "underground_water_creature",
                                       "water_creature", "water_ambient", "misc")},
        "spawn_costs": {}, "carvers": {"air": []}, "features": [], "has_precipitation": False,
    }


def ore_cfg(target: str, state: str, size: int) -> dict:
    return {
        "type": "minecraft:ore",
        "config": {
            "size": size, "discard_chance_on_air_exposure": 0.0,
            "targets": [{
                "target": {"predicate_type": "minecraft:block_match", "block": f"galacticube:{target}"},
                "state": {"Name": f"galacticube:{state}"},
            }],
        },
    }


def ore_placed(name: str, count: int, y_min: int, y_max: int) -> dict:
    return {
        "feature": f"galacticube:{name}",
        "placement": [
            {"type": "minecraft:count", "count": count},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:height_range", "height": {
                "type": "minecraft:uniform",
                "min_inclusive": {"absolute": y_min}, "max_inclusive": {"absolute": y_max}}},
            {"type": "minecraft:biome"},
        ],
    }


def gen_worlds() -> None:
    for w, (ambient, sky, fog) in WORLDS.items():
        wj(DATA / "dimension" / f"{w}.json", {
            "type": f"galacticube:{w}",
            "generator": {
                "type": "minecraft:noise",
                "biome_source": {"type": "minecraft:fixed", "biome": f"galacticube:{w}"},
                "settings": "minecraft:overworld",
            },
        })
        wj(DATA / "dimension_type" / f"{w}.json", dimension_type(ambient))
        wj(DATA / "worldgen/biome" / f"{w}.json", biome(sky, fog))
        wj(DATA / "worldgen/configured_feature" / f"{w}_surface_replace.json",
           {"type": f"galacticube:{w}_surface_replace", "config": {}})
        wj(DATA / "worldgen/placed_feature" / f"{w}_surface.json", {
            "feature": f"galacticube:{w}_surface_replace",
            "placement": [
                {"type": "minecraft:count", "count": 1},
                {"type": "minecraft:in_square"},
                {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
                {"type": "minecraft:biome"},
            ],
        })
        block, stone, size, count = WORLD_ORES[w]
        wj(DATA / "worldgen/configured_feature" / f"{block}_ore.json", ore_cfg(stone, block, size))
        wj(DATA / "worldgen/placed_feature" / f"{block}_ore.json", ore_placed(f"{block}_ore", count, -24, 72))

    for vein, (stone, _c) in VEINS.items():
        wj(DATA / "worldgen/configured_feature" / f"{vein}.json", ore_cfg(stone, vein, 6))
        wj(DATA / "worldgen/placed_feature" / f"{vein}.json", ore_placed(vein, 6, -24, 64))


# Planet ore variants (iron / nickel / titanium / uranium) for the Proxima trio.
NEW_PLANETS = [
    ("proxima_b", "proxima_b_stone", "Proxima b", "Проксимы b"),
    ("proxima_d", "proxima_d_stone", "Proxima d", "Проксимы d"),
    ("proxima_c", "proxima_c_stone", "Proxima c", "Проксимы c"),
]
ORE_RU = {"iron": "Железо", "nickel": "Никель", "titanium": "Титан", "uranium": "Уран"}


def gen_planet_ores(en: dict, ru: dict) -> None:
    pick = json.loads(ov.PICKAXE.read_text(encoding="utf-8"))
    iron_t = json.loads(ov.IRON_TOOL.read_text(encoding="utf-8"))
    stone_t = json.loads(ov.STONE_TOOL.read_text(encoding="utf-8"))
    dia_t = json.loads(ov.DIAMOND_TOOL.read_text(encoding="utf-8"))
    pv, iv, sv, dv = set(pick["values"]), set(iron_t["values"]), set(stone_t["values"]), set(dia_t["values"])

    for p_id, stone, n_en, n_ru in NEW_PLANETS:
        base = ov.load_stone(stone)
        for ore_id, color, en_ore, _ru_ore, smelt, xp in ov.ORES:
            block_id = f"{p_id}_{ore_id}_ore"
            full = f"galacticube:{block_id}"
            ov.add_specks(base, color, zlib.crc32(block_id.encode()) & 0xFFFF).save(BLOCK_TEX / f"{block_id}.png")
            block_assets(block_id, self_loot(block_id))
            for kind, cook in (("smelting", 200), ("blasting", 100)):
                wj(ov.RECIPES / f"{block_id}_{kind}.json", {
                    "type": f"minecraft:{kind}", "ingredient": {"item": full},
                    "result": smelt, "experience": xp, "cookingtime": cook,
                })
            en[f"block.galacticube.{block_id}"] = f"{n_en} {en_ore} Ore"
            ru[f"block.galacticube.{block_id}"] = f"{ORE_RU[ore_id]} {n_ru}"
            pv.add(full)
            if ore_id == "titanium":
                iv.add(full)
            elif ore_id in ("nickel", "uranium"):
                dv.add(full)
            else:
                sv.add(full)

            cfg_path = ov.CFG / f"planet_{ore_id}_ore.json"
            cfg = json.loads(cfg_path.read_text(encoding="utf-8"))
            targets = cfg["config"]["targets"]
            if not any(t["state"]["Name"] == full for t in targets):
                entry = {
                    "target": {"predicate_type": "minecraft:block_match", "block": f"galacticube:{stone}"},
                    "state": {"Name": full},
                }
                # keep vanilla fallbacks last
                idx = next((i for i, t in enumerate(targets) if t["target"]["block"].startswith("minecraft:")), len(targets))
                targets.insert(idx, entry)
                wj(cfg_path, cfg)

    pick["values"], iron_t["values"] = sorted(pv), sorted(iv)
    stone_t["values"], dia_t["values"] = sorted(sv), sorted(dv)
    wj(ov.PICKAXE, pick)
    wj(ov.IRON_TOOL, iron_t)
    wj(ov.STONE_TOOL, stone_t)
    wj(ov.DIAMOND_TOOL, dia_t)

    # AC vein worlds also get planet ore pickaxe tag already; nothing else.


# ----------------------------------------------------------------------------
# Structures + loot
# ----------------------------------------------------------------------------


def chest_loot(name: str, items: list[tuple]) -> None:
    entries = []
    for item, weight, lo, hi in items:
        e = {"type": "minecraft:item", "name": item, "weight": weight}
        if not (lo == hi == 1):
            e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
        entries.append(e)
    wj(DATA / "loot_tables/chests" / f"{name}.json", {
        "type": "minecraft:chest",
        "pools": [{"rolls": {"type": "minecraft:uniform", "min": 3, "max": 5}, "entries": entries}],
    })


def gen_structures(en: dict, ru: dict) -> None:
    for site, (biome_id, spacing, sep, salt) in SITES.items():
        wj(DATA / "worldgen/structure" / f"{site}.json", {
            "type": "galacticube:site",
            "site": site,
            "biomes": biome_id,
            "step": "surface_structures",
            "terrain_adaptation": "beard_thin",
            "spawn_overrides": {},
        })
        wj(DATA / "worldgen/structure_set" / f"{site}.json", {
            "structures": [{"structure": f"galacticube:{site}", "weight": 1}],
            "placement": {"type": "minecraft:random_spread", "spacing": spacing, "separation": sep, "salt": salt},
        })
        chest_loot(site, LOOT[site])


# ----------------------------------------------------------------------------
# Advancements
# ----------------------------------------------------------------------------

ADV = DATA / "advancements/exploration"


def adv(name: str, icon: str, frame: str, parent: str | None, criteria: dict, requirements: list,
        xp: int, hidden: bool = False) -> None:
    data = {
        "display": {
            "icon": {"item": icon},
            "title": {"translate": f"advancements.galacticube.exploration.{name}.title"},
            "description": {"translate": f"advancements.galacticube.exploration.{name}.description"},
            "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": hidden,
        },
        "criteria": criteria,
        "requirements": requirements,
        "rewards": {"experience": xp},
    }
    if parent:
        data["parent"] = f"galacticube:exploration/{parent}"
    wj(ADV / f"{name}.json", data)


def dim_crit(dim: str) -> dict:
    return {"entered": {"trigger": "minecraft:changed_dimension", "conditions": {"to": f"galacticube:{dim}"}}}


def item_crit(item: str) -> dict:
    return {"got": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [f"galacticube:{item}"]}]}}}


# (name, icon, frame, parent, item/dim, xp, en title, en desc, ru title, ru desc)
def gen_advancements(en: dict, ru: dict) -> None:
    def put(name, t_en, d_en, t_ru, d_ru):
        en[f"advancements.galacticube.exploration.{name}.title"] = t_en
        en[f"advancements.galacticube.exploration.{name}.description"] = d_en
        ru[f"advancements.galacticube.exploration.{name}.title"] = t_ru
        ru[f"advancements.galacticube.exploration.{name}.description"] = d_ru

    visits = [
        ("visit_proxima_b", "proxima_b", "galacticube:proxima_b_stone", "visit_alpha_centauri_b_c", 30,
         "Red Dawn", "Land on Proxima b under the crimson light of the nearest star",
         "Красный рассвет", "Высадитесь на Проксиму b под багровым светом ближайшей звезды"),
        ("visit_proxima_d", "proxima_d", "galacticube:proxima_d_slag", "visit_proxima_b", 30,
         "Furnace Orbit", "Land on scorched Proxima d, where a day lasts only minutes",
         "Раскалённая орбита", "Высадитесь на раскалённую Проксиму d, где сутки длятся минуты"),
        ("visit_proxima_c", "proxima_c", "galacticube:proxima_c_dark_ice", "visit_proxima_d", 35,
         "Edge of the Dark", "Land on frozen Proxima c, a world lit only by a dim red ember",
         "Край тьмы", "Высадитесь на ледяную Проксиму c — мир, освещённый лишь тусклым красным угольком"),
    ]
    for name, dim, icon, parent, xp, t_en, d_en, t_ru, d_ru in visits:
        adv(name, icon, "task", parent, dim_crit(dim), [["entered"]], xp)
        put(name, t_en, d_en, t_ru, d_ru)

    # Proxima system goal: visit all three
    crit = {f"galacticube_{d}": {"trigger": "minecraft:changed_dimension", "conditions": {"to": f"galacticube:{d}"}}
            for d in ("proxima_b", "proxima_d", "proxima_c")}
    adv("proxima", "minecraft:redstone_block", "goal", "visit_proxima_c", crit, [[k] for k in crit], 150, hidden=True)
    put("proxima", "Neighbour Star", "Visit every world of the Proxima Centauri system",
        "Соседняя звезда", "Посетите все миры системы Проксимы Центавра")

    items = [
        ("proxima_flare_shard", "proxima_flare_shard", "task", "visit_proxima_b", 15,
         "Starfire Glass", "Mine a flare shard from a Proxima anomaly",
         "Стекло звёздного огня", "Добудьте осколок вспышки из аномалии Проксимы"),
        ("proxima_survey_log", "proxima_survey_log", "goal", "proxima_flare_shard", 25,
         "Neighbour's Notes", "Recover a survey log from a Proxima research station",
         "Заметки соседа", "Достаньте журнал съёмки из исследовательской станции Проксимы"),
        ("proxima_stellar_slag", "proxima_stellar_slag", "task", "visit_proxima_d", 20,
         "Slag of a Star", "Mine glowing stellar slag on Proxima d",
         "Шлак звезды", "Добудьте светящийся звёздный шлак на Проксиме d"),
        ("proxima_d_probe_log", "proxima_d_probe_log", "goal", "proxima_stellar_slag", 25,
         "Burnt Black Box", "Recover the log of a scout probe on Proxima d",
         "Обугленный самописец", "Достаньте журнал разведзонда на Проксиме d"),
        ("proxima_dark_ice_shard", "proxima_dark_ice_shard", "task", "visit_proxima_c", 20,
         "Ice That Drinks Light", "Mine a dark ice shard on Proxima c",
         "Лёд, пьющий свет", "Добудьте осколок тёмного льда на Проксиме c"),
        ("proxima_c_archive_log", "proxima_c_archive_log", "challenge", "proxima_dark_ice_shard", 50,
         "Archive in the Dark", "Recover a log from the Proxima Dark Archive",
         "Архив во тьме", "Достаньте журнал из Тёмного архива Проксимы"),
        ("centauri_verdant_crystal", "centauri_verdant_crystal", "task", "visit_alpha_centauri_a_b", 20,
         "Green Light of Rigil", "Mine a verdant crystal on Alpha Centauri Ab",
         "Зелёный свет Ригеля", "Добудьте зелёный кристалл на Альфа Центавра Ab"),
        ("centauri_solar_glass", "centauri_solar_glass", "task", "visit_alpha_centauri_a_c", 20,
         "Sun-Fused", "Mine solar glass on scorched Alpha Centauri Ac",
         "Сплавленное солнцем", "Добудьте солнечное стекло на раскалённой Альфа Центавра Ac"),
        ("centauri_frost_alloy_sample", "centauri_frost_alloy_sample", "task", "visit_alpha_centauri_a_d", 20,
         "Cold Metal", "Mine a frost alloy sample on Alpha Centauri Ad",
         "Холодный металл", "Добудьте образец морозного сплава на Альфа Центавра Ad"),
        ("toliman_oxide", "toliman_oxide", "task", "visit_alpha_centauri_b_b", 20,
         "Rust of Toliman", "Mine Toliman oxide on Alpha Centauri Bb",
         "Ржавчина Толимана", "Добудьте оксид Толимана на Альфа Центавра Bb"),
        ("toliman_scorched_ore", "toliman_scorched_ore", "task", "visit_alpha_centauri_b_c", 20,
         "Cinder Ore", "Mine scorched Toliman ore on Alpha Centauri Bc",
         "Рудная зола", "Добудьте обожжённую руду Толимана на Альфа Центавра Bc"),
    ]
    for name, item, frame, parent, xp, t_en, d_en, t_ru, d_ru in items:
        adv(name, f"galacticube:{item}", frame, parent, item_crit(item), [["got"]], xp)
        put(name, t_en, d_en, t_ru, d_ru)

    # Extend all_worlds with Proxima trio
    path = ADV / "all_worlds.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    for d in ("proxima_b", "proxima_d", "proxima_c"):
        key = f"galacticube_{d}"
        if key not in data["criteria"]:
            data["criteria"][key] = {"trigger": "minecraft:changed_dimension", "conditions": {"to": f"galacticube:{d}"}}
            data["requirements"].append([key])
    wj(path, data)


# ----------------------------------------------------------------------------
# Lang
# ----------------------------------------------------------------------------


def gen_lang(en: dict, ru: dict) -> None:
    for d, n_en, n_ru in (("proxima_b", "Proxima b", "Проксима b"),
                          ("proxima_d", "Proxima d", "Проксима d"),
                          ("proxima_c", "Proxima c", "Проксима c")):
        en[f"gui.galacticube.destination.{d}"] = n_en
        ru[f"gui.galacticube.destination.{d}"] = n_ru
    en["gui.galacticube.system.proxima_short"] = "Proxima"
    en["gui.galacticube.system.proxima_header"] = "☉ Proxima Centauri"
    en["gui.galacticube.system.proxima_system"] = "Proxima Centauri System"
    ru["gui.galacticube.system.proxima_short"] = "Проксима"
    ru["gui.galacticube.system.proxima_header"] = "☉ Проксима Центавра"
    ru["gui.galacticube.system.proxima_system"] = "Система Проксимы Центавра"

    en["message.galacticube.proxima.flare_warning"] = "WARNING: stellar flare incoming — find shelter"
    en["message.galacticube.proxima.flare_active"] = "STELLAR FLARE — radiation burns exposed skin, electronics drain"
    en["message.galacticube.proxima.flare_burn"] = "The flare burns you! Wear a THERMAL suit or hide under cover"
    en["hud.galacticube.proxima.flare_warning"] = "STELLAR FLARE APPROACHING"
    en["hud.galacticube.proxima.flare_active"] = "STELLAR FLARE ACTIVE"
    ru["message.galacticube.proxima.flare_warning"] = "ПРЕДУПРЕЖДЕНИЕ: приближается звёздная вспышка — найдите укрытие"
    ru["message.galacticube.proxima.flare_active"] = "ЗВЁЗДНАЯ ВСПЫШКА — радиация жжёт кожу, электроника разряжается"
    ru["message.galacticube.proxima.flare_burn"] = "Вспышка обжигает вас! Наденьте ТЕРМОСТОЙКИЙ скафандр или спрячьтесь под крышей"
    ru["hud.galacticube.proxima.flare_warning"] = "ЗВЁЗДНАЯ ВСПЫШКА ПРИБЛИЖАЕТСЯ"
    ru["hud.galacticube.proxima.flare_active"] = "ЗВЁЗДНАЯ ВСПЫШКА АКТИВНА"

    for site, (n_en, n_ru) in SITE_NAMES.items():
        en[f"structure.galacticube.{site}"] = n_en
        ru[f"structure.galacticube.{site}"] = n_ru
    for site, (n_en, n_ru) in {
        "centauri_outpost_a_b": ("Rigil Kent Verdant Outpost", "Зелёный форпост Ригель Кентавра"),
        "centauri_outpost_a_c": ("Rigil Kent Solar Outpost", "Солнечный форпост Ригель Кентавра"),
        "centauri_outpost_a_d": ("Rigil Kent Frost Outpost", "Морозный форпост Ригель Кентавра"),
        "centauri_outpost_b_b": ("Toliman Oxide Outpost", "Оксидный форпост Толимана"),
        "centauri_outpost_b_c": ("Toliman Cinder Outpost", "Пепельный форпост Толимана"),
    }.items():
        en[f"structure.galacticube.{site}"] = n_en
        ru[f"structure.galacticube.{site}"] = n_ru

def main() -> None:
    en = json.loads(LANG_EN.read_text(encoding="utf-8"))
    ru = json.loads(LANG_RU.read_text(encoding="utf-8"))

    gen_blocks(en, ru)
    gen_tags()
    gen_items(en, ru)
    gen_worlds()
    gen_planet_ores(en, ru)
    gen_structures(en, ru)
    gen_advancements(en, ru)
    gen_lang(en, ru)

    LANG_EN.write_text(json.dumps(en, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    LANG_RU.write_text(json.dumps(ru, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("done")


if __name__ == "__main__":
    main()

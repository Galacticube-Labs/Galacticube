#!/usr/bin/env python3
"""Generate per-planet iron/nickel/titanium/uranium ore assets."""
from __future__ import annotations

import json
import os
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
BLOCK_TEX = ROOT / "src/main/resources/assets/galacticube/textures/block"
BLOCK_MODEL = ROOT / "src/main/resources/assets/galacticube/models/block"
ITEM_MODEL = ROOT / "src/main/resources/assets/galacticube/models/item"
BLOCKSTATE = ROOT / "src/main/resources/assets/galacticube/blockstates"
LOOT = ROOT / "src/main/resources/data/galacticube/loot_tables/blocks"
RECIPES = ROOT / "src/main/resources/data/galacticube/recipes"
CFG = ROOT / "src/main/resources/data/galacticube/worldgen/configured_feature"
PLACED = ROOT / "src/main/resources/data/galacticube/worldgen/placed_feature"
PICKAXE = ROOT / "src/main/resources/data/minecraft/tags/blocks/mineable/pickaxe.json"
IRON_TOOL = ROOT / "src/main/resources/data/minecraft/tags/blocks/needs_iron_tool.json"
STONE_TOOL = ROOT / "src/main/resources/data/minecraft/tags/blocks/needs_stone_tool.json"
DIAMOND_TOOL = ROOT / "src/main/resources/data/minecraft/tags/blocks/needs_diamond_tool.json"
LANG_EN = ROOT / "src/main/resources/assets/galacticube/lang/en_us.json"
LANG_RU = ROOT / "src/main/resources/assets/galacticube/lang/ru_ru.json"

# (id prefix, stone block id, display EN, display RU, extra target stones)
PLANETS = [
    ("lunar", "lunar_stone", "Lunar", "Лунн", ["moon_rock"]),
    ("mars", "mars_stone", "Mars", "Марсианск", []),
    ("venus", "venus_stone", "Venus", "Венерианск", []),
    ("mercury", "mercury_stone", "Mercury", "Меркурианск", []),
    ("io", "io_stone", "Io", "Ио", []),
    ("europa", "europa_stone", "Europa", "Европ", []),
    ("ganymede", "ganymede_stone", "Ganymede", "Ганимедов", []),
    ("callisto", "callisto_stone", "Callisto", "Каллистов", []),
    ("titan", "titan_stone", "Titan", "Титанов", []),
    ("enceladus", "enceladus_stone", "Enceladus", "Энцеладов", []),
    ("rhea", "rhea_stone", "Rhea", "Реев", []),
    ("iapetus", "iapetus_stone", "Iapetus", "Япетов", ["iapetus_ridge_rock"]),
    ("phobos", "phobos_stone", "Phobos", "Фобос", []),
    ("deimos", "deimos_stone", "Deimos", "Деймос", []),
    ("miranda", "miranda_stone", "Miranda", "Миранд", []),
    ("ariel", "ariel_stone", "Ariel", "Ариэл", []),
    ("oberon", "oberon_stone", "Oberon", "Оберонов", []),
    ("titania", "titania_stone", "Titania", "Титанианск", []),
    ("triton", "triton_stone", "Triton", "Тритонов", []),
    ("nereid", "nereid_stone", "Nereid", "Нереид", []),
    ("pluto", "pluto_stone", "Pluto", "Плутонов", []),
    ("ceres", "ceres_stone", "Ceres", "Церер", []),
    ("asteroid", "asteroid_stone", "Asteroid", "Астероидн", ["asteroid_dust"]),
    ("deedee", "deedee_stone", "DeeDee", "ДиДи", []),
    ("alpha_centauri_a_b", "alpha_centauri_a_b_stone", "α Cen Ab", "α Центавра Ab", []),
    ("alpha_centauri_a_c", "alpha_centauri_a_c_stone", "α Cen Ac", "α Центавра Ac", []),
    ("alpha_centauri_a_d", "alpha_centauri_a_d_stone", "α Cen Ad", "α Центавра Ad", []),
    ("alpha_centauri_b_b", "alpha_centauri_b_b_stone", "α Cen Bb", "α Центавра Bb", []),
    ("alpha_centauri_b_c", "alpha_centauri_b_c_stone", "α Cen Bc", "α Центавра Bc", []),
    ("proxima_b", "proxima_b_stone", "Proxima b", "Проксимы b", []),
    ("proxima_d", "proxima_d_stone", "Proxima d", "Проксимы d", []),
    ("proxima_c", "proxima_c_stone", "Proxima c", "Проксимы c", []),
    ("kepler_22b", "kepler_22b_stone", "Kepler-22b", "Кеплер-22b", []),
    ("kepler_138b", "kepler_138b_stone", "Kepler-138b", "Кеплер-138b", []),
    ("kepler_138c", "kepler_138c_stone", "Kepler-138c", "Кеплер-138c", []),
    ("kepler_138d", "kepler_138d_stone", "Kepler-138d", "Кеплер-138d", []),
    ("k2_18b", "k2_18b_stone", "K2-18b", "K2-18b", []),
    ("k2_18c", "k2_18c_stone", "K2-18c", "K2-18c", []),
    ("gj_1214b", "gj_1214b_stone", "GJ 1214b", "GJ 1214b", []),
    ("toi_1452b", "toi_1452b_stone", "TOI-1452b", "TOI-1452b", []),
    ("k2v_b", "k2v_b_stone", "K2V-b", "K2V-b", []),
    ("barnard_b", "barnard_b_stone", "Barnard b", "Барнарда b", []),
    ("barnard_c", "barnard_c_stone", "Barnard c", "Барнарда c", []),
    ("barnard_d", "barnard_d_stone", "Barnard d", "Барнарда d", []),
]

ORES = [
    ("iron", (190, 150, 120), "Iron", "железо", "galacticube:lunar_iron_ingot", 0.7),
    ("nickel", (200, 180, 120), "Nickel", "никель", "galacticube:nickel_ingot", 0.7),
    ("titanium", (120, 165, 210), "Titanium", "титан", "galacticube:titanium_ingot", 0.8),
    ("uranium", (90, 220, 95), "Uranium", "уран", "galacticube:uranium_ingot", 1.0),
]

# mars iron already smelts to mars iron
SMELT_OVERRIDE = {
    "mars_iron_ore": "galacticube:mars_iron_ingot",
}


def clamp(v: int) -> int:
    return max(0, min(255, int(v)))


def load_stone(name: str) -> Image.Image:
    path = BLOCK_TEX / f"{name}.png"
    if not path.exists():
        img = Image.new("RGBA", (16, 16), (90, 90, 95, 255))
        return img
    im = Image.open(path).convert("RGBA")
    if im.size != (16, 16):
        im = im.resize((16, 16), Image.NEAREST)
    return im


def add_specks(img: Image.Image, color: tuple[int, int, int], seed: int) -> Image.Image:
    rnd = random.Random(seed)
    out = img.copy()
    px = out.load()
    for _ in range(36):
        x = rnd.randint(0, 15)
        y = rnd.randint(0, 15)
        for dx, dy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)):
            if rnd.random() > 0.62:
                continue
            xx, yy = x + dx, y + dy
            if 0 <= xx < 16 and 0 <= yy < 16:
                r, g, b, a = px[xx, yy]
                cr, cg, cb = color
                px[xx, yy] = (
                    clamp(r * 0.35 + cr * 0.65),
                    clamp(g * 0.35 + cg * 0.65),
                    clamp(b * 0.35 + cb * 0.65),
                    255,
                )
    return out


def write_json(path: Path, data) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
        f.write("\n")


def ru_adj(prefix: str, ore_ru: str) -> str:
    # "Лунн" + "ое железо" / "Марсианск" + "ий никель"
    if ore_ru == "железо":
        return f"{prefix}ое железо"
    if prefix.endswith("ск"):
        return f"{prefix}ий {ore_ru}"
    if prefix.endswith(("ов", "ев")):
        return f"{prefix} {ore_ru}"
    return f"{prefix} {ore_ru}"


def main() -> None:
    en = json.loads(LANG_EN.read_text(encoding="utf-8"))
    ru = json.loads(LANG_RU.read_text(encoding="utf-8"))
    pickaxe = json.loads(PICKAXE.read_text(encoding="utf-8"))
    iron_tool = json.loads(IRON_TOOL.read_text(encoding="utf-8"))
    stone_tool = json.loads(STONE_TOOL.read_text(encoding="utf-8")) if STONE_TOOL.exists() else {"replace": False, "values": []}
    diamond_tool = json.loads(DIAMOND_TOOL.read_text(encoding="utf-8")) if DIAMOND_TOOL.exists() else {"replace": False, "values": []}

    pick_vals = set(pickaxe.get("values", []))
    iron_vals = set(iron_tool.get("values", []))
    stone_vals = set(stone_tool.get("values", []))
    diamond_vals = set(diamond_tool.get("values", []))

    ore_targets: dict[str, list] = {k: [] for k, *_ in ORES}

    java_planets = []

    for p_id, stone, en_name, ru_name, extras in PLANETS:
        java_planets.append((p_id, stone, extras))
        stone_img = load_stone(stone)
        for ore_id, color, en_ore, ru_ore, smelt, xp in ORES:
            block_id = f"{p_id}_{ore_id}_ore"
            full = f"galacticube:{block_id}"

            tex = add_specks(stone_img, color, hash(block_id) & 0xFFFF)
            tex.save(BLOCK_TEX / f"{block_id}.png")

            write_json(BLOCK_MODEL / f"{block_id}.json", {
                "parent": "minecraft:block/cube_all",
                "textures": {"all": f"galacticube:block/{block_id}"},
            })
            write_json(ITEM_MODEL / f"{block_id}.json", {
                "parent": f"galacticube:block/{block_id}",
            })
            write_json(BLOCKSTATE / f"{block_id}.json", {
                "variants": {"": {"model": f"galacticube:block/{block_id}"}},
            })
            write_json(LOOT / f"{block_id}.json", {
                "type": "minecraft:block",
                "pools": [{
                    "rolls": 1,
                    "bonus_rolls": 0.0,
                    "entries": [{"type": "minecraft:item", "name": full}],
                    "conditions": [{"condition": "minecraft:survives_explosion"}],
                }],
            })
            result = SMELT_OVERRIDE.get(block_id, smelt)
            write_json(RECIPES / f"{block_id}_smelting.json", {
                "type": "minecraft:smelting",
                "ingredient": {"item": full},
                "result": result,
                "experience": xp,
                "cookingtime": 200,
            })
            write_json(RECIPES / f"{block_id}_blasting.json", {
                "type": "minecraft:blasting",
                "ingredient": {"item": full},
                "result": result,
                "experience": xp,
                "cookingtime": 100,
            })

            en[f"block.galacticube.{block_id}"] = f"{en_name} {en_ore} Ore"
            ru[f"block.galacticube.{block_id}"] = ru_adj(ru_name, ru_ore)

            pick_vals.add(full)
            # iron → stone; titanium → iron; nickel & uranium → diamond
            if ore_id == "titanium":
                iron_vals.add(full)
            elif ore_id in ("nickel", "uranium"):
                diamond_vals.add(full)
            else:
                stone_vals.add(full)

            for target in [stone, *extras]:
                ore_targets[ore_id].append({
                    "target": {"predicate_type": "minecraft:block_match", "block": f"galacticube:{target}"},
                    "state": {"Name": full},
                })

    # Keep generic ores as fallback on vanilla stone
    for ore_id, block in (("nickel", "nickel_ore"), ("titanium", "titanium_ore"), ("uranium", "uranium_ore")):
        ore_targets[ore_id].extend([
            {"target": {"predicate_type": "minecraft:block_match", "block": "minecraft:stone"}, "state": {"Name": f"galacticube:{block}"}},
            {"target": {"predicate_type": "minecraft:block_match", "block": "minecraft:deepslate"}, "state": {"Name": f"galacticube:{block}"}},
        ])

    sizes = {"iron": 9, "nickel": 8, "titanium": 7, "uranium": 6}
    counts = {"iron": 10, "nickel": 7, "titanium": 6, "uranium": 4}
    y_max = {"iron": 80, "nickel": 72, "titanium": 64, "uranium": 48}

    for ore_id in ore_targets:
        cfg_name = f"planet_{ore_id}_ore"
        write_json(CFG / f"{cfg_name}.json", {
            "type": "minecraft:ore",
            "config": {
                "size": sizes[ore_id],
                "discard_chance_on_air_exposure": 0.0,
                "targets": ore_targets[ore_id],
            },
        })
        write_json(PLACED / f"{cfg_name}.json", {
            "feature": f"galacticube:{cfg_name}",
            "placement": [
                {"type": "minecraft:count", "count": counts[ore_id]},
                {"type": "minecraft:in_square"},
                {
                    "type": "minecraft:height_range",
                    "height": {
                        "type": "minecraft:uniform",
                        "min_inclusive": {"absolute": -16},
                        "max_inclusive": {"absolute": y_max[ore_id]},
                    },
                },
                {"type": "minecraft:biome"},
            ],
        })

    # Drop nickel/uranium from lower tiers if regenerating
    iron_vals = {v for v in iron_vals if "nickel_ore" not in v and "uranium_ore" not in v}
    stone_vals = {v for v in stone_vals if "nickel_ore" not in v and "uranium_ore" not in v}

    pickaxe["values"] = sorted(pick_vals)
    iron_tool["values"] = sorted(iron_vals)
    stone_tool["values"] = sorted(stone_vals)
    diamond_tool["values"] = sorted(diamond_vals)
    write_json(PICKAXE, pickaxe)
    write_json(IRON_TOOL, iron_tool)
    write_json(STONE_TOOL, stone_tool)
    write_json(DIAMOND_TOOL, diamond_tool)

    LANG_EN.write_text(json.dumps(en, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    LANG_RU.write_text(json.dumps(ru, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    print(f"Generated {len(PLANETS) * len(ORES)} planet ore variants")


if __name__ == "__main__":
    main()

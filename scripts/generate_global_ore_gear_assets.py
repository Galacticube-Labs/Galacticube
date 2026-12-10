#!/usr/bin/env python3
"""
Generate JSON assets for titanium/nickel/uranium gear:
  - item models: assets/galacticube/models/item/*.json
  - recipes: data/galacticube/recipes/*.json

Textures are generated separately by scripts/generate_global_ore_gear_textures.py
"""

from __future__ import annotations

import json
import os

ROOT_MODELS = "src/main/resources/assets/galacticube/models/item"
ROOT_RECIPES = "src/main/resources/data/galacticube/recipes"

MATERIALS = ["titanium", "nickel", "uranium"]

ARMOR = ["helmet", "chestplate", "leggings", "boots"]
TOOLS_HANDHELD = ["sword", "pickaxe", "axe", "shovel", "hoe", "spear"]


def write_json(path: str, data: dict) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
        f.write("\n")
    print("Wrote", path)


def model_generated(tex: str) -> dict:
    return {"parent": "minecraft:item/generated", "textures": {"layer0": tex}}


def model_handheld(tex: str) -> dict:
    return {"parent": "minecraft:item/handheld", "textures": {"layer0": tex}}


def shaped(pattern: list[str], key: dict, result_item: str) -> dict:
    return {
        "type": "minecraft:crafting_shaped",
        "pattern": pattern,
        "key": key,
        "result": {"item": result_item, "count": 1},
    }


def main() -> None:
    for mat in MATERIALS:
        ingot = f"galacticube:{mat}_ingot"
        stick = "minecraft:stick"

        # armor models + recipes
        for part in ARMOR:
            item_id = f"galacticube:{mat}_{part}"
            model_path = os.path.join(ROOT_MODELS, f"{mat}_{part}.json")
            write_json(model_path, model_generated(f"galacticube:item/{mat}_{part}"))

            if part == "helmet":
                pattern = ["III", "I I"]
            elif part == "chestplate":
                pattern = ["I I", "III", "III"]
            elif part == "leggings":
                pattern = ["III", "I I", "I I"]
            else:  # boots
                pattern = ["I I", "I I"]
            recipe_path = os.path.join(ROOT_RECIPES, f"{mat}_{part}.json")
            write_json(recipe_path, shaped(pattern, {"I": {"item": ingot}}, item_id))

        # tools
        for tool in TOOLS_HANDHELD:
            item_id = f"galacticube:{mat}_{tool}"
            model_path = os.path.join(ROOT_MODELS, f"{mat}_{tool}.json")
            write_json(model_path, model_handheld(f"galacticube:item/{mat}_{tool}"))

            if tool == "sword":
                pattern = ["I", "I", "S"]
                key = {"I": {"item": ingot}, "S": {"item": stick}}
            elif tool == "pickaxe":
                pattern = ["III", " S ", " S "]
                key = {"I": {"item": ingot}, "S": {"item": stick}}
            elif tool == "axe":
                pattern = ["II", "IS", " S"]
                key = {"I": {"item": ingot}, "S": {"item": stick}}
            elif tool == "shovel":
                pattern = ["I", "S", "S"]
                key = {"I": {"item": ingot}, "S": {"item": stick}}
            elif tool == "hoe":
                pattern = ["II", " S", " S"]
                key = {"I": {"item": ingot}, "S": {"item": stick}}
            else:  # spear
                pattern = [" I", " S", "S "]
                key = {"I": {"item": ingot}, "S": {"item": stick}}

            recipe_path = os.path.join(ROOT_RECIPES, f"{mat}_{tool}.json")
            write_json(recipe_path, shaped(pattern, key, item_id))


if __name__ == "__main__":
    main()


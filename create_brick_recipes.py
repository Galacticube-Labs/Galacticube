#!/usr/bin/env python3
"""Скрипт для создания рецептов крафта кирпичей"""

import os
import json

# Планеты и спутники с их камнями
planets_and_moons = [
    ("mars", "mars_stone"),
    ("venus", "venus_stone"),
    ("mercury", "mercury_stone"),
    ("io", "io_stone"),
    ("europa", "europa_stone"),
    ("titan", "titan_stone"),
    ("enceladus", "enceladus_stone"),
    ("miranda", "miranda_stone"),
    ("ariel", "ariel_stone"),
    ("triton", "triton_stone"),
    ("nereid", "nereid_stone"),
]

base_dir = "src/main/resources/data/galacticube/recipes"

for planet_moon, stone_block in planets_and_moons:
    recipe = {
        "type": "minecraft:crafting_shaped",
        "pattern": [
            "SS",
            "SS"
        ],
        "key": {
            "S": {
                "item": f"galacticube:{stone_block}"
            }
        },
        "result": {
            "item": f"galacticube:{planet_moon}_bricks",
            "count": 4
        }
    }
    
    recipe_path = f"{base_dir}/{planet_moon}_bricks.json"
    os.makedirs(os.path.dirname(recipe_path), exist_ok=True)
    with open(recipe_path, 'w', encoding='utf-8') as f:
        json.dump(recipe, f, indent=2, ensure_ascii=False)
    
    print(f"Created recipe for {planet_moon}_bricks")

print("\nAll brick recipes created!")


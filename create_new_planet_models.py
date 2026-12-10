#!/usr/bin/env python3
"""Создание моделей блоков для новых планет"""
import os
import json

new_planets = [
    "pluto", "ceres", "ganymede", "callisto", 
    "rhea", "oberon", "titania", "asteroid"
]

base_dir = "src/main/resources/assets/galacticube"

# Block model template
block_model = {
    "parent": "minecraft:block/cube_all",
    "textures": {
        "all": "galacticube:block/{name}"
    }
}

# Blockstate template
blockstate = {
    "variants": {
        "": {
            "model": "galacticube:block/{name}"
        }
    }
}

# Item model template
item_model = {
    "parent": "galacticube:block/{name}"
}

# Блоки для каждой планеты
blocks = {
    "pluto": ["pluto_stone", "pluto_ice", "nitrogen_ice"],
    "ceres": ["ceres_stone", "ceres_ice"],
    "ganymede": ["ganymede_stone", "ganymede_ice"],
    "callisto": ["callisto_stone", "callisto_ice"],
    "rhea": ["rhea_stone", "rhea_ice"],
    "oberon": ["oberon_stone", "oberon_ice"],
    "titania": ["titania_stone", "titania_ice"],
    "asteroid": ["asteroid_stone", "asteroid_dust"]
}

for planet, block_list in blocks.items():
    for block_name in block_list:
        # Block model
        block_model_path = f"{base_dir}/models/block/{block_name}.json"
        model_data = json.loads(json.dumps(block_model).replace("{name}", block_name))
        os.makedirs(os.path.dirname(block_model_path), exist_ok=True)
        with open(block_model_path, 'w', encoding='utf-8') as f:
            json.dump(model_data, f, indent=2, ensure_ascii=False)
        
        # Blockstate
        blockstate_path = f"{base_dir}/blockstates/{block_name}.json"
        blockstate_data = json.loads(json.dumps(blockstate).replace("{name}", block_name))
        os.makedirs(os.path.dirname(blockstate_path), exist_ok=True)
        with open(blockstate_path, 'w', encoding='utf-8') as f:
            json.dump(blockstate_data, f, indent=2, ensure_ascii=False)
        
        # Item model
        item_model_path = f"{base_dir}/models/item/{block_name}.json"
        item_model_data = json.loads(json.dumps(item_model).replace("{name}", block_name))
        os.makedirs(os.path.dirname(item_model_path), exist_ok=True)
        with open(item_model_path, 'w', encoding='utf-8') as f:
            json.dump(item_model_data, f, indent=2, ensure_ascii=False)
        
        print(f"Created models for {block_name}")

print("\nAll models created!")


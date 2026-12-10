#!/usr/bin/env python3
"""Скрипт для создания моделей кирпичей"""

import os
import json

planets_and_moons = [
    "mars", "venus", "mercury",
    "io", "europa", "titan", "enceladus",
    "miranda", "ariel", "triton", "nereid"
]

base_dir = "src/main/resources/assets/galacticube"

# Block model template (используем стандартную модель кирпичей)
block_model = {
    "parent": "minecraft:block/cube_all",
    "textures": {
        "all": "galacticube:block/{name}_bricks"
    }
}

# Blockstate template
blockstate = {
    "variants": {
        "": {
            "model": "galacticube:block/{name}_bricks"
        }
    }
}

# Item model template
item_model = {
    "parent": "galacticube:block/{name}_bricks"
}

for name in planets_and_moons:
    # Block model
    block_model_path = f"{base_dir}/models/block/{name}_bricks.json"
    model_data = json.loads(json.dumps(block_model).replace("{name}", name))
    os.makedirs(os.path.dirname(block_model_path), exist_ok=True)
    with open(block_model_path, 'w', encoding='utf-8') as f:
        json.dump(model_data, f, indent=2, ensure_ascii=False)
    
    # Blockstate
    blockstate_path = f"{base_dir}/blockstates/{name}_bricks.json"
    blockstate_data = json.loads(json.dumps(blockstate).replace("{name}", name))
    os.makedirs(os.path.dirname(blockstate_path), exist_ok=True)
    with open(blockstate_path, 'w', encoding='utf-8') as f:
        json.dump(blockstate_data, f, indent=2, ensure_ascii=False)
    
    # Item model
    item_model_path = f"{base_dir}/models/item/{name}_bricks.json"
    item_model_data = json.loads(json.dumps(item_model).replace("{name}", name))
    os.makedirs(os.path.dirname(item_model_path), exist_ok=True)
    with open(item_model_path, 'w', encoding='utf-8') as f:
        json.dump(item_model_data, f, indent=2, ensure_ascii=False)
    
    print(f"Created models for {name}_bricks")

print("\nAll brick models created!")


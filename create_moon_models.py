#!/usr/bin/env python3
"""Скрипт для создания моделей блоков и item models для спутников"""

import os
import json

moons = ["io", "europa", "titan", "enceladus", "miranda", "ariel", "triton", "nereid"]

base_dir = "src/main/resources/assets/galacticube"

# Block model template
block_model = {
    "parent": "minecraft:block/cube_all",
    "textures": {
        "all": "galacticube:block/{moon}_stone"
    }
}

# Blockstate template
blockstate = {
    "variants": {
        "": {
            "model": "galacticube:block/{moon}_stone"
        }
    }
}

# Item model template
item_model = {
    "parent": "galacticube:block/{moon}_stone"
}

for moon in moons:
    # Block models
    for block_type in ["stone", "dust"]:
        # Block model
        block_model_path = f"{base_dir}/models/block/{moon}_{block_type}.json"
        model_data = json.loads(json.dumps(block_model).replace("{moon}_stone", f"{moon}_{block_type}"))
        os.makedirs(os.path.dirname(block_model_path), exist_ok=True)
        with open(block_model_path, 'w', encoding='utf-8') as f:
            json.dump(model_data, f, indent=2, ensure_ascii=False)
        
        # Blockstate
        blockstate_path = f"{base_dir}/blockstates/{moon}_{block_type}.json"
        blockstate_data = json.loads(json.dumps(blockstate).replace("{moon}_stone", f"{moon}_{block_type}"))
        os.makedirs(os.path.dirname(blockstate_path), exist_ok=True)
        with open(blockstate_path, 'w', encoding='utf-8') as f:
            json.dump(blockstate_data, f, indent=2, ensure_ascii=False)
        
        # Item model
        item_model_path = f"{base_dir}/models/item/{moon}_{block_type}.json"
        item_model_data = json.loads(json.dumps(item_model).replace("{moon}_stone", f"{moon}_{block_type}"))
        os.makedirs(os.path.dirname(item_model_path), exist_ok=True)
        with open(item_model_path, 'w', encoding='utf-8') as f:
            json.dump(item_model_data, f, indent=2, ensure_ascii=False)
        
        print(f"Created models for {moon}_{block_type}")

print("\nAll moon block models created!")


#!/usr/bin/env python3
"""Скрипт для генерации JSON файлов для спутников"""

import os
import json

moons = [
    ("io", "Ио"),
    ("europa", "Европа"),
    ("titan", "Титан"),
    ("enceladus", "Энцелад"),
    ("miranda", "Миранда"),
    ("ariel", "Ариэль"),
    ("triton", "Тритон"),
    ("nereid", "Нереида")
]

base_dir = "src/main/resources/data/galacticube"

# Dimension types (как у Луны - черное небо, вакуум)
dimension_type_template = {
    "ultrawarm": False,
    "natural": False,
    "coordinate_scale": 1.0,
    "has_skylight": True,
    "has_ceiling": False,
    "ambient_light": 0.05,
    "fixed_time": 18000,
    "logical_height": 256,
    "infiniburn": "#minecraft:infiniburn_overworld",
    "effects": "minecraft:overworld",
    "min_y": 0,
    "height": 256,
    "piglin_safe": False,
    "bed_works": True,
    "respawn_anchor_works": False,
    "has_raids": False,
    "monster_spawn_light_level": {
        "type": "minecraft:uniform",
        "value": {
            "min_inclusive": 0,
            "max_inclusive": 7
        }
    },
    "monster_spawn_block_light_limit": 0
}

# Dimensions
dimension_template = {
    "type": "galacticube:{moon}",
    "generator": {
        "type": "minecraft:noise",
        "biome_source": {
            "type": "minecraft:fixed",
            "biome": "galacticube:{moon}"
        },
        "settings": "minecraft:overworld"
    }
}

# Biomes
biome_template = {
    "precipitation": "none",
    "temperature": 0.0,
    "downfall": 0.0,
    "effects": {
        "sky_color": 0,
        "fog_color": 0,
        "water_color": 4159204,
        "water_fog_color": 329011
    },
    "spawners": {
        "monster": [],
        "creature": [],
        "ambient": [],
        "axolotls": [],
        "underground_water_creature": [],
        "water_creature": [],
        "water_ambient": [],
        "misc": []
    },
    "spawn_costs": {},
    "carvers": {
        "air": []
    },
    "features": [],
    "has_precipitation": False
}

# Configured features
configured_feature_template = {
    "type": "galacticube:{moon}_surface_replace",
    "config": {}
}

# Placed features
placed_feature_template = {
    "feature": "galacticube:{moon}_surface_replace",
    "placement": [
        {
            "type": "minecraft:count",
            "count": 1
        },
        {
            "type": "minecraft:in_square"
        },
        {
            "type": "minecraft:height_range",
            "height": {
                "type": "minecraft:uniform",
                "min_inclusive": {
                    "absolute": 0
                },
                "max_inclusive": {
                    "absolute": 256
                }
            }
        },
        {
            "type": "minecraft:biome"
        }
    ]
}

for moon_id, moon_name in moons:
    # Dimension type
    dim_type_path = f"{base_dir}/dimension_type/{moon_id}.json"
    with open(dim_type_path, 'w', encoding='utf-8') as f:
        json.dump(dimension_type_template, f, indent=2, ensure_ascii=False)
    
    # Dimension
    dim_path = f"{base_dir}/dimension/{moon_id}.json"
    dim_data = json.loads(json.dumps(dimension_template).replace("{moon}", moon_id))
    with open(dim_path, 'w', encoding='utf-8') as f:
        json.dump(dim_data, f, indent=2, ensure_ascii=False)
    
    # Biome
    biome_path = f"{base_dir}/worldgen/biome/{moon_id}.json"
    with open(biome_path, 'w', encoding='utf-8') as f:
        json.dump(biome_template, f, indent=2, ensure_ascii=False)
    
    # Configured feature
    cfg_feat_path = f"{base_dir}/worldgen/configured_feature/{moon_id}_surface_replace.json"
    cfg_feat_data = json.loads(json.dumps(configured_feature_template).replace("{moon}", moon_id))
    with open(cfg_feat_path, 'w', encoding='utf-8') as f:
        json.dump(cfg_feat_data, f, indent=2, ensure_ascii=False)
    
    # Placed feature
    placed_feat_path = f"{base_dir}/worldgen/placed_feature/{moon_id}_surface.json"
    placed_feat_data = json.loads(json.dumps(placed_feature_template).replace("{moon}", moon_id))
    with open(placed_feat_path, 'w', encoding='utf-8') as f:
        json.dump(placed_feat_data, f, indent=2, ensure_ascii=False)
    
    print(f"Created files for {moon_name} ({moon_id})")

print("\nAll moon dimension files created!")


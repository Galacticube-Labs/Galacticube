#!/usr/bin/env python3
"""Generate Barnard's Star datapack + block models/loot/tags + lang stubs."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "src/main/resources/data/galacticube"
ASSETS = ROOT / "src/main/resources/assets/galacticube"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/blocks"

PLANETS = ("barnard_b", "barnard_c", "barnard_d")
SURFACE_BLOCKS = {
	"barnard_b": ["barnard_b_stone", "barnard_b_dust"],
	"barnard_c": ["barnard_c_stone", "barnard_c_dust"],
	"barnard_d": ["barnard_d_stone", "barnard_d_dust", "barnard_d_ice"],
}

DIM_TYPE = {
	"ultrawarm": False,
	"natural": False,
	"coordinate_scale": 1.0,
	"has_skylight": True,
	"has_ceiling": False,
	"ambient_light": 0.1,
	"logical_height": 384,
	"infiniburn": "#minecraft:infiniburn_overworld",
	"effects": "galacticube:vacuum",
	"min_y": -64,
	"height": 384,
	"piglin_safe": False,
	"bed_works": True,
	"respawn_anchor_works": False,
	"has_raids": False,
	"monster_spawn_light_level": {
		"type": "minecraft:uniform",
		"value": {"min_inclusive": 0, "max_inclusive": 7},
	},
	"monster_spawn_block_light_limit": 0,
}

BIOME_FX = {
	"barnard_b": {"sky_color": 4853784, "fog_color": 2755088, "temperature": 1.2},
	"barnard_c": {"sky_color": 4208956, "fog_color": 2367776, "temperature": 0.4},
	"barnard_d": {"sky_color": 3289650, "fog_color": 1973790, "temperature": 0.0},
}


def write(path: Path, obj) -> None:
	path.parent.mkdir(parents=True, exist_ok=True)
	path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
	print("wrote", path.relative_to(ROOT))


def simple_block_assets(block_id: str) -> None:
	write(ASSETS / "blockstates" / f"{block_id}.json", {
		"variants": {"": {"model": f"galacticube:block/{block_id}"}}
	})
	write(ASSETS / "models" / "block" / f"{block_id}.json", {
		"parent": "minecraft:block/cube_all",
		"textures": {"all": f"galacticube:block/{block_id}"},
	})
	write(ASSETS / "models" / "item" / f"{block_id}.json", {
		"parent": f"galacticube:block/{block_id}"
	})
	write(DATA / "loot_tables" / "blocks" / f"{block_id}.json", {
		"type": "minecraft:block",
		"pools": [{
			"rolls": 1,
			"entries": [{"type": "minecraft:item", "name": f"galacticube:{block_id}"}],
			"conditions": [{"condition": "minecraft:survives_explosion"}],
		}],
	})


def biome(pid: str) -> dict:
	fx = BIOME_FX[pid]
	return {
		"precipitation": "none",
		"temperature": fx["temperature"],
		"downfall": 0.0,
		"effects": {
			"sky_color": fx["sky_color"],
			"fog_color": fx["fog_color"],
			"water_color": 4159204,
			"water_fog_color": 329011,
		},
		"spawners": {
			"monster": [], "creature": [], "ambient": [], "axolotls": [],
			"underground_water_creature": [], "water_creature": [],
			"water_ambient": [], "misc": [],
		},
		"spawn_costs": {},
		"carvers": {"air": []},
		"features": [],
		"has_precipitation": False,
	}


def append_tag(path: Path, values: list[str]) -> None:
	data = json.loads(path.read_text(encoding="utf-8"))
	existing = set(data.get("values", []))
	changed = False
	for v in values:
		if v not in existing:
			data["values"].append(v)
			changed = True
	if changed:
		write(path, data)


def patch_lang() -> None:
	en_path = ASSETS / "lang" / "en_us.json"
	ru_path = ASSETS / "lang" / "ru_ru.json"
	en = json.loads(en_path.read_text(encoding="utf-8"))
	ru = json.loads(ru_path.read_text(encoding="utf-8"))

	entries_en = {
		"gui.galacticube.system.barnard": "Barnard's Star",
		"gui.galacticube.system.barnard_short": "Barnard",
		"gui.galacticube.system.barnard_header": "☉ Barnard's Star",
		"gui.galacticube.system.barnard_system": "Barnard's Star System",
		"gui.galacticube.destination.barnard_b": "Barnard's Star b",
		"gui.galacticube.destination.barnard_c": "Barnard's Star c",
		"gui.galacticube.destination.barnard_d": "Barnard's Star d",
		"block.galacticube.barnard_b_stone": "Barnard's Star b Stone",
		"block.galacticube.barnard_b_dust": "Barnard's Star b Dust",
		"block.galacticube.barnard_c_stone": "Barnard's Star c Stone",
		"block.galacticube.barnard_c_dust": "Barnard's Star c Dust",
		"block.galacticube.barnard_d_stone": "Barnard's Star d Stone",
		"block.galacticube.barnard_d_dust": "Barnard's Star d Dust",
		"block.galacticube.barnard_d_ice": "Barnard's Star d Ice",
		"advancements.galacticube.exploration.visit_barnard_b.title": "Six Light-Years",
		"advancements.galacticube.exploration.visit_barnard_b.description": "Land on Barnard's Star b under a quiet red dwarf.",
		"advancements.galacticube.exploration.visit_barnard_c.title": "Barnard's Middle World",
		"advancements.galacticube.exploration.visit_barnard_c.description": "Walk the cooler rocky belt of Barnard's Star c.",
		"advancements.galacticube.exploration.visit_barnard_d.title": "Outer Barnard",
		"advancements.galacticube.exploration.visit_barnard_d.description": "Reach the cold ice-rock of Barnard's Star d.",
		"advancements.galacticube.exploration.barnard.title": "Barnard's Star",
		"advancements.galacticube.exploration.barnard.description": "Visit every Barnard's Star world",
	}
	entries_ru = {
		"gui.galacticube.system.barnard": "Звезда Барнарда",
		"gui.galacticube.system.barnard_short": "Барнард",
		"gui.galacticube.system.barnard_header": "☉ Звезда Барнарда",
		"gui.galacticube.system.barnard_system": "Система звезды Барнарда",
		"gui.galacticube.destination.barnard_b": "Барнард b",
		"gui.galacticube.destination.barnard_c": "Барнард c",
		"gui.galacticube.destination.barnard_d": "Барнард d",
		"block.galacticube.barnard_b_stone": "Камень Барнарда b",
		"block.galacticube.barnard_b_dust": "Пыль Барнарда b",
		"block.galacticube.barnard_c_stone": "Камень Барнарда c",
		"block.galacticube.barnard_c_dust": "Пыль Барнарда c",
		"block.galacticube.barnard_d_stone": "Камень Барнарда d",
		"block.galacticube.barnard_d_dust": "Пыль Барнарда d",
		"block.galacticube.barnard_d_ice": "Лёд Барнарда d",
		"advancements.galacticube.exploration.visit_barnard_b.title": "Шесть световых лет",
		"advancements.galacticube.exploration.visit_barnard_b.description": "Высадитесь на Барнард b под тихим красным карликом.",
		"advancements.galacticube.exploration.visit_barnard_c.title": "Средний мир Барнарда",
		"advancements.galacticube.exploration.visit_barnard_c.description": "Пройдите более холодный скальный пояс Барнарда c.",
		"advancements.galacticube.exploration.visit_barnard_d.title": "Внешний Барнард",
		"advancements.galacticube.exploration.visit_barnard_d.description": "Доберитесь до холодного ледяного камня Барнарда d.",
		"advancements.galacticube.exploration.barnard.title": "Звезда Барнарда",
		"advancements.galacticube.exploration.barnard.description": "Посетите все миры звезды Барнарда",
	}
	en.update(entries_en)
	ru.update(entries_ru)
	write(en_path, en)
	write(ru_path, ru)


def visit_advancement(pid: str, parent: str, xp: int = 30) -> dict:
	return {
		"display": {
			"icon": {"item": f"galacticube:{pid}_stone"},
			"title": {"translate": f"advancements.galacticube.exploration.visit_{pid}.title"},
			"description": {"translate": f"advancements.galacticube.exploration.visit_{pid}.description"},
			"frame": "task",
			"show_toast": True,
			"announce_to_chat": True,
			"hidden": False,
		},
		"criteria": {
			"entered": {
				"trigger": "minecraft:changed_dimension",
				"conditions": {"to": f"galacticube:{pid}"},
			}
		},
		"requirements": [["entered"]],
		"rewards": {"experience": xp},
		"parent": parent,
	}


def patch_all_worlds() -> None:
	path = DATA / "advancements" / "exploration" / "all_worlds.json"
	data = json.loads(path.read_text(encoding="utf-8"))
	for pid in PLANETS:
		key = f"galacticube_{pid}"
		data["criteria"][key] = {
			"trigger": "minecraft:changed_dimension",
			"conditions": {"to": f"galacticube:{pid}"},
		}
		req = [key]
		if req not in data["requirements"]:
			data["requirements"].append(req)
	write(path, data)


def main() -> None:
	pickaxe = []
	shovel = []
	for pid in PLANETS:
		write(DATA / "dimension_type" / f"{pid}.json", DIM_TYPE)
		write(DATA / "dimension" / f"{pid}.json", {
			"type": f"galacticube:{pid}",
			"generator": {
				"type": "minecraft:noise",
				"biome_source": {"type": "minecraft:fixed", "biome": f"galacticube:{pid}"},
				"settings": "galacticube:rocky_planet",
			},
		})
		write(DATA / "worldgen" / "biome" / f"{pid}.json", biome(pid))
		write(DATA / "worldgen" / "configured_feature" / f"{pid}_surface_replace.json", {
			"type": f"galacticube:{pid}_surface_replace",
			"config": {},
		})
		write(DATA / "worldgen" / "placed_feature" / f"{pid}_surface.json", {
			"feature": f"galacticube:{pid}_surface_replace",
			"placement": [
				{"type": "minecraft:count", "count": 1},
				{"type": "minecraft:in_square"},
				{"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
				{"type": "minecraft:biome"},
			],
		})
		for block in SURFACE_BLOCKS[pid]:
			simple_block_assets(block)
			if block.endswith("_dust"):
				shovel.append(f"galacticube:{block}")
			else:
				pickaxe.append(f"galacticube:{block}")

	write(DATA / "advancements" / "exploration" / "visit_barnard_b.json",
		  visit_advancement("barnard_b", "galacticube:exploration/visit_toi_1452b"))
	write(DATA / "advancements" / "exploration" / "visit_barnard_c.json",
		  visit_advancement("barnard_c", "galacticube:exploration/visit_barnard_b"))
	write(DATA / "advancements" / "exploration" / "visit_barnard_d.json",
		  visit_advancement("barnard_d", "galacticube:exploration/visit_barnard_c"))
	write(DATA / "advancements" / "exploration" / "barnard.json", {
		"display": {
			"icon": {"item": "galacticube:barnard_c_stone"},
			"title": {"translate": "advancements.galacticube.exploration.barnard.title"},
			"description": {"translate": "advancements.galacticube.exploration.barnard.description"},
			"frame": "goal",
			"show_toast": True,
			"announce_to_chat": True,
			"hidden": False,
		},
		"criteria": {
			"b": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "galacticube:barnard_b"}},
			"c": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "galacticube:barnard_c"}},
			"d": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "galacticube:barnard_d"}},
		},
		"requirements": [["b"], ["c"], ["d"]],
		"rewards": {"experience": 100},
		"parent": "galacticube:exploration/visit_barnard_d",
	})

	patch_all_worlds()
	patch_lang()
	append_tag(MC_TAGS / "mineable" / "pickaxe.json", pickaxe)
	append_tag(MC_TAGS / "mineable" / "shovel.json", shovel)
	print("Barnard datapack/assets done.")


if __name__ == "__main__":
	main()

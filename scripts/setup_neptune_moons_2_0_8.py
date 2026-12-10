#!/usr/bin/env python3
"""Assets + datapack for Galacticube 2.0.8 Neptunian moons (Mars-recolor textures)."""
from __future__ import annotations

import json
from pathlib import Path

from recolor_mars_block_textures import MARS_DUST, MARS_STONE, GUI, BLOCK, recolor

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/galacticube"
DATA = ROOT / "src/main/resources/data/galacticube"


def write(path: Path, obj):
	path.parent.mkdir(parents=True, exist_ok=True)
	if isinstance(obj, str):
		path.write_text(obj, encoding="utf-8")
	else:
		path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
	print("wrote", path.relative_to(ROOT))


def cube_block(name: str):
	write(ASSETS / f"blockstates/{name}.json", {"variants": {"": {"model": f"galacticube:block/{name}"}}})
	write(ASSETS / f"models/block/{name}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"galacticube:block/{name}"}})
	write(ASSETS / f"models/item/{name}.json", {"parent": f"galacticube:block/{name}"})
	write(DATA / f"loot_tables/blocks/{name}.json", {
		"type": "minecraft:block",
		"pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"galacticube:{name}"}],
				   "conditions": [{"condition": "minecraft:survives_explosion"}]}]
	})


def simple_item(name: str):
	write(ASSETS / f"models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"galacticube:item/{name}"}})


def chest(name: str, entries: list):
	write(DATA / f"loot_tables/chests/{name}.json", {
		"type": "minecraft:chest",
		"pools": [{"rolls": {"type": "minecraft:uniform", "min": 2, "max": 4}, "entries": entries}]
	})


def structure_pack(sid: str, biome: str, spacing: int, sep: int, salt: int):
	write(DATA / f"worldgen/structure/{sid}.json", {
		"type": f"galacticube:{sid}",
		"biomes": f"galacticube:{biome}",
		"step": "surface_structures",
		"terrain_adaptation": "beard_thin",
		"spawn_overrides": {}
	})
	write(DATA / f"worldgen/structure_set/{sid}.json", {
		"structures": [{"structure": f"galacticube:{sid}", "weight": 1}],
		"placement": {"type": "minecraft:random_spread", "spacing": spacing, "separation": sep, "salt": salt}
	})


def item_entry(name: str, weight: int, count=None):
	e = {"type": "minecraft:item", "name": f"galacticube:{name}", "weight": weight}
	if count:
		e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": count[0], "max": count[1]}}]
	return e


def main():
	# --- textures (Mars recolor) ---
	jobs = [
		(MARS_STONE, BLOCK / "triton_stone.png", [(120, 140, 160), (150, 170, 190), (180, 198, 214), (205, 220, 232)]),
		(MARS_DUST, BLOCK / "triton_dust.png", [(160, 175, 190), (185, 200, 214), (210, 222, 232)]),
		(MARS_STONE, BLOCK / "triton_ice.png", [(190, 210, 230), (210, 225, 240), (225, 235, 245), (235, 242, 250)]),
		(MARS_DUST, BLOCK / "triton_frost.png", [(210, 220, 230), (225, 232, 240), (240, 245, 250)]),
		(MARS_STONE, BLOCK / "triton_dark_deposit.png", [(48, 52, 70), (68, 72, 92), (88, 94, 116), (108, 114, 138)]),
		(MARS_DUST, BLOCK / "triton_geyser.png", [(140, 180, 210), (170, 205, 230), (200, 225, 245)]),
		(MARS_STONE, BLOCK / "nereid_stone.png", [(62, 58, 52), (82, 76, 68), (102, 94, 84), (122, 112, 100)]),
		(MARS_DUST, BLOCK / "nereid_dust.png", [(88, 80, 70), (108, 98, 86), (128, 116, 102)]),
	]
	for src, dst, pal in jobs:
		recolor(src, dst, pal)

	# item icons from dust/stone recolors
	item_jobs = [
		(MARS_DUST, ASSETS / "textures/item/triton_frost_sample.png", [(180, 200, 220), (205, 220, 235), (230, 240, 248)]),
		(MARS_STONE, ASSETS / "textures/item/triton_ice_shard.png", [(170, 195, 220), (195, 215, 235), (215, 230, 245), (230, 240, 250)]),
		(MARS_STONE, ASSETS / "textures/item/nereid_rock_sample.png", [(70, 64, 56), (92, 84, 72), (114, 104, 90), (136, 124, 108)]),
		(MARS_STONE, ASSETS / "textures/item/nereid_ancient_fragment.png", [(90, 78, 60), (120, 100, 72), (150, 128, 90), (175, 150, 110)]),
		(MARS_DUST, ASSETS / "textures/item/triton_probe_log.png", [(40, 70, 110), (70, 100, 140), (110, 140, 175)]),
		(MARS_DUST, ASSETS / "textures/item/nereid_research_log.png", [(70, 60, 45), (100, 85, 60), (135, 115, 80)]),
	]
	for src, dst, pal in item_jobs:
		recolor(src, dst, pal)

	gui_jobs = [
		(GUI / "moon_triton.png", [(150, 175, 200), (180, 200, 220), (210, 225, 238)]),
		(GUI / "moon_nereid.png", [(78, 70, 60), (105, 94, 80), (132, 118, 100)]),
	]
	for dst, pal in gui_jobs:
		recolor(MARS_DUST, dst, pal)

	for b in ["triton_ice", "triton_frost", "triton_dark_deposit", "triton_geyser", "triton_stone", "triton_dust", "nereid_stone", "nereid_dust"]:
		cube_block(b)

	for i in ["triton_frost_sample", "triton_ice_shard", "nereid_rock_sample", "nereid_ancient_fragment", "triton_probe_log", "nereid_research_log"]:
		simple_item(i)
		write(DATA / f"loot_tables/blocks/{i}.json" if False else ASSETS / f".keep_{i}", "")  # no-op cleanup below

	# clean accidental keep files
	for p in ASSETS.glob(".keep_*"):
		p.unlink()

	# ice shard drop from triton_ice already self-drop; frost_sample from geyser chest/feature

	chest("triton_research_station", [
		item_entry("triton_probe_log", 12),
		item_entry("triton_frost_sample", 10, (1, 4)),
		item_entry("triton_ice_shard", 8, (2, 6)),
		item_entry("battery", 4),
		item_entry("oxygen_tank", 3),
	])
	chest("triton_cryovolcanic_site", [
		item_entry("triton_frost_sample", 14, (1, 5)),
		item_entry("triton_ice_shard", 10, (2, 8)),
		item_entry("triton_probe_log", 6),
		item_entry("nitrogen_ice", 5, (1, 4)),
	])
	chest("triton_abandoned_probe", [
		item_entry("triton_probe_log", 16),
		item_entry("triton_frost_sample", 8, (1, 3)),
		item_entry("battery", 5),
		item_entry("ancient_alloy", 2),
	])
	chest("triton_geological_archive", [
		item_entry("triton_ice_shard", 12, (3, 8)),
		item_entry("triton_frost_sample", 10, (2, 5)),
		item_entry("triton_probe_log", 8),
		item_entry("nitrogen_ice", 6, (2, 6)),
	])
	chest("nereid_survey_station", [
		item_entry("nereid_research_log", 12),
		item_entry("nereid_rock_sample", 10, (1, 4)),
		item_entry("battery", 4),
		item_entry("oxygen_tank", 3),
	])
	chest("nereid_impact_site", [
		item_entry("nereid_rock_sample", 12, (2, 6)),
		item_entry("nereid_ancient_fragment", 8, (1, 2)),
		item_entry("nereid_research_log", 6),
		item_entry("titanium_ingot", 3),
	])
	chest("nereid_research_probe", [
		item_entry("nereid_research_log", 16),
		item_entry("nereid_rock_sample", 8, (1, 3)),
		item_entry("battery", 5),
	])
	chest("nereid_geological_archive", [
		item_entry("nereid_ancient_fragment", 12, (1, 3)),
		item_entry("nereid_rock_sample", 10, (2, 6)),
		item_entry("nereid_research_log", 8),
		item_entry("uranium_ingot", 2),
	])

	# structures: denser on Triton, rarer on Nereid
	structure_pack("triton_research_station", "triton", 48, 20, 710001)
	structure_pack("triton_cryovolcanic_site", "triton", 40, 16, 710002)
	structure_pack("triton_abandoned_probe", "triton", 52, 22, 710003)
	structure_pack("triton_geological_archive", "triton", 64, 28, 710004)
	structure_pack("nereid_survey_station", "nereid", 72, 32, 720001)
	structure_pack("nereid_impact_site", "nereid", 80, 36, 720002)
	structure_pack("nereid_research_probe", "nereid", 88, 40, 720003)
	structure_pack("nereid_geological_archive", "nereid", 96, 44, 720004)

	# features datapack
	write(DATA / "worldgen/configured_feature/triton_geyser.json", {"type": "galacticube:triton_geyser", "config": {}})
	write(DATA / "worldgen/placed_feature/triton_geyser.json", {
		"feature": "galacticube:triton_geyser",
		"placement": [
			{"type": "minecraft:count", "count": 2},
			{"type": "minecraft:in_square"},
			{"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
			{"type": "minecraft:biome"}
		]
	})
	write(DATA / "worldgen/configured_feature/triton_surface_replace.json", {"type": "galacticube:triton_surface_replace", "config": {}})
	write(DATA / "worldgen/configured_feature/nereid_surface_replace.json", {"type": "galacticube:nereid_surface_replace", "config": {}})
	# keep existing placed_feature names triton_surface / nereid_surface

	# advancements
	def visit_adv(path, icon, title_key, parent, dim):
		write(DATA / f"advancements/{path}.json", {
			"display": {
				"icon": {"item": icon},
				"title": {"translate": f"advancements.galacticube.{title_key}.title"},
				"description": {"translate": f"advancements.galacticube.{title_key}.description"},
				"frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False
			},
			"criteria": {"entered": {"trigger": "minecraft:changed_dimension", "conditions": {"to": dim}}},
			"requirements": [["entered"]],
			"parent": parent,
			"rewards": {"experience": 30}
		})

	def item_adv(path, icon, title_key, parent, item, frame="goal", xp=25):
		write(DATA / f"advancements/{path}.json", {
			"display": {
				"icon": {"item": icon},
				"title": {"translate": f"advancements.galacticube.{title_key}.title"},
				"description": {"translate": f"advancements.galacticube.{title_key}.description"},
				"frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False
			},
			"criteria": {"has": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [item]}]}}},
			"requirements": [["has"]],
			"parent": parent,
			"rewards": {"experience": xp}
		})

	# overwrite visit titles via lang; keep JSON structure
	write(DATA / "advancements/exploration/visit_triton.json", {
		"display": {"icon": {"item": "galacticube:triton_ice"}, "title": {"translate": "advancements.galacticube.exploration.visit_triton.title"},
					"description": {"translate": "advancements.galacticube.exploration.visit_triton.description"},
					"frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
		"criteria": {"entered": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "galacticube:triton"}}},
		"requirements": [["entered"]], "parent": "galacticube:exploration/uranian_moons", "rewards": {"experience": 30}
	})
	write(DATA / "advancements/exploration/visit_nereid.json", {
		"display": {"icon": {"item": "galacticube:nereid_stone"}, "title": {"translate": "advancements.galacticube.exploration.visit_nereid.title"},
					"description": {"translate": "advancements.galacticube.exploration.visit_nereid.description"},
					"frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
		"criteria": {"entered": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "galacticube:nereid"}}},
		"requirements": [["entered"]], "parent": "galacticube:exploration/visit_triton", "rewards": {"experience": 30}
	})
	write(DATA / "advancements/exploration/neptunian.json", {
		"display": {"icon": {"item": "galacticube:triton_frost"}, "title": {"translate": "advancements.galacticube.exploration.neptunian.title"},
					"description": {"translate": "advancements.galacticube.exploration.neptunian.description"},
					"frame": "goal", "show_toast": True, "announce_to_chat": True, "hidden": False},
		"criteria": {
			"galacticube_triton": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "galacticube:triton"}},
			"galacticube_nereid": {"trigger": "minecraft:changed_dimension", "conditions": {"to": "galacticube:nereid"}}
		},
		"requirements": [["galacticube_triton"], ["galacticube_nereid"]],
		"parent": "galacticube:exploration/visit_nereid", "rewards": {"experience": 100}
	})
	item_adv("exploration/triton_geysers", "galacticube:triton_frost_sample", "exploration.triton_geysers",
			 "galacticube:exploration/visit_triton", "galacticube:triton_frost_sample")
	item_adv("resources/triton_archive", "galacticube:triton_ice_shard", "resources.triton_archive",
			 "galacticube:exploration/triton_geysers", "galacticube:triton_probe_log")
	item_adv("resources/nereid_probe", "galacticube:nereid_research_log", "resources.nereid_probe",
			 "galacticube:exploration/visit_nereid", "galacticube:nereid_research_log")

	print("Done Neptune moons asset pack.")


if __name__ == "__main__":
	main()

#!/usr/bin/env python3
"""Enrich Alpha Centauri worlds: denser veins, denser outposts, ruin sites + loot."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "src/main/resources/data/galacticube"
LANG_EN = ROOT / "src/main/resources/assets/galacticube/lang/en_us.json"
LANG_RU = ROOT / "src/main/resources/assets/galacticube/lang/ru_ru.json"

VARIANTS = ("a_b", "a_c", "a_d", "b_b", "b_c")
VEINS = {
	"a_b": "alpha_centauri_a_b_verdant_vein",
	"a_c": "alpha_centauri_a_c_solar_vein",
	"a_d": "alpha_centauri_a_d_frost_vein",
	"b_b": "alpha_centauri_b_b_oxide_vein",
	"b_c": "alpha_centauri_b_c_scorched_vein",
}
ITEMS = {
	"a_b": "centauri_verdant_crystal",
	"a_c": "centauri_solar_glass",
	"a_d": "centauri_frost_alloy_sample",
	"b_b": "toliman_oxide",
	"b_c": "toliman_scorched_ore",
}
RUIN_LOOT_EXTRA = {
	"a_b": [("minecraft:emerald", 4, 1, 3), ("minecraft:wheat_seeds", 6, 2, 6)],
	"a_c": [("minecraft:gold_nugget", 8, 4, 12), ("galacticube:solar_crystal", 3, 1, 2)],
	"a_d": [("minecraft:blue_ice", 6, 2, 6), ("minecraft:iron_nugget", 8, 4, 12)],
	"b_b": [("minecraft:copper_ingot", 8, 3, 8), ("minecraft:redstone", 6, 4, 10)],
	"b_c": [("minecraft:coal", 10, 4, 12), ("minecraft:blaze_powder", 4, 1, 3)],
}


def write(path: Path, obj) -> None:
	path.parent.mkdir(parents=True, exist_ok=True)
	path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
	print("wrote", path.relative_to(ROOT))


def denser_vein(vid: str) -> None:
	cfg = DATA / f"worldgen/configured_feature/{vid}.json"
	pl = DATA / f"worldgen/placed_feature/{vid}.json"
	cfg_data = json.loads(cfg.read_text(encoding="utf-8"))
	cfg_data["config"]["size"] = 10
	write(cfg, cfg_data)
	write(pl, {
		"feature": f"galacticube:{vid}",
		"placement": [
			{"type": "minecraft:count", "count": 12},
			{"type": "minecraft:in_square"},
			{
				"type": "minecraft:height_range",
				"height": {
					"type": "minecraft:uniform",
					"min_inclusive": {"absolute": -40},
					"max_inclusive": {"absolute": 96},
				},
			},
			{"type": "minecraft:biome"},
		],
	})


def denser_outpost(v: str, salt: int) -> None:
	write(DATA / f"worldgen/structure_set/centauri_outpost_{v}.json", {
		"structures": [{"structure": f"galacticube:centauri_outpost_{v}", "weight": 1}],
		"placement": {
			"type": "minecraft:random_spread",
			"spacing": 24,
			"separation": 9,
			"salt": salt,
		},
	})


def ruin_site(v: str, salt: int) -> None:
	sid = f"centauri_ruin_{v}"
	biome = f"galacticube:alpha_centauri_{v}"
	write(DATA / f"worldgen/structure/{sid}.json", {
		"type": "galacticube:site",
		"site": sid,
		"biomes": biome,
		"step": "surface_structures",
		"terrain_adaptation": "beard_thin",
		"spawn_overrides": {},
	})
	write(DATA / f"worldgen/structure_set/{sid}.json", {
		"structures": [{"structure": f"galacticube:{sid}", "weight": 1}],
		"placement": {
			"type": "minecraft:random_spread",
			"spacing": 20,
			"separation": 8,
			"salt": salt,
		},
	})
	entries = [
		{"type": "minecraft:item", "name": f"galacticube:{ITEMS[v]}", "weight": 16,
		 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 5}}]},
		{"type": "minecraft:item", "name": "galacticube:battery", "weight": 6},
		{"type": "minecraft:item", "name": "galacticube:oxygen_tank", "weight": 5},
		{"type": "minecraft:item", "name": "minecraft:iron_ingot", "weight": 8,
		 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 7}}]},
	]
	for item, w, lo, hi in RUIN_LOOT_EXTRA[v]:
		entries.append({
			"type": "minecraft:item", "name": item, "weight": w,
			"functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}],
		})
	write(DATA / f"loot_tables/chests/{sid}.json", {
		"type": "minecraft:chest",
		"pools": [{"rolls": {"type": "minecraft:uniform", "min": 3, "max": 6}, "entries": entries}],
	})


def patch_lang() -> None:
	en = {
		"gui.galacticube.structure.centauri_ruin_a_b": "Verdant Dig Site",
		"gui.galacticube.structure.centauri_ruin_a_c": "Solar Survey Camp",
		"gui.galacticube.structure.centauri_ruin_a_d": "Frost Dig Site",
		"gui.galacticube.structure.centauri_ruin_b_b": "Oxide Dig Site",
		"gui.galacticube.structure.centauri_ruin_b_c": "Scorched Dig Site",
	}
	ru = {
		"gui.galacticube.structure.centauri_ruin_a_b": "Зелёный карьер",
		"gui.galacticube.structure.centauri_ruin_a_c": "Солнечный лагерь съёмки",
		"gui.galacticube.structure.centauri_ruin_a_d": "Морозный карьер",
		"gui.galacticube.structure.centauri_ruin_b_b": "Оксидный карьер",
		"gui.galacticube.structure.centauri_ruin_b_c": "Обожжённый карьер",
	}
	for path, updates in ((LANG_EN, en), (LANG_RU, ru)):
		data = json.loads(path.read_text(encoding="utf-8"))
		data.update(updates)
		path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
		print("patched", path.name)


def main() -> None:
	for i, v in enumerate(VARIANTS):
		denser_vein(VEINS[v])
		denser_outpost(v, 2100401 + i)
		ruin_site(v, 2100501 + i)
	patch_lang()
	print("done")


if __name__ == "__main__":
	main()

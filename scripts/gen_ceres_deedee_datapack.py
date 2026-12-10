#!/usr/bin/env python3
"""Structure sets, loot, advancements for Ceres/DeeDee 2.0.9."""

from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/data/galacticube"


def write(path: Path, text: str) -> None:
	path.parent.mkdir(parents=True, exist_ok=True)
	path.write_text(text, encoding="utf-8")
	print("wrote", path)


def chest(name: str, items: list[tuple]) -> None:
	entries = []
	for item, weight, amin, amax in items:
		if amin == amax == 1:
			entries.append(
				'        {\n'
				f'          "type": "minecraft:item",\n'
				f'          "name": "{item}",\n'
				f'          "weight": {weight}\n'
				"        }"
			)
		else:
			entries.append(
				"        {\n"
				'          "type": "minecraft:item",\n'
				f'          "name": "{item}",\n'
				f'          "weight": {weight},\n'
				'          "functions": [\n'
				"            {\n"
				'              "function": "minecraft:set_count",\n'
				'              "count": {\n'
				'                "type": "minecraft:uniform",\n'
				f'                "min": {amin},\n'
				f'                "max": {amax}\n'
				"              }\n"
				"            }\n"
				"          ]\n"
				"        }"
			)
	text = (
		"{\n"
		'  "type": "minecraft:chest",\n'
		'  "pools": [\n'
		"    {\n"
		'      "rolls": {\n'
		'        "type": "minecraft:uniform",\n'
		'        "min": 3,\n'
		'        "max": 5\n'
		"      },\n"
		'      "entries": [\n'
		+ ",\n".join(entries)
		+ "\n      ]\n"
		"    }\n"
		"  ]\n"
		"}\n"
	)
	write(ROOT / "loot_tables" / "chests" / name, text)


def main() -> None:
	structs = {
		"ceres_geological_station": ("galacticube:ceres", "surface_structures", 42, 18, 820901),
		"ceres_occator_outpost": ("galacticube:ceres", "surface_structures", 36, 14, 820902),
		"deedee_expedition_camp": ("galacticube:deedee", "surface_structures", 40, 16, 920901),
		"deedee_void_spire": ("galacticube:deedee", "surface_structures", 28, 12, 920902),
		"deedee_abyss": ("galacticube:deedee", "underground_structures", 56, 24, 920903),
	}

	for name, (biome, step, spacing, sep, salt) in structs.items():
		if name != "deedee_abyss":
			write(
				ROOT / "worldgen" / "structure" / f"{name}.json",
				"{\n"
				f'  "type": "galacticube:{name}",\n'
				f'  "biomes": "{biome}",\n'
				f'  "step": "{step}",\n'
				'  "terrain_adaptation": "beard_thin",\n'
				'  "spawn_overrides": {}\n'
				"}\n",
			)
		write(
			ROOT / "worldgen" / "structure_set" / f"{name}.json",
			"{\n"
			'  "structures": [\n'
			"    {\n"
			f'      "structure": "galacticube:{name}",\n'
			'      "weight": 1\n'
			"    }\n"
			"  ],\n"
			'  "placement": {\n'
			'    "type": "minecraft:random_spread",\n'
			f'    "spacing": {spacing},\n'
			f'    "separation": {sep},\n'
			f'    "salt": {salt}\n'
			"  }\n"
			"}\n",
		)

	chest(
		"ceres_geological_station.json",
		[
			("galacticube:ceres_survey_log", 12, 1, 1),
			("galacticube:ceres_salt_sample", 10, 1, 4),
			("galacticube:ceres_ice_core", 8, 1, 3),
			("galacticube:battery", 4, 1, 1),
			("galacticube:oxygen_tank", 3, 1, 1),
			("minecraft:iron_ingot", 5, 2, 5),
		],
	)
	chest(
		"ceres_occator_outpost.json",
		[
			("galacticube:ceres_salt_sample", 14, 2, 6),
			("galacticube:ceres_survey_log", 8, 1, 1),
			("galacticube:ceres_ice_core", 6, 1, 2),
			("galacticube:battery", 3, 1, 1),
		],
	)
	chest(
		"deedee_expedition_camp.json",
		[
			("galacticube:deedee_expedition_log", 12, 1, 1),
			("galacticube:deedee_ice_sample", 10, 1, 4),
			("galacticube:deedee_void_fragment", 4, 1, 2),
			("galacticube:battery_pack", 3, 1, 1),
			("galacticube:oxygen_tank", 4, 1, 1),
			("minecraft:coal", 6, 4, 10),
		],
	)
	chest(
		"deedee_void_spire.json",
		[
			("galacticube:deedee_void_fragment", 10, 1, 3),
			("galacticube:deedee_ice_sample", 8, 1, 3),
			("galacticube:deedee_expedition_log", 6, 1, 1),
			("minecraft:amethyst_shard", 5, 2, 5),
		],
	)

	# Enrich abyss loot with expedition items
	write(
		ROOT / "loot_tables" / "chests" / "deedee_abyss.json",
		"""{
  "type": "minecraft:chest",
  "pools": [
    {
      "rolls": { "type": "minecraft:uniform", "min": 4, "max": 6 },
      "entries": [
        { "type": "minecraft:item", "weight": 8, "name": "minecraft:diamond", "functions": [{ "function": "minecraft:set_count", "count": { "type": "minecraft:uniform", "min": 2, "max": 4 } }] },
        { "type": "minecraft:item", "weight": 4, "name": "minecraft:netherite_scrap", "functions": [{ "function": "minecraft:set_count", "count": { "type": "minecraft:uniform", "min": 1, "max": 2 } }] },
        { "type": "minecraft:item", "weight": 6, "name": "galacticube:titanium_ingot", "functions": [{ "function": "minecraft:set_count", "count": { "type": "minecraft:uniform", "min": 2, "max": 4 } }] },
        { "type": "minecraft:item", "weight": 10, "name": "minecraft:gold_ingot", "functions": [{ "function": "minecraft:set_count", "count": { "type": "minecraft:uniform", "min": 4, "max": 10 } }] },
        { "type": "minecraft:item", "weight": 8, "name": "galacticube:deedee_void_fragment", "functions": [{ "function": "minecraft:set_count", "count": { "type": "minecraft:uniform", "min": 1, "max": 3 } }] },
        { "type": "minecraft:item", "weight": 7, "name": "galacticube:deedee_ice_sample", "functions": [{ "function": "minecraft:set_count", "count": { "type": "minecraft:uniform", "min": 1, "max": 4 } }] },
        { "type": "minecraft:item", "weight": 5, "name": "galacticube:deedee_expedition_log" },
        { "type": "minecraft:item", "weight": 5, "name": "minecraft:emerald", "functions": [{ "function": "minecraft:set_count", "count": { "type": "minecraft:uniform", "min": 2, "max": 6 } }] }
      ]
    }
  ]
}
""",
	)
	write(
		ROOT / "loot_tables" / "chests" / "deedee_abyss_boss.json",
		"""{
  "type": "minecraft:chest",
  "pools": [
    {
      "rolls": { "type": "minecraft:uniform", "min": 5, "max": 7 },
      "entries": [
        { "type": "minecraft:item", "weight": 6, "name": "minecraft:netherite_ingot", "functions": [{ "function": "minecraft:set_count", "count": { "type": "minecraft:uniform", "min": 1, "max": 2 } }] },
        { "type": "minecraft:item", "weight": 8, "name": "minecraft:diamond", "functions": [{ "function": "minecraft:set_count", "count": { "type": "minecraft:uniform", "min": 4, "max": 8 } }] },
        { "type": "minecraft:item", "weight": 10, "name": "galacticube:deedee_void_fragment", "functions": [{ "function": "minecraft:set_count", "count": { "type": "minecraft:uniform", "min": 2, "max": 5 } }] },
        { "type": "minecraft:item", "weight": 7, "name": "galacticube:deedee_expedition_log" },
        { "type": "minecraft:item", "weight": 5, "name": "galacticube:energy_matrix" },
        { "type": "minecraft:item", "weight": 6, "name": "galacticube:uranium_ingot", "functions": [{ "function": "minecraft:set_count", "count": { "type": "minecraft:uniform", "min": 2, "max": 4 } }] },
        { "type": "minecraft:item", "weight": 4, "name": "galacticube:battery_pack" }
      ]
    }
  ]
}
""",
	)

	# Advancements
	adv = ROOT / "advancements" / "exploration"
	write(
		adv / "ceres_salt_sample.json",
		"""{
  "display": {
    "icon": { "item": "galacticube:ceres_salt_sample" },
    "title": { "translate": "advancements.galacticube.exploration.ceres_salt_sample.title" },
    "description": { "translate": "advancements.galacticube.exploration.ceres_salt_sample.description" },
    "frame": "task",
    "show_toast": true,
    "announce_to_chat": true,
    "hidden": false
  },
  "parent": "galacticube:exploration/visit_ceres",
  "criteria": {
    "got": {
      "trigger": "minecraft:inventory_changed",
      "conditions": { "items": [{ "items": ["galacticube:ceres_salt_sample"] }] }
    }
  },
  "requirements": [["got"]],
  "rewards": { "experience": 15 }
}
""",
	)
	write(
		adv / "ceres_survey_log.json",
		"""{
  "display": {
    "icon": { "item": "galacticube:ceres_survey_log" },
    "title": { "translate": "advancements.galacticube.exploration.ceres_survey_log.title" },
    "description": { "translate": "advancements.galacticube.exploration.ceres_survey_log.description" },
    "frame": "goal",
    "show_toast": true,
    "announce_to_chat": true,
    "hidden": false
  },
  "parent": "galacticube:exploration/ceres_salt_sample",
  "criteria": {
    "got": {
      "trigger": "minecraft:inventory_changed",
      "conditions": { "items": [{ "items": ["galacticube:ceres_survey_log"] }] }
    }
  },
  "requirements": [["got"]],
  "rewards": { "experience": 25 }
}
""",
	)
	write(
		adv / "deedee_expedition_log.json",
		"""{
  "display": {
    "icon": { "item": "galacticube:deedee_expedition_log" },
    "title": { "translate": "advancements.galacticube.exploration.deedee_expedition_log.title" },
    "description": { "translate": "advancements.galacticube.exploration.deedee_expedition_log.description" },
    "frame": "task",
    "show_toast": true,
    "announce_to_chat": true,
    "hidden": false
  },
  "parent": "galacticube:exploration/visit_deedee",
  "criteria": {
    "got": {
      "trigger": "minecraft:inventory_changed",
      "conditions": { "items": [{ "items": ["galacticube:deedee_expedition_log"] }] }
    }
  },
  "requirements": [["got"]],
  "rewards": { "experience": 20 }
}
""",
	)
	write(
		adv / "deedee_void_fragment.json",
		"""{
  "display": {
    "icon": { "item": "galacticube:deedee_void_fragment" },
    "title": { "translate": "advancements.galacticube.exploration.deedee_void_fragment.title" },
    "description": { "translate": "advancements.galacticube.exploration.deedee_void_fragment.description" },
    "frame": "challenge",
    "show_toast": true,
    "announce_to_chat": true,
    "hidden": false
  },
  "parent": "galacticube:exploration/deedee_expedition_log",
  "criteria": {
    "got": {
      "trigger": "minecraft:inventory_changed",
      "conditions": { "items": [{ "items": ["galacticube:deedee_void_fragment"] }] }
    }
  },
  "requirements": [["got"]],
  "rewards": { "experience": 50 }
}
""",
	)

	print("done")


if __name__ == "__main__":
	main()

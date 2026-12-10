from pathlib import Path
import json

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources"
DATA = ROOT / "data/galacticube"

def w(path, obj):
	path.parent.mkdir(parents=True, exist_ok=True)
	path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")
	print("wrote", path.relative_to(ROOT))

w(DATA / "worldgen/configured_feature/mercury_crater.json", {
	"type": "galacticube:mercury_crater",
	"config": {}
})
w(DATA / "worldgen/placed_feature/mercury_craters.json", {
	"feature": "galacticube:mercury_crater",
	"placement": [
		{"type": "minecraft:rarity_filter", "chance": 10},
		{"type": "minecraft:in_square"},
		{"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
		{"type": "minecraft:biome"}
	]
})

for name, size, count, ymax in [
	("turquoise_ore", 8, 10, 80),
	("solar_crystal_ore", 4, 3, 48),
]:
	w(DATA / f"worldgen/configured_feature/{name}.json", {
		"type": "minecraft:ore",
		"config": {
			"size": size,
			"discard_chance_on_air_exposure": 0.0,
			"targets": [{
				"target": {"predicate_type": "minecraft:block_match", "block": "galacticube:mercury_stone"},
				"state": {"Name": f"galacticube:{name}"}
			}]
		}
	})
	w(DATA / f"worldgen/placed_feature/{name}.json", {
		"feature": f"galacticube:{name}",
		"placement": [
			{"type": "minecraft:count", "count": count},
			{"type": "minecraft:in_square"},
			{"type": "minecraft:height_range", "height": {
				"type": "minecraft:uniform",
				"min_inclusive": {"absolute": -32},
				"max_inclusive": {"absolute": ymax}
			}},
			{"type": "minecraft:biome"}
		]
	})

# mercury_crypt.json already exists — only ensure structure_set
structures = [
	("mercury_research_station", 56, 24, 771001),
	("abandoned_mercury_outpost", 68, 30, 771002),
	("solar_observatory", 72, 32, 771003),
	("mercury_impact_site", 48, 20, 771004),
]
for sid, spacing, sep, salt in structures:
	w(DATA / f"worldgen/structure/{sid}.json", {
		"type": f"galacticube:{sid}",
		"biomes": "galacticube:mercury",
		"step": "surface_structures",
		"terrain_adaptation": "beard_thin",
		"spawn_overrides": {}
	})
	w(DATA / f"worldgen/structure_set/{sid}.json", {
		"structures": [{"structure": f"galacticube:{sid}", "weight": 1}],
		"placement": {
			"type": "minecraft:random_spread",
			"spacing": spacing,
			"separation": sep,
			"salt": salt
		}
	})

w(DATA / "worldgen/structure_set/mercury_crypt.json", {
	"structures": [{"structure": "galacticube:mercury_crypt", "weight": 1}],
	"placement": {
		"type": "minecraft:random_spread",
		"spacing": 60,
		"separation": 28,
		"salt": 771005
	}
})

w(DATA / "loot_tables/blocks/turquoise_ore.json", {
	"type": "minecraft:block",
	"pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "galacticube:turquoise"}],
			   "conditions": [{"condition": "minecraft:survives_explosion"}]}]
})
w(DATA / "loot_tables/blocks/solar_crystal_ore.json", {
	"type": "minecraft:block",
	"pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "galacticube:solar_crystal"}],
			   "conditions": [{"condition": "minecraft:survives_explosion"}]}]
})
for b in ("mercury_ice", "mercury_stone", "mercury_dust"):
	w(DATA / f"loot_tables/blocks/{b}.json", {
		"type": "minecraft:block",
		"pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"galacticube:{b}"}],
				   "conditions": [{"condition": "minecraft:survives_explosion"}]}]
	})

def chest(name, entries):
	w(DATA / f"loot_tables/chests/{name}.json", {
		"type": "minecraft:chest",
		"pools": [{
			"rolls": {"type": "minecraft:uniform", "min": 3, "max": 6},
			"entries": entries
		}]
	})

common = [
	{"type": "minecraft:item", "name": "galacticube:turquoise", "weight": 8,
	 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}]},
	{"type": "minecraft:item", "name": "galacticube:battery", "weight": 4},
	{"type": "minecraft:item", "name": "galacticube:oxygen_tank", "weight": 4},
	{"type": "minecraft:item", "name": "minecraft:iron_ingot", "weight": 6,
	 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 5}}]},
]
chest("mercury_research_station", common + [
	{"type": "minecraft:item", "name": "galacticube:solar_crystal", "weight": 3},
])
chest("abandoned_mercury_outpost", common + [
	{"type": "minecraft:item", "name": "galacticube:ancient_alloy", "weight": 5,
	 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 2}}]},
])
chest("solar_observatory", common + [
	{"type": "minecraft:item", "name": "galacticube:solar_crystal", "weight": 6,
	 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}]},
])
chest("mercury_impact_site", [
	{"type": "minecraft:item", "name": "galacticube:ancient_alloy", "weight": 8,
	 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}]},
	{"type": "minecraft:item", "name": "galacticube:solar_crystal", "weight": 6},
	{"type": "minecraft:item", "name": "galacticube:turquoise", "weight": 5},
	{"type": "minecraft:item", "name": "minecraft:diamond", "weight": 2},
	{"type": "minecraft:item", "name": "galacticube:battery", "weight": 3},
])

w(DATA / "recipes/turquoise_from_smelting.json", {
	"type": "minecraft:smelting",
	"ingredient": {"item": "galacticube:turquoise_ore"},
	"result": "galacticube:turquoise",
	"experience": 0.7,
	"cookingtime": 200
})
print("done")

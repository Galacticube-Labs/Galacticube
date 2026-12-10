"""Write crafting recipes for specialized EVA suits."""
import json, os

RECIPES = r"d:\Galacticube\src\main\resources\data\galacticube\recipes"

def shaped(pattern, key, result):
	return {
		"type": "minecraft:crafting_shaped",
		"pattern": pattern,
		"key": {k: {"item": v} for k, v in key.items()},
		"result": {"item": result, "count": 1},
	}

def write(name, data):
	path = os.path.join(RECIPES, name + ".json")
	with open(path, "w", encoding="utf-8") as f:
		json.dump(data, f, indent=2)
		f.write("\n")

# Cosmic already has space_* recipes.

suits = {
	"thermal": ("galacticube:titanium_ingot", "minecraft:magma_cream"),
	"acid": ("galacticube:nickel_ingot", "minecraft:slime_ball"),
	"cryo": ("galacticube:uranium_ingot", "minecraft:blue_ice"),
	"flight": ("galacticube:lunar_iron_ingot", "galacticube:rocket_engine"),
}

for suit, (ingot, special) in suits.items():
	write(f"{suit}_helmet", shaped(
		["ISI", "I I"],
		{"I": ingot, "S": special},
		f"galacticube:{suit}_helmet",
	))
	write(f"{suit}_chestplate", shaped(
		["I I", "ISI", "III"],
		{"I": ingot, "S": special},
		f"galacticube:{suit}_chestplate",
	))
	write(f"{suit}_leggings", shaped(
		["ISI", "I I", "I I"],
		{"I": ingot, "S": special},
		f"galacticube:{suit}_leggings",
	))
	write(f"{suit}_boots", shaped(
		["S S", "I I"],
		{"I": ingot, "S": special},
		f"galacticube:{suit}_boots",
	))
	print("wrote", suit)

print("done")

"""Generate all JSON data files for 7 dungeons: structures, structure_sets, loot_tables."""
import os, json

ROOT = os.path.join(os.path.dirname(__file__), "..")
STRUCTURE_DIR = os.path.join(ROOT, "src", "main", "resources", "data", "galacticube", "worldgen", "structure")
STRUCTURE_SET_DIR = os.path.join(ROOT, "src", "main", "resources", "data", "galacticube", "worldgen", "structure_set")
LOOT_DIR = os.path.join(ROOT, "src", "main", "resources", "data", "galacticube", "loot_tables", "chests")

os.makedirs(STRUCTURE_DIR, exist_ok=True)
os.makedirs(STRUCTURE_SET_DIR, exist_ok=True)
os.makedirs(LOOT_DIR, exist_ok=True)

def w(path, data):
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2)
    print(f"  [json] {os.path.basename(path)}")

# ═══════════════════════════════════════
# Structure JSONs
# ═══════════════════════════════════════
dungeons = [
    ("mercury_crypt", "galacticube:mercury",   "crystal_drone",   333111001, 30, 14),
    ("io_forge",      "galacticube:io",        "sulfur_slime",    333111002, 28, 14),
    ("europa_temple", "galacticube:europa",     "ice_phantom",     333111003, 30, 14),
    ("ganymede_fort", "galacticube:ganymede",   "magnetic_golem",  333111004, 32, 16),
    ("callisto_tomb", "galacticube:callisto",   "bone_guard",      333111005, 28, 14),
    ("enceladus_lab", "galacticube:enceladus",  "ice_parasite",    333111006, 26, 12),
    ("titan_citadel", "galacticube:titan",      "fog_wanderer",    333111007, 30, 14),
]

for name, biome, guard, salt, spacing, sep in dungeons:
    # Structure
    w(os.path.join(STRUCTURE_DIR, f"{name}.json"), {
        "type": f"galacticube:{name}",
        "biomes": biome,
        "step": "underground_structures",
        "spawn_overrides": {
            "monster": {
                "bounding_box": "full",
                "spawns": [{
                    "type": f"galacticube:{guard}",
                    "weight": 3, "minCount": 1, "maxCount": 3
                }]
            }
        }
    })

    # Structure set
    w(os.path.join(STRUCTURE_SET_DIR, f"{name}.json"), {
        "structures": [{"structure": f"galacticube:{name}", "weight": 1}],
        "placement": {
            "type": "minecraft:random_spread",
            "spacing": spacing,
            "separation": sep,
            "salt": salt
        }
    })

# ═══════════════════════════════════════
# Loot Tables
# ═══════════════════════════════════════
def item(name, weight=5, min_c=1, max_c=3):
    return {
        "type": "minecraft:item", "weight": weight, "name": name,
        "functions": [{"function": "minecraft:set_count", "count": {"min": min_c, "max": max_c}}]
    }

def item_no_count(name, weight=3):
    return {"type": "minecraft:item", "weight": weight, "name": name}

def loot(rolls_min, rolls_max, entries):
    return {"pools": [{"rolls": {"min": rolls_min, "max": rolls_max}, "entries": entries}]}

# Mercury Crypt
w(os.path.join(LOOT_DIR, "mercury_crypt.json"), loot(3, 5, [
    item("minecraft:gold_ingot", 10, 2, 6), item("minecraft:diamond", 5, 1, 2),
    item("minecraft:glowstone_dust", 8, 3, 8), item("galacticube:titanium_ingot", 4, 1, 2),
    item("minecraft:quartz", 7, 2, 6), item("minecraft:blaze_rod", 4, 1, 2),
]))
w(os.path.join(LOOT_DIR, "mercury_crypt_boss.json"), loot(4, 7, [
    item("minecraft:diamond", 10, 3, 6), item("minecraft:netherite_scrap", 5, 1, 2),
    item("galacticube:titanium_ingot", 8, 3, 6), item("minecraft:gold_ingot", 12, 5, 12),
    item_no_count("minecraft:enchanted_golden_apple", 3), item_no_count("minecraft:totem_of_undying", 2),
]))

# Io Forge
w(os.path.join(LOOT_DIR, "io_forge.json"), loot(3, 5, [
    item("minecraft:iron_ingot", 10, 3, 8), item("minecraft:gold_ingot", 6, 1, 4),
    item("minecraft:magma_cream", 8, 2, 5), item("minecraft:blaze_rod", 5, 1, 3),
    item("minecraft:obsidian", 6, 2, 6), item("minecraft:fire_charge", 5, 1, 4),
]))
w(os.path.join(LOOT_DIR, "io_forge_boss.json"), loot(4, 7, [
    item("minecraft:diamond", 8, 2, 5), item("galacticube:titanium_ingot", 7, 2, 5),
    item("minecraft:netherite_scrap", 4, 1, 2), item("minecraft:gold_ingot", 10, 4, 10),
    item_no_count("minecraft:enchanted_golden_apple", 3), item("galacticube:uranium_ingot", 4, 1, 2),
]))

# Europa Temple
w(os.path.join(LOOT_DIR, "europa_temple.json"), loot(3, 5, [
    item("minecraft:diamond", 6, 1, 2), item("minecraft:packed_ice", 10, 4, 12),
    item("minecraft:prismarine_shard", 8, 2, 6), item("minecraft:iron_ingot", 7, 2, 5),
    item("galacticube:enceladus_ice_crystal_block", 3, 1, 2), item("minecraft:blue_ice", 5, 2, 6),
]))
w(os.path.join(LOOT_DIR, "europa_temple_boss.json"), loot(4, 7, [
    item("minecraft:diamond", 10, 3, 7), item("minecraft:netherite_scrap", 5, 1, 3),
    item("galacticube:titanium_ingot", 7, 2, 5), item("minecraft:gold_ingot", 10, 4, 10),
    item_no_count("minecraft:totem_of_undying", 3), item("minecraft:prismarine_crystals", 6, 3, 8),
]))

# Ganymede Fortress
w(os.path.join(LOOT_DIR, "ganymede_fort.json"), loot(3, 5, [
    item("minecraft:iron_ingot", 10, 3, 8), item("minecraft:redstone", 8, 4, 12),
    item("minecraft:diamond", 5, 1, 2), item("galacticube:titanium_ingot", 4, 1, 2),
    item("minecraft:copper_ingot", 7, 3, 8), item("minecraft:gold_ingot", 6, 2, 5),
]))
w(os.path.join(LOOT_DIR, "ganymede_fort_boss.json"), loot(4, 7, [
    item("minecraft:diamond", 10, 3, 6), item("minecraft:netherite_scrap", 6, 1, 3),
    item("galacticube:titanium_ingot", 8, 3, 6), item("galacticube:uranium_ingot", 5, 1, 3),
    item_no_count("minecraft:enchanted_golden_apple", 3), item("minecraft:iron_block", 5, 1, 3),
]))

# Callisto Tomb
w(os.path.join(LOOT_DIR, "callisto_tomb.json"), loot(3, 5, [
    item("minecraft:bone", 10, 3, 8), item("minecraft:gold_ingot", 7, 2, 5),
    item("minecraft:diamond", 4, 1, 2), item("minecraft:soul_lantern", 5, 1, 2),
    item("minecraft:iron_ingot", 8, 2, 6), item("galacticube:titanium_ingot", 3, 1, 2),
]))
w(os.path.join(LOOT_DIR, "callisto_tomb_boss.json"), loot(4, 7, [
    item("minecraft:diamond", 10, 3, 6), item("minecraft:netherite_scrap", 5, 1, 2),
    item("galacticube:titanium_ingot", 7, 2, 5), item("minecraft:gold_ingot", 10, 4, 10),
    item_no_count("minecraft:totem_of_undying", 3), item_no_count("minecraft:enchanted_golden_apple", 2),
]))

# Enceladus Labyrinth
w(os.path.join(LOOT_DIR, "enceladus_lab.json"), loot(3, 5, [
    item("minecraft:packed_ice", 10, 4, 12), item("minecraft:diamond", 5, 1, 2),
    item("galacticube:enceladus_ice_crystal_block", 4, 1, 3), item("minecraft:iron_ingot", 7, 2, 5),
    item("minecraft:prismarine_shard", 6, 2, 5), item("minecraft:blue_ice", 5, 2, 6),
]))
w(os.path.join(LOOT_DIR, "enceladus_lab_boss.json"), loot(4, 7, [
    item("minecraft:diamond", 10, 3, 7), item("galacticube:titanium_ingot", 7, 2, 5),
    item("galacticube:enceladus_ice_crystal_block", 6, 2, 4), item("minecraft:netherite_scrap", 5, 1, 2),
    item_no_count("minecraft:totem_of_undying", 3), item("minecraft:gold_ingot", 8, 4, 10),
]))

# Titan Citadel
w(os.path.join(LOOT_DIR, "titan_citadel.json"), loot(3, 6, [
    item("minecraft:iron_ingot", 10, 3, 8), item("minecraft:gold_ingot", 7, 2, 5),
    item("minecraft:diamond", 5, 1, 2), item("galacticube:titanium_ingot", 4, 1, 2),
    item("minecraft:coal", 8, 4, 12), item("minecraft:obsidian", 5, 2, 5),
]))
w(os.path.join(LOOT_DIR, "titan_citadel_boss.json"), loot(4, 8, [
    item("minecraft:diamond", 10, 3, 7), item("minecraft:netherite_scrap", 6, 1, 3),
    item("galacticube:titanium_ingot", 8, 3, 7), item("galacticube:uranium_ingot", 5, 1, 3),
    item_no_count("minecraft:enchanted_golden_apple", 3), item_no_count("minecraft:totem_of_undying", 2),
    item("minecraft:gold_ingot", 10, 5, 16),
]))

print("\nAll dungeon data files generated!")

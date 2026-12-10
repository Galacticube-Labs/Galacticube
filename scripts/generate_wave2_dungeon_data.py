"""Generate all JSON data files for Wave 2 dungeons: structures, structure_sets, loot_tables."""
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
    ("miranda_abyss",  "galacticube:miranda",  "shard_wraith",     444222001, 28, 14),
    ("ariel_bastion",  "galacticube:ariel",    "frost_sentinel",   444222002, 30, 14),
    ("triton_crypt",   "galacticube:triton",   "nitrogen_phantom", 444222003, 28, 14),
    ("pluto_heart",    "galacticube:pluto",    "shadow_drifter",   444222004, 32, 16),
    ("deedee_abyss",   "galacticube:deedee",   "void_parasite",    444222005, 26, 12),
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

# Miranda Abyss
w(os.path.join(LOOT_DIR, "miranda_abyss.json"), loot(3, 5, [
    item("minecraft:iron_ingot", 10, 3, 8), item("minecraft:diamond", 5, 1, 2),
    item("minecraft:amethyst_shard", 8, 3, 8), item("galacticube:titanium_ingot", 4, 1, 2),
    item("minecraft:gold_ingot", 6, 2, 5), item("minecraft:cobbled_deepslate", 7, 4, 12),
]))
w(os.path.join(LOOT_DIR, "miranda_abyss_boss.json"), loot(4, 7, [
    item("minecraft:diamond", 10, 3, 6), item("minecraft:netherite_scrap", 5, 1, 2),
    item("galacticube:titanium_ingot", 8, 3, 6), item("minecraft:gold_ingot", 10, 4, 10),
    item_no_count("minecraft:totem_of_undying", 3), item("minecraft:amethyst_shard", 6, 4, 12),
]))

# Ariel Bastion
w(os.path.join(LOOT_DIR, "ariel_bastion.json"), loot(3, 5, [
    item("minecraft:diamond", 6, 1, 2), item("minecraft:packed_ice", 10, 4, 12),
    item("minecraft:amethyst_shard", 8, 2, 6), item("minecraft:iron_ingot", 7, 2, 5),
    item("galacticube:enceladus_ice_crystal_block", 3, 1, 2), item("minecraft:blue_ice", 5, 2, 6),
]))
w(os.path.join(LOOT_DIR, "ariel_bastion_boss.json"), loot(4, 7, [
    item("minecraft:diamond", 10, 3, 7), item("minecraft:netherite_scrap", 5, 1, 3),
    item("galacticube:titanium_ingot", 7, 2, 5), item("minecraft:gold_ingot", 10, 4, 10),
    item_no_count("minecraft:totem_of_undying", 3), item("minecraft:prismarine_crystals", 6, 3, 8),
]))

# Triton Crypt
w(os.path.join(LOOT_DIR, "triton_crypt.json"), loot(3, 5, [
    item("minecraft:packed_ice", 10, 4, 12), item("minecraft:diamond", 5, 1, 3),
    item("minecraft:prismarine_shard", 7, 2, 6), item("galacticube:titanium_ingot", 4, 1, 2),
    item("minecraft:blue_ice", 6, 2, 8), item("minecraft:iron_ingot", 8, 3, 6),
]))
w(os.path.join(LOOT_DIR, "triton_crypt_boss.json"), loot(5, 8, [
    item("minecraft:diamond", 10, 4, 8), item("minecraft:netherite_scrap", 6, 1, 3),
    item("galacticube:titanium_ingot", 8, 3, 7), item("galacticube:uranium_ingot", 5, 1, 3),
    item_no_count("minecraft:enchanted_golden_apple", 3), item_no_count("minecraft:totem_of_undying", 2),
]))

# Pluto Heart
w(os.path.join(LOOT_DIR, "pluto_heart.json"), loot(3, 6, [
    item("minecraft:diamond", 7, 1, 3), item("minecraft:gold_ingot", 8, 3, 8),
    item("galacticube:titanium_ingot", 5, 1, 3), item("minecraft:iron_ingot", 10, 3, 8),
    item("minecraft:emerald", 4, 1, 4), item("minecraft:obsidian", 6, 2, 6),
]))
w(os.path.join(LOOT_DIR, "pluto_heart_boss.json"), loot(5, 8, [
    item("minecraft:diamond", 10, 4, 8), item("minecraft:netherite_scrap", 7, 2, 3),
    item("galacticube:titanium_ingot", 8, 3, 8), item("galacticube:uranium_ingot", 6, 1, 3),
    item_no_count("minecraft:enchanted_golden_apple", 4), item_no_count("minecraft:totem_of_undying", 3),
    item("minecraft:gold_ingot", 10, 6, 16),
]))

# DeeDee Abyss (richest loot — hardest dungeon)
w(os.path.join(LOOT_DIR, "deedee_abyss.json"), loot(4, 6, [
    item("minecraft:diamond", 8, 2, 4), item("minecraft:netherite_scrap", 4, 1, 2),
    item("galacticube:titanium_ingot", 6, 2, 4), item("minecraft:gold_ingot", 10, 4, 10),
    item("minecraft:emerald", 5, 2, 6), item("minecraft:obsidian", 7, 3, 8),
]))
w(os.path.join(LOOT_DIR, "deedee_abyss_boss.json"), loot(6, 10, [
    item("minecraft:diamond", 10, 5, 10), item("minecraft:netherite_scrap", 8, 2, 4),
    item("galacticube:titanium_ingot", 10, 4, 8), item("galacticube:uranium_ingot", 7, 2, 4),
    item_no_count("minecraft:enchanted_golden_apple", 5), item_no_count("minecraft:totem_of_undying", 4),
    item("minecraft:gold_ingot", 10, 8, 20), item("minecraft:netherite_ingot", 3, 1, 2),
]))

print("\nAll Wave 2 dungeon data files generated!")

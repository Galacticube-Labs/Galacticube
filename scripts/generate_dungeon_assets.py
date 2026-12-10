"""
Generate ALL dungeon assets:
  - Block textures (16x16) for 21 dungeon blocks
  - Blockstate JSON files
  - Block model JSON files
  - Item model JSON files
  - Entity textures (64x64) for 7 bosses + 7 guards
  - Language entries appended to en_us.json and ru_ru.json
"""
import os, json, random
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(__file__), "..")
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube")
TEX_BLOCK = os.path.join(ASSETS, "textures", "block")
TEX_ENTITY = os.path.join(ASSETS, "textures", "entity")
BLOCKSTATES = os.path.join(ASSETS, "blockstates")
MODELS_BLOCK = os.path.join(ASSETS, "models", "block")
MODELS_ITEM = os.path.join(ASSETS, "models", "item")
LANG_DIR = os.path.join(ASSETS, "lang")

for d in [TEX_BLOCK, TEX_ENTITY, BLOCKSTATES, MODELS_BLOCK, MODELS_ITEM]:
    os.makedirs(d, exist_ok=True)

# ═══════════════════════════════════════
# UTILITY
# ═══════════════════════════════════════
def noise_color(rnd, base, var=10):
    return tuple(max(0, min(255, c + rnd.randint(-var, var))) for c in base)

def gen_block_texture(name, base_color, accent_color=None, style="bricks", seed=0):
    """Generate a 16x16 block texture."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)

    if style == "bricks":
        # Fill base
        for y in range(16):
            for x in range(16):
                d.point((x, y), fill=noise_color(rnd, base_color, 8))
        # Mortar lines
        mortar = tuple(max(0, c - 35) for c in base_color)
        for y in [0, 4, 8, 12]:
            for x in range(16):
                d.point((x, y), fill=noise_color(rnd, mortar, 5))
        # Vertical mortar (offset every other row)
        for row_idx, y_start in enumerate([0, 4, 8, 12]):
            offset = 4 if row_idx % 2 == 0 else 0
            for x in range(offset, 16, 8):
                for y in range(y_start, min(y_start + 4, 16)):
                    d.point((x, y), fill=noise_color(rnd, mortar, 5))

    elif style == "cracked":
        # Same as bricks but with crack lines
        for y in range(16):
            for x in range(16):
                d.point((x, y), fill=noise_color(rnd, base_color, 10))
        mortar = tuple(max(0, c - 35) for c in base_color)
        for y in [0, 4, 8, 12]:
            for x in range(16):
                d.point((x, y), fill=noise_color(rnd, mortar, 5))
        for row_idx, y_start in enumerate([0, 4, 8, 12]):
            offset = 4 if row_idx % 2 == 0 else 0
            for x in range(offset, 16, 8):
                for y in range(y_start, min(y_start + 4, 16)):
                    d.point((x, y), fill=noise_color(rnd, mortar, 5))
        # Cracks
        crack_color = tuple(max(0, c - 50) for c in base_color)
        cx, cy = rnd.randint(4, 12), rnd.randint(2, 14)
        for _ in range(rnd.randint(6, 12)):
            d.point((cx, cy), fill=noise_color(rnd, crack_color, 8))
            cx += rnd.randint(-1, 1)
            cy += rnd.randint(-1, 1)
            cx = max(0, min(15, cx))
            cy = max(0, min(15, cy))
        # Second crack
        cx, cy = rnd.randint(2, 10), rnd.randint(4, 12)
        for _ in range(rnd.randint(5, 9)):
            d.point((cx, cy), fill=noise_color(rnd, crack_color, 8))
            cx += rnd.randint(-1, 1)
            cy += rnd.randint(0, 1)
            cx = max(0, min(15, cx))
            cy = max(0, min(15, cy))

    elif style == "chiseled":
        # Ornate block with border and center design
        for y in range(16):
            for x in range(16):
                d.point((x, y), fill=noise_color(rnd, base_color, 6))
        # Border
        border = tuple(max(0, c - 30) for c in base_color)
        for i in range(16):
            d.point((i, 0), fill=noise_color(rnd, border, 4))
            d.point((i, 15), fill=noise_color(rnd, border, 4))
            d.point((0, i), fill=noise_color(rnd, border, 4))
            d.point((15, i), fill=noise_color(rnd, border, 4))
            d.point((i, 1), fill=noise_color(rnd, border, 4))
            d.point((i, 14), fill=noise_color(rnd, border, 4))
            d.point((1, i), fill=noise_color(rnd, border, 4))
            d.point((14, i), fill=noise_color(rnd, border, 4))
        # Center glow if accent
        if accent_color:
            for y in range(5, 11):
                for x in range(5, 11):
                    dist = abs(x - 7.5) + abs(y - 7.5)
                    if dist < 4:
                        d.point((x, y), fill=noise_color(rnd, accent_color, 12))

    img.save(os.path.join(TEX_BLOCK, f"{name}.png"))
    print(f"  [block tex] {name}.png")

def write_blockstate(name):
    data = {"variants": {"": {"model": f"galacticube:block/{name}"}}}
    with open(os.path.join(BLOCKSTATES, f"{name}.json"), "w") as f:
        json.dump(data, f, indent=2)

def write_block_model(name):
    data = {"parent": "minecraft:block/cube_all", "textures": {"all": f"galacticube:block/{name}"}}
    with open(os.path.join(MODELS_BLOCK, f"{name}.json"), "w") as f:
        json.dump(data, f, indent=2)

def write_item_model(name):
    data = {"parent": f"galacticube:block/{name}"}
    with open(os.path.join(MODELS_ITEM, f"{name}.json"), "w") as f:
        json.dump(data, f, indent=2)

def create_block_assets(name, base_color, accent_color, style, seed):
    gen_block_texture(name, base_color, accent_color, style, seed)
    write_blockstate(name)
    write_block_model(name)
    write_item_model(name)

# ═══════════════════════════════════════
# BLOCK DEFINITIONS
# ═══════════════════════════════════════
DUNGEON_BLOCKS = [
    # Mercury Crypt — orange/gold crystal theme
    ("mercury_crypt_bricks",  (180, 120, 50), None, "bricks", 5001),
    ("mercury_crypt_cracked", (180, 120, 50), None, "cracked", 5002),
    ("mercury_crypt_chiseled",(180, 120, 50), (255, 220, 100), "chiseled", 5003),
    # Io Forge — sulfur yellow/dark
    ("io_forge_bricks",  (180, 160, 60), None, "bricks", 5011),
    ("io_forge_cracked", (180, 160, 60), None, "cracked", 5012),
    ("io_forge_chiseled",(180, 160, 60), (255, 200, 50), "chiseled", 5013),
    # Europa Temple — icy blue
    ("europa_temple_bricks",  (140, 180, 210), None, "bricks", 5021),
    ("europa_temple_cracked", (140, 180, 210), None, "cracked", 5022),
    ("europa_temple_chiseled",(140, 180, 210), (100, 200, 255), "chiseled", 5023),
    # Ganymede Fort — purple/metallic
    ("ganymede_fort_bricks",  (120, 80, 150), None, "bricks", 5031),
    ("ganymede_fort_cracked", (120, 80, 150), None, "cracked", 5032),
    ("ganymede_fort_chiseled",(120, 80, 150), (200, 100, 255), "chiseled", 5033),
    # Callisto Tomb — dark brown/bone
    ("callisto_tomb_bricks",  (110, 85, 60), None, "bricks", 5041),
    ("callisto_tomb_cracked", (110, 85, 60), None, "cracked", 5042),
    ("callisto_tomb_chiseled",(110, 85, 60), (180, 160, 100), "chiseled", 5043),
    # Enceladus Labyrinth — white/ice
    ("enceladus_lab_bricks",  (200, 210, 220), None, "bricks", 5051),
    ("enceladus_lab_cracked", (200, 210, 220), None, "cracked", 5052),
    ("enceladus_lab_chiseled",(200, 210, 220), (150, 220, 255), "chiseled", 5053),
    # Titan Citadel — dark green/methane
    ("titan_citadel_bricks",  (70, 100, 60), None, "bricks", 5061),
    ("titan_citadel_cracked", (70, 100, 60), None, "cracked", 5062),
    ("titan_citadel_chiseled",(70, 100, 60), (100, 200, 80), "chiseled", 5063),
]

print("=== Generating dungeon block assets ===")
for name, base, accent, style, seed in DUNGEON_BLOCKS:
    create_block_assets(name, base, accent, style, seed)

# ═══════════════════════════════════════
# ENTITY TEXTURES
# ═══════════════════════════════════════
def fill_rect_noise(d, rnd, x1, y1, x2, y2, base, var=10):
    for y in range(y1, y2):
        for x in range(x1, x2):
            d.point((x, y), fill=noise_color(rnd, base, var))

def draw_box_uv(d, rnd, u, v, w, h, depth, color, var=10,
                eye_positions=None, eye_color=None):
    """Draw MC box UV layout."""
    dark = tuple(max(0, c - 20) for c in color)
    # Top
    fill_rect_noise(d, rnd, u + depth, v, u + depth + w, v + depth, color, var)
    # Bottom
    fill_rect_noise(d, rnd, u + depth + w, v, u + depth + w + w, v + depth, dark, var)
    # Right
    fill_rect_noise(d, rnd, u, v + depth, u + depth, v + depth + h, color, var)
    # Front
    fill_rect_noise(d, rnd, u + depth, v + depth, u + depth + w, v + depth + h, color, var)
    # Left
    fill_rect_noise(d, rnd, u + depth + w, v + depth, u + depth + w + depth, v + depth + h, color, var)
    # Back
    fill_rect_noise(d, rnd, u + depth + w + depth, v + depth, u + 2 * depth + 2 * w, v + depth + h, color, var)
    # Eyes
    if eye_positions and eye_color:
        fx, fy = u + depth, v + depth
        for ex, ey in eye_positions:
            d.point((fx + ex, fy + ey), fill=eye_color)


def gen_boss_texture(name, body_color, accent_color, eye_color, seed):
    """Boss texture: uses GenericBossModel UV (same as Infernium model)
       Head:  10x10x10 at uv(0,0)
       Body:  16x18x10 at uv(0,20)
       RArm:  7x20x7  at uv(44,0)
       LArm:  7x20x7  at uv(44,27)
       RLeg:  7x14x7  at uv(0,48)
       LLeg:  7x14x7  at uv(28,48)
    """
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)

    draw_box_uv(d, rnd, 0, 0, 10, 10, 10, body_color, 10,
                eye_positions=[(3, 4), (4, 4), (6, 4), (7, 4)], eye_color=eye_color)
    draw_box_uv(d, rnd, 0, 20, 16, 18, 10, body_color, 10)
    draw_box_uv(d, rnd, 44, 0, 7, 20, 7, body_color, 8)
    draw_box_uv(d, rnd, 44, 27, 7, 20, 7, body_color, 8)
    draw_box_uv(d, rnd, 0, 48, 7, 14, 7, body_color, 8)
    draw_box_uv(d, rnd, 28, 48, 7, 14, 7, body_color, 8)

    # Accent veins on body front
    if accent_color:
        front_x, front_y = 10, 30  # body front start
        for _ in range(8):
            px = rnd.randint(0, 15)
            py = rnd.randint(0, 17)
            d.point((front_x + px, front_y + py), fill=noise_color(rnd, accent_color, 15))

    img.save(os.path.join(TEX_ENTITY, f"{name}.png"))
    print(f"  [boss tex] {name}.png")


def gen_guard_texture(name, body_color, eye_color, seed):
    """Guard texture: uses Zombie UV
       Head: 8x8x8 at (0,0)
       Body: 8x12x4 at (16,16)
       RArm: 4x12x4 at (40,16)
       LArm: 4x12x4 at (32,48)
       RLeg: 4x12x4 at (0,16)
       LLeg: 4x12x4 at (16,48)
    """
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    dark = tuple(max(0, c - 25) for c in body_color)

    draw_box_uv(d, rnd, 0, 0, 8, 8, 8, body_color, 8,
                eye_positions=[(2, 4), (5, 4)], eye_color=eye_color)
    draw_box_uv(d, rnd, 16, 16, 8, 12, 4, dark, 8)
    draw_box_uv(d, rnd, 40, 16, 4, 12, 4, body_color, 6)
    draw_box_uv(d, rnd, 32, 48, 4, 12, 4, body_color, 6)
    draw_box_uv(d, rnd, 0, 16, 4, 12, 4, dark, 6)
    draw_box_uv(d, rnd, 16, 48, 4, 12, 4, dark, 6)

    img.save(os.path.join(TEX_ENTITY, f"{name}.png"))
    print(f"  [guard tex] {name}.png")


print("\n=== Generating dungeon entity textures ===")
# Bosses
gen_boss_texture("solar_warden",    (200, 130, 40),  (255, 200, 60),  (255, 255, 200, 255), 6001)
gen_boss_texture("sulfur_colossus", (180, 170, 50),  (220, 200, 30),  (255, 255, 100, 255), 6002)
gen_boss_texture("cryomancer",      (100, 160, 200), (80, 200, 255),  (200, 240, 255, 255), 6003)
gen_boss_texture("magnetar",        (100, 60, 140),  (180, 80, 255),  (220, 160, 255, 255), 6004)
gen_boss_texture("ancient_keeper",  (90, 70, 50),    (160, 140, 80),  (200, 180, 100, 255), 6005)
gen_boss_texture("geyser_elemental",(160, 190, 210), (100, 220, 255), (200, 240, 255, 255), 6006)
gen_boss_texture("methane_leviathan",(50, 80, 45),   (80, 180, 60),   (120, 255, 100, 255), 6007)

# Guards
gen_guard_texture("crystal_drone",  (180, 140, 60),  (255, 220, 100, 255), 7001)
gen_guard_texture("sulfur_slime",   (160, 150, 40),  (200, 200, 50, 255),  7002)
gen_guard_texture("ice_phantom",    (120, 170, 210), (180, 220, 255, 255), 7003)
gen_guard_texture("magnetic_golem", (90, 60, 120),   (180, 100, 255, 255), 7004)
gen_guard_texture("bone_guard",     (130, 110, 80),  (180, 160, 80, 255),  7005)
gen_guard_texture("ice_parasite",   (170, 200, 220), (200, 235, 255, 255), 7006)
gen_guard_texture("fog_wanderer",   (60, 85, 55),    (100, 200, 80, 255),  7007)

# ═══════════════════════════════════════
# LANGUAGE ENTRIES
# ═══════════════════════════════════════
EN_ENTRIES = {
    # Blocks
    "block.galacticube.mercury_crypt_bricks": "Mercury Crypt Bricks",
    "block.galacticube.mercury_crypt_cracked": "Cracked Mercury Crypt Bricks",
    "block.galacticube.mercury_crypt_chiseled": "Chiseled Mercury Crystal",
    "block.galacticube.io_forge_bricks": "Io Forge Bricks",
    "block.galacticube.io_forge_cracked": "Cracked Io Forge Bricks",
    "block.galacticube.io_forge_chiseled": "Chiseled Io Forge Block",
    "block.galacticube.europa_temple_bricks": "Europa Temple Ice Bricks",
    "block.galacticube.europa_temple_cracked": "Cracked Europa Temple Bricks",
    "block.galacticube.europa_temple_chiseled": "Chiseled Europa Temple Block",
    "block.galacticube.ganymede_fort_bricks": "Ganymede Fort Bricks",
    "block.galacticube.ganymede_fort_cracked": "Cracked Ganymede Fort Bricks",
    "block.galacticube.ganymede_fort_chiseled": "Chiseled Ganymede Fort Block",
    "block.galacticube.callisto_tomb_bricks": "Callisto Tomb Stone Bricks",
    "block.galacticube.callisto_tomb_cracked": "Cracked Callisto Tomb Bricks",
    "block.galacticube.callisto_tomb_chiseled": "Chiseled Callisto Tomb Altar",
    "block.galacticube.enceladus_lab_bricks": "Enceladus Labyrinth Ice Bricks",
    "block.galacticube.enceladus_lab_cracked": "Cracked Enceladus Lab Bricks",
    "block.galacticube.enceladus_lab_chiseled": "Chiseled Enceladus Geyser Core",
    "block.galacticube.titan_citadel_bricks": "Titan Citadel Methane Bricks",
    "block.galacticube.titan_citadel_cracked": "Cracked Titan Citadel Bricks",
    "block.galacticube.titan_citadel_chiseled": "Chiseled Titan Fog Core",
    # Entities
    "entity.galacticube.solar_warden": "Solar Warden",
    "entity.galacticube.crystal_drone": "Crystal Drone",
    "entity.galacticube.sulfur_colossus": "Sulfur Colossus",
    "entity.galacticube.sulfur_slime": "Sulfur Slime",
    "entity.galacticube.cryomancer": "Cryomancer",
    "entity.galacticube.ice_phantom": "Ice Phantom",
    "entity.galacticube.magnetar": "Magnetar",
    "entity.galacticube.magnetic_golem": "Magnetic Golem",
    "entity.galacticube.ancient_keeper": "Ancient Keeper",
    "entity.galacticube.bone_guard": "Bone Guard",
    "entity.galacticube.geyser_elemental": "Geyser Elemental",
    "entity.galacticube.ice_parasite": "Ice Parasite",
    "entity.galacticube.methane_leviathan": "Methane Leviathan",
    "entity.galacticube.fog_wanderer": "Fog Wanderer",
}

RU_ENTRIES = {
    # Blocks
    "block.galacticube.mercury_crypt_bricks": "Кирпичи Крипты Меркурия",
    "block.galacticube.mercury_crypt_cracked": "Потрескавшиеся кирпичи Крипты Меркурия",
    "block.galacticube.mercury_crypt_chiseled": "Резной кристалл Крипты Меркурия",
    "block.galacticube.io_forge_bricks": "Кирпичи Кузницы Ио",
    "block.galacticube.io_forge_cracked": "Потрескавшиеся кирпичи Кузницы Ио",
    "block.galacticube.io_forge_chiseled": "Резной блок Кузницы Ио",
    "block.galacticube.europa_temple_bricks": "Ледяные кирпичи Храма Европы",
    "block.galacticube.europa_temple_cracked": "Потрескавшиеся кирпичи Храма Европы",
    "block.galacticube.europa_temple_chiseled": "Резной блок Храма Европы",
    "block.galacticube.ganymede_fort_bricks": "Кирпичи Крепости Ганимеда",
    "block.galacticube.ganymede_fort_cracked": "Потрескавшиеся кирпичи Крепости Ганимеда",
    "block.galacticube.ganymede_fort_chiseled": "Резной блок Крепости Ганимеда",
    "block.galacticube.callisto_tomb_bricks": "Каменные кирпичи Гробницы Каллисто",
    "block.galacticube.callisto_tomb_cracked": "Потрескавшиеся кирпичи Гробницы Каллисто",
    "block.galacticube.callisto_tomb_chiseled": "Резной алтарь Гробницы Каллисто",
    "block.galacticube.enceladus_lab_bricks": "Ледяные кирпичи Лабиринта Энцелада",
    "block.galacticube.enceladus_lab_cracked": "Потрескавшиеся кирпичи Лабиринта Энцелада",
    "block.galacticube.enceladus_lab_chiseled": "Ядро гейзера Энцелада",
    "block.galacticube.titan_citadel_bricks": "Метановые кирпичи Цитадели Титана",
    "block.galacticube.titan_citadel_cracked": "Потрескавшиеся кирпичи Цитадели Титана",
    "block.galacticube.titan_citadel_chiseled": "Ядро тумана Цитадели Титана",
    # Entities
    "entity.galacticube.solar_warden": "Солнечный Страж",
    "entity.galacticube.crystal_drone": "Кристальный Дрон",
    "entity.galacticube.sulfur_colossus": "Серный Колосс",
    "entity.galacticube.sulfur_slime": "Серный Слизень",
    "entity.galacticube.cryomancer": "Криомант",
    "entity.galacticube.ice_phantom": "Ледяной Фантом",
    "entity.galacticube.magnetar": "Магнетар",
    "entity.galacticube.magnetic_golem": "Магнитный Голем",
    "entity.galacticube.ancient_keeper": "Древний Хранитель",
    "entity.galacticube.bone_guard": "Костяной Страж",
    "entity.galacticube.geyser_elemental": "Гейзерный Элементаль",
    "entity.galacticube.ice_parasite": "Ледяной Паразит",
    "entity.galacticube.methane_leviathan": "Метановый Левиафан",
    "entity.galacticube.fog_wanderer": "Туманный Скиталец",
}

def merge_lang(filename, entries):
    path = os.path.join(LANG_DIR, filename)
    with open(path, "r", encoding="utf-8") as f:
        data = json.load(f)
    updated = False
    for k, v in entries.items():
        if k not in data:
            data[k] = v
            updated = True
    if updated:
        with open(path, "w", encoding="utf-8") as f:
            json.dump(data, f, indent=2, ensure_ascii=False)
        print(f"  [lang] Updated {filename}")
    else:
        print(f"  [lang] {filename} already up to date")

print("\n=== Updating language files ===")
merge_lang("en_us.json", EN_ENTRIES)
merge_lang("ru_ru.json", RU_ENTRIES)

# ═══════════════════════════════════════
# CHECK: structure set JSON files exist
# ═══════════════════════════════════════
STRUCT_SET_DIR = os.path.join(ROOT, "src", "main", "resources", "data", "galacticube", "worldgen", "structure_set")
os.makedirs(STRUCT_SET_DIR, exist_ok=True)
needed_sets = [
    "mercury_crypt", "io_forge", "europa_temple",
    "ganymede_fort", "callisto_tomb", "enceladus_lab", "titan_citadel"
]
for name in needed_sets:
    path = os.path.join(STRUCT_SET_DIR, f"{name}.json")
    if not os.path.exists(path):
        print(f"  [WARN] Missing structure set: {name}.json")

print("\n=== All dungeon assets generated! ===")

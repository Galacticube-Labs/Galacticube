"""Generate all assets for Wave 2 dungeons:
   Block textures, blockstates, models, entity textures, and DeeDee planet blocks."""
import os, json, random
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(__file__), "..")
TEX_BLOCK = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube", "textures", "block")
TEX_ENTITY = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube", "textures", "entity")
BLOCKSTATES = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube", "blockstates")
MODELS_BLOCK = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube", "models", "block")
MODELS_ITEM = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube", "models", "item")
LANG_DIR = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube", "lang")

for d in [TEX_BLOCK, TEX_ENTITY, BLOCKSTATES, MODELS_BLOCK, MODELS_ITEM]:
    os.makedirs(d, exist_ok=True)

# ═══════════════════════════════════════
# Block texture generation
# ═══════════════════════════════════════
def noise_block(seed, base_color, var=12, size=16):
    img = Image.new("RGBA", (size, size))
    rnd = random.Random(seed)
    for y in range(size):
        for x in range(size):
            c = tuple(max(0, min(255, ch + rnd.randint(-var, var))) for ch in base_color)
            img.putpixel((x, y), c + (255,))
    return img

def brick_block(seed, base_color, mortar_color, var=10, size=16):
    img = noise_block(seed, base_color, var, size)
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed + 1000)
    # Horizontal mortar lines
    for y in [4, 8, 12]:
        for x in range(size):
            c = tuple(max(0, min(255, ch + rnd.randint(-5, 5))) for ch in mortar_color)
            d.point((x, y), fill=c + (255,))
    # Vertical mortar lines (offset per row)
    for row, offset in enumerate([0, 4, 0, 4]):
        y0 = row * 4
        for x in range(offset, size, 8):
            for dy in range(4):
                if y0 + dy < size:
                    c = tuple(max(0, min(255, ch + rnd.randint(-5, 5))) for ch in mortar_color)
                    d.point((x, y0 + dy), fill=c + (255,))
    return img

def cracked_block(seed, base_color, crack_color, var=10, size=16):
    img = brick_block(seed, base_color, (60, 60, 60), var, size)
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed + 2000)
    # Draw cracks
    cx, cy = rnd.randint(4, 12), rnd.randint(4, 12)
    for _ in range(rnd.randint(6, 12)):
        cx = max(0, min(15, cx + rnd.randint(-1, 1)))
        cy = max(0, min(15, cy + rnd.randint(-1, 1)))
        d.point((cx, cy), fill=crack_color + (255,))
    return img

def chiseled_block(seed, base_color, accent_color, var=8, size=16):
    img = noise_block(seed, base_color, var, size)
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed + 3000)
    # Border
    for i in range(size):
        for pos in [(i, 0), (i, 15), (0, i), (15, i), (i, 1), (i, 14), (1, i), (14, i)]:
            c = tuple(max(0, min(255, ch + rnd.randint(-5, 5))) for ch in accent_color)
            d.point(pos, fill=c + (255,))
    # Central symbol
    symbol_color = tuple(min(255, ch + 40) for ch in accent_color)
    for pos in [(7, 7), (8, 7), (7, 8), (8, 8), (6, 6), (9, 9), (6, 9), (9, 6)]:
        d.point(pos, fill=symbol_color + (255,))
    return img

# Block definitions: (block_id, texture_fn, seed, base, extra)
blocks = [
    # DeeDee planet
    ("deedee_stone", "noise", 9001, (20, 15, 25), 10),
    ("deedee_dust", "noise", 9002, (30, 25, 35), 8),
    # Miranda Abyss
    ("miranda_abyss_bricks", "brick", 9100, (140, 135, 145), (80, 80, 85)),
    ("miranda_abyss_cracked", "cracked", 9101, (140, 135, 145), (50, 45, 55)),
    ("miranda_abyss_chiseled", "chiseled", 9102, (160, 155, 170), (200, 200, 220)),
    # Ariel Bastion
    ("ariel_bastion_bricks", "brick", 9200, (170, 150, 200), (120, 110, 150)),
    ("ariel_bastion_cracked", "cracked", 9201, (170, 150, 200), (100, 80, 130)),
    ("ariel_bastion_chiseled", "chiseled", 9202, (200, 190, 230), (220, 220, 255)),
    # Triton Crypt
    ("triton_crypt_bricks", "brick", 9300, (80, 140, 150), (50, 100, 110)),
    ("triton_crypt_cracked", "cracked", 9301, (80, 140, 150), (30, 80, 90)),
    ("triton_crypt_chiseled", "chiseled", 9302, (100, 170, 180), (150, 220, 230)),
    # Pluto Heart
    ("pluto_heart_bricks", "brick", 9400, (140, 160, 200), (100, 120, 160)),
    ("pluto_heart_cracked", "cracked", 9401, (140, 160, 200), (80, 100, 140)),
    ("pluto_heart_chiseled", "chiseled", 9402, (180, 200, 240), (220, 200, 180)),
    # DeeDee Abyss
    ("deedee_abyss_bricks", "brick", 9500, (25, 20, 30), (15, 10, 20)),
    ("deedee_abyss_cracked", "cracked", 9501, (25, 20, 30), (10, 5, 15)),
    ("deedee_abyss_chiseled", "chiseled", 9502, (30, 25, 35), (80, 20, 20)),
]

print("Generating block textures...")
for block_id, tex_type, seed, base, extra in blocks:
    if tex_type == "noise":
        img = noise_block(seed, base, extra)
    elif tex_type == "brick":
        img = brick_block(seed, base, extra)
    elif tex_type == "cracked":
        img = cracked_block(seed, base, extra)
    elif tex_type == "chiseled":
        img = chiseled_block(seed, base, extra)
    img.save(os.path.join(TEX_BLOCK, f"{block_id}.png"))
    print(f"  [tex] {block_id}.png")

    # Blockstate
    with open(os.path.join(BLOCKSTATES, f"{block_id}.json"), "w") as f:
        json.dump({"variants": {"": {"model": f"galacticube:block/{block_id}"}}}, f, indent=2)
    # Block model
    with open(os.path.join(MODELS_BLOCK, f"{block_id}.json"), "w") as f:
        json.dump({"parent": "minecraft:block/cube_all", "textures": {"all": f"galacticube:block/{block_id}"}}, f, indent=2)
    # Item model
    with open(os.path.join(MODELS_ITEM, f"{block_id}.json"), "w") as f:
        json.dump({"parent": f"galacticube:block/{block_id}"}, f, indent=2)

# ═══════════════════════════════════════
# Entity textures (using boss model UV layout)
# ═══════════════════════════════════════
def noise_color(rnd, base, var=12):
    return tuple(max(0, min(255, c + rnd.randint(-var, var))) for c in base)

def fill_rect_noise(d, rnd, x1, y1, x2, y2, base, var=12):
    for y in range(y1, y2):
        for x in range(x1, x2):
            d.point((x, y), fill=noise_color(rnd, base, var))

def draw_box_uv(d, rnd, u, v, w, h, depth, color, var=12, eye_positions=None, eye_color=None):
    # Top
    fill_rect_noise(d, rnd, u + depth, v, u + depth + w, v + depth, color, var)
    # Bottom (darker)
    dark = tuple(max(0, c - 20) for c in color)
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
            for dx2, dy2 in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
                px, py = fx + ex + dx2, fy + ey + dy2
                if u + depth <= px < u + depth + w and v + depth <= py < v + depth + h:
                    d.point((px, py), fill=eye_color)

def gen_boss_tex(seed, body_color, arm_color, leg_color, eye_color, var=10):
    """Generate a boss texture using Infernium model UV layout (64x64)."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    # Head: 10x10x10 at uv(0,0)
    draw_box_uv(d, rnd, 0, 0, 10, 10, 10, body_color, var,
                eye_positions=[(3, 4), (4, 4), (6, 4), (7, 4)], eye_color=eye_color)
    # Body: 16x18x10 at uv(0,20)
    draw_box_uv(d, rnd, 0, 20, 16, 18, 10, body_color, var)
    # Right Arm: 7x20x7 at uv(44,0)
    draw_box_uv(d, rnd, 44, 0, 7, 20, 7, arm_color, var)
    # Left Arm: 7x20x7 at uv(44,27)
    draw_box_uv(d, rnd, 44, 27, 7, 20, 7, arm_color, var)
    # Right Leg: 7x14x7 at uv(0,48)
    draw_box_uv(d, rnd, 0, 48, 7, 14, 7, leg_color, var)
    # Left Leg: 7x14x7 at uv(28,48)
    draw_box_uv(d, rnd, 28, 48, 7, 14, 7, leg_color, var)
    return img

def gen_guard_tex(seed, body_color, arm_color, leg_color, eye_color, var=10):
    """Generate a guard texture using Zombie model UV layout (64x64)."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    # Head: 8x8x8 at uv(0,0)
    draw_box_uv(d, rnd, 0, 0, 8, 8, 8, body_color, var,
                eye_positions=[(2, 4), (3, 4), (5, 4), (6, 4)], eye_color=eye_color)
    # Body: 8x12x4 at uv(16,16)
    draw_box_uv(d, rnd, 16, 16, 8, 12, 4, body_color, var)
    # Right Arm: 4x12x4 at uv(40,16)
    draw_box_uv(d, rnd, 40, 16, 4, 12, 4, arm_color, var)
    # Left Arm: 4x12x4 at uv(32,48)
    draw_box_uv(d, rnd, 32, 48, 4, 12, 4, arm_color, var)
    # Right Leg: 4x12x4 at uv(0,16)
    draw_box_uv(d, rnd, 0, 16, 4, 12, 4, leg_color, var)
    # Left Leg: 4x12x4 at uv(16,48)
    draw_box_uv(d, rnd, 16, 48, 4, 12, 4, leg_color, var)
    return img

print("\nGenerating entity textures...")
entity_textures = [
    # Boss textures
    ("tectonic_titan", "boss", 11001, (120, 110, 100), (100, 90, 80), (80, 75, 70), (255, 200, 100, 255)),
    ("luminescent", "boss", 11002, (180, 180, 230), (170, 170, 220), (160, 160, 210), (255, 255, 200, 255)),
    ("cryogen", "boss", 11003, (60, 120, 160), (50, 110, 150), (40, 100, 140), (100, 220, 255, 255)),
    ("heart_keeper", "boss", 11004, (80, 90, 140), (70, 80, 130), (60, 70, 120), (255, 100, 150, 255)),
    ("eternal_gloom", "boss", 11005, (15, 10, 20), (12, 8, 16), (10, 6, 14), (100, 0, 0, 255)),
    # Guard textures
    ("shard_wraith", "guard", 12001, (150, 145, 155), (140, 135, 145), (130, 125, 135), (200, 200, 220, 255)),
    ("frost_sentinel", "guard", 12002, (160, 170, 210), (150, 160, 200), (140, 150, 190), (200, 220, 255, 255)),
    ("nitrogen_phantom", "guard", 12003, (80, 150, 160), (70, 140, 150), (60, 130, 140), (150, 230, 240, 255)),
    ("shadow_drifter", "guard", 12004, (40, 35, 50), (35, 30, 45), (30, 25, 40), (120, 50, 80, 255)),
    ("void_parasite", "guard", 12005, (20, 15, 25), (18, 13, 22), (15, 10, 18), (80, 0, 0, 255)),
]

for name, etype, seed, body, arm, leg, eye in entity_textures:
    if etype == "boss":
        img = gen_boss_tex(seed, body, arm, leg, eye)
    else:
        img = gen_guard_tex(seed, body, arm, leg, eye)
    img.save(os.path.join(TEX_ENTITY, f"{name}.png"))
    print(f"  [entity] {name}.png")

# ═══════════════════════════════════════
# Update language files
# ═══════════════════════════════════════
print("\nUpdating language files...")

new_en = {
    "block.galacticube.deedee_stone": "DeeDee Stone",
    "block.galacticube.deedee_dust": "DeeDee Dust",
    "block.galacticube.miranda_abyss_bricks": "Miranda Abyss Bricks",
    "block.galacticube.miranda_abyss_cracked": "Cracked Miranda Abyss Bricks",
    "block.galacticube.miranda_abyss_chiseled": "Chiseled Miranda Abyss Block",
    "block.galacticube.ariel_bastion_bricks": "Ariel Bastion Ice Bricks",
    "block.galacticube.ariel_bastion_cracked": "Cracked Ariel Bastion Bricks",
    "block.galacticube.ariel_bastion_chiseled": "Chiseled Ariel Radiant Block",
    "block.galacticube.triton_crypt_bricks": "Triton Crypt Nitrogen Bricks",
    "block.galacticube.triton_crypt_cracked": "Cracked Triton Crypt Bricks",
    "block.galacticube.triton_crypt_chiseled": "Chiseled Triton Crypt Core",
    "block.galacticube.pluto_heart_bricks": "Pluto Heart Bricks",
    "block.galacticube.pluto_heart_cracked": "Cracked Pluto Heart Bricks",
    "block.galacticube.pluto_heart_chiseled": "Chiseled Pluto Heart Core",
    "block.galacticube.deedee_abyss_bricks": "DeeDee Abyss Bricks",
    "block.galacticube.deedee_abyss_cracked": "Cracked DeeDee Abyss Bricks",
    "block.galacticube.deedee_abyss_chiseled": "Chiseled DeeDee Void Core",
    "entity.galacticube.tectonic_titan": "Tectonic Titan",
    "entity.galacticube.shard_wraith": "Shard Wraith",
    "entity.galacticube.luminescent": "Luminescent",
    "entity.galacticube.frost_sentinel": "Frost Sentinel",
    "entity.galacticube.cryogen": "Cryogen",
    "entity.galacticube.nitrogen_phantom": "Nitrogen Phantom",
    "entity.galacticube.heart_keeper": "Heart Keeper",
    "entity.galacticube.shadow_drifter": "Shadow Drifter",
    "entity.galacticube.eternal_gloom": "Eternal Gloom",
    "entity.galacticube.void_parasite": "Void Parasite",
}

new_ru = {
    "block.galacticube.deedee_stone": "Камень ДиДи",
    "block.galacticube.deedee_dust": "Пыль ДиДи",
    "block.galacticube.miranda_abyss_bricks": "Кирпичи Бездны Миранды",
    "block.galacticube.miranda_abyss_cracked": "Потрескавшиеся кирпичи Бездны Миранды",
    "block.galacticube.miranda_abyss_chiseled": "Резной блок Бездны Миранды",
    "block.galacticube.ariel_bastion_bricks": "Ледяные кирпичи Бастиона Ариэля",
    "block.galacticube.ariel_bastion_cracked": "Потрескавшиеся кирпичи Бастиона Ариэля",
    "block.galacticube.ariel_bastion_chiseled": "Сияющий блок Бастиона Ариэля",
    "block.galacticube.triton_crypt_bricks": "Азотные кирпичи Склепа Тритона",
    "block.galacticube.triton_crypt_cracked": "Потрескавшиеся кирпичи Склепа Тритона",
    "block.galacticube.triton_crypt_chiseled": "Ядро Склепа Тритона",
    "block.galacticube.pluto_heart_bricks": "Кирпичи Сердца Плутона",
    "block.galacticube.pluto_heart_cracked": "Потрескавшиеся кирпичи Сердца Плутона",
    "block.galacticube.pluto_heart_chiseled": "Ядро Сердца Плутона",
    "block.galacticube.deedee_abyss_bricks": "Кирпичи Бездны ДиДи",
    "block.galacticube.deedee_abyss_cracked": "Потрескавшиеся кирпичи Бездны ДиДи",
    "block.galacticube.deedee_abyss_chiseled": "Ядро Пустоты ДиДи",
    "entity.galacticube.tectonic_titan": "Тектонический Титан",
    "entity.galacticube.shard_wraith": "Обломочный Призрак",
    "entity.galacticube.luminescent": "Люминесцент",
    "entity.galacticube.frost_sentinel": "Ледяной Страж",
    "entity.galacticube.cryogen": "Криоген",
    "entity.galacticube.nitrogen_phantom": "Азотный Фантом",
    "entity.galacticube.heart_keeper": "Хранитель Сердца",
    "entity.galacticube.shadow_drifter": "Теневой Скиталец",
    "entity.galacticube.eternal_gloom": "Вечный Мрак",
    "entity.galacticube.void_parasite": "Пустотный Паразит",
}

for lang_file, new_entries in [("en_us.json", new_en), ("ru_ru.json", new_ru)]:
    path = os.path.join(LANG_DIR, lang_file)
    with open(path, "r", encoding="utf-8") as f:
        data = json.load(f)
    data.update(new_entries)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
    print(f"  [lang] {lang_file} updated with {len(new_entries)} entries")

print("\nAll Wave 2 dungeon assets generated!")

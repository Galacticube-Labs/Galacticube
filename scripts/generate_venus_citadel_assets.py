"""
Generate Venus Citadel textures + JSON assets
"""
import os, random, json
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(__file__), "..")
TEX_BLOCK = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube", "textures", "block")
TEX_ENTITY = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube", "textures", "entity")
BS = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube", "blockstates")
MB = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube", "models", "block")
MI = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube", "models", "item")

for d in [TEX_BLOCK, TEX_ENTITY, BS, MB, MI]:
    os.makedirs(d, exist_ok=True)

def noise(rnd, base, var=15):
    return tuple(max(0, min(255, c + rnd.randint(-var, var))) for c in base)

def fill_noise(img, rnd, base, var=12):
    d = ImageDraw.Draw(img)
    for y in range(img.height):
        for x in range(img.width):
            d.point((x, y), fill=noise(rnd, base, var))
    return img

# ════════════════════════
# BLOCK TEXTURES
# ════════════════════════
def gen_obsidian():
    img = Image.new("RGBA", (16, 16))
    rnd = random.Random(9001)
    base = (25, 15, 30)
    fill_noise(img, rnd, base, 8)
    d = ImageDraw.Draw(img)
    # Subtle lava veins
    for _ in range(3):
        sx, sy = rnd.randint(0, 15), rnd.randint(0, 15)
        for i in range(rnd.randint(3, 6)):
            nx = min(15, max(0, sx + rnd.randint(-1, 1)))
            ny = min(15, max(0, sy + rnd.randint(0, 1)))
            d.point((nx, ny), fill=(180 + rnd.randint(0, 60), 60 + rnd.randint(0, 30), 10, 200))
            sx, sy = nx, ny
    return img

def gen_bricks():
    img = Image.new("RGBA", (16, 16))
    rnd = random.Random(9002)
    base = (90, 35, 25)
    fill_noise(img, rnd, base, 10)
    d = ImageDraw.Draw(img)
    mortar = (45, 20, 15)
    # Horizontal lines
    for y in [0, 4, 8, 12]:
        for x in range(16):
            d.point((x, y), fill=noise(rnd, mortar, 5))
    # Vertical lines (staggered)
    for row, off in enumerate([0, 4]):
        y0 = row * 4 + 1
        for x in range(off, 16, 8):
            for dy in range(4):
                if y0 + dy < 16:
                    d.point((x, y0 + dy), fill=noise(rnd, mortar, 5))
    return img

def gen_bricks_cracked():
    img = gen_bricks()
    rnd = random.Random(9003)
    d = ImageDraw.Draw(img)
    # Cracks
    for _ in range(5):
        cx, cy = rnd.randint(2, 13), rnd.randint(2, 13)
        for i in range(rnd.randint(3, 7)):
            nx = min(15, max(0, cx + rnd.randint(-1, 1)))
            ny = min(15, max(0, cy + rnd.randint(-1, 1)))
            d.point((nx, ny), fill=(20, 10, 5))
            cx, cy = nx, ny
    return img

def gen_chiseled():
    img = Image.new("RGBA", (16, 16))
    rnd = random.Random(9004)
    base = (70, 30, 20)
    fill_noise(img, rnd, base, 8)
    d = ImageDraw.Draw(img)
    # Border
    for i in range(16):
        for p in [(i, 0), (i, 15), (0, i), (15, i)]:
            d.point(p, fill=noise(rnd, (50, 20, 15), 5))
        for p in [(i, 1), (i, 14), (1, i), (14, i)]:
            d.point(p, fill=noise(rnd, (110, 50, 30), 5))
    # Flame symbol in center
    flame = [(7, 5), (8, 5), (6, 6), (7, 6), (8, 6), (9, 6),
             (6, 7), (7, 7), (8, 7), (9, 7),
             (7, 8), (8, 8), (7, 9), (8, 9),
             (7, 10), (8, 10), (8, 11)]
    for px, py in flame:
        d.point((px, py), fill=(255, 120 + rnd.randint(0, 60), 20, 255))
    # Glow center
    d.point((7, 7), fill=(255, 220, 80))
    d.point((8, 7), fill=(255, 220, 80))
    return img

def gen_basalt():
    img = Image.new("RGBA", (16, 16))
    rnd = random.Random(9005)
    base = (60, 55, 55)
    fill_noise(img, rnd, base, 10)
    d = ImageDraw.Draw(img)
    # Columnar texture lines
    for x in [3, 7, 11]:
        for y in range(16):
            if rnd.random() < 0.7:
                d.point((x, y), fill=noise(rnd, (40, 38, 38), 5))
    return img

# Save block textures
blocks = {
    "venus_citadel_obsidian": gen_obsidian,
    "venus_citadel_bricks": gen_bricks,
    "venus_citadel_bricks_cracked": gen_bricks_cracked,
    "venus_citadel_chiseled": gen_chiseled,
    "venus_citadel_basalt": gen_basalt,
}
for name, fn in blocks.items():
    fn().save(os.path.join(TEX_BLOCK, f"{name}.png"))
    print(f"  [block tex] {name}.png")
    # blockstate
    with open(os.path.join(BS, f"{name}.json"), "w") as f:
        json.dump({"variants": {"": {"model": f"galacticube:block/{name}"}}}, f, indent=2)
    # block model
    with open(os.path.join(MB, f"{name}.json"), "w") as f:
        json.dump({"parent": "minecraft:block/cube_all", "textures": {"all": f"galacticube:block/{name}"}}, f, indent=2)
    # item model
    with open(os.path.join(MI, f"{name}.json"), "w") as f:
        json.dump({"parent": f"galacticube:block/{name}"}, f, indent=2)

# ════════════════════════
# ENTITY TEXTURES
# ════════════════════════
def gen_infernium():
    """64x64 entity texture — lava titan."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(9010)
    body_dark = (40, 20, 25)
    body_hot = (160, 50, 15)
    lava = (255, 140, 30)

    # Head (10x10x10) — uv 0,0
    for y in range(10):
        for x in range(30):
            c = noise(rnd, body_dark, 12) if rnd.random() > 0.15 else noise(rnd, body_hot, 20)
            d.point((x, y), fill=c)
    # Eyes
    d.rectangle((10, 5, 12, 7), fill=(255, 200, 50))
    d.rectangle((17, 5, 19, 7), fill=(255, 200, 50))
    d.point((11, 6), fill=(255, 255, 100))
    d.point((18, 6), fill=(255, 255, 100))

    # Body (16x18x10) — uv 0,20
    for y in range(20, 48):
        for x in range(42):
            if rnd.random() < 0.2:
                c = noise(rnd, lava, 25)
            else:
                c = noise(rnd, body_dark, 10)
            d.point((x, y), fill=c)
    # Lava cracks on body
    for _ in range(6):
        sx = rnd.randint(1, 40)
        sy = rnd.randint(21, 46)
        for i in range(rnd.randint(2, 5)):
            d.point((min(41, max(0, sx)), min(47, max(20, sy))), fill=noise(rnd, lava, 15))
            sx += rnd.randint(-1, 1)
            sy += rnd.randint(0, 1)

    # Arms (7x20x7) — uv 44,0 and 44,27
    for region_y, base_y in [(0, 0), (27, 27)]:
        for y in range(20):
            for x in range(21):
                c = noise(rnd, body_dark, 10) if rnd.random() > 0.1 else noise(rnd, body_hot, 15)
                d.point((44 + x, base_y + y), fill=c if 44 + x < 64 else c)

    # Legs (7x14x7) — uv 0,48 and 28,48
    for base_x in [0, 28]:
        for y in range(48, 62):
            for x in range(21):
                if base_x + x < 64:
                    c = noise(rnd, body_dark, 8) if rnd.random() > 0.08 else noise(rnd, (200, 60, 10), 20)
                    d.point((base_x + x, y), fill=c)

    return img

def gen_ash_wanderer():
    """64x64 entity texture — ashy ghostly humanoid."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(9020)
    ash = (85, 80, 75)
    dark_ash = (50, 48, 45)
    ember = (200, 90, 30)

    # Head (8x8x8) at uv 0,0
    for y in range(16):
        for x in range(32):
            d.point((x, y), fill=noise(rnd, ash, 10))
    # Dark eyes
    d.rectangle((10, 10, 11, 11), fill=(30, 10, 5))
    d.rectangle((14, 10, 15, 11), fill=(30, 10, 5))
    # Ember glow in eyes
    d.point((10, 10), fill=ember)
    d.point((14, 10), fill=ember)

    # Body (8x12x4) at uv 16,16
    for y in range(16, 32):
        for x in range(16, 40):
            c = noise(rnd, dark_ash, 8) if rnd.random() > 0.05 else noise(rnd, ember, 15)
            d.point((x, y), fill=c)

    # Arms (4x12x4) at uv 40,16 and 32,48
    for bx in [40, 32]:
        for y in range(16, 32):
            for x in range(bx, min(bx + 16, 64)):
                d.point((x, y if bx == 40 else y + 32), fill=noise(rnd, ash, 8))

    # Legs (4x12x4) at uv 0,16 and 16,48
    for bx in [0, 16]:
        for y in range(16, 32):
            for x in range(bx, bx + 16):
                d.point((x, y if bx == 0 else y + 32), fill=noise(rnd, dark_ash, 8))

    # Ash particle spots
    for _ in range(30):
        px, py = rnd.randint(0, 63), rnd.randint(0, 63)
        if img.getpixel((px, py))[3] > 0:
            d.point((px, py), fill=noise(rnd, (100, 95, 88), 5))

    return img

gen_infernium().save(os.path.join(TEX_ENTITY, "infernium.png"))
print("  [entity tex] infernium.png")
gen_ash_wanderer().save(os.path.join(TEX_ENTITY, "ash_wanderer.png"))
print("  [entity tex] ash_wanderer.png")

print("\nAll Venus Citadel assets generated!")

#!/usr/bin/env python3
"""
Generate all assets for the Mars Pyramid (Янинская Пирамида):
  - Block textures: pyramid sandstone, bricks, cracked bricks, chiseled, pillar
  - Entity textures: sand_golem (64x64), mummy (64x64)
  - Block models, blockstates, item models (JSON)

Run from project root:
    python scripts/generate_mars_pyramid_assets.py
"""

from __future__ import annotations

import os
import random
import json
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BLOCK_TEX = os.path.join(ROOT, "src/main/resources/assets/galacticube/textures/block")
ENTITY_TEX = os.path.join(ROOT, "src/main/resources/assets/galacticube/textures/entity")
BLOCKSTATES = os.path.join(ROOT, "src/main/resources/assets/galacticube/blockstates")
BLOCK_MODELS = os.path.join(ROOT, "src/main/resources/assets/galacticube/models/block")
ITEM_MODELS = os.path.join(ROOT, "src/main/resources/assets/galacticube/models/item")


def clamp(v: int) -> int:
    return max(0, min(255, v))


def save_img(path: str, img: Image.Image) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print(f"  [OK] {os.path.relpath(path, ROOT)}")


def save_json(path: str, data: dict) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(data, f, indent=2)
    print(f"  [OK] {os.path.relpath(path, ROOT)}")


def noise_color(rnd: random.Random, base: tuple, spread: int = 10) -> tuple:
    return tuple(clamp(c + rnd.randint(-spread, spread)) for c in base) + (255,)


# ═══════════════════════════════════════════════════════════════════
# BLOCK TEXTURES (16×16)
# ═══════════════════════════════════════════════════════════════════

def gen_pyramid_sandstone():
    """Mars pyramid sandstone - orangey-red sandy blocks with subtle layers."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(9001)
    base = (180, 120, 70)  # Mars-orange sandstone
    dark = (140, 90, 55)
    
    for y in range(16):
        for x in range(16):
            if y % 4 == 0:
                c = noise_color(rnd, dark, 8)
            else:
                c = noise_color(rnd, base, 12)
            img.putpixel((x, y), c)
    
    # Subtle horizontal layering
    for y in [3, 7, 11, 15]:
        for x in range(16):
            if rnd.random() < 0.6:
                r, g, b, a = img.getpixel((x, y))
                img.putpixel((x, y), (clamp(r - 15), clamp(g - 10), clamp(b - 8), 255))
    
    save_img(os.path.join(BLOCK_TEX, "mars_pyramid_sandstone.png"), img)


def gen_pyramid_bricks():
    """Mars pyramid bricks - orange bricks with mortar lines."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(9002)
    brick = (175, 110, 65)
    mortar = (110, 75, 50)
    
    for y in range(16):
        for x in range(16):
            is_mortar = False
            # Horizontal mortar lines
            if y % 4 == 0:
                is_mortar = True
            # Vertical mortar lines (offset every other row)
            row = y // 4
            offset = 4 if row % 2 == 1 else 0
            if (x + offset) % 8 == 0 and y % 4 != 0:
                is_mortar = True
            
            if is_mortar:
                c = noise_color(rnd, mortar, 6)
            else:
                c = noise_color(rnd, brick, 10)
            img.putpixel((x, y), c)
    
    save_img(os.path.join(BLOCK_TEX, "mars_pyramid_bricks.png"), img)


def gen_pyramid_bricks_cracked():
    """Cracked version of pyramid bricks - with dark crack lines."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(9003)
    brick = (165, 100, 58)
    mortar = (100, 65, 42)
    crack = (60, 40, 25)
    
    for y in range(16):
        for x in range(16):
            is_mortar = False
            if y % 4 == 0:
                is_mortar = True
            row = y // 4
            offset = 4 if row % 2 == 1 else 0
            if (x + offset) % 8 == 0 and y % 4 != 0:
                is_mortar = True
            
            if is_mortar:
                c = noise_color(rnd, mortar, 6)
            else:
                c = noise_color(rnd, brick, 12)
            img.putpixel((x, y), c)
    
    # Draw cracks
    d = ImageDraw.Draw(img)
    d.line([(3, 2), (5, 5), (4, 8), (6, 11)], fill=crack + (255,), width=1)
    d.line([(10, 1), (9, 4), (11, 7), (10, 10)], fill=crack + (255,), width=1)
    d.line([(7, 12), (9, 14)], fill=crack + (255,), width=1)
    
    save_img(os.path.join(BLOCK_TEX, "mars_pyramid_bricks_cracked.png"), img)


def gen_pyramid_chiseled():
    """Chiseled pyramid block - with hieroglyph-like pattern."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(9004)
    base = (185, 125, 75)
    border = (130, 85, 55)
    carving = (100, 65, 40)
    
    # Fill base
    for y in range(16):
        for x in range(16):
            c = noise_color(rnd, base, 8)
            img.putpixel((x, y), c)
    
    d = ImageDraw.Draw(img)
    # Border frame
    d.rectangle([0, 0, 15, 15], outline=border + (255,))
    d.rectangle([1, 1, 14, 14], outline=border + (255,))
    
    # Hieroglyph eye symbol (simple geometric)
    # Eye outline
    d.ellipse([4, 5, 11, 10], outline=carving + (255,))
    # Pupil
    d.point((7, 7), fill=carving + (255,))
    d.point((8, 7), fill=carving + (255,))
    d.point((7, 8), fill=carving + (255,))
    d.point((8, 8), fill=carving + (255,))
    # Lines above and below (decorative)
    d.line([(3, 3), (12, 3)], fill=carving + (255,))
    d.line([(3, 12), (12, 12)], fill=carving + (255,))
    # Small triangles
    d.line([(5, 12), (7, 14)], fill=carving + (255,))
    d.line([(7, 14), (9, 12)], fill=carving + (255,))
    
    save_img(os.path.join(BLOCK_TEX, "mars_pyramid_chiseled.png"), img)


def gen_pyramid_pillar():
    """Pyramid pillar - vertical lines with ornamental detail."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(9005)
    base = (190, 130, 80)
    groove = (130, 85, 55)
    highlight = (210, 155, 100)
    
    for y in range(16):
        for x in range(16):
            # Vertical grooves
            if x in [0, 5, 10, 15]:
                c = noise_color(rnd, groove, 6)
            elif x in [1, 6, 11]:
                c = noise_color(rnd, highlight, 8)
            else:
                c = noise_color(rnd, base, 10)
            img.putpixel((x, y), c)
    
    # Horizontal bands at top and bottom
    d = ImageDraw.Draw(img)
    for x in range(16):
        d.point((x, 0), fill=groove + (255,))
        d.point((x, 15), fill=groove + (255,))
    
    save_img(os.path.join(BLOCK_TEX, "mars_pyramid_pillar.png"), img)


# ═══════════════════════════════════════════════════════════════════
# ENTITY TEXTURES (64×64)
# ═══════════════════════════════════════════════════════════════════

def gen_sand_golem_texture():
    """Sand Golem boss entity texture (64×64).
    Large golem made of Mars sandstone with glowing eyes.
    Uses standard player-model UV layout but scaled for a bigger entity.
    """
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    rnd = random.Random(9100)
    
    # Colors
    body_base = (170, 115, 65)     # Sandy orange-brown
    body_dark = (130, 85, 50)      # Darker shade
    body_light = (195, 140, 85)    # Lighter shade
    eye_glow = (255, 200, 50)      # Glowing amber eyes
    crack_color = (90, 55, 30)     # Dark cracks
    rune_color = (220, 160, 40)    # Glowing runes
    
    def fill_area(x1, y1, x2, y2, base_color, spread=12):
        for y in range(y1, y2):
            for x in range(x1, x2):
                if 0 <= x < 64 and 0 <= y < 64:
                    c = noise_color(rnd, base_color, spread)
                    img.putpixel((x, y), c)
    
    # HEAD (8x8x8 box) - UV at (0,0) to (32,16)
    # Top face (8,0)-(16,8)
    fill_area(8, 0, 16, 8, body_light, 8)
    # Bottom face (16,0)-(24,8)
    fill_area(16, 0, 24, 8, body_dark, 8)
    # Front face (8,8)-(16,16)
    fill_area(8, 8, 16, 16, body_base, 10)
    # Right face (0,8)-(8,16)
    fill_area(0, 8, 8, 16, body_dark, 10)
    # Left face (16,8)-(24,16)
    fill_area(16, 8, 24, 16, body_dark, 10)
    # Back face (24,8)-(32,16)
    fill_area(24, 8, 32, 16, body_base, 10)
    
    # Glowing eyes on front face (8,8)-(16,16)
    # Eyes at relative (2,3) and (5,3), each 2x1
    for dx, dy in [(10, 11), (11, 11), (13, 11), (14, 11)]:
        img.putpixel((dx, dy), eye_glow + (255,))
    for dx, dy in [(10, 12), (11, 12), (13, 12), (14, 12)]:
        img.putpixel((dx, dy), (clamp(eye_glow[0]-30), clamp(eye_glow[1]-20), eye_glow[2], 255))
    
    # BODY/TORSO (8x12x4 box) - UV at (16,16) to (40,32)
    # Front (20,20)-(28,32)
    fill_area(20, 20, 28, 32, body_base, 10)
    # Right (16,20)-(20,32)
    fill_area(16, 20, 20, 32, body_dark, 10)
    # Left (28,20)-(32,32)
    fill_area(28, 20, 32, 32, body_dark, 10)
    # Back (32,20)-(40,32)
    fill_area(32, 20, 40, 32, body_base, 10)
    # Top (20,16)-(28,20)
    fill_area(20, 16, 28, 20, body_light, 8)
    # Bottom (28,16)-(36,20)
    fill_area(28, 16, 36, 20, body_dark, 8)
    
    # Rune marks on torso front
    d = ImageDraw.Draw(img)
    d.point((23, 23), fill=rune_color + (255,))
    d.point((24, 22), fill=rune_color + (255,))
    d.point((25, 23), fill=rune_color + (255,))
    d.point((24, 24), fill=rune_color + (255,))
    d.point((23, 26), fill=rune_color + (255,))
    d.point((25, 26), fill=rune_color + (255,))
    d.point((24, 27), fill=rune_color + (255,))
    d.point((24, 29), fill=rune_color + (255,))
    
    # RIGHT ARM (4x12x4 box) - UV at (40,16) to (56,32)
    fill_area(40, 20, 44, 32, body_base, 10)  # Front
    fill_area(44, 20, 48, 32, body_dark, 10)   # Right inner
    fill_area(48, 20, 52, 32, body_base, 10)   # Back
    fill_area(52, 20, 56, 32, body_dark, 10)   # Left outer
    fill_area(44, 16, 48, 20, body_light, 8)   # Top
    fill_area(48, 16, 52, 20, body_dark, 8)    # Bottom
    
    # LEFT ARM (4x12x4 box) - UV at (32,48) to (48,64)
    fill_area(32, 52, 36, 64, body_base, 10)
    fill_area(36, 52, 40, 64, body_dark, 10)
    fill_area(40, 52, 44, 64, body_base, 10)
    fill_area(44, 52, 48, 64, body_dark, 10)
    fill_area(36, 48, 40, 52, body_light, 8)
    fill_area(40, 48, 44, 52, body_dark, 8)
    
    # RIGHT LEG (4x12x4 box) - UV at (0,16) to (16,32)
    fill_area(0, 20, 4, 32, body_dark, 10)
    fill_area(4, 20, 8, 32, body_base, 10)
    fill_area(8, 20, 12, 32, body_dark, 10)
    fill_area(12, 20, 16, 32, body_base, 10)
    fill_area(4, 16, 8, 20, body_light, 8)
    fill_area(8, 16, 12, 20, body_dark, 8)
    
    # LEFT LEG (4x12x4 box) - UV at (16,48) to (32,64)
    fill_area(16, 52, 20, 64, body_dark, 10)
    fill_area(20, 52, 24, 64, body_base, 10)
    fill_area(24, 52, 28, 64, body_dark, 10)
    fill_area(28, 52, 32, 64, body_base, 10)
    fill_area(20, 48, 24, 52, body_light, 8)
    fill_area(24, 48, 28, 52, body_dark, 8)
    
    # Add crack details across body
    crack_points = [
        (21, 22), (22, 23), (22, 24),
        (26, 25), (27, 26), (27, 27),
        (41, 23), (42, 24), (42, 25),
        (5, 22), (5, 23), (6, 24),
    ]
    for px, py in crack_points:
        if 0 <= px < 64 and 0 <= py < 64:
            img.putpixel((px, py), crack_color + (255,))
    
    save_img(os.path.join(ENTITY_TEX, "sand_golem.png"), img)


def gen_mummy_texture():
    """Mummy entity texture (64×64).
    Wrapped in tattered bandages with exposed dark skin underneath.
    Uses standard player/zombie UV layout.
    """
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    rnd = random.Random(9200)
    
    # Colors
    bandage = (200, 185, 155)       # Dirty white/beige bandages
    bandage_dark = (160, 145, 120)  # Shadow on bandages
    skin = (80, 60, 45)             # Dried dark skin
    eye_color = (180, 150, 30)      # Dim amber eyes
    
    def fill_area(x1, y1, x2, y2, base_color, spread=10):
        for y in range(y1, y2):
            for x in range(x1, x2):
                if 0 <= x < 64 and 0 <= y < 64:
                    # Alternating bandage/skin pattern
                    is_bandage = ((x + y) % 3 != 0) or rnd.random() > 0.3
                    if is_bandage:
                        c = noise_color(rnd, base_color, spread)
                    else:
                        c = noise_color(rnd, skin, 8)
                    img.putpixel((x, y), c)
    
    # HEAD - UV standard positions
    fill_area(8, 0, 16, 8, bandage, 8)      # Top
    fill_area(16, 0, 24, 8, bandage_dark, 8) # Bottom
    fill_area(8, 8, 16, 16, bandage, 10)     # Front
    fill_area(0, 8, 8, 16, bandage_dark, 10) # Right
    fill_area(16, 8, 24, 16, bandage_dark, 10) # Left
    fill_area(24, 8, 32, 16, bandage, 10)    # Back
    
    # Eyes on front face
    img.putpixel((10, 11), eye_color + (255,))
    img.putpixel((11, 11), eye_color + (255,))
    img.putpixel((13, 11), eye_color + (255,))
    img.putpixel((14, 11), eye_color + (255,))
    # Dark skin around eyes
    for px in [9, 12, 15]:
        img.putpixel((px, 11), skin + (255,))
    
    # Mouth area - exposed skin
    for px in range(10, 15):
        img.putpixel((px, 13), skin + (255,))
        img.putpixel((px, 14), noise_color(rnd, skin, 5))
    
    # BODY
    fill_area(20, 20, 28, 32, bandage, 10)   # Front
    fill_area(16, 20, 20, 32, bandage_dark, 10)
    fill_area(28, 20, 32, 32, bandage_dark, 10)
    fill_area(32, 20, 40, 32, bandage, 10)   # Back
    fill_area(20, 16, 28, 20, bandage, 8)
    fill_area(28, 16, 36, 20, bandage_dark, 8)
    
    # RIGHT ARM
    fill_area(40, 20, 44, 32, bandage, 10)
    fill_area(44, 20, 48, 32, bandage_dark, 10)
    fill_area(48, 20, 52, 32, bandage, 10)
    fill_area(52, 20, 56, 32, bandage_dark, 10)
    fill_area(44, 16, 48, 20, bandage, 8)
    fill_area(48, 16, 52, 20, bandage_dark, 8)
    
    # LEFT ARM
    fill_area(32, 52, 36, 64, bandage, 10)
    fill_area(36, 52, 40, 64, bandage_dark, 10)
    fill_area(40, 52, 44, 64, bandage, 10)
    fill_area(44, 52, 48, 64, bandage_dark, 10)
    fill_area(36, 48, 40, 52, bandage, 8)
    fill_area(40, 48, 44, 52, bandage_dark, 8)
    
    # RIGHT LEG
    fill_area(0, 20, 4, 32, bandage_dark, 10)
    fill_area(4, 20, 8, 32, bandage, 10)
    fill_area(8, 20, 12, 32, bandage_dark, 10)
    fill_area(12, 20, 16, 32, bandage, 10)
    fill_area(4, 16, 8, 20, bandage, 8)
    fill_area(8, 16, 12, 20, bandage_dark, 8)
    
    # LEFT LEG
    fill_area(16, 52, 20, 64, bandage_dark, 10)
    fill_area(20, 52, 24, 64, bandage, 10)
    fill_area(24, 52, 28, 64, bandage_dark, 10)
    fill_area(28, 52, 32, 64, bandage, 10)
    fill_area(20, 48, 24, 52, bandage, 8)
    fill_area(24, 48, 28, 52, bandage_dark, 8)
    
    # Add some tattered bandage ends (loose strands) on arms
    d = ImageDraw.Draw(img)
    # Right arm trailing bandage
    d.line([(41, 31), (40, 32)], fill=bandage + (200,))
    d.line([(43, 31), (44, 33)], fill=bandage_dark + (200,))
    # Left arm trailing bandage
    d.line([(33, 63), (32, 64)], fill=bandage + (200,))
    d.line([(35, 63), (36, 64)], fill=bandage_dark + (200,))
    
    save_img(os.path.join(ENTITY_TEX, "mummy.png"), img)


# ═══════════════════════════════════════════════════════════════════
# BLOCK MODELS / BLOCKSTATES / ITEM MODELS (JSON)
# ═══════════════════════════════════════════════════════════════════

PYRAMID_BLOCKS = [
    "mars_pyramid_sandstone",
    "mars_pyramid_bricks",
    "mars_pyramid_bricks_cracked",
    "mars_pyramid_chiseled",
    "mars_pyramid_pillar",
]


def gen_block_json():
    for name in PYRAMID_BLOCKS:
        # Blockstate
        save_json(os.path.join(BLOCKSTATES, f"{name}.json"), {
            "variants": {
                "": {"model": f"galacticube:block/{name}"}
            }
        })
        
        # Block model
        if name == "mars_pyramid_pillar":
            # Pillar uses column model (top/side textures could differ, but keep simple)
            save_json(os.path.join(BLOCK_MODELS, f"{name}.json"), {
                "parent": "minecraft:block/cube_column",
                "textures": {
                    "end": f"galacticube:block/{name}",
                    "side": f"galacticube:block/{name}"
                }
            })
        else:
            save_json(os.path.join(BLOCK_MODELS, f"{name}.json"), {
                "parent": "minecraft:block/cube_all",
                "textures": {
                    "all": f"galacticube:block/{name}"
                }
            })
        
        # Item model
        save_json(os.path.join(ITEM_MODELS, f"{name}.json"), {
            "parent": f"galacticube:block/{name}"
        })


# ═══════════════════════════════════════════════════════════════════
# MAIN
# ═══════════════════════════════════════════════════════════════════

def main():
    print("=== Generating Mars Pyramid Assets ===")
    print()
    
    print("--- Block Textures ---")
    gen_pyramid_sandstone()
    gen_pyramid_bricks()
    gen_pyramid_bricks_cracked()
    gen_pyramid_chiseled()
    gen_pyramid_pillar()
    print()
    
    print("--- Entity Textures ---")
    gen_sand_golem_texture()
    gen_mummy_texture()
    print()
    
    print("--- Block JSON (models/states) ---")
    gen_block_json()
    print()
    
    print("=== Done! ===")


if __name__ == "__main__":
    main()

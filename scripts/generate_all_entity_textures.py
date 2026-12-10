#!/usr/bin/env python3
"""
Generate ALL custom entity + item textures for Galacticube 2:
  1. battery.png              (16x16 item)
  2. oxygen_tank.png          (16x16 item)
  3. space suit items          (space_helmet/plate/legs/boots, 16x16)
  4. space suit armor layers   (space_layer_1/2, 64x32)
  5. lunar_guardian.png        (64x64 entity — zombie-based skin)
  6. lunar_boss.png            (64x64 entity — player-based skin)
  7. lunar iron armor layers   (lunar_iron_layer_1/2, 64x32) — refresh

Run from the project root:
    python scripts/generate_all_entity_textures.py
"""

from __future__ import annotations

import os
import random
from PIL import Image, ImageDraw

# ── paths ──
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ITEM   = os.path.join(ROOT, "src/main/resources/assets/galacticube/textures/item")
ENTITY = os.path.join(ROOT, "src/main/resources/assets/galacticube/textures/entity")
ARMOR  = os.path.join(ROOT, "src/main/resources/assets/galacticube/textures/models/armor")


def clamp(v: int) -> int:
    return max(0, min(255, v))


def save(path: str, img: Image.Image) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("  [OK]", os.path.relpath(path, ROOT))


def noise(rnd: random.Random, base: tuple[int, int, int], spread: int = 12) -> tuple[int, int, int, int]:
    return (
        clamp(base[0] + rnd.randint(-spread, spread)),
        clamp(base[1] + rnd.randint(-spread, spread)),
        clamp(base[2] + rnd.randint(-spread, spread)),
        255,
    )


# ═══════════════════════════════════════════════════════════
# 1. Battery (16×16)
# ═══════════════════════════════════════════════════════════
def gen_battery() -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(7001)

    # Main body — dark grey metallic
    body = (70, 75, 82)
    body_light = (95, 100, 110)
    body_dark = (50, 55, 60)
    terminal = (200, 190, 60)   # gold terminal on top
    terminal_dark = (160, 150, 40)
    indicator = (60, 220, 80)   # green charge LED
    label_col = (180, 60, 40)   # red label stripe

    # Terminal (top nub)
    d.rectangle([6, 1, 9, 2], fill=terminal)
    d.rectangle([7, 1, 8, 1], fill=terminal_dark)

    # Body
    d.rectangle([4, 3, 11, 14], fill=body)
    # Left highlight edge
    d.line([(4, 3), (4, 14)], fill=body_light)
    # Right shadow edge
    d.line([(11, 3), (11, 14)], fill=body_dark)
    # Top edge
    d.line([(4, 3), (11, 3)], fill=body_light)
    # Bottom edge
    d.line([(4, 14), (11, 14)], fill=body_dark)

    # Inner shading / texture noise
    for y in range(4, 14):
        for x in range(5, 11):
            img.putpixel((x, y), noise(rnd, body, 6))

    # Horizontal label stripe (red)
    d.rectangle([5, 7, 10, 9], fill=label_col)
    # Lightning bolt on label
    d.point((7, 7), fill=(255, 230, 60, 255))
    d.point((8, 8), fill=(255, 230, 60, 255))
    d.point((7, 9), fill=(255, 230, 60, 255))

    # LED indicator
    d.rectangle([5, 11, 6, 12], fill=indicator)

    # Bottom metal cap
    d.rectangle([5, 13, 10, 14], fill=(55, 58, 65, 255))

    return img


# ═══════════════════════════════════════════════════════════
# 2. Oxygen Tank (16×16)
# ═══════════════════════════════════════════════════════════
def gen_oxygen_tank() -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(7002)

    # Cylinder body — white/light grey with blue tint
    body = (200, 215, 230)
    body_light = (225, 235, 245)
    body_dark = (160, 175, 195)
    valve = (100, 105, 115)  # metal valve on top
    valve_hi = (140, 145, 155)
    gauge = (50, 160, 220)  # blue pressure gauge
    band = (70, 80, 90)     # metal bands

    # Valve assembly (top)
    d.rectangle([7, 0, 8, 1], fill=valve_hi)
    d.rectangle([6, 2, 9, 3], fill=valve)
    d.point((10, 2), fill=gauge)  # small gauge dot

    # Tank body (rounded rectangle)
    d.rectangle([5, 4, 10, 14], fill=body)
    # rounded top
    d.point((5, 4), fill=(0, 0, 0, 0))
    d.point((10, 4), fill=(0, 0, 0, 0))
    # rounded bottom
    d.point((5, 14), fill=(0, 0, 0, 0))
    d.point((10, 14), fill=(0, 0, 0, 0))

    # Highlight (left edge)
    d.line([(5, 5), (5, 13)], fill=body_light)
    # Shadow (right edge)
    d.line([(10, 5), (10, 13)], fill=body_dark)

    # Noise fill
    for y in range(5, 14):
        for x in range(6, 10):
            img.putpixel((x, y), noise(rnd, body, 8))

    # Metal band
    d.rectangle([5, 6, 10, 6], fill=band)
    d.rectangle([5, 12, 10, 12], fill=band)

    # Blue label (O₂)
    d.rectangle([6, 8, 9, 10], fill=gauge)
    d.point((7, 9), fill=(230, 240, 255, 255))  # tiny "O"
    d.point((8, 9), fill=(200, 230, 255, 255))

    # Pressure gauge on top
    d.point((10, 3), fill=gauge)

    return img


# ═══════════════════════════════════════════════════════════
# 3. Space suit item icons (16×16 each)
# ═══════════════════════════════════════════════════════════
def gen_space_suit_item(kind: str) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    white = (215, 222, 232, 255)
    white_hi = (240, 245, 250, 255)
    white_sh = (170, 180, 195, 255)
    visor = (50, 130, 210, 200)
    visor_hi = (90, 170, 240, 230)
    accent = (45, 90, 160, 255)
    accent_hi = (70, 120, 200, 255)
    outline = (110, 115, 125, 255)

    if kind == "helmet":
        # Dome shape
        d.rectangle([4, 3, 11, 12], fill=white)
        d.rectangle([3, 5, 12, 10], fill=white)
        # Rounded corners
        d.point((4, 3), fill=white_hi)
        d.point((11, 3), fill=white_sh)
        # Visor (front face plate)
        d.rectangle([5, 5, 10, 9], fill=visor)
        d.rectangle([6, 6, 9, 8], fill=visor_hi)
        # Chin
        d.rectangle([5, 10, 10, 12], fill=white_sh)
        # Accent line at top
        d.rectangle([5, 3, 10, 3], fill=accent)
        # Highlights
        d.line([(3, 5), (3, 10)], fill=white_hi)
        d.line([(12, 5), (12, 10)], fill=white_sh)
        # Oxygen hose nubs
        d.point((3, 8), fill=accent)
        d.point((12, 8), fill=accent)

    elif kind == "plate":
        # Torso shape
        d.rectangle([3, 1, 12, 3], fill=white)   # shoulders
        d.rectangle([4, 4, 11, 13], fill=white)   # torso
        # Arms
        d.rectangle([2, 2, 3, 10], fill=white_sh)  # left arm
        d.rectangle([12, 2, 13, 10], fill=white_sh) # right arm
        # Center stripe
        d.line([(7, 2), (7, 13)], fill=accent)
        d.line([(8, 2), (8, 13)], fill=accent_hi)
        # Life support pack (back detail)
        d.rectangle([5, 4, 6, 6], fill=accent)
        d.rectangle([9, 4, 10, 6], fill=accent)
        # Belt
        d.rectangle([4, 11, 11, 11], fill=outline)
        # Shoulder highlights
        d.rectangle([3, 1, 12, 1], fill=white_hi)
        # Shading
        d.line([(4, 13), (11, 13)], fill=white_sh)

    elif kind == "legs":
        # Legs shape
        d.rectangle([4, 1, 7, 14], fill=white)   # left leg
        d.rectangle([8, 1, 11, 14], fill=white)   # right leg
        # Waist
        d.rectangle([4, 1, 11, 2], fill=white_hi)
        # Knee pads
        d.rectangle([5, 7, 6, 9], fill=accent)
        d.rectangle([9, 7, 10, 9], fill=accent)
        # Shading
        d.line([(7, 3), (7, 14)], fill=white_sh)
        d.line([(8, 3), (8, 14)], fill=white_hi)
        # Boot tops
        d.rectangle([4, 13, 7, 14], fill=outline)
        d.rectangle([8, 13, 11, 14], fill=outline)

    elif kind == "boots":
        # Two boots side by side
        # Left boot
        d.rectangle([2, 6, 6, 14], fill=white)
        d.rectangle([1, 12, 7, 14], fill=white_sh)  # sole
        d.rectangle([1, 14, 7, 14], fill=outline)    # bottom
        d.rectangle([3, 8, 5, 9], fill=accent)       # ankle strap
        # Right boot
        d.rectangle([9, 6, 13, 14], fill=white)
        d.rectangle([8, 12, 14, 14], fill=white_sh)  # sole
        d.rectangle([8, 14, 14, 14], fill=outline)    # bottom
        d.rectangle([10, 8, 12, 9], fill=accent)      # ankle strap
        # Highlights
        d.line([(2, 6), (6, 6)], fill=white_hi)
        d.line([(9, 6), (13, 6)], fill=white_hi)

    return img


# ═══════════════════════════════════════════════════════════
# 4. Armor layers (64×32) — Minecraft format
#    layer_1 = helmet + chest + boots
#    layer_2 = leggings
# ═══════════════════════════════════════════════════════════
def _make_armor_layer(size: tuple[int, int],
                      base_rgb: tuple[int, int, int],
                      accent_rgb: tuple[int, int, int],
                      seed: int) -> Image.Image:
    """
    Generate an armor layer texture with proper Minecraft UV layout.
    Size should be (64, 32) for standard armor.
    """
    img = Image.new("RGBA", size, (0, 0, 0, 0))
    rnd = random.Random(seed)

    # Helper to fill a rectangular region with noisy color
    def fill_noisy(x0: int, y0: int, x1: int, y1: int,
                   color: tuple[int, int, int], sp: int = 10) -> None:
        for yy in range(y0, y1 + 1):
            for xx in range(x0, x1 + 1):
                img.putpixel((xx, yy), noise(rnd, color, sp))

    def fill_solid(x0: int, y0: int, x1: int, y1: int,
                   color: tuple[int, int, int, int]) -> None:
        d = ImageDraw.Draw(img)
        d.rectangle([x0, y0, x1, y1], fill=color)

    # ── Head (UV: 0,0 to 31,15 in the standard layout) ──
    # Top: (8,0)-(15,7) = top of head
    fill_noisy(8, 0, 15, 7, base_rgb)
    # Front: (8,8)-(15,15)
    fill_noisy(8, 8, 15, 15, base_rgb, 8)
    # Right: (0,8)-(7,15)
    fill_noisy(0, 8, 7, 15, base_rgb, 8)
    # Left: (16,8)-(23,15)
    fill_noisy(16, 8, 23, 15, base_rgb, 8)
    # Back: (24,8)-(31,15)
    fill_noisy(24, 8, 31, 15, base_rgb, 8)
    # Bottom: (16,0)-(23,7)
    fill_noisy(16, 0, 23, 7, base_rgb, 6)

    # ── Body (UV: 16,16)-(39,31) ──
    # Front: (20,20)-(27,31)
    fill_noisy(20, 20, 27, 31, base_rgb)
    # Right: (16,20)-(19,31)
    fill_noisy(16, 20, 19, 31, base_rgb)
    # Left: (28,20)-(31,31)
    fill_noisy(28, 20, 31, 31, base_rgb)
    # Back: (32,20)-(39,31)
    fill_noisy(32, 20, 39, 31, base_rgb)
    # Top: (20,16)-(27,19)
    fill_noisy(20, 16, 27, 19, base_rgb, 6)
    # Bottom: (28,16)-(35,19)
    fill_noisy(28, 16, 35, 19, base_rgb, 6)

    # ── Right Arm (UV: 40,16)-(55,31) ──
    fill_noisy(40, 20, 43, 31, base_rgb)  # right
    fill_noisy(44, 20, 47, 31, base_rgb)  # front
    fill_noisy(48, 20, 51, 31, base_rgb)  # left
    fill_noisy(52, 20, 55, 31, base_rgb)  # back
    fill_noisy(44, 16, 47, 19, base_rgb, 6) # top
    fill_noisy(48, 16, 51, 19, base_rgb, 6) # bottom

    # Accent stripes on chest front
    fill_solid(23, 20, 24, 31, (*accent_rgb, 255))
    # Accent on shoulders
    fill_solid(44, 20, 47, 21, (*accent_rgb, 255))

    return img


def gen_space_armor_layer1() -> Image.Image:
    return _make_armor_layer(
        (64, 32),
        base_rgb=(215, 222, 232),
        accent_rgb=(45, 90, 160),
        seed=8001,
    )


def gen_space_armor_layer2() -> Image.Image:
    return _make_armor_layer(
        (64, 32),
        base_rgb=(200, 210, 225),
        accent_rgb=(45, 90, 160),
        seed=8002,
    )


def gen_lunar_iron_armor_layer1() -> Image.Image:
    return _make_armor_layer(
        (64, 32),
        base_rgb=(140, 150, 165),
        accent_rgb=(90, 100, 120),
        seed=8003,
    )


def gen_lunar_iron_armor_layer2() -> Image.Image:
    return _make_armor_layer(
        (64, 32),
        base_rgb=(130, 140, 155),
        accent_rgb=(90, 100, 120),
        seed=8004,
    )


# ═══════════════════════════════════════════════════════════
# 5. Lunar Guardian entity texture (64×64 — zombie skin UV)
# ═══════════════════════════════════════════════════════════
def gen_lunar_guardian() -> Image.Image:
    """
    Custom zombie-format skin for the Lunar Guardian.
    A spectral grey-blue undead creature with glowing cyan eyes.
    """
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    rnd = random.Random(9001)

    skin = (80, 90, 110)       # grey-blue corpse
    skin_dark = (55, 62, 80)
    skin_light = (100, 115, 135)
    cloth = (45, 50, 65)       # tattered dark cloth
    cloth_light = (65, 72, 88)
    eye = (0, 240, 255)        # glowing cyan eyes
    mouth = (30, 35, 45)

    def fill_noisy(x0, y0, x1, y1, color, sp=8):
        for yy in range(y0, min(y1 + 1, 64)):
            for xx in range(x0, min(x1 + 1, 64)):
                img.putpixel((xx, yy), noise(rnd, color, sp))

    def put(x, y, c):
        if 0 <= x < 64 and 0 <= y < 64:
            img.putpixel((x, y), c if len(c) == 4 else (*c, 255))

    # ── Head (same UV as zombie: top-left 64×16 area) ──
    # Top of head: (8,0)-(15,7)
    fill_noisy(8, 0, 15, 7, skin)
    # Bottom of head: (16,0)-(23,7)
    fill_noisy(16, 0, 23, 7, skin_dark)
    # Front face: (8,8)-(15,15)
    fill_noisy(8, 8, 15, 15, skin)
    # Eyes (row 11-12, columns 9-10 and 13-14)
    for x in [9, 10]:
        put(x, 11, eye)
        put(x, 12, (*eye[:3], 200))
    for x in [13, 14]:
        put(x, 11, eye)
        put(x, 12, (*eye[:3], 200))
    # Mouth
    for x in range(10, 14):
        put(x, 14, (*mouth, 255))
    # Right side: (0,8)-(7,15)
    fill_noisy(0, 8, 7, 15, skin_dark)
    # Left side: (16,8)-(23,15)
    fill_noisy(16, 8, 23, 15, skin_dark)
    # Back: (24,8)-(31,15)
    fill_noisy(24, 8, 31, 15, skin_dark)

    # ── Body (16,16)-(39,31) ──
    fill_noisy(20, 20, 27, 31, cloth)    # front
    fill_noisy(16, 20, 19, 31, cloth)    # right
    fill_noisy(28, 20, 31, 31, cloth)    # left
    fill_noisy(32, 20, 39, 31, cloth)    # back
    fill_noisy(20, 16, 27, 19, cloth)    # top
    fill_noisy(28, 16, 35, 19, cloth)    # bottom
    # Torn/ragged details on chest
    for i in range(6):
        x = rnd.randint(20, 27)
        y = rnd.randint(28, 31)
        put(x, y, (*skin, 255))

    # ── Right Arm (40,16)-(55,31) ──
    fill_noisy(40, 20, 43, 31, skin)
    fill_noisy(44, 20, 47, 31, skin)
    fill_noisy(48, 20, 51, 31, skin)
    fill_noisy(52, 20, 55, 31, skin)
    fill_noisy(44, 16, 47, 19, skin)
    fill_noisy(48, 16, 51, 19, skin)

    # ── Right Leg (0,16)-(15,31) — in zombie skin format ──
    fill_noisy(4, 20, 7, 31, cloth)
    fill_noisy(0, 20, 3, 31, cloth)
    fill_noisy(8, 20, 11, 31, cloth)
    fill_noisy(12, 20, 15, 31, cloth)
    fill_noisy(4, 16, 7, 19, cloth)
    fill_noisy(8, 16, 11, 19, cloth)

    # ── Left Arm (32,48)-(47,63) — 1.8+ format ──
    fill_noisy(36, 52, 39, 63, skin)
    fill_noisy(32, 52, 35, 63, skin)
    fill_noisy(40, 52, 43, 63, skin)
    fill_noisy(44, 52, 47, 63, skin)
    fill_noisy(36, 48, 39, 51, skin)
    fill_noisy(40, 48, 43, 51, skin)

    # ── Left Leg (16,48)-(31,63) ──
    fill_noisy(20, 52, 23, 63, cloth)
    fill_noisy(16, 52, 19, 63, cloth)
    fill_noisy(24, 52, 27, 63, cloth)
    fill_noisy(28, 52, 31, 63, cloth)
    fill_noisy(20, 48, 23, 51, cloth)
    fill_noisy(24, 48, 27, 51, cloth)

    return img


# ═══════════════════════════════════════════════════════════
# 6. Lunar Boss entity texture (64×64 — player-format skin)
# ═══════════════════════════════════════════════════════════
def gen_lunar_boss() -> Image.Image:
    """
    A large menacing boss with dark purple/black armor, glowing magenta eyes,
    and mystical rune patterns.
    """
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    rnd = random.Random(9002)

    armor = (40, 20, 60)        # dark purple armor
    armor_light = (65, 35, 90)
    armor_dark = (25, 12, 40)
    skin = (60, 55, 70)         # pale grey face
    eye = (255, 40, 200)        # glowing magenta
    rune = (180, 60, 255)       # glowing purple runes
    rune_dim = (120, 40, 180)

    def fill_noisy(x0, y0, x1, y1, color, sp=10):
        for yy in range(y0, min(y1 + 1, 64)):
            for xx in range(x0, min(x1 + 1, 64)):
                img.putpixel((xx, yy), noise(rnd, color, sp))

    def put(x, y, c):
        if 0 <= x < 64 and 0 <= y < 64:
            img.putpixel((x, y), c if len(c) == 4 else (*c, 255))

    # ── Head ──
    fill_noisy(8, 0, 15, 7, armor)       # top
    fill_noisy(16, 0, 23, 7, armor_dark) # bottom
    fill_noisy(8, 8, 15, 15, skin)       # front (face)
    fill_noisy(0, 8, 7, 15, armor_dark)  # right
    fill_noisy(16, 8, 23, 15, armor_dark)# left
    fill_noisy(24, 8, 31, 15, armor)     # back

    # Crown/helmet edge on top
    for x in range(8, 16):
        put(x, 8, (*rune_dim, 255))

    # Eyes — glowing magenta
    for x in [9, 10]:
        put(x, 11, (*eye, 255))
        put(x, 12, (*eye[:3], 180))
    for x in [13, 14]:
        put(x, 11, (*eye, 255))
        put(x, 12, (*eye[:3], 180))
    # Mouth slit
    for x in range(10, 14):
        put(x, 14, (30, 20, 40, 255))

    # ── Body ──
    fill_noisy(20, 20, 27, 31, armor)     # front
    fill_noisy(16, 20, 19, 31, armor_dark) # right
    fill_noisy(28, 20, 31, 31, armor_dark) # left
    fill_noisy(32, 20, 39, 31, armor)      # back
    fill_noisy(20, 16, 27, 19, armor)      # top
    fill_noisy(28, 16, 35, 19, armor_dark) # bottom

    # Rune pattern on chest (vertical center line + cross)
    for y in range(21, 31):
        put(23, y, (*rune, 255))
        put(24, y, (*rune, 255))
    for x in range(21, 27):
        put(x, 25, (*rune_dim, 255))

    # ── Right Arm ──
    fill_noisy(40, 20, 43, 31, armor)
    fill_noisy(44, 20, 47, 31, armor)
    fill_noisy(48, 20, 51, 31, armor)
    fill_noisy(52, 20, 55, 31, armor)
    fill_noisy(44, 16, 47, 19, armor)
    fill_noisy(48, 16, 51, 19, armor)
    # Rune on arm
    for y in range(22, 29):
        put(45, y, (*rune_dim, 200))

    # ── Right Leg ──
    fill_noisy(4, 20, 7, 31, armor)
    fill_noisy(0, 20, 3, 31, armor_dark)
    fill_noisy(8, 20, 11, 31, armor_dark)
    fill_noisy(12, 20, 15, 31, armor)
    fill_noisy(4, 16, 7, 19, armor)
    fill_noisy(8, 16, 11, 19, armor_dark)

    # ── Left Arm (1.8+) ──
    fill_noisy(36, 52, 39, 63, armor)
    fill_noisy(32, 52, 35, 63, armor_dark)
    fill_noisy(40, 52, 43, 63, armor)
    fill_noisy(44, 52, 47, 63, armor)
    fill_noisy(36, 48, 39, 51, armor)
    fill_noisy(40, 48, 43, 51, armor_dark)
    for y in range(54, 61):
        put(37, y, (*rune_dim, 200))

    # ── Left Leg ──
    fill_noisy(20, 52, 23, 63, armor)
    fill_noisy(16, 52, 19, 63, armor_dark)
    fill_noisy(24, 52, 27, 63, armor_dark)
    fill_noisy(28, 52, 31, 63, armor)
    fill_noisy(20, 48, 23, 51, armor)
    fill_noisy(24, 48, 27, 51, armor_dark)

    return img


# ═══════════════════════════════════════════════════════════
# Main
# ═══════════════════════════════════════════════════════════
def main() -> None:
    print("Generating Galacticube textures...")

    # Items
    save(os.path.join(ITEM, "battery.png"), gen_battery())
    save(os.path.join(ITEM, "oxygen_tank.png"), gen_oxygen_tank())

    # Space suit item icons
    for kind in ("helmet", "plate", "legs", "boots"):
        save(os.path.join(ITEM, f"space_{kind}.png"), gen_space_suit_item(kind))

    # Armor layers — space suit
    save(os.path.join(ARMOR, "space_layer_1.png"), gen_space_armor_layer1())
    save(os.path.join(ARMOR, "space_layer_2.png"), gen_space_armor_layer2())

    # Armor layers — lunar iron
    save(os.path.join(ARMOR, "lunar_iron_layer_1.png"), gen_lunar_iron_armor_layer1())
    save(os.path.join(ARMOR, "lunar_iron_layer_2.png"), gen_lunar_iron_armor_layer2())

    # Entity skins
    save(os.path.join(ENTITY, "lunar_guardian.png"), gen_lunar_guardian())
    save(os.path.join(ENTITY, "lunar_boss.png"), gen_lunar_boss())

    print("\nDone! All textures generated.")


if __name__ == "__main__":
    main()

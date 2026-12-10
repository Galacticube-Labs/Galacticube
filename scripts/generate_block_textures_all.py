#!/usr/bin/env python3
"""
Regenerate ALL block textures (16x16) in a unified cosmic pixel-art style.
Categories: stone, dust, bricks, ice, ore, special tech blocks.
Each planet/moon has a unique color palette.
"""
from __future__ import annotations
import os, random, math
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BLOCK = os.path.join(ROOT, "src/main/resources/assets/galacticube/textures/block")

def clamp(v: int) -> int:
    return max(0, min(255, v))

def save(path: str, img: Image.Image) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)

def noise(rnd: random.Random, base: tuple, sp: int = 12) -> tuple:
    return tuple(clamp(base[i]+rnd.randint(-sp,sp)) for i in range(3)) + (255,)

# ═══════════════════════════════════════════
# Planet/Moon color palettes
# ═══════════════════════════════════════════
PLANET_COLORS = {
    # Solar System
    "lunar":    {"stone": (155,155,160), "dust": (175,175,178), "bricks": (140,140,148)},
    "moon_rock":{"stone": (125,125,130)},
    "mars":     {"stone": (155,80,55),   "dust": (185,115,75),  "bricks": (140,70,48), "snow": (210,200,195)},
    "venus":    {"stone": (180,150,80),  "dust": (200,175,110), "bricks": (165,135,70)},
    "mercury":  {"stone": (120,115,110), "dust": (150,145,138), "bricks": (108,105,100)},
    # Jupiter moons
    "io":       {"stone": (185,165,60),  "dust": (210,195,90),  "bricks": (170,150,50)},
    "europa":   {"stone": (160,172,185), "dust": (185,195,205), "bricks": (148,160,172)},
    # Saturn moons
    "titan":    {"stone": (145,115,70),  "dust": (175,145,100), "bricks": (132,105,62)},
    "enceladus":{"stone": (195,205,215), "dust": (215,222,230), "bricks": (180,190,200)},
    # Uranus moons
    "miranda":  {"stone": (135,142,150), "dust": (160,168,175), "bricks": (125,132,140)},
    "ariel":    {"stone": (152,158,170), "dust": (178,185,195), "bricks": (140,146,158)},
    # Neptune moons
    "triton":   {"stone": (142,158,172), "dust": (168,182,195), "bricks": (130,146,160)},
    "nereid":   {"stone": (128,132,142), "dust": (155,160,170), "bricks": (118,122,132)},
    # Dwarf planets
    "pluto":    {"stone": (150,142,135), "dust": (175,168,160)},
    "ceres":    {"stone": (138,138,132), "dust": (165,165,158)},
    # Additional moons
    "ganymede": {"stone": (135,140,150), "dust": (162,168,178)},
    "callisto": {"stone": (115,110,105), "dust": (142,138,132)},
    "rhea":     {"stone": (158,162,168), "dust": (185,190,195)},
    "oberon":   {"stone": (128,122,118), "dust": (155,150,145)},
    "titania":  {"stone": (148,152,158), "dust": (175,180,185)},
    "asteroid": {"stone": (105,100,95),  "dust": (132,128,122)},
    # Alpha Centauri A planets
    "alpha_centauri_a_b": {"stone": (170,120,90),  "dust": (195,150,120)},
    "alpha_centauri_a_c": {"stone": (110,140,160), "dust": (140,168,188)},
    "alpha_centauri_a_d": {"stone": (155,100,130), "dust": (180,130,158)},
    # Alpha Centauri B planets
    "alpha_centauri_b_b": {"stone": (140,80,80),   "dust": (170,110,108)},
    "alpha_centauri_b_c": {"stone": (100,120,95),  "dust": (130,150,125)},
    # Kepler systems
    "kepler_138b": {"stone": (165,145,100), "dust": (192,172,130)},
    "kepler_22b":  {"stone": (80,120,140),  "dust": (110,150,168)},
    "kepler_138c": {"stone": (90,130,120),  "dust": (120,158,148)},
    "kepler_138d": {"stone": (110,100,135), "dust": (140,130,162)},
    # K2 systems
    "k2_18b":  {"stone": (95,115,150),  "dust": (125,145,178)},
    "k2_18c":  {"stone": (130,110,140), "dust": (158,138,168)},
    "k2v_b":   {"stone": (145,130,110), "dust": (172,158,138)},
    # Other exoplanets
    "gj_1214b":  {"stone": (85,125,130),  "dust": (115,155,158)},
    "toi_1452b": {"stone": (75,110,145),  "dust": (105,140,172)},
}

ICE_COLORS = {
    "pluto_ice":    (180,210,230),
    "ceres_ice":    (175,195,215),
    "callisto_ice": (165,185,210),
    "ganymede_ice": (170,200,225),
    "rhea_ice":     (185,205,220),
    "oberon_ice":   (170,190,210),
    "titania_ice":  (180,200,218),
    "nitrogen_ice": (195,230,245),
}

ORE_COLORS = {
    "lunar_iron_ore": {"base": "lunar",    "ore": (180,190,210), "sparkle": (220,225,240)},
    "mars_iron_ore":  {"base": "mars",     "ore": (190,100,70),  "sparkle": (230,140,100)},
    "titanium_ore":   {"base": "lunar",    "ore": (140,200,220), "sparkle": (190,235,250)},
    "nickel_ore":     {"base": "lunar",    "ore": (200,185,110), "sparkle": (240,225,150)},
    "uranium_ore":    {"base": "lunar",    "ore": (80,190,60),   "sparkle": (130,240,100)},
    "enceladus_ice_crystal_ore": {"base": "enceladus", "ore": (60,180,240), "sparkle": (170,240,255)},
}

# ═══════════════════════════════════════════
# Texture pattern generators (16x16)
# ═══════════════════════════════════════════

def gen_stone(color: tuple, seed: int) -> Image.Image:
    """Rocky surface with cracks and granular detail."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(seed)
    # Base fill with noise
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), noise(rnd, color, 12))
    # Add darker crack lines (2-4 cracks)
    dark = tuple(max(0, c - 30) for c in color)
    for _ in range(rnd.randint(2, 4)):
        sx, sy = rnd.randint(0, 15), rnd.randint(0, 15)
        length = rnd.randint(3, 7)
        dx, dy = rnd.choice([(1, 0), (0, 1), (1, 1), (1, -1)])
        for step in range(length):
            nx, ny = sx + dx * step, sy + dy * step
            if 0 <= nx < 16 and 0 <= ny < 16:
                img.putpixel((nx, ny), noise(rnd, dark, 6))
    # Add lighter specks (mineral spots)
    light = tuple(min(255, c + 25) for c in color)
    for _ in range(rnd.randint(4, 8)):
        x, y = rnd.randint(0, 15), rnd.randint(0, 15)
        img.putpixel((x, y), noise(rnd, light, 8))
    return img

def gen_dust(color: tuple, seed: int) -> Image.Image:
    """Sandy/grainy surface, smoother than stone."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(seed)
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), noise(rnd, color, 8))
    # Subtle wind streaks (horizontal)
    dark = tuple(max(0, c - 15) for c in color)
    for _ in range(rnd.randint(2, 4)):
        y = rnd.randint(0, 15)
        sx = rnd.randint(0, 10)
        for x in range(sx, min(sx + rnd.randint(4, 10), 16)):
            img.putpixel((x, y), noise(rnd, dark, 5))
    # Small pebbles (lighter dots)
    light = tuple(min(255, c + 18) for c in color)
    for _ in range(rnd.randint(3, 6)):
        x, y = rnd.randint(0, 15), rnd.randint(0, 15)
        img.putpixel((x, y), noise(rnd, light, 6))
    return img

def gen_bricks(color: tuple, seed: int) -> Image.Image:
    """Brick pattern with mortar lines."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(seed)
    mortar = tuple(max(0, c - 40) for c in color)
    light = tuple(min(255, c + 20) for c in color)
    # Fill base
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), noise(rnd, color, 8))
    # Horizontal mortar lines every 4 pixels (rows 0, 4, 8, 12)
    for row in range(0, 16, 4):
        for x in range(16):
            img.putpixel((x, row), noise(rnd, mortar, 4))
    # Vertical mortar lines (offset on alternating rows)
    for row_idx in range(4):
        y_start = row_idx * 4 + 1
        offset = 0 if row_idx % 2 == 0 else 4
        for col in range(offset, 16, 8):
            for y in range(y_start, min(y_start + 3, 16)):
                if 0 <= col < 16:
                    img.putpixel((col, y), noise(rnd, mortar, 4))
    # Brick highlights (top-left of each brick)
    for row_idx in range(4):
        y_start = row_idx * 4 + 1
        offset = 0 if row_idx % 2 == 0 else 4
        for col_start in range(offset, 16, 8):
            x = col_start + 1
            y = y_start
            if 0 <= x < 16 and 0 <= y < 16:
                img.putpixel((x, y), noise(rnd, light, 6))
    return img

def gen_ice(color: tuple, seed: int) -> Image.Image:
    """Smooth icy surface with crystalline structures."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(seed)
    # Smooth base
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), noise(rnd, color, 6))
    # Crystalline lines
    bright = tuple(min(255, c + 35) for c in color)
    for _ in range(rnd.randint(3, 6)):
        sx, sy = rnd.randint(0, 15), rnd.randint(0, 15)
        dx, dy = rnd.choice([(1, 0), (0, 1), (1, 1), (-1, 1)])
        for step in range(rnd.randint(2, 5)):
            nx, ny = sx + dx * step, sy + dy * step
            if 0 <= nx < 16 and 0 <= ny < 16:
                img.putpixel((nx, ny), noise(rnd, bright, 4))
    # Sparkle highlights
    sparkle = (255, 255, 255, 200)
    for _ in range(rnd.randint(2, 5)):
        x, y = rnd.randint(0, 15), rnd.randint(0, 15)
        img.putpixel((x, y), sparkle)
    return img

def gen_ore(base_color: tuple, ore_color: tuple, sparkle_color: tuple, seed: int) -> Image.Image:
    """Stone base with ore veins/specks."""
    img = gen_stone(base_color, seed)
    rnd = random.Random(seed + 999)
    # Ore vein cluster (2-3 clusters)
    for _ in range(rnd.randint(2, 3)):
        cx, cy = rnd.randint(3, 12), rnd.randint(3, 12)
        for dx in range(-1, 2):
            for dy in range(-1, 2):
                x, y = cx + dx, cy + dy
                if 0 <= x < 16 and 0 <= y < 16 and rnd.random() < 0.65:
                    img.putpixel((x, y), noise(rnd, ore_color, 10))
        # Sparkle in center
        if 0 <= cx < 16 and 0 <= cy < 16:
            img.putpixel((cx, cy), noise(rnd, sparkle_color, 6))
    return img

def gen_crystal_block(seed: int) -> Image.Image:
    """Solid ice crystal block — translucent blue."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(seed)
    base = (80, 190, 240)
    for y in range(16):
        for x in range(16):
            # Gradient effect
            grad = int(15 * math.sin(x * 0.4 + y * 0.3))
            c = tuple(clamp(base[i] + grad + rnd.randint(-8, 8)) for i in range(3))
            img.putpixel((x, y), c + (235,))
    # Bright crystalline lines
    bright = (180, 245, 255)
    for _ in range(5):
        sx, sy = rnd.randint(0, 15), rnd.randint(0, 15)
        dx, dy = rnd.choice([(1, 0), (0, 1), (1, 1), (-1, 1)])
        for s in range(rnd.randint(3, 6)):
            nx, ny = sx + dx * s, sy + dy * s
            if 0 <= nx < 16 and 0 <= ny < 16:
                img.putpixel((nx, ny), noise(rnd, bright, 4))
    return img

def gen_snow(seed: int) -> Image.Image:
    """Thin dusty snow — pinkish white."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(seed)
    base = (215, 200, 195)
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), noise(rnd, base, 6))
    # Subtle texture
    light = (230, 220, 215)
    for _ in range(8):
        x, y = rnd.randint(0, 15), rnd.randint(0, 15)
        img.putpixel((x, y), noise(rnd, light, 4))
    return img

def gen_tech_block(base_color: tuple, accent: tuple, seed: int, has_panel: bool = False) -> Image.Image:
    """Metal/tech block with panel lines."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    # Fill
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), noise(rnd, base_color, 6))
    # Border/frame
    dark = tuple(max(0, c - 25) for c in base_color)
    d.rectangle([0, 0, 15, 0], fill=(*dark, 255))
    d.rectangle([0, 15, 15, 15], fill=(*dark, 255))
    d.rectangle([0, 0, 0, 15], fill=(*dark, 255))
    d.rectangle([15, 0, 15, 15], fill=(*dark, 255))
    if has_panel:
        # Inner panel line
        d.rectangle([2, 2, 13, 2], fill=(*accent, 255))
        d.rectangle([2, 13, 13, 13], fill=(*accent, 255))
    # Highlight
    light = tuple(min(255, c + 20) for c in base_color)
    d.rectangle([1, 1, 14, 1], fill=(*light, 255))
    return img

def gen_glass_pane(seed: int) -> Image.Image:
    """Translucent glass pane with slight blue tint."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    # Frame
    frame = (140, 150, 165)
    d.rectangle([0, 0, 15, 0], fill=(*frame, 255))
    d.rectangle([0, 15, 15, 15], fill=(*frame, 255))
    d.rectangle([0, 0, 0, 15], fill=(*frame, 255))
    d.rectangle([15, 0, 15, 15], fill=(*frame, 255))
    # Glass fill
    glass = (180, 210, 240)
    for y in range(1, 15):
        for x in range(1, 15):
            a = 100 + rnd.randint(-15, 15)
            img.putpixel((x, y), (*glass, clamp(a)))
    # Reflection highlight
    for i in range(4):
        x, y = 3 + i, 3 + i
        if x < 15 and y < 15:
            img.putpixel((x, y), (220, 240, 255, 140))
    return img

def gen_glass_top(seed: int) -> Image.Image:
    """Glass pane top view — narrow frame."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    frame = (140, 150, 165)
    glass = (180, 210, 240)
    d.rectangle([6, 0, 9, 15], fill=(*frame, 255))
    d.rectangle([7, 0, 8, 15], fill=(*glass, 120))
    return img

def gen_console(seed: int) -> Image.Image:
    """Worker console — tech block with screen."""
    img = gen_tech_block((70, 75, 85), (50, 55, 65), seed)
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed + 50)
    # Screen
    d.rectangle([3, 3, 12, 8], fill=(20, 60, 40, 255))
    d.rectangle([4, 4, 11, 7], fill=(30, 120, 70, 255))
    # Screen text lines
    d.rectangle([5, 5, 9, 5], fill=(60, 200, 100, 255))
    d.rectangle([5, 7, 8, 7], fill=(60, 200, 100, 200))
    # Buttons
    d.rectangle([4, 10, 5, 11], fill=(180, 50, 50, 255))
    d.rectangle([7, 10, 8, 11], fill=(50, 180, 50, 255))
    d.rectangle([10, 10, 11, 11], fill=(50, 80, 180, 255))
    return img

def gen_crate(seed: int) -> Image.Image:
    """Worker crate — wooden box feel."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    wood = (120, 95, 60)
    wood_d = (90, 70, 45)
    metal = (150, 155, 160)
    # Wood fill
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), noise(rnd, wood, 10))
    # Planks (horizontal lines)
    for row in [0, 5, 10, 15]:
        for x in range(16):
            img.putpixel((x, row), noise(rnd, wood_d, 5))
    # Metal bands
    d.rectangle([0, 3, 15, 3], fill=(*metal, 255))
    d.rectangle([0, 12, 15, 12], fill=(*metal, 255))
    # Corner brackets
    d.rectangle([0, 0, 1, 1], fill=(*metal, 255))
    d.rectangle([14, 0, 15, 1], fill=(*metal, 255))
    d.rectangle([0, 14, 1, 15], fill=(*metal, 255))
    d.rectangle([14, 14, 15, 15], fill=(*metal, 255))
    return img

def gen_constructor(seed: int) -> Image.Image:
    """Ship constructor — advanced tech block."""
    img = gen_tech_block((60, 65, 80), (80, 120, 180), seed, has_panel=True)
    d = ImageDraw.Draw(img)
    # Central hologram area
    d.rectangle([5, 5, 10, 10], fill=(40, 80, 150, 200))
    d.rectangle([6, 6, 9, 9], fill=(80, 160, 240, 230))
    # Hologram cross
    d.rectangle([7, 5, 8, 10], fill=(120, 200, 255, 200))
    d.rectangle([5, 7, 10, 8], fill=(120, 200, 255, 200))
    return img

def gen_mars_base(variant: str, seed: int) -> Image.Image:
    """Mars base interior blocks — clean metal/composite."""
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    if variant == "wall":
        base = (180, 180, 185)
        for y in range(16):
            for x in range(16):
                img.putpixel((x, y), noise(rnd, base, 5))
        d.rectangle([0, 7, 15, 8], fill=(160, 160, 168, 255))
        d.rectangle([0, 0, 15, 0], fill=(150, 150, 158, 255))
        d.rectangle([0, 15, 15, 15], fill=(150, 150, 158, 255))
    elif variant == "floor":
        base = (140, 140, 145)
        for y in range(16):
            for x in range(16):
                img.putpixel((x, y), noise(rnd, base, 5))
        # Grid pattern
        for i in range(0, 16, 4):
            for j in range(16):
                img.putpixel((i, j), noise(rnd, (125, 125, 130), 3))
                img.putpixel((j, i), noise(rnd, (125, 125, 130), 3))
    elif variant == "ceiling":
        base = (190, 192, 198)
        for y in range(16):
            for x in range(16):
                img.putpixel((x, y), noise(rnd, base, 4))
        # Light strip
        d.rectangle([6, 6, 9, 9], fill=(220, 225, 240, 255))
        d.rectangle([7, 7, 8, 8], fill=(245, 248, 255, 255))
    elif variant == "window":
        base = (170, 172, 178)
        for y in range(16):
            for x in range(16):
                img.putpixel((x, y), noise(rnd, base, 5))
        # Window glass
        d.rectangle([3, 3, 12, 12], fill=(60, 80, 120, 180))
        d.rectangle([4, 4, 11, 11], fill=(80, 120, 180, 160))
        # Frame
        d.rectangle([3, 3, 12, 3], fill=(130, 132, 138, 255))
        d.rectangle([3, 12, 12, 12], fill=(130, 132, 138, 255))
        d.rectangle([3, 3, 3, 12], fill=(130, 132, 138, 255))
        d.rectangle([12, 3, 12, 12], fill=(130, 132, 138, 255))
        # Reflection
        img.putpixel((5, 5), (180, 210, 240, 150))
        img.putpixel((6, 6), (180, 210, 240, 130))
    return img


# ═══════════════════════════════════════════
# Main
# ═══════════════════════════════════════════
def main():
    print("Generating ALL block textures in unified style...")
    seed = 7000
    count = 0

    # ── Planetary stones & dusts ──
    planet_blocks = {
        # (file_prefix, has_stone, has_dust, has_bricks)
        "lunar":     (True, True, True),
        "mars":      (True, True, True),
        "venus":     (True, True, True),
        "mercury":   (True, True, True),
        "io":        (True, True, True),
        "europa":    (True, True, True),
        "titan":     (True, True, True),
        "enceladus": (True, True, True),
        "miranda":   (True, True, True),
        "ariel":     (True, True, True),
        "triton":    (True, True, True),
        "nereid":    (True, True, True),
        "pluto":     (True, False, False),
        "ceres":     (True, False, False),
        "ganymede":  (True, False, False),
        "callisto":  (True, False, False),
        "rhea":      (True, False, False),
        "oberon":    (True, False, False),
        "titania":   (True, False, False),
        "asteroid":  (True, True, False),
        "alpha_centauri_a_b": (True, True, False),
        "alpha_centauri_a_c": (True, True, False),
        "alpha_centauri_a_d": (True, True, False),
        "alpha_centauri_b_b": (True, True, False),
        "alpha_centauri_b_c": (True, True, False),
        "kepler_138b": (True, True, False),
        "kepler_22b":  (True, True, False),
        "kepler_138c": (True, True, False),
        "kepler_138d": (True, True, False),
        "k2_18b":    (True, True, False),
        "k2_18c":    (True, True, False),
        "k2v_b":     (True, True, False),
        "gj_1214b":  (True, True, False),
        "toi_1452b": (True, True, False),
    }

    for planet, (has_stone, has_dust, has_bricks) in planet_blocks.items():
        pal = PLANET_COLORS.get(planet, {"stone": (130,130,130), "dust": (160,160,160), "bricks": (120,120,120)})
        if has_stone:
            save(os.path.join(BLOCK, f"{planet}_stone.png"), gen_stone(pal["stone"], seed))
            seed += 1; count += 1
        if has_dust:
            save(os.path.join(BLOCK, f"{planet}_dust.png"), gen_dust(pal["dust"], seed))
            seed += 1; count += 1
        if has_bricks:
            save(os.path.join(BLOCK, f"{planet}_bricks.png"), gen_bricks(pal["bricks"], seed))
            seed += 1; count += 1

    # ── Moon rock (special) ──
    save(os.path.join(BLOCK, "moon_rock.png"), gen_stone(PLANET_COLORS["moon_rock"]["stone"], seed))
    seed += 1; count += 1

    # ── Lunar bricks variants ──
    pal = PLANET_COLORS["lunar"]
    save(os.path.join(BLOCK, "lunar_bricks_cracked.png"), gen_bricks(tuple(max(0, c - 10) for c in pal["bricks"]), seed))
    # Add cracks on top
    img_cracked = gen_bricks(tuple(max(0, c - 10) for c in pal["bricks"]), seed)
    rnd = random.Random(seed + 500)
    crack = tuple(max(0, c - 50) for c in pal["bricks"])
    for _ in range(6):
        sx, sy = rnd.randint(0, 15), rnd.randint(0, 15)
        for s in range(rnd.randint(2, 5)):
            nx = sx + rnd.choice([-1, 0, 1])
            ny = sy + rnd.choice([-1, 0, 1])
            if 0 <= nx < 16 and 0 <= ny < 16:
                img_cracked.putpixel((nx, ny), noise(rnd, crack, 5))
            sx, sy = nx, ny
    save(os.path.join(BLOCK, "lunar_bricks_cracked.png"), img_cracked)
    seed += 1; count += 1

    img_mossy = gen_bricks(pal["bricks"], seed)
    rnd = random.Random(seed + 600)
    moss = (60, 90, 45)
    for _ in range(12):
        x, y = rnd.randint(0, 15), rnd.randint(0, 15)
        img_mossy.putpixel((x, y), noise(rnd, moss, 10))
        for dx, dy in [(-1,0),(1,0),(0,-1),(0,1)]:
            nx, ny = x + dx, y + dy
            if 0 <= nx < 16 and 0 <= ny < 16 and rnd.random() < 0.4:
                img_mossy.putpixel((nx, ny), noise(rnd, moss, 10))
    save(os.path.join(BLOCK, "lunar_bricks_mossy.png"), img_mossy)
    seed += 1; count += 1

    # ── Ices ──
    for name, color in ICE_COLORS.items():
        save(os.path.join(BLOCK, f"{name}.png"), gen_ice(color, seed))
        seed += 1; count += 1

    # ── Ores ──
    for name, cfg in ORE_COLORS.items():
        base_pal = PLANET_COLORS.get(cfg["base"], {"stone": (130,130,130)})
        save(os.path.join(BLOCK, f"{name}.png"), gen_ore(base_pal["stone"], cfg["ore"], cfg["sparkle"], seed))
        seed += 1; count += 1

    # ── Special blocks ──
    save(os.path.join(BLOCK, "enceladus_ice_crystal_block.png"), gen_crystal_block(seed))
    seed += 1; count += 1

    save(os.path.join(BLOCK, "mars_snow.png"), gen_snow(seed))
    seed += 1; count += 1

    # ── Rocket blocks ──
    save(os.path.join(BLOCK, "rocket_dark.png"), gen_tech_block((50, 55, 60), (35, 40, 45), seed))
    seed += 1; count += 1
    save(os.path.join(BLOCK, "rocket_metal.png"), gen_tech_block((170, 175, 180), (150, 155, 162), seed, True))
    seed += 1; count += 1
    save(os.path.join(BLOCK, "rocket_panel.png"), gen_tech_block((190, 195, 200), (210, 215, 225), seed, True))
    seed += 1; count += 1
    save(os.path.join(BLOCK, "rocket_red.png"), gen_tech_block((180, 55, 45), (200, 70, 55), seed, True))
    seed += 1; count += 1

    # ── Tech / utility ──
    save(os.path.join(BLOCK, "ship_constructor.png"), gen_constructor(seed))
    seed += 1; count += 1
    save(os.path.join(BLOCK, "space_glass_pane.png"), gen_glass_pane(seed))
    seed += 1; count += 1
    save(os.path.join(BLOCK, "space_glass_pane_top.png"), gen_glass_top(seed))
    seed += 1; count += 1
    save(os.path.join(BLOCK, "worker_console.png"), gen_console(seed))
    seed += 1; count += 1
    save(os.path.join(BLOCK, "worker_crate.png"), gen_crate(seed))
    seed += 1; count += 1

    # ── Mars base blocks ──
    for variant in ["wall", "floor", "ceiling", "window"]:
        save(os.path.join(BLOCK, f"mars_base_{variant}.png"), gen_mars_base(variant, seed))
        seed += 1; count += 1

    print(f"\nDone! {count} block textures generated.")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""
Regenerate ALL item textures (16x16) EXCEPT:
  battery.png, oxygen_tank.png, space_helmet.png, space_plate.png,
  space_legs.png, space_boots.png (already custom-generated).

Covers:
  - Ingots (5): lunar_iron, mars_iron, titanium, nickel, uranium
  - Misc (2): lunar_stick, lunar_boss_head
  - Enceladus ice crystal (1)
  - Tools per material (sword, pickaxe, axe, shovel, hoe, +spear)
  - Armor items per material (helmet, chestplate, leggings, boots)
"""
from __future__ import annotations
import os, random
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ITEM = os.path.join(ROOT, "src/main/resources/assets/galacticube/textures/item")

def clamp(v: int) -> int:
    return max(0, min(255, v))

def save(path: str, img: Image.Image) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("  [OK]", os.path.relpath(path, ROOT))

def noise(rnd: random.Random, base: tuple[int,int,int], sp: int = 12) -> tuple[int,int,int,int]:
    return (clamp(base[0]+rnd.randint(-sp,sp)),
            clamp(base[1]+rnd.randint(-sp,sp)),
            clamp(base[2]+rnd.randint(-sp,sp)), 255)

# ═══════════════════════════════════════════
# Material palettes
# ═══════════════════════════════════════════
PALETTES = {
    "lunar_iron": {
        "main": (140, 150, 170),
        "light": (175, 185, 205),
        "dark": (100, 108, 125),
        "edge": (70, 78, 92),
        "handle": (90, 80, 65),
        "handle_dark": (65, 55, 45),
    },
    "mars_iron": {
        "main": (165, 95, 70),
        "light": (195, 125, 95),
        "dark": (120, 65, 45),
        "edge": (85, 45, 30),
        "handle": (90, 80, 65),
        "handle_dark": (65, 55, 45),
    },
    "titanium": {
        "main": (190, 210, 225),
        "light": (220, 238, 250),
        "dark": (145, 165, 185),
        "edge": (110, 130, 150),
        "handle": (90, 80, 65),
        "handle_dark": (65, 55, 45),
    },
    "nickel": {
        "main": (185, 175, 145),
        "light": (215, 208, 180),
        "dark": (145, 138, 108),
        "edge": (110, 105, 82),
        "handle": (90, 80, 65),
        "handle_dark": (65, 55, 45),
    },
    "uranium": {
        "main": (65, 95, 55),
        "light": (90, 130, 75),
        "dark": (42, 65, 35),
        "edge": (30, 45, 25),
        "handle": (90, 80, 65),
        "handle_dark": (65, 55, 45),
    },
}

# ═══════════════════════════════════════════
# Shape generators (16x16)
# ═══════════════════════════════════════════

def _draw_sword(p: dict, seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    main, light, dark, edge = p["main"], p["light"], p["dark"], p["edge"]
    hdl, hdl_d = p["handle"], p["handle_dark"]

    # Blade (diagonal from top-right to center)
    blade_pixels = [
        (12,1),(11,2),(10,3),(9,4),(8,5),(7,6),(6,7),(5,8),
        (13,2),(12,3),(11,4),(10,5),(9,6),(8,7),(7,8),(6,9),
    ]
    for x,y in blade_pixels:
        img.putpixel((x,y), noise(rnd, main, 8))
    # Blade edge highlight
    for x,y in [(12,1),(11,2),(10,3),(9,4),(8,5),(7,6)]:
        img.putpixel((x,y), noise(rnd, light, 6))
    # Blade shadow
    for x,y in [(13,2),(12,3),(11,4),(10,5),(9,6),(8,7)]:
        img.putpixel((x,y), noise(rnd, dark, 6))
    # Tip
    img.putpixel((13,1), (*light, 255))
    # Guard
    d.rectangle([4,9,7,10], fill=(*edge, 255))
    d.point((3,10), fill=(*dark, 255))
    d.point((8,9), fill=(*dark, 255))
    # Handle
    for x,y in [(5,11),(4,12),(3,13)]:
        img.putpixel((x,y), noise(rnd, hdl, 8))
        img.putpixel((x+1,y), noise(rnd, hdl_d, 8))
    # Pommel
    d.rectangle([2,14,3,14], fill=(*edge, 255))
    return img

def _draw_pickaxe(p: dict, seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    main, light, dark, edge = p["main"], p["light"], p["dark"], p["edge"]
    hdl, hdl_d = p["handle"], p["handle_dark"]

    # Head (horizontal across top)
    head_pixels = [
        (3,2),(4,2),(5,2),(6,2),(7,2),(8,2),(9,2),(10,2),(11,2),(12,2),
        (3,3),(4,3),(5,3),(6,3),(7,3),(8,3),(9,3),(10,3),(11,3),(12,3),
        (2,2),(13,2),  # tips
    ]
    for x,y in head_pixels:
        img.putpixel((x,y), noise(rnd, main, 8))
    # Highlight top row
    for x in range(3,13):
        img.putpixel((x,2), noise(rnd, light, 6))
    # Shadow bottom row
    for x in range(3,13):
        img.putpixel((x,3), noise(rnd, dark, 6))
    # Tips
    img.putpixel((2,2), (*light, 255))
    img.putpixel((13,2), (*light, 255))
    # Handle (diagonal down)
    for i in range(10):
        x = 7 - i // 3
        y = 4 + i
        if 0 <= x < 16 and 0 <= y < 16:
            img.putpixel((x, y), noise(rnd, hdl, 8))
        if 0 <= x+1 < 16 and 0 <= y < 16:
            img.putpixel((x+1, y), noise(rnd, hdl_d, 8))
    return img

def _draw_axe(p: dict, seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    main, light, dark, edge = p["main"], p["light"], p["dark"], p["edge"]
    hdl, hdl_d = p["handle"], p["handle_dark"]

    # Axe head (top-right)
    head = [
        (9,1),(10,1),(11,1),
        (8,2),(9,2),(10,2),(11,2),(12,2),
        (8,3),(9,3),(10,3),(11,3),(12,3),
        (9,4),(10,4),(11,4),(12,4),
        (10,5),(11,5),
    ]
    for x,y in head:
        img.putpixel((x,y), noise(rnd, main, 8))
    # Highlight edge
    for x,y in [(9,1),(10,1),(11,1),(12,2),(12,3),(12,4)]:
        img.putpixel((x,y), noise(rnd, light, 6))
    # Inner shadow
    for x,y in [(8,2),(8,3),(9,4)]:
        img.putpixel((x,y), noise(rnd, dark, 6))
    # Handle
    for i in range(9):
        x = 8 - i * 2 // 3
        y = 6 + i
        if 0 <= x < 16 and 0 <= y < 16:
            img.putpixel((x, y), noise(rnd, hdl, 8))
        if 0 <= x+1 < 16 and 0 <= y < 16:
            img.putpixel((x+1, y), noise(rnd, hdl_d, 8))
    return img

def _draw_shovel(p: dict, seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    main, light, dark, edge = p["main"], p["light"], p["dark"], p["edge"]
    hdl, hdl_d = p["handle"], p["handle_dark"]

    # Shovel head (rounded top)
    head = [
        (7,1),(8,1),
        (6,2),(7,2),(8,2),(9,2),
        (6,3),(7,3),(8,3),(9,3),
        (6,4),(7,4),(8,4),(9,4),
        (7,5),(8,5),
    ]
    for x,y in head:
        img.putpixel((x,y), noise(rnd, main, 8))
    for x,y in [(7,1),(8,1),(6,2),(6,3)]:
        img.putpixel((x,y), noise(rnd, light, 6))
    for x,y in [(9,2),(9,3),(9,4),(8,5)]:
        img.putpixel((x,y), noise(rnd, dark, 6))
    # Neck
    img.putpixel((7,6), (*edge, 255))
    img.putpixel((8,6), (*edge, 255))
    # Handle
    for i in range(8):
        y = 7 + i
        if y < 16:
            img.putpixel((7, y), noise(rnd, hdl, 8))
            img.putpixel((8, y), noise(rnd, hdl_d, 8))
    return img

def _draw_hoe(p: dict, seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(seed)
    main, light, dark, edge = p["main"], p["light"], p["dark"], p["edge"]
    hdl, hdl_d = p["handle"], p["handle_dark"]

    # Small L-shaped head
    head = [
        (8,2),(9,2),(10,2),(11,2),
        (8,3),(9,3),(10,3),(11,3),
        (10,4),(11,4),
    ]
    for x,y in head:
        img.putpixel((x,y), noise(rnd, main, 8))
    for x,y in [(8,2),(9,2),(10,2),(11,2)]:
        img.putpixel((x,y), noise(rnd, light, 6))
    for x,y in [(8,3),(9,3),(10,4),(11,4)]:
        img.putpixel((x,y), noise(rnd, dark, 6))
    # Handle
    for i in range(10):
        y = 5 + i
        if y < 16:
            img.putpixel((7, y), noise(rnd, hdl, 8))
            img.putpixel((8, y), noise(rnd, hdl_d, 8))
    return img

def _draw_spear(p: dict, seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(seed)
    main, light, dark, edge = p["main"], p["light"], p["dark"], p["edge"]
    hdl, hdl_d = p["handle"], p["handle_dark"]

    # Spear tip (narrow diamond at top)
    tip = [
        (7,0),
        (7,1),(8,1),
        (6,2),(7,2),(8,2),
        (7,3),(8,3),
        (7,4),
    ]
    for x,y in tip:
        img.putpixel((x,y), noise(rnd, main, 8))
    img.putpixel((7,0), (*light, 255))
    img.putpixel((6,2), (*light, 255))
    img.putpixel((8,1), (*dark, 255))
    # Long handle
    for i in range(11):
        y = 5 + i
        if y < 16:
            img.putpixel((7, y), noise(rnd, hdl, 8))
            img.putpixel((8, y), noise(rnd, hdl_d, 8))
    return img

# ── Armor item icons ──

def _draw_helmet(p: dict, seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    main, light, dark, edge = p["main"], p["light"], p["dark"], p["edge"]

    # Dome
    d.rectangle([4, 3, 11, 12], fill=(*main, 255))
    d.rectangle([3, 5, 12, 10], fill=(*main, 255))
    # Rounded corners
    d.point((4,3), fill=(*light, 255))
    d.point((11,3), fill=(*dark, 255))
    # Visor
    d.rectangle([5, 6, 10, 9], fill=(*dark, 255))
    d.rectangle([6, 7, 9, 8], fill=(*edge, 255))
    # Top accent
    d.rectangle([5, 3, 10, 3], fill=(*light, 255))
    # Chin
    d.rectangle([5, 11, 10, 12], fill=(*dark, 255))
    # Edges
    d.line([(3,5),(3,10)], fill=(*light, 255))
    d.line([(12,5),(12,10)], fill=(*dark, 255))
    # Noise
    for y in range(4, 12):
        for x in range(5, 11):
            r,g,b,a = img.getpixel((x,y))
            if a > 0:
                img.putpixel((x,y), noise(rnd, (r,g,b), 5))
    return img

def _draw_chestplate(p: dict, seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    main, light, dark, edge = p["main"], p["light"], p["dark"], p["edge"]

    # Shoulders
    d.rectangle([3, 1, 12, 3], fill=(*main, 255))
    # Torso
    d.rectangle([4, 4, 11, 13], fill=(*main, 255))
    # Arms
    d.rectangle([2, 2, 3, 10], fill=(*dark, 255))
    d.rectangle([12, 2, 13, 10], fill=(*dark, 255))
    # Center stripe
    d.line([(7,2),(7,13)], fill=(*edge, 255))
    d.line([(8,2),(8,13)], fill=(*light, 255))
    # Shoulder highlight
    d.rectangle([3, 1, 12, 1], fill=(*light, 255))
    # Belt
    d.rectangle([4, 12, 11, 12], fill=(*edge, 255))
    # Bottom edge
    d.line([(4,13),(11,13)], fill=(*dark, 255))
    # Noise
    for y in range(2, 13):
        for x in range(4, 12):
            r,g,b,a = img.getpixel((x,y))
            if a > 0:
                img.putpixel((x,y), noise(rnd, (r,g,b), 5))
    return img

def _draw_leggings(p: dict, seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    main, light, dark, edge = p["main"], p["light"], p["dark"], p["edge"]

    # Left leg
    d.rectangle([4, 1, 7, 14], fill=(*main, 255))
    # Right leg
    d.rectangle([8, 1, 11, 14], fill=(*main, 255))
    # Waist
    d.rectangle([4, 1, 11, 2], fill=(*light, 255))
    # Knee pads
    d.rectangle([5, 8, 6, 10], fill=(*dark, 255))
    d.rectangle([9, 8, 10, 10], fill=(*dark, 255))
    # Shading
    d.line([(7,3),(7,14)], fill=(*dark, 255))
    d.line([(8,3),(8,14)], fill=(*light, 255))
    # Boot tops
    d.rectangle([4, 13, 7, 14], fill=(*edge, 255))
    d.rectangle([8, 13, 11, 14], fill=(*edge, 255))
    # Noise
    for y in range(2, 14):
        for x in range(4, 12):
            r,g,b,a = img.getpixel((x,y))
            if a > 0:
                img.putpixel((x,y), noise(rnd, (r,g,b), 5))
    return img

def _draw_boots(p: dict, seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    main, light, dark, edge = p["main"], p["light"], p["dark"], p["edge"]

    # Left boot
    d.rectangle([2, 6, 6, 14], fill=(*main, 255))
    d.rectangle([1, 12, 7, 14], fill=(*dark, 255))
    d.rectangle([1, 14, 7, 14], fill=(*edge, 255))
    d.rectangle([3, 8, 5, 9], fill=(*dark, 255))
    # Right boot
    d.rectangle([9, 6, 13, 14], fill=(*main, 255))
    d.rectangle([8, 12, 14, 14], fill=(*dark, 255))
    d.rectangle([8, 14, 14, 14], fill=(*edge, 255))
    d.rectangle([10, 8, 12, 9], fill=(*dark, 255))
    # Top highlights
    d.line([(2,6),(6,6)], fill=(*light, 255))
    d.line([(9,6),(13,6)], fill=(*light, 255))
    # Noise
    for y in range(6, 15):
        for x in range(1, 15):
            r,g,b,a = img.getpixel((x,y))
            if a > 0:
                img.putpixel((x,y), noise(rnd, (r,g,b), 5))
    return img

# ── Ingots ──

def _draw_ingot(color: tuple[int,int,int], light: tuple[int,int,int],
                dark: tuple[int,int,int], seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)

    # Trapezoid shape (classic MC ingot)
    # Top face
    d.polygon([(4,4),(11,4),(13,6),(2,6)], fill=(*light, 255))
    # Front face
    d.rectangle([2, 7, 13, 11], fill=(*color, 255))
    # Bottom
    d.rectangle([2, 11, 13, 11], fill=(*dark, 255))
    # Side shadow (right)
    d.polygon([(11,4),(13,6),(13,11),(11,11)], fill=(*dark, 255))
    # Highlight top-left
    d.line([(4,4),(11,4)], fill=(*light, 255))
    d.line([(2,6),(2,11)], fill=(*light, 255))
    # Noise
    for y in range(4, 12):
        for x in range(2, 14):
            r,g,b,a = img.getpixel((x,y))
            if a > 0:
                img.putpixel((x,y), noise(rnd, (r,g,b), 6))
    return img

# ── Misc items ──

def _draw_lunar_stick(seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rnd = random.Random(seed)
    stick = (140, 150, 165)
    stick_d = (105, 115, 130)
    # Diagonal stick
    for i in range(12):
        x = 5 + i // 2
        y = 2 + i
        if 0 <= x < 16 and 0 <= y < 16:
            img.putpixel((x, y), noise(rnd, stick, 8))
        if 0 <= x+1 < 16 and 0 <= y < 16:
            img.putpixel((x+1, y), noise(rnd, stick_d, 8))
    return img

def _draw_lunar_boss_head(seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    skin = (40, 20, 60)
    skin_l = (65, 35, 90)
    skin_d = (25, 12, 40)
    eye = (255, 40, 200)
    rune = (180, 60, 255)

    # Head shape
    d.rectangle([3, 2, 12, 12], fill=(*skin, 255))
    d.rectangle([4, 1, 11, 13], fill=(*skin, 255))
    # Crown/top
    d.rectangle([4, 1, 11, 2], fill=(*rune, 200))
    # Eyes
    d.rectangle([5, 6, 6, 7], fill=(*eye, 255))
    d.rectangle([9, 6, 10, 7], fill=(*eye, 255))
    # Mouth
    d.rectangle([6, 10, 9, 10], fill=(*skin_d, 255))
    # Shading
    d.line([(3,2),(3,12)], fill=(*skin_l, 255))
    d.line([(12,2),(12,12)], fill=(*skin_d, 255))
    # Rune marks
    d.point((5, 4), fill=(*rune, 180))
    d.point((10, 4), fill=(*rune, 180))
    # Noise
    for y in range(2, 13):
        for x in range(4, 12):
            r,g,b,a = img.getpixel((x,y))
            if a > 0 and (r,g,b) != eye and (r,g,b) != rune[:3]:
                img.putpixel((x,y), noise(rnd, (r,g,b), 6))
    return img

def _draw_enceladus_ice_crystal(seed: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    outline = (20, 90, 130, 255)
    fill1 = (60, 190, 240, 255)
    fill2 = (170, 245, 255, 255)
    sparkle = (200, 255, 255, 180)

    # Shard polygon
    poly = [(8,1),(12,5),(10,14),(6,15),(4,7)]
    d.polygon(poly, fill=fill1)
    d.line(poly + [poly[0]], fill=outline, width=1)
    # Inner highlight
    d.polygon([(8,3),(10,6),(9,12),(6,11),(6,7)], fill=fill2)
    # Sparkle
    for _ in range(12):
        x, y = rnd.randint(0,15), rnd.randint(0,15)
        if img.getpixel((x,y))[3] == 0 and rnd.random() < 0.25:
            img.putpixel((x,y), sparkle)
    return img


# ═══════════════════════════════════════════
# Main
# ═══════════════════════════════════════════

TOOL_DRAW = {
    "sword": _draw_sword,
    "pickaxe": _draw_pickaxe,
    "axe": _draw_axe,
    "shovel": _draw_shovel,
    "hoe": _draw_hoe,
    "spear": _draw_spear,
}

ARMOR_DRAW = {
    "helmet": _draw_helmet,
    "chestplate": _draw_chestplate,
    "leggings": _draw_leggings,
    "boots": _draw_boots,
}

# Which tools each material has
MATERIAL_TOOLS = {
    "lunar_iron": ["sword","pickaxe","axe","shovel","hoe","spear"],
    "mars_iron":  ["sword","pickaxe","axe","shovel","hoe"],
    "titanium":   ["sword","pickaxe","axe","shovel","hoe","spear"],
    "nickel":     ["sword","pickaxe","axe","shovel","hoe","spear"],
    "uranium":    ["sword","pickaxe","axe","shovel","hoe","spear"],
}

# Which materials have armor item icons
MATERIAL_ARMOR = ["lunar", "titanium", "nickel", "uranium"]
# Palette for lunar armor icons (uses lunar_iron palette)
PALETTES["lunar"] = PALETTES["lunar_iron"]

def main() -> None:
    print("Regenerating item textures (16x16)...")
    seed = 3000
    count = 0

    # ── Ingots ──
    ingot_configs = [
        ("lunar_iron_ingot", PALETTES["lunar_iron"]),
        ("mars_iron_ingot",  PALETTES["mars_iron"]),
        ("titanium_ingot",   PALETTES["titanium"]),
        ("nickel_ingot",     PALETTES["nickel"]),
        ("uranium_ingot",    PALETTES["uranium"]),
    ]
    for name, pal in ingot_configs:
        save(os.path.join(ITEM, f"{name}.png"),
             _draw_ingot(pal["main"], pal["light"], pal["dark"], seed))
        seed += 1; count += 1

    # ── Misc ──
    save(os.path.join(ITEM, "lunar_stick.png"), _draw_lunar_stick(seed))
    seed += 1; count += 1
    save(os.path.join(ITEM, "lunar_boss_head.png"), _draw_lunar_boss_head(seed))
    seed += 1; count += 1
    save(os.path.join(ITEM, "enceladus_ice_crystal.png"), _draw_enceladus_ice_crystal(seed))
    seed += 1; count += 1

    # ── Tools ──
    for mat_name, tools in MATERIAL_TOOLS.items():
        pal = PALETTES[mat_name]
        for tool_name in tools:
            fname = f"{mat_name}_{tool_name}.png"
            save(os.path.join(ITEM, fname), TOOL_DRAW[tool_name](pal, seed))
            seed += 1; count += 1

    # ── Armor items ──
    for mat_name in MATERIAL_ARMOR:
        pal = PALETTES[mat_name]
        for armor_name in ARMOR_DRAW:
            fname = f"{mat_name}_{armor_name}.png"
            save(os.path.join(ITEM, fname), ARMOR_DRAW[armor_name](pal, seed))
            seed += 1; count += 1

    print(f"\nDone! {count} item textures regenerated.")


if __name__ == "__main__":
    main()

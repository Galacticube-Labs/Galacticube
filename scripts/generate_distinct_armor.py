#!/usr/bin/env python3
"""
Generate visually DISTINCT armor for titanium, nickel, and uranium.
Each material has a unique design language:
  - Titanium: Sleek futuristic, cyan-silver, angular tech lines
  - Nickel:   Heavy industrial, warm gold-bronze, rivets & thick plates
  - Uranium:  Radioactive, dark green-black, glowing green veins/spots

Outputs: 6 armor layers (64x32) + 12 item icons (16x16)
"""
from __future__ import annotations
import os, random
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ARMOR = os.path.join(ROOT, "src/main/resources/assets/galacticube/textures/models/armor")
ITEM = os.path.join(ROOT, "src/main/resources/assets/galacticube/textures/item")

def clamp(v: int) -> int:
    return max(0, min(255, v))

def save(path: str, img: Image.Image) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("  [OK]", os.path.relpath(path, ROOT))

def noise(rnd: random.Random, base: tuple, sp: int = 10) -> tuple:
    return tuple(clamp(base[i]+rnd.randint(-sp,sp)) for i in range(3)) + (255,)

def fill_noisy(img: Image.Image, rnd: random.Random,
               x0: int, y0: int, x1: int, y1: int,
               color: tuple, sp: int = 8) -> None:
    for yy in range(y0, min(y1+1, img.height)):
        for xx in range(x0, min(x1+1, img.width)):
            img.putpixel((xx, yy), noise(rnd, color, sp))

def fill_solid(img: Image.Image, x0: int, y0: int, x1: int, y1: int,
               color: tuple) -> None:
    d = ImageDraw.Draw(img)
    d.rectangle([x0, y0, x1, y1], fill=color)


# ═══════════════════════════════════════════
# TITANIUM — Sleek, futuristic, cyan-silver
# ═══════════════════════════════════════════

def titanium_layer1(seed: int) -> Image.Image:
    rnd = random.Random(seed)
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    base = (185, 205, 220)
    dark = (145, 165, 185)
    light = (220, 238, 252)
    accent = (60, 200, 235)  # Cyan tech accent
    accent2 = (40, 170, 210)

    # HEAD
    fill_noisy(img, rnd, 8, 0, 15, 7, base)
    fill_noisy(img, rnd, 16, 0, 23, 7, dark)
    fill_noisy(img, rnd, 8, 8, 15, 15, base, 5)
    # Visor — wide cyan strip
    fill_solid(img, 9, 10, 14, 12, (*accent, 255))
    fill_solid(img, 10, 11, 13, 11, (*light, 200))
    fill_noisy(img, rnd, 0, 8, 7, 15, dark, 5)
    fill_noisy(img, rnd, 16, 8, 23, 15, dark, 5)
    fill_noisy(img, rnd, 24, 8, 31, 15, base, 5)
    # Tech line on top
    fill_solid(img, 9, 8, 14, 8, (*accent, 220))

    # BODY — angular panels
    fill_noisy(img, rnd, 20, 16, 27, 19, light, 4)
    fill_noisy(img, rnd, 28, 16, 35, 19, dark, 4)
    fill_noisy(img, rnd, 20, 20, 27, 31, base)
    # Diagonal tech stripes
    for i in range(6):
        x1 = 21 + i
        y1 = 22 + i
        if y1 < 32 and x1 < 28:
            fill_solid(img, x1, y1, x1, y1, (*accent, 230))
    for i in range(6):
        x1 = 26 - i
        y1 = 22 + i
        if y1 < 32 and x1 >= 20:
            fill_solid(img, x1, y1, x1, y1, (*accent2, 200))
    fill_noisy(img, rnd, 16, 20, 19, 31, dark)
    fill_noisy(img, rnd, 28, 20, 31, 31, dark)
    fill_noisy(img, rnd, 32, 20, 39, 31, base)
    # Cyan border line
    fill_solid(img, 20, 20, 27, 20, (*accent, 255))

    # RIGHT ARM — angular shoulder
    fill_noisy(img, rnd, 44, 16, 47, 19, light, 4)
    fill_noisy(img, rnd, 48, 16, 51, 19, dark, 4)
    fill_noisy(img, rnd, 40, 20, 43, 31, dark)
    fill_noisy(img, rnd, 44, 20, 47, 31, base)
    fill_noisy(img, rnd, 48, 20, 51, 31, dark)
    fill_noisy(img, rnd, 52, 20, 55, 31, base)
    # Shoulder accent plate
    fill_solid(img, 44, 20, 47, 22, (*accent, 240))
    fill_solid(img, 45, 21, 46, 21, (*light, 255))
    # Arm tech line
    fill_solid(img, 45, 25, 45, 30, (*accent2, 180))
    return img

def titanium_layer2(seed: int) -> Image.Image:
    rnd = random.Random(seed)
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    base = (185, 205, 220)
    dark = (145, 165, 185)
    light = (220, 238, 252)
    accent = (60, 200, 235)

    # RIGHT LEG
    fill_noisy(img, rnd, 4, 16, 7, 19, light, 4)
    fill_noisy(img, rnd, 8, 16, 11, 19, dark, 4)
    fill_noisy(img, rnd, 0, 20, 3, 31, dark)
    fill_noisy(img, rnd, 4, 20, 7, 31, base)
    fill_noisy(img, rnd, 8, 20, 11, 31, dark)
    fill_noisy(img, rnd, 12, 20, 15, 31, base)
    # Knee accent
    fill_solid(img, 5, 26, 6, 27, (*accent, 230))
    # Tech stripe down leg
    fill_solid(img, 6, 22, 6, 30, (*accent, 150))

    # BELT / BODY OVERLAY
    fill_noisy(img, rnd, 20, 16, 27, 19, light, 4)
    fill_noisy(img, rnd, 28, 16, 35, 19, dark, 4)
    fill_noisy(img, rnd, 20, 20, 27, 31, base)
    fill_solid(img, 20, 20, 27, 21, (*accent, 255))
    fill_noisy(img, rnd, 16, 20, 19, 31, dark)
    fill_noisy(img, rnd, 28, 20, 31, 31, dark)
    fill_noisy(img, rnd, 32, 20, 39, 31, base)
    fill_solid(img, 32, 20, 39, 21, (*accent, 200))
    return img


# ═══════════════════════════════════════════
# NICKEL — Heavy, industrial, warm gold-bronze
# ═══════════════════════════════════════════

def nickel_layer1(seed: int) -> Image.Image:
    rnd = random.Random(seed)
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    base = (180, 168, 138)
    dark = (140, 130, 100)
    light = (215, 205, 175)
    accent = (210, 180, 80)  # Gold accent
    rivet = (160, 150, 120)

    # HEAD — bulky rounded
    fill_noisy(img, rnd, 8, 0, 15, 7, base)
    fill_noisy(img, rnd, 16, 0, 23, 7, dark)
    fill_noisy(img, rnd, 8, 8, 15, 15, base, 5)
    # Narrow visor slit
    fill_solid(img, 9, 11, 14, 11, (*dark, 255))
    fill_solid(img, 10, 11, 13, 11, (40, 35, 30, 255))
    fill_noisy(img, rnd, 0, 8, 7, 15, dark, 5)
    fill_noisy(img, rnd, 16, 8, 23, 15, dark, 5)
    fill_noisy(img, rnd, 24, 8, 31, 15, base, 5)
    # Rivets on sides
    for y in [9, 12, 14]:
        fill_solid(img, 1, y, 1, y, (*accent, 255))
        fill_solid(img, 22, y, 22, y, (*accent, 255))
    # Top ridge
    fill_solid(img, 9, 8, 14, 8, (*accent, 240))

    # BODY — heavy plates with rivets
    fill_noisy(img, rnd, 20, 16, 27, 19, light, 4)
    fill_noisy(img, rnd, 28, 16, 35, 19, dark, 4)
    fill_noisy(img, rnd, 20, 20, 27, 31, base)
    # Central plate divider
    fill_solid(img, 23, 20, 24, 31, (*dark, 255))
    # Rivets (gold dots)
    for y in [22, 25, 28]:
        fill_solid(img, 21, y, 21, y, (*accent, 255))
        fill_solid(img, 26, y, 26, y, (*accent, 255))
    # Bottom plate edge
    fill_solid(img, 20, 30, 27, 31, (*dark, 255))
    fill_noisy(img, rnd, 16, 20, 19, 31, dark)
    fill_noisy(img, rnd, 28, 20, 31, 31, dark)
    fill_noisy(img, rnd, 32, 20, 39, 31, base)
    fill_solid(img, 32, 30, 39, 31, (*dark, 255))

    # RIGHT ARM — thick shoulder pad
    fill_noisy(img, rnd, 44, 16, 47, 19, light, 4)
    fill_noisy(img, rnd, 48, 16, 51, 19, dark, 4)
    fill_noisy(img, rnd, 40, 20, 43, 31, dark)
    fill_noisy(img, rnd, 44, 20, 47, 31, base)
    fill_noisy(img, rnd, 48, 20, 51, 31, dark)
    fill_noisy(img, rnd, 52, 20, 55, 31, base)
    # Thick shoulder plate
    fill_solid(img, 44, 20, 47, 23, (*accent, 220))
    fill_solid(img, 45, 21, 46, 22, (*light, 255))
    # Rivet
    fill_solid(img, 45, 26, 45, 26, (*accent, 255))
    return img

def nickel_layer2(seed: int) -> Image.Image:
    rnd = random.Random(seed)
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    base = (180, 168, 138)
    dark = (140, 130, 100)
    light = (215, 205, 175)
    accent = (210, 180, 80)

    # RIGHT LEG
    fill_noisy(img, rnd, 4, 16, 7, 19, light, 4)
    fill_noisy(img, rnd, 8, 16, 11, 19, dark, 4)
    fill_noisy(img, rnd, 0, 20, 3, 31, dark)
    fill_noisy(img, rnd, 4, 20, 7, 31, base)
    fill_noisy(img, rnd, 8, 20, 11, 31, dark)
    fill_noisy(img, rnd, 12, 20, 15, 31, base)
    # Heavy knee guard
    fill_solid(img, 4, 26, 7, 28, (*dark, 255))
    fill_solid(img, 5, 27, 6, 27, (*accent, 255))
    # Plate edge
    fill_solid(img, 4, 31, 7, 31, (*dark, 255))

    # BELT — thick with buckle
    fill_noisy(img, rnd, 20, 16, 27, 19, light, 4)
    fill_noisy(img, rnd, 28, 16, 35, 19, dark, 4)
    fill_noisy(img, rnd, 20, 20, 27, 31, base)
    fill_solid(img, 20, 20, 27, 22, (*dark, 255))  # Thick belt
    fill_solid(img, 23, 20, 24, 21, (*accent, 255))  # Buckle
    fill_noisy(img, rnd, 16, 20, 19, 31, dark)
    fill_noisy(img, rnd, 28, 20, 31, 31, dark)
    fill_noisy(img, rnd, 32, 20, 39, 31, base)
    fill_solid(img, 32, 20, 39, 22, (*dark, 255))
    return img


# ═══════════════════════════════════════════
# URANIUM — Radioactive, dark green + glow
# ═══════════════════════════════════════════

def uranium_layer1(seed: int) -> Image.Image:
    rnd = random.Random(seed)
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    base = (45, 55, 42)
    dark = (30, 38, 28)
    light = (65, 80, 58)
    glow = (100, 230, 60)   # Radioactive green glow
    glow2 = (60, 180, 40)

    # HEAD
    fill_noisy(img, rnd, 8, 0, 15, 7, base)
    fill_noisy(img, rnd, 16, 0, 23, 7, dark)
    fill_noisy(img, rnd, 8, 8, 15, 15, base, 5)
    # Glowing visor
    fill_solid(img, 9, 10, 14, 12, (*glow, 255))
    fill_solid(img, 10, 11, 13, 11, (180, 255, 120, 255))
    fill_noisy(img, rnd, 0, 8, 7, 15, dark, 5)
    fill_noisy(img, rnd, 16, 8, 23, 15, dark, 5)
    fill_noisy(img, rnd, 24, 8, 31, 15, base, 5)
    # Glow veins on helmet sides
    fill_solid(img, 2, 10, 2, 13, (*glow2, 180))
    fill_solid(img, 21, 10, 21, 13, (*glow2, 180))

    # BODY — dark with glowing veins
    fill_noisy(img, rnd, 20, 16, 27, 19, light, 4)
    fill_noisy(img, rnd, 28, 16, 35, 19, dark, 4)
    fill_noisy(img, rnd, 20, 20, 27, 31, base)
    # Glowing vein pattern (Y shape)
    fill_solid(img, 23, 20, 24, 24, (*glow, 200))
    fill_solid(img, 22, 24, 22, 28, (*glow2, 180))
    fill_solid(img, 25, 24, 25, 28, (*glow2, 180))
    # Warning symbol area (center dot)
    fill_solid(img, 23, 26, 24, 27, (*glow, 255))
    fill_noisy(img, rnd, 16, 20, 19, 31, dark)
    fill_noisy(img, rnd, 28, 20, 31, 31, dark)
    fill_noisy(img, rnd, 32, 20, 39, 31, base)
    # Glow spots on back
    fill_solid(img, 35, 23, 35, 23, (*glow, 200))
    fill_solid(img, 35, 28, 35, 28, (*glow, 200))

    # RIGHT ARM — dark with glow stripe
    fill_noisy(img, rnd, 44, 16, 47, 19, light, 4)
    fill_noisy(img, rnd, 48, 16, 51, 19, dark, 4)
    fill_noisy(img, rnd, 40, 20, 43, 31, dark)
    fill_noisy(img, rnd, 44, 20, 47, 31, base)
    fill_noisy(img, rnd, 48, 20, 51, 31, dark)
    fill_noisy(img, rnd, 52, 20, 55, 31, base)
    # Glow stripe down arm
    fill_solid(img, 45, 20, 46, 20, (*glow, 240))
    fill_solid(img, 45, 23, 45, 30, (*glow2, 160))
    # Shoulder glow dot
    fill_solid(img, 46, 21, 46, 22, (*glow, 200))
    return img

def uranium_layer2(seed: int) -> Image.Image:
    rnd = random.Random(seed)
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    base = (45, 55, 42)
    dark = (30, 38, 28)
    light = (65, 80, 58)
    glow = (100, 230, 60)
    glow2 = (60, 180, 40)

    # RIGHT LEG
    fill_noisy(img, rnd, 4, 16, 7, 19, light, 4)
    fill_noisy(img, rnd, 8, 16, 11, 19, dark, 4)
    fill_noisy(img, rnd, 0, 20, 3, 31, dark)
    fill_noisy(img, rnd, 4, 20, 7, 31, base)
    fill_noisy(img, rnd, 8, 20, 11, 31, dark)
    fill_noisy(img, rnd, 12, 20, 15, 31, base)
    # Glow knee
    fill_solid(img, 5, 26, 6, 27, (*glow, 220))
    # Glow line
    fill_solid(img, 5, 22, 5, 30, (*glow2, 130))

    # BELT
    fill_noisy(img, rnd, 20, 16, 27, 19, light, 4)
    fill_noisy(img, rnd, 28, 16, 35, 19, dark, 4)
    fill_noisy(img, rnd, 20, 20, 27, 31, base)
    # Glow belt
    fill_solid(img, 20, 20, 27, 21, (*glow, 200))
    fill_solid(img, 23, 20, 24, 20, (*glow, 255))
    fill_noisy(img, rnd, 16, 20, 19, 31, dark)
    fill_noisy(img, rnd, 28, 20, 31, 31, dark)
    fill_noisy(img, rnd, 32, 20, 39, 31, base)
    fill_solid(img, 32, 20, 39, 21, (*glow2, 180))
    return img


# ═══════════════════════════════════════════
# Item icons (16x16) — distinct per material
# ═══════════════════════════════════════════

def _icon_helmet(base, dark, light, accent, seed, style) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    # Dome shape
    d.rectangle([4, 3, 11, 12], fill=(*base, 255))
    d.rectangle([3, 5, 12, 10], fill=(*base, 255))
    # Top/sides
    d.rectangle([5, 3, 10, 3], fill=(*light, 255))
    d.line([(3,5),(3,10)], fill=(*light, 255))
    d.line([(12,5),(12,10)], fill=(*dark, 255))
    d.rectangle([5, 11, 10, 12], fill=(*dark, 255))
    if style == "titanium":
        # Wide cyan visor
        d.rectangle([5, 6, 10, 9], fill=(*accent, 255))
        d.rectangle([6, 7, 9, 8], fill=(180, 240, 255, 255))
        d.line([(5,3),(10,3)], fill=(*accent, 220))
    elif style == "nickel":
        # Narrow slit visor
        d.rectangle([5, 7, 10, 8], fill=(40, 35, 30, 255))
        # Rivets
        d.point((4, 6), fill=(*accent, 255))
        d.point((11, 6), fill=(*accent, 255))
        d.point((4, 10), fill=(*accent, 255))
        d.point((11, 10), fill=(*accent, 255))
    elif style == "uranium":
        # Glowing visor
        d.rectangle([5, 6, 10, 9], fill=(*accent, 255))
        d.rectangle([6, 7, 9, 8], fill=(180, 255, 120, 255))
        # Glow dots on sides
        d.point((3, 7), fill=(*accent, 200))
        d.point((12, 7), fill=(*accent, 200))
    # Noise
    for y in range(4, 12):
        for x in range(4, 12):
            r,g,b,a = img.getpixel((x,y))
            if a > 0 and (r,g,b) != accent and (r,g,b) not in [(180,240,255),(40,35,30),(180,255,120)]:
                img.putpixel((x,y), noise(rnd, (r,g,b), 5))
    return img

def _icon_chestplate(base, dark, light, accent, seed, style) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    d.rectangle([3, 1, 12, 3], fill=(*base, 255))
    d.rectangle([4, 4, 11, 13], fill=(*base, 255))
    d.rectangle([2, 2, 3, 10], fill=(*dark, 255))
    d.rectangle([12, 2, 13, 10], fill=(*dark, 255))
    d.rectangle([3, 1, 12, 1], fill=(*light, 255))
    d.line([(4,13),(11,13)], fill=(*dark, 255))
    if style == "titanium":
        # Diagonal tech lines
        for i in range(4):
            x1, y1 = 5 + i, 5 + i
            if x1 < 12 and y1 < 13:
                d.point((x1, y1), fill=(*accent, 230))
        for i in range(4):
            x1, y1 = 10 - i, 5 + i
            if x1 >= 4:
                d.point((x1, y1), fill=(*accent, 200))
        d.line([(4,4),(11,4)], fill=(*accent, 255))
    elif style == "nickel":
        # Central divider + rivets
        d.line([(7,2),(7,13)], fill=(*dark, 255))
        d.line([(8,2),(8,13)], fill=(*dark, 255))
        for y in [4, 7, 10]:
            d.point((5, y), fill=(*accent, 255))
            d.point((10, y), fill=(*accent, 255))
        d.rectangle([4, 12, 11, 12], fill=(*dark, 255))
    elif style == "uranium":
        # Glowing vein Y
        d.line([(7,3),(7,8)], fill=(*accent, 240))
        d.line([(8,3),(8,8)], fill=(*accent, 240))
        d.point((6, 8), fill=(*accent, 200))
        d.point((9, 8), fill=(*accent, 200))
        d.point((5, 9), fill=(*accent, 160))
        d.point((10, 9), fill=(*accent, 160))
    for y in range(2, 13):
        for x in range(3, 13):
            r,g,b,a = img.getpixel((x,y))
            if a > 0 and (r,g,b) != accent:
                img.putpixel((x,y), noise(rnd, (r,g,b), 5))
    return img

def _icon_leggings(base, dark, light, accent, seed, style) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    d.rectangle([4, 1, 7, 14], fill=(*base, 255))
    d.rectangle([8, 1, 11, 14], fill=(*base, 255))
    d.rectangle([4, 1, 11, 2], fill=(*light, 255))
    d.line([(7,3),(7,14)], fill=(*dark, 255))
    d.line([(8,3),(8,14)], fill=(*light, 255))
    d.rectangle([4, 13, 7, 14], fill=(*dark, 255))
    d.rectangle([8, 13, 11, 14], fill=(*dark, 255))
    if style == "titanium":
        # Tech stripe
        d.line([(6,4),(6,12)], fill=(*accent, 170))
        d.line([(9,4),(9,12)], fill=(*accent, 170))
        d.rectangle([5, 8, 6, 9], fill=(*accent, 230))
        d.rectangle([9, 8, 10, 9], fill=(*accent, 230))
    elif style == "nickel":
        # Heavy knee guards
        d.rectangle([4, 8, 7, 10], fill=(*dark, 255))
        d.rectangle([8, 8, 11, 10], fill=(*dark, 255))
        d.point((5, 9), fill=(*accent, 255))
        d.point((10, 9), fill=(*accent, 255))
        d.rectangle([4, 1, 11, 2], fill=(*accent, 200))
    elif style == "uranium":
        d.line([(5,3),(5,12)], fill=(*accent, 140))
        d.line([(10,3),(10,12)], fill=(*accent, 140))
        d.point((5, 8), fill=(*accent, 255))
        d.point((10, 8), fill=(*accent, 255))
    for y in range(2, 14):
        for x in range(4, 12):
            r,g,b,a = img.getpixel((x,y))
            if a > 0 and (r,g,b) != accent:
                img.putpixel((x,y), noise(rnd, (r,g,b), 5))
    return img

def _icon_boots(base, dark, light, accent, seed, style) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(seed)
    # Left boot
    d.rectangle([2, 6, 6, 14], fill=(*base, 255))
    d.rectangle([1, 12, 7, 14], fill=(*dark, 255))
    d.line([(2,6),(6,6)], fill=(*light, 255))
    # Right boot
    d.rectangle([9, 6, 13, 14], fill=(*base, 255))
    d.rectangle([8, 12, 14, 14], fill=(*dark, 255))
    d.line([(9,6),(13,6)], fill=(*light, 255))
    if style == "titanium":
        d.rectangle([3, 8, 5, 9], fill=(*accent, 220))
        d.rectangle([10, 8, 12, 9], fill=(*accent, 220))
    elif style == "nickel":
        d.rectangle([1, 14, 7, 14], fill=(*dark, 255))
        d.rectangle([8, 14, 14, 14], fill=(*dark, 255))
        d.point((4, 10), fill=(*accent, 255))
        d.point((11, 10), fill=(*accent, 255))
    elif style == "uranium":
        d.line([(3,8),(3,13)], fill=(*accent, 150))
        d.line([(12,8),(12,13)], fill=(*accent, 150))
        d.point((3, 10), fill=(*accent, 255))
        d.point((12, 10), fill=(*accent, 255))
    for y in range(6, 15):
        for x in range(1, 15):
            r,g,b,a = img.getpixel((x,y))
            if a > 0 and (r,g,b) != accent:
                img.putpixel((x,y), noise(rnd, (r,g,b), 5))
    return img


# ═══════════════════════════════════════════
# Main
# ═══════════════════════════════════════════

MATERIAL_CONFIGS = {
    "titanium": {
        "base": (185, 205, 220),
        "dark": (145, 165, 185),
        "light": (220, 238, 252),
        "accent": (60, 200, 235),
        "layer1_fn": titanium_layer1,
        "layer2_fn": titanium_layer2,
    },
    "nickel": {
        "base": (180, 168, 138),
        "dark": (140, 130, 100),
        "light": (215, 205, 175),
        "accent": (210, 180, 80),
        "layer1_fn": nickel_layer1,
        "layer2_fn": nickel_layer2,
    },
    "uranium": {
        "base": (45, 55, 42),
        "dark": (30, 38, 28),
        "light": (65, 80, 58),
        "accent": (100, 230, 60),
        "layer1_fn": uranium_layer1,
        "layer2_fn": uranium_layer2,
    },
}

def main():
    print("Generating DISTINCT armor for titanium, nickel, uranium...")
    seed = 9000
    count = 0

    for mat_name, cfg in MATERIAL_CONFIGS.items():
        # Armor layers (64x32)
        save(os.path.join(ARMOR, f"{mat_name}_layer_1.png"), cfg["layer1_fn"](seed))
        seed += 1; count += 1
        save(os.path.join(ARMOR, f"{mat_name}_layer_2.png"), cfg["layer2_fn"](seed))
        seed += 1; count += 1

        # Item icons (16x16)
        b, dk, lt, ac = cfg["base"], cfg["dark"], cfg["light"], cfg["accent"]
        save(os.path.join(ITEM, f"{mat_name}_helmet.png"), _icon_helmet(b, dk, lt, ac, seed, mat_name))
        seed += 1; count += 1
        save(os.path.join(ITEM, f"{mat_name}_chestplate.png"), _icon_chestplate(b, dk, lt, ac, seed, mat_name))
        seed += 1; count += 1
        save(os.path.join(ITEM, f"{mat_name}_leggings.png"), _icon_leggings(b, dk, lt, ac, seed, mat_name))
        seed += 1; count += 1
        save(os.path.join(ITEM, f"{mat_name}_boots.png"), _icon_boots(b, dk, lt, ac, seed, mat_name))
        seed += 1; count += 1

    print(f"\nDone! {count} distinct armor textures generated.")

if __name__ == "__main__":
    main()

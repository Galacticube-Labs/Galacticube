#!/usr/bin/env python3
"""
Generate armor model layer textures (64x32) for ALL armor materials.
These are the textures visible in F5 (third-person) view on the player model.

Minecraft armor UV layout (64x32):
  layer_1 = helmet + chestplate + boots
  layer_2 = leggings

Output files (in textures/models/armor/):
  space_layer_1.png, space_layer_2.png
  lunar_iron_layer_1.png, lunar_iron_layer_2.png
  titanium_layer_1.png, titanium_layer_2.png
  nickel_layer_1.png, nickel_layer_2.png
  uranium_layer_1.png, uranium_layer_2.png
"""
from __future__ import annotations
import os, random
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ARMOR = os.path.join(ROOT, "src/main/resources/assets/galacticube/textures/models/armor")

def clamp(v: int) -> int:
    return max(0, min(255, v))

def save(path: str, img: Image.Image) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("  [OK]", os.path.relpath(path, ROOT))

# ── Material color palettes ──
MATERIALS = {
    "space": {
        "base": (215, 222, 235),
        "dark": (175, 185, 200),
        "light": (240, 245, 252),
        "accent": (45, 100, 200),
        "accent2": (70, 140, 240),
    },
    "lunar_iron": {
        "base": (130, 140, 155),
        "dark": (95, 102, 115),
        "light": (165, 175, 190),
        "accent": (80, 90, 110),
        "accent2": (110, 120, 140),
    },
    "titanium": {
        "base": (185, 200, 215),
        "dark": (140, 155, 175),
        "light": (220, 235, 248),
        "accent": (100, 180, 210),
        "accent2": (130, 200, 230),
    },
    "nickel": {
        "base": (175, 170, 150),
        "dark": (135, 130, 110),
        "light": (210, 205, 185),
        "accent": (200, 185, 100),
        "accent2": (220, 210, 130),
    },
    "uranium": {
        "base": (60, 80, 55),
        "dark": (40, 55, 38),
        "light": (85, 110, 78),
        "accent": (80, 210, 60),
        "accent2": (120, 240, 90),
    },
}

def _noise_pixel(rnd: random.Random, base: tuple[int,int,int], spread: int = 10) -> tuple[int,int,int,int]:
    return (clamp(base[0]+rnd.randint(-spread,spread)),
            clamp(base[1]+rnd.randint(-spread,spread)),
            clamp(base[2]+rnd.randint(-spread,spread)), 255)

def _fill_noisy(img: Image.Image, rnd: random.Random,
                x0: int, y0: int, x1: int, y1: int,
                color: tuple[int,int,int], spread: int = 8) -> None:
    for yy in range(y0, min(y1+1, img.height)):
        for xx in range(x0, min(x1+1, img.width)):
            img.putpixel((xx, yy), _noise_pixel(rnd, color, spread))

def _fill_solid(img: Image.Image, x0: int, y0: int, x1: int, y1: int,
                color: tuple[int,int,int,int]) -> None:
    d = ImageDraw.Draw(img)
    d.rectangle([x0, y0, x1, y1], fill=color)

def generate_layer(mat_name: str, layer: int, seed: int) -> Image.Image:
    """Generate a 64x32 armor layer texture."""
    m = MATERIALS[mat_name]
    base = m["base"]
    dark = m["dark"]
    light = m["light"]
    accent = m["accent"]
    accent2 = m["accent2"]
    rnd = random.Random(seed)
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))

    if layer == 1:
        # ── HEAD (helmet) ──
        # Top: (8,0)-(15,7)
        _fill_noisy(img, rnd, 8, 0, 15, 7, base)
        # Bottom: (16,0)-(23,7)
        _fill_noisy(img, rnd, 16, 0, 23, 7, dark)
        # Front: (8,8)-(15,15)
        _fill_noisy(img, rnd, 8, 8, 15, 15, base, 6)
        # Visor accent stripe
        _fill_solid(img, 9, 11, 14, 12, (*accent, 255))
        _fill_solid(img, 10, 11, 13, 11, (*accent2, 255))
        # Right: (0,8)-(7,15)
        _fill_noisy(img, rnd, 0, 8, 7, 15, dark, 6)
        # Left: (16,8)-(23,15)
        _fill_noisy(img, rnd, 16, 8, 23, 15, dark, 6)
        # Back: (24,8)-(31,15)
        _fill_noisy(img, rnd, 24, 8, 31, 15, base, 6)
        # Back accent line
        _fill_solid(img, 27, 9, 28, 14, (*accent, 200))

        # ── BODY (chestplate) ──
        # Top: (20,16)-(27,19)
        _fill_noisy(img, rnd, 20, 16, 27, 19, light, 5)
        # Bottom: (28,16)-(35,19)
        _fill_noisy(img, rnd, 28, 16, 35, 19, dark, 5)
        # Front: (20,20)-(27,31)
        _fill_noisy(img, rnd, 20, 20, 27, 31, base)
        # Center accent stripe (vertical)
        _fill_solid(img, 23, 20, 24, 31, (*accent, 255))
        # Chest plate details
        _fill_solid(img, 21, 22, 22, 24, (*light, 255))
        _fill_solid(img, 25, 22, 26, 24, (*light, 255))
        # Right: (16,20)-(19,31)
        _fill_noisy(img, rnd, 16, 20, 19, 31, dark)
        # Left: (28,20)-(31,31)
        _fill_noisy(img, rnd, 28, 20, 31, 31, dark)
        # Back: (32,20)-(39,31)
        _fill_noisy(img, rnd, 32, 20, 39, 31, base)
        # Back accent
        _fill_solid(img, 35, 21, 36, 30, (*accent, 200))

        # ── RIGHT ARM (sleeve) ──
        # Top: (44,16)-(47,19)
        _fill_noisy(img, rnd, 44, 16, 47, 19, light, 5)
        # Bottom: (48,16)-(51,19)
        _fill_noisy(img, rnd, 48, 16, 51, 19, dark, 5)
        # Right: (40,20)-(43,31)
        _fill_noisy(img, rnd, 40, 20, 43, 31, dark)
        # Front: (44,20)-(47,31)
        _fill_noisy(img, rnd, 44, 20, 47, 31, base)
        # Left: (48,20)-(51,31)
        _fill_noisy(img, rnd, 48, 20, 51, 31, dark)
        # Back: (52,20)-(55,31)
        _fill_noisy(img, rnd, 52, 20, 55, 31, base)
        # Shoulder plate accent
        _fill_solid(img, 44, 20, 47, 21, (*accent, 255))
        _fill_solid(img, 52, 20, 55, 21, (*accent, 200))

    elif layer == 2:
        # ── LEGGINGS ──
        # Right leg
        # Top: (4,16)-(7,19)
        _fill_noisy(img, rnd, 4, 16, 7, 19, light, 5)
        # Bottom: (8,16)-(11,19)
        _fill_noisy(img, rnd, 8, 16, 11, 19, dark, 5)
        # Right: (0,20)-(3,31)
        _fill_noisy(img, rnd, 0, 20, 3, 31, dark)
        # Front: (4,20)-(7,31)
        _fill_noisy(img, rnd, 4, 20, 7, 31, base)
        # Left: (8,20)-(11,31)
        _fill_noisy(img, rnd, 8, 20, 11, 31, dark)
        # Back: (12,20)-(15,31)
        _fill_noisy(img, rnd, 12, 20, 15, 31, base)
        # Knee pad accent
        _fill_solid(img, 5, 26, 6, 28, (*accent, 255))

        # Belt area (body section in layer 2)
        # Top: (20,16)-(27,19)
        _fill_noisy(img, rnd, 20, 16, 27, 19, light, 5)
        # Bottom: (28,16)-(35,19)
        _fill_noisy(img, rnd, 28, 16, 35, 19, dark, 5)
        # Front: (20,20)-(27,31)
        _fill_noisy(img, rnd, 20, 20, 27, 31, base)
        # Belt stripe
        _fill_solid(img, 20, 20, 27, 21, (*accent, 255))
        # Right: (16,20)-(19,31)
        _fill_noisy(img, rnd, 16, 20, 19, 31, dark)
        # Left: (28,20)-(31,31)
        _fill_noisy(img, rnd, 28, 20, 31, 31, dark)
        # Back: (32,20)-(39,31)
        _fill_noisy(img, rnd, 32, 20, 39, 31, base)
        # Belt back
        _fill_solid(img, 32, 20, 39, 21, (*accent, 200))

    return img

def main() -> None:
    print("Generating armor model layers (F5 view)...")
    seed_base = 5000
    for i, mat_name in enumerate(MATERIALS):
        s = seed_base + i * 100
        save(os.path.join(ARMOR, f"{mat_name}_layer_1.png"), generate_layer(mat_name, 1, s))
        save(os.path.join(ARMOR, f"{mat_name}_layer_2.png"), generate_layer(mat_name, 2, s + 1))
    print("\nDone! 10 armor layer textures generated.")

if __name__ == "__main__":
    main()

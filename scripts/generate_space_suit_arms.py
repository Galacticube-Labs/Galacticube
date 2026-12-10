#!/usr/bin/env python3
"""
Generate a 64x64 player-skin-format texture for space suit arm overlay.
Only the arm areas are filled (everything else is transparent).
Used by SpaceSuitArmFeatureRenderer when the player wears the SPACE_PLATE chestplate.

MC 1.8+ player skin UV layout (64x64):
  Base layer:
    Right Arm: (40,16)-(55,31)
    Left Arm:  duplicated from right arm in older skins, separate in 1.8+

  The right arm box (4x12x4) unwrap at (40,16):
    Top:    (44,16)-(47,19)
    Bottom: (48,16)-(51,19)
    Right:  (40,20)-(43,31)  (outer side)
    Front:  (44,20)-(47,31)
    Left:   (48,20)-(51,31)  (inner side)
    Back:   (52,20)-(55,31)

  The left arm box at (32,48):
    Top:    (36,48)-(39,51)
    Bottom: (40,48)-(43,51)
    Right:  (32,52)-(35,63)
    Front:  (36,52)-(39,63)
    Left:   (40,52)-(43,63)
    Back:   (44,52)-(47,63)

  Overlay (outer layer) - slightly larger:
    Right Sleeve: (40,32)-(55,47) — same layout as right arm, shifted 16 down
    Left Sleeve:  (48,48)-(63,63)
"""
from __future__ import annotations
import os, random
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/galacticube/textures/models/armor/space_suit_arms.png")

def clamp(v: int) -> int:
    return max(0, min(255, v))

def noise(rnd: random.Random, base: tuple, sp: int = 8) -> tuple:
    return tuple(clamp(base[i]+rnd.randint(-sp,sp)) for i in range(3)) + (255,)

def fill_noisy(img: Image.Image, rnd: random.Random,
               x0: int, y0: int, x1: int, y1: int,
               color: tuple, sp: int = 6) -> None:
    for yy in range(y0, min(y1+1, 64)):
        for xx in range(x0, min(x1+1, 64)):
            img.putpixel((xx, yy), noise(rnd, color, sp))

def fill_arm_box(img: Image.Image, rnd: random.Random,
                 ox: int, oy: int,
                 base: tuple, dark: tuple, light: tuple, accent: tuple) -> None:
    """Fill a standard arm box UV area at (ox, oy) with space suit style."""
    # Top (4x4)
    fill_noisy(img, rnd, ox+4, oy, ox+7, oy+3, light, 4)
    # Bottom (4x4)
    fill_noisy(img, rnd, ox+8, oy, ox+11, oy+3, dark, 4)
    # Right side (4x12)
    fill_noisy(img, rnd, ox, oy+4, ox+3, oy+15, dark, 5)
    # Front (4x12)
    fill_noisy(img, rnd, ox+4, oy+4, ox+7, oy+15, base, 5)
    # Left side (4x12)
    fill_noisy(img, rnd, ox+8, oy+4, ox+11, oy+15, dark, 5)
    # Back (4x12)
    fill_noisy(img, rnd, ox+12, oy+4, ox+15, oy+15, base, 5)
    # Accent stripe down front
    for y in range(oy+4, oy+16):
        if 0 <= ox+5 < 64 and 0 <= y < 64:
            img.putpixel((ox+5, y), noise(rnd, accent, 4))
    # Shoulder cap highlight
    fill_noisy(img, rnd, ox+4, oy+4, ox+7, oy+5, light, 3)

def main() -> None:
    print("Generating space suit arms texture (64x64 skin format)...")
    rnd = random.Random(42)
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))

    base = (210, 218, 230)   # Space suit white-grey
    dark = (170, 180, 195)
    light = (235, 240, 250)
    accent = (50, 110, 200)  # Blue accent

    # Right arm base layer at (40, 16)
    fill_arm_box(img, rnd, 40, 16, base, dark, light, accent)

    # Right arm overlay (sleeve) at (40, 32)
    fill_arm_box(img, rnd, 40, 32, base, dark, light, accent)

    # Left arm base layer at (32, 48)
    fill_arm_box(img, rnd, 32, 48, base, dark, light, accent)

    # Left arm overlay (sleeve) at (48, 48)
    fill_arm_box(img, rnd, 48, 48, base, dark, light, accent)

    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    img.save(OUT)
    print(f"  [OK] {os.path.relpath(OUT, ROOT)}")
    print("Done!")

if __name__ == "__main__":
    main()

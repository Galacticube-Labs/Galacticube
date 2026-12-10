#!/usr/bin/env python3
"""
Generate textures for the Ship Constructor block + its GUI background.

Outputs:
  - src/main/resources/assets/galacticube/textures/block/ship_constructor.png
  - src/main/resources/assets/galacticube/textures/gui/ship_constructor.png
"""

from __future__ import annotations

import os
import random
from PIL import Image, ImageDraw, ImageFont

ROOT_BLOCK = "src/main/resources/assets/galacticube/textures/block"
ROOT_GUI = "src/main/resources/assets/galacticube/textures/gui"


def clamp(v: int) -> int:
    return max(0, min(255, v))


def save(path: str, img: Image.Image) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("Wrote", path)


def ship_constructor_block() -> Image.Image:
    """16x16 block texture: dark metal + neon grid + little screen."""
    rnd = random.Random(424242)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = img.load()

    base = (45, 52, 64)
    for y in range(16):
        for x in range(16):
            n = rnd.randint(-10, 10)
            r = clamp(base[0] + n)
            g = clamp(base[1] + n)
            b = clamp(base[2] + n)
            if rnd.random() < 0.05:
                r = clamp(r - 18)
                g = clamp(g - 18)
                b = clamp(b - 18)
            px[x, y] = (r, g, b, 255)

    d = ImageDraw.Draw(img)
    neon = (70, 160, 255, 255)
    neon2 = (120, 220, 255, 255)
    # panel lines
    for x in (2, 7, 13):
        d.line([x, 0, x, 15], fill=(65, 75, 92, 255), width=1)
    for y in (3, 8, 12):
        d.line([0, y, 15, y], fill=(65, 75, 92, 255), width=1)

    # small "screen"
    d.rectangle([9, 2, 14, 6], fill=(15, 25, 40, 255))
    d.rectangle([10, 3, 13, 5], fill=(25, 60, 95, 255))
    # pixels on screen
    for _ in range(8):
        x = rnd.randint(10, 13)
        y = rnd.randint(3, 5)
        d.point((x, y), fill=neon2)

    # neon corners
    for (x, y) in [(1, 1), (14, 1), (1, 14), (14, 14)]:
        d.point((x, y), fill=neon)

    return img


def ship_constructor_gui() -> Image.Image:
    """256x256 GUI texture (vanilla-style) with a 176x166 usable region at the top-left.

    We keep it strictly aligned to our current slot layout:
      - 3x3 inputs at (30,17)
      - output slot at (124,35)
      - player inventory area starts at y=84
    """
    tex_w, tex_h = 256, 256
    w, h = 176, 166
    rnd = random.Random(1337)
    img = Image.new("RGBA", (tex_w, tex_h), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    # Base panel (subtle metal, no stars)
    base = (198, 198, 198, 255)
    inner = (220, 220, 220, 255)
    dark = (140, 140, 140, 255)
    darker = (90, 90, 90, 255)
    highlight = (255, 255, 255, 255)

    # Main background panel
    d.rectangle([0, 0, w - 1, h - 1], fill=base)
    # Slight noise for texture
    for _ in range(1200):
        x = rnd.randint(0, w - 1)
        y = rnd.randint(0, h - 1)
        n = rnd.randint(-8, 8)
        r = clamp(base[0] + n)
        g = clamp(base[1] + n)
        b = clamp(base[2] + n)
        d.point((x, y), fill=(r, g, b, 255))

    # Outer frame (vanilla-ish bevel)
    d.rectangle([0, 0, w - 1, h - 1], outline=darker, width=1)
    d.rectangle([1, 1, w - 2, h - 2], outline=dark, width=1)
    d.rectangle([2, 2, w - 3, h - 3], outline=highlight, width=1)

    # Title bar strip
    d.rectangle([6, 5, w - 7, 15], fill=inner)
    d.rectangle([6, 5, w - 7, 15], outline=dark, width=1)

    def draw_slot(x0: int, y0: int) -> None:
        # Vanilla slot look: dark border + inner highlight
        d.rectangle([x0, y0, x0 + 17, y0 + 17], fill=(0, 0, 0, 0))
        d.rectangle([x0, y0, x0 + 17, y0 + 17], outline=darker, width=1)
        d.rectangle([x0 + 1, y0 + 1, x0 + 16, y0 + 16], outline=highlight, width=1)
        d.rectangle([x0 + 2, y0 + 2, x0 + 15, y0 + 15], fill=(210, 210, 210, 255))

    # Craft grid (3x3)
    grid_x, grid_y = 30, 17
    for row in range(3):
        for col in range(3):
            draw_slot(grid_x + col * 18, grid_y + row * 18)

    # Output slot (our preview)
    draw_slot(124, 35)

    # Inventory slots (vanilla positions)
    inv_x, inv_y = 8, 84
    for row in range(3):
        for col in range(9):
            draw_slot(inv_x + col * 18, inv_y + row * 18)
    for col in range(9):
        draw_slot(inv_x + col * 18, inv_y + 58)

    # Right-side blueprint header area (just a subtle panel)
    d.rectangle([104, 16, 168, 83], outline=dark, width=1)
    d.rectangle([105, 17, 167, 82], outline=highlight, width=1)

    # Build button backing area (so the button doesn't float)
    d.rectangle([104, 56, 168, 78], fill=(205, 205, 205, 255))
    d.rectangle([104, 56, 168, 78], outline=dark, width=1)

    return img


def main() -> None:
    save(os.path.join(ROOT_BLOCK, "ship_constructor.png"), ship_constructor_block())
    save(os.path.join(ROOT_GUI, "ship_constructor.png"), ship_constructor_gui())


if __name__ == "__main__":
    main()


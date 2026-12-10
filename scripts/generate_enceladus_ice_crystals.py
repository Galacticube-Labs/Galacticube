#!/usr/bin/env python3
"""
Generate textures for Enceladus Ice Crystals:
  - block: enceladus_ice_crystal_ore.png
  - block: enceladus_ice_crystal_block.png
  - item:  enceladus_ice_crystal.png
"""

from __future__ import annotations

import os
import random
from PIL import Image, ImageDraw

ROOT_BLOCK = "src/main/resources/assets/galacticube/textures/block"
ROOT_ITEM = "src/main/resources/assets/galacticube/textures/item"


def clamp(v: int) -> int:
    return max(0, min(255, v))


def save(path: str, img: Image.Image) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("Wrote", path)


def load_base(path: str) -> Image.Image:
    img = Image.open(path).convert("RGBA")
    if img.size != (16, 16):
        img = img.resize((16, 16), Image.NEAREST)
    return img


def enceladus_ice_crystal_ore() -> Image.Image:
    base_path = os.path.join(ROOT_BLOCK, "enceladus_stone.png")
    img = load_base(base_path)
    rnd = random.Random(52024)

    d = ImageDraw.Draw(img)
    # crystal palette (icy cyan)
    c1 = (80, 210, 255, 255)
    c2 = (170, 245, 255, 255)
    c3 = (40, 150, 210, 255)

    # scatter small shard clusters
    for _ in range(10):
        x = rnd.randint(1, 14)
        y = rnd.randint(1, 14)
        # plus-shape shard
        d.point((x, y), fill=c2)
        if rnd.random() < 0.9:
            d.point((x + 1, y), fill=c1)
        if rnd.random() < 0.9:
            d.point((x - 1, y), fill=c1)
        if rnd.random() < 0.9:
            d.point((x, y + 1), fill=c1)
        if rnd.random() < 0.9:
            d.point((x, y - 1), fill=c1)
        if rnd.random() < 0.5:
            d.point((x + 1, y + 1), fill=c3)

    # add a few bright highlights
    for _ in range(8):
        x = rnd.randint(0, 15)
        y = rnd.randint(0, 15)
        r, g, b, a = img.getpixel((x, y))
        if a == 0:
            continue
        if rnd.random() < 0.25:
            img.putpixel((x, y), (clamp(r + 20), clamp(g + 20), clamp(b + 25), 255))

    return img


def enceladus_ice_crystal_block() -> Image.Image:
    """
    Decorative block texture (full crystal, not ore).
    Opaque texture to avoid needing special render layers.
    """
    img = Image.new("RGBA", (16, 16), (185, 245, 255, 255))
    d = ImageDraw.Draw(img)
    rnd = random.Random(52026)

    # Base shimmer noise
    for y in range(16):
        for x in range(16):
            r, g, b, a = img.getpixel((x, y))
            n = rnd.randint(-18, 18)
            # slight cyan bias
            rr = clamp(r + n - 2)
            gg = clamp(g + n)
            bb = clamp(b + n + 4)
            img.putpixel((x, y), (rr, gg, bb, 255))

    # Facet lines
    facet1 = (120, 220, 255, 255)
    facet2 = (80, 180, 235, 255)
    for _ in range(10):
        x0 = rnd.randint(0, 15)
        y0 = rnd.randint(0, 15)
        x1 = clamp(x0 + rnd.randint(-6, 6))
        y1 = clamp(y0 + rnd.randint(-6, 6))
        d.line([(x0, y0), (x1, y1)], fill=facet1 if rnd.random() < 0.6 else facet2, width=1)

    # Bright highlights
    for _ in range(14):
        x = rnd.randint(0, 15)
        y = rnd.randint(0, 15)
        if rnd.random() < 0.6:
            img.putpixel((x, y), (235, 255, 255, 255))

    return img


def enceladus_ice_crystal_item() -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(52025)

    # shard silhouette
    outline = (20, 90, 130, 255)
    fill1 = (60, 190, 240, 255)
    fill2 = (170, 245, 255, 255)

    # main shard polygon
    poly = [(8, 1), (12, 5), (10, 14), (6, 15), (4, 7)]
    d.polygon(poly, fill=fill1)
    d.line(poly + [poly[0]], fill=outline, width=1)

    # inner highlight
    d.polygon([(8, 3), (10, 6), (9, 12), (6, 11), (6, 7)], fill=fill2)

    # sparkle pixels
    for _ in range(12):
        x = rnd.randint(0, 15)
        y = rnd.randint(0, 15)
        if img.getpixel((x, y))[3] == 0 and rnd.random() < 0.25:
            img.putpixel((x, y), (200, 255, 255, 180))

    return img


def main() -> None:
    save(os.path.join(ROOT_BLOCK, "enceladus_ice_crystal_ore.png"), enceladus_ice_crystal_ore())
    save(os.path.join(ROOT_BLOCK, "enceladus_ice_crystal_block.png"), enceladus_ice_crystal_block())
    save(os.path.join(ROOT_ITEM, "enceladus_ice_crystal.png"), enceladus_ice_crystal_item())


if __name__ == "__main__":
    main()


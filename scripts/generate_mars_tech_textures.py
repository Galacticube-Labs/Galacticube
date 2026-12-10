#!/usr/bin/env python3
"""
Generate item textures for Mars Tech:
  - item: battery.png
  - item: oxygen_tank.png

Rule: textures in this project must be added/generated via Python scripts.
"""

from __future__ import annotations

import os
from PIL import Image, ImageDraw

ROOT_ITEM = "src/main/resources/assets/galacticube/textures/item"


def clamp(v: int) -> int:
    return max(0, min(255, v))


def save(path: str, img: Image.Image) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("Wrote", path)


def battery_item() -> Image.Image:
    """
    Simple pixel-art battery with yellow charge + darker casing.
    """
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    casing_dark = (55, 55, 55, 255)
    casing_mid = (95, 95, 95, 255)
    highlight = (150, 150, 150, 255)
    charge = (255, 210, 40, 255)
    charge_hi = (255, 240, 140, 255)
    outline = (25, 25, 25, 255)

    # Body
    d.rectangle([3, 4, 12, 13], fill=casing_mid)
    # Top nub
    d.rectangle([6, 2, 9, 3], fill=casing_mid)

    # Outline
    for x in range(3, 13):
        img.putpixel((x, 4), outline)
        img.putpixel((x, 13), outline)
    for y in range(4, 14):
        img.putpixel((3, y), outline)
        img.putpixel((12, y), outline)
    for x in range(6, 10):
        img.putpixel((x, 2), outline)
        img.putpixel((x, 3), outline)
    img.putpixel((6, 2), outline)
    img.putpixel((9, 2), outline)

    # Inner shadow
    d.rectangle([4, 5, 11, 12], fill=casing_dark)

    # Charge window
    d.rectangle([5, 6, 10, 11], fill=charge)
    # Highlight strip
    for x in range(5, 11):
        img.putpixel((x, 6), charge_hi)

    # Casing highlights
    for y in range(5, 13):
        img.putpixel((4, y), highlight)
    for x in range(4, 12):
        img.putpixel((x, 5), highlight)

    return img


def oxygen_tank_item() -> Image.Image:
    """
    Simple oxygen tank: blue cylinder + valve.
    """
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    outline = (20, 20, 25, 255)
    metal = (110, 115, 125, 255)
    metal_hi = (170, 175, 185, 255)
    tank = (40, 155, 215, 255)
    tank_dark = (25, 105, 155, 255)
    tank_hi = (120, 210, 255, 255)

    # Cylinder
    d.rectangle([5, 4, 10, 13], fill=tank)
    # Rounded-ish caps (pixel)
    d.rectangle([6, 3, 9, 3], fill=tank)
    d.rectangle([6, 14, 9, 14], fill=tank)

    # Outline cylinder
    for x in range(5, 11):
        img.putpixel((x, 4), outline)
        img.putpixel((x, 13), outline)
    for y in range(4, 14):
        img.putpixel((5, y), outline)
        img.putpixel((10, y), outline)

    # Inner shading
    for y in range(5, 13):
        img.putpixel((6, y), tank_hi)
        img.putpixel((9, y), tank_dark)

    # Valve block (metal)
    d.rectangle([7, 1, 8, 3], fill=metal)
    img.putpixel((7, 1), outline)
    img.putpixel((8, 1), outline)
    img.putpixel((7, 3), outline)
    img.putpixel((8, 3), outline)
    img.putpixel((7, 2), metal_hi)

    # Small side connector
    img.putpixel((9, 2), metal)
    img.putpixel((10, 2), outline)

    return img


def main() -> None:
    save(os.path.join(ROOT_ITEM, "battery.png"), battery_item())
    save(os.path.join(ROOT_ITEM, "oxygen_tank.png"), oxygen_tank_item())


if __name__ == "__main__":
    main()


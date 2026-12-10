#!/usr/bin/env python3
"""
Generate improved "space suit" textures (armor layers + item icons).

Outputs (overwrites):
  - src/main/resources/assets/galacticube/textures/models/armor/space_layer_1.png
  - src/main/resources/assets/galacticube/textures/models/armor/space_layer_2.png
  - src/main/resources/assets/galacticube/textures/item/space_helmet.png
  - src/main/resources/assets/galacticube/textures/item/space_plate.png
  - src/main/resources/assets/galacticube/textures/item/space_legs.png
  - src/main/resources/assets/galacticube/textures/item/space_boots.png
"""

from __future__ import annotations

import os
from PIL import Image, ImageDraw

ROOT_ARMOR = "src/main/resources/assets/galacticube/textures/models/armor"
ROOT_ITEM = "src/main/resources/assets/galacticube/textures/item"


def save(path: str, img: Image.Image) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("Wrote", path)


def _recolor_template(path: str, base_rgb: tuple[int, int, int], accent_rgb: tuple[int, int, int]) -> Image.Image:
    """
    Recolor an existing working armor template (e.g., lunar_iron_layer_1/2) into a "space suit" palette.

    This keeps the *correct Minecraft armor UV layout* while changing the look.
    """
    src = Image.open(path).convert("RGBA")
    out = Image.new("RGBA", src.size, (0, 0, 0, 0))
    spx = src.load()
    opx = out.load()

    for y in range(src.size[1]):
        for x in range(src.size[0]):
            r, g, b, a = spx[x, y]
            if a == 0:
                continue
            # luminance-based shading from the template
            lum = (r * 0.299 + g * 0.587 + b * 0.114) / 255.0
            # push to brighter suit, keep shadows
            shade = 0.55 + lum * 0.55
            nr = int(base_rgb[0] * shade)
            ng = int(base_rgb[1] * shade)
            nb = int(base_rgb[2] * shade)

            # if the template pixel is "blue-ish", treat it as accent area (stripes/details)
            if b > r + 25 and b > g + 15:
                nr = int(accent_rgb[0] * (0.65 + lum * 0.6))
                ng = int(accent_rgb[1] * (0.65 + lum * 0.6))
                nb = int(accent_rgb[2] * (0.65 + lum * 0.6))

            opx[x, y] = (max(0, min(255, nr)), max(0, min(255, ng)), max(0, min(255, nb)), a)

    return out


def armor_layer_1() -> Image.Image:
    return _recolor_template(
        os.path.join(ROOT_ARMOR, "lunar_iron_layer_1.png"),
        base_rgb=(230, 235, 245),
        accent_rgb=(70, 150, 255),
    )


def armor_layer_2() -> Image.Image:
    return _recolor_template(
        os.path.join(ROOT_ARMOR, "lunar_iron_layer_2.png"),
        base_rgb=(230, 235, 245),
        accent_rgb=(70, 150, 255),
    )


def item_icon(kind: str) -> Image.Image:
    """16x16 simplified icon; consistent style with suit colors."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    suit = (215, 220, 230, 255)
    suit_dark = (165, 175, 190, 255)
    suit_light = (235, 240, 248, 255)
    visor = (90, 140, 205, 210)
    accent = (55, 95, 150, 255)

    if kind == "helmet":
        d.rectangle([3, 2, 12, 11], fill=suit)
        d.rectangle([4, 3, 11, 10], fill=suit_light)
        d.rectangle([4, 6, 11, 9], fill=visor)
        d.rectangle([3, 10, 12, 11], fill=suit_dark)
        d.rectangle([4, 9, 11, 10], fill=accent)
    elif kind == "plate":
        d.rectangle([4, 2, 11, 13], fill=suit)
        d.rectangle([5, 3, 10, 12], fill=suit_light)
        d.rectangle([6, 5, 9, 7], fill=accent)
        d.rectangle([4, 8, 11, 9], fill=suit_dark)
    elif kind == "legs":
        d.rectangle([5, 2, 10, 13], fill=suit)
        d.rectangle([6, 3, 9, 12], fill=suit_light)
        d.rectangle([5, 7, 10, 8], fill=suit_dark)
        d.rectangle([5, 11, 10, 12], fill=suit_dark)
    elif kind == "boots":
        d.rectangle([4, 9, 7, 13], fill=suit)
        d.rectangle([9, 9, 12, 13], fill=suit)
        d.rectangle([4, 12, 7, 13], fill=suit_dark)
        d.rectangle([9, 12, 12, 13], fill=suit_dark)
        d.rectangle([5, 10, 6, 11], fill=accent)
        d.rectangle([10, 10, 11, 11], fill=accent)
    return img


def main() -> None:
    save(os.path.join(ROOT_ARMOR, "space_layer_1.png"), armor_layer_1())
    save(os.path.join(ROOT_ARMOR, "space_layer_2.png"), armor_layer_2())
    save(os.path.join(ROOT_ITEM, "space_helmet.png"), item_icon("helmet"))
    save(os.path.join(ROOT_ITEM, "space_plate.png"), item_icon("plate"))
    save(os.path.join(ROOT_ITEM, "space_legs.png"), item_icon("legs"))
    save(os.path.join(ROOT_ITEM, "space_boots.png"), item_icon("boots"))


if __name__ == "__main__":
    main()


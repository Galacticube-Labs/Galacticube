#!/usr/bin/env python3
"""
Generate textures for titanium/nickel/uranium gear sets (armor + tools + spear),
using existing Lunar Iron gear textures as shape templates, recolored programmatically.

Outputs:
  - src/main/resources/assets/galacticube/textures/item/{material}_{item}.png
  - src/main/resources/assets/galacticube/textures/models/armor/{material}_layer_1.png
  - src/main/resources/assets/galacticube/textures/models/armor/{material}_layer_2.png
"""

from __future__ import annotations

import os
from dataclasses import dataclass
from PIL import Image

ROOT_ITEM = "src/main/resources/assets/galacticube/textures/item"
ROOT_ARMOR = "src/main/resources/assets/galacticube/textures/models/armor"


def clamp(v: float) -> int:
    return max(0, min(255, int(v)))


@dataclass(frozen=True)
class Palette:
    dark: tuple[int, int, int]
    mid: tuple[int, int, int]
    light: tuple[int, int, int]


PALETTES: dict[str, Palette] = {
    "titanium": Palette(dark=(60, 85, 115), mid=(110, 145, 185), light=(205, 230, 255)),
    "nickel": Palette(dark=(120, 105, 70), mid=(185, 170, 125), light=(255, 240, 200)),
    "uranium": Palette(dark=(40, 110, 55), mid=(95, 200, 115), light=(215, 255, 225)),
}


def recolor_gradient(img: Image.Image, pal: Palette) -> Image.Image:
    """Map pixel brightness to dark->mid->light gradient; preserves alpha."""
    img = img.convert("RGBA")
    out = Image.new("RGBA", img.size, (0, 0, 0, 0))
    src = img.load()
    dst = out.load()
    for y in range(img.size[1]):
        for x in range(img.size[0]):
            r, g, b, a = src[x, y]
            if a == 0:
                continue
            # brightness in [0..1]
            br = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0
            if br < 0.5:
                t = br / 0.5
                cr = pal.dark[0] * (1 - t) + pal.mid[0] * t
                cg = pal.dark[1] * (1 - t) + pal.mid[1] * t
                cb = pal.dark[2] * (1 - t) + pal.mid[2] * t
            else:
                t = (br - 0.5) / 0.5
                cr = pal.mid[0] * (1 - t) + pal.light[0] * t
                cg = pal.mid[1] * (1 - t) + pal.light[1] * t
                cb = pal.mid[2] * (1 - t) + pal.light[2] * t
            dst[x, y] = (clamp(cr), clamp(cg), clamp(cb), a)
    return out


def save(path: str, img: Image.Image) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("Wrote", path)


ITEM_TEMPLATES = {
    # armor icons (use lunar armor icons as shape)
    "helmet": "lunar_helmet.png",
    "chestplate": "lunar_chestplate.png",
    "leggings": "lunar_leggings.png",
    "boots": "lunar_boots.png",
    # tools (use lunar iron tools as shape)
    "sword": "lunar_iron_sword.png",
    "pickaxe": "lunar_iron_pickaxe.png",
    "axe": "lunar_iron_axe.png",
    "shovel": "lunar_iron_shovel.png",
    "hoe": "lunar_iron_hoe.png",
    "spear": "lunar_iron_spear.png",
}


def main() -> None:
    # armor layers templates
    layer1_t = Image.open(os.path.join(ROOT_ARMOR, "lunar_iron_layer_1.png"))
    layer2_t = Image.open(os.path.join(ROOT_ARMOR, "lunar_iron_layer_2.png"))

    # item templates
    item_src = {k: Image.open(os.path.join(ROOT_ITEM, v)) for k, v in ITEM_TEMPLATES.items()}

    for mat, pal in PALETTES.items():
        # armor model layers
        save(os.path.join(ROOT_ARMOR, f"{mat}_layer_1.png"), recolor_gradient(layer1_t, pal))
        save(os.path.join(ROOT_ARMOR, f"{mat}_layer_2.png"), recolor_gradient(layer2_t, pal))

        # items
        for part, tmpl in item_src.items():
            out_name = f"{mat}_{part}.png"
            save(os.path.join(ROOT_ITEM, out_name), recolor_gradient(tmpl, pal))


if __name__ == "__main__":
    main()


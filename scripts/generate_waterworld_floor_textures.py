#!/usr/bin/env python3
"""
Generate textures for water-world floor blocks (stone + sediment).

Outputs to:
  src/main/resources/assets/galacticube/textures/block/
    - kepler_22b_stone.png / kepler_22b_dust.png
    - kepler_138c_stone.png / kepler_138c_dust.png
    - kepler_138d_stone.png / kepler_138d_dust.png
    - k2_18b_stone.png / k2_18b_dust.png
    - gj_1214b_stone.png / gj_1214b_dust.png
    - toi_1452b_stone.png / toi_1452b_dust.png

Style: slightly "deep-sea / basalt" stone + soft sediment, similar vibe to existing planetary textures.
"""

from __future__ import annotations

import os
import random
from dataclasses import dataclass
from PIL import Image

OUT_DIR = "src/main/resources/assets/galacticube/textures/block"


def clamp(v: float) -> int:
    return max(0, min(255, int(v)))


def noisy_base(seed: int, base_rgb: tuple[int, int, int], contrast: int, speck_dark_prob: float) -> Image.Image:
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = img.load()
    br, bg, bb = base_rgb
    for y in range(16):
        for x in range(16):
            n = rnd.randint(-contrast, contrast)
            r = clamp(br + n)
            g = clamp(bg + n)
            b = clamp(bb + n)
            if rnd.random() < speck_dark_prob:
                dn = rnd.randint(10, 24)
                r = clamp(r - dn)
                g = clamp(g - dn)
                b = clamp(b - dn)
            px[x, y] = (r, g, b, 255)
    return img


def add_veins(img: Image.Image, seed: int, vein_rgb: tuple[int, int, int], count: int) -> Image.Image:
    rnd = random.Random(seed)
    px = img.load()
    for _ in range(count):
        x = rnd.randint(0, 15)
        y = rnd.randint(0, 15)
        for dx, dy in [(0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)]:
            if rnd.random() < 0.55:
                xx, yy = x + dx, y + dy
                if 0 <= xx < 16 and 0 <= yy < 16:
                    r, g, b, _a = px[xx, yy]
                    vr, vg, vb = vein_rgb
                    px[xx, yy] = (
                        clamp(r * 0.55 + vr * 0.45),
                        clamp(g * 0.55 + vg * 0.45),
                        clamp(b * 0.55 + vb * 0.45),
                        255,
                    )
    return img


def add_sand_grain(img: Image.Image, seed: int, grain_rgb: tuple[int, int, int], count: int) -> Image.Image:
    rnd = random.Random(seed)
    px = img.load()
    for _ in range(count):
        x = rnd.randint(0, 15)
        y = rnd.randint(0, 15)
        r, g, b, _a = px[x, y]
        gr, gg, gb = grain_rgb
        t = rnd.uniform(0.35, 0.75)
        px[x, y] = (clamp(r * (1 - t) + gr * t), clamp(g * (1 - t) + gg * t), clamp(b * (1 - t) + gb * t), 255)
    return img


def save(path: str, img: Image.Image) -> None:
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("Wrote", path)


@dataclass(frozen=True)
class Palette:
    stone_base: tuple[int, int, int]
    stone_vein: tuple[int, int, int]
    dust_base: tuple[int, int, int]
    dust_grain: tuple[int, int, int]


SYSTEMS: dict[str, Palette] = {
    # cooler ocean world
    "kepler_22b": Palette(stone_base=(62, 72, 88), stone_vein=(110, 130, 150), dust_base=(120, 130, 140), dust_grain=(165, 175, 185)),
    # water worlds (slightly greener tint)
    "kepler_138c": Palette(stone_base=(58, 76, 74), stone_vein=(118, 155, 150), dust_base=(112, 130, 128), dust_grain=(160, 178, 176)),
    "kepler_138d": Palette(stone_base=(60, 74, 84), stone_vein=(135, 150, 165), dust_base=(118, 128, 138), dust_grain=(170, 180, 190)),
    # hycean / dense atmosphere – darker seabed
    "k2_18b": Palette(stone_base=(52, 64, 78), stone_vein=(90, 115, 140), dust_base=(108, 120, 140), dust_grain=(155, 170, 190)),
    # mini-neptune – cold blue-gray seabed
    "gj_1214b": Palette(stone_base=(46, 60, 78), stone_vein=(80, 110, 150), dust_base=(102, 118, 140), dust_grain=(150, 170, 200)),
    # water world – bright seabed
    "toi_1452b": Palette(stone_base=(70, 86, 98), stone_vein=(140, 165, 185), dust_base=(132, 145, 155), dust_grain=(190, 200, 210)),
}


def make_stone(name: str, pal: Palette) -> Image.Image:
    seed = abs(hash(f"{name}:stone")) % (2**31)
    img = noisy_base(seed, pal.stone_base, contrast=18, speck_dark_prob=0.08)
    img = add_veins(img, seed + 911, pal.stone_vein, count=34)
    return img


def make_dust(name: str, pal: Palette) -> Image.Image:
    seed = abs(hash(f"{name}:dust")) % (2**31)
    img = noisy_base(seed, pal.dust_base, contrast=14, speck_dark_prob=0.04)
    img = add_sand_grain(img, seed + 1777, pal.dust_grain, count=70)
    # subtle "ripple" stripes
    px = img.load()
    rnd = random.Random(seed + 3333)
    for _ in range(3):
        y = rnd.randint(2, 14)
        for x in range(0, 16, 2):
            r, g, b, a = px[x, y]
            px[x, y] = (clamp(r - 10), clamp(g - 10), clamp(b - 10), a)
    return img


def main() -> None:
    for sys_name, pal in SYSTEMS.items():
        save(os.path.join(OUT_DIR, f"{sys_name}_stone.png"), make_stone(sys_name, pal))
        save(os.path.join(OUT_DIR, f"{sys_name}_dust.png"), make_dust(sys_name, pal))


if __name__ == "__main__":
    main()


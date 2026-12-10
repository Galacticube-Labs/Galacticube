#!/usr/bin/env python3
"""
Generate Alpha Centauri star disk textures (with alpha) for in-world sky rendering.

Outputs:
  src/main/resources/assets/galacticube/textures/environment/alpha_centauri_a.png
  src/main/resources/assets/galacticube/textures/environment/alpha_centauri_b.png
"""

from __future__ import annotations

import math
import os
import random
from PIL import Image


OUT_DIR = "src/main/resources/assets/galacticube/textures/environment"


def clamp(v: float, lo: int = 0, hi: int = 255) -> int:
    return max(lo, min(hi, int(v)))


def lerp(a: float, b: float, t: float) -> float:
    return a + (b - a) * t


def make_star_disk(size: int, seed: int, core_rgb: tuple[int, int, int], rim_rgb: tuple[int, int, int]) -> Image.Image:
    rnd = random.Random(seed)
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    px = img.load()

    cx = cy = (size - 1) / 2.0
    r0 = size * 0.40  # visible disk radius
    glow = size * 0.48  # outer glow radius

    # Precompute a few "granulation" noise layers
    noise = [[rnd.random() for _ in range(size)] for _ in range(size)]

    for y in range(size):
        for x in range(size):
            dx = x - cx
            dy = y - cy
            dist = math.sqrt(dx * dx + dy * dy)
            if dist > glow:
                continue

            # alpha: full at disk, falloff in glow
            if dist <= r0:
                a = 255
            else:
                t = (dist - r0) / max(1e-6, (glow - r0))
                a = clamp(255 * (1.0 - t) * (1.0 - t))

            # radial color blend core->rim
            tcol = min(1.0, dist / max(1e-6, r0))
            cr = lerp(core_rgb[0], rim_rgb[0], tcol)
            cg = lerp(core_rgb[1], rim_rgb[1], tcol)
            cb = lerp(core_rgb[2], rim_rgb[2], tcol)

            # add subtle surface granulation (only inside disk)
            if dist <= r0:
                n = noise[y][x]
                # mild contrast, stronger near center
                boost = lerp(0.06, 0.12, 1.0 - tcol)
                cr = cr * (1.0 + (n - 0.5) * boost)
                cg = cg * (1.0 + (n - 0.5) * boost)
                cb = cb * (1.0 + (n - 0.5) * boost)

                # very faint limb darkening
                limb = lerp(1.00, 0.88, tcol * tcol)
                cr *= limb
                cg *= limb
                cb *= limb

                # tiny bright cells
                if n > 0.985:
                    cr = min(255.0, cr + 20.0)
                    cg = min(255.0, cg + 18.0)
                    cb = min(255.0, cb + 12.0)

            px[x, y] = (clamp(cr), clamp(cg), clamp(cb), a)

    return img


def save(name: str, img: Image.Image) -> None:
    os.makedirs(OUT_DIR, exist_ok=True)
    path = os.path.join(OUT_DIR, name)
    img.save(path)
    print("Wrote", path)


def main() -> None:
    # Alpha Centauri A: G2V (yellow-white)
    a = make_star_disk(
        size=128,
        seed=2201,
        core_rgb=(255, 252, 240),
        rim_rgb=(255, 214, 160),
    )
    save("alpha_centauri_a.png", a)

    # Alpha Centauri B: K1V (orange)
    b = make_star_disk(
        size=128,
        seed=2202,
        core_rgb=(255, 214, 165),
        rim_rgb=(255, 160, 85),
    )
    save("alpha_centauri_b.png", b)


if __name__ == "__main__":
    main()


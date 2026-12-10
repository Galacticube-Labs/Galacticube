#!/usr/bin/env python3
"""
Generate higher-quality planet/moon block textures (16x16) in the same "style"
as existing Mars/Venus/Mercury blocks: noisy rock, veins, cracks, subtle variation.
Writes into src/main/resources/assets/galacticube/textures/block/
"""

from PIL import Image
import random
import os
import math

OUT_DIR = "src/main/resources/assets/galacticube/textures/block"


def clamp(v, lo=0, hi=255):
    return max(lo, min(hi, int(v)))


def mix(a, b, t):
    return tuple(clamp(a[i] + (b[i] - a[i]) * t) for i in range(3))


def per_pixel_noise(rnd, amt):
    return rnd.randint(-amt, amt)


def fbm_noise(x, y, rnd, octaves=4):
    # cheap pseudo-noise using layered sin + random offsets
    v = 0.0
    amp = 1.0
    freq = 1.0
    for o in range(octaves):
        ox = rnd.random() * 10.0
        oy = rnd.random() * 10.0
        v += amp * math.sin((x + ox) * freq) * math.cos((y + oy) * freq)
        amp *= 0.5
        freq *= 2.0
    return v


def draw_cracks(img, rnd, color, count=2):
    px = img.load()
    w, h = img.size
    for _ in range(count):
        x = rnd.randint(0, w - 1)
        y = rnd.randint(0, h - 1)
        length = rnd.randint(6, 14)
        dx = rnd.choice([-1, 0, 1])
        dy = rnd.choice([-1, 0, 1])
        if dx == 0 and dy == 0:
            dx = 1
        for i in range(length):
            if 0 <= x < w and 0 <= y < h:
                r, g, b, a = px[x, y]
                # darken toward crack color
                nr, ng, nb = mix((r, g, b), color, 0.6)
                px[x, y] = (nr, ng, nb, 255)
                # widen a bit
                if rnd.random() < 0.35 and 0 <= x+dy < w and 0 <= y+dx < h:
                    rr, gg, bb, aa = px[x+dy, y+dx]
                    nr, ng, nb = mix((rr, gg, bb), color, 0.45)
                    px[x+dy, y+dx] = (nr, ng, nb, 255)
            # jitter path
            if rnd.random() < 0.25:
                dx = clamp(dx + rnd.choice([-1, 0, 1]), -1, 1)
                dy = clamp(dy + rnd.choice([-1, 0, 1]), -1, 1)
                if dx == 0 and dy == 0:
                    dx = 1
            x += dx
            y += dy


def generate_rock(name, base, secondary, vein, seed=0, cracks=True):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = img.load()

    for y in range(16):
        for x in range(16):
            # base mix via cheap fbm
            n = fbm_noise(x / 5.0, y / 5.0, rnd, octaves=3)
            t = 0.5 + 0.25 * n
            c = mix(base, secondary, t)

            # fine noise
            nn = per_pixel_noise(rnd, 12)
            c = (clamp(c[0] + nn), clamp(c[1] + nn), clamp(c[2] + nn))

            # occasional speckles
            if rnd.random() < 0.06:
                c = mix(c, vein, 0.35)
            if rnd.random() < 0.03:
                c = (clamp(c[0] - 30), clamp(c[1] - 30), clamp(c[2] - 30))

            px[x, y] = (*c, 255)

    # subtle veins
    for _ in range(3):
        x = rnd.randint(0, 15)
        y = rnd.randint(0, 15)
        length = rnd.randint(8, 16)
        dx = rnd.choice([-1, 0, 1])
        dy = rnd.choice([-1, 0, 1])
        if dx == 0 and dy == 0:
            dx = 1
        for i in range(length):
            if 0 <= x < 16 and 0 <= y < 16:
                r, g, b, a = px[x, y]
                vv = mix((r, g, b), vein, 0.45)
                px[x, y] = (*vv, 255)
            x += dx
            y += dy
            if rnd.random() < 0.25:
                dx = rnd.choice([-1, 0, 1])
                dy = rnd.choice([-1, 0, 1])
                if dx == 0 and dy == 0:
                    dx = 1

    if cracks:
        draw_cracks(img, rnd, (35, 35, 40), count=2)

    os.makedirs(OUT_DIR, exist_ok=True)
    img.save(os.path.join(OUT_DIR, f"{name}.png"))
    print("Wrote", f"{name}.png")


def generate_ice(name, base, secondary, seed=0):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    px = img.load()

    for y in range(16):
        for x in range(16):
            n = fbm_noise(x / 4.0, y / 4.0, rnd, octaves=3)
            t = 0.5 + 0.3 * n
            c = mix(base, secondary, t)
            nn = per_pixel_noise(rnd, 10)
            c = (clamp(c[0] + nn), clamp(c[1] + nn), clamp(c[2] + nn))
            px[x, y] = (*c, 255)

    # bright cracks
    draw_cracks(img, rnd, (230, 245, 255), count=2)

    os.makedirs(OUT_DIR, exist_ok=True)
    img.save(os.path.join(OUT_DIR, f"{name}.png"))
    print("Wrote", f"{name}.png")


def main():
    # Pluto (icy)
    generate_rock("pluto_stone", base=(120, 140, 160), secondary=(90, 110, 135), vein=(190, 200, 210), seed=10, cracks=True)
    generate_ice("pluto_ice", base=(175, 200, 220), secondary=(210, 230, 245), seed=11)
    generate_ice("nitrogen_ice", base=(145, 210, 255), secondary=(205, 240, 255), seed=12)

    # Ceres (rock + subsurface ice)
    generate_rock("ceres_stone", base=(120, 120, 125), secondary=(90, 92, 98), vein=(170, 180, 190), seed=20, cracks=True)
    generate_ice("ceres_ice", base=(170, 195, 220), secondary=(210, 235, 250), seed=21)

    # Ganymede / Callisto / Rhea / Oberon / Titania
    generate_rock("ganymede_stone", base=(125, 140, 165), secondary=(95, 110, 135), vein=(200, 210, 220), seed=30, cracks=True)
    generate_ice("ganymede_ice", base=(175, 200, 230), secondary=(220, 240, 255), seed=31)

    generate_rock("callisto_stone", base=(95, 95, 110), secondary=(70, 70, 85), vein=(160, 160, 175), seed=40, cracks=True)
    generate_ice("callisto_ice", base=(155, 175, 200), secondary=(200, 220, 240), seed=41)

    generate_rock("rhea_stone", base=(120, 135, 155), secondary=(90, 105, 125), vein=(205, 215, 225), seed=50, cracks=True)
    generate_ice("rhea_ice", base=(175, 205, 230), secondary=(225, 245, 255), seed=51)

    generate_rock("oberon_stone", base=(45, 45, 55), secondary=(25, 25, 32), vein=(110, 115, 130), seed=60, cracks=True)
    generate_ice("oberon_ice", base=(150, 175, 200), secondary=(200, 225, 240), seed=61)

    generate_rock("titania_stone", base=(110, 115, 130), secondary=(80, 85, 100), vein=(175, 185, 205), seed=70, cracks=True)
    generate_ice("titania_ice", base=(165, 190, 220), secondary=(215, 235, 255), seed=71)


if __name__ == "__main__":
    main()



#!/usr/bin/env python3
"""
Restyle the Ship Constructor (NASA-workbench-style) 64x64 atlas IN PLACE.

We do NOT move pixels: every UV zone in ship_constructor.json keeps mapping to
the same spot. We only recolor per-pixel so the existing model stays intact
while looking like a premium Galacticube machine:

  - metal  -> cool gunmetal ramp (blue-steel), edge ambient-occlusion,
              panel seams every 8px, subtle rivets
  - energy -> vivid cyan screens/strips with a soft glow
  - hazard -> a few orange warning pixels baked onto flat panel bands
"""

from PIL import Image

SRC = "src/main/resources/assets/galacticube/textures/block/ship_constructor.png"


def clamp(v, lo=0, hi=255):
    return max(lo, min(hi, int(v)))


def lerp(a, b, t):
    return tuple(clamp(a[i] + (b[i] - a[i]) * t) for i in range(3))


# Gunmetal ramp (dark -> light), cool blue-steel
METAL_DARK = (26, 30, 40)
METAL_MID = (74, 84, 100)
METAL_LIGHT = (150, 165, 186)
METAL_HI = (205, 220, 235)

# Energy cyan ramp
CYAN_LOW = (26, 120, 150)
CYAN_MID = (60, 200, 230)
CYAN_HI = (190, 250, 255)

HAZARD = (240, 150, 40)


def metal_color(t):
    if t < 0.5:
        return lerp(METAL_DARK, METAL_MID, t / 0.5)
    if t < 0.82:
        return lerp(METAL_MID, METAL_LIGHT, (t - 0.5) / 0.32)
    return lerp(METAL_LIGHT, METAL_HI, (t - 0.82) / 0.18)


def cyan_color(t):
    if t < 0.5:
        return lerp(CYAN_LOW, CYAN_MID, t / 0.5)
    return lerp(CYAN_MID, CYAN_HI, (t - 0.5) / 0.5)


def main():
    im = Image.open(SRC).convert("RGBA")
    W, H = im.size
    src = im.load()

    out = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    dst = out.load()

    def opaque(x, y):
        return 0 <= x < W and 0 <= y < H and src[x, y][3] > 8

    for y in range(H):
        for x in range(W):
            r, g, b, a = src[x, y]
            if a <= 8:
                continue

            lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
            is_energy = (b >= r + 18 and g >= r + 4 and b > 90)

            # edge ambient occlusion: darker next to transparent voids
            edge = 0
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if not opaque(x + dx, y + dy):
                    edge += 1

            if is_energy:
                t = clamp(0.35 + lum * 0.75, 0, 255) / 255.0 if False else min(1.0, 0.3 + lum)
                c = cyan_color(t)
                # soft glow: lift brightness, keep edges crisp
                c = lerp(c, CYAN_HI, 0.15)
                dst[x, y] = (c[0], c[1], c[2], a)
                continue

            # metal
            t = min(1.0, max(0.0, lum * 1.05))
            # panel seams (recessed grid) and rivets (raised dots)
            seam = (x % 8 == 0) or (y % 8 == 0)
            rivet = (x % 8 == 3) and (y % 8 == 3)
            if seam:
                t *= 0.72
            if edge:
                t *= (1.0 - 0.16 * edge)
            c = metal_color(t)
            if rivet:
                c = lerp(c, METAL_HI, 0.6)
            # faint blue-steel tint
            c = (clamp(c[0] * 0.97), clamp(c[1] * 1.0), clamp(c[2] * 1.05))

            # sparse hazard dashes on mid panels (not on seams/edges)
            if (not seam) and edge == 0 and (y % 16 in (6, 7)) and (x % 6 in (0, 1)) and 0.25 < lum < 0.8:
                c = lerp(HAZARD, c, 0.25)

            dst[x, y] = (c[0], c[1], c[2], a)

    out.save(SRC)
    print("Restyled", SRC, out.size)


if __name__ == "__main__":
    main()

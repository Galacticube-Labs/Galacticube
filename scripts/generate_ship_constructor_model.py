#!/usr/bin/env python3
"""
ORIGINAL 64x64 texture atlas for the custom Galacticube Ship Constructor
(a gantry-crane ship assembler). No Ad Astra assets involved.

Atlas = 4x2 grid of 16x16 cells. texture_size [64,64] -> uv unit = 4 px.
  M metal   px(0,0)    uv [0,0,4,4]
  G grate   px(16,0)   uv [4,0,8,4]
  D dark    px(32,0)   uv [8,0,12,4]
  Y hazard  px(48,0)   uv [12,0,16,4]
  S screen  px(0,16)   uv [0,4,4,8]
  P pad     px(16,16)  uv [4,4,8,8]
  H holo    px(32,16)  uv [8,4,12,8]
"""

from PIL import Image

OUT = "src/main/resources/assets/galacticube/textures/block/ship_constructor.png"


def clamp(v, lo=0, hi=255):
    return max(lo, min(hi, int(v)))


def lerp(a, b, t):
    return tuple(clamp(a[i] + (b[i] - a[i]) * t) for i in range(3))


def grain(x, y, amp=8, salt=0):
    h = (x * 92821 + y * 68917 + x * y * 733 + salt * 40503) & 0xFFFF
    return (h % (2 * amp + 1)) - amp


MD, MM, ML, MH = (30, 35, 46), (74, 84, 100), (150, 165, 186), (205, 220, 235)
CYAN, CYAN_HI, CYAN_DK = (64, 214, 240), (190, 250, 255), (20, 70, 92)
DARK = (22, 25, 32)
YEL = (235, 185, 40)


def metal(t):
    if t < 0.5:
        return lerp(MD, MM, t / 0.5)
    if t < 0.82:
        return lerp(MM, ML, (t - 0.5) / 0.32)
    return lerp(ML, MH, (t - 0.82) / 0.18)


def main():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 255))
    px = img.load()

    def cell(cx, cy, fn):
        ox, oy = cx * 16, cy * 16
        for ly in range(16):
            for lx in range(16):
                px[ox + lx, oy + ly] = fn(lx, ly) + (255,)

    # M metal
    def m_metal(lx, ly):
        t = 0.44 + grain(lx, ly, 10, 1) / 120.0 + (8 - abs(lx - 8)) * 0.012
        if lx % 8 == 0 or ly % 8 == 0:
            t *= 0.74
        if lx in (0, 15) or ly in (0, 15):
            t *= 0.82
        c = metal(max(0.0, min(1.0, t)))
        if lx % 8 == 3 and ly % 8 == 3:
            c = lerp(c, MH, 0.6)
        return (clamp(c[0] * 0.97), c[1], clamp(c[2] * 1.05))

    # G grate
    def m_grate(lx, ly):
        base = 0.30 if ly % 3 == 0 else 0.55
        base += grain(lx, ly, 6, 2) / 160.0
        c = metal(max(0.0, min(1.0, base)))
        if lx in (0, 15) or ly in (0, 15):
            c = lerp(c, MH, 0.35)
        if lx % 5 == 2 and ly % 5 == 2:
            c = lerp(CYAN, c, 0.2)
        return c

    # D dark trim
    def m_dark(lx, ly):
        g = grain(lx, ly, 7, 3)
        c = (clamp(DARK[0] + g), clamp(DARK[1] + g), clamp(DARK[2] + g))
        if lx % 8 == 4 and ly % 8 == 4:
            c = lerp(c, MM, 0.5)
        if ly == 8:
            c = lerp(c, CYAN_DK, 0.6)
        return c

    # Y hazard stripes
    def m_haz(lx, ly):
        return YEL if ((lx + ly) // 3) % 2 == 0 else (28, 28, 30)

    # S screen with mini rocket + bars
    rocket = {(7, 3), (8, 3), (6, 4), (7, 4), (8, 4), (9, 4),
              (6, 5), (9, 5), (6, 6), (7, 6), (8, 6), (9, 6),
              (5, 7), (6, 7), (9, 7), (10, 7)}

    def m_screen(lx, ly):
        if lx in (0, 15) or ly in (0, 15):
            return MM
        if (lx, ly) in rocket:
            return CYAN_HI
        if ly in (10, 11) and 2 <= lx <= 12:
            return CYAN if lx <= 2 + ((lx + ly) % 9) else CYAN_DK
        if ly == 13 and 2 <= lx <= 13:
            return CYAN_DK
        return (14, 20, 28)

    # P emitter pad: concentric cyan ring
    def m_pad(lx, ly):
        dx, dy = lx - 7.5, ly - 7.5
        d = (dx * dx + dy * dy) ** 0.5
        if 4.5 <= d <= 6.0:
            return CYAN
        if 2.0 <= d <= 3.0:
            return CYAN_DK
        g = grain(lx, ly, 6, 5)
        return (clamp(28 + g), clamp(34 + g), clamp(44 + g))

    # H hologram glow + scanlines
    def m_holo(lx, ly):
        vt = 1.0 - abs(ly - 8) / 11.0
        c = lerp(CYAN_DK, CYAN, max(0.0, vt))
        if ly % 2 == 0:
            c = lerp(c, CYAN_DK, 0.35)
        if lx in (0, 15):
            c = lerp(c, CYAN_HI, 0.3)
        return c

    cell(0, 0, m_metal)
    cell(1, 0, m_grate)
    cell(2, 0, m_dark)
    cell(3, 0, m_haz)
    cell(0, 1, m_screen)
    cell(1, 1, m_pad)
    cell(2, 1, m_holo)
    # spare cell (3,1): faint metal
    cell(3, 1, m_metal)

    img.save(OUT)
    print("Wrote", OUT, img.size)


if __name__ == "__main__":
    main()

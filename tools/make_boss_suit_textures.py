"""
Boss textures: monster bosses with space-suit QUALITY
(clean edge shading, soft ramps, accent glow) — NOT astronaut suits.

Guard textures: 64×64 zombie/player UV, same quality language.
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "src/main/resources/assets/galacticube/textures/entity"
T = (0, 0, 0, 0)


def put(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height and c[3]:
        im.putpixel((x, y), c)


def fill(im, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            put(im, x, y, c)


def hline(im, x0, x1, y, c):
    for x in range(x0, x1 + 1):
        put(im, x, y, c)


def vline(im, x, y0, y1, c):
    for y in range(y0, y1 + 1):
        put(im, x, y, c)


def shade(c, f):
    return (max(0, min(255, int(c[0] * f))), max(0, min(255, int(c[1] * f))),
            max(0, min(255, int(c[2] * f))), 255)


def ramp5(base, glow):
    """5-step body ramp dark→light + glow accent."""
    return [
        shade(base, 0.45),
        shade(base, 0.65),
        shade(base, 0.85),
        base,
        shade(base, 1.15),
        glow,
        shade(glow, 1.2),
    ]


def paint_cuboid(im, u, v, w, h, d, pal, *, cracks=False, face_glow=None):
    """Soft-shaded cuboid (same technique as suit plating, any material)."""
    # pal: [d0,d1,mid,light,hi, glow, glowHi]
    d0, d1, mid, light, hi = pal[0], pal[1], pal[2], pal[3], pal[4]
    glow = pal[5] if len(pal) > 5 else light

    def cell(face, lx, ly, fw, fh):
        if face == "top":
            bi = hi
        elif face == "bottom":
            bi = d0
        elif face == "front":
            t = 0.5 + 0.3 * (1 - ly / max(1, fh - 1)) + 0.2 * (1 - lx / max(1, fw - 1))
            bi = hi if t > 0.75 else (light if t > 0.45 else mid)
        elif face in ("left",):
            bi = light
        else:
            bi = mid
        edge = min(lx, ly, fw - 1 - lx, fh - 1 - ly)
        if edge == 0:
            return d0
        if edge == 1:
            return d1
        # material bands / scales
        if cracks and face == "front" and (lx + ly * 2) % 7 == 0:
            return glow
        if ly % 5 == 0 and face != "top":
            return d1
        return bi

    def paint(x0, y0, fw, fh, face):
        for ly in range(fh):
            for lx in range(fw):
                put(im, x0 + lx, y0 + ly, cell(face, lx, ly, fw, fh))

    paint(u + d, v, w, d, "top")
    paint(u + d + w, v, w, d, "bottom")
    paint(u, v + d, d, h, "right")
    paint(u + d, v + d, w, h, "front")
    paint(u + d + w, v + d, d, h, "left")
    paint(u + d + w + d, v + d, w, h, "back")

    if face_glow:
        # glowing eyes / maw on front
        fx, fy = u + d, v + d
        for ex, ey in face_glow:
            put(im, fx + ex, fy + ey, glow)
            put(im, fx + ex + 1, fy + ey, glow)


def paint_boss(path: Path, body_rgb, glow_rgb, *, style="brute"):
    """
    GenericBoss 64×64 UV — creature boss, not a suit.
    style: brute | crystal | slime | void | bone
    """
    pal = ramp5(body_rgb + (255,), glow_rgb + (255,))
    im = Image.new("RGBA", (64, 64), T)
    cracks = style in ("brute", "void", "crystal")

    # Head
    paint_cuboid(im, 0, 0, 10, 10, 10, pal, cracks=cracks,
                 face_glow=[(3, 4), (6, 4)])
    # brow / horns
    fill(im, 11, 10, 13, 11, pal[1])
    fill(im, 16, 10, 18, 11, pal[1])
    # mouth / jaw glow
    fill(im, 13, 17, 16, 18, pal[5])

    # Body — core of power
    paint_cuboid(im, 0, 20, 16, 18, 10, pal, cracks=True)
    fill(im, 15, 35, 20, 41, pal[0])
    fill(im, 16, 36, 19, 40, pal[5])
    put(im, 17, 37, pal[6])
    put(im, 18, 38, (255, 255, 255, 255))

    # Arms — thicker look via dark joints
    paint_cuboid(im, 44, 0, 7, 20, 7, pal, cracks=cracks)
    paint_cuboid(im, 44, 27, 7, 20, 7, pal, cracks=cracks)
    for y in (9, 15):
        hline(im, 51, 57, y, pal[5])
        hline(im, 51, 57, 27 + y, pal[5])

    # Legs
    paint_cuboid(im, 0, 48, 7, 14, 7, pal, cracks=False)
    paint_cuboid(im, 28, 48, 7, 14, 7, pal, cracks=False)
    fill(im, 7, 58, 13, 61, pal[0])
    fill(im, 35, 58, 41, 61, pal[0])

    # Crest / spikes
    paint_cuboid(im, 40, 48, 3, 5, 8, pal)
    fill(im, 48, 56, 50, 60, pal[5])

    if style == "crystal":
        # shard highlights
        for x, y in ((12, 12), (17, 14), (14, 33), (52, 10)):
            put(im, x, y, (255, 255, 255, 255))
    elif style == "slime":
        for x, y in ((14, 14), (17, 16), (18, 38)):
            put(im, x, y, pal[6])

    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path)


def paint_golem(path: Path, body, glow):
    pal = ramp5(body + (255,), glow + (255,))
    im = Image.new("RGBA", (64, 64), T)
    paint_cuboid(im, 0, 0, 10, 8, 10, pal, cracks=True, face_glow=[(3, 3), (6, 3)])
    paint_cuboid(im, 0, 18, 14, 16, 8, pal, cracks=True)
    fill(im, 13, 28, 16, 33, pal[5])
    put(im, 14, 30, (255, 255, 255, 255))
    paint_cuboid(im, 44, 0, 6, 18, 6, pal, cracks=True)
    paint_cuboid(im, 44, 24, 6, 18, 6, pal, cracks=True)
    paint_cuboid(im, 0, 42, 6, 14, 6, pal)
    paint_cuboid(im, 24, 42, 6, 14, 6, pal)
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path)


def paint_zombie(path: Path, body, glow, *, undead=False):
    """64×64 zombie/player UV — creature guard."""
    pal = ramp5(body + (255,), glow + (255,))
    im = Image.new("RGBA", (64, 64), T)
    paint_cuboid(im, 0, 0, 8, 8, 8, pal, cracks=undead, face_glow=[(2, 3), (5, 3)])
    # brow
    hline(im, 9, 14, 10, pal[1])
    paint_cuboid(im, 32, 0, 8, 8, 8, [pal[1], pal[1], pal[2], pal[3], pal[3], pal[5], pal[6]])
    paint_cuboid(im, 16, 16, 8, 12, 4, pal, cracks=True)
    fill(im, 19, 22, 24, 26, pal[0])
    fill(im, 20, 23, 23, 25, pal[5])
    paint_cuboid(im, 40, 16, 4, 12, 4, pal)
    paint_cuboid(im, 0, 16, 4, 12, 4, pal)
    paint_cuboid(im, 32, 48, 4, 12, 4, pal)
    paint_cuboid(im, 16, 48, 4, 12, 4, pal)
    # joints glow
    for ox, oy in ((4, 22), (44, 22), (20, 54), (36, 54)):
        hline(im, ox, ox + 3, oy, pal[5])
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path)


BOSSES = [
    # path, body RGB, glow RGB, style
    ("infernium.png", (140, 55, 30), (255, 140, 40), "brute"),
    ("solar_warden.png", (180, 120, 40), (255, 220, 80), "brute"),
    ("sulfur_colossus.png", (120, 130, 40), (230, 240, 60), "brute"),
    ("cryomancer.png", (70, 130, 170), (140, 230, 255), "crystal"),
    ("magnetar.png", (50, 70, 120), (80, 180, 255), "brute"),
    ("ancient_keeper.png", (110, 90, 60), (220, 180, 90), "bone"),
    ("geyser_elemental.png", (50, 120, 120), (80, 230, 210), "slime"),
    ("methane_leviathan.png", (40, 90, 55), (100, 230, 120), "slime"),
    ("tectonic_titan.png", (100, 60, 40), (240, 100, 40), "brute"),
    ("luminescent.png", (50, 80, 130), (120, 210, 255), "crystal"),
    ("cryogen.png", (90, 150, 190), (160, 240, 255), "crystal"),
    ("heart_keeper.png", (120, 35, 55), (255, 50, 90), "void"),
    ("eternal_gloom.png", (35, 25, 55), (160, 70, 255), "void"),
    ("dungeon/boss/dust_titan.png", (150, 95, 55), (240, 160, 70), "brute"),
    ("dungeon/boss/acid_leviathan.png", (60, 120, 35), (170, 255, 50), "slime"),
    ("dungeon/boss/ice_colossus.png", (100, 160, 200), (140, 230, 255), "crystal"),
    ("dungeon/boss/primordial_warden.png", (70, 95, 55), (170, 210, 80), "brute"),
    ("dungeon/boss/atmospheric_leviathan.png", (80, 55, 120), (190, 120, 255), "void"),
    ("dungeon/boss/abyssal_horror.png", (40, 25, 60), (150, 50, 230), "void"),
    ("dungeon/boss/asteroid_golem.png", (95, 85, 75), (210, 170, 90), "brute"),
    ("dungeon/boss/meteorite_leviathan.png", (70, 45, 35), (255, 90, 35), "brute"),
    ("dungeon/boss/stellar_devastator.png", (45, 35, 80), (255, 200, 70), "void"),
    ("dungeon/boss/abyssal_kraken.png", (25, 50, 90), (60, 170, 255), "slime"),
]

GUARDS = [
    ("crystal_drone.png", (90, 160, 190), (160, 240, 255), False),
    ("sulfur_slime.png", (140, 150, 40), (230, 240, 70), False),
    ("ice_phantom.png", (140, 190, 220), (200, 245, 255), False),
    ("magnetic_golem.png", (70, 85, 110), (90, 180, 255), False),
    ("bone_guard.png", (210, 200, 175), (240, 230, 200), True),
    ("ice_parasite.png", (80, 150, 180), (120, 230, 255), False),
    ("fog_wanderer.png", (140, 145, 150), (210, 220, 230), False),
    ("shard_wraith.png", (130, 100, 170), (210, 140, 255), False),
    ("frost_sentinel.png", (120, 170, 200), (150, 230, 255), False),
    ("nitrogen_phantom.png", (90, 140, 190), (130, 220, 255), False),
    ("shadow_drifter.png", (40, 35, 55), (140, 90, 220), True),
    ("void_parasite.png", (50, 30, 70), (180, 70, 255), True),
    ("dungeon/guard/dust_drone.png", (160, 110, 70), (240, 170, 80), False),
    ("dungeon/guard/pressure_warden.png", (90, 60, 50), (230, 80, 40), False),
    ("dungeon/guard/snow_wraith.png", (200, 215, 230), (230, 245, 255), False),
    ("dungeon/guard/stone_sentinel.png", (110, 105, 100), (200, 180, 120), False),
    ("dungeon/guard/gas_spirit.png", (100, 150, 70), (180, 240, 90), False),
    ("dungeon/guard/void_warden.png", (45, 35, 60), (150, 70, 220), True),
    ("dungeon/guard/rock_drone.png", (100, 90, 85), (180, 150, 90), False),
    ("dungeon/guard/space_pirate.png", (55, 60, 70), (220, 50, 50), False),
    ("dungeon/guard/alien_drone.png", (50, 120, 70), (100, 255, 150), False),
    ("dungeon/guard/water_spirit.png", (40, 100, 160), (80, 200, 255), False),
    # also lunar / ash as creature guards
    ("lunar_guardian.png", (70, 85, 120), (120, 200, 255), False),
    ("ash_wanderer.png", (90, 55, 40), (240, 100, 40), True),
    ("mummy.png", (190, 165, 125), (80, 200, 210), True),
]


def main():
    for rel, body, glow, style in BOSSES:
        paint_boss(OUT / rel, body, glow, style=style)
        print("boss", rel)
    paint_golem(OUT / "sand_golem.png", (170, 120, 70), (240, 180, 80))
    print("golem sand_golem.png")
    for rel, body, glow, undead in GUARDS:
        paint_zombie(OUT / rel, body, glow, undead=undead)
        print("guard", rel)
    prev = ROOT / ".tmp_suit_preview"
    prev.mkdir(exist_ok=True)
    for n in ("infernium.png", "cryomancer.png", "eternal_gloom.png", "mummy.png",
              "crystal_drone.png", "dungeon/boss/dust_titan.png"):
        p = OUT / n
        Image.open(p).resize((256, 256), Image.NEAREST).save(prev / ("mob2_" + Path(n).name))
    print(f"OK bosses={len(BOSSES)} guards={len(GUARDS)}")


if __name__ == "__main__":
    main()

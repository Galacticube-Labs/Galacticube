"""Galacticube space suit — Ad Astra–inspired (original pixels, vanilla 64×32 UV)."""
from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
OUT_ITEM = ROOT / "src/main/resources/assets/galacticube/textures/item"
OUT_ARMOR = ROOT / "src/main/resources/assets/galacticube/textures/models/armor"
IRON1 = ROOT / ".tmp_suit_preview/iron_layer_1.png"
IRON2 = ROOT / ".tmp_suit_preview/iron_layer_2.png"

# Ad Astra–like palette (white shell, plum seams, teal lights)
W0 = (255, 255, 255, 255)
W1 = (236, 236, 245, 255)
W2 = (210, 208, 222, 255)
W3 = (178, 172, 192, 255)
W4 = (140, 132, 156, 255)
P1 = (110, 96, 118, 255)
P2 = (74, 58, 78, 255)
P3 = (48, 36, 52, 255)
P4 = (32, 24, 36, 255)
VIS = (40, 38, 48, 255)
VG = (72, 78, 92, 255)
VH = (210, 220, 235, 255)
TEAL = (72, 190, 200, 255)
TEAL2 = (48, 140, 155, 255)
BLUE = (70, 130, 180, 255)
GREEN = (100, 160, 90, 255)
MET = (120, 118, 132, 255)
METD = (70, 68, 82, 255)
T = (0, 0, 0, 0)


def suit_from_luma(luma: float):
    if luma > 0.92:
        return W0
    if luma > 0.78:
        return W1
    if luma > 0.62:
        return W2
    if luma > 0.48:
        return W3
    if luma > 0.34:
        return W4
    if luma > 0.22:
        return P1
    return P2


def recolor_armor_layer(iron: Image.Image) -> Image.Image:
    iron = iron.convert("RGBA")
    out = Image.new("RGBA", iron.size, T)
    px_i, px_o = iron.load(), out.load()
    for y in range(iron.height):
        for x in range(iron.width):
            r, g, b, a = px_i[x, y]
            if a < 16:
                continue
            luma = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
            px_o[x, y] = suit_from_luma(luma)
    return out


def put(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height:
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


def opaque(im, x, y) -> bool:
    if not (0 <= x < im.width and 0 <= y < im.height):
        return False
    return im.getpixel((x, y))[3] > 16


def paint_if(im, x, y, c):
    if opaque(im, x, y):
        put(im, x, y, c)


def detail_layer1(im: Image.Image) -> None:
    # Helmet front visor (8,8)–(15,15)
    fill(im, 8, 9, 15, 14, VIS)
    fill(im, 9, 9, 14, 9, VG)
    put(im, 9, 10, VH)
    put(im, 10, 10, VH)
    put(im, 9, 11, VG)
    put(im, 14, 13, VG)
    # side lights
    put(im, 7, 11, TEAL)
    put(im, 16, 11, TEAL)
    put(im, 7, 12, TEAL2)
    put(im, 16, 12, TEAL2)
    # neck seal
    hline(im, 8, 15, 15, P3)
    hline(im, 8, 15, 8, P2)
    # helmet top rim accents
    for x in (9, 10, 13, 14):
        paint_if(im, x, 1, W0)
    hline(im, 8, 15, 7, P1)

    # Helmet back (24,8)–(31,15) — antenna / pack ridge
    hline(im, 24, 31, 9, P2)
    fill(im, 26, 10, 29, 13, MET)
    put(im, 27, 11, TEAL)
    put(im, 28, 12, TEAL2)

    # Body front (20,20)–(27,31) — chest panel + straps
    hline(im, 20, 27, 21, P2)
    hline(im, 20, 27, 25, P1)
    hline(im, 20, 27, 29, P3)
    fill(im, 22, 22, 25, 24, METD)
    put(im, 22, 22, TEAL)
    put(im, 23, 22, TEAL)
    put(im, 24, 23, VH)
    put(im, 25, 24, TEAL2)
    vline(im, 20, 20, 31, P2)
    vline(im, 27, 20, 31, P2)

    # Body back (32,20)–(39,31) — twin O2 tanks
    fill(im, 33, 21, 35, 29, MET)
    fill(im, 36, 21, 38, 29, MET)
    paint_if(im, 33, 21, W1)
    paint_if(im, 36, 21, W1)
    vline(im, 34, 23, 27, TEAL)
    vline(im, 37, 23, 27, TEAL)
    hline(im, 33, 38, 28, P3)
    hline(im, 33, 38, 30, P2)
    put(im, 34, 22, TEAL2)
    put(im, 37, 22, TEAL2)

    # Right arm (40–55, 20–31) — segmented sleeves + patch
    for y in (22, 26, 30):
        hline(im, 40, 43, y, P2)
        hline(im, 44, 47, y, P2)
        hline(im, 48, 51, y, P2)
        hline(im, 52, 55, y, P2)
    # Earth-like shoulder patch on outer arm
    fill(im, 40, 22, 43, 25, BLUE)
    put(im, 41, 23, GREEN)
    put(im, 42, 24, GREEN)
    put(im, 40, 22, W0)
    # cuff
    hline(im, 40, 55, 31, P3)

    # Boots right (0–15, 20–31) — lower leg used as boot
    hline(im, 0, 3, 26, TEAL)
    hline(im, 4, 7, 26, TEAL)
    hline(im, 8, 11, 26, TEAL)
    hline(im, 12, 15, 26, TEAL)
    fill(im, 0, 28, 3, 31, P3)
    fill(im, 4, 28, 7, 31, P3)
    fill(im, 8, 28, 11, 31, P3)
    fill(im, 12, 28, 15, 31, P3)
    for x in range(0, 16):
        paint_if(im, x, 31, P4)
    hline(im, 0, 15, 24, P1)


def detail_layer2(im: Image.Image) -> None:
    # Leggings: waist + legs (vanilla layer2)
    # Body overlay front-ish (16–39 area varies); paint common UV
    # Right leg (0,16): bands
    for y in (20, 24, 28):
        hline(im, 0, 15, y, P2)
    hline(im, 0, 15, 16, MET)
    hline(im, 0, 15, 17, METD)
    # knee pads
    fill(im, 4, 24, 7, 27, MET)
    fill(im, 12, 24, 15, 27, MET)
    put(im, 5, 25, TEAL)
    put(im, 13, 25, TEAL)
    # belt stripe on body region of layer2 (16,16)
    hline(im, 16, 39, 20, P3)
    hline(im, 16, 39, 21, TEAL2)
    hline(im, 20, 27, 22, P1)
    # left leg area if present (16,48 not on 64x32 — layer2 legs at 0 and mirrored)
    for y in (20, 24, 28):
        hline(im, 16, 23, y, P1)
    fill(im, 18, 24, 21, 27, MET)
    put(im, 19, 25, TEAL)
    # bottom cuff
    hline(im, 0, 23, 31, P3)


def px(im, rows, ox=0, oy=0):
    """Draw from compact row strings: . empty, letters = palette keys."""
    pal = {
        ".": T,
        "W": W0,
        "w": W1,
        "g": W2,
        "d": W3,
        "m": W4,
        "p": P1,
        "P": P2,
        "D": P3,
        "B": P4,
        "v": VIS,
        "V": VG,
        "h": VH,
        "t": TEAL,
        "T": TEAL2,
        "e": BLUE,
        "n": GREEN,
        "M": MET,
        "k": METD,
    }
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            c = pal.get(ch, T)
            if c[3]:
                put(im, ox + x, oy + y, c)


def item_helmet() -> Image.Image:
    # Rounded bubble helmet: white shell, glass visor, teal side lights, neck seal
    im = Image.new("RGBA", (16, 16), T)
    px(
        im,
        [
            "....DppPPppD....",
            "...DpwwWWWWwpD..",
            "..DpWWWWWWWWwpD.",
            ".DpWWWWWWWWWWwpD",
            ".pwWWvvvvvvWWWpD",
            "tpwWVvhVVvvVWWpt",
            "TpwWVvVVVVVvWWpT",
            ".pwWVvvvvvvvWWpD",
            ".pwWWvvvvvvWWWpD",
            ".DpWVVVVVVVVWpD.",
            "..DpwwgggggwpD..",
            "...DppMMMMppD...",
            "....DkktTkkD....",
            ".....DttttD.....",
            "......DPPD......",
            "................",
        ],
    )
    return im


def item_chest() -> Image.Image:
    # Classic chestplate silhouette: shoulders, white torso, dark pack, teal HUD strip
    im = Image.new("RGBA", (16, 16), T)
    px(
        im,
        [
            "................",
            ".WWWD......DWWW.",
            ".wWwP......PwWw.",
            ".wWwDWWWWWWDWWw.",
            ".DwWWWWWWWWWWwD.",
            ".DwWWkkkkkkWWwD.",
            "MDwWWkthhtkWWwDM",
            "MDwWWWkttkWWWwDM",
            "MDpWWWWWWWWWWpDM",
            ".DpPWttTTttWPpD.",
            ".DpPWWWWWWWWPpD.",
            ".DppWWggggWWppD.",
            ".DpPMMMMMMMMPpD.",
            "..DPPPPPPPPPPD..",
            "...DBB....BBD...",
            "................",
        ],
    )
    return im


def item_legs() -> Image.Image:
    # Belt + twin white plates, knee pads, teal joint lights
    im = Image.new("RGBA", (16, 16), T)
    px(
        im,
        [
            "..DMMMMMMMMMMD..",
            "..DktttttTTtkD..",
            "..DPPPPPPPPPPD..",
            ".DwWwD....DwWwD.",
            ".DwWWD....DWWWD.",
            ".DwWwD....DwWwD.",
            ".DwgwD....DwgwD.",
            ".DwkwD....DwkwD.",
            ".DwktD....DtwkD.",
            ".DwkwD....DwkwD.",
            ".DwgwD....DwgwD.",
            ".DpPpD....DpPpD.",
            ".DPPPD....DPPPD.",
            ".DBBBD....DBBBD.",
            "..DDD......DDD..",
            "................",
        ],
    )
    return im


def item_boots() -> Image.Image:
    # White uppers, teal ankle stripe, heavy purple soles
    im = Image.new("RGBA", (16, 16), T)
    px(
        im,
        [
            "................",
            "................",
            "...Ww......wW...",
            "..DwWw....wWwD..",
            ".DwWWWw..wWWWwD.",
            ".DwWtWw..wWtWwD.",
            ".Dwwwww..wwwwwD.",
            ".DggtgD..DggtgD.",
            ".DMMMMD..DMMMMD.",
            "DpPPPPd..dPPPPpD",
            "DPPPPPD..DPPPPPD",
            "DBBBBBD..DBBBBBD",
            ".DBBBD....DBBBD.",
            "..DDD......DDD..",
            "................",
            "................",
        ],
    )
    return im


def make_arms() -> Image.Image:
    im = Image.new("RGBA", (64, 64), T)
    # Right / left arm sleeves for custom feature renderer
    for ox in (8, 40):
        fill(im, ox, 8, ox + 15, 39, W1)
        hline(im, ox, ox + 15, 8, W0)
        hline(im, ox, ox + 15, 9, W0)
        for y in (14, 22, 30):
            hline(im, ox, ox + 15, y, P2)
            hline(im, ox, ox + 15, y + 1, P1)
        fill(im, ox + 4, 16, ox + 11, 19, BLUE)
        put(im, ox + 6, 17, GREEN)
        put(im, ox + 7, 18, GREEN)
        hline(im, ox, ox + 15, 34, TEAL2)
        fill(im, ox, 36, ox + 15, 39, P3)
    return im


def main() -> None:
    import sys

    items_only = "--items-only" in sys.argv
    OUT_ITEM.mkdir(parents=True, exist_ok=True)
    OUT_ARMOR.mkdir(parents=True, exist_ok=True)

    if not items_only:
        if not IRON1.exists() or not IRON2.exists():
            raise SystemExit("Missing iron armor templates in .tmp_suit_preview")
        l1 = recolor_armor_layer(Image.open(IRON1))
        l2 = recolor_armor_layer(Image.open(IRON2))
        detail_layer1(l1)
        detail_layer2(l2)
        l1.save(OUT_ARMOR / "space_layer_1.png")
        l2.save(OUT_ARMOR / "space_layer_2.png")
        make_arms().save(OUT_ARMOR / "space_suit_arms.png")
        l1.resize((512, 256), Image.NEAREST).save(ROOT / ".tmp_suit_preview/final_layer1.png")
        l2.resize((512, 256), Image.NEAREST).save(ROOT / ".tmp_suit_preview/final_layer2.png")

    item_helmet().save(OUT_ITEM / "space_helmet.png")
    item_chest().save(OUT_ITEM / "space_plate.png")
    item_legs().save(OUT_ITEM / "space_legs.png")
    item_boots().save(OUT_ITEM / "space_boots.png")

    prev = ROOT / ".tmp_suit_preview"
    prev.mkdir(exist_ok=True)
    for n in ("space_helmet", "space_plate", "space_legs", "space_boots"):
        Image.open(OUT_ITEM / f"{n}.png").resize((128, 128), Image.NEAREST).save(prev / f"final_{n}.png")
    print("OK -> space suit items" + ("" if items_only else " + armor layers"))


if __name__ == "__main__":
    main()

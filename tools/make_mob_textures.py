"""
High-quality mob textures inspired by Ad Astra's style:
- limited soft shade ramps (no noise speckles)
- top-left lighting
- clean faces / visors / suit details
Biped & mummy / worker: 128×128 (HD humanoid UV)
Boss / sand golem: 64×64 (model UV)
"""
from __future__ import annotations

from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "src/main/resources/assets/galacticube/textures/entity"
LUNARIAN = ROOT / ".tmp_adastra/entity/assets/ad_astra/textures/entity/mob/lunarian/lunarian.png"
CORRUPTED = ROOT / ".tmp_adastra/entity/assets/ad_astra/textures/entity/mob/lunarian/corrupted_lunarian.png"
T = (0, 0, 0, 0)


def rgb(h: str):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)


def ramp(hexes: list[str]):
    return [rgb(h) for h in hexes]


def put(im, x, y, c):
    if 0 <= x < im.width and 0 <= y < im.height and c[3]:
        im.putpixel((x, y), c)


def fill(im, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            put(im, x, y, c)


def shade_idx(n, i, lo=0):
    """Pick shade from ramp; i 0=darkest .. n-1=lightest."""
    i = max(0, min(n - 1, i))
    return i


# ── soft cuboid unwrap (Ad Astra style: edge darken, top light) ──

def paint_cuboid(im, u, v, w, h, d, pal, *, face_fn=None):
    """pal: list dark→light (len>=4). Optional face_fn(face, lx, ly, fw, fh)->color|None."""
    n = len(pal)

    def cell(face, lx, ly, fw, fh):
        # lighting bias
        if face == "top":
            bi = n - 1
        elif face == "bottom":
            bi = 0
        elif face == "front":
            # brighter toward top-left
            t = 0.55 + 0.25 * (1 - ly / max(1, fh - 1)) + 0.2 * (1 - lx / max(1, fw - 1))
            bi = int(t * (n - 1))
        elif face == "back":
            bi = max(0, n // 2 - 1)
        elif face == "right":
            bi = max(0, n // 2 - 1)
        else:  # left
            bi = min(n - 1, n // 2 + 1)
        # edge rim
        edge = min(lx, ly, fw - 1 - lx, fh - 1 - ly)
        if edge == 0:
            bi = max(0, bi - 2)
        elif edge == 1:
            bi = max(0, bi - 1)
        c = pal[shade_idx(n, bi)]
        if face_fn:
            ov = face_fn(face, lx, ly, fw, fh)
            if ov is not None:
                c = ov
        return c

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


# ── 128×128 biped (2× vanilla UV) ──

def _luma(c):
    return (0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]) / 255.0


def recolor_adastra_humanoid(src: Path, skin, cloth, accent, eye) -> Image.Image:
    """Keep Ad Astra lunarian shading; remap purple→skin, white→cloth, add accent eyes."""
    base = Image.open(src).convert("RGBA")
    out = Image.new("RGBA", base.size, T)
    px_i, px_o = base.load(), out.load()
    for y in range(base.height):
        for x in range(base.width):
            r, g, b, a = px_i[x, y]
            if a < 10:
                continue
            lu = _luma((r, g, b, a))
            # white / light suit
            if r > 180 and g > 180 and b > 180:
                idx = min(len(cloth) - 1, int(lu * (len(cloth) - 1)))
                px_o[x, y] = cloth[idx]
            # cool purple / teal skin-ish
            elif (b > r + 10 and b >= g - 20) or (g > r + 15 and g > 80 and b > 80):
                idx = min(len(skin) - 1, int(lu * (len(skin) - 1)))
                px_o[x, y] = skin[idx]
            # mid gray suit / straps
            elif abs(r - g) < 25 and abs(g - b) < 25:
                idx = min(len(cloth) - 1, max(0, int(lu * (len(cloth) - 1)) - 1))
                px_o[x, y] = cloth[idx]
            # brown / warm details → accent dark
            else:
                idx = min(len(accent) - 1, int(lu * (len(accent) - 1)))
                px_o[x, y] = accent[idx]
    # eyes on face front (128 layout): approx (20-28, 22-26) and (36-44)
    for ex in (22, 38):
        for dy in range(2):
            for dx in range(2):
                px_o[ex + dx, 24 + dy] = eye
        px_o[ex, 24] = (255, 255, 255, 255)
    return out


def detail_suit(im: Image.Image, cloth, accent, eye):
    """Add helmet visor, HUD, ribbing — Ad Astra tech look on top of soft shading."""
    px = im.load()
    # Face front in 128 skin: (16,16)-(31,31)
    for y in range(18, 30):
        for x in range(18, 30):
            if y == 18 or y == 29 or x == 18 or x == 29:
                px[x, y] = cloth[1]
            elif y == 19:
                px[x, y] = accent[-1]
            elif 20 <= y <= 27:
                # glass
                if (x, y) in {(19, 20), (20, 20), (19, 21)}:
                    px[x, y] = (255, 255, 255, 255)
                elif x in (19, 28):
                    px[x, y] = accent[0]
                else:
                    px[x, y] = eye if 22 <= y <= 25 else accent[1]
    # Hat layer face too (80,16) region for overlay — 64+16
    for y in range(18, 30):
        for x in range(80 + 2, 80 + 14):
            if 20 <= y <= 27 and 84 <= x <= 91:
                px[x, y] = (*accent[-1][:3], 180)

    # Chest HUD on body front (40,40)-(55,63) approx
    for y in range(46, 54):
        for x in range(44, 52):
            if y in (46, 53) or x in (44, 51):
                px[x, y] = accent[0]
            else:
                px[x, y] = accent[-1]
    px[46, 49] = (70, 220, 120, 255)
    px[49, 49] = (220, 70, 70, 255)

    # Belt
    for x in range(40, 56):
        for y in range(58, 61):
            if px[x, y][3] > 10:
                px[x, y] = accent[1]

    # Limb ribbing (right arm front ~88,48)
    for y in (52, 60):
        for x in range(88, 96):
            if px[x, y][3] > 10:
                px[x, y] = accent[0]
    for y in (52, 60):
        for x in range(8, 16):
            if px[x, y][3] > 10:
                px[x, y] = accent[0]


def make_biped(path: Path, skin, cloth, accent, eye, *, kind="suit"):
    """
    skin/cloth/accent: ramps dark→light
    kind: suit | undead | ethereal | drone | organic
    """
    # Suit / drone: Ad Astra lunarian shading (best quality)
    if kind in ("suit", "drone") and LUNARIAN.exists():
        im = recolor_adastra_humanoid(LUNARIAN, skin, cloth, accent, eye)
        detail_suit(im, cloth, accent, eye)
        path.parent.mkdir(parents=True, exist_ok=True)
        im.save(path)
        return

    if kind in ("undead", "ethereal") and CORRUPTED.exists():
        im = recolor_adastra_humanoid(CORRUPTED, skin, cloth, accent, eye)
        path.parent.mkdir(parents=True, exist_ok=True)
        im.save(path)
        return

    im = Image.new("RGBA", (128, 128), T)
    S = 2  # scale from 64 UV

    def face_head(face, lx, ly, fw, fh):
        if face != "front":
            return None
        # soft cheeks
        if kind in ("suit", "drone"):
            # visor band
            if 4 <= ly <= 10 and 2 <= lx <= 13:
                if ly == 4:
                    return accent[-1]
                if ly == 10:
                    return accent[0]
                # specular L
                if (lx, ly) in {(3, 5), (4, 5), (3, 6)}:
                    return (255, 255, 255, 255)
                if lx <= 3 or lx >= 12:
                    return accent[1]
                return accent[2] if len(accent) > 2 else accent[-1]
            # helmet rim above visor
            if ly == 3 and 2 <= lx <= 13:
                return skin[1]
        else:
            # organic / undead eyes
            if ly in (5, 6) and lx in (4, 5):
                return eye
            if ly in (5, 6) and lx in (10, 11):
                return eye
            if ly == 5 and lx in (4, 10):
                return (255, 255, 255, 255)  # glint
            # mouth
            if kind == "undead" and ly == 10 and 5 <= lx <= 10:
                return skin[0]
        return None

    def face_body(face, lx, ly, fw, fh):
        if face != "front":
            if face == "back" and kind == "suit" and 2 <= ly <= 10 and 2 <= lx <= 5:
                # oxygen tank
                if lx in (2, 5):
                    return accent[0]
                return accent[2] if len(accent) > 2 else accent[-1]
            return None
        # collar
        if ly <= 1:
            return cloth[1]
        # zipper
        if lx in (7, 8) and 2 <= ly <= 18:
            return cloth[0]
        # chest HUD
        if kind in ("suit", "drone") and 6 <= ly <= 10 and 5 <= lx <= 10:
            if ly == 6 or ly == 10 or lx == 5 or lx == 10:
                return accent[0]
            if (lx, ly) == (6, 8):
                return (80, 220, 120, 255)
            if (lx, ly) == (9, 8):
                return (220, 80, 80, 255)
            return accent[2] if len(accent) > 2 else accent[-1]
        # belt
        if 14 <= ly <= 15:
            return accent[1] if kind != "organic" else cloth[0]
        return None

    def face_limb(face, lx, ly, fw, fh, boot=False):
        if face != "front":
            return None
        if boot and ly >= fh - 4:
            return skin[1] if kind != "suit" else cloth[0]
        # joint band
        if ly in (fh // 2, fh // 2 + 1):
            return accent[1]
        return None

    # Head 8x8x8 → 16x16x16 @ 0,0
    paint_cuboid(im, 0, 0, 16, 16, 16, skin, face_fn=face_head)
    # Hat overlay @ 64,0
    paint_cuboid(im, 64, 0, 16, 16, 16, [skin[min(i + 1, len(skin) - 1)] for i in range(len(skin))],
                 face_fn=None)
    # Body 8x12x4 → 16x24x8 @ 32,32
    paint_cuboid(im, 32, 32, 16, 24, 8, cloth, face_fn=face_body)
    # Right arm 4x12x4 → 8x24x8 @ 80,32
    paint_cuboid(im, 80, 32, 8, 24, 8, cloth, face_fn=lambda f, lx, ly, fw, fh: face_limb(f, lx, ly, fw, fh))
    # Right leg @ 0,32
    paint_cuboid(im, 0, 32, 8, 24, 8, cloth, face_fn=lambda f, lx, ly, fw, fh: face_limb(f, lx, ly, fw, fh, True))
    # Left arm @ 64,96
    paint_cuboid(im, 64, 96, 8, 24, 8, cloth, face_fn=lambda f, lx, ly, fw, fh: face_limb(f, lx, ly, fw, fh))
    # Left leg @ 32,96
    paint_cuboid(im, 32, 96, 8, 24, 8, cloth, face_fn=lambda f, lx, ly, fw, fh: face_limb(f, lx, ly, fw, fh, True))

    # jacket / sleeve overlays lightly tinted (player second layer)
    paint_cuboid(im, 32, 64, 16, 24, 8, [cloth[min(len(cloth) - 1, i + 1)] for i in range(len(cloth))])
    paint_cuboid(im, 80, 64, 8, 24, 8, [cloth[min(len(cloth) - 1, i + 1)] for i in range(len(cloth))])
    paint_cuboid(im, 0, 64, 8, 24, 8, [cloth[min(len(cloth) - 1, i + 1)] for i in range(len(cloth))])
    paint_cuboid(im, 96, 96, 8, 24, 8, [cloth[min(len(cloth) - 1, i + 1)] for i in range(len(cloth))])
    paint_cuboid(im, 0, 96, 8, 24, 8, [cloth[min(len(cloth) - 1, i + 1)] for i in range(len(cloth))])

    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path)


def make_boss(path: Path, shell, accent, eye):
    """128×128 (2× GenericBoss UV) — HD sample on 64 UV model."""
    im = Image.new("RGBA", (128, 128), T)
    s = 2

    def face_head(face, lx, ly, fw, fh):
        if face != "front":
            return None
        if 6 <= ly <= 12 and 4 <= lx <= 15:
            if (lx, ly) in {(4, 7), (5, 7), (4, 8)}:
                return (255, 255, 255, 255)
            if ly in (8, 9) and lx in (6, 7, 12, 13):
                return eye
            if ly in (6, 12):
                return accent[0]
            return accent[-1]
        return None

    def face_body(face, lx, ly, fw, fh):
        if face == "front" and 12 <= ly <= 22 and 10 <= lx <= 21:
            if ly in (12, 22) or lx in (10, 21):
                return accent[0]
            if 14 <= ly <= 20 and 12 <= lx <= 19:
                return accent[-1]
        if face == "back" and 4 <= ly <= 28 and lx in (8, 9, 20, 21):
            return accent[1]
        return None

    paint_cuboid(im, 0, 0, 10 * s, 10 * s, 10 * s, shell, face_fn=face_head)
    paint_cuboid(im, 0, 20 * s, 16 * s, 18 * s, 10 * s, shell, face_fn=face_body)
    paint_cuboid(im, 44 * s, 0, 7 * s, 20 * s, 7 * s, [shell[max(0, i - 1)] for i in range(len(shell))])
    paint_cuboid(im, 44 * s, 27 * s, 7 * s, 20 * s, 7 * s, [shell[max(0, i - 1)] for i in range(len(shell))])
    paint_cuboid(im, 0, 48 * s, 7 * s, 14 * s, 7 * s, [shell[max(0, i - 1)] for i in range(len(shell))])
    paint_cuboid(im, 28 * s, 48 * s, 7 * s, 14 * s, 7 * s, [shell[max(0, i - 1)] for i in range(len(shell))])
    paint_cuboid(im, 40 * s, 48 * s, 3 * s, 5 * s, 8 * s, accent)
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path)


def make_golem(path: Path, shell, accent, eye):
    """128×128 (2× SandGolem UV)."""
    im = Image.new("RGBA", (128, 128), T)
    s = 2

    def face_head(face, lx, ly, fw, fh):
        if face == "front" and ly in (6, 7) and lx in (6, 7, 12, 13):
            return eye
        if face == "front" and ly in (6, 7) and lx in (5, 11):
            return (255, 255, 255, 255)
        return None

    paint_cuboid(im, 0, 0, 10 * s, 8 * s, 10 * s, shell, face_fn=face_head)
    paint_cuboid(im, 0, 18 * s, 14 * s, 16 * s, 8 * s, shell, face_fn=lambda f, lx, ly, fw, fh: (
        accent[-1] if f == "front" and 10 <= ly <= 18 and 8 <= lx <= 19 else None))
    paint_cuboid(im, 44 * s, 0, 6 * s, 18 * s, 6 * s, shell)
    paint_cuboid(im, 44 * s, 24 * s, 6 * s, 18 * s, 6 * s, shell)
    paint_cuboid(im, 0, 42 * s, 6 * s, 14 * s, 6 * s, shell)
    paint_cuboid(im, 24 * s, 42 * s, 6 * s, 14 * s, 6 * s, shell)
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path)


# Palettes: dark → light (Ad Astra–like soft steps)
BIPEDS = [
    # path, skin, cloth, accent, eye, kind
    ("lunar_guardian.png",
     ramp(["#3a3558", "#4f4a78", "#6c62a1", "#746dbd", "#8794e0"]),
     ramp(["#6a7080", "#8a92a0", "#b0b8c4", "#d5dae0", "#eef1f4"]),
     ramp(["#1e5a8a", "#2f8fd0", "#5ec8ff"]), rgb("#e8f6ff"), "suit"),
    ("lunar_boss.png",
     ramp(["#2a2448", "#3d3568", "#5a4f90", "#6e63b8", "#9aa0e8"]),
     ramp(["#3a3f50", "#555c70", "#7a8498", "#a8b0c0", "#d0d6e0"]),
     ramp(["#2040a0", "#4080ff", "#80c0ff"]), rgb("#ffffff"), "suit"),
    ("space_worker.png",
     ramp(["#b8c0c8", "#d0d6dc", "#e4e8ec", "#f2f4f6", "#ffffff"]),
     ramp(["#c8ccd4", "#dde1e8", "#eceff4", "#f5f7fa", "#ffffff"]),
     ramp(["#2a6ea8", "#3f9ad8", "#7ec8f0"]), rgb("#40a0e0"), "suit"),
    ("mummy.png",
     ramp(["#6a5a40", "#8a7858", "#a89870", "#c4b090", "#ddd0b0"]),
     ramp(["#c8b898", "#d8c8a8", "#e4d8bc", "#efe6d0", "#f7f0e0"]),
     ramp(["#8a7040", "#b09050", "#d0b070"]), rgb("#2a2010"), "undead"),
    ("ash_wanderer.png",
     ramp(["#3a2820", "#5a3c28", "#7a5030", "#9a6840", "#b88050"]),
     ramp(["#4a3830", "#6a5040", "#8a6850", "#a88060", "#c09870"]),
     ramp(["#a03010", "#e05020", "#ff9030"]), rgb("#ffc060"), "undead"),
    ("crystal_drone.png",
     ramp(["#3a5a70", "#5080a0", "#70a8c8", "#98c8e0", "#c8e8f8"]),
     ramp(["#a8c8d8", "#c0dce8", "#d8ecf4", "#eef8fc", "#ffffff"]),
     ramp(["#40b0e0", "#70e0ff", "#c0f4ff"]), rgb("#ffffff"), "drone"),
    ("sulfur_slime.png",
     ramp(["#6a7018", "#8a9020", "#a8a828", "#c8c040", "#e0d860"]),
     ramp(["#909028", "#b0a830", "#c8c048", "#d8d060", "#e8e080"]),
     ramp(["#c0a020", "#e0c030", "#ffe060"]), rgb("#303010"), "organic"),
    ("ice_phantom.png",
     ramp(["#608098", "#80a0b8", "#a0c0d8", "#c0dcf0", "#e0f0fc"]),
     ramp(["#b0d0e0", "#c8e0f0", "#e0f0f8", "#f0f8fc", "#ffffff"]),
     ramp(["#60c0e8", "#90e0ff", "#d0f4ff"]), rgb("#ffffff"), "ethereal"),
    ("magnetic_golem.png",
     ramp(["#303848", "#485060", "#687080", "#8890a0", "#a8b0c0"]),
     ramp(["#404858", "#606878", "#808898", "#a0a8b8", "#c0c8d0"]),
     ramp(["#2060c0", "#4088f0", "#80c0ff"]), rgb("#a0d8ff"), "drone"),
    ("bone_guard.png",
     ramp(["#8a8070", "#a89880", "#c0b498", "#d8d0b8", "#f0e8d8"]),
     ramp(["#d0c8b0", "#e0d8c0", "#ece4d0", "#f4f0e4", "#faf8f0"]),
     ramp(["#705840", "#a08050", "#c0a070"]), rgb("#201810"), "undead"),
    ("ice_parasite.png",
     ramp(["#407090", "#5890b0", "#70b0d0", "#98d0e8", "#c8e8f8"]),
     ramp(["#80b8d0", "#a0d0e4", "#c0e4f4", "#e0f4fc", "#f4fcff"]),
     ramp(["#20a0d0", "#50d0f0", "#a0f0ff"]), rgb("#ffffff"), "organic"),
    ("fog_wanderer.png",
     ramp(["#707880", "#9098a0", "#b0b8c0", "#d0d4d8", "#e8ecee"]),
     ramp(["#c0c4c8", "#d4d8dc", "#e4e8ec", "#f0f2f4", "#f8fafc"]),
     ramp(["#90a0b0", "#b0c0d0", "#d0e0f0"]), rgb("#ffffff"), "ethereal"),
    ("shard_wraith.png",
     ramp(["#4a3868", "#685090", "#8870b8", "#a890d0", "#c8b0e8"]),
     ramp(["#9080b0", "#b098d0", "#d0b8e8", "#e8d8f8", "#f8f0ff"]),
     ramp(["#8030c0", "#b050f0", "#e090ff"]), rgb("#ffe0ff"), "ethereal"),
    ("frost_sentinel.png",
     ramp(["#486878", "#688898", "#88a8b8", "#a8c8d8", "#c8e4f0"]),
     ramp(["#d0e0e8", "#e0ecf2", "#eef4f8", "#f6fafc", "#ffffff"]),
     ramp(["#2080c0", "#40b0f0", "#90e0ff"]), rgb("#e0f8ff"), "suit"),
    ("nitrogen_phantom.png",
     ramp(["#305070", "#487090", "#6090b0", "#80b0d0", "#a8d0e8"]),
     ramp(["#80a8c0", "#a0c4d8", "#c0dcec", "#e0f0f8", "#f4faff"]),
     ramp(["#30a0e0", "#60d0ff", "#b0f0ff"]), rgb("#ffffff"), "ethereal"),
    ("shadow_drifter.png",
     ramp(["#181420", "#282030", "#3a3048", "#504060", "#685878"]),
     ramp(["#282030", "#3a3048", "#504060", "#685878", "#887898"]),
     ramp(["#6020a0", "#9030e0", "#c070ff"]), rgb("#e0a0ff"), "ethereal"),
    ("void_parasite.png",
     ramp(["#1a1028", "#2a1838", "#402050", "#603070", "#804090"]),
     ramp(["#301840", "#482858", "#603870", "#805090", "#a070b0"]),
     ramp(["#8010c0", "#b020f0", "#e060ff"]), rgb("#ff80ff"), "organic"),
    ("dungeon/guard/dust_drone.png",
     ramp(["#6a4030", "#8a5840", "#a87050", "#c89068", "#e0b088"]),
     ramp(["#a87850", "#c09068", "#d8a878", "#e8c098", "#f4d8b8"]),
     ramp(["#c06020", "#e08830", "#ffb050"]), rgb("#ffe0a0"), "drone"),
    ("dungeon/guard/pressure_warden.png",
     ramp(["#4a3028", "#6a4535", "#8a5a40", "#a87050", "#c88860"]),
     ramp(["#5a4035", "#7a5848", "#9a7058", "#b88870", "#d0a088"]),
     ramp(["#b02818", "#e04020", "#ff7040"]), rgb("#ffb080"), "suit"),
    ("dungeon/guard/snow_wraith.png",
     ramp(["#8090a0", "#a0b0c0", "#c0d0e0", "#e0eaf2", "#f4f8fc"]),
     ramp(["#e0e8f0", "#eaf0f6", "#f2f6fa", "#f8fafc", "#ffffff"]),
     ramp(["#60a0d0", "#90d0f0", "#d0f0ff"]), rgb("#ffffff"), "ethereal"),
    ("dungeon/guard/stone_sentinel.png",
     ramp(["#585450", "#706c68", "#888480", "#a09c98", "#b8b4b0"]),
     ramp(["#787470", "#908c88", "#a8a4a0", "#c0bcb8", "#d8d4d0"]),
     ramp(["#a08040", "#c0a050", "#e0c070"]), rgb("#fff0c0"), "drone"),
    ("dungeon/guard/gas_spirit.png",
     ramp(["#406030", "#588048", "#70a060", "#90c078", "#b0e090"]),
     ramp(["#80b070", "#a0d090", "#c0e0b0", "#e0f0d0", "#f4ffe8"]),
     ramp(["#60c030", "#90f040", "#c0ff80"]), rgb("#e0ffc0"), "ethereal"),
    ("dungeon/guard/void_warden.png",
     ramp(["#1c1428", "#2c2038", "#403050", "#584068", "#705080"]),
     ramp(["#2c2038", "#403050", "#584068", "#705080", "#9070a0"]),
     ramp(["#7018b0", "#a028e8", "#d070ff"]), rgb("#f0c0ff"), "suit"),
    ("dungeon/guard/rock_drone.png",
     ramp(["#504840", "#686058", "#807870", "#989088", "#b0a8a0"]),
     ramp(["#686058", "#807870", "#989088", "#b0a8a0", "#c8c0b8"]),
     ramp(["#a07030", "#c09040", "#e0b060"]), rgb("#ffe0a0"), "drone"),
    ("dungeon/guard/space_pirate.png",
     ramp(["#2a2830", "#3e3c48", "#585660", "#787480", "#9a98a0"]),
     ramp(["#3e3c48", "#585660", "#787480", "#9a98a0", "#c0bec8"]),
     ramp(["#8a1010", "#c01818", "#f04040"]), rgb("#ff8080"), "suit"),
    ("dungeon/guard/alien_drone.png",
     ramp(["#204828", "#306838", "#488850", "#68b070", "#90d898"]),
     ramp(["#306838", "#488850", "#68b070", "#90d898", "#b8f0c0"]),
     ramp(["#20c060", "#50f090", "#a0ffc8"]), rgb("#e0ffe8"), "drone"),
    ("dungeon/guard/water_spirit.png",
     ramp(["#184868", "#286888", "#3888a8", "#58b0d0", "#88d8f0"]),
     ramp(["#48a0c0", "#70c0e0", "#98d8f0", "#c0ecf8", "#e8f8ff"]),
     ramp(["#20a0e0", "#50d0ff", "#a0e8ff"]), rgb("#ffffff"), "ethereal"),
]

BOSSES = [
    ("infernium.png", ramp(["#5a2010", "#8a3018", "#b84820", "#e06830", "#f0a050"]),
     ramp(["#c04010", "#f06820", "#ffb040"]), rgb("#ffe080")),
    ("solar_warden.png", ramp(["#8a6010", "#b88018", "#d8a028", "#f0c040", "#ffe070"]),
     ramp(["#e09010", "#ffc030", "#ffe890"]), rgb("#fff8d0")),
    ("sulfur_colossus.png", ramp(["#606018", "#808020", "#a0a028", "#c0c038", "#e0e050"]),
     ramp(["#c0b020", "#e0d040", "#fff060"]), rgb("#ffffa0")),
    ("cryomancer.png", ramp(["#285868", "#387888", "#50a0b0", "#70c0d8", "#a0e0f0"]),
     ramp(["#40b0e0", "#80e0ff", "#d0f4ff"]), rgb("#ffffff")),
    ("magnetar.png", ramp(["#203050", "#304870", "#486090", "#6880b0", "#90a8d0"]),
     ramp(["#2060e0", "#50a0ff", "#a0d0ff"]), rgb("#e0f0ff")),
    ("ancient_keeper.png", ramp(["#504030", "#6a5840", "#887050", "#a89068", "#c8b088"]),
     ramp(["#a08030", "#d0b040", "#f0e070"]), rgb("#fff0c0")),
    ("geyser_elemental.png", ramp(["#286060", "#388080", "#50a098", "#70c0b0", "#98e0d0"]),
     ramp(["#30c0b0", "#60f0e0", "#b0fff0"]), rgb("#e0ffff")),
    ("methane_leviathan.png", ramp(["#204028", "#305838", "#487850", "#689868", "#90c088"]),
     ramp(["#30a050", "#60e080", "#a0ffb0"]), rgb("#d0ffd8")),
    ("tectonic_titan.png", ramp(["#4a3020", "#6a4530", "#8a5a40", "#b07050", "#d09068"]),
     ramp(["#c04018", "#f06028", "#ffa050"]), rgb("#ffd0a0")),
    ("luminescent.png", ramp(["#304060", "#486080", "#6880a8", "#90a8d0", "#c0d0f0"]),
     ramp(["#40a0ff", "#80d0ff", "#d0f0ff"]), rgb("#ffffff")),
    ("cryogen.png", ramp(["#5080a0", "#70a0c0", "#90c0e0", "#b8dcf0", "#e0f4fc"]),
     ramp(["#50c0ff", "#90e0ff", "#d8f4ff"]), rgb("#ffffff")),
    ("heart_keeper.png", ramp(["#501828", "#702038", "#903050", "#b84868", "#d87090"]),
     ramp(["#e01840", "#ff4068", "#ff90a8"]), rgb("#ffd0e0")),
    ("eternal_gloom.png", ramp(["#14101c", "#201828", "#302440", "#483058", "#684878"]),
     ramp(["#6018a0", "#9028e0", "#c070ff"]), rgb("#e8b0ff")),
    ("dungeon/boss/dust_titan.png", ramp(["#6a4028", "#8a5838", "#b07048", "#d09060", "#e8b080"]),
     ramp(["#c06020", "#f08830", "#ffc060"]), rgb("#ffe0a0")),
    ("dungeon/boss/acid_leviathan.png", ramp(["#285018", "#3a7028", "#509038", "#70b850", "#98e070"]),
     ramp(["#60e020", "#a0ff40", "#d0ff90"]), rgb("#f0ffc0")),
    ("dungeon/boss/ice_colossus.png", ramp(["#6090b0", "#80b0d0", "#a0d0e8", "#c8e8f8", "#e8f6ff"]),
     ramp(["#50c0ff", "#a0e8ff", "#e0f8ff"]), rgb("#ffffff")),
    ("dungeon/boss/primordial_warden.png", ramp(["#405038", "#587048", "#709058", "#90b070", "#b0d090"]),
     ramp(["#80c040", "#b0e060", "#e0ff90"]), rgb("#f4ffc8")),
    ("dungeon/boss/atmospheric_leviathan.png", ramp(["#403060", "#584080", "#7858a8", "#9878c8", "#c0a0e8"]),
     ramp(["#8040e0", "#b070ff", "#e0b0ff"]), rgb("#f8e0ff")),
    ("dungeon/boss/abyssal_horror.png", ramp(["#181028", "#281838", "#402850", "#603870", "#805090"]),
     ramp(["#7018c0", "#a030f0", "#d080ff"]), rgb("#f0c0ff")),
    ("dungeon/boss/asteroid_golem.png", ramp(["#504840", "#686058", "#807870", "#a09890", "#c0b8b0"]),
     ramp(["#a08040", "#d0b050", "#f0e080"]), rgb("#fff8c0")),
    ("dungeon/boss/meteorite_leviathan.png", ramp(["#3a2820", "#5a3830", "#7a5040", "#a06850", "#c88868"]),
     ramp(["#c03810", "#f06020", "#ffb050"]), rgb("#ffe0a0")),
    ("dungeon/boss/stellar_devastator.png", ramp(["#201838", "#302850", "#483868", "#685090", "#9070c0"]),
     ramp(["#e0a020", "#ffd040", "#fff0a0"]), rgb("#ffffe0")),
    ("dungeon/boss/abyssal_kraken.png", ramp(["#102040", "#183058", "#284878", "#386898", "#5890c0"]),
     ramp(["#1860c0", "#40a0f0", "#90d8ff"]), rgb("#e0f4ff")),
]


def main():
    for rel, skin, cloth, accent, eye, kind in BIPEDS:
        make_biped(OUT / rel, skin, cloth, accent, eye, kind=kind)
        print("biped", rel)
    for rel, shell, accent, eye in BOSSES:
        make_boss(OUT / rel, shell, accent, eye)
        print("boss", rel)
    make_golem(OUT / "sand_golem.png",
               ramp(["#8a6038", "#a87848", "#c09058", "#d8a870", "#e8c090"]),
               ramp(["#c08030", "#e0a040", "#ffd070"]),
               rgb("#ffe8a0"))
    print("golem sand_golem.png")
    print(f"OK {len(BIPEDS) + len(BOSSES) + 1} textures")


if __name__ == "__main__":
    main()

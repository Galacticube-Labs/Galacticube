"""Recolor vanilla iron ingot + build improved multi-variant planet ores."""
from __future__ import annotations

import json
import random
from pathlib import Path

from PIL import Image, ImageEnhance, ImageOps

ROOT = Path(__file__).resolve().parents[1]
MC = ROOT / ".tmp_mc_tex" / "assets" / "minecraft" / "textures"
GC_BLOCK = ROOT / "src" / "main" / "resources" / "assets" / "galacticube" / "textures" / "block"
GC_ITEM = ROOT / "src" / "main" / "resources" / "assets" / "galacticube" / "textures" / "item"
MODELS = ROOT / "src" / "main" / "resources" / "assets" / "galacticube" / "models" / "block"
STATES = ROOT / "src" / "main" / "resources" / "assets" / "galacticube" / "blockstates"

PALETTES = {
    "lunar_iron": (140, 180, 230),
    "titanium": (210, 220, 235),
    "nickel": (190, 200, 140),
    "uranium": (120, 210, 90),
    "mars_iron": (200, 110, 70),
    "enceladus_ice_crystal": (160, 230, 255),
}

# ore_id -> (stone texture path relative to GC_BLOCK, material key, variants)
ORES = {
    "lunar_iron_ore": ("lunar_stone.png", "lunar_iron", 4),
    "mars_iron_ore": ("mars_stone.png", "mars_iron", 4),
    "titanium_ore": ("lunar_stone.png", "titanium", 4),
    "nickel_ore": ("mars_stone.png", "nickel", 4),
    "uranium_ore": ("lunar_stone.png", "uranium", 4),
    "enceladus_ice_crystal_ore": ("lunar_stone.png", "enceladus_ice_crystal", 4),
}

INGOTS = {
    "lunar_iron_ingot.png": "lunar_iron",
    "mars_iron_ingot.png": "mars_iron",
    "titanium_ingot.png": "titanium",
    "nickel_ingot.png": "nickel",
    "uranium_ingot.png": "uranium",
}


def tint_pixel(r: int, g: int, b: int, target: tuple[int, int, int], strength: float = 0.9) -> tuple[int, int, int]:
    lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
    tr, tg, tb = target
    nr = int(tr * lum * 1.4)
    ng = int(tg * lum * 1.4)
    nb = int(tb * lum * 1.4)
    nr = int(nr * strength + r * (1 - strength))
    ng = int(ng * strength + g * (1 - strength))
    nb = int(nb * strength + b * (1 - strength))
    return max(0, min(255, nr)), max(0, min(255, ng)), max(0, min(255, nb))


def recolor_all(img: Image.Image, target: tuple[int, int, int], strength: float = 0.92) -> Image.Image:
    img = img.convert("RGBA")
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a < 16:
                continue
            nr, ng, nb = tint_pixel(r, g, b, target, strength)
            px[x, y] = (nr, ng, nb, a)
    return img


def extract_ore_mask(ore: Image.Image, stone_ref: Image.Image | None = None) -> Image.Image:
    """Alpha mask: bright/colored flecks from vanilla ore texture."""
    ore = ore.convert("RGBA")
    # Prefer difference from average stone tone in the ore image itself
    px = ore.load()
    w, h = ore.size
    # Estimate background as median-ish gray of darker pixels
    samples = []
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a > 200:
                samples.append((r + g + b) / 3)
    samples.sort()
    bg = samples[len(samples) // 3] if samples else 100

    mask = Image.new("L", (w, h), 0)
    mp = mask.load()
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a < 16:
                continue
            lum = (r + g + b) / 3
            chroma = max(r, g, b) - min(r, g, b)
            # Flecks: brighter than stone bg or more chromatic
            if lum > bg + 18 or (chroma > 18 and lum > bg - 5):
                # Soft mask by delta
                strength = min(255, int((lum - bg) * 6 + chroma * 4))
                mp[x, y] = max(40, strength)
    return mask


def tint_base_stone(base: Image.Image, material: str) -> Image.Image:
    """Subtle material wash on stone (enceladus → icy)."""
    base = base.convert("RGBA")
    if material == "enceladus_ice_crystal":
        # Push toward icy pale blue-white
        return recolor_all(base, (200, 230, 245), strength=0.55)
    if material == "titanium":
        return recolor_all(base, (180, 190, 205), strength=0.25)
    if material == "uranium":
        # Slightly darker / greenish rock
        return recolor_all(base, (90, 110, 80), strength=0.2)
    if material == "nickel":
        return recolor_all(base, (160, 150, 110), strength=0.18)
    return base


def compose_ore(
    base: Image.Image,
    ore_src: Image.Image,
    fleck_color: tuple[int, int, int],
    rng: random.Random,
    transform: str,
) -> Image.Image:
    base = base.convert("RGBA").resize((16, 16), Image.NEAREST)
    ore_src = ore_src.convert("RGBA").resize((16, 16), Image.NEAREST)

    if transform == "flip_h":
        ore_src = ImageOps.mirror(ore_src)
    elif transform == "flip_v":
        ore_src = ImageOps.flip(ore_src)
    elif transform == "rot90":
        ore_src = ore_src.transpose(Image.ROTATE_90)
    elif transform == "rot180":
        ore_src = ore_src.transpose(Image.ROTATE_180)

    mask = extract_ore_mask(ore_src)
    flecks = recolor_all(ore_src, fleck_color, strength=0.95)
    # Boost fleck contrast
    flecks = ImageEnhance.Contrast(flecks).enhance(1.15)

    out = base.copy()
    # Slight noise variation per variant
    px = out.load()
    for y in range(16):
        for x in range(16):
            if rng.random() < 0.04:
                r, g, b, a = px[x, y]
                d = rng.randint(-8, 8)
                px[x, y] = (
                    max(0, min(255, r + d)),
                    max(0, min(255, g + d)),
                    max(0, min(255, b + d)),
                    a,
                )

    out.paste(flecks, (0, 0), mask)

    # Extra sparse bright crystals for more "ore" look
    op = out.load()
    for _ in range(rng.randint(3, 7)):
        x, y = rng.randint(1, 14), rng.randint(1, 14)
        lum = rng.uniform(0.7, 1.15)
        cr = min(255, int(fleck_color[0] * lum))
        cg = min(255, int(fleck_color[1] * lum))
        cb = min(255, int(fleck_color[2] * lum))
        op[x, y] = (cr, cg, cb, 255)
        if rng.random() < 0.5:
            op[min(15, x + 1), y] = (max(0, cr - 30), max(0, cg - 30), max(0, cb - 30), 255)

    return out


TRANSFORMS = ["none", "flip_h", "flip_v", "rot90", "rot180", "flip_h"]


def write_model(name: str, texture: str) -> None:
    MODELS.mkdir(parents=True, exist_ok=True)
    data = {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": f"galacticube:block/{texture}"},
    }
    (MODELS / f"{name}.json").write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def write_blockstate(ore_id: str, n: int) -> None:
    STATES.mkdir(parents=True, exist_ok=True)
    variants = []
    for i in range(n):
        model = ore_id if i == 0 else f"{ore_id}_{i}"
        # Include rotations for more visual variety
        for y_rot in (0, 90, 180, 270):
            entry = {"model": f"galacticube:block/{model}", "weight": 1}
            if y_rot:
                entry["y"] = y_rot
            variants.append(entry)
    data = {"variants": {"": variants}}
    (STATES / f"{ore_id}.json").write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def main() -> None:
    iron_ingot = Image.open(MC / "item" / "iron_ingot.png")
    iron_ore = Image.open(MC / "block" / "iron_ore.png")
    copper_ore = Image.open(MC / "block" / "copper_ore.png")
    gold_ore = Image.open(MC / "block" / "gold_ore.png")
    ore_patterns = [iron_ore, copper_ore, gold_ore, iron_ore]

    # 1) Ingots
    for filename, mat in INGOTS.items():
        out = recolor_all(iron_ingot, PALETTES[mat], strength=0.93)
        path = GC_ITEM / filename
        out.save(path)
        print("ingot", path.name)

    # 2) Ores + variants
    for ore_id, (stone_name, mat, n_var) in ORES.items():
        stone_path = GC_BLOCK / stone_name
        if not stone_path.exists():
            print("missing stone", stone_path)
            continue
        base = tint_base_stone(Image.open(stone_path), mat)
        color = PALETTES[mat]
        rng = random.Random(hash(ore_id) & 0xFFFFFFFF)

        for i in range(n_var):
            pattern = ore_patterns[i % len(ore_patterns)]
            transform = TRANSFORMS[i % len(TRANSFORMS)]
            tex = compose_ore(base, pattern, color, rng, transform)
            if i == 0:
                name = ore_id
            else:
                name = f"{ore_id}_{i}"
            tex_path = GC_BLOCK / f"{name}.png"
            tex.save(tex_path)
            write_model(name, name)
            print("ore", tex_path.name)

        write_blockstate(ore_id, n_var)
        print("blockstate", ore_id)

    print("done")


if __name__ == "__main__":
    main()

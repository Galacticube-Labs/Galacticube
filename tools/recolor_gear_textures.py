"""Recolor vanilla Minecraft iron gear into Galacticube material palettes."""
from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / ".tmp_mc_tex" / "assets" / "minecraft" / "textures"
OUT_ITEM = ROOT / "src" / "main" / "resources" / "assets" / "galacticube" / "textures" / "item"
OUT_ARMOR = ROOT / "src" / "main" / "resources" / "assets" / "galacticube" / "textures" / "models" / "armor"

# Target RGB for metal midtone (iron gray ~ #D8D8D8 mapped toward this)
PALETTES = {
    "lunar_iron": (140, 180, 230),   # moon blue-silver
    "titanium": (210, 220, 235),     # bright titanium
    "nickel": (190, 200, 140),       # pale olive
    "uranium": (120, 210, 90),       # toxic green
    "mars_iron": (200, 110, 70),     # rusty mars
}

TOOL_BASES = {
    "sword": "item/iron_sword.png",
    "pickaxe": "item/iron_pickaxe.png",
    "axe": "item/iron_axe.png",
    "shovel": "item/iron_shovel.png",
    "hoe": "item/iron_hoe.png",
    "spear": "item/trident.png",
}

ARMOR_ITEM_BASES = {
    "helmet": "item/iron_helmet.png",
    "chestplate": "item/iron_chestplate.png",
    "leggings": "item/iron_leggings.png",
    "boots": "item/iron_boots.png",
}

ARMOR_LAYER_BASES = {
    "layer_1": "models/armor/iron_layer_1.png",
    "layer_2": "models/armor/iron_layer_2.png",
}


def is_handle(r: int, g: int, b: int, a: int) -> bool:
    """Keep wooden handles (warm brown) and dark stick pixels."""
    if a < 16:
        return False
    # Classic MC stick: brown / orange-brown
    if r > g + 8 and g > b + 5 and r > 60:
        return True
    # Dark grip shades that are still warm
    if r >= g >= b and (r - b) > 25 and r < 120 and g < 90:
        return True
    return False


def is_metal(r: int, g: int, b: int, a: int) -> bool:
    if a < 16 or is_handle(r, g, b, a):
        return False
    mx, mn = max(r, g, b), min(r, g, b)
    # Gray / desaturated iron head
    if (mx - mn) <= 45 and mx >= 40:
        return True
    # Trident teal-ish prongs → treat as metal
    if b > r and g > r and (mx - mn) < 80 and mx > 50:
        return True
    return False


def tint_metal(r: int, g: int, b: int, target: tuple[int, int, int]) -> tuple[int, int, int]:
    """Preserve luminance, push chroma toward target."""
    lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
    # Iron midtone reference ~0.75; scale target by relative brightness
    tr, tg, tb = target
    # Mix luminance with target color
    out_r = int(max(0, min(255, tr * lum * 1.35)))
    out_g = int(max(0, min(255, tg * lum * 1.35)))
    out_b = int(max(0, min(255, tb * lum * 1.35)))
    # Keep a bit of original variation
    out_r = int(out_r * 0.85 + r * 0.15)
    out_g = int(out_g * 0.85 + g * 0.15)
    out_b = int(out_b * 0.85 + b * 0.15)
    return (
        max(0, min(255, out_r)),
        max(0, min(255, out_g)),
        max(0, min(255, out_b)),
    )


def recolor(img: Image.Image, target: tuple[int, int, int]) -> Image.Image:
    img = img.convert("RGBA")
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a < 16:
                continue
            if is_metal(r, g, b, a):
                nr, ng, nb = tint_metal(r, g, b, target)
                px[x, y] = (nr, ng, nb, a)
    return img


def item_name(material: str, kind: str) -> str:
    if material == "lunar_iron":
        if kind in ("helmet", "chestplate", "leggings", "boots"):
            return f"lunar_{kind}.png"
        return f"lunar_iron_{kind}.png"
    if material == "mars_iron":
        return f"mars_iron_{kind}.png"
    return f"{material}_{kind}.png"


def main() -> None:
    OUT_ITEM.mkdir(parents=True, exist_ok=True)
    OUT_ARMOR.mkdir(parents=True, exist_ok=True)

    for material, color in PALETTES.items():
        # Tools
        for kind, rel in TOOL_BASES.items():
            if material == "mars_iron" and kind == "spear":
                continue  # no mars spear in mod
            src = SRC / rel
            if not src.exists():
                print("missing", src)
                continue
            out = OUT_ITEM / item_name(material, kind)
            recolor(Image.open(src), color).save(out)
            print("wrote", out.relative_to(ROOT))

        # Armor items (mars has tools only)
        if material == "mars_iron":
            continue
        for kind, rel in ARMOR_ITEM_BASES.items():
            src = SRC / rel
            out = OUT_ITEM / item_name(material, kind)
            recolor(Image.open(src), color).save(out)
            print("wrote", out.relative_to(ROOT))

        for layer, rel in ARMOR_LAYER_BASES.items():
            src = SRC / rel
            out = OUT_ARMOR / f"{material}_{layer}.png"
            recolor(Image.open(src), color).save(out)
            print("wrote", out.relative_to(ROOT))

    print("done")


if __name__ == "__main__":
    main()

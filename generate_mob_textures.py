#!/usr/bin/env python3
"""
Generate *proper* entity textures for Galacticube.

Why this exists:
- Entity models (Zombie/Biped) use a specific UV layout. Just drawing a "pretty picture" on a 64x64
  won't map correctly and looks broken.
- This generator fills the standard Minecraft biped skin layout so the textures are actually usable.
"""

from __future__ import annotations

from dataclasses import dataclass
from PIL import Image, ImageDraw
import os


def clamp(v: int) -> int:
    return max(0, min(255, v))


def shade(rgb: tuple[int, int, int], delta: int) -> tuple[int, int, int, int]:
    r, g, b = rgb
    return (clamp(r + delta), clamp(g + delta), clamp(b + delta), 255)


def fill(draw: ImageDraw.ImageDraw, x: int, y: int, w: int, h: int, color: tuple[int, int, int, int]) -> None:
    draw.rectangle([x, y, x + w - 1, y + h - 1], fill=color)


def outline(draw: ImageDraw.ImageDraw, x: int, y: int, w: int, h: int, color: tuple[int, int, int, int]) -> None:
    draw.rectangle([x, y, x + w - 1, y + h - 1], outline=color)


@dataclass(frozen=True)
class CubeUV:
    # Standard 64x64 biped skin layout (same as player).
    top: tuple[int, int, int, int]
    bottom: tuple[int, int, int, int]
    right: tuple[int, int, int, int]
    front: tuple[int, int, int, int]
    left: tuple[int, int, int, int]
    back: tuple[int, int, int, int]


HEAD = CubeUV(
    top=(8, 0, 8, 8),
    bottom=(16, 0, 8, 8),
    right=(0, 8, 8, 8),
    front=(8, 8, 8, 8),
    left=(16, 8, 8, 8),
    back=(24, 8, 8, 8),
)

BODY = CubeUV(
    top=(20, 16, 8, 4),
    bottom=(28, 16, 8, 4),
    right=(16, 20, 4, 12),
    front=(20, 20, 8, 12),
    left=(28, 20, 4, 12),
    back=(32, 20, 8, 12),
)

RIGHT_ARM = CubeUV(
    top=(44, 16, 4, 4),
    bottom=(48, 16, 4, 4),
    right=(40, 20, 4, 12),
    front=(44, 20, 4, 12),
    left=(48, 20, 4, 12),
    back=(52, 20, 4, 12),
)

RIGHT_LEG = CubeUV(
    top=(4, 16, 4, 4),
    bottom=(8, 16, 4, 4),
    right=(0, 20, 4, 12),
    front=(4, 20, 4, 12),
    left=(8, 20, 4, 12),
    back=(12, 20, 4, 12),
)

# Left limbs (used by player model, safe to fill for zombies too).
LEFT_ARM = CubeUV(
    top=(36, 48, 4, 4),
    bottom=(40, 48, 4, 4),
    right=(32, 52, 4, 12),
    front=(36, 52, 4, 12),
    left=(40, 52, 4, 12),
    back=(44, 52, 4, 12),
)

LEFT_LEG = CubeUV(
    top=(20, 48, 4, 4),
    bottom=(24, 48, 4, 4),
    right=(16, 52, 4, 12),
    front=(20, 52, 4, 12),
    left=(24, 52, 4, 12),
    back=(28, 52, 4, 12),
)


def paint_cube(draw: ImageDraw.ImageDraw, uv: CubeUV, base_rgb: tuple[int, int, int], edge_delta: int = -18) -> None:
    # Basic shaded cube so all faces are non-empty and readable.
    fill(draw, *uv.top, shade(base_rgb, +18))
    fill(draw, *uv.bottom, shade(base_rgb, -24))
    fill(draw, *uv.front, shade(base_rgb, +6))
    fill(draw, *uv.back, shade(base_rgb, -8))
    fill(draw, *uv.right, shade(base_rgb, -4))
    fill(draw, *uv.left, shade(base_rgb, -4))

    # Light outlines on each face for crisp pixels.
    for face in (uv.top, uv.bottom, uv.front, uv.back, uv.right, uv.left):
        outline(draw, *face, shade(base_rgb, edge_delta))


def draw_visor(draw: ImageDraw.ImageDraw, face: tuple[int, int, int, int], color: tuple[int, int, int, int]) -> None:
    x, y, w, h = face
    # A big visor centered on front face (8x8)
    fill(draw, x + 1, y + 2, w - 2, 4, color)
    fill(draw, x + 2, y + 3, w - 4, 2, (220, 245, 255, 255))


def draw_glow_eyes(draw: ImageDraw.ImageDraw, face: tuple[int, int, int, int], glow: tuple[int, int, int, int]) -> None:
    x, y, _, _ = face
    fill(draw, x + 2, y + 3, 2, 2, glow)
    fill(draw, x + 5, y + 3, 2, 2, glow)
    fill(draw, x + 2, y + 3, 1, 1, (255, 255, 255, 255))
    fill(draw, x + 6, y + 3, 1, 1, (255, 255, 255, 255))


def create_space_worker_texture() -> Image.Image:
    """Zombie/biped-compatible skin with a space suit + helmet visor."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    suit = (235, 236, 242)
    suit_trim = (190, 192, 205, 255)
    boot = (55, 55, 65)
    visor = (80, 150, 255, 255)

    paint_cube(draw, HEAD, suit)
    paint_cube(draw, BODY, suit)
    paint_cube(draw, RIGHT_ARM, suit)
    paint_cube(draw, LEFT_ARM, suit)
    paint_cube(draw, RIGHT_LEG, suit)
    paint_cube(draw, LEFT_LEG, suit)

    # Helmet visor on head front.
    draw_visor(draw, HEAD.front, visor)
    # Small vents on head bottom/front.
    hx, hy, _, _ = HEAD.front
    fill(draw, hx + 2, hy + 6, 1, 1, (60, 60, 70, 255))
    fill(draw, hx + 4, hy + 6, 1, 1, (60, 60, 70, 255))
    fill(draw, hx + 6, hy + 6, 1, 1, (60, 60, 70, 255))

    # Chest panel on body front.
    bx, by, _, _ = BODY.front
    fill(draw, bx + 1, by + 2, 6, 5, (215, 216, 225, 255))
    outline(draw, bx + 1, by + 2, 6, 5, suit_trim)
    fill(draw, bx + 2, by + 3, 2, 2, (0, 200, 120, 255))
    fill(draw, bx + 5, by + 3, 1, 2, (255, 200, 60, 255))

    # Backpack on body back.
    bbx, bby, _, _ = BODY.back
    fill(draw, bbx + 1, bby + 2, 6, 8, (210, 212, 220, 255))
    outline(draw, bbx + 1, bby + 2, 6, 8, suit_trim)
    fill(draw, bbx + 2, bby + 3, 4, 6, (140, 180, 255, 255))

    # Boots: dark band on leg fronts.
    for leg_front in (RIGHT_LEG.front, LEFT_LEG.front):
        lx, ly, lw, lh = leg_front
        fill(draw, lx, ly + lh - 3, lw, 3, shade(boot, 0))
        outline(draw, lx, ly + lh - 3, lw, 3, (20, 20, 25, 255))

    # Arm cuffs.
    for arm_front in (RIGHT_ARM.front, LEFT_ARM.front):
        ax, ay, aw, _ = arm_front
        fill(draw, ax, ay + 9, aw, 3, suit_trim)

    return img


def create_lunar_guardian_texture() -> Image.Image:
    """Zombie skin: lunar armor + purple visor and chest core."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    armor = (70, 72, 86)
    armor2 = (95, 98, 120, 255)
    glow = (170, 120, 255, 255)

    paint_cube(draw, HEAD, armor)
    paint_cube(draw, BODY, armor)
    paint_cube(draw, RIGHT_ARM, armor)
    paint_cube(draw, LEFT_ARM, armor)
    paint_cube(draw, RIGHT_LEG, armor)
    paint_cube(draw, LEFT_LEG, armor)

    # Visor slit.
    x, y, _, _ = HEAD.front
    fill(draw, x + 1, y + 3, 6, 2, glow)
    fill(draw, x + 2, y + 3, 4, 1, (235, 210, 255, 255))

    # Helmet plating lines.
    tx, ty, _, _ = HEAD.top
    fill(draw, tx + 1, ty + 2, 6, 1, armor2)
    fill(draw, tx + 2, ty + 4, 4, 1, armor2)

    # Chest core + plating on body front.
    bx, by, _, _ = BODY.front
    fill(draw, bx + 1, by + 1, 6, 10, shade((85, 88, 110), 0))
    outline(draw, bx + 1, by + 1, 6, 10, armor2)
    fill(draw, bx + 3, by + 4, 2, 2, glow)
    fill(draw, bx + 2, by + 7, 4, 1, armor2)

    # Arm plating stripes.
    for arm_front in (RIGHT_ARM.front, LEFT_ARM.front):
        ax, ay, aw, _ = arm_front
        fill(draw, ax, ay + 2, aw, 1, armor2)
        fill(draw, ax, ay + 6, aw, 1, armor2)
        fill(draw, ax + 1, ay + 9, aw - 2, 2, glow)

    # Knee plates.
    for leg_front in (RIGHT_LEG.front, LEFT_LEG.front):
        lx, ly, lw, _ = leg_front
        fill(draw, lx, ly + 5, lw, 2, armor2)

    return img


def create_lunar_boss_texture() -> Image.Image:
    """Player/biped skin: boss armor + crown motif + glowing eyes and runes."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    base = (38, 34, 52)
    armor = (70, 56, 98)
    glow = (190, 140, 255, 255)
    trim = (120, 110, 150, 255)

    paint_cube(draw, HEAD, base)
    paint_cube(draw, BODY, armor)
    paint_cube(draw, RIGHT_ARM, armor)
    paint_cube(draw, LEFT_ARM, armor)
    paint_cube(draw, RIGHT_LEG, base)
    paint_cube(draw, LEFT_LEG, base)

    # Glowing eyes.
    draw_glow_eyes(draw, HEAD.front, glow)

    # Crown pattern on head top.
    tx, ty, _, _ = HEAD.top
    fill(draw, tx + 0, ty + 1, 8, 1, glow)
    fill(draw, tx + 1, ty + 0, 1, 2, glow)
    fill(draw, tx + 3, ty + 0, 1, 2, glow)
    fill(draw, tx + 5, ty + 0, 1, 2, glow)
    fill(draw, tx + 7, ty + 0, 1, 2, glow)

    # Chest rune on body front.
    bx, by, _, _ = BODY.front
    fill(draw, bx + 2, by + 2, 4, 6, shade((55, 45, 78), 0))
    outline(draw, bx + 2, by + 2, 4, 6, trim)
    fill(draw, bx + 3, by + 3, 2, 2, glow)
    fill(draw, bx + 3, by + 6, 2, 1, glow)

    # Shoulders: highlight on arm tops.
    for arm_top in (RIGHT_ARM.top, LEFT_ARM.top):
        ax, ay, aw, ah = arm_top
        fill(draw, ax, ay, aw, ah, shade((80, 70, 120), 0))
        outline(draw, ax, ay, aw, ah, trim)

    # Rune bands on arms/legs fronts.
    for part_front in (RIGHT_ARM.front, LEFT_ARM.front, RIGHT_LEG.front, LEFT_LEG.front):
        px, py, pw, _ = part_front
        fill(draw, px + 1, py + 3, pw - 2, 1, glow)
        fill(draw, px + 1, py + 8, pw - 2, 1, glow)

    return img


def main() -> None:
    out_dir = "src/main/resources/assets/galacticube/textures/entity"
    os.makedirs(out_dir, exist_ok=True)

    print("Generating entity textures (UV-correct)...")

    create_space_worker_texture().save(os.path.join(out_dir, "space_worker.png"))
    print("Created space_worker.png")

    create_lunar_guardian_texture().save(os.path.join(out_dir, "lunar_guardian.png"))
    print("Created lunar_guardian.png")

    create_lunar_boss_texture().save(os.path.join(out_dir, "lunar_boss.png"))
    print("Created lunar_boss.png")

    print("Done.")


if __name__ == "__main__":
    main()


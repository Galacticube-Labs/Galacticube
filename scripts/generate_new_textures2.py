#!/usr/bin/env python3
"""
Генерация 16×16 текстур блоков планет/спутников Galacticube по тому же принципу, что и generate_mars_textures.py:
- камень: фон + эллипсы + случайные линии-трещины;
- пыль / лёд: фон + мелкие пиксели (для льда те же параметры, другие палитры).

Запуск из корня репозитория:
  python scripts/generate_new_textures2.py
"""

from __future__ import annotations

import io
import os
import random
import sys
from typing import Optional, Tuple

from PIL import Image, ImageDraw

RGBA = Tuple[int, int, int, int]

SIZE = 16


def _seed(name: str) -> None:
    random.seed(hash(name) % (2**32))


def create_stone_texture(
    base: RGBA,
    light: RGBA,
    dark: RGBA,
    detail: RGBA,
    seed_key: str,
    ellipse_count: int = 30,
    line_count: int = 5,
    fixed_seed: Optional[int] = None,
) -> Image.Image:
    """Текстура камня — как create_mars_stone в оригинальном скрипте."""
    img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    draw.rectangle([0, 0, SIZE, SIZE], fill=base)
    if fixed_seed is not None:
        random.seed(fixed_seed)
    else:
        _seed(seed_key)
    for _ in range(ellipse_count):
        x = random.randint(0, SIZE - 1)
        y = random.randint(0, SIZE - 1)
        s = random.randint(1, 2)
        color = random.choice([light, dark, detail])
        draw.ellipse([x, y, x + s, y + s], fill=color)
    for _ in range(line_count):
        x1 = random.randint(0, SIZE - 1)
        y1 = random.randint(0, SIZE - 1)
        x2 = random.randint(0, SIZE - 1)
        y2 = random.randint(0, SIZE - 1)
        draw.line([x1, y1, x2, y2], fill=dark, width=1)
    return img


def create_surface_texture(
    base: RGBA,
    light: RGBA,
    dark: RGBA,
    seed_key: str,
    particle_count: int = 50,
    fixed_seed: Optional[int] = None,
) -> Image.Image:
    """Пыль или лёд — как create_mars_dust в оригинальном скрипте."""
    img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    draw.rectangle([0, 0, SIZE, SIZE], fill=base)
    if fixed_seed is not None:
        random.seed(fixed_seed)
    else:
        _seed(seed_key)
    for _ in range(particle_count):
        x = random.randint(0, SIZE - 1)
        y = random.randint(0, SIZE - 1)
        color = random.choice([light, dark])
        draw.rectangle([x, y, x + 1, y + 1], fill=color)
    return img


# Камень: base, light, dark, detail | поверхность: base, light, dark
# surface: "dust" -> имя {prefix}_dust.png, "ice" -> {prefix}_ice.png
BodyRow = Tuple[str, Optional[str], Tuple[RGBA, RGBA, RGBA, RGBA], Tuple[RGBA, RGBA, RGBA]]

# Палитры — условные, но различимые между телами.
BODIES: list[BodyRow] = [
    # Солнечная система и луны
    ("moon", None, ((90, 90, 95, 255), (120, 120, 128, 255), (55, 55, 60, 255), (100, 100, 108, 255)), ((0, 0, 0, 0), (0, 0, 0, 0), (0, 0, 0, 0))),  # только moon_rock.png
    (
        "lunar",
        "dust",
        ((98, 98, 102, 255), (128, 128, 134, 255), (62, 62, 66, 255), (108, 108, 114, 255)),
        ((168, 168, 172, 255), (198, 198, 205, 255), (138, 138, 145, 255)),
    ),  # lunar_stone + lunar_dust (поверхность Луны в ворлдгене)
    ("mars", "dust", ((140, 60, 40, 255), (180, 90, 60, 255), (100, 40, 25, 255), (160, 70, 50, 255)), ((180, 100, 70, 255), (200, 120, 90, 255), (150, 80, 55, 255))),
    ("venus", "dust", ((110, 75, 35, 255), (150, 110, 55, 255), (70, 45, 20, 255), (130, 90, 45, 255)), ((160, 120, 70, 255), (190, 145, 90, 255), (120, 85, 50, 255))),
    ("mercury", "dust", ((95, 85, 80, 255), (130, 120, 115, 255), (60, 55, 52, 255), (110, 100, 95, 255)), ((140, 130, 125, 255), (165, 155, 150, 255), (110, 100, 95, 255))),
    ("io", "dust", ((140, 110, 45, 255), (180, 150, 70, 255), (90, 65, 25, 255), (155, 125, 55, 255)), ((175, 140, 60, 255), (200, 170, 90, 255), (130, 100, 45, 255))),
    ("europa", "dust", ((175, 185, 195, 255), (210, 220, 235, 255), (130, 140, 155, 255), (190, 200, 215, 255)), ((200, 215, 230, 255), (230, 240, 250, 255), (165, 180, 200, 255))),
    ("titan", "dust", ((95, 70, 40, 255), (130, 100, 60, 255), (60, 45, 25, 255), (110, 85, 50, 255)), ((120, 90, 55, 255), (145, 115, 75, 255), (85, 60, 35, 255))),
    ("enceladus", "dust", ((210, 220, 230, 255), (235, 245, 255, 255), (175, 185, 200, 255), (220, 230, 240, 255)), ((225, 235, 245, 255), (245, 250, 255, 255), (195, 205, 220, 255))),
    ("miranda", "dust", ((115, 115, 120, 255), (145, 145, 152, 255), (80, 80, 85, 255), (128, 128, 135, 255)), ((150, 150, 158, 255), (175, 175, 185, 255), (120, 120, 128, 255))),
    ("ariel", "dust", ((105, 110, 125, 255), (135, 142, 160, 255), (75, 78, 90, 255), (120, 125, 140, 255)), ((140, 148, 165, 255), (165, 175, 190, 255), (115, 120, 135, 255))),
    ("triton", "dust", ((95, 110, 130, 255), (125, 145, 170, 255), (65, 75, 90, 255), (110, 125, 145, 255)), ((130, 150, 175, 255), (160, 180, 200, 255), (100, 115, 135, 255))),
    ("nereid", "dust", ((85, 88, 95, 255), (115, 118, 128, 255), (55, 58, 65, 255), (100, 102, 110, 255)), ((120, 125, 135, 255), (145, 150, 160, 255), (95, 98, 105, 255))),
    ("pluto", "ice", ((120, 125, 140, 255), (150, 158, 175, 255), (85, 88, 100, 255), (135, 140, 155, 255)), ((175, 185, 200, 255), (200, 210, 225, 255), (140, 148, 165, 255))),
    ("ceres", "ice", ((110, 105, 100, 255), (140, 135, 130, 255), (75, 72, 68, 255), (125, 120, 115, 255)), ((150, 148, 145, 255), (175, 172, 168, 255), (125, 120, 118, 255))),
    ("ganymede", "ice", ((105, 108, 115, 255), (135, 138, 148, 255), (75, 78, 85, 255), (120, 123, 132, 255)), ((145, 150, 160, 255), (170, 175, 185, 255), (120, 125, 135, 255))),
    ("callisto", "ice", ((75, 72, 68, 255), (100, 96, 90, 255), (50, 48, 45, 255), (88, 85, 80, 255)), ((110, 106, 100, 255), (135, 130, 125, 255), (90, 86, 82, 255))),
    ("rhea", "ice", ((145, 148, 155, 255), (175, 178, 188, 255), (115, 118, 125, 255), (160, 163, 172, 255)), ((185, 190, 200, 255), (210, 215, 225, 255), (160, 165, 175, 255))),
    ("oberon", "ice", ((80, 78, 85, 255), (105, 102, 112, 255), (55, 53, 58, 255), (92, 90, 98, 255)), ((120, 118, 128, 255), (145, 142, 152, 255), (100, 98, 105, 255))),
    ("titania", "ice", ((95, 92, 100, 255), (125, 122, 132, 255), (65, 62, 70, 255), (110, 108, 118, 255)), ((140, 138, 148, 255), (165, 162, 172, 255), (115, 112, 120, 255))),
    ("deedee", "dust", ((55, 50, 58, 255), (80, 75, 88, 255), (35, 32, 40, 255), (65, 60, 72, 255)), ((70, 65, 78, 255), (95, 90, 105, 255), (50, 46, 55, 255))),
    # Альфа Центавра
    ("alpha_centauri_a_b", "dust", ((100, 130, 90, 255), (130, 165, 115, 255), (70, 95, 60, 255), (115, 145, 100, 255)), ((120, 155, 105, 255), (150, 185, 130, 255), (90, 120, 78, 255))),
    ("alpha_centauri_a_c", "dust", ((140, 85, 45, 255), (175, 115, 65, 255), (100, 55, 28, 255), (155, 100, 55, 255)), ((170, 110, 60, 255), (200, 140, 85, 255), (130, 80, 40, 255))),
    ("alpha_centauri_a_d", "dust", ((70, 85, 105, 255), (95, 115, 140, 255), (45, 55, 72, 255), (82, 100, 125, 255)), ((90, 110, 135, 255), (115, 135, 160, 255), (70, 85, 105, 255))),
    ("alpha_centauri_b_b", "dust", ((130, 95, 55, 255), (165, 125, 75, 255), (90, 65, 35, 255), (145, 110, 65, 255)), ((155, 115, 70, 255), (185, 145, 95, 255), (120, 85, 48, 255))),
    ("alpha_centauri_b_c", "dust", ((150, 70, 40, 255), (185, 95, 55, 255), (110, 45, 25, 255), (165, 82, 48, 255)), ((175, 90, 50, 255), (205, 120, 70, 255), (140, 65, 35, 255))),
    # Экзопланеты (условные палитры: океан / гипотетическая суша)
    ("kepler_22b", "dust", ((45, 95, 130, 255), (65, 125, 165, 255), (30, 70, 95, 255), (55, 110, 145, 255)), ((55, 120, 160, 255), (80, 150, 190, 255), (40, 95, 130, 255))),
    ("kepler_138b", "dust", ((50, 85, 115, 255), (70, 115, 150, 255), (35, 60, 85, 255), (60, 100, 130, 255)), ((60, 110, 145, 255), (85, 140, 175, 255), (45, 90, 120, 255))),
    ("kepler_138c", "dust", ((48, 88, 118, 255), (68, 118, 152, 255), (33, 62, 88, 255), (58, 102, 132, 255)), ((58, 112, 148, 255), (82, 142, 178, 255), (43, 92, 122, 255))),
    ("kepler_138d", "dust", ((46, 86, 116, 255), (66, 116, 150, 255), (32, 60, 86, 255), (56, 100, 130, 255)), ((56, 108, 144, 255), (80, 138, 172, 255), (42, 88, 118, 255))),
    ("k2_18b", "dust", ((40, 75, 110, 255), (58, 105, 145, 255), (28, 52, 78, 255), (48, 92, 128, 255)), ((50, 100, 140, 255), (72, 130, 170, 255), (38, 82, 118, 255))),
    ("k2_18c", "dust", ((42, 78, 112, 255), (60, 108, 148, 255), (30, 54, 80, 255), (50, 94, 130, 255)), ((52, 102, 142, 255), (74, 132, 172, 255), (40, 84, 120, 255))),
    ("gj_1214b", "dust", ((38, 65, 100, 255), (55, 92, 130, 255), (25, 45, 72, 255), (45, 78, 112, 255)), ((48, 88, 125, 255), (68, 118, 155, 255), (35, 70, 105, 255))),
    ("toi_1452b", "dust", ((44, 82, 118, 255), (62, 112, 152, 255), (30, 56, 84, 255), (52, 96, 132, 255)), ((54, 104, 144, 255), (76, 134, 174, 255), (42, 86, 122, 255))),
    ("k2v_b", "dust", ((88, 72, 95, 255), (118, 100, 128, 255), (58, 48, 68, 255), (102, 88, 112, 255)), ((108, 92, 118, 255), (135, 118, 145, 255), (85, 72, 95, 255))),
]


def main() -> None:
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8")

    script_dir = os.path.dirname(os.path.abspath(__file__))
    repo_root = os.path.abspath(os.path.join(script_dir, ".."))
    base_dir = os.path.join(repo_root, "src", "main", "resources", "assets", "galacticube", "textures", "block")
    os.makedirs(base_dir, exist_ok=True)

    print("Генерация текстур блоков (Galacticube), стиль как у Марса…\n")

    for prefix, surface_kind, stone_colors, surface_colors in BODIES:
        sb, sl, sd, sdet = stone_colors

        if prefix == "moon" and surface_kind is None:
            img = create_stone_texture(sb, sl, sd, sdet, f"{prefix}_moon_rock")
            path = os.path.join(base_dir, "moon_rock.png")
            img.save(path)
            print(f"   [OK] {path}")
            continue

        assert surface_kind in ("dust", "ice")
        surf_name = "dust" if surface_kind == "dust" else "ice"
        db, dl, dd = surface_colors[:3]

        stone_path = os.path.join(base_dir, f"{prefix}_stone.png")
        mars_stone_seed = 42 if prefix == "mars" else None
        mars_dust_seed = 43 if prefix == "mars" else None
        stone_img = create_stone_texture(
            sb, sl, sd, sdet, f"{prefix}_stone", fixed_seed=mars_stone_seed
        )
        stone_img.save(stone_path)
        print(f"   [OK] {stone_path}")

        surf_path = os.path.join(base_dir, f"{prefix}_{surf_name}.png")
        # Лёд: чуть меньше «пыли», визуально ровнее
        particles = 42 if surf_name == "ice" else 50
        surf_img = create_surface_texture(
            db,
            dl,
            dd,
            f"{prefix}_{surf_name}",
            particle_count=particles,
            fixed_seed=mars_dust_seed,
        )
        surf_img.save(surf_path)
        print(f"   [OK] {surf_path}")

    print("\n✓ Готово: все цели из таблицы BODIES записаны в textures/block.")


if __name__ == "__main__":
    main()

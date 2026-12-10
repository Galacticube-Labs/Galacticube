"""Generate Sol planet globe blocks (house-style stand + galactic-map cube)."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/galacticube"
DATA = ROOT / "src/main/resources/data/galacticube"

# id, gui tex (under textures/), recipe item, EN, RU
GLOBES = [
    ("mercury", "gui/planet_mercury", "galacticube:mercury_dust", "Mercury Globe", "Глобус Меркурия"),
    ("venus", "gui/planet_venus", "galacticube:venus_dust", "Venus Globe", "Глобус Венеры"),
    ("earth", "gui/planet_earth", "minecraft:grass_block", "Earth Globe", "Глобус Земли"),
    ("moon", "gui/planet_moon", "galacticube:lunar_dust", "Moon Globe", "Глобус Луны"),
    ("mars", "gui/planet_mars", "galacticube:mars_dust", "Mars Globe", "Глобус Марса"),
    ("jupiter", "gui/planet_jupiter", "minecraft:orange_dye", "Jupiter Globe", "Глобус Юпитера"),
    ("saturn", "gui/planet_saturn", "minecraft:yellow_dye", "Saturn Globe", "Глобус Сатурна"),
    ("uranus", "gui/planet_uranus", "minecraft:cyan_dye", "Uranus Globe", "Глобус Урана"),
    ("neptune", "gui/planet_neptune", "minecraft:blue_dye", "Neptune Globe", "Глобус Нептуна"),
    ("pluto", "gui/planet_pluto", "galacticube:pluto_stone", "Pluto Globe", "Глобус Плутона"),
    ("ceres", "gui/planet_ceres", "galacticube:ceres_dust", "Ceres Globe", "Глобус Цереры"),
    ("phobos", "gui/phobos", "galacticube:phobos_regolith", "Phobos Globe", "Глобус Фобоса"),
    ("deimos", "gui/deimos", "galacticube:deimos_dust", "Deimos Globe", "Глобус Деймоса"),
]


def model(tex: str) -> dict:
    return {
        "parent": "minecraft:block/block",
        "textures": {
            "particle": f"galacticube:{tex}",
            "planet": f"galacticube:{tex}",
            "stand": "galacticube:block/rocket_metal",
        },
        "elements": [
            {
                "from": [5, 0, 5],
                "to": [11, 1, 11],
                "faces": {
                    "north": {"uv": [5, 15, 11, 16], "texture": "#stand"},
                    "south": {"uv": [5, 15, 11, 16], "texture": "#stand"},
                    "west": {"uv": [5, 15, 11, 16], "texture": "#stand"},
                    "east": {"uv": [5, 15, 11, 16], "texture": "#stand"},
                    "up": {"uv": [5, 5, 11, 11], "texture": "#stand"},
                    "down": {"uv": [5, 5, 11, 11], "texture": "#stand"},
                },
            },
            {
                "from": [7, 1, 7],
                "to": [9, 6, 9],
                "faces": {
                    "north": {"uv": [7, 7, 9, 12], "texture": "#stand"},
                    "south": {"uv": [7, 7, 9, 12], "texture": "#stand"},
                    "west": {"uv": [7, 7, 9, 12], "texture": "#stand"},
                    "east": {"uv": [7, 7, 9, 12], "texture": "#stand"},
                    "up": {"uv": [7, 7, 9, 9], "texture": "#stand"},
                    "down": {"uv": [7, 7, 9, 9], "texture": "#stand"},
                },
            },
            {
                "from": [4, 6, 4],
                "to": [12, 14, 12],
                "faces": {
                    "north": {"uv": [0, 0, 16, 16], "texture": "#planet"},
                    "south": {"uv": [0, 0, 16, 16], "texture": "#planet"},
                    "west": {"uv": [0, 0, 16, 16], "texture": "#planet"},
                    "east": {"uv": [0, 0, 16, 16], "texture": "#planet"},
                    "up": {"uv": [0, 0, 16, 16], "texture": "#planet"},
                    "down": {"uv": [0, 0, 16, 16], "texture": "#planet"},
                },
            },
        ],
    }


def main() -> None:
    missing = []
    for gid, tex, _ing, _en, _ru in GLOBES:
        if not (ASSETS / "textures" / f"{tex}.png").exists():
            missing.append(tex)
    if missing:
        raise SystemExit(f"Missing textures: {missing}")

    for d in (
        ASSETS / "models/block",
        ASSETS / "models/item",
        ASSETS / "blockstates",
        DATA / "loot_tables/blocks",
        DATA / "recipes",
    ):
        d.mkdir(parents=True, exist_ok=True)

    en_lines = []
    ru_lines = []
    names = []
    for gid, tex, ing, en, ru in GLOBES:
        name = f"globe_{gid}"
        names.append(name)
        (ASSETS / "models/block" / f"{name}.json").write_text(
            json.dumps(model(tex), indent=2) + "\n", encoding="utf-8"
        )
        (ASSETS / "models/item" / f"{name}.json").write_text(
            json.dumps({"parent": f"galacticube:block/{name}"}, indent=2) + "\n",
            encoding="utf-8",
        )
        (ASSETS / "blockstates" / f"{name}.json").write_text(
            json.dumps({"variants": {"": {"model": f"galacticube:block/{name}"}}}, indent=2)
            + "\n",
            encoding="utf-8",
        )
        (DATA / "loot_tables/blocks" / f"{name}.json").write_text(
            json.dumps(
                {
                    "type": "minecraft:block",
                    "pools": [
                        {
                            "rolls": 1,
                            "entries": [{"type": "minecraft:item", "name": f"galacticube:{name}"}],
                            "conditions": [{"condition": "minecraft:survives_explosion"}],
                        }
                    ],
                },
                indent=2,
            )
            + "\n",
            encoding="utf-8",
        )
        (DATA / "recipes" / f"{name}.json").write_text(
            json.dumps(
                {
                    "type": "minecraft:crafting_shapeless",
                    "category": "misc",
                    "ingredients": [
                        {"item": "galacticube:rocket_metal"},
                        {"item": ing},
                    ],
                    "result": {"item": f"galacticube:{name}", "count": 1},
                },
                indent=2,
            )
            + "\n",
            encoding="utf-8",
        )
        en_lines.append(f'  "block.galacticube.{name}": "{en}",')
        ru_lines.append(f'  "block.galacticube.{name}": "{ru}",')

    print("Generated", len(names), "globes:", ", ".join(names))
    print("---EN---")
    print("\n".join(en_lines))
    print("---RU---")
    print("\n".join(ru_lines))


if __name__ == "__main__":
    main()

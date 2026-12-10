"""Fix globe block textures + install CC0 SFX (OpenGameArt) into the mod."""
from __future__ import annotations

import json
import shutil
import subprocess
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/galacticube"
GUI = ASSETS / "textures/gui"
BLOCK_GLOBE = ASSETS / "textures/block/globe"
SFX_DL = ROOT / "scripts/_sfx_dl"
MARS_OUT = ASSETS / "sounds/block/mars_dust"
CREDITS = ROOT / "scripts/_sfx_dl/CREDITS_CC0.txt"

GLOBES = [
    ("mercury", "planet_mercury.png"),
    ("venus", "planet_venus.png"),
    ("earth", "planet_earth.png"),
    ("moon", "planet_moon.png"),
    ("mars", "planet_mars.png"),
    ("jupiter", "planet_jupiter.png"),
    ("saturn", "planet_saturn.png"),
    ("uranus", "planet_uranus.png"),
    ("neptune", "planet_neptune.png"),
    ("pluto", "planet_pluto.png"),
    ("ceres", "planet_ceres.png"),
    ("phobos", "phobos.png"),
    ("deimos", "deimos.png"),
]

DISPLAY = {
    "gui": {"rotation": [30, 225, 0], "translation": [0, 1.5, 0], "scale": [0.85, 0.85, 0.85]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.4, 0.4, 0.4]},
    "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.6, 0.6, 0.6]},
    "thirdperson_righthand": {
        "rotation": [75, 45, 0],
        "translation": [0, 2.5, 0],
        "scale": [0.4, 0.4, 0.4],
    },
    "firstperson_righthand": {
        "rotation": [0, 135, 0],
        "translation": [0, 2, 0],
        "scale": [0.5, 0.5, 0.5],
    },
}


def opaque_copy(src: Path, dst: Path) -> None:
    im = Image.open(src).convert("RGBA")
    bg = Image.new("RGBA", im.size, (32, 28, 40, 255))
    bg.paste(im, mask=im.split()[3])
    bg.convert("RGB").save(dst)


def write_model(name: str, tex_name: str) -> None:
    model = {
        "ambientocclusion": True,
        "textures": {
            "particle": f"galacticube:block/globe/{tex_name}",
            "planet": f"galacticube:block/globe/{tex_name}",
            "stand": "galacticube:block/rocket_metal",
        },
        "elements": [
            {
                "from": [5, 0, 5],
                "to": [11, 1, 11],
                "faces": {
                    side: {"uv": [0, 0, 16, 16], "texture": "#stand"}
                    for side in ("north", "south", "west", "east", "up", "down")
                },
            },
            {
                "from": [7, 1, 7],
                "to": [9, 6, 9],
                "faces": {
                    side: {"uv": [0, 0, 16, 16], "texture": "#stand"}
                    for side in ("north", "south", "west", "east", "up", "down")
                },
            },
            {
                "from": [4, 6, 4],
                "to": [12, 14, 12],
                "faces": {
                    side: {"uv": [0, 0, 16, 16], "texture": "#planet"}
                    for side in ("north", "south", "west", "east", "up", "down")
                },
            },
        ],
        "display": DISPLAY,
    }
    path = ASSETS / "models/block" / f"globe_{name}.json"
    path.write_text(json.dumps(model, indent=2) + "\n", encoding="utf-8")
    (ASSETS / "models/item" / f"globe_{name}.json").write_text(
        json.dumps({"parent": f"galacticube:block/globe_{name}"}, indent=2) + "\n",
        encoding="utf-8",
    )


def ffmpeg_variant(src: Path, dst: Path, pitch: float, tempo: float = 1.0, vol: float = 1.0) -> None:
	dst.parent.mkdir(parents=True, exist_ok=True)
	tmp = ROOT / "scripts/_sfx_out" / dst.name
	tmp.parent.mkdir(parents=True, exist_ok=True)
	parts = [f"asetrate=44100*{pitch}", "aresample=44100"]
	t = max(0.5, min(2.0, tempo))
	if abs(t - 1.0) > 0.01:
		parts.append(f"atempo={t}")
	parts.append(f"volume={vol}")
	filt = ",".join(parts)
	r = subprocess.run(
		["ffmpeg", "-y", "-i", str(src), "-af", filt, "-c:a", "libvorbis", "-q:a", "5", str(tmp)],
		capture_output=True,
		text=True,
	)
	if r.returncode != 0:
		raise RuntimeError(f"ffmpeg failed for {dst.name}: {r.stderr[-500:]}")
	try:
		shutil.copy2(tmp, dst)
	except PermissionError:
		# Game may lock the file — leave staged copy for jar build resources if already present
		alt = dst.with_suffix(".ogg.new")
		shutil.copy2(tmp, alt)
		print("LOCKED, wrote", alt)


def install_sfx() -> None:
    MARS_OUT.mkdir(parents=True, exist_ok=True)
    rock = SFX_DL / "rock_break.ogg"
    shovel = SFX_DL / "shovel.ogg"
    boulder = SFX_DL / "boulder_drop.ogg"
    move = SFX_DL / "move_boulder.ogg"
    stone = SFX_DL / "stonecutter.ogg"
    for p in (rock, shovel, boulder, move, stone):
        if not p.exists() or p.read_bytes()[:4] != b"OggS":
            raise SystemExit(f"Missing/invalid CC0 source: {p}")

    # Mars dust — real dirt/rock recordings, pitched for dry oxidised fines
    ffmpeg_variant(shovel, MARS_OUT / "break1.ogg", 1.15, 1.05, 1.1)
    ffmpeg_variant(rock, MARS_OUT / "break2.ogg", 0.92, 1.0, 1.0)
    ffmpeg_variant(boulder, MARS_OUT / "break3.ogg", 1.25, 1.1, 0.95)
    ffmpeg_variant(shovel, MARS_OUT / "step1.ogg", 1.35, 1.2, 0.7)
    ffmpeg_variant(move, MARS_OUT / "step2.ogg", 1.45, 1.25, 0.65)
    ffmpeg_variant(shovel, MARS_OUT / "step3.ogg", 1.2, 1.15, 0.7)
    ffmpeg_variant(rock, MARS_OUT / "step4.ogg", 1.55, 1.3, 0.55)
    ffmpeg_variant(boulder, MARS_OUT / "place1.ogg", 1.05, 1.0, 1.0)
    ffmpeg_variant(shovel, MARS_OUT / "place2.ogg", 0.95, 0.95, 1.05)
    ffmpeg_variant(move, MARS_OUT / "hit1.ogg", 1.6, 1.35, 0.8)
    ffmpeg_variant(rock, MARS_OUT / "hit2.ogg", 1.4, 1.3, 0.75)
    ffmpeg_variant(stone, MARS_OUT / "hit3.ogg", 1.5, 1.4, 0.7)
    ffmpeg_variant(boulder, MARS_OUT / "fall1.ogg", 0.85, 0.9, 1.1)
    ffmpeg_variant(shovel, MARS_OUT / "fall2.ogg", 0.8, 0.85, 1.0)

    sounds = ASSETS / "sounds"
    # Rover / rocket / radio — swap stubs for real CC0 material/mech sounds
    ffmpeg_variant(stone, sounds / "rover_engine.ogg", 0.55, 0.85, 0.85)
    ffmpeg_variant(move, sounds / "rover_drive.ogg", 1.1, 1.0, 0.75)
    ffmpeg_variant(boulder, sounds / "rover_place.ogg", 1.0, 1.0, 1.0)
    ffmpeg_variant(move, sounds / "rover_mount.ogg", 1.2, 1.1, 0.9)
    ffmpeg_variant(stone, sounds / "rocket_idle.ogg", 0.4, 0.7, 0.7)
    ffmpeg_variant(boulder, sounds / "rocket_launch.ogg", 0.65, 0.8, 1.15)
    ffmpeg_variant(stone, sounds / "radio_static.ogg", 1.8, 1.5, 0.55)

    CREDITS.write_text(
        "\n".join(
            [
                "CC0 sound sources used in Galacticube (processed/pitched):",
                "- rock_break.ogg — themightyglider / OpenGameArt (CC0), from SoundCollectah freesound",
                "- shovel.ogg — themightyglider / OpenGameArt (CC0), from RavenWolfProds freesound",
                "- boulder_drop.ogg, move_boulder.ogg — themightyglider / OpenGameArt (CC0)",
                "- stonecutter.ogg — themightyglider / OpenGameArt (CC0), from spookymodem freesound",
                "",
                "Original URLs:",
                "https://opengameart.org/content/breaking-rock",
                "https://opengameart.org/content/shovel-sound",
                "https://opengameart.org/content/moving-boulder",
                "https://opengameart.org/content/stonecutter-sfx",
            ]
        )
        + "\n",
        encoding="utf-8",
    )
    print("Installed CC0 SFX + credits")


def main() -> None:
    BLOCK_GLOBE.mkdir(parents=True, exist_ok=True)
    for name, gui_file in GLOBES:
        src = GUI / gui_file
        if not src.exists():
            raise SystemExit(f"Missing {src}")
        opaque_copy(src, BLOCK_GLOBE / f"{name}.png")
        write_model(name, name)
        print("globe", name)
    install_sfx()
    print("Done.")


if __name__ == "__main__":
    main()

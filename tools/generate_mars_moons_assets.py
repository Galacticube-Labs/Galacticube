#!/usr/bin/env python3
"""Phobos & Deimos block + GUI textures (Galacticube pixel pipelines)."""
from __future__ import annotations
import json, os, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import generate_planet_block_textures_v2 as pbt  # noqa: E402
import generate_planet_gui_textures as pgui  # noqa: E402

BLOCK = ROOT / "src/main/resources/assets/galacticube/textures/block"
GUI = ROOT / "src/main/resources/assets/galacticube/textures/gui"
BS = ROOT / "src/main/resources/assets/galacticube/blockstates"
MB = ROOT / "src/main/resources/assets/galacticube/models/block"
MI = ROOT / "src/main/resources/assets/galacticube/models/item"
LOOT = ROOT / "src/main/resources/data/galacticube/loot_tables/blocks"

pbt.OUT_DIR = str(BLOCK)


def cube_assets(name: str) -> None:
	for d in (BS, MB, MI, LOOT):
		d.mkdir(parents=True, exist_ok=True)
	(BS / f"{name}.json").write_text(
		json.dumps({"variants": {"": {"model": f"galacticube:block/{name}"}}}, indent=2) + "\n", encoding="utf-8")
	(MB / f"{name}.json").write_text(
		json.dumps({"parent": "minecraft:block/cube_all", "textures": {"all": f"galacticube:block/{name}"}}, indent=2) + "\n", encoding="utf-8")
	(MI / f"{name}.json").write_text(
		json.dumps({"parent": f"galacticube:block/{name}"}, indent=2) + "\n", encoding="utf-8")
	(LOOT / f"{name}.json").write_text(json.dumps({
		"type": "minecraft:block",
		"pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"galacticube:{name}"}],
			"conditions": [{"condition": "minecraft:survives_explosion"}]}]
	}, indent=2) + "\n", encoding="utf-8")


def main() -> None:
	# Phobos — warmer gray-brown rocky potato moon
	pbt.generate_rock("phobos_stone", (120, 105, 95), (90, 78, 70), (70, 60, 55), seed=501, cracks=True)
	pbt.generate_rock("phobos_regolith", (140, 125, 110), (110, 95, 85), (95, 85, 75), seed=502, cracks=False)
	pbt.generate_rock("phobos_crater_rock", (100, 88, 80), (75, 65, 58), (55, 48, 42), seed=503, cracks=True)
	# Deimos — darker, smoother gray
	pbt.generate_rock("deimos_stone", (85, 82, 88), (65, 62, 70), (50, 48, 55), seed=601, cracks=True)
	pbt.generate_rock("deimos_regolith", (95, 90, 95), (70, 66, 72), (60, 56, 62), seed=602, cracks=False)
	pbt.generate_rock("deimos_dust", (105, 100, 105), (80, 76, 82), (70, 66, 72), seed=603, cracks=False)

	for name in ("phobos_stone", "phobos_regolith", "phobos_crater_rock",
				 "deimos_stone", "deimos_regolith", "deimos_dust"):
		cube_assets(name)

	# GUI icons (reuse rocky squares; keep potato discs if generate_mars_moons_textures exists)
	pgui.save("phobos.png", pgui.make_pixel_planet(
		base=(130, 115, 100), accent=(90, 80, 70), kind="rocky", seed=120))
	pgui.save("deimos.png", pgui.make_pixel_planet(
		base=(95, 90, 95), accent=(70, 66, 72), kind="rocky", seed=121))
	print("Mars moons assets done.")


if __name__ == "__main__":
	main()

#!/usr/bin/env python3
"""
Saturn Moons Update textures — reuse the SAME pipelines as the rest of the mod:
  - scripts/generate_planet_block_textures_v2.py  (rock / ice)
  - scripts/generate_enceladus_ice_crystals.py    (ore speckles on stone)
  - tools/generate_mercury_update_assets.py       (crystal shard / lump items)
  - scripts/generate_planet_gui_textures.py       (16x16 moon disc)
"""
from __future__ import annotations
import json, os, random, sys
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
sys.path.insert(0, str(ROOT / "tools"))

import generate_planet_block_textures_v2 as pbt  # noqa: E402
import generate_planet_gui_textures as pgui  # noqa: E402

BLOCK = ROOT / "src/main/resources/assets/galacticube/textures/block"
ITEM = ROOT / "src/main/resources/assets/galacticube/textures/item"
ENTITY = ROOT / "src/main/resources/assets/galacticube/textures/entity"
GUI = ROOT / "src/main/resources/assets/galacticube/textures/gui"
BS = ROOT / "src/main/resources/assets/galacticube/blockstates"
MB = ROOT / "src/main/resources/assets/galacticube/models/block"
MI = ROOT / "src/main/resources/assets/galacticube/models/item"

# Force v2 writers into our block folder
pbt.OUT_DIR = str(BLOCK)


def clamp(v: int) -> int:
	return max(0, min(255, int(v)))


def save(path: Path, img: Image.Image) -> None:
	path.parent.mkdir(parents=True, exist_ok=True)
	tmp = path.with_name(path.name + ".tmp.png")
	img.save(str(tmp), format="PNG")
	os.replace(str(tmp), str(path))
	print("Wrote", path.relative_to(ROOT))


def cube_assets(name: str) -> None:
	(BS / f"{name}.json").write_text(json.dumps({"variants": {"": {"model": f"galacticube:block/{name}"}}}, indent=2) + "\n", encoding="utf-8")
	(MB / f"{name}.json").write_text(json.dumps({"parent": "minecraft:block/cube_all", "textures": {"all": f"galacticube:block/{name}"}}, indent=2) + "\n", encoding="utf-8")
	(MI / f"{name}.json").write_text(json.dumps({"parent": f"galacticube:block/{name}"}, indent=2) + "\n", encoding="utf-8")


def item_model(name: str) -> None:
	(MI / f"{name}.json").write_text(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": f"galacticube:item/{name}"}}, indent=2) + "\n", encoding="utf-8")


def load16(path: Path) -> Image.Image:
	img = Image.open(path).convert("RGBA")
	if img.size != (16, 16):
		img = img.resize((16, 16), Image.NEAREST)
	return img


def ore_on_stone(stone_png: Path, seed: int, colors: list[tuple[int, int, int, int]], clusters: int = 10) -> Image.Image:
	"""Same idea as generate_enceladus_ice_crystals.enceladus_ice_crystal_ore."""
	img = load16(stone_png)
	rnd = random.Random(seed)
	d = ImageDraw.Draw(img)
	c1, c2, c3 = colors
	for _ in range(clusters):
		x = rnd.randint(1, 14)
		y = rnd.randint(1, 14)
		d.point((x, y), fill=c2)
		if rnd.random() < 0.9:
			d.point((x + 1, y), fill=c1)
		if rnd.random() < 0.9:
			d.point((x - 1, y), fill=c1)
		if rnd.random() < 0.9:
			d.point((x, y + 1), fill=c1)
		if rnd.random() < 0.9:
			d.point((x, y - 1), fill=c1)
		if rnd.random() < 0.5:
			d.point((x + 1, y + 1), fill=c3)
	return img


def crystal_shard(seed, outline, fill1, fill2, sparkle) -> Image.Image:
	"""Identical layout to enceladus_ice_crystal / turquoise / solar_crystal."""
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	d = ImageDraw.Draw(img)
	rnd = random.Random(seed)
	poly = [(8, 1), (12, 5), (10, 14), (6, 15), (4, 7)]
	d.polygon(poly, fill=fill1)
	d.line(poly + [poly[0]], fill=outline, width=1)
	d.polygon([(8, 3), (10, 6), (9, 12), (6, 11), (6, 7)], fill=fill2)
	for _ in range(12):
		x, y = rnd.randint(0, 15), rnd.randint(0, 15)
		if img.getpixel((x, y))[3] == 0 and rnd.random() < 0.25:
			img.putpixel((x, y), sparkle)
	return img


def dust_like(seed: int, base, secondary) -> Image.Image:
	"""Sand-like surface (same noise amplitude as planet dust)."""
	rnd = random.Random(seed)
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
	px = img.load()
	for y in range(16):
		for x in range(16):
			t = ((x * 5 + y * 3) % 8) / 8.0
			n = rnd.randint(-14, 14)
			r = clamp(base[0] * (1 - t) + secondary[0] * t + n)
			g = clamp(base[1] * (1 - t) + secondary[1] * t + n)
			b = clamp(base[2] * (1 - t) + secondary[2] * t + n)
			px[x, y] = (r, g, b, 255)
	return img


def translucent_overlay(base_img: Image.Image, alpha: int = 150) -> Image.Image:
	img = base_img.copy()
	px = img.load()
	for y in range(16):
		for x in range(16):
			r, g, b, _ = px[x, y]
			px[x, y] = (r, g, b, alpha)
	return img


def recolor_entity(src: Path, dst: Path, mul=(0.75, 0.95, 1.15), add=(20, 40, 60)) -> None:
	"""Recolor an existing entity PNG (keeps UV layout / style)."""
	if not src.exists():
		print("SKIP entity — missing", src)
		return
	img = Image.open(src).convert("RGBA")
	px = img.load()
	w, h = img.size
	for y in range(h):
		for x in range(w):
			r, g, b, a = px[x, y]
			if a == 0:
				continue
			nr = clamp(r * mul[0] + add[0])
			ng = clamp(g * mul[1] + add[1])
			nb = clamp(b * mul[2] + add[2])
			px[x, y] = (nr, ng, nb, a)
	save(dst, img)


def main() -> None:
	# ── Enceladus ice family (v2 ice/rock) ──
	pbt.generate_ice("enceladus_ice", base=(190, 225, 245), secondary=(230, 245, 255), seed=801)
	pbt.generate_ice("enceladus_packed_ice", base=(150, 195, 230), secondary=(195, 225, 245), seed=802)
	pbt.generate_ice("enceladus_frost", base=(220, 235, 250), secondary=(245, 250, 255), seed=803)
	# Fissure: dark icy rock with bright cracks (rock pipeline)
	pbt.generate_rock("enceladus_fissure", base=(70, 95, 120), secondary=(40, 55, 75), vein=(180, 220, 245), seed=804, cracks=True)
	# Organic ice — teal tint of same ice generator
	pbt.generate_ice("organic_ice", base=(120, 180, 165), secondary=(170, 220, 200), seed=805)

	# Plume: translucent packed-ice look
	save(BLOCK / "enceladus_plume.png", translucent_overlay(load16(BLOCK / "enceladus_packed_ice.png"), 145))

	# Plume salt ore on real enceladus_stone
	save(BLOCK / "plume_salt_ore.png", ore_on_stone(
		BLOCK / "enceladus_stone.png", 820,
		[(230, 230, 220, 255), (255, 255, 245, 255), (200, 200, 190, 255)], clusters=11))

	for n in ["enceladus_ice", "enceladus_packed_ice", "enceladus_frost", "enceladus_fissure",
			  "enceladus_plume", "plume_salt_ore", "organic_ice"]:
		cube_assets(n)

	save(ITEM / "plume_salt.png", crystal_shard(
		901, (160, 160, 150, 255), (230, 230, 220, 255), (255, 255, 245, 255), (255, 255, 255, 180)))
	save(ITEM / "organic_ice_shard.png", crystal_shard(
		902, (30, 90, 70, 255), (70, 160, 130, 255), (130, 210, 180, 255), (190, 255, 230, 180)))
	item_model("plume_salt")
	item_model("organic_ice_shard")

	# ── Titan methane / tholins ──
	# Tholins: orange dusty like titan_dust family
	save(BLOCK / "titan_tholins.png", dust_like(910, (170, 95, 45), (130, 65, 30)))
	pbt.generate_ice("methane_ice", base=(45, 95, 75), secondary=(70, 120, 95), seed=911)
	# Lake: translucent methane_ice
	save(BLOCK / "methane_lake.png", translucent_overlay(load16(BLOCK / "methane_ice.png"), 165))
	for n in ["methane_lake", "methane_ice", "titan_tholins"]:
		cube_assets(n)

	save(ITEM / "hydrocarbon_sludge.png", crystal_shard(
		920, (30, 50, 25, 255), (55, 80, 40, 255), (90, 110, 55, 255), (120, 140, 80, 160)))
	save(ITEM / "tholins.png", crystal_shard(
		921, (120, 50, 15, 255), (190, 100, 45, 255), (230, 140, 70, 255), (255, 180, 100, 160)))
	item_model("hydrocarbon_sludge")
	item_model("tholins")

	# ── Iapetus dual hemispheres ──
	pbt.generate_ice("iapetus_bright_ice", base=(200, 215, 230), secondary=(235, 245, 250), seed=930)
	save(BLOCK / "iapetus_dark_regolith.png", dust_like(931, (38, 34, 32), (58, 50, 45)))
	pbt.generate_rock("iapetus_stone", base=(95, 90, 88), secondary=(70, 65, 62), vein=(140, 135, 130), seed=932, cracks=True)
	pbt.generate_rock("iapetus_ridge_rock", base=(115, 105, 95), secondary=(80, 72, 65), vein=(160, 150, 135), seed=933, cracks=True)
	save(BLOCK / "cassini_regolith_ore.png", ore_on_stone(
		BLOCK / "iapetus_dark_regolith.png", 940,
		[(150, 130, 70, 255), (190, 165, 90, 255), (110, 95, 50, 255)], clusters=10))
	for n in ["iapetus_bright_ice", "iapetus_dark_regolith", "iapetus_stone", "iapetus_ridge_rock", "cassini_regolith_ore"]:
		cube_assets(n)

	save(ITEM / "cassini_regolith.png", crystal_shard(
		950, (90, 70, 35, 255), (140, 115, 60, 255), (190, 160, 95, 255), (220, 200, 140, 160)))
	item_model("cassini_regolith")

	# Entity: recolor existing ice_parasite (same dungeon style) → plume_crawler
	parasite = ENTITY / "ice_parasite.png"
	if not parasite.exists():
		parasite = ENTITY / "dungeon" / "guard" / "ice_parasite.png"
	recolor_entity(parasite, ENTITY / "plume_crawler.png", mul=(0.85, 1.05, 1.2), add=(15, 35, 55))

	# GUI moon: 16x16 opaque square (same as other moons), dual-tone
	img = pgui.make_pixel_planet(base=(210, 220, 235), accent=(45, 40, 38), kind="rocky", seed=960)
	px = img.load()
	for y in range(16):
		for x in range(8):
			r, g, b, a = px[x, y]
			px[x, y] = (clamp(r * 0.28), clamp(g * 0.28), clamp(b * 0.28), 255)
	save(GUI / "moon_iapetus.png", img)
	print("Saturn moons textures matched to existing mod pipelines.")


if __name__ == "__main__":
	main()

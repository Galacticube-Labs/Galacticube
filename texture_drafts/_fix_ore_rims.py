"""Clear ore features (vein + dark pocket) from the 1px rim of ore PNGs."""
from __future__ import annotations

import statistics
import shutil
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/galacticube/textures/block"


def chroma(rgb: tuple[int, int, int]) -> int:
	return max(rgb) - min(rgb)


def lum(rgb: tuple[int, int, int]) -> float:
	return sum(rgb) / 3


def is_rim(x: int, y: int) -> bool:
	return x in (0, 15) or y in (0, 15)


def inward(x: int, y: int) -> tuple[int, int]:
	if y == 15:
		return x, 14
	if y == 0:
		return x, 1
	if x == 15:
		return 14, y
	if x == 0:
		return 1, y
	return x, y


def is_ore_pixel(rgb: tuple[int, int, int], med: tuple[int, int, int], med_l: float) -> bool:
	r, g, b = rgb
	if chroma(rgb) < 35:
		return False
	dist = sum(abs(rgb[i] - med[i]) for i in range(3))
	if dist < 55:
		return False
	warm_stone = med[0] > med[2] + 20  # mars / venus
	if warm_stone:
		greenish = g > r + 8 and g > b + 8
		blueish = b > r + 8 and b > g - 5
		metallic_light = lum(rgb) > med_l + 35 and chroma(rgb) > 45
		return greenish or blueish or metallic_light
	return True


def fix_ore(path: Path) -> int:
	im = Image.open(path).convert("RGBA")
	px = im.load()
	stones = [px[x, y][:3] for y in range(16) for x in range(16) if chroma(px[x, y][:3]) < 32]
	if len(stones) < 8:
		stones = [px[x, y][:3] for y in range(16) for x in range(16)]
	med = tuple(int(statistics.median([c[i] for c in stones])) for i in range(3))
	med_l = lum(med)

	ore = [[is_ore_pixel(px[x, y][:3], med, med_l) for x in range(16)] for y in range(16)]
	pocket = [[False] * 16 for _ in range(16)]
	for y in range(16):
		for x in range(16):
			if ore[y][x]:
				continue
			rgb = px[x, y][:3]
			if lum(rgb) > med_l - 28:
				continue
			if chroma(rgb) > 40:
				continue
			near = any(
				ore[ny][nx]
				for dy in (-1, 0, 1)
				for dx in (-1, 0, 1)
				for nx, ny in [(x + dx, y + dy)]
				if 0 <= nx < 16 and 0 <= ny < 16
			)
			if near:
				pocket[y][x] = True

	n = 0
	for y in range(16):
		for x in range(16):
			if not is_rim(x, y):
				continue
			if not (ore[y][x] or pocket[y][x]):
				continue
			ix, iy = inward(x, y)
			for _ in range(4):
				if not (ore[iy][ix] or pocket[iy][ix]):
					break
				ix, iy = inward(ix, iy)
			r, g, b = px[ix, iy][:3]
			if ore[iy][ix] or pocket[iy][ix]:
				r, g, b = med
			px[x, y] = (r, g, b, 255)
			n += 1
	if n:
		im.save(path)
	return n


def main() -> None:
	dirs = [
		ASSETS,
		ROOT / "texture_drafts/all_planets",
		ROOT / "texture_drafts/moon",
		ROOT / "texture_drafts/mercury",
		ROOT / "texture_drafts/mars",
		ROOT / "texture_drafts/venus",
	]
	files = total = 0
	for d in dirs:
		if not d.exists():
			continue
		for p in sorted(d.glob("*_ore*.png")):
			n = fix_ore(p)
			if n:
				files += 1
				total += n
	print(f"cleaned files={files} px={total}")

	src = ROOT / "texture_drafts/all_planets"
	copied = 0
	for p in src.glob("*_ore*.png"):
		shutil.copy2(p, ASSETS / p.name)
		copied += 1
	print(f"synced all_planets ores {copied}")

	# verify lunar uranium
	im = Image.open(ASSETS / "lunar_uranium_ore.png").convert("RGBA")
	px = im.load()
	stones = [px[x, y][:3] for y in range(16) for x in range(16) if chroma(px[x, y][:3]) < 28]
	med = tuple(int(statistics.median([c[i] for c in stones])) for i in range(3))
	med_l = lum(med)
	print("lunar_uranium (O=ore k=pocket):")
	for y in range(16):
		row = []
		for x in range(16):
			rgb = px[x, y][:3]
			if is_ore_pixel(rgb, med, med_l):
				row.append("O")
			elif lum(rgb) < med_l - 28 and chroma(rgb) < 40 and any(
				is_ore_pixel(px[x + dx, y + dy][:3], med, med_l)
				for dy in (-1, 0, 1)
				for dx in (-1, 0, 1)
				if 0 <= x + dx < 16 and 0 <= y + dy < 16
			):
				row.append("k")
			else:
				row.append(".")
		mark = " <" if y in (0, 15) else ""
		print(f"{y:2d} {''.join(row)}{mark}")


if __name__ == "__main__":
	main()

#!/usr/bin/env python3
"""Replace flat placeholder item textures with readable 16×16 Minecraft-style icons."""
from __future__ import annotations

import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/galacticube/textures/item"


def clamp(v: int) -> int:
	return max(0, min(255, v))


def put(im: Image.Image, x: int, y: int, rgb: tuple[int, int, int], a: int = 255) -> None:
	if 0 <= x < 16 and 0 <= y < 16:
		im.putpixel((x, y), (clamp(rgb[0]), clamp(rgb[1]), clamp(rgb[2]), a))


def save(im: Image.Image, name: str) -> None:
	path = OUT / name
	im.save(path)
	cols = {(im.getpixel((x, y))[:3]) for y in range(16) for x in range(16) if im.getpixel((x, y))[3] > 0}
	print(f"wrote {name} unique={len(cols)}")


def survey_log(frame: tuple[int, int, int], paper: tuple[int, int, int], ink: tuple[int, int, int], seed: int) -> Image.Image:
	"""Full opaque tablet with scan bars — style of ariel_survey_log."""
	rng = random.Random(seed)
	im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	for y in range(16):
		for x in range(16):
			n = rng.randint(-10, 10)
			c = (clamp(frame[0] + n), clamp(frame[1] + n), clamp(frame[2] + n))
			put(im, x, y, c)
	# paper window
	for y in range(2, 14):
		for x in range(4, 12):
			n = rng.randint(-6, 6)
			put(im, x, y, (clamp(paper[0] + n), clamp(paper[1] + n), clamp(paper[2] + n)))
	# accent scanlines
	for y in (4, 6, 8, 10):
		for x in range(5, 11):
			n = rng.randint(-8, 8)
			put(im, x, y, (clamp(ink[0] + n), clamp(ink[1] + n), clamp(ink[2] + n)))
	# left binding strip
	for y in range(2, 14):
		put(im, 3, y, ink)
		put(im, 2, y, (clamp(ink[0] - 30), clamp(ink[1] - 30), clamp(ink[2] - 30)))
	return im


def crystal_shard(colors: list[tuple[int, int, int]], seed: int, jagged: bool = True) -> Image.Image:
	rng = random.Random(seed)
	im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	# asymmetric spear silhouette
	shape = {
		1: [7, 8],
		2: [6, 7, 8, 9],
		3: [5, 6, 7, 8, 9, 10],
		4: [5, 6, 7, 8, 9, 10],
		5: [4, 5, 6, 7, 8, 9, 10, 11],
		6: [4, 5, 6, 7, 8, 9, 10, 11],
		7: [5, 6, 7, 8, 9, 10],
		8: [5, 6, 7, 8, 9, 10],
		9: [6, 7, 8, 9],
		10: [6, 7, 8],
		11: [7, 8],
		12: [7],
	}
	if jagged:
		shape[8].append(12)
		shape[9].extend([11, 12])
		shape[10].extend([10, 11])
	for y, xs in shape.items():
		lo, hi = min(xs), max(xs)
		for x in xs:
			edge = min(x - lo, hi - x)
			if edge <= 0:
				idx = min(2, len(colors) - 1)
			elif edge == 1:
				idx = min(1, len(colors) - 1)
			else:
				idx = 0 if y < 6 else min(1, len(colors) - 1)
			c = colors[idx]
			n = rng.randint(-10, 10)
			put(im, x, y, (c[0] + n, c[1] + n, c[2] + n))
	# tip highlight
	put(im, 7, 1, colors[0])
	put(im, 8, 1, colors[0])
	return im


def rock_chunk(colors: list[tuple[int, int, int]], seed: int, glow: tuple[int, int, int] | None = None) -> Image.Image:
	rng = random.Random(seed)
	im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	# irregular blob mask
	mask = set()
	cx, cy = 8, 9
	for y in range(3, 15):
		for x in range(2, 14):
			dx, dy = x - cx, y - cy
			r = 4.2 + 0.8 * ((x * 3 + y * 7 + seed) % 5) / 5.0
			if dx * dx + dy * dy * 1.15 <= r * r:
				mask.add((x, y))
	# carve a few bites
	for _ in range(5):
		bx, by = rng.randint(3, 12), rng.randint(4, 13)
		for x in range(bx - 1, bx + 2):
			for y in range(by - 1, by + 2):
				if abs(x - bx) + abs(y - by) <= 1:
					mask.discard((x, y))
	for x, y in mask:
		# edge darker
		edge = any((x + dx, y + dy) not in mask for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)))
		base = colors[-1] if edge else colors[rng.randrange(len(colors) - 1)]
		n = rng.randint(-12, 12)
		put(im, x, y, (base[0] + n, base[1] + n, base[2] + n))
	if glow:
		for _ in range(7):
			x, y = rng.choice(list(mask))
			put(im, x, y, glow)
	return im


def glass_pane(colors: list[tuple[int, int, int]], seed: int) -> Image.Image:
	rng = random.Random(seed)
	im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	# tilted parallelogram shard
	for y in range(2, 14):
		shift = (y - 2) // 3
		for x in range(4 + shift, 12 + shift):
			if x > 14:
				continue
			edge = x in (4 + shift, 11 + shift) or y in (2, 13)
			c = colors[-1] if edge else colors[rng.randrange(max(1, len(colors) - 1))]
			n = rng.randint(-8, 8)
			put(im, x, y, (c[0] + n, c[1] + n, c[2] + n))
	# specular streak
	for y in range(4, 11):
		put(im, 6 + (y - 4) // 3, y, colors[0])
	return im


def powder_pile(colors: list[tuple[int, int, int]], seed: int) -> Image.Image:
	rng = random.Random(seed)
	im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	for y in range(6, 15):
		w = 3 + (y - 6) // 2
		for x in range(8 - w, 8 + w + 1):
			c = colors[rng.randrange(len(colors))]
			n = rng.randint(-10, 10)
			put(im, x, y, (c[0] + n, c[1] + n, c[2] + n))
	for _ in range(5):
		put(im, rng.randint(4, 11), rng.randint(5, 10), colors[0])
	return im


def main() -> None:
	OUT.mkdir(parents=True, exist_ok=True)

	# ── Proxima ──
	save(crystal_shard([
		(255, 240, 180), (255, 90, 40), (220, 30, 50), (90, 10, 20),
	], 2101), "proxima_flare_shard.png")
	save(survey_log((90, 40, 45), (240, 220, 210), (200, 40, 50), 2102), "proxima_survey_log.png")
	save(rock_chunk([
		(255, 160, 60), (220, 90, 30), (140, 40, 20), (60, 20, 15),
	], 2103, glow=(255, 220, 80)), "proxima_stellar_slag.png")
	save(survey_log((110, 55, 30), (235, 200, 160), (180, 70, 25), 2104), "proxima_d_probe_log.png")
	save(crystal_shard([
		(180, 210, 255), (40, 70, 120), (18, 24, 48), (8, 10, 20),
	], 2105), "proxima_dark_ice_shard.png")
	save(survey_log((30, 35, 70), (200, 210, 240), (70, 90, 180), 2106), "proxima_c_archive_log.png")

	# ── Alpha Centauri / Toliman ──
	save(crystal_shard([
		(220, 255, 200), (80, 220, 110), (20, 140, 70), (10, 70, 40),
	], 2201), "centauri_verdant_crystal.png")
	save(glass_pane([
		(255, 250, 200), (255, 220, 90), (230, 160, 40), (160, 90, 20),
	], 2202), "centauri_solar_glass.png")
	save(rock_chunk([
		(200, 230, 255), (140, 180, 220), (90, 120, 160), (40, 55, 80),
	], 2203, glow=(220, 245, 255)), "centauri_frost_alloy_sample.png")
	save(powder_pile([
		(255, 140, 70), (220, 90, 40), (160, 60, 30), (100, 40, 25),
	], 2204), "toliman_oxide.png")
	save(rock_chunk([
		(180, 90, 50), (120, 50, 30), (70, 30, 22), (35, 18, 14),
	], 2205, glow=(255, 120, 40)), "toliman_scorched_ore.png")

	# ── Ceres / DeeDee ──
	save(survey_log((120, 110, 95), (235, 225, 205), (90, 80, 60), 2301), "ceres_survey_log.png")
	save(rock_chunk([
		(245, 250, 255), (200, 220, 235), (150, 175, 200), (90, 110, 130),
	], 2302), "ceres_ice_core.png")
	save(powder_pile([
		(250, 245, 230), (230, 220, 190), (200, 190, 160), (160, 150, 120),
	], 2303), "ceres_salt_sample.png")
	save(survey_log((50, 45, 70), (210, 205, 230), (120, 80, 180), 2304), "deedee_expedition_log.png")
	save(rock_chunk([
		(200, 220, 255), (120, 160, 220), (60, 90, 150), (25, 40, 80),
	], 2305), "deedee_ice_sample.png")
	save(crystal_shard([
		(230, 200, 255), (140, 80, 220), (60, 30, 120), (20, 10, 50),
	], 2306, jagged=True), "deedee_void_fragment.png")

	# ── Neptune moons stubs ──
	save(survey_log((70, 90, 130), (220, 230, 245), (50, 120, 200), 2401), "triton_probe_log.png")
	save(crystal_shard([
		(240, 250, 255), (160, 210, 240), (70, 140, 200), (25, 70, 120),
	], 2402), "triton_ice_shard.png")
	save(powder_pile([
		(220, 235, 245), (180, 210, 230), (130, 170, 200), (80, 110, 140),
	], 2403), "triton_frost_sample.png")
	save(survey_log((95, 85, 75), (230, 220, 200), (140, 100, 60), 2404), "nereid_research_log.png")
	save(rock_chunk([
		(180, 160, 140), (140, 120, 100), (100, 85, 70), (55, 45, 35),
	], 2405), "nereid_rock_sample.png")
	save(crystal_shard([
		(255, 230, 180), (220, 160, 80), (140, 90, 40), (70, 45, 25),
	], 2406), "nereid_ancient_fragment.png")

	# ── Uranian sample stubs (logs already decent on some; samples were flat) ──
	save(rock_chunk([
		(200, 210, 220), (150, 160, 175), (100, 110, 125), (55, 60, 70),
	], 2501), "oberon_sample.png")
	save(rock_chunk([
		(210, 225, 235), (160, 185, 200), (110, 140, 160), (60, 80, 95),
	], 2502), "titania_sample.png")
	save(rock_chunk([
		(90, 95, 110), (60, 65, 80), (40, 42, 55), (22, 24, 32),
	], 2503, glow=(80, 90, 140)), "umbriel_sample.png")

	# ── Titan organics stubs ──
	save(powder_pile([
		(200, 90, 50), (160, 60, 35), (110, 40, 25), (70, 25, 18),
	], 2601), "tholins.png")
	save(rock_chunk([
		(80, 70, 55), (55, 48, 38), (35, 30, 24), (20, 16, 12),
	], 2602, glow=(120, 100, 40)), "hydrocarbon_sludge.png")


if __name__ == "__main__":
	main()

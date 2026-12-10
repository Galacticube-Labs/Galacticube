"""Rocket CONCEPT drafts — Galacticube house style (hand grids, hue-shifted palettes).

Draft-only: texture_drafts/rockets_concepts/
  - 16×16 opaque block materials (hull / panel / dark / metal / accents / parts)
  - 16×16 item silhouettes for Mk I–IV concepts (alpha cutouts OK for item sprites)
  - _preview.png family sheet

Do NOT deploy until approved.
"""
from __future__ import annotations

from pathlib import Path
import random

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parent
SIZE = 16


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def hue_shade(c, factor, cool=(0.88, 0.96, 1.08), warm=(235, 220, 195)):
	r, g, b = c
	if factor < 1.0:
		t = 1.0 - factor
		return (
			clamp(r * (1.0 - t * cool[0])),
			clamp(g * (1.0 - t * cool[1])),
			clamp(b * (1.0 - t * cool[2])),
		)
	t = factor - 1.0
	return (
		clamp(r + (warm[0] - r) * t * 0.50),
		clamp(g + (warm[1] - g) * t * 0.42),
		clamp(b + (warm[2] - b) * t * 0.34),
	)


def render_opaque(grid, pal, *, seed=1, amp=6, bevel=True, cool=(0.88, 0.96, 1.08), warm=(235, 220, 195)):
	assert len(grid) == SIZE
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(grid):
		assert len(row) == SIZE, f"row {y} len={len(row)}"
		for x, ch in enumerate(row):
			base = pal[ch]
			n = rnd.randint(-amp, amp)
			c = (clamp(base[0] + n), clamp(base[1] + int(n * 0.9)), clamp(base[2] + int(n * 0.85)))
			s = (x + y) / 30.0
			c = hue_shade(c, 1.12 - 0.32 * s, cool=cool, warm=warm)
			if bevel:
				if x == 0 or y == 0:
					c = hue_shade(c, 1.14, cool=cool, warm=warm)
				elif x == SIZE - 1 or y == SIZE - 1:
					c = hue_shade(c, 0.80, cool=cool, warm=warm)
			px[x, y] = (*c, 255)
	return img


def render_sprite(grid, pal, *, seed=1, amp=4, cool=(0.88, 0.96, 1.08), warm=(235, 220, 195)):
	""". = transparent. Soft TL light, no cube bevel (item silhouette)."""
	assert len(grid) == SIZE
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
	px = img.load()
	for y, row in enumerate(grid):
		assert len(row) == SIZE
		for x, ch in enumerate(row):
			if ch == ".":
				continue
			base = pal[ch]
			n = rnd.randint(-amp, amp)
			c = (clamp(base[0] + n), clamp(base[1] + int(n * 0.9)), clamp(base[2] + int(n * 0.85)))
			s = (x + y) / 30.0
			c = hue_shade(c, 1.14 - 0.34 * s, cool=cool, warm=warm)
			px[x, y] = (*c, 255)
	return img


# ---------------------------------------------------------------------------
# Block materials
# ---------------------------------------------------------------------------

BLOCKS = {
	# Plated hull — cool steel with rivet dots + warm edge light
	"hull_plated": {
		"seed": 7101, "amp": 5,
		"cool": (0.90, 0.95, 1.06), "warm": (230, 225, 210),
		"pal": {
			"0": (48, 52, 62),
			"1": (72, 78, 90),
			"2": (98, 104, 118),
			"3": (128, 134, 148),
			"4": (158, 164, 176),
			"5": (188, 192, 202),
			"r": (96, 100, 112),  # rivet
			"s": (168, 148, 120),  # seam / warm band
		},
		"grid": [
			"3444333344443332",
			"4554r334455r4433",
			"455433ss33445543",
			"3444333344443332",
			"2334r334455r4322",
			"3344333344443332",
			"455433ss33445543",
			"4554r334455r4433",
			"3444333344443332",
			"2334r334455r4322",
			"334433ss33443332",
			"4554333344445543",
			"4554r334455r4433",
			"3444333344443332",
			"2334333344443321",
			"2223332233332211",
		],
	},
	# Panel tiles — clearer 2×2 plates
	"panel_tiles": {
		"seed": 7102, "amp": 4,
		"cool": (0.92, 0.96, 1.04), "warm": (225, 220, 205),
		"pal": {
			"1": (70, 74, 86),
			"2": (96, 100, 112),
			"3": (122, 126, 138),
			"4": (148, 152, 164),
			"5": (174, 178, 188),
			"m": (52, 56, 66),  # mortar / seam
		},
		"grid": [
			"m4444m4444m4444m",
			"m5554m5554m5554m",
			"m5543m5543m5543m",
			"m4433m4433m4433m",
			"mmmmmmmmmmmmmmmm",
			"m4444m4444m4444m",
			"m5554m5554m5554m",
			"m5543m5543m5543m",
			"m4433m4433m4433m",
			"mmmmmmmmmmmmmmmm",
			"m4444m4444m4444m",
			"m5554m5554m5554m",
			"m5543m5543m5543m",
			"m4433m4433m4433m",
			"mmmmmmmmmmmmmmmm",
			"m3332m3332m3332m",
		],
	},
	# Dark frame / engine casing
	"dark_frame": {
		"seed": 7103, "amp": 4,
		"cool": (0.85, 0.92, 1.10), "warm": (200, 190, 170),
		"pal": {
			"0": (22, 24, 32),
			"1": (36, 40, 52),
			"2": (52, 56, 70),
			"3": (70, 74, 90),
			"4": (92, 96, 112),
		},
		"grid": [
			"2333222233332221",
			"3443222233332211",
			"3443332233333221",
			"3344332233443321",
			"2233442233443221",
			"1223342233443211",
			"1122332233443210",
			"1223342233443211",
			"2233442233443221",
			"3344332233443321",
			"3443332233333221",
			"3443222233332211",
			"2333222233332221",
			"2233221122332211",
			"1222110011221100",
			"0111000000110000",
		],
	},
	# Warm brushed metal (shared craft ingredient look)
	"metal_brushed": {
		"seed": 7104, "amp": 5,
		"cool": (0.86, 0.98, 1.08), "warm": (240, 210, 170),
		"pal": {
			"1": (88, 84, 78),
			"2": (118, 110, 98),
			"3": (148, 136, 118),
			"4": (176, 160, 134),
			"5": (200, 180, 148),
			"6": (220, 198, 164),
		},
		"grid": [
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"3344444433333222",
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"3344444433333222",
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"2333444433333221",
			"2223333322222111",
		],
	},
	# Accents by tier
	"accent_mk1": {  # ochre / landing-pad warm
		"seed": 7111, "amp": 5,
		"cool": (0.80, 0.98, 1.10), "warm": (255, 210, 140),
		"pal": {
			"1": (110, 58, 34),
			"2": (140, 78, 42),
			"3": (172, 102, 52),
			"4": (200, 128, 64),
			"5": (224, 156, 82),
			"6": (240, 184, 110),
		},
		"grid": [
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"3344444433333222",
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"3344444433333222",
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"2333444433333221",
			"2223333322222111",
		],
	},
	"accent_mk2": {  # cyan / ranger
		"seed": 7112, "amp": 4,
		"cool": (0.92, 0.90, 1.02), "warm": (200, 230, 245),
		"pal": {
			"1": (28, 70, 96),
			"2": (36, 92, 120),
			"3": (48, 122, 152),
			"4": (64, 152, 180),
			"5": (96, 184, 206),
			"6": (140, 214, 228),
		},
		"grid": [
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"3344444433333222",
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"3344444433333222",
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"2333444433333221",
			"2223333322222111",
		],
	},
	"accent_mk3": {  # copper industrial
		"seed": 7113, "amp": 5,
		"cool": (0.78, 0.98, 1.12), "warm": (255, 200, 140),
		"pal": {
			"1": (90, 42, 28),
			"2": (120, 58, 36),
			"3": (152, 78, 44),
			"4": (184, 102, 54),
			"5": (210, 130, 70),
			"6": (230, 160, 96),
		},
		"grid": [
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"3344444433333222",
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"3344444433333222",
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"2333444433333221",
			"2223333322222111",
		],
	},
	"accent_mk4": {  # violet void
		"seed": 7114, "amp": 4,
		"cool": (0.95, 0.88, 1.00), "warm": (230, 200, 255),
		"pal": {
			"1": (40, 24, 70),
			"2": (58, 36, 92),
			"3": (86, 52, 128),
			"4": (118, 74, 168),
			"5": (156, 110, 206),
			"6": (196, 154, 236),
		},
		"grid": [
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"3344444433333222",
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"3344444433333222",
			"3444555544444333",
			"4555666555554433",
			"4555666655554433",
			"3444555544444332",
			"2333444433333221",
			"2223333322222111",
		],
	},
	# Engine face — nozzle plate + glow pocket
	"engine_nozzle": {
		"seed": 7120, "amp": 4,
		"cool": (0.85, 0.92, 1.10), "warm": (255, 200, 120),
		"pal": {
			"0": (24, 26, 34),
			"1": (42, 44, 56),
			"2": (64, 66, 80),
			"3": (88, 90, 104),
			"g": (255, 140, 48),
			"h": (255, 200, 90),
			"c": (40, 28, 20),
		},
		"grid": [
			"2223333333333222",
			"2332222222223332",
			"3321111111111233",
			"3211cccccccc1123",
			"3211cggggggc1123",
			"3211cghhhhgc1123",
			"3211cghhhhgc1123",
			"3211cggggggc1123",
			"3211cccccccc1123",
			"3211cggggggc1123",
			"3211cghhhhgc1123",
			"3211cggggggc1123",
			"3211cccccccc1123",
			"3321111111111233",
			"2332222222223332",
			"2223333333333222",
		],
	},
	# Nose cone tip block
	"nose_cone": {
		"seed": 7121, "amp": 4,
		"cool": (0.88, 0.96, 1.06), "warm": (240, 220, 190),
		"pal": {
			"0": (48, 52, 64),
			"1": (70, 74, 86),
			"2": (100, 104, 118),
			"3": (132, 136, 150),
			"4": (168, 170, 182),
			"5": (200, 200, 210),
			"a": (180, 90, 50),
		},
		"grid": [
			"2223334444333222",
			"2334445555444332",
			"3344555555554433",
			"344555aaaa555443",
			"34555aaaaaa55543",
			"34555aaaaaa55543",
			"344555aaaa555443",
			"3344555555554433",
			"2334445555444332",
			"2233444444433222",
			"1223333333332211",
			"1122333333322111",
			"0112222222221100",
			"0011222222211000",
			"0001122222110000",
			"0000111111100000",
		],
	},
}


# ---------------------------------------------------------------------------
# Item silhouettes — distinct Mk identities
# ---------------------------------------------------------------------------

# Shared keys: h=hull, d=dark, a=accent, w=window, e=exhaust, n=nose tip
ROCKETS = {
	"mk1_scout": {
		"seed": 8201, "amp": 3,
		"cool": (0.86, 0.98, 1.08), "warm": (245, 220, 180),
		"pal": {
			"h": (188, 190, 198),
			"H": (210, 212, 218),
			"d": (72, 76, 88),
			"a": (210, 128, 64),
			"A": (230, 160, 88),
			"w": (110, 170, 210),
			"W": (170, 210, 235),
			"e": (255, 160, 60),
			"n": (200, 90, 50),
		},
		# Classic stubby scout — ochre fins, silver body
		"grid": [
			".......n........",
			"......HnH.......",
			"......HhH.......",
			"......WwW.......",
			"......HhH.......",
			"......HhH.......",
			"......AaA.......",
			".....dHhHd......",
			".....dHhHd......",
			"....adHhHda.....",
			"...a.dHhHd.a....",
			"..a..ddddd..a...",
			".a....eee....a..",
			"......eee.......",
			".......e........",
			"................",
		],
	},
	"mk2_ranger": {
		"seed": 8202, "amp": 3,
		"cool": (0.92, 0.90, 1.02), "warm": (210, 230, 245),
		"pal": {
			"h": (160, 168, 182),
			"H": (190, 198, 210),
			"d": (48, 56, 78),
			"a": (48, 140, 180),
			"A": (90, 190, 220),
			"w": (80, 200, 230),
			"W": (160, 230, 245),
			"e": (255, 180, 70),
			"n": (60, 120, 170),
		},
		# Taller / leaner — cyan band + twin fins
		"grid": [
			".......n........",
			"......HnH.......",
			"......HhH.......",
			"......WwW.......",
			"......HhH.......",
			"......AaA.......",
			"......HhH.......",
			"......HhH.......",
			".....dHhHd......",
			"....adHhHda.....",
			"...a.dHhHd.a....",
			"..a..ddddd..a...",
			".a....eee....a..",
			"......eee.......",
			".......e........",
			"................",
		],
	},
	"mk3_hauler": {
		"seed": 8203, "amp": 3,
		"cool": (0.80, 0.98, 1.10), "warm": (255, 200, 140),
		"pal": {
			"h": (150, 140, 128),
			"H": (180, 168, 150),
			"d": (58, 48, 42),
			"a": (184, 96, 48),
			"A": (220, 130, 70),
			"w": (90, 140, 160),
			"W": (140, 190, 210),
			"e": (255, 140, 40),
			"n": (160, 70, 40),
			"b": (120, 100, 80),  # cargo bulge
		},
		# Wider mid cargo bay — industrial copper
		"grid": [
			".......n........",
			"......HnH.......",
			"......HhH.......",
			".....bWwWb......",
			"....bbHhHbb.....",
			"....bbAaAbb.....",
			".....bHhHb......",
			"......HhH.......",
			".....dHhHd......",
			"....adHhHda.....",
			"...a.dHhHd.a....",
			"..aa.ddddd.aa...",
			".a....eee....a..",
			"......eee.......",
			"......eee.......",
			".......e........",
		],
	},
	"mk4_starliner": {
		"seed": 8204, "amp": 3,
		"cool": (0.95, 0.88, 1.00), "warm": (230, 200, 255),
		"pal": {
			"h": (70, 68, 92),
			"H": (100, 96, 128),
			"d": (28, 26, 40),
			"a": (140, 80, 200),
			"A": (190, 130, 240),
			"w": (120, 200, 255),
			"W": (180, 230, 255),
			"e": (255, 120, 220),
			"n": (180, 100, 255),
			"g": (60, 220, 200),  # void glow strip
		},
		# Dark void hull + violet accents + tall needle
		"grid": [
			".......n........",
			"......HnH.......",
			"......HgH.......",
			"......WwW.......",
			"......HhH.......",
			"......AaA.......",
			"......HhH.......",
			"......HgH.......",
			".....dHhHd......",
			"....adHhHda.....",
			"...a.dHhHd.a....",
			"..a..ddddd..a...",
			".a....eee....a..",
			"......eee.......",
			".......e........",
			"................",
		],
	},
}


def tile2x2(im: Image.Image) -> Image.Image:
	out = Image.new("RGBA", (32, 32), (0, 0, 0, 255))
	out.paste(im, (0, 0))
	out.paste(im, (16, 0))
	out.paste(im, (0, 16))
	out.paste(im, (16, 16))
	return out


def preview(blocks: dict[str, Image.Image], rockets: dict[str, Image.Image]) -> None:
	tile, gap = 64, 10
	cols = 5
	block_keys = list(blocks.keys())
	rows_b = (len(block_keys) + cols - 1) // cols
	rocket_keys = list(rockets.keys())

	w = gap + cols * (tile + gap)
	h = gap + 24 + rows_b * (tile + 28) + gap + 24 + (tile + 28) + gap
	sheet = Image.new("RGB", (w, h), (12, 14, 22))
	dr = ImageDraw.Draw(sheet)
	dr.text((gap, 8), "Rocket CONCEPTS — house-style hand grids (draft only)", fill=(220, 228, 240))

	y0 = 28
	for i, key in enumerate(block_keys):
		col, row = i % cols, i // cols
		x = gap + col * (tile + gap)
		y = y0 + row * (tile + 28)
		up = blocks[key].resize((tile, tile), Image.NEAREST)
		sheet.paste(up.convert("RGB"), (x, y))
		dr.rectangle([x - 1, y - 1, x + tile, y + tile], outline=(50, 58, 78))
		dr.text((x, y + tile + 2), key[:14], fill=(190, 200, 215))

	y1 = y0 + rows_b * (tile + 28) + 8
	dr.text((gap, y1), "Mk item silhouettes (alpha) — Scout / Ranger / Hauler / Starliner", fill=(220, 228, 240))
	y1 += 20
	for i, key in enumerate(rocket_keys):
		x = gap + i * (tile + gap)
		# checker behind alpha
		chk = Image.new("RGBA", (tile, tile), (28, 28, 36, 255))
		cd = ImageDraw.Draw(chk)
		for cy in range(0, tile, 8):
			for cx in range(0, tile, 8):
				if ((cx // 8) + (cy // 8)) % 2 == 0:
					cd.rectangle([cx, cy, cx + 7, cy + 7], fill=(40, 40, 50, 255))
		up = rockets[key].resize((tile, tile), Image.NEAREST)
		chk.paste(up, (0, 0), up)
		sheet.paste(chk.convert("RGB"), (x, y1))
		dr.rectangle([x - 1, y1 - 1, x + tile, y1 + tile], outline=(70, 80, 110))
		dr.text((x, y1 + tile + 2), key, fill=(210, 220, 235))

	sheet.save(OUT / "_preview.png")


def main() -> None:
	OUT.mkdir(parents=True, exist_ok=True)
	blocks: dict[str, Image.Image] = {}
	for key, cfg in BLOCKS.items():
		img = render_opaque(
			cfg["grid"], cfg["pal"],
			seed=cfg["seed"], amp=cfg["amp"],
			cool=cfg["cool"], warm=cfg["warm"],
		)
		for y in range(SIZE):
			for x in range(SIZE):
				assert img.getpixel((x, y))[3] == 255
		img.save(OUT / f"block_{key}.png")
		tile2x2(img).save(OUT / f"block_{key}_tile.png")
		blocks[key] = img
		print("block", key)

	rockets: dict[str, Image.Image] = {}
	for key, cfg in ROCKETS.items():
		img = render_sprite(
			cfg["grid"], cfg["pal"],
			seed=cfg["seed"], amp=cfg["amp"],
			cool=cfg["cool"], warm=cfg["warm"],
		)
		alphas = {img.getpixel((x, y))[3] for y in range(SIZE) for x in range(SIZE)}
		assert 0 in alphas and 255 in alphas
		img.save(OUT / f"item_{key}.png")
		rockets[key] = img
		print("rocket", key)

	preview(blocks, rockets)
	print("preview ->", OUT / "_preview.png")


if __name__ == "__main__":
	main()

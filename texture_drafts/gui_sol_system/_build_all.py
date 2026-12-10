"""Draft Sol-system galactic-map icons in Galacticube v3d_bevel house style.

Each body gets its own pack under texture_drafts/gui_<body>/ with:
  - <filename>.png  (16x16 opaque cube)
  - _preview.png    (large upscale + in-map strip)
Also writes texture_drafts/gui_sol_system/_family_preview.png
"""
from __future__ import annotations

from pathlib import Path
import random

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
GUI = Path(r"d:\Galacticube\src\main\resources\assets\galacticube\textures\gui")
SIZE = 16


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def hue_shade(c, factor, cool=(0.85, 1.10, 0.92), warm=(245, 210, 165)):
	"""Body-aware lighting: cooler shadows, warmer highlights."""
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
		clamp(r + (warm[0] - r) * t * 0.55),
		clamp(g + (warm[1] - g) * t * 0.45),
		clamp(b + (warm[2] - b) * t * 0.32),
	)


def render(grid, pal, *, seed=1, amp=9, bevel=True, cool=(0.85, 1.10, 0.92), warm=(245, 210, 165)):
	"""Hand grid + soft grain + diagonal light + optional 1px cube bevel (Mars v3d style)."""
	assert len(grid) == SIZE
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(grid):
		assert len(row) == SIZE, f"row {y}: {len(row)}"
		for x, ch in enumerate(row):
			base = pal[ch]
			n = rnd.randint(-amp, amp)
			c = (clamp(base[0] + n), clamp(base[1] + int(n * 0.85)), clamp(base[2] + int(n * 0.78)))
			s = (x + y) / 30.0
			c = hue_shade(c, 1.15 - 0.36 * s, cool=cool, warm=warm)
			if bevel:
				if x == 0 or y == 0:
					c = hue_shade(c, 1.15, cool=cool, warm=warm)
				elif x == SIZE - 1 or y == SIZE - 1:
					c = hue_shade(c, 0.78, cool=cool, warm=warm)
			px[x, y] = (*c, 255)
	return img


# ---------------------------------------------------------------------------
# Bodies — unique hand layouts (no white polar bars, no circle masks)
# ---------------------------------------------------------------------------

BODIES = {
	"sun": {
		"out_name": "sol.png",
		"dest_rel": "stars/sol.png",
		"seed": 11,
		"amp": 10,
		"cool": (0.55, 0.85, 1.15),
		"warm": (255, 250, 200),
		"pal": {
			"0": (160, 60, 20),
			"1": (200, 90, 30),
			"2": (230, 130, 40),
			"3": (245, 170, 55),
			"4": (255, 205, 80),
			"5": (255, 235, 130),
			"6": (255, 250, 190),
			"s": (120, 40, 18),  # sunspot
		},
		"grid": [
			"2334444555444332",
			"3344555555554433",
			"3445556655555443",
			"4455566665555444",
			"4555666666555544",
			"4556666s66665554",
			"5566666666665555",
			"5566666666665555",
			"4556666666655554",
			"4555666666555444",
			"3445556555554433",
			"3444555555544332",
			"2334445555443322",
			"2233444454433221",
			"1223344444332211",
			"1122333443322110",
		],
	},
	"mercury": {
		"out_name": "planet_mercury.png",
		"dest_rel": "planet_mercury.png",
		"seed": 101,
		"amp": 11,
		"cool": (0.90, 0.95, 1.05),
		"warm": (235, 230, 220),
		"pal": {
			"0": (70, 66, 62),
			"1": (96, 90, 84),
			"2": (122, 114, 106),
			"3": (148, 140, 130),
			"4": (172, 164, 152),
			"5": (196, 188, 176),
			"c": (58, 54, 50),  # crater floor
		},
		"grid": [
			"2334433223344322",
			"3443322112334433",
			"4332211cc1223344",
			"33221ccc22123343",
			"3221122211223343",
			"2211233322122332",
			"1122344433211222",
			"2233445544321122",
			"3344555443322122",
			"3444333221223343",
			"2332211cc1233443",
			"22211ccc21233432",
			"2211222212334322",
			"3222333212344322",
			"4333443223343221",
			"3344332233432211",
		],
	},
	"venus": {
		"out_name": "planet_venus.png",
		"dest_rel": "planet_venus.png",
		"seed": 202,
		"amp": 8,
		"cool": (0.80, 0.95, 1.10),
		"warm": (255, 235, 170),
		"pal": {
			"0": (150, 110, 50),
			"1": (176, 136, 62),
			"2": (200, 160, 78),
			"3": (220, 182, 98),
			"4": (236, 204, 122),
			"5": (248, 224, 150),
			"s": (244, 232, 180),  # bright swirl
		},
		"grid": [
			"3344554433445544",
			"445555ss44555544",
			"4555443344555433",
			"3444332233444322",
			"2333221122333211",
			"3344432233444322",
			"4455543344555433",
			"5555ss4455555444",
			"4555443344555433",
			"3444332233444322",
			"2333221122333211",
			"3344432233444322",
			"4455543344555433",
			"5555444455554433",
			"4444333344443322",
			"3333222233332211",
		],
	},
	"earth": {
		"out_name": "planet_earth.png",
		"dest_rel": "planet_earth.png",
		"seed": 303,
		"amp": 7,
		"cool": (0.95, 0.90, 0.75),
		"warm": (230, 245, 255),
		"pal": {
			"o": (28, 78, 168),   # ocean
			"p": (22, 62, 140),   # deep ocean
			"l": (52, 140, 58),   # land
			"g": (78, 158, 52),   # bright land
			"d": (120, 150, 55),  # dry land
			"i": (220, 232, 242), # ice / cloud
			"c": (200, 220, 235), # cloud
		},
		# Hand continents — sparse cloud/ice flecks only (no solid white polar bars)
		"grid": [
			"ppoologooooglppo",
			"poooologooolloop",
			"ooolgllgooollloo",
			"ooolgllgoollllgo",
			"ooolgllgollllldo",
			"ooolloollllllloo",
			"oooologllllllooc",
			"oooologllllloooo",
			"ooolloollloooooo",
			"ooolloollooooooo",
			"ooologooollooooo",
			"oooooooooooooooo",
			"oooooooooooooooo",
			"ooccooooooccoooo",
			"ppoogooooglooppo",
			"ppoologooolooppo",
		],
	},
	"moon": {
		"out_name": "planet_moon.png",
		"dest_rel": "planet_moon.png",
		"seed": 404,
		"amp": 10,
		"cool": (0.95, 0.95, 1.05),
		"warm": (240, 240, 245),
		"pal": {
			"0": (70, 70, 78),
			"1": (96, 96, 106),
			"2": (124, 124, 134),
			"3": (158, 158, 168),
			"4": (188, 188, 196),
			"5": (214, 214, 220),
			"m": (88, 88, 98),  # mare
		},
		"grid": [
			"3344433334443332",
			"344mmmmm33443332",
			"33mmmmmmm3443332",
			"34mmmmmmm3344333",
			"344mmmmmm3344433",
			"3344mmmm33445543",
			"33344mm334455543",
			"3333443344555544",
			"3344334455544433",
			"344334mmmmm44332",
			"43334mmmmmm43332",
			"3444mmmmmm443332",
			"3344mmmmm3443332",
			"3334444333443322",
			"3344433334433221",
			"3334333344332211",
		],
	},
	"mars": {
		"out_name": "planet_mars.png",
		"dest_rel": "planet_mars.png",
		"seed": 9012,
		"amp": 10,
		"cool": (0.85, 1.10, 0.92),
		"warm": (245, 210, 165),
		"pal": {
			"0": (98, 36, 32),
			"1": (128, 50, 38),
			"2": (156, 68, 46),
			"3": (182, 88, 54),
			"4": (204, 114, 72),
			"5": (222, 140, 92),
		},
		# Approved mars_v3d_bevel layout (no polar caps)
		"grid": [
			"3444333322333221",
			"4544433222233221",
			"4554433333333221",
			"4555443332233221",
			"4454433222233211",
			"3443332211222211",
			"3333222101122211",
			"3322211001112211",
			"3221100111222221",
			"2211111222333221",
			"2111222233443221",
			"2212233344433211",
			"3222333443322211",
			"3333333332222111",
			"2333322222221110",
			"2222221112211100",
		],
	},
	"ceres": {
		"out_name": "planet_ceres.png",
		"dest_rel": "planet_ceres.png",
		"seed": 505,
		"amp": 10,
		"cool": (0.95, 0.95, 1.05),
		"warm": (230, 235, 245),
		"pal": {
			"0": (70, 68, 74),
			"1": (96, 94, 100),
			"2": (122, 120, 126),
			"3": (148, 146, 152),
			"4": (174, 172, 178),
			"5": (192, 190, 198),
			"s": (210, 215, 225),  # salt bright
			"c": (58, 56, 62),   # crater
		},
		"grid": [
			"2334433223344322",
			"3443322112334433",
			"4332211cc1223344",
			"33221ccc22123343",
			"322112221122ss43",
			"22112333221sss32",
			"112234443321ss22",
			"2233445544321122",
			"3344555443322122",
			"3444333221223343",
			"2332211cc1233443",
			"22211ccc21233432",
			"2211222212334322",
			"3222333212344322",
			"4333443223343221",
			"3344332233432211",
		],
	},
	"jupiter": {
		"out_name": "planet_jupiter.png",
		"dest_rel": "planet_jupiter.png",
		"seed": 606,
		"amp": 9,
		"cool": (0.85, 1.00, 1.10),
		"warm": (255, 230, 190),
		"pal": {
			"L": (210, 175, 125),
			"M": (185, 140, 95),
			"D": (140, 92, 58),
			"R": (185, 62, 42),
			"S": (200, 105, 65),
		},
		"grid": [
			"MMMMMMMMMMMMMMMM",
			"LLLLLLLLLLLLLLLL",
			"LLLLMMMMMMMMLLLL",
			"MMMMMMMMMMMMMMMM",
			"DDDDDDDDDDDDDDDD",
			"DDDDDDDDDDDDDDDD",
			"MMMMLLRRRRSMMMMM",
			"LLLLMMRRRRRSMMMM",
			"LLLLLMRRRRSSMMMM",
			"MMMMMMMMMMMMMMMM",
			"DDDDDDDDDDDDDDDD",
			"DDDDDDDDDDDDDDDD",
			"LLLLMMMMMMMMLLLL",
			"LLLLLLLLLLLLLLLL",
			"MMMMMMMMMMMMMMMM",
			"MMMMDDDDDDDDMMMM",
		],
	},
	"saturn": {
		"out_name": "planet_saturn.png",
		"dest_rel": "planet_saturn.png",
		"seed": 707,
		"amp": 8,
		"cool": (0.90, 0.95, 1.05),
		"warm": (255, 245, 210),
		"pal": {
			"0": (160, 140, 95),
			"1": (190, 170, 120),
			"2": (215, 195, 145),
			"3": (235, 220, 175),
			"4": (248, 236, 200),
			"r": (210, 195, 150),  # ring band baked into square
			"g": (150, 135, 95),  # ring gap
		},
		"grid": [
			"rrrrrrrrrrrrrrrr",
			"rrrrrrrrrrrrrrrr",
			"gggggggggggggggg",
			"3333444433334443",
			"4444333344443334",
			"3333222233332223",
			"2222111122221112",
			"3333222233332223",
			"4444333344443334",
			"3333444433334443",
			"2222333322223332",
			"1111222211112221",
			"gggggggggggggggg",
			"rrrrrrrrrrrrrrrr",
			"rrrrrrrrrrrrrrrr",
			"1111222211112221",
		],
	},
	"uranus": {
		"out_name": "planet_uranus.png",
		"dest_rel": "planet_uranus.png",
		"seed": 808,
		"amp": 8,
		"cool": (1.05, 0.90, 0.70),
		"warm": (220, 245, 255),
		"pal": {
			"0": (70, 140, 160),
			"1": (95, 170, 185),
			"2": (120, 195, 205),
			"3": (150, 215, 220),
			"4": (180, 230, 235),
			"5": (200, 240, 245),
			"r": (200, 235, 240),  # faint vertical ring hint edges
		},
		"grid": [
			"r22333333223333r",
			"r33444444334444r",
			"r44555544445555r",
			"r33444444334444r",
			"r22333333223333r",
			"r11222222112222r",
			"r22333333223333r",
			"r33444444334444r",
			"r44555544445555r",
			"r33444444334444r",
			"r22333333223333r",
			"r11222222112222r",
			"r22333333223333r",
			"r33444444334444r",
			"r22333333223333r",
			"r11222222112222r",
		],
	},
	"neptune": {
		"out_name": "planet_neptune.png",
		"dest_rel": "planet_neptune.png",
		"seed": 909,
		"amp": 9,
		"cool": (1.10, 0.95, 0.65),
		"warm": (200, 230, 255),
		"pal": {
			"0": (30, 55, 140),
			"1": (45, 80, 170),
			"2": (65, 105, 195),
			"3": (90, 135, 215),
			"4": (120, 165, 230),
			"5": (150, 190, 240),
			"s": (40, 70, 150),  # dark storm
		},
		"grid": [
			"2233333322333332",
			"3344444433444443",
			"445555ss44555544",
			"334444ss33444443",
			"2233333322333332",
			"1122222211222221",
			"2233333322333332",
			"3344444433444443",
			"2233333322333332",
			"1122222211222221",
			"223333ss22333332",
			"334444ss33444443",
			"4455554444555544",
			"3344444433444443",
			"2233333322333332",
			"1122222211222221",
		],
	},
	"pluto": {
		"out_name": "planet_pluto.png",
		"dest_rel": "planet_pluto.png",
		"seed": 1010,
		"amp": 8,
		"cool": (0.95, 1.00, 1.05),
		"warm": (245, 240, 230),
		"pal": {
			"B": (168, 148, 128),
			"T": (175, 125, 95),
			"D": (105, 78, 62),
			"W": (236, 230, 220),
			"C": (200, 185, 165),
		},
		# Soft heart ice — organic, not a sticker oval
		"grid": [
			"BBBTBTBBBBBCBBBB",
			"BTTTBTBBBCCCCBBB",
			"TTTDTBBBCWWCCBBB",
			"TTDDTBBBWWWWCCBB",
			"TDDDTBBCWWWWWCBB",
			"BTDTBBBWWWWWWCBB",
			"BBTBBBBWWWWWWCBB",
			"BBBBBBCWWWWWCCBB",
			"BBBCBCCWWWWCCBBB",
			"BBCCCCCWWCCBBBBB",
			"BBCCCCCCCBBTBBBB",
			"BBBCCCBBBTTTBBBB",
			"BBBTBBBBTTTDTBBB",
			"BBTTTBBBTTDDTBBB",
			"BBBTTBBBBTTTBBBB",
			"BBBTBBBBBBBTBBBB",
		],
	},
}


def preview_pack(folder: Path, name: str, img: Image.Image, current: Path | None):
	tile = 128
	gap = 14
	items = []
	if current and current.exists():
		items.append(("CURRENT", Image.open(current).convert("RGBA")))
	items.append((f"NEW {name}", img))

	w = max(2, len(items)) * (tile + gap) + gap
	h = gap + tile + 28 + 90 + gap
	sheet = Image.new("RGB", (w, h), (10, 12, 20))
	dr = ImageDraw.Draw(sheet)
	rnd = random.Random(hash(name) & 0xFFFF)
	for _ in range(70):
		sx, sy = rnd.randint(0, w - 1), rnd.randint(0, h - 1)
		v = rnd.randint(50, 120)
		sheet.putpixel((sx, sy), (v, v, min(255, v + 18)))

	for i, (label, im) in enumerate(items):
		x = gap + i * (tile + gap)
		y = gap
		sheet.paste(im.resize((tile, tile), Image.NEAREST), (x, y))
		dr.rectangle([x - 1, y - 1, x + tile, y + tile], outline=(48, 56, 78))
		dr.text((x, y + tile + 4), label, fill=(235, 238, 245))

	# Tiny in-map strip
	y2 = gap + tile + 36
	dr.text((gap, y2), "In-map ~30px", fill=(170, 185, 210))
	cx = gap
	by = y2 + 18
	for ref in ("planet_mercury.png", "planet_venus.png", "planet_earth.png"):
		rp = GUI / ref
		if rp.exists():
			sheet.paste(Image.open(rp).convert("RGBA").resize((22, 22), Image.NEAREST), (cx, by + 4))
			cx += 28
	mim = img.resize((30, 30), Image.NEAREST)
	sheet.paste(mim, (cx, by))
	dr.rectangle([cx - 1, by - 1, cx + 30, by + 30], outline=(235, 140, 90))
	sheet.save(folder / "_preview.png")


def family_preview(results: dict[str, Image.Image]):
	order = ["sun", "mercury", "venus", "earth", "moon", "mars", "ceres", "jupiter", "saturn", "uranus", "neptune", "pluto"]
	tile, gap = 96, 12
	cols = 6
	rows = (len(order) + cols - 1) // cols
	w = cols * (tile + gap) + gap
	h = rows * (tile + gap + 18) + gap + 28
	sheet = Image.new("RGB", (w, h), (10, 12, 20))
	dr = ImageDraw.Draw(sheet)
	dr.text((gap, 8), "Sol system galactic-map drafts — v3d_bevel house style (16x16 opaque cubes)", fill=(210, 220, 235))
	for i, key in enumerate(order):
		im = results[key]
		x = gap + (i % cols) * (tile + gap)
		y = 28 + gap + (i // cols) * (tile + gap + 18)
		sheet.paste(im.resize((tile, tile), Image.NEAREST), (x, y))
		dr.rectangle([x - 1, y - 1, x + tile, y + tile], outline=(48, 56, 78))
		dr.text((x, y + tile + 3), key, fill=(230, 235, 245))
	out = ROOT / "gui_sol_system"
	out.mkdir(parents=True, exist_ok=True)
	sheet.save(out / "_family_preview.png")
	print("family preview ->", out / "_family_preview.png")


def main():
	results = {}
	for key, cfg in BODIES.items():
		folder = ROOT / f"gui_{key}"
		folder.mkdir(parents=True, exist_ok=True)
		# Fix earth grid typo if any
		grid = cfg["grid"]
		if key == "earth":
			grid = [row.replace("e", "d") if "e" in row else row for row in grid]
			# ensure all chars valid
			fixed = []
			for row in grid:
				fixed.append("".join(ch if ch in cfg["pal"] else "o" for ch in row))
			grid = fixed

		img = render(
			grid,
			cfg["pal"],
			seed=cfg["seed"],
			amp=cfg["amp"],
			bevel=True,
			cool=cfg["cool"],
			warm=cfg["warm"],
		)
		# Enforce opaque square
		assert img.size == (16, 16)
		for y in range(16):
			for x in range(16):
				assert img.getpixel((x, y))[3] == 255

		out_png = folder / cfg["out_name"]
		img.save(out_png)
		# Also save canonical draft name
		img.save(folder / f"{key}_v3d_bevel.png")
		cur = GUI / cfg["dest_rel"]
		preview_pack(folder, key, img, cur if cur.exists() else None)
		results[key] = img
		print("wrote", folder)

	family_preview(results)


if __name__ == "__main__":
	main()

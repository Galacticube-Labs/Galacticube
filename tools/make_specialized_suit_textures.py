"""Generate distinct armor + item textures for thermal / acid / cryo / flight suits.

Does NOT overwrite the base cosmic (space_*) suit — that stays as-is.
Uses space layers as UV layout reference, remapped into strong unique palettes.
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
OUT_ITEM = ROOT / "src/main/resources/assets/galacticube/textures/item"
OUT_ARMOR = ROOT / "src/main/resources/assets/galacticube/textures/models/armor"
SPACE1 = OUT_ARMOR / "space_layer_1.png"
SPACE2 = OUT_ARMOR / "space_layer_2.png"
T = (0, 0, 0, 0)

# Each suit: shell lights→darks, seam, visor, accent, metal
SUITS = {
	"thermal": {
		# Heat shield — copper / burnt orange, charcoal panels, amber HUD
		"shell": [
			(255, 210, 160, 255),
			(236, 168, 110, 255),
			(210, 120, 70, 255),
			(170, 88, 48, 255),
			(130, 60, 32, 255),
			(96, 42, 24, 255),
			(64, 28, 16, 255),
		],
		"seam": (42, 28, 22, 255),
		"visor": (28, 18, 14, 255),
		"visor_g": (70, 40, 24, 255),
		"visor_h": (255, 200, 120, 255),
		"accent": (255, 160, 40, 255),
		"accent2": (220, 100, 20, 255),
		"metal": (90, 70, 55, 255),
		"metald": (48, 36, 28, 255),
		"patch": (200, 80, 30, 255),
		"patch2": (255, 180, 60, 255),
	},
	"acid": {
		# Hazmat — olive / yellow-green shell, toxic lime, dark vinyl seams
		"shell": [
			(220, 240, 170, 255),
			(190, 220, 120, 255),
			(150, 190, 70, 255),
			(110, 150, 45, 255),
			(70, 110, 35, 255),
			(45, 75, 28, 255),
			(28, 48, 20, 255),
		],
		"seam": (24, 36, 18, 255),
		"visor": (20, 32, 28, 255),
		"visor_g": (40, 70, 50, 255),
		"visor_h": (200, 255, 160, 255),
		"accent": (160, 255, 40, 255),
		"accent2": (90, 180, 20, 255),
		"metal": (70, 85, 55, 255),
		"metald": (35, 48, 28, 255),
		"patch": (120, 200, 30, 255),
		"patch2": (40, 80, 30, 255),
	},
	"cryo": {
		# Cryogenic — ice blue / frost, navy seals, cyan glow
		"shell": [
			(230, 245, 255, 255),
			(180, 220, 245, 255),
			(120, 180, 230, 255),
			(70, 140, 210, 255),
			(40, 100, 170, 255),
			(28, 70, 130, 255),
			(18, 45, 90, 255),
		],
		"seam": (16, 32, 64, 255),
		"visor": (12, 24, 48, 255),
		"visor_g": (40, 80, 140, 255),
		"visor_h": (200, 240, 255, 255),
		"accent": (80, 220, 255, 255),
		"accent2": (40, 140, 220, 255),
		"metal": (70, 100, 140, 255),
		"metald": (30, 50, 90, 255),
		"patch": (100, 180, 255, 255),
		"patch2": (255, 255, 255, 255),
	},
	"flight": {
		# Flight / jet — dark navy body, white accents, gold thrusters
		"shell": [
			(90, 100, 130, 255),
			(55, 65, 95, 255),
			(38, 45, 72, 255),
			(28, 32, 55, 255),
			(20, 22, 40, 255),
			(14, 16, 28, 255),
			(8, 10, 18, 255),
		],
		"seam": (200, 205, 220, 255),
		"visor": (10, 12, 20, 255),
		"visor_g": (40, 50, 80, 255),
		"visor_h": (255, 220, 120, 255),
		"accent": (255, 190, 50, 255),
		"accent2": (220, 120, 30, 255),
		"metal": (140, 145, 160, 255),
		"metald": (60, 65, 85, 255),
		"patch": (255, 200, 60, 255),
		"patch2": (255, 255, 255, 255),
	},
}


def luma(r: int, g: int, b: int) -> float:
	return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def is_tealish(r: int, g: int, b: int) -> bool:
	# Original space accents: cyan/teal or blue-green HUD
	return g > r + 15 and g > b - 10 and g > 90 and b > 70


def is_visorish(r: int, g: int, b: int, a: int) -> bool:
	if a < 16:
		return False
	L = luma(r, g, b)
	return L < 0.28 and max(r, g, b) < 100


def is_dark_seam(r: int, g: int, b: int) -> bool:
	L = luma(r, g, b)
	return 0.12 < L < 0.38 and abs(r - g) < 40 and abs(g - b) < 40


def remap_pixel(r: int, g: int, b: int, a: int, pal: dict) -> tuple[int, int, int, int]:
	if a < 16:
		return T
	# Preserve near-black soles / deep panels as seams
	if is_visorish(r, g, b, a) and luma(r, g, b) < 0.22:
		# Keep slightly tinted visor
		return pal["visor"]
	if is_tealish(r, g, b):
		return pal["accent"] if g > 150 else pal["accent2"]
	L = luma(r, g, b)
	shell = pal["shell"]
	if L > 0.92:
		return shell[0]
	if L > 0.78:
		return shell[1]
	if L > 0.62:
		return shell[2]
	if L > 0.48:
		return shell[3]
	if L > 0.34:
		return shell[4]
	if L > 0.22:
		return shell[5]
	return shell[6]


def remap_layer(src: Image.Image, pal: dict) -> Image.Image:
	src = src.convert("RGBA")
	out = Image.new("RGBA", src.size, T)
	sp, op = src.load(), out.load()
	for y in range(src.height):
		for x in range(src.width):
			r, g, b, a = sp[x, y]
			op[x, y] = remap_pixel(r, g, b, a, pal)
	return out


def put(im, x, y, c):
	if 0 <= x < im.width and 0 <= y < im.height:
		im.putpixel((x, y), c)


def fill(im, x0, y0, x1, y1, c):
	for y in range(y0, y1 + 1):
		for x in range(x0, x1 + 1):
			put(im, x, y, c)


def hline(im, x0, x1, y, c):
	for x in range(x0, x1 + 1):
		put(im, x, y, c)


def vline(im, x, y0, y1, c):
	for y in range(y0, y1 + 1):
		put(im, x, y, c)


def opaque(im, x, y) -> bool:
	if not (0 <= x < im.width and 0 <= y < im.height):
		return False
	return im.getpixel((x, y))[3] > 16


def paint_if(im, x, y, c):
	if opaque(im, x, y):
		put(im, x, y, c)


def detail_thermal(l1: Image.Image, l2: Image.Image, pal: dict) -> None:
	# Heat fins on helmet sides + amber visor rim
	fill(l1, 8, 9, 15, 14, pal["visor"])
	put(l1, 9, 10, pal["visor_h"])
	put(l1, 10, 10, pal["accent"])
	hline(l1, 8, 15, 8, pal["accent2"])
	hline(l1, 8, 15, 15, pal["seam"])
	# side heat vents
	for y in (10, 12):
		put(l1, 7, y, pal["accent"])
		put(l1, 16, y, pal["accent"])
	# chest heat exchanger
	fill(l1, 22, 22, 25, 24, pal["metald"])
	put(l1, 22, 22, pal["accent"])
	put(l1, 23, 22, pal["accent2"])
	put(l1, 24, 23, pal["visor_h"])
	# back radiator fins
	fill(l1, 33, 21, 35, 29, pal["metal"])
	fill(l1, 36, 21, 38, 29, pal["metal"])
	vline(l1, 34, 22, 28, pal["accent"])
	vline(l1, 37, 22, 28, pal["accent2"])
	# shoulder heat patch
	fill(l1, 40, 22, 43, 25, pal["patch"])
	put(l1, 41, 23, pal["patch2"])
	# boots glow
	hline(l1, 0, 15, 26, pal["accent"])
	fill(l1, 0, 28, 15, 31, pal["seam"])
	# legs
	for y in (20, 24, 28):
		hline(l2, 0, 15, y, pal["seam"])
	fill(l2, 4, 24, 7, 27, pal["metal"])
	put(l2, 5, 25, pal["accent"])
	hline(l2, 16, 39, 21, pal["accent2"])


def detail_acid(l1: Image.Image, l2: Image.Image, pal: dict) -> None:
	fill(l1, 8, 9, 15, 14, pal["visor"])
	put(l1, 9, 10, pal["visor_h"])
	put(l1, 14, 13, pal["visor_g"])
	hline(l1, 8, 15, 15, pal["accent"])
	# hazmat cheek filters
	fill(l1, 4, 11, 6, 13, pal["metal"])
	fill(l1, 17, 11, 19, 13, pal["metal"])
	put(l1, 5, 12, pal["accent"])
	put(l1, 18, 12, pal["accent"])
	# biohazard chest
	fill(l1, 22, 22, 25, 25, pal["metald"])
	put(l1, 23, 23, pal["accent"])
	put(l1, 24, 24, pal["accent2"])
	# back chemical tanks (green)
	fill(l1, 33, 21, 35, 29, pal["patch"])
	fill(l1, 36, 21, 38, 29, pal["patch2"])
	hline(l1, 33, 38, 28, pal["seam"])
	fill(l1, 40, 22, 43, 25, pal["accent"])
	hline(l1, 0, 15, 26, pal["accent"])
	fill(l1, 0, 28, 15, 31, pal["seam"])
	for y in (20, 24, 28):
		hline(l2, 0, 15, y, pal["seam"])
	hline(l2, 16, 39, 21, pal["accent"])


def detail_cryo(l1: Image.Image, l2: Image.Image, pal: dict) -> None:
	fill(l1, 8, 9, 15, 14, pal["visor"])
	fill(l1, 9, 9, 14, 9, pal["visor_g"])
	put(l1, 9, 10, pal["visor_h"])
	put(l1, 10, 10, pal["accent"])
	# frost rim
	hline(l1, 8, 15, 8, pal["accent"])
	hline(l1, 8, 15, 15, pal["seam"])
	put(l1, 7, 11, pal["accent"])
	put(l1, 16, 11, pal["accent"])
	# ice crystal chest panel
	fill(l1, 22, 22, 25, 24, pal["metald"])
	put(l1, 22, 22, pal["accent"])
	put(l1, 23, 23, pal["visor_h"])
	put(l1, 24, 22, pal["accent2"])
	# twin cryo tanks
	fill(l1, 33, 21, 35, 29, pal["metal"])
	fill(l1, 36, 21, 38, 29, pal["metal"])
	vline(l1, 34, 23, 27, pal["accent"])
	vline(l1, 37, 23, 27, pal["accent"])
	fill(l1, 40, 22, 43, 25, pal["patch"])
	put(l1, 41, 23, pal["patch2"])
	hline(l1, 0, 15, 26, pal["accent"])
	fill(l1, 0, 28, 15, 31, pal["seam"])
	for y in (20, 24, 28):
		hline(l2, 0, 15, y, pal["seam"])
	fill(l2, 4, 24, 7, 27, pal["metal"])
	put(l2, 5, 25, pal["accent"])
	hline(l2, 16, 39, 21, pal["accent"])


def detail_flight(l1: Image.Image, l2: Image.Image, pal: dict) -> None:
	fill(l1, 8, 9, 15, 14, pal["visor"])
	put(l1, 9, 10, pal["visor_h"])
	put(l1, 10, 10, pal["accent"])
	hline(l1, 8, 15, 8, pal["seam"])
	hline(l1, 8, 15, 15, pal["accent"])
	# HUD lights
	put(l1, 7, 11, pal["accent"])
	put(l1, 16, 11, pal["accent2"])
	# cockpit chest strip
	fill(l1, 22, 22, 25, 24, pal["metald"])
	hline(l1, 22, 25, 22, pal["accent"])
	hline(l1, 22, 25, 24, pal["accent2"])
	# jetpack thrusters (back) — wide gold nozzles
	fill(l1, 33, 20, 38, 26, pal["metal"])
	fill(l1, 34, 27, 35, 30, pal["accent"])
	fill(l1, 36, 27, 37, 30, pal["accent2"])
	put(l1, 34, 30, pal["visor_h"])
	put(l1, 37, 30, pal["visor_h"])
	# wing / rank patch
	fill(l1, 40, 22, 43, 25, pal["patch"])
	put(l1, 41, 23, pal["patch2"])
	hline(l1, 0, 15, 26, pal["accent"])
	fill(l1, 0, 28, 15, 31, pal["seam"])
	for y in (20, 24, 28):
		hline(l2, 0, 15, y, pal["seam"])
	hline(l2, 16, 39, 21, pal["accent"])
	fill(l2, 4, 24, 7, 27, pal["metal"])
	put(l2, 5, 25, pal["accent"])


DETAILS = {
	"thermal": detail_thermal,
	"acid": detail_acid,
	"cryo": detail_cryo,
	"flight": detail_flight,
}


def make_arms(pal: dict) -> Image.Image:
	im = Image.new("RGBA", (64, 64), T)
	base = pal["shell"][1]
	for ox in (8, 40):
		fill(im, ox, 8, ox + 15, 39, base)
		hline(im, ox, ox + 15, 8, pal["shell"][0])
		hline(im, ox, ox + 15, 9, pal["shell"][0])
		for y in (14, 22, 30):
			hline(im, ox, ox + 15, y, pal["seam"])
			hline(im, ox, ox + 15, y + 1, pal["shell"][4])
		fill(im, ox + 4, 16, ox + 11, 19, pal["patch"])
		put(im, ox + 6, 17, pal["patch2"])
		put(im, ox + 7, 18, pal["accent"])
		hline(im, ox, ox + 15, 34, pal["accent2"])
		fill(im, ox, 36, ox + 15, 39, pal["seam"])
	return im


def px(im, rows, pal_map, ox=0, oy=0):
	for y, row in enumerate(rows):
		for x, ch in enumerate(row):
			c = pal_map.get(ch, T)
			if c[3]:
				put(im, ox + x, oy + y, c)


def item_pal(pal: dict) -> dict:
	s = pal["shell"]
	return {
		".": T,
		"W": s[0],
		"w": s[1],
		"g": s[2],
		"d": s[3],
		"m": s[4],
		"p": s[5],
		"P": pal["seam"],
		"D": pal["seam"],
		"B": pal["metald"],
		"v": pal["visor"],
		"V": pal["visor_g"],
		"h": pal["visor_h"],
		"t": pal["accent"],
		"T": pal["accent2"],
		"e": pal["patch"],
		"n": pal["patch2"],
		"M": pal["metal"],
		"k": pal["metald"],
	}


def item_helmet(pal: dict) -> Image.Image:
	im = Image.new("RGBA", (16, 16), T)
	px(
		im,
		[
			"....DppPPppD....",
			"...DpwwWWWWwpD..",
			"..DpWWWWWWWWwpD.",
			".DpWWWWWWWWWWwpD",
			".pwWWvvvvvvWWWpD",
			"tpwWVvhVVvvVWWpt",
			"TpwWVvVVVVVvWWpT",
			".pwWVvvvvvvvWWpD",
			".pwWWvvvvvvWWWpD",
			".DpWVVVVVVVVWpD.",
			"..DpwwgggggwpD..",
			"...DppMMMMppD...",
			"....DkktTkkD....",
			".....DttttD.....",
			"......DPPD......",
			"................",
		],
		item_pal(pal),
	)
	return im


def item_chest(pal: dict) -> Image.Image:
	im = Image.new("RGBA", (16, 16), T)
	px(
		im,
		[
			"................",
			".WWWD......DWWW.",
			".wWwP......PwWw.",
			".wWwDWWWWWWDWWw.",
			".DwWWWWWWWWWWwD.",
			".DwWWkkkkkkWWwD.",
			"MDwWWkthhtkWWwDM",
			"MDwWWWkttkWWWwDM",
			"MDpWWWWWWWWWWpDM",
			".DpPWttTTttWPpD.",
			".DpPWWWWWWWWPpD.",
			".DppWWggggWWppD.",
			".DpPMMMMMMMMPpD.",
			"..DPPPPPPPPPPD..",
			"...DBB....BBD...",
			"................",
		],
		item_pal(pal),
	)
	return im


def item_legs(pal: dict) -> Image.Image:
	im = Image.new("RGBA", (16, 16), T)
	px(
		im,
		[
			"..DMMMMMMMMMMD..",
			"..DktttttTTtkD..",
			"..DPPPPPPPPPPD..",
			".DwWwD....DwWwD.",
			".DwWWD....DWWWD.",
			".DwWwD....DwWwD.",
			".DwgwD....DwgwD.",
			".DwkwD....DwkwD.",
			".DwktD....DtwkD.",
			".DwkwD....DwkwD.",
			".DwgwD....DwgwD.",
			".DpPpD....DpPpD.",
			".DPPPD....DPPPD.",
			".DBBBD....DBBBD.",
			"..DDD......DDD..",
			"................",
		],
		item_pal(pal),
	)
	return im


def item_boots(pal: dict) -> Image.Image:
	im = Image.new("RGBA", (16, 16), T)
	px(
		im,
		[
			"................",
			"................",
			"...Ww......wW...",
			"..DwWw....wWwD..",
			".DwWWWw..wWWWwD.",
			".DwWtWw..wWtWwD.",
			".Dwwwww..wwwwwD.",
			".DggtgD..DggtgD.",
			".DMMMMD..DMMMMD.",
			"DpPPPPd..dPPPPpD",
			"DPPPPPD..DPPPPPD",
			"DBBBBBD..DBBBBBD",
			".DBBBD....DBBBD.",
			"..DDD......DDD..",
			"................",
			"................",
		],
		item_pal(pal),
	)
	return im


ITEM_NAMES = {
	"thermal": ("thermal_helmet", "thermal_chestplate", "thermal_leggings", "thermal_boots"),
	"acid": ("acid_helmet", "acid_chestplate", "acid_leggings", "acid_boots"),
	"cryo": ("cryo_helmet", "cryo_chestplate", "cryo_leggings", "cryo_boots"),
	"flight": ("flight_helmet", "flight_chestplate", "flight_leggings", "flight_boots"),
}


def main() -> None:
	if not SPACE1.exists() or not SPACE2.exists():
		raise SystemExit(f"Missing base space layers: {SPACE1} / {SPACE2}")

	OUT_ITEM.mkdir(parents=True, exist_ok=True)
	OUT_ARMOR.mkdir(parents=True, exist_ok=True)
	base1 = Image.open(SPACE1)
	base2 = Image.open(SPACE2)

	for name, pal in SUITS.items():
		l1 = remap_layer(base1, pal)
		l2 = remap_layer(base2, pal)
		DETAILS[name](l1, l2, pal)
		l1.save(OUT_ARMOR / f"{name}_layer_1.png")
		l2.save(OUT_ARMOR / f"{name}_layer_2.png")
		make_arms(pal).save(OUT_ARMOR / f"{name}_suit_arms.png")

		h, c, legs, b = ITEM_NAMES[name]
		item_helmet(pal).save(OUT_ITEM / f"{h}.png")
		item_chest(pal).save(OUT_ITEM / f"{c}.png")
		item_legs(pal).save(OUT_ITEM / f"{legs}.png")
		item_boots(pal).save(OUT_ITEM / f"{b}.png")
		print(f"OK {name}")

	print("Done — space_* untouched")


if __name__ == "__main__":
	main()

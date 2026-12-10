"""Galactic-map destination icons for ALL Sol moons + Phobos/Deimos + asteroid belt.

House style: opaque 16x16 v3d_bevel cubes (hand grid + soft grain + diagonal light + 1px bevel).
Stars are intentionally NOT touched.
"""
from __future__ import annotations

from pathlib import Path
import random

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parent
GUI = Path(r"d:\Galacticube\src\main\resources\assets\galacticube\textures\gui")
SIZE = 16


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def hue_shade(c, factor, cool=(0.88, 1.02, 0.90), warm=(242, 232, 210)):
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
		clamp(g + (warm[1] - g) * t * 0.45),
		clamp(b + (warm[2] - b) * t * 0.36),
	)


def render(grid, pal, *, seed=1, amp=8, cool=(0.88, 1.02, 0.90), warm=(242, 232, 210)):
	assert len(grid) == SIZE
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(grid):
		assert len(row) == SIZE, f"row {y}: {len(row)} {row}"
		for x, ch in enumerate(row):
			base = pal[ch]
			n = rnd.randint(-amp, amp)
			c = (clamp(base[0] + n), clamp(base[1] + int(n * 0.88)), clamp(base[2] + int(n * 0.82)))
			s = (x + y) / 30.0
			c = hue_shade(c, 1.15 - 0.35 * s, cool=cool, warm=warm)
			if x == 0 or y == 0:
				c = hue_shade(c, 1.16, cool=cool, warm=warm)
			elif x == SIZE - 1 or y == SIZE - 1:
				c = hue_shade(c, 0.77, cool=cool, warm=warm)
			px[x, y] = (*c, 255)
	return img


# Unique hand layouts — body identity, no white polar bars, no circle masks.
MOONS = {
	# Io — sulfur plains + dark lava vents
	"moon_io": {
		"seed": 3101, "amp": 9, "cool": (0.70, 0.95, 1.15), "warm": (255, 230, 140),
		"pal": {
			"0": (120, 70, 28),
			"1": (168, 110, 36),
			"2": (210, 150, 48),
			"3": (236, 188, 70),
			"4": (250, 220, 110),
			"5": (255, 236, 150),
			"l": (90, 40, 28),   # lava pocket
			"s": (255, 240, 160),  # bright sulfur
		},
		"grid": [
			"2334433223344322",
			"344s432213445433",
			"43ss3211l2345432",
			"332211ll12344322",
			"3221122112334322",
			"2211233322122332",
			"112234443321l222",
			"2233445544321122",
			"3344ss5443322122",
			"3444333221223343",
			"2332211ll1233443",
			"22211lll21233432",
			"2211222212334322",
			"322233321234s322",
			"4333443223343221",
			"3344332233432211",
		],
	},
	# Europa — icy blue with reddish-brown lineae
	"moon_europa": {
		"seed": 3102, "amp": 6, "cool": (0.95, 0.92, 0.78), "warm": (230, 245, 255),
		"pal": {
			"0": (140, 170, 190),
			"1": (168, 196, 214),
			"2": (190, 214, 228),
			"3": (210, 226, 236),
			"4": (228, 238, 244),
			"5": (238, 244, 248),
			"r": (150, 92, 70),   # linea
			"d": (118, 70, 55),
		},
		"grid": [
			"2344433223344322",
			"3443322r12344333",
			"433221rr21233443",
			"33221r2212233432",
			"3221122r11233432",
			"2211233r22122332",
			"1122344r33211222",
			"2233445r44321122",
			"3344554r43322122",
			"3444333r21223343",
			"2332211d11233443",
			"22211dd221233432",
			"2211222r12334322",
			"3222333r12344322",
			"4333443223343221",
			"3344332233432211",
		],
	},
	# Ganymede — slate blue-grey with dark maria patches
	"moon_ganymede": {
		"seed": 3103, "amp": 8, "cool": (0.92, 0.95, 0.85), "warm": (220, 228, 240),
		"pal": {
			"0": (70, 78, 102),
			"1": (92, 102, 128),
			"2": (114, 124, 148),
			"3": (136, 146, 168),
			"4": (158, 168, 186),
			"5": (176, 184, 200),
			"m": (52, 58, 78),  # mare
			"c": (170, 178, 196),
		},
		"grid": [
			"2334433223344322",
			"344mm22112344333",
			"43mm321012334443",
			"3mm2210012233432",
			"3221122112334322",
			"2211233322122332",
			"1122344433211222",
			"223344c544321122",
			"3344554433222122",
			"3444333221223343",
			"233221mm12334443",
			"22211mmm21233432",
			"2211222212334322",
			"3222333212344322",
			"4333443223343221",
			"3344332233432211",
		],
	},
	# Callisto — dark cratered charcoal
	"moon_callisto": {
		"seed": 3104, "amp": 9, "cool": (0.90, 0.95, 1.05), "warm": (210, 205, 195),
		"pal": {
			"0": (40, 42, 54),
			"1": (56, 58, 72),
			"2": (72, 74, 88),
			"3": (90, 92, 106),
			"4": (110, 112, 124),
			"c": (32, 34, 44),
			"r": (128, 122, 110),  # bright ejecta rim
		},
		"grid": [
			"1223322112233211",
			"2332211cc1223322",
			"32211cccc1122332",
			"2211ccc221122321",
			"2111222112233211",
			"1122332211222112",
			"223344r332211221",
			"23344rr432112211",
			"2344333221122321",
			"2332211cc1223322",
			"22211cccc1122332",
			"2211ccc221123321",
			"2111222112233211",
			"1222332212233211",
			"2233321122332110",
			"1223211122321100",
		],
	},
	# Titan — thick orange organic haze + darker dunes
	"moon_titan": {
		"seed": 3105, "amp": 7, "cool": (0.78, 0.95, 1.12), "warm": (255, 210, 140),
		"pal": {
			"0": (88, 60, 36),
			"1": (118, 84, 48),
			"2": (148, 110, 62),
			"3": (176, 136, 78),
			"4": (200, 160, 96),
			"5": (220, 184, 118),
			"d": (70, 48, 30),  # dune / lake
		},
		"grid": [
			"3344554433445544",
			"4455554444555544",
			"4555443344555433",
			"344433dd33444322",
			"23332dd112233211",
			"3344432233444322",
			"4455543344555433",
			"5555444455555444",
			"4555443344555433",
			"344433dd33444322",
			"23332dd112233211",
			"3344432233444322",
			"4455543344555433",
			"5555444455554433",
			"4444333344443322",
			"3333222233332211",
		],
	},
	# Enceladus — bright frost + tiger-stripe fissures
	"moon_enceladus": {
		"seed": 3106, "amp": 5, "cool": (0.96, 0.92, 0.80), "warm": (245, 250, 255),
		"pal": {
			"0": (160, 176, 190),
			"1": (184, 196, 208),
			"2": (204, 214, 222),
			"3": (220, 228, 234),
			"4": (236, 242, 246),
			"5": (244, 248, 250),
			"f": (110, 140, 170),  # fissure
			"b": (90, 120, 150),
		},
		"grid": [
			"3344554433445544",
			"4455554444555544",
			"45554f4334455433",
			"3444ff3223344322",
			"2333f21122332111",
			"3344432233444322",
			"44555f4334455433",
			"5555ff4445555444",
			"45554f4334455433",
			"3444b33223344322",
			"2333211122332111",
			"3344432233444322",
			"4455543344555433",
			"5555444455554433",
			"4444333344443322",
			"3333222233332211",
		],
	},
	# Rhea — pale icy grey, soft crater rings
	"moon_rhea": {
		"seed": 3107, "amp": 6, "cool": (0.94, 0.94, 0.88), "warm": (235, 240, 248),
		"pal": {
			"0": (140, 146, 158),
			"1": (164, 170, 182),
			"2": (184, 190, 200),
			"3": (202, 208, 216),
			"4": (218, 222, 228),
			"5": (230, 234, 238),
			"c": (120, 126, 140),
		},
		"grid": [
			"2334433223344322",
			"3443322112344333",
			"433221cc12334443",
			"33221ccc21233432",
			"3221122211233432",
			"2211233322122332",
			"1122344433211222",
			"2233445544321122",
			"3344554433222122",
			"3444333221223343",
			"233221cc12334443",
			"22211ccc21233432",
			"2211222212334322",
			"3222333212344322",
			"4333443223343221",
			"3344332233432211",
		],
	},
	# Iapetus — classic two-tone: dark leading / bright trailing
	"moon_iapetus": {
		"seed": 3108, "amp": 7, "cool": (0.92, 0.95, 1.00), "warm": (240, 238, 230),
		"pal": {
			"d": (48, 44, 42),
			"e": (68, 62, 58),
			"f": (88, 80, 74),
			"a": (170, 178, 186),
			"b": (196, 204, 212),
			"c": (218, 224, 230),
			"r": (120, 100, 80),  # ridge contact
		},
		"grid": [
			"deeffraabbbcccba",
			"eeffrraabbcccbaa",
			"effrrraabbccbaaa",
			"ffrrrraabbccbaaa",
			"effrrraabbcccbaa",
			"deeffraabbbcccba",
			"ddeefraabbcccbaa",
			"deeffraabbccbaaa",
			"eeffrraabbcccbaa",
			"effrrraabbbcccba",
			"ffrrrraabbcccbaa",
			"effrrraabbccbaaa",
			"deeffraabbcccbaa",
			"ddeefraabbbcccba",
			"cdeefraabbcccbaa",
			"bcdeeraabbccbaaa",
		],
	},
	# Miranda — pale grey with chevron cliff groove
	"moon_miranda": {
		"seed": 3109, "amp": 7, "cool": (0.93, 0.95, 0.90), "warm": (230, 235, 245),
		"pal": {
			"0": (78, 82, 98),
			"1": (100, 104, 118),
			"2": (120, 124, 136),
			"3": (142, 146, 156),
			"4": (164, 168, 176),
			"5": (180, 184, 190),
			"g": (58, 62, 78),  # groove / cliff
		},
		"grid": [
			"2334433223344322",
			"3443322112344333",
			"4332211122334443",
			"332211gg12233432",
			"32211ggg11233432",
			"2211gggg22122332",
			"1122gg4433211222",
			"2233g45544321122",
			"3344554433222122",
			"3444333221223343",
			"233221gg12334443",
			"22211ggg21233432",
			"2211222212334322",
			"3222333212344322",
			"4333443223343221",
			"3344332233432211",
		],
	},
	# Ariel — light blue-grey icy canyons
	"moon_ariel": {
		"seed": 3110, "amp": 6, "cool": (0.95, 0.92, 0.82), "warm": (235, 245, 255),
		"pal": {
			"0": (150, 168, 186),
			"1": (172, 190, 206),
			"2": (190, 208, 222),
			"3": (208, 222, 232),
			"4": (224, 234, 242),
			"5": (236, 242, 248),
			"v": (120, 140, 165),  # canyon
		},
		"grid": [
			"3344554433445544",
			"4455554444555544",
			"45554vv334455433",
			"3444vvv223344322",
			"2333vv1122332111",
			"3344432233444322",
			"4455543344555433",
			"5555444455555444",
			"45554vv334455433",
			"3444vvv223344322",
			"2333v21122332111",
			"3344432233444322",
			"4455543344555433",
			"5555444455554433",
			"4444333344443322",
			"3333222233332211",
		],
	},
	# Umbriel — very dark charcoal moon
	"moon_umbriel": {
		"seed": 3111, "amp": 8, "cool": (0.90, 0.95, 1.08), "warm": (190, 195, 210),
		"pal": {
			"0": (40, 40, 52),
			"1": (56, 56, 68),
			"2": (72, 72, 86),
			"3": (90, 90, 104),
			"4": (108, 108, 122),
			"c": (30, 30, 40),
			"b": (140, 150, 170),  # bright crater Wunda-like
		},
		"grid": [
			"1223322112233211",
			"2332211cc1223322",
			"32211cccc1122332",
			"2211ccc221122321",
			"2111222112233211",
			"1122332211222112",
			"223344b332211221",
			"23344bb432112211",
			"2344333221122321",
			"2332211cc1223322",
			"22211cccc1122332",
			"2211ccc221123321",
			"2111222112233211",
			"1222332212233211",
			"2233321122332110",
			"1223211122321100",
		],
	},
	# Titania — cold blue-grey ice with faint fault
	"moon_titania": {
		"seed": 3112, "amp": 6, "cool": (0.95, 0.92, 0.80), "warm": (235, 245, 255),
		"pal": {
			"0": (148, 162, 180),
			"1": (168, 182, 198),
			"2": (188, 200, 214),
			"3": (206, 216, 226),
			"4": (222, 230, 238),
			"5": (234, 240, 246),
			"f": (118, 132, 155),
		},
		"grid": [
			"3344554433445544",
			"4455554444555544",
			"455544f344555433",
			"344433f223344322",
			"233322f122332111",
			"334443f233444322",
			"445554f344555433",
			"5555444455555444",
			"455544f344555433",
			"344433f223344322",
			"2333221122332111",
			"3344432233444322",
			"4455543344555433",
			"5555444455554433",
			"4444333344443322",
			"3333222233332211",
		],
	},
	# Oberon — darker purple-grey icy highland
	"moon_oberon": {
		"seed": 3113, "amp": 7, "cool": (0.92, 0.95, 0.88), "warm": (220, 225, 240),
		"pal": {
			"0": (48, 50, 70),
			"1": (66, 68, 90),
			"2": (84, 86, 108),
			"3": (104, 106, 128),
			"4": (126, 128, 148),
			"c": (36, 38, 56),
			"i": (160, 168, 190),
		},
		"grid": [
			"1223322112233211",
			"2332211cc1223322",
			"32211cccc1122332",
			"2211ccc221122321",
			"2111222112233211",
			"1122332211222112",
			"223344i332211221",
			"23344ii432112211",
			"2344333221122321",
			"2332211cc1223322",
			"22211cccc1122332",
			"2211ccc221123321",
			"2111222112233211",
			"1222332212233211",
			"2233321122332110",
			"1223211122321100",
		],
	},
	# Triton — pinkish cryovolcanic ice + dark cantaloupe terrain
	"moon_triton": {
		"seed": 3114, "amp": 7, "cool": (0.88, 0.98, 0.92), "warm": (255, 230, 235),
		"pal": {
			"0": (140, 150, 170),
			"1": (168, 178, 196),
			"2": (190, 200, 214),
			"3": (210, 218, 228),
			"4": (228, 232, 238),
			"5": (238, 240, 244),
			"p": (190, 150, 160),  # pink frost
			"k": (90, 85, 100),   # dark cantaloupe
		},
		"grid": [
			"2344pp3223344322",
			"344pp22112344333",
			"43pp321kk2334443",
			"3pp221kkk2233432",
			"3221122112334322",
			"2211233322122332",
			"1122344433211222",
			"2233445544321122",
			"3344pp4433222122",
			"344pp33221223343",
			"233221kk12334443",
			"22211kkk21233432",
			"2211222212334322",
			"322233321234pp22",
			"4333443223343221",
			"3344332233432211",
		],
	},
	# Nereid — irregular dark rocky grey
	"moon_nereid": {
		"seed": 3115, "amp": 9, "cool": (0.90, 0.95, 1.02), "warm": (220, 210, 200),
		"pal": {
			"0": (48, 46, 48),
			"1": (66, 62, 64),
			"2": (86, 80, 78),
			"3": (106, 98, 94),
			"4": (128, 118, 110),
			"c": (36, 34, 36),
		},
		"grid": [
			"1223322112233211",
			"2332211cc1223322",
			"32211cccc1122332",
			"2211ccc221122321",
			"2111222112233211",
			"1122332211222112",
			"2233443322112211",
			"2334444321122110",
			"2344333221122321",
			"2332211cc1223322",
			"22211cccc1122332",
			"2211ccc221123321",
			"2111222112233211",
			"1222332212233211",
			"2233321122332110",
			"1223211122321100",
		],
	},
	# Phobos — dusty potato brown-grey, stickney-like crater
	"phobos": {
		"seed": 3116, "amp": 9, "cool": (0.86, 0.98, 1.08), "warm": (230, 200, 170),
		"pal": {
			"0": (70, 58, 52),
			"1": (92, 76, 66),
			"2": (114, 94, 80),
			"3": (136, 112, 92),
			"4": (158, 132, 108),
			"5": (176, 148, 120),
			"c": (48, 40, 36),
			"r": (170, 140, 112),
		},
		"grid": [
			"2334433223344322",
			"3443322112344333",
			"433221ccc2334443",
			"33221cccc2233432",
			"32211ccc11233432",
			"2211233322122332",
			"1122344433211222",
			"223344r544321122",
			"3344554433222122",
			"3444333221223343",
			"2332211cc1233443",
			"22211cccc1233432",
			"2211222212334322",
			"3222333212344322",
			"4333443223343221",
			"3344332233432211",
		],
	},
	# Deimos — lighter dusty grey-brown
	"deimos": {
		"seed": 3117, "amp": 8, "cool": (0.88, 0.96, 1.05), "warm": (235, 220, 200),
		"pal": {
			"0": (78, 74, 80),
			"1": (98, 94, 100),
			"2": (118, 114, 120),
			"3": (138, 132, 136),
			"4": (158, 150, 148),
			"5": (176, 166, 160),
			"c": (60, 56, 62),
		},
		"grid": [
			"2334433223344322",
			"3443322112344333",
			"4332211cc2334443",
			"332211ccc2233432",
			"3221122211233432",
			"2211233322122332",
			"1122344433211222",
			"2233445544321122",
			"3344554433222122",
			"3444333221223343",
			"2332211cc1233443",
			"22211ccc21233432",
			"2211222212334322",
			"3222333212344322",
			"4333443223343221",
			"3344332233432211",
		],
	},
	# Asteroid belt — rocky rubble mosaic (still a square cube icon)
	"planet_asteroid_belt": {
		"seed": 3118, "amp": 10, "cool": (0.90, 0.95, 1.05), "warm": (230, 220, 200),
		"pal": {
			"0": (58, 60, 72),
			"1": (78, 80, 92),
			"2": (98, 100, 112),
			"3": (120, 118, 126),
			"4": (142, 136, 130),
			"5": (164, 154, 140),
			"c": (42, 44, 54),
		},
		"grid": [
			"2345432123443223",
			"344c320123432234",
			"2332211222221012",
			"1212345543112221",
			"2344345432234543",
			"3443233221244432",
			"2221101122332210",
			"1123454321122322",
			"2344544332345432",
			"3443322221234321",
			"2211012210122212",
			"1223443223454323",
			"2345432123443212",
			"3444321123432234",
			"2332211223322123",
			"1221234554322343",
		],
	},
}


def preview_family(results: dict[str, Image.Image]):
	keys = list(results.keys())
	tile, gap, cols = 80, 10, 6
	rows = (len(keys) + cols - 1) // cols
	w = cols * (tile + gap) + gap
	h = rows * (tile + gap + 16) + gap + 28
	sheet = Image.new("RGB", (w, h), (10, 12, 20))
	dr = ImageDraw.Draw(sheet)
	dr.text((gap, 8), "Moons + Phobos/Deimos + Asteroid — v3d_bevel (stars excluded)", fill=(210, 220, 235))
	for i, key in enumerate(keys):
		im = results[key]
		x = gap + (i % cols) * (tile + gap)
		y = 28 + gap + (i // cols) * (tile + gap + 16)
		sheet.paste(im.resize((tile, tile), Image.NEAREST), (x, y))
		dr.rectangle([x - 1, y - 1, x + tile, y + tile], outline=(48, 56, 78))
		label = key.replace("moon_", "").replace("planet_", "")
		dr.text((x, y + tile + 2), label[:14], fill=(230, 235, 245))
	sheet.save(OUT / "_family_preview.png")


def before_after_sheet(results: dict[str, Image.Image]):
	"""Compare old deployed icons vs new drafts side-by-side."""
	keys = list(results.keys())
	tile, gap, cols = 64, 8, 6
	# each entry takes 2 tiles (old|new) + label
	rows = (len(keys) + cols - 1) // cols
	cell_w = tile * 2 + 6
	w = cols * (cell_w + gap) + gap
	h = rows * (tile + gap + 16) + gap + 28
	sheet = Image.new("RGB", (w, h), (10, 12, 20))
	dr = ImageDraw.Draw(sheet)
	dr.text((gap, 8), "BEFORE (old noise) | AFTER (v3d_bevel)", fill=(210, 220, 235))
	for i, key in enumerate(keys):
		fn = f"{key}.png"
		old_path = GUI / fn
		x0 = gap + (i % cols) * (cell_w + gap)
		y0 = 28 + gap + (i // cols) * (tile + gap + 16)
		if old_path.exists():
			old = Image.open(old_path).convert("RGBA").resize((tile, tile), Image.NEAREST)
			sheet.paste(old, (x0, y0))
		sheet.paste(results[key].resize((tile, tile), Image.NEAREST), (x0 + tile + 6, y0))
		dr.text((x0, y0 + tile + 2), key.replace("moon_", "")[:16], fill=(230, 235, 245))
	sheet.save(OUT / "_before_after.png")


def main():
	OUT.mkdir(parents=True, exist_ok=True)
	results: dict[str, Image.Image] = {}
	for key, cfg in MOONS.items():
		img = render(
			cfg["grid"],
			cfg["pal"],
			seed=cfg["seed"],
			amp=cfg["amp"],
			cool=cfg["cool"],
			warm=cfg["warm"],
		)
		assert img.size == (16, 16)
		for y in range(16):
			for x in range(16):
				assert img.getpixel((x, y))[3] == 255
		img.save(OUT / f"{key}.png")
		results[key] = img
		print("wrote", key)

	preview_family(results)
	before_after_sheet(results)
	print(f"wrote {len(results)} moon/asteroid GUI icons -> {OUT}")


if __name__ == "__main__":
	main()

#!/usr/bin/env python3
"""
Galacticube block textures from hand-authored 16x16 pixel templates.

Templates are explicit pixel maps (not noise / strata loops / Ad Astra PNG copies).
Worlds only remapped by luminance onto a short planet palette.
"""
from __future__ import annotations

import hashlib
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
BLOCK = ROOT / "src/main/resources/assets/galacticube/textures/block"

SKIP = {
	"martian_shrub",
	"crude_oil_still",
	"crude_oil_flow",
	"mars_base_window",
	"rocket_window",
}

# Digit = palette index (0=dark … max=bright). Letters a–f also allowed.
TEMPLATES: dict[str, tuple[str, ...]] = {
	# Dust / sand — speckled grit, uneven pockets
	"dust_a": (
		"2232321223232212",
		"3221233212213232",
		"2123221322321223",
		"3231212232132231",
		"1223232212321322",
		"2312213231223212",
		"3221322123232213",
		"2132231232213232",
		"3221233212321223",
		"1232321223213231",
		"2321223231221322",
		"3213232212323212",
		"1223212322132232",
		"2331221323221231",
		"2123232212313223",
		"3212213232212321",
	),
	"dust_b": (
		"2321223212232132",
		"1233212232123221",
		"3212231323212232",
		"2123223212231232",
		"3231221322322131",
		"1223213231223223",
		"2312321223212231",
		"3221233212232132",
		"2132231221323221",
		"3212213232212323",
		"1223232212321232",
		"2331221323213221",
		"2123213231222323",
		"3212232123231221",
		"1232321221323213",
		"2321223212232132",
	),
	# Stone — beds + chips + thin cracks (hand layout)
	"stone_a": (
		"3444333344443334",
		"4333444433334443",
		"2221222122212221",
		"4555555455554555",
		"5444555554445554",
		"3332333233323332",
		"4555455554555554",
		"1110111011101110",
		"3444344443444334",
		"4333443334443343",
		"2222122212221222",
		"5554555555445555",
		"0111011101110111",
		"3444433344443334",
		"4333344443334443",
		"2221222122212221",
	),
	"stone_b": (
		"4333443343344333",
		"1110111011110110",
		"5554555455554555",
		"3444344433444344",
		"2221222212221222",
		"4555554555545555",
		"0111011110110111",
		"3444334443344433",
		"5555455554555554",
		"2222122212222122",
		"4333443344334433",
		"1110111011101110",
		"4555545555455554",
		"3444433444344434",
		"2221222122212221",
		"5554555554555554",
	),
	"stone_c": (
		"5554555445554555",
		"3444334433443344",
		"0111011101110111",
		"2221222212212221",
		"4555554555554555",
		"3444344434443344",
		"1110111011110110",
		"5555455554555554",
		"2222122212221222",
		"4333443344334433",
		"4555545555455555",
		"0111011110110111",
		"3444433444344434",
		"5554555554555445",
		"2221222122212221",
		"4333443344333443",
	),
	# Cobble — irregular stones
	"cobble": (
		"2110211321102113",
		"1001344010344001",
		"1134002113400211",
		"0340221034022103",
		"3402110340211034",
		"1023440102344010",
		"2130013213001321",
		"0013441001344100",
		"1340021134002113",
		"3402210340221034",
		"0211034021103402",
		"2344010234401023",
		"0013213001321300",
		"1344100134410013",
		"4002113400211340",
		"2210340221034022",
	),
	# Bricks — handmade courses
	"bricks": (
		"4555545555455554",
		"4555545555455554",
		"4555545555455554",
		"0000000000000000",
		"5545555455554555",
		"5545555455554555",
		"5545555455554555",
		"0000000000000000",
		"4555545555455554",
		"4555545555455554",
		"4555545555455554",
		"0000000000000000",
		"5545555455554555",
		"5545555455554555",
		"5545555455554555",
		"0000000000000000",
	),
	# Ice — crystalline chips
	"ice": (
		"2232122321223212",
		"2124541212454121",
		"2321223212232123",
		"1212454121245412",
		"2232122321223212",
		"2454121245412124",
		"3212232122321223",
		"4121245412124541",
		"2232122321223212",
		"1245412124541212",
		"2321223212232123",
		"5412124541212454",
		"2232122321223212",
		"2124541212454121",
		"3212232122321223",
		"1212454121245412",
	),
	# Basalt columns
	"basalt": (
		"0112233011223301",
		"0112233011223301",
		"0112233011223301",
		"0000000000000000",
		"2233011223301122",
		"2233011223301122",
		"2233011223301122",
		"0000000000000000",
		"0112233011223301",
		"0112233011223301",
		"0112233011223301",
		"0000000000000000",
		"2233011223301122",
		"2233011223301122",
		"2233011223301122",
		"0000000000000000",
	),
	# Metal plate — original ribbed hull
	"plate": (
		"5666655556666555",
		"6011161160111611",
		"6155561161555611",
		"6155561161555611",
		"6155561161555611",
		"6111161161111611",
		"5555555555555555",
		"0000000000000000",
		"5555666655556666",
		"6111601116111601",
		"6111561561115615",
		"6111561561115615",
		"6111561561115615",
		"6111611116111611",
		"5555555555555555",
		"0000000000000000",
	),
	# Desh-like framed panel (original)
	"panel": (
		"6666666666666665",
		"6444444444444455",
		"6433333333333455",
		"6432121212123455",
		"6431212121213455",
		"6432121212123455",
		"6431212121213455",
		"6432121212123455",
		"6431212121213455",
		"6432121212123455",
		"6431212121213455",
		"6433333333333455",
		"6444444444444455",
		"6555555555555555",
		"5555555555555554",
		"4444444444444444",
	),
	# Chiseled — diamond inset
	"chisel": (
		"6666555555556666",
		"6555444444455556",
		"6544333333344556",
		"6543222222234556",
		"6543214441234556",
		"6543214a41234556",
		"6543214441234556",
		"6543222222234556",
		"6544333333344556",
		"6555444444455556",
		"6666555555556666",
		"5555555555555555",
		"4444444444444444",
		"3333333333333333",
		"2222222222222222",
		"1111111111111111",
	),
	# Pillar flutes
	"pillar": (
		"6666555566665555",
		"6151561561515615",
		"6151561561515615",
		"6151561561515615",
		"6151561561515615",
		"6151561561515615",
		"6151561561515615",
		"6151561561515615",
		"6151561561515615",
		"6151561561515615",
		"6151561561515615",
		"6151561561515615",
		"6151561561515615",
		"6151561561515615",
		"5555444455554444",
		"4444333344443333",
	),
}

# Ore nugget masks drawn onto stone (1 = gem). Several unique shapes.
ORE_MASKS = [
	(
		"0000000000000000",
		"0000110000011000",
		"0001111000111100",
		"0000110000011000",
		"0000000000000000",
		"0011100000111000",
		"0111110001111100",
		"0011100000111000",
		"0000000000000000",
		"0000111000011100",
		"0001111100111110",
		"0000111000011100",
		"0000000000000000",
		"0011000000110000",
		"0111100001111000",
		"0011000000110000",
	),
	(
		"0000000000000000",
		"0000001110000000",
		"0000011111000000",
		"0000001110000000",
		"0111000000011100",
		"1111100000111110",
		"0111000000011100",
		"0000000000000000",
		"0000111000011100",
		"0001111100111110",
		"0000111000011100",
		"0000000000000000",
		"0011100000000000",
		"0111110000000000",
		"0011100000111000",
		"0000000000011100",
	),
	(
		"0001100000110000",
		"0011110001111000",
		"0001100000110000",
		"0000000000000000",
		"0000011000001100",
		"0000111100011110",
		"0000011000001100",
		"0110000001100000",
		"1111000011110000",
		"0110000001100000",
		"0000000000000000",
		"0000110000011000",
		"0001111000111100",
		"0000110000011000",
		"0000001100000110",
		"0000011110001111",
	),
]

PLANETS = {
	"mars": (196, 118, 74),
	"lunar": (92, 104, 106),
	"moon": (86, 96, 100),
	"venus": (196, 148, 74),
	"mercury": (120, 114, 108),
	"io": (204, 168, 52),
	"europa": (190, 210, 226),
	"ganymede": (132, 126, 116),
	"callisto": (96, 88, 82),
	"titan": (168, 114, 58),
	"enceladus": (214, 226, 234),
	"rhea": (168, 172, 178),
	"iapetus": (88, 86, 84),
	"phobos": (146, 108, 82),
	"deimos": (132, 112, 92),
	"miranda": (140, 150, 158),
	"ariel": (176, 188, 198),
	"umbriel": (72, 74, 82),
	"titania": (160, 168, 178),
	"oberon": (118, 110, 102),
	"triton": (168, 156, 180),
	"nereid": (108, 116, 132),
	"pluto": (178, 162, 146),
	"ceres": (148, 144, 134),
	"asteroid": (112, 106, 98),
	"barnard_b": (146, 82, 58),
	"barnard_c": (116, 74, 60),
	"barnard_d": (92, 68, 70),
	"proxima_b": (164, 70, 56),
	"proxima_c": (96, 70, 86),
	"proxima_d": (136, 62, 46),
	"alpha_centauri_a_b": (170, 126, 90),
	"alpha_centauri_a_c": (108, 146, 164),
	"alpha_centauri_a_d": (162, 112, 140),
	"alpha_centauri_b_b": (150, 80, 76),
	"alpha_centauri_b_c": (104, 126, 96),
	"kepler_22b": (70, 122, 146),
	"kepler_138b": (170, 144, 102),
	"kepler_138c": (86, 134, 118),
	"kepler_138d": (116, 104, 146),
	"k2_18b": (82, 114, 154),
	"k2_18c": (134, 108, 146),
	"k2v_b": (150, 130, 106),
	"k2v_c": (114, 134, 104),
	"k2v_d": (96, 106, 136),
	"gj_1214b": (74, 124, 130),
	"toi_1452b": (68, 110, 150),
	"deedee": (68, 62, 76),
	"chevron": (124, 146, 166),
	"cassini": (68, 66, 70),
	"solar": (186, 164, 86),
	"plume": (196, 204, 208),
	"nickel": (158, 166, 146),
	"titanium": (170, 178, 188),
	"uranium": (104, 134, 86),
}

GEMS = {
	"iron": [(120, 86, 58), (168, 118, 78), (214, 168, 124), (236, 204, 170)],
	"nickel": [(90, 110, 78), (140, 164, 120), (186, 204, 160), (214, 226, 190)],
	"titanium": [(110, 124, 138), (160, 176, 190), (206, 216, 226), (232, 238, 244)],
	"uranium": [(48, 90, 40), (78, 150, 58), (120, 196, 72), (168, 224, 110)],
	"salt": [(180, 176, 164), (214, 210, 198), (236, 234, 224), (250, 248, 240)],
	"turquoise": [(24, 90, 88), (36, 140, 132), (64, 186, 174), (140, 224, 214)],
	"crystal": [(120, 160, 190), (170, 206, 226), (214, 232, 244), (246, 250, 255)],
	"regolith": [(90, 64, 48), (140, 100, 72), (180, 140, 104), (214, 180, 146)],
}


def clamp(v):
	return max(0, min(255, int(round(v))))


def shade(c, f):
	return (clamp(c[0] * f), clamp(c[1] * f), clamp(c[2] * f))


def seed_of(name: str) -> int:
	return int(hashlib.md5(name.encode()).hexdigest()[:8], 16)


def pal(base, n, lo=0.62, hi=1.22):
	return [shade(base, lo + (hi - lo) * i / max(1, n - 1)) for i in range(n)]


def idx(ch: str) -> int:
	if ch.isdigit():
		return int(ch)
	return 10 + ord(ch.lower()) - ord("a")


def paint(template: tuple[str, ...], colors: list[tuple[int, int, int]]) -> Image.Image:
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
	px = img.load()
	n = len(colors)
	for y, row in enumerate(template):
		for x, ch in enumerate(row):
			i = min(n - 1, idx(ch))
			px[x, y] = (*colors[i], 255)
	return img


def pick_tpl(kind: str, name: str) -> tuple[str, ...]:
	if kind == "dust":
		return TEMPLATES["dust_a" if seed_of(name) % 2 == 0 else "dust_b"]
	if kind == "stone":
		return TEMPLATES[("stone_a", "stone_b", "stone_c")[seed_of(name) % 3]]
	if kind == "cobble":
		return TEMPLATES["cobble"]
	if kind == "bricks":
		return TEMPLATES["bricks"]
	if kind == "ice":
		return TEMPLATES["ice"]
	if kind == "basalt":
		return TEMPLATES["basalt"]
	if kind == "plate":
		return TEMPLATES["plate"]
	if kind == "panel":
		return TEMPLATES["panel"]
	if kind == "chisel":
		return TEMPLATES["chisel"]
	if kind == "pillar":
		return TEMPLATES["pillar"]
	return TEMPLATES["stone_a"]


def ore(name, base, mineral):
	stone = paint(pick_tpl("stone", name), pal(base, 6, 0.66, 1.16))
	mask = ORE_MASKS[seed_of(name) % len(ORE_MASKS)]
	gem = GEMS.get(mineral, GEMS["iron"])
	px = stone.load()
	for y, row in enumerate(mask):
		for x, ch in enumerate(row):
			if ch != "1":
				continue
			# shading by neighbor density
			n = 0
			for dy in (-1, 0, 1):
				for dx in (-1, 0, 1):
					yy, xx = y + dy, x + dx
					if 0 <= yy < 16 and 0 <= xx < 16 and mask[yy][xx] == "1":
						n += 1
			if n <= 2:
				c = gem[0]
			elif n == 3:
				c = gem[1]
			elif n == 4:
				c = gem[2]
			else:
				c = gem[3]
			# top-left of cluster pops bright
			if y and x and mask[y - 1][x] != "1" and mask[y][x - 1] != "1":
				c = gem[3]
			px[x, y] = (*c, 255)
	return stone


def accent_bar(img: Image.Image, color):
	px = img.load()
	for x in range(3, 13):
		px[x, 11] = (*color, 255)
		px[x, 12] = (*shade(color, 0.7), 255)
	return img


def glass_pane():
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()
	colors = pal((176, 186, 196), 5, 0.55, 1.2)
	for y in range(16):
		px[0, y] = (*colors[4], 255)
		px[1, y] = (*colors[2], 255)
		px[14, y] = (*colors[1], 255)
		px[15, y] = (*colors[0], 255)
		if 5 <= y <= 9:
			for x in range(2, 14):
				px[x, y] = (150, 196, 214, 100 if y != 7 else 130)
	return img


def glass_pane_top():
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()
	colors = pal((176, 186, 196), 4, 0.6, 1.15)
	for x in range(16):
		px[x, 7] = (*colors[3], 255)
		px[x, 8] = (*colors[0], 255)
	return img


def plume():
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()
	# hand silhouette, not noise
	rows = [
		"......11......",
		".....1111.....",
		"....111111....",
		"...11111111...",
		"...11111111...",
		"..1111111111..",
		"..1111111111..",
		".111111111111.",
		".111111111111.",
		"..1111111111..",
		"...11111111...",
		"....111111....",
		".....1111.....",
		"......11......",
	]
	for yi, row in enumerate(rows):
		y = yi + 1
		for xi, ch in enumerate(row):
			if ch == "1":
				x = xi + 1
				a = 160 if y < 8 else 100
				px[x, y] = (226, 236, 244, a)
	return img


def crate():
	img = paint(TEMPLATES["dust_b"], pal((146, 108, 68), 5, 0.62, 1.16))
	px = img.load()
	dark = (70, 48, 30)
	for i in range(16):
		px[i, i] = (*dark, 255)
		px[15 - i, i] = (*dark, 255)
	for y in range(16):
		if y % 4 == 3:
			for x in range(16):
				px[x, y] = (*dark, 255)
	return img


def planet_of(name: str):
	for k in sorted(PLANETS, key=len, reverse=True):
		if name == k or name.startswith(k + "_"):
			return PLANETS[k]
	h = seed_of(name) % 360
	return hsl(h, 0.34, 0.46)


def hsl(h, s, l):
	c = (1 - abs(2 * l - 1)) * s
	hp = (h % 360) / 60
	x = c * (1 - abs(hp % 2 - 1))
	if hp < 1:
		r, g, b = c, x, 0
	elif hp < 2:
		r, g, b = x, c, 0
	elif hp < 3:
		r, g, b = 0, c, x
	elif hp < 4:
		r, g, b = 0, x, c
	elif hp < 5:
		r, g, b = x, 0, c
	else:
		r, g, b = c, 0, x
	m = l - c / 2
	return (clamp((r + m) * 255), clamp((g + m) * 255), clamp((b + m) * 255))


def classify(name: str):
	if name in SKIP:
		return "skip", None
	if name.startswith("rocket_"):
		return "built", None
	if "uranium" in name and "ore" in name:
		return "ore", "uranium"
	if "titanium" in name and "ore" in name:
		return "ore", "titanium"
	if "nickel" in name and "ore" in name:
		return "ore", "nickel"
	if "iron" in name and "ore" in name:
		return "ore", "iron"
	if "salt" in name and "ore" in name:
		return "ore", "salt"
	if "turquoise" in name and "ore" in name:
		return "ore", "turquoise"
	if "crystal" in name and "ore" in name:
		return "ore", "crystal"
	if "regolith" in name and "ore" in name:
		return "ore", "regolith"
	if name.endswith("_ore") or "_ore_" in name:
		return "ore", "iron"
	if name.endswith("_bricks") or name.endswith("_brick"):
		return "bricks", None
	if "chiseled" in name:
		return "chisel", None
	if name.endswith("_pillar"):
		return "pillar", None
	if name.endswith("_dust") or name.endswith("_regolith") or "sulfur" in name or name.endswith("_sand"):
		return "dust", None
	if name.endswith("_snow") or name.endswith("_frost") or name.endswith("_ice") or "_ice_" in name or "ice_crystal" in name:
		return "ice", None
	if "basalt" in name:
		return "basalt", None
	if "vein" in name:
		return "vein", None
	if "lava" in name:
		return "lava", None
	if name.endswith("_plume"):
		return "plume", None
	if "cracked" in name or "ejecta" in name or name.endswith("_cobble"):
		return "cobble", None
	if name.endswith("_stone") or name.endswith("_rock") or name.endswith("_crust") or name.endswith("_ridge"):
		return "stone", None
	return "built", None


def built(name, base):
	if "crate" in name:
		return crate()
	if "console" in name:
		return accent_bar(paint(TEMPLATES["plate"], pal((48, 56, 62), 7, 0.4, 1.3)), (64, 200, 112))
	if "refinery" in name:
		return accent_bar(paint(TEMPLATES["plate"], pal((58, 62, 68), 7, 0.4, 1.3)), (206, 112, 36))
	if "constructor" in name:
		return accent_bar(paint(TEMPLATES["plate"], pal((52, 68, 92), 7, 0.4, 1.3)), (110, 164, 220))
	if name.startswith("rocket_red") or "accent_mk1" in name:
		return paint(TEMPLATES["panel"], pal((168, 52, 46), 7, 0.45, 1.28))
	if "accent_mk2" in name:
		return paint(TEMPLATES["panel"], pal((196, 128, 40), 7, 0.45, 1.28))
	if "accent_mk3" in name:
		return paint(TEMPLATES["panel"], pal((46, 104, 168), 7, 0.45, 1.28))
	if "accent_mk4" in name:
		return paint(TEMPLATES["plate"], pal((140, 144, 150), 7, 0.4, 1.3))
	if "rocket_dark" in name or "engine" in name:
		return paint(TEMPLATES["plate"], pal((48, 50, 56), 7, 0.4, 1.3))
	if name.startswith("rocket_") or name.startswith("mars_base_"):
		img = paint(TEMPLATES["plate"], pal((188, 190, 194), 7, 0.4, 1.3))
		if "nose" in name or "fin" in name:
			accent_bar(img, (168, 52, 46))
		return img
	if "floor" in name:
		return paint(TEMPLATES["bricks"], pal(base, 6, 0.6, 1.16))
	if "ceiling" in name or "wall" in name:
		return paint(TEMPLATES["plate"], pal(base, 7, 0.4, 1.3))
	if name == "methane_lake":
		return paint(pick_tpl("dust", name), pal((90, 140, 48), 5, 0.75, 1.15))
	if "salt" in name:
		return paint(pick_tpl("dust", name), pal((214, 210, 196), 5, 0.85, 1.1))
	if "obsidian" in name or "citadel" in name:
		return paint(pick_tpl("stone", name), pal(shade(base, 0.5), 6, 0.7, 1.15))
	return paint(TEMPLATES["plate"], pal(base, 7, 0.4, 1.3))


def make(name: str):
	kind, mineral = classify(name)
	if kind == "skip":
		return None
	base = planet_of(name)
	if kind == "dust":
		return paint(pick_tpl("dust", name), pal(base, 5, 0.78, 1.14))
	if kind == "stone":
		return paint(pick_tpl("stone", name), pal(base, 6, 0.66, 1.16))
	if kind == "ice":
		cool = (min(255, base[0] + 18), min(255, base[1] + 26), min(255, base[2] + 36))
		return paint(TEMPLATES["ice"], pal(cool, 6, 0.88, 1.08))
	if kind == "bricks":
		return paint(TEMPLATES["bricks"], pal(base, 6, 0.6, 1.16))
	if kind == "cobble":
		return paint(TEMPLATES["cobble"], pal(base, 5, 0.66, 1.14))
	if kind == "chisel":
		return paint(TEMPLATES["chisel"], pal(base, 11, 0.55, 1.25))
	if kind == "pillar":
		return paint(TEMPLATES["pillar"], pal(base, 7, 0.55, 1.22))
	if kind == "basalt":
		return paint(TEMPLATES["basalt"], pal(shade(base, 0.72), 4, 0.7, 1.12))
	if kind == "ore":
		return ore(name, base, mineral)
	if kind == "vein":
		img = paint(pick_tpl("stone", name), pal(base, 6, 0.66, 1.16))
		px = img.load()
		streak = shade(base, 1.25)
		if "verdant" in name:
			streak = (64, 150, 72)
		elif "solar" in name:
			streak = (224, 180, 64)
		elif "frost" in name:
			streak = (210, 230, 242)
		elif "oxide" in name:
			streak = (180, 72, 46)
		elif "scorched" in name:
			streak = (92, 42, 36)
		# hand zig-zag
		path = [6, 6, 7, 8, 8, 7, 6, 5, 5, 6, 7, 8, 9, 8, 7, 6]
		for x, y in enumerate(path):
			px[x, y] = (*streak, 255)
			px[x, min(15, y + 1)] = (*shade(streak, 0.72), 255)
		return img
	if kind == "lava":
		img = paint(pick_tpl("stone", name), pal(shade(base, 0.55), 6, 0.7, 1.15))
		px = img.load()
		hot, core = (214, 96, 28), (240, 150, 48)
		path = [9, 9, 8, 8, 7, 7, 8, 9, 10, 10, 9, 8, 8, 7, 7, 8]
		for x, y in enumerate(path):
			px[x, y] = (*(core if x % 3 == 0 else hot), 255)
		return img
	if kind == "plume":
		return plume()
	return built(name, base)


def main():
	n = 0
	for path in sorted(BLOCK.glob("*.png")):
		img = make(path.stem)
		if img is None:
			print("skip", path.name)
			continue
		img.save(path)
		n += 1
	glass_pane().save(BLOCK / "space_glass_pane.png")
	glass_pane_top().save(BLOCK / "space_glass_pane_top.png")
	print(f"wrote {n} hand-templated textures")


if __name__ == "__main__":
	main()

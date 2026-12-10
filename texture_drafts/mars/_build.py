"""Hand-crafted 16x16 Mars block texture drafts (separate folder, not in mod)."""
from pathlib import Path

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parent

# --- Hue-shifted Martian palettes (shadows cooler/crimson, lights warmer/ochre) ---

STONE_PAL = {
	"0": (78, 33, 33),
	"1": (102, 45, 38),
	"2": (124, 57, 44),
	"3": (143, 70, 50),
	"4": (159, 83, 57),
	"5": (175, 98, 66),
	"6": (190, 114, 79),
}

DUST_PAL = {
	"1": (148, 73, 50),
	"2": (166, 87, 58),
	"3": (181, 100, 66),
	"4": (195, 115, 76),
	"5": (209, 130, 89),
	"6": (222, 147, 105),
}

SNOW_PAL = {
	"2": (212, 195, 193),
	"3": (223, 210, 208),
	"4": (234, 224, 222),
	"5": (243, 236, 235),
	"6": (251, 247, 246),
}

BRICK_PAL = {
	"0": (68, 29, 30),
	"1": (92, 41, 36),
	"2": (118, 52, 40),
	"3": (140, 66, 47),
	"4": (159, 81, 55),
	"5": (177, 98, 65),
	"6": (196, 118, 80),
}

SANDSTONE_PAL = {
	"0": (96, 49, 34),
	"1": (124, 66, 42),
	"2": (150, 84, 51),
	"3": (172, 103, 62),
	"4": (192, 122, 75),
	"5": (210, 142, 91),
	"6": (226, 164, 112),
}

ORE_PAL = {
	"iron": {
		"k": (76, 32, 32),
		"a": (128, 86, 65),
		"b": (178, 136, 106),
		"c": (216, 180, 148),
		"d": (244, 222, 196),
	},
	"nickel": {
		"k": (70, 33, 33),
		"a": (88, 106, 86),
		"b": (132, 156, 126),
		"c": (176, 198, 166),
		"d": (220, 234, 208),
	},
	"titanium": {
		"k": (66, 31, 35),
		"a": (78, 94, 118),
		"b": (126, 148, 174),
		"c": (180, 200, 222),
		"d": (236, 244, 252),
	},
	"uranium": {
		"k": (58, 34, 28),
		"a": (44, 98, 36),
		"b": (78, 164, 54),
		"c": (134, 218, 76),
		"d": (210, 248, 130),
	},
}

BASE_PAL = {
	"0": (56, 60, 68),
	"1": (82, 87, 98),
	"2": (112, 118, 130),
	"3": (146, 152, 164),
	"4": (178, 184, 194),
	"5": (206, 211, 220),
	"6": (230, 234, 240),
	"g0": (32, 54, 82),
	"g1": (48, 78, 114),
	"g2": (72, 110, 150),
	"g3": (128, 170, 206),
	"g4": (196, 224, 244),
	"l1": (196, 224, 238),
	"l2": (232, 246, 252),
	"l3": (252, 254, 255),
}

SHRUB_PAL = {
	"w0": (76, 34, 26),
	"w1": (112, 52, 36),
	"w2": (146, 74, 48),
	"w3": (176, 98, 64),
	"l0": (56, 78, 56),
	"l1": (82, 114, 78),
	"l2": (116, 148, 104),
	"l3": (152, 182, 134),
}

# --- 16x16 hand-crafted pixel layouts ---

# Irregular horizontal-layered Martian bedrock (NO diagonal periodicity!)
STONE = [
	"4554322345554322",
	"3443321234443323",
	"2332210123332212",
	"2112456543211234",
	"3223444432223445",
	"4333333222334434",
	"3221222112333222",
	"4554211234454311",
	"4443322345443223",
	"3332223443332234",
	"2211234432211233",
	"1223455432122322",
	"2345443322345543",
	"3444332212444332",
	"2332211223332212",
	"2211223343211223",
]

# Fine horizontal windblown Martian regolith (zero diagonal banding)
DUST = [
	"3445433234454323",
	"2334322333443332",
	"3322334443223344",
	"4433455433344554",
	"3322334322334433",
	"2234432233223322",
	"3445433444332333",
	"3334322345543344",
	"2322333334322333",
	"3443444322234443",
	"4543333233445432",
	"3322233444334322",
	"2233445543223333",
	"3344434332334444",
	"3433222334443332",
	"2233334443322233",
]

# Soft dusty-rose Martian CO2 dry-ice frost drifts (zero diagonal banding)
SNOW = [
	"4556544345554434",
	"3445433444554443",
	"4433445554334455",
	"5544566544455655",
	"4433445433445544",
	"3345543344334433",
	"4556544555443444",
	"4445433456654455",
	"3433444445433444",
	"4554555433345554",
	"5654444344556543",
	"4433344555445433",
	"3344556654334444",
	"4455545443445555",
	"4544333445554443",
	"3344445554433344",
]

# Staggered weathered Martian clay-stone bricks (varied brick tones + chipped corners)
BRICKS = [
	"6666554156666541",
	"5443432144544321",
	"4334322034333220",
	"1001000010001000",
	"5541666665415665",
	"4321544543214434",
	"3220433332203343",
	"0010001000010001",
	"5666554166655541",
	"4434432154443321",
	"3343322043334220",
	"0100010000100010",
	"6541566655416655",
	"4321444343215443",
	"3220333432204332",
	"0001000010010000",
]

# --- Distinct Jappa 1.17-style ores embedded directly into STONE ---
# Top-left lit (d/c), bottom-right shaded (a), subtle dark rock shadow (k) underneath.

# Iron: elongated horizontal-stepped raw-iron streaks (varied sizes)
ORE_IRON = [
	"................",
	"..dc............",
	".cbbc.......dc..",
	"..baac....cbbba.",
	"...kkaa....kka..",
	"................",
	"................",
	".......dcc......",
	"..dc..cbbba.....",
	".cbba..kaak.....",
	"..ka............",
	".............dc.",
	"....dcc.....cbb.",
	"...cbbba.....ka.",
	"....kaak........",
	"................",
]

ORE_IRON_1 = [
	"................",
	"................",
	".........dcc....",
	"........cbbba...",
	".........kak....",
	"................",
	"................",
	"..dc............",
	".cbba...........",
	"..ka............",
	"................",
	"................",
	".......dcc......",
	"......cbbba.....",
	".......kak......",
	"................",
]

ORE_IRON_2 = [
	"................",
	".....dcc........",
	"....cbbba.......",
	".....kak.....dc.",
	"............cbb.",
	".dcc.........ka.",
	".bbba...........",
	".baac...........",
	"..kka...........",
	".........dcc....",
	"........cbbba...",
	".........kak....",
	"..dc............",
	".cbba.......dc..",
	"..ka.......cbba.",
	"................",
]

ORE_IRON_3 = [
	"................",
	".cbbba...cbbba..",
	"..baac....kak...",
	"...kka..........",
	".......dcc......",
	".dc...cbbba..dc.",
	".bba...baac.cbb.",
	".ka.....kka..ka.",
	"................",
	"...dcc.....dcc..",
	"..cbbba...cbbba.",
	"...kak.....baac.",
	"............kka.",
	".dcc....dc......",
	".bbba..cbba.....",
	"................",
]

# Nickel: chunky rounded lumpy pale-sage metallic clusters
ORE_NICKEL = [
	"................",
	"........dc......",
	".......cbbc.....",
	".......cbba.....",
	"........ka......",
	"..dc............",
	".cbba...........",
	"..ka........dc..",
	"...........cbbc.",
	"...........bbaa.",
	".....dc.....kk..",
	"....cbbc........",
	"....bbaa.....dc.",
	".....kk.....cbb.",
	"..dc.........ka.",
	"................",
]

# Titanium: sharp angular crystalline steel-blue shards & diamond facets
ORE_TITANIUM = [
	"................",
	"...d............",
	"..dcb...........",
	".dcba.......d...",
	"..ba.......dcb..",
	"...k.......cba..",
	"............k...",
	".......d........",
	"......dcb.......",
	"..d...cba.......",
	".dcb...ka.......",
	"..ba............",
	"............d...",
	".....d.....dcb..",
	"....dcb....cba..",
	"................",
]

# Uranium: jagged branching glowing emerald-lime crystal fissures
ORE_URANIUM = [
	"................",
	"......dc........",
	".....cba........",
	"....dcb.........",
	"....cba.....d...",
	".....k.....dcb..",
	"...........cba..",
	"..d.........k...",
	".dcb............",
	"..cba.....dc....",
	"...k.....cba....",
	"........dcb.....",
	"........ca......",
	"...dc...........",
	"..cbba.....d....",
	"................",
]

# --- Martian Pyramid Sandstone set (uneven sedimentary strata + stony brick texture) ---

PYRAMID_SANDSTONE = [
	"5545554455545544",
	"4444344443444344",
	"4334433344334433",
	"3233322333233223",
	"2212221221221221",
	"4555445544455544",
	"4434444344344344",
	"3223322332232223",
	"1211212212112121",
	"5455544555445545",
	"4443443444344434",
	"3333323333233323",
	"2221222122212212",
	"4544554454455444",
	"3433433343343333",
	"2222212222122212",
]

# Large carved sandstone blocks with tactile stone grain inside each face
PYRAMID_BRICKS = [
	"6656655415665654",
	"5445443215445432",
	"4454343214544332",
	"4543432214434322",
	"4344332113443221",
	"3323322113332311",
	"2222121012221210",
	"1010010001001000",
	"6541665666541656",
	"4321544544321544",
	"4321445434321454",
	"3221434443221434",
	"3211343332211343",
	"2111323222111323",
	"1101222121101221",
	"0000101000100010",
]

# Varied branching cracks (not identical C-curves on every brick)
PYRAMID_BRICKS_CRACKED = [
	"6656655415665654",
	"5440443215445432",
	"4455043214544332",
	"4540532214430322",
	"4305032113405221",
	"3323052113305311",
	"2222101012051210",
	"1010010001001000",
	"6541665666541656",
	"4321544544321504",
	"4321440534321405",
	"3221405443221054",
	"3211305302211343",
	"2111320520111323",
	"1101220121001221",
	"0000101000100010",
]

# Carved Martian sun-and-moons pyramid glyph with recessed bevels
PYRAMID_CHISELED = [
	"6666666666666665",
	"5444544445444432",
	"5411111111111152",
	"5413444444443552",
	"5414555115554552",
	"5414511221154552",
	"5414124554214552",
	"5411245665421552",
	"5411246554321552",
	"5414124432214552",
	"5414511221154552",
	"5414555115554552",
	"5413444444444552",
	"5415555555555552",
	"5322322223222221",
	"2111111111111110",
]

# Fluted sandstone pillar with subtle horizontal stone wear
PYRAMID_PILLAR = [
	"1565421565421564",
	"1554321554321553",
	"0454310454310453",
	"1564321564321563",
	"1554321554321553",
	"1454311454311453",
	"0443210443210442",
	"1554321554321553",
	"1565421565421564",
	"1554321554321553",
	"0454310454310453",
	"1564321564321563",
	"1454321454321453",
	"1453211453211452",
	"0443210443210442",
	"1554321554321553",
]

# --- Mars Base sci-fi colony panels ---

BASE_WALL = [
	"5666666666666664",
	"6555555555555543",
	"6535555555555343",
	"6555555555555543",
	"5444444444444432",
	"2111111111111111",
	"4555555555555543",
	"4444444444444432",
	"3333333333333321",
	"4555555555555543",
	"2111111111111111",
	"5666666666666664",
	"6555555555555543",
	"6535555555555343",
	"6544444444444432",
	"3222222222222211",
]

BASE_FLOOR = [
	"4555555345555553",
	"5444443254444432",
	"5423323254233232",
	"5434433254344332",
	"5423323254233232",
	"5434433254344332",
	"4333332143333321",
	"2111111021111110",
	"4555555345555553",
	"5444443254444432",
	"5423323254233232",
	"5434433254344332",
	"5423323254233232",
	"5434433254344332",
	"4333332143333321",
	"2111111021111110",
]

# Martian Shrub (transparent cross-plant: dry woody reddish stems + dusty sage succulent tufts)
SHRUB_MAP = {
	".": None,
	"0": "w0", "1": "w1", "2": "w2", "3": "w3",
	"a": "l0", "b": "l1", "c": "l2", "d": "l3",
}
MARTIAN_SHRUB = [
	"................",
	".......dc.......",
	"......dcba......",
	"......cba.......",
	"..dc...2...dc...",
	".dcba..1..dcba..",
	"..cba..10..cb...",
	"...2..321..1....",
	"...21..21.21....",
	"....21.1021.....",
	".....21210......",
	".....1221.......",
	"......210.......",
	"......21........",
	".....2110.......",
	".....10.0.......",
]


def check(grid, name):
	assert len(grid) == 16, f"{name}: {len(grid)} rows"
	for i, row in enumerate(grid):
		assert len(row) == 16, f"{name} row {i}: {len(row)} cols"


def paint(grid, pal, base=None):
	img = base.copy() if base else Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()
	for y, row in enumerate(grid):
		for x, ch in enumerate(row):
			if ch in pal:
				px[x, y] = (*pal[ch], 255)
	return img


def paint_shrub():
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()
	for y, row in enumerate(MARTIAN_SHRUB):
		for x, ch in enumerate(row):
			key = SHRUB_MAP[ch]
			if key:
				px[x, y] = (*SHRUB_PAL[key], 255)
	return img


def make_base_ceiling():
	img = Image.new("RGBA", (16, 16))
	px = img.load()
	for y in range(16):
		for x in range(16):
			if x == 0 or y == 0:
				k = "5" if (x == 0 and y < 15) or (y == 0 and x < 15) else "3"
			elif x == 15 or y == 15:
				k = "2"
			elif 4 <= x <= 11 and 4 <= y <= 11:
				if x in (4, 11) or y in (4, 11):
					k = "1" if (x == 4 or y == 4) else "4"
				elif x in (5, 10) or y in (5, 10):
					k = "l1"
				elif x in (6, 9) or y in (6, 9):
					k = "l2"
				else:
					k = "l3"
			elif (x in (2, 13) and y in (2, 13)):
				k = "2"
			elif 3 <= x <= 12 and 3 <= y <= 12:
				k = "5"
			else:
				k = "4"
			px[x, y] = (*BASE_PAL[k], 255)
	return img


def make_base_window():
	img = Image.new("RGBA", (16, 16))
	px = img.load()
	for y in range(16):
		for x in range(16):
			if x == 0 or y == 0:
				k = "5"
			elif x == 15 or y == 15:
				k = "2"
			elif x in (1, 14) or y in (1, 14):
				k = "4"
			elif x in (2, 13) or y in (2, 13):
				k = "1" if (x == 2 or y == 2) else "5"
			elif x in (3, 12) or y in (3, 12):
				k = "0" if (x == 3 or y == 3) else "3"
			else:
				diag = x + y
				if diag in (10, 11) and 5 <= x <= 8:
					k = "g4"
				elif diag == 12 and 5 <= x <= 9:
					k = "g3"
				elif diag == 15 and 6 <= x <= 10:
					k = "g3"
				elif x == 4 or y == 4:
					k = "g0"
				elif x == 11 or y == 11:
					k = "g2"
				else:
					k = "g1"
			px[x, y] = (*BASE_PAL[k], 255)
	return img


def main():
	grids = [
		("stone", STONE), ("dust", DUST), ("snow", SNOW), ("bricks", BRICKS),
		("ore_iron", ORE_IRON), ("ore_iron_1", ORE_IRON_1), ("ore_iron_2", ORE_IRON_2), ("ore_iron_3", ORE_IRON_3),
		("ore_nickel", ORE_NICKEL), ("ore_titanium", ORE_TITANIUM), ("ore_uranium", ORE_URANIUM),
		("pyramid_sandstone", PYRAMID_SANDSTONE), ("pyramid_bricks", PYRAMID_BRICKS),
		("pyramid_bricks_cracked", PYRAMID_BRICKS_CRACKED), ("pyramid_chiseled", PYRAMID_CHISELED),
		("pyramid_pillar", PYRAMID_PILLAR), ("base_wall", BASE_WALL), ("base_floor", BASE_FLOOR),
		("martian_shrub", MARTIAN_SHRUB),
	]
	for name, g in grids:
		check(g, name)

	stone = paint(STONE, STONE_PAL)
	out = {
		"mars_stone": stone,
		"mars_dust": paint(DUST, DUST_PAL),
		"mars_snow": paint(SNOW, SNOW_PAL),
		"mars_bricks": paint(BRICKS, BRICK_PAL),
		"mars_iron_ore": paint(ORE_IRON, ORE_PAL["iron"], stone),
		"mars_iron_ore_1": paint(ORE_IRON_1, ORE_PAL["iron"], stone),
		"mars_iron_ore_2": paint(ORE_IRON_2, ORE_PAL["iron"], stone),
		"mars_iron_ore_3": paint(ORE_IRON_3, ORE_PAL["iron"], stone),
		"mars_nickel_ore": paint(ORE_NICKEL, ORE_PAL["nickel"], stone),
		"mars_titanium_ore": paint(ORE_TITANIUM, ORE_PAL["titanium"], stone),
		"mars_uranium_ore": paint(ORE_URANIUM, ORE_PAL["uranium"], stone),
		"mars_pyramid_sandstone": paint(PYRAMID_SANDSTONE, SANDSTONE_PAL),
		"mars_pyramid_bricks": paint(PYRAMID_BRICKS, SANDSTONE_PAL),
		"mars_pyramid_bricks_cracked": paint(PYRAMID_BRICKS_CRACKED, SANDSTONE_PAL),
		"mars_pyramid_chiseled": paint(PYRAMID_CHISELED, SANDSTONE_PAL),
		"mars_pyramid_pillar": paint(PYRAMID_PILLAR, SANDSTONE_PAL),
		"mars_base_wall": paint(BASE_WALL, BASE_PAL),
		"mars_base_floor": paint(BASE_FLOOR, BASE_PAL),
		"mars_base_ceiling": make_base_ceiling(),
		"mars_base_window": make_base_window(),
		"martian_shrub": paint_shrub(),
	}

	for name, img in out.items():
		img.save(OUT / f"{name}.png")

	# Preview sheet: 2x2 tiled at 5x scale (1x1 centered for transparent shrub)
	s, gap = 5, 10
	tile = 32 * s
	cols = 5
	rows = (len(out) + cols - 1) // cols
	sheet = Image.new("RGB", (cols * (tile + gap) + gap, rows * (tile + gap + 14) + gap), (20, 20, 24))
	dr = ImageDraw.Draw(sheet)
	for i, (name, img) in enumerate(out.items()):
		x = gap + (i % cols) * (tile + gap)
		y = gap + (i // cols) * (tile + gap + 14)
		if name == "martian_shrub":
			bg = Image.new("RGBA", (tile, tile), (36, 36, 42, 255))
			up = img.resize((tile, tile), Image.NEAREST)
			bg.alpha_composite(up)
			sheet.paste(bg.convert("RGB"), (x, y))
		else:
			t = Image.new("RGBA", (32, 32))
			for ty in (0, 16):
				for tx in (0, 16):
					t.paste(img, (tx, ty))
			t = t.resize((tile, tile), Image.NEAREST)
			sheet.paste(t, (x, y))
		dr.text((x, y + tile + 2), name, fill=(230, 230, 230))
	sheet.save(OUT / "_preview.png")
	print("wrote", len(out), "textures to", OUT)


if __name__ == "__main__":
	main()

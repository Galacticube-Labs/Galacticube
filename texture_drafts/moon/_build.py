"""Hand-crafted 16x16 Moon / Lunar block texture drafts (separate folder, not in mod)."""
from pathlib import Path

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parent

# --- Hue-shifted Lunar palettes (shadows cool blue-slate, lights crisp silver-ash) ---

LUNAR_STONE_PAL = {
	"0": (52, 56, 68),
	"1": (72, 76, 88),
	"2": (92, 96, 108),
	"3": (109, 113, 123),
	"4": (125, 129, 138),
	"5": (142, 145, 152),
	"6": (158, 160, 166),
}

LUNAR_DUST_PAL = {
	"1": (132, 136, 146),
	"2": (150, 154, 162),
	"3": (166, 169, 176),
	"4": (181, 183, 188),
	"5": (195, 197, 200),
	"6": (210, 211, 213),
}

MOON_ROCK_PAL = {
	"0": (30, 33, 43),
	"1": (45, 49, 61),
	"2": (60, 64, 78),
	"3": (76, 80, 93),
	"4": (93, 97, 110),
	"5": (111, 115, 126),
	"6": (130, 134, 144),
}

BRICK_PAL = {
	"0": (48, 52, 64),   # deep mortar
	"1": (68, 72, 84),   # lit mortar / dark crease
	"2": (88, 92, 104),  # brick shadow
	"3": (108, 112, 123),# brick dark face
	"4": (126, 130, 140),# brick mid face
	"5": (145, 148, 156),# brick light face
	"6": (166, 168, 174),# brick top highlight
	# Moss / lichen accents for lunar_bricks_mossy
	"m0": (44, 70, 42),
	"m1": (66, 102, 54),
	"m2": (94, 136, 68),
	"m3": (126, 168, 86),
}

SANCTUM_PAL = {
	"0": (28, 28, 42),
	"1": (44, 44, 64),
	"2": (62, 62, 88),
	"3": (82, 82, 112),
	"4": (104, 104, 136),
	"5": (128, 128, 162),
	"6": (154, 154, 188),
	# Luminous moon-crystal rune center
	"g0": (96, 84, 148),
	"g1": (140, 126, 198),
	"g2": (186, 174, 236),
	"g3": (226, 220, 252),
	"g4": (252, 248, 232),  # warm starlight core spark
}

ORE_PAL = {
	"iron": {
		"k": (48, 52, 64),
		"a": (132, 92, 70),
		"b": (182, 140, 110),
		"c": (218, 184, 152),
		"d": (246, 226, 202),
	},
	"nickel": {
		"k": (46, 52, 62),
		"a": (92, 112, 88),
		"b": (136, 162, 128),
		"c": (180, 204, 168),
		"d": (224, 238, 210),
	},
	"titanium": {
		"k": (42, 48, 64),
		"a": (72, 102, 142),
		"b": (118, 156, 198),
		"c": (172, 208, 238),
		"d": (232, 246, 255),
	},
	"uranium": {
		"k": (40, 50, 52),
		"a": (42, 102, 38),
		"b": (76, 168, 56),
		"c": (132, 220, 78),
		"d": (210, 250, 134),
	},
}

# --- 16x16 hand-crafted Lunar pixel layouts (100% unique to Moon, NOT Mars copies) ---

# Fractured impact-breccia lunar anorthosite (varied slab sizes, zero diagonal periodicity)
LUNAR_STONE = [
	"3455543223445432",
	"2344432123443322",
	"2233221122322123",
	"1221234555432234",
	"3443245444323454",
	"4543233332223443",
	"3332122211233221",
	"2112344322344312",
	"2234554333455423",
	"3444433223443334",
	"2332211222322223",
	"1212345431122112",
	"2234554322344543",
	"3444332212444332",
	"2332211223332212",
	"2212344332112223",
]

# Powdery bright silvery-ash Apollo regolith (organic fine dust, zero diagonal shimmer)
LUNAR_DUST = [
	"4554344554334544",
	"3444433443344433",
	"4334445432334445",
	"5445565433445554",
	"4333444344543343",
	"3444323455433444",
	"4554334454444554",
	"4433443343344433",
	"3345543334432344",
	"4455433455433455",
	"4543334565444443",
	"3334444443334334",
	"4455432334443445",
	"5565433445544554",
	"4443344554434433",
	"3444554433443344",
]

# Deep pitted volcanic lunar mare basalt (irregular dark craggy facets + vesicles)
MOON_ROCK = [
	"2345432123443223",
	"3444320123432234",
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
	"3443221012332112",
	"2211122223221011",
	"1122344321122222",
]

# Ancient cool silver-slate Lunar Bricks (4 offset courses, chipped edges, varied brick shades)
LUNAR_BRICKS = [
	"6665654156665641",
	"5444432145444321",
	"4343322034334220",
	"1001000010001000",
	"6541566655416665",
	"4321445443215443",
	"3220333432204332",
	"0010001000010001",
	"5666554166565541",
	"4434432154443321",
	"3343322043343220",
	"0100010000100010",
	"5541666565415665",
	"4321544443214443",
	"3220433332203342",
	"0001000010010000",
]

# Cracked Lunar Bricks (varied jagged fractures with light bevel edge)
LUNAR_BRICKS_CRACKED = [
	"6665654156665641",
	"5406432145444321",
	"4340622034064220",
	"1001000010001000",
	"6541566655416665",
	"4321440643215403",
	"3220306432204062",
	"0010001000010001",
	"5666554166565541",
	"4406432154440321",
	"3340622043306220",
	"0100010000100010",
	"5541666565415665",
	"4321544063214443",
	"3220430632203062",
	"0001000010010000",
]

# Mossy Lunar Bricks (organic alien moss & lichen creeping from mortar joints)
MOSS_OVERLAY = [
	"..........m1m2..",
	"..........m0m1m2",
	"...........m0m1.",
	".m2m1m0....m1m2m0",
	"m3m2m1....m2m1..",
	"m2m1.......m0...",
	"m0..............",
	".....m1m2m1.....",
	"......m2m3m1....",
	".......m1m0.....",
	"............m1m2",
	"...........m2m3m1",
	"..m1m2.....m1m0.",
	".m2m3m1.........",
	".m1m0...........",
	"..m0............",
]

# Ancient Lunar Sanctum Chiseled block (indigo-slate carved frame + glowing moonlight orb/crescent)
SANCTUM_MAP = {
	"0": "0", "1": "1", "2": "2", "3": "3", "4": "4", "5": "5", "6": "6",
	"a": "g0", "b": "g1", "c": "g2", "d": "g3", "e": "g4",
}
LUNAR_SANCTUM_CHISELED = [
	"6666666666666665",
	"5444544445444432",
	"5411111111111142",
	"5413444444443542",
	"541411aaaa114542",
	"54141abccba14542",
	"5414abcdccba4542",
	"5414abdecbba4542",
	"5414abccbbca4542",
	"5414abbbccba4542",
	"54141abccba14542",
	"541411aaaa114542",
	"5413444444444542",
	"5415555555555542",
	"5322322223222221",
	"2111111111111110",
]

# --- Distinct Lunar Ore overlays embedded into LUNAR_STONE ---

ORE_IRON = [
	"................",
	"....dcc.........",
	"...cbbba........",
	"....baac....dc..",
	".....kka...cbba.",
	"............ka..",
	"................",
	"..dcc...........",
	".cbbba....dcc...",
	"..kak....cbbba..",
	"..........baac..",
	"...........kka..",
	".....dc.........",
	"....cbba....dc..",
	".....ka....cbba.",
	"................",
]

ORE_IRON_1 = [
	"................",
	"................",
	"...dcc..........",
	"..cbbba.........",
	"...kak..........",
	"................",
	"................",
	"..........dc....",
	".........cbba...",
	"..........ka....",
	"................",
	"................",
	"....dcc.........",
	"...cbbba........",
	"....kak.........",
	"................",
]

ORE_IRON_2 = [
	"................",
	"........dcc.....",
	".......cbbba....",
	"..dc....kak.....",
	".cbba...........",
	"..ka........dcc.",
	"..........cbbba.",
	"...........baac.",
	"............kka.",
	"....dcc.........",
	"...cbbba........",
	"....kak.........",
	"...........dc...",
	".dc.......cbba..",
	".cbba......ka...",
	"................",
]

ORE_IRON_3 = [
	"................",
	".cbbba...cbbba..",
	"..baac....kak...",
	"...kka..........",
	"......dcc.......",
	".dc..cbbba...dc.",
	".cbba.baac..cbb.",
	"..ka...kka...ka.",
	"................",
	"..dcc......dcc..",
	".cbbba....cbbba.",
	"..kak......baac.",
	"............kka.",
	".....dcc...dc...",
	"..dc.cbbba.cbba.",
	"................",
]

ORE_NICKEL = [
	"................",
	".....dc.........",
	"....cbbc........",
	"....bbaa....dc..",
	".....kk....cbbc.",
	"...........bbaa.",
	"............kk..",
	"..dc............",
	".cbbc...........",
	".bbaa....dc.....",
	"..kk....cbbc....",
	"........bbaa....",
	".........kk..dc.",
	"...dc......cbba.",
	"..cbba......ka..",
	"................",
]

ORE_TITANIUM = [
	"................",
	"........dc......",
	".......dcba.....",
	"..d.....ba......",
	".dcba....k......",
	"..ba............",
	"..k.........d...",
	"...........dcb..",
	"....dc.....cba..",
	"...dcba.....k...",
	"....ba..........",
	".....k..........",
	"..d.........dc..",
	".dcb.......dcba.",
	".cba...d....ka..",
	"................",
]

ORE_URANIUM = [
	"................",
	".....dc.........",
	"....ccba........",
	".....kba....d...",
	"..d........dcb..",
	".dcb.......cba..",
	".cba........k...",
	"..k.............",
	"........dc......",
	"..dc...cba......",
	".cbba..dcb...d..",
	"..ka....ca..dcb.",
	".....dc......ca.",
	"....cbba.....k..",
	"................",
	"................",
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


def paint_mapped(grid, char_map, pal):
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()
	for y, row in enumerate(grid):
		for x, ch in enumerate(row):
			k = char_map[ch]
			px[x, y] = (*pal[k], 255)
	return img


def paint_mossy(base_bricks):
	img = base_bricks.copy()
	px = img.load()
	# Parse moss overlay tokens: m0, m1, m2, m3 or '.'
	rows = [
		"..........12....",
		"..........012...",
		"...........01...",
		".210.......120..",
		"321.......21....",
		"21.........0....",
		"0...............",
		".....121........",
		"......231.......",
		".......10.......",
		"............12..",
		"...........231..",
		"..12.......10...",
		".231............",
		".10.............",
		"..0.............",
	]
	check(rows, "moss")
	for y, row in enumerate(rows):
		for x, ch in enumerate(row):
			if ch in ("0", "1", "2", "3"):
				px[x, y] = (*BRICK_PAL[f"m{ch}"], 255)
	return img


def main():
	grids = [
		("lunar_stone", LUNAR_STONE), ("lunar_dust", LUNAR_DUST), ("moon_rock", MOON_ROCK),
		("lunar_bricks", LUNAR_BRICKS), ("lunar_bricks_cracked", LUNAR_BRICKS_CRACKED),
		("lunar_sanctum_chiseled", LUNAR_SANCTUM_CHISELED),
		("ore_iron", ORE_IRON), ("ore_iron_1", ORE_IRON_1), ("ore_iron_2", ORE_IRON_2), ("ore_iron_3", ORE_IRON_3),
		("ore_nickel", ORE_NICKEL), ("ore_titanium", ORE_TITANIUM), ("ore_uranium", ORE_URANIUM),
	]
	for name, g in grids:
		check(g, name)

	stone = paint(LUNAR_STONE, LUNAR_STONE_PAL)
	bricks = paint(LUNAR_BRICKS, BRICK_PAL)
	out = {
		"lunar_stone": stone,
		"lunar_dust": paint(LUNAR_DUST, LUNAR_DUST_PAL),
		"moon_rock": paint(MOON_ROCK, MOON_ROCK_PAL),
		"lunar_bricks": bricks,
		"lunar_bricks_cracked": paint(LUNAR_BRICKS_CRACKED, BRICK_PAL),
		"lunar_bricks_mossy": paint_mossy(bricks),
		"lunar_sanctum_chiseled": paint_mapped(LUNAR_SANCTUM_CHISELED, SANCTUM_MAP, SANCTUM_PAL),
		"lunar_iron_ore": paint(ORE_IRON, ORE_PAL["iron"], stone),
		"lunar_iron_ore_1": paint(ORE_IRON_1, ORE_PAL["iron"], stone),
		"lunar_iron_ore_2": paint(ORE_IRON_2, ORE_PAL["iron"], stone),
		"lunar_iron_ore_3": paint(ORE_IRON_3, ORE_PAL["iron"], stone),
		"lunar_nickel_ore": paint(ORE_NICKEL, ORE_PAL["nickel"], stone),
		"lunar_titanium_ore": paint(ORE_TITANIUM, ORE_PAL["titanium"], stone),
		"lunar_uranium_ore": paint(ORE_URANIUM, ORE_PAL["uranium"], stone),
	}

	for name, img in out.items():
		img.save(OUT / f"{name}.png")

	# Preview sheet: 2x2 tiled at 5x scale
	s, gap = 5, 10
	tile = 32 * s
	cols = 5
	rows = (len(out) + cols - 1) // cols
	sheet = Image.new("RGB", (cols * (tile + gap) + gap, rows * (tile + gap + 14) + gap), (18, 18, 22))
	dr = ImageDraw.Draw(sheet)
	for i, (name, img) in enumerate(out.items()):
		t = Image.new("RGBA", (32, 32))
		for ty in (0, 16):
			for tx in (0, 16):
				t.paste(img, (tx, ty))
		t = t.resize((tile, tile), Image.NEAREST)
		x = gap + (i % cols) * (tile + gap)
		y = gap + (i // cols) * (tile + gap + 14)
		sheet.paste(t, (x, y))
		dr.text((x, y + tile + 2), name, fill=(230, 230, 230))
	sheet.save(OUT / "_preview.png")
	print("wrote", len(out), "textures to", OUT)


if __name__ == "__main__":
	main()

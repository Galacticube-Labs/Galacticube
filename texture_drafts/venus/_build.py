"""Hand-crafted 16x16 Venus block texture drafts (house style, not in mod)."""
from pathlib import Path

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parent

# Venus: sulfur mustard / ochre / burnt orange; citadel = maroon lava masonry

STONE_PAL = {
	"0": (78, 48, 28),
	"1": (102, 64, 34),
	"2": (126, 82, 40),
	"3": (148, 100, 48),
	"4": (168, 118, 58),
	"5": (186, 136, 72),
	"6": (204, 156, 90),
}

DUST_PAL = {
	"1": (148, 112, 52),
	"2": (170, 132, 62),
	"3": (190, 150, 74),
	"4": (208, 168, 90),
	"5": (224, 186, 108),
	"6": (238, 204, 128),
}

BRICK_PAL = {
	"0": (72, 42, 24),
	"1": (98, 60, 32),
	"2": (124, 78, 40),
	"3": (148, 96, 48),
	"4": (170, 116, 60),
	"5": (190, 136, 74),
	"6": (210, 158, 92),
}

CITADEL_PAL = {
	"0": (42, 18, 20),
	"1": (64, 26, 28),
	"2": (88, 36, 34),
	"3": (110, 48, 40),
	"4": (132, 62, 46),
	"5": (154, 78, 54),
	"6": (176, 96, 64),
}

OBSIDIAN_PAL = {
	"0": (18, 12, 22),
	"1": (30, 20, 36),
	"2": (44, 30, 52),
	"3": (58, 40, 68),
	"4": (74, 52, 84),
	"5": (96, 68, 98),
	"6": (120, 86, 110),
	"l1": (180, 78, 36),
	"l2": (220, 120, 48),
	"l3": (248, 180, 72),
}

BASALT_PAL = {
	"0": (36, 28, 40),
	"1": (52, 42, 56),
	"2": (68, 56, 72),
	"3": (86, 72, 88),
	"4": (104, 88, 104),
	"5": (124, 106, 120),
	"6": (146, 126, 136),
}

CHISELED_PAL = {
	"0": (36, 16, 18),
	"1": (58, 24, 26),
	"2": (82, 34, 32),
	"3": (106, 46, 38),
	"4": (128, 60, 46),
	"5": (150, 76, 56),
	"6": (172, 94, 68),
	"f0": (140, 52, 24),
	"f1": (190, 86, 32),
	"f2": (236, 140, 48),
	"f3": (255, 210, 96),
}

ORE_PAL = {
	"iron": {"k": (72, 44, 28), "a": (128, 86, 62), "b": (178, 132, 100), "c": (216, 178, 142), "d": (244, 220, 190)},
	"nickel": {"k": (70, 46, 28), "a": (148, 140, 92), "b": (190, 182, 130), "c": (224, 216, 172), "d": (248, 244, 214)},
	"titanium": {"k": (66, 42, 32), "a": (78, 102, 148), "b": (124, 154, 198), "c": (176, 206, 236), "d": (230, 244, 255)},
	"uranium": {"k": (62, 44, 26), "a": (52, 110, 36), "b": (90, 176, 54), "c": (146, 228, 78), "d": (214, 252, 132)},
}

# Unique Venus layouts (not Mars/Moon copies)
# Scorched sulfur-breccia plates (mustard ochre, unique to Venus)
STONE = [
	"4555432234554322",
	"3444321234443323",
	"2333210123332212",
	"1222455432211234",
	"3443454432234554",
	"4554334322344443",
	"3332222112333221",
	"2212345543211234",
	"2344554432234554",
	"3444333221234433",
	"2221122211233221",
	"1223454322122123",
	"2345543322344334",
	"3444332213454323",
	"2332211233322112",
	"2212344322112223",
]

# Sulfur-ash dust: soft horizontal wind ripples (no diagonal zebra)
DUST = [
	"4555433445543345",
	"3444333444334554",
	"4333444432234445",
	"5444555433445554",
	"4433444344543343",
	"3444323455433444",
	"4554334454444554",
	"4433443343344433",
	"3345543334432344",
	"4455433455433455",
	"5544334456544443",
	"4333444443334334",
	"3445543233443344",
	"4556543344554454",
	"4443344554434433",
	"3344455443344433",
]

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

CITADEL_BRICKS = [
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

CITADEL_CRACKED = [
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

# Citadel chiseled: flame / sun glyph
CHISELED = [
	"6666666666666665",
	"5444544445444432",
	"5411111111111152",
	"5413444444443552",
	"5414555115554552",
	"5414511f11f14552",
	"54141f2f3f2f14552",
	"5414f23f3f32f4552",
	"54141f2f3f2f14552",
	"5414511f11f14552",
	"5414555115554552",
	"5413444444444552",
	"5415555555555552",
	"5433333333333332",
	"5322222222222221",
	"2111111111111110",
]

# Obsidian with sparse lava glints (keys 0-6 + L/M/N for lava)
OBSIDIAN = [
	"2233221233221232",
	"3344332334432233",
	"2232L12233221223",
	"1221233222112221",
	"2344332233443223",
	"3443M32212344322",
	"2232101122332210",
	"1122344321122322",
	"234433223344N223",
	"3443222123443221",
	"2211012210122212",
	"1223443223454323",
	"234L321234432123",
	"3443221012332112",
	"2211122223221011",
	"1122344321122222",
]

# Columnar citadel basalt (vertical flutes + wear)
BASALT = [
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

ORE_IRON = [
	"................",
	"..dcc...........",
	".cbbba.....dc...",
	"..baac....cbba..",
	"...kka.....ka...",
	"................",
	".........dcc....",
	"........cbbba...",
	"..dc.....kak....",
	".cbba...........",
	"..ka........dc..",
	"...........cbba.",
	".....dcc....ka..",
	"....cbbba.......",
	".....kak........",
	"................",
]

ORE_NICKEL = [
	"................",
	"........dc......",
	".......cbbc.....",
	".......bbaa.....",
	"........kk......",
	"..dc............",
	".cbbc...........",
	".bbaa.......dc..",
	"..kk.......cbbc.",
	"...........bbaa.",
	".....dc.....kk..",
	"....cbbc........",
	"....bbaa.....dc.",
	".....kk.....cbb.",
	"..dc.........ka.",
	"................",
]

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


def check(grid, name):
	assert len(grid) == 16, name
	for i, row in enumerate(grid):
		assert len(row) == 16, f"{name} {i}"


def paint(grid, pal, base=None):
	img = base.copy() if base else Image.new("RGBA", (16, 16))
	px = img.load()
	for y, row in enumerate(grid):
		for x, ch in enumerate(row):
			if ch in pal:
				px[x, y] = (*pal[ch], 255)
	return img


def paint_obsidian():
	pal = {**{str(i): OBSIDIAN_PAL[str(i)] for i in range(7)}, "L": OBSIDIAN_PAL["l1"], "M": OBSIDIAN_PAL["l2"], "N": OBSIDIAN_PAL["l3"]}
	return paint(OBSIDIAN, pal)


def paint_chiseled():
	pal = {
		**{str(i): CHISELED_PAL[str(i)] for i in range(7)},
		"f": CHISELED_PAL["f0"],
		# expand f0-f3 via multi-char? use single letters mapped:
	}
	# Remap flame cells: use f0-f3 via custom pass
	img = Image.new("RGBA", (16, 16))
	px = img.load()
	flame = {"0": "f0", "1": "f1", "2": "f2", "3": "f3"}
	# CHISELED uses digits and f/2/3 mixed — rewrite cleanly:
	rows = [
		"6666666666666665",
		"5444544445444432",
		"5411111111111152",
		"5413444444443552",
		"5414555115554552",
		"5414511a11a14552",
		"54141a2b3b2a14552",
		"5414a23b3b32a4552",
		"54141a2b3b2a14552",
		"5414511a11a14552",
		"5414555115554552",
		"5413444444444552",
		"5415555555555552",
		"5433333333333332",
		"5322222222222221",
		"2111111111111110",
	]
	# Fix row lengths - some rows have 17 chars due to f. Rebuild carefully.
	rows = [
		"6666666666666665",
		"5444544445444432",
		"5411111111111152",
		"5413444444443552",
		"5414555115554552",
		"5414511a11a14552",
		"54141ab3ba145552",
		"5414a2b3b2a44552",
		"54141ab3ba145552",
		"5414511a11a14552",
		"5414555115554552",
		"5413444444444552",
		"5415555555555552",
		"5433333333333332",
		"5322222222222221",
		"2111111111111110",
	]
	fmap = {"a": "f1", "b": "f2", "3": "f3"}
	for y, row in enumerate(rows):
		assert len(row) == 16, f"chiseled {y}: {len(row)} {row}"
		for x, ch in enumerate(row):
			if ch in fmap:
				k = fmap[ch]
			else:
				k = ch
			px[x, y] = (*CHISELED_PAL[k], 255)
	return img


def main():
	for name, g in [
		("stone", STONE), ("dust", DUST), ("bricks", BRICKS),
		("citadel", CITADEL_BRICKS), ("cracked", CITADEL_CRACKED),
		("basalt", BASALT), ("obsidian", OBSIDIAN),
		("iron", ORE_IRON), ("nickel", ORE_NICKEL), ("titanium", ORE_TITANIUM), ("uranium", ORE_URANIUM),
	]:
		check(g, name)

	stone = paint(STONE, STONE_PAL)
	out = {
		"venus_stone": stone,
		"venus_dust": paint(DUST, DUST_PAL),
		"venus_bricks": paint(BRICKS, BRICK_PAL),
		"venus_citadel_bricks": paint(CITADEL_BRICKS, CITADEL_PAL),
		"venus_citadel_bricks_cracked": paint(CITADEL_CRACKED, CITADEL_PAL),
		"venus_citadel_chiseled": paint_chiseled(),
		"venus_citadel_obsidian": paint_obsidian(),
		"venus_citadel_basalt": paint(BASALT, BASALT_PAL),
		"venus_iron_ore": paint(ORE_IRON, ORE_PAL["iron"], stone),
		"venus_nickel_ore": paint(ORE_NICKEL, ORE_PAL["nickel"], stone),
		"venus_titanium_ore": paint(ORE_TITANIUM, ORE_PAL["titanium"], stone),
		"venus_uranium_ore": paint(ORE_URANIUM, ORE_PAL["uranium"], stone),
	}
	for n, im in out.items():
		im.save(OUT / f"{n}.png")

	s, gap = 5, 10
	tile = 32 * s
	cols = 4
	rows = (len(out) + cols - 1) // cols
	sheet = Image.new("RGB", (cols * (tile + gap) + gap, rows * (tile + gap + 14) + gap), (22, 18, 16))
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
		dr.text((x, y + tile + 2), name, fill=(240, 230, 210))
	sheet.save(OUT / "_preview.png")
	print("wrote", len(out), "venus textures")


if __name__ == "__main__":
	main()

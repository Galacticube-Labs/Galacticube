"""Hand-crafted lunar rover atlas — Galacticube house style (mars_base_* language).

128x128 entity atlas for PlanetaryRoverModel. Hue-shifted steel, hand grids, no fbm/noise.
"""
from pathlib import Path

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parent

# mars BASE_PAL — cooler shadows / warmer lights (not flat gray)
PAL = {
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
	# seat cloth (cool dusty navy, not pure gray)
	"s0": (42, 46, 62),
	"s1": (58, 64, 84),
	"s2": (74, 82, 104),
	"s3": (96, 106, 128),
	# tire mesh (slate + faint warm rim light)
	"t0": (28, 26, 32),
	"t1": (40, 38, 48),
	"t2": (54, 52, 64),
	"t3": (70, 68, 82),
	"t4": (92, 90, 104),
	# amber marker
	"a0": (96, 48, 18),
	"a1": (168, 88, 28),
	"a2": (224, 132, 48),
	"a3": (244, 188, 96),
}


def paint(grid, pal=PAL):
	h, w = len(grid), len(grid[0])
	img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
	px = img.load()
	for y, row in enumerate(grid):
		assert len(row) == w, f"row {y}: {len(row)} != {w}"
		for x, ch in enumerate(row):
			if ch != ".":
				px[x, y] = (*pal[ch], 255)
	return img


def blit(dst, src, x, y):
	dst.paste(src, (x, y), src if src.mode == "RGBA" else None)


def fill_tiled(atlas, tile, x0, y0, x1, y1):
	tw, th = tile.size
	for y in range(y0, y1, th):
		for x in range(x0, x1, tw):
			w = min(tw, x1 - x)
			h = min(th, y1 - y)
			atlas.paste(tile.crop((0, 0, w, h)), (x, y))


# ── Hand grids (16×16) ─────────────────────────────────────────────────────

# Chassis deck — riveted 2×2 floor (mars_base_floor)
DECK = [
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

# Side rails / plate — horizontal strata + rivets (mars_base_wall)
PLATE = [
	"5666666666666664",
	"6555555555555543",
	"6535554555555343",
	"6555555555555543",
	"5444444444444432",
	"2111111111111111",
	"4555555555555543",
	"4444544444544432",
	"3333333333333321",
	"4555555555555543",
	"2111111111111111",
	"5666666666666664",
	"6555555555555543",
	"6535554555555343",
	"6544444444444432",
	"3222222222222211",
]

# Seat cloth — soft horizontal grain + metal edge
SEAT = [
	"4333333333333332",
	"3s3s3s3s3s3s3s21",
	"3s2s2s2s2s2s2s21",
	"3s2s3s2s3s2s2s21",
	"3s2s2s2s2s2s2s21",
	"3s3s2s3s2s3s2s21",
	"3s2s2s2s2s2s2s21",
	"3s2s3s2s3s2s2s21",
	"3s2s2s2s2s2s2s21",
	"3s3s2s3s2s3s2s21",
	"3s2s2s2s2s2s2s21",
	"3s2s3s2s3s2s2s21",
	"3s2s2s2s2s2s2s21",
	"3s1s1s1s1s1s1s21",
	"3222222222222221",
	"2111111111111110",
]


def paint_seat():
	img = Image.new("RGBA", (16, 16))
	px = img.load()
	for y in range(16):
		for x in range(16):
			if x == 0 or y == 0:
				k = "4"
			elif x == 15 or y == 15:
				k = "1"
			elif x in (1, 14) or y in (1, 14):
				k = "3" if (x == 1 or y == 1) else "2"
			else:
				# soft cloth grain — alternating tone, not noise
				band = (y // 2) % 2
				k = "s3" if (x + y + band) % 4 == 0 else ("s2" if band == 0 else "s1")
				if y in (4, 8, 12):
					k = "s0"
			px[x, y] = (*PAL[k], 255)
	return img


def paint_window():
	"""Console / instrument glass — mars_base_window."""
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
			px[x, y] = (*PAL[k], 255)
	return img


def paint_dish():
	"""Antenna dish — recessed glass cells in metal frame."""
	img = Image.new("RGBA", (16, 16))
	px = img.load()
	for y in range(16):
		for x in range(16):
			if x == 0 or y == 0:
				k = "5"
			elif x == 15 or y == 15:
				k = "2"
			elif x in (1, 14) or y in (1, 14):
				k = "3"
			elif x in (2, 7, 8, 13) or y in (2, 7, 8, 13):
				k = "1"
			else:
				cx, cy = (x - 3) // 5, (y - 3) // 5
				local = (x + y + cx + cy) % 3
				k = ("g3", "g2", "g1")[local]
			px[x, y] = (*PAL[k], 255)
	px[4, 4] = (*PAL["g4"], 255)
	px[5, 4] = (*PAL["g4"], 255)
	px[4, 5] = (*PAL["g3"], 255)
	return img


def paint_mast():
	img = Image.new("RGBA", (8, 16))
	px = img.load()
	for y in range(16):
		for x in range(8):
			if x == 0:
				k = "5"
			elif x == 7:
				k = "1"
			elif y % 4 == 0:
				k = "2"
			elif x in (1, 2):
				k = "4"
			else:
				k = "3"
			px[x, y] = (*PAL[k], 255)
	return img


def paint_wheel():
	"""32×32 LRV mesh wheel — hand strata + hub plate (no soft circles)."""
	img = Image.new("RGBA", (32, 32))
	px = img.load()
	for y in range(32):
		for x in range(32):
			# rim
			if x in (0, 31) or y in (0, 31):
				k = "t0"
			elif x in (1, 30) or y in (1, 30):
				k = "t1"
			else:
				# mesh chevron bands (readable structure)
				band = ((x + y * 2) // 3) % 4
				k = ("t1", "t2", "t3", "t2")[band]
				if y % 5 == 0:
					k = "t0"
				if x % 6 == 0:
					k = "t1"
			# metal hub plate centre
			if 10 <= x <= 21 and 10 <= y <= 21:
				if x in (10, 21) or y in (10, 21):
					k = "2" if (x == 21 or y == 21) else "5"
				elif x in (11, 20) or y in (11, 20):
					k = "3"
				elif 14 <= x <= 17 and 14 <= y <= 17:
					k = "5" if (x + y) % 2 == 0 else "4"
				else:
					k = "3" if ((x + y) // 2) % 2 == 0 else "2"
			px[x, y] = (*PAL[k], 255)
	# top-left rim highlight
	px[2, 2] = (*PAL["t4"], 255)
	px[3, 2] = (*PAL["t3"], 255)
	px[2, 3] = (*PAL["t3"], 255)
	return img


def paint_battery_face():
	"""Equipment box — panel + amber strip."""
	img = Image.new("RGBA", (16, 16))
	px = img.load()
	for y in range(16):
		for x in range(16):
			if x == 0 or y == 0:
				k = "5"
			elif x == 15 or y == 15:
				k = "2"
			elif y in (5, 10):
				k = "1"
			elif 12 <= y <= 14 and 3 <= x <= 12:
				k = "a2" if y == 13 and 5 <= x <= 10 else ("a0" if y in (12, 14) else "a1")
			elif 3 <= x <= 5 and 2 <= y <= 4:
				k = "g3" if (x, y) != (3, 2) else "g4"
			else:
				k = "4" if y < 5 else ("3" if y < 10 else "2")
				if x in (2, 8, 13) and y not in (5, 10):
					k = "5" if y < 8 else "1"
			px[x, y] = (*PAL[k], 255)
	return img


def build_atlas():
	atlas = Image.new("RGBA", (128, 128), (*PAL["2"], 255))
	deck = paint(DECK)
	plate = paint(PLATE)
	seat = paint_seat()
	window = paint_window()
	dish = paint_dish()
	mast = paint_mast()
	wheel = paint_wheel()
	battery = paint_battery_face()

	# UV 0,0 — deck top (large cuboid wraps)
	fill_tiled(atlas, deck, 0, 0, 128, 48)
	# UV 0,48 — rails / nose plate
	fill_tiled(atlas, plate, 0, 48, 128, 64)
	# UV 0,64 — seats
	fill_tiled(atlas, seat, 0, 64, 64, 96)
	# UV 64,64 — battery / console
	fill_tiled(atlas, battery, 64, 64, 112, 96)
	blit(atlas, window, 80, 72)
	# amber marker bar on console region
	for x in range(64, 96):
		atlas.putpixel((x, 90), (*PAL["a0"], 255))
		atlas.putpixel((x, 91), (*PAL["a2" if x % 2 == 0 else "a1"], 255))
	atlas.putpixel((78, 91), (*PAL["a3"], 255))
	# mast strip
	blit(atlas, mast, 112, 64)
	blit(atlas, mast, 120, 64)
	# UV 64,96 — dish / cam
	fill_tiled(atlas, dish, 64, 96, 128, 128)
	# UV 0,96 — wheels
	blit(atlas, wheel, 0, 96)
	blit(atlas, wheel, 32, 96)
	# leftover metal under wheels overflow
	fill_tiled(atlas, plate, 64, 48, 128, 64)

	return atlas, {
		"deck": deck,
		"plate": plate,
		"seat": seat,
		"window": window,
		"dish": dish,
		"mast": mast,
		"wheel": wheel,
		"battery": battery,
	}


def main():
	atlas, parts = build_atlas()
	atlas.save(OUT / "planetary_rover.png")
	for name, img in parts.items():
		img.save(OUT / f"_{name}.png")

	s, gap = 4, 10
	atlas_big = atlas.resize((128 * s, 128 * s), Image.NEAREST)
	tiles = ["deck", "plate", "seat", "window", "dish", "wheel", "battery"]
	tile_px = 32 * s
	cols = 4
	rows = (len(tiles) + cols - 1) // cols
	w = gap * 2 + atlas_big.size[0] + gap + cols * (tile_px + gap)
	h = max(atlas_big.size[1], rows * (tile_px + gap + 14)) + gap * 2 + 20
	sheet = Image.new("RGB", (w, h), (20, 20, 24))
	dr = ImageDraw.Draw(sheet)
	sheet.paste(atlas_big, (gap, gap + 14))
	dr.text((gap, gap), "atlas 128x128 house-style", fill=(230, 230, 230))
	ox = gap * 2 + atlas_big.size[0]
	for i, name in enumerate(tiles):
		img = parts[name]
		t = Image.new("RGBA", (32, 32), (36, 36, 42, 255))
		for ty in (0, 16):
			for tx in (0, 16):
				t.paste(img, (tx, ty), img)
		up = t.resize((tile_px, tile_px), Image.NEAREST)
		x = ox + (i % cols) * (tile_px + gap)
		y = gap + 14 + (i // cols) * (tile_px + gap + 14)
		sheet.paste(up.convert("RGB"), (x, y))
		dr.text((x, y + tile_px + 1), name, fill=(220, 220, 220))
	sheet.save(OUT / "_preview.png")
	print("wrote", OUT / "planetary_rover.png")


if __name__ == "__main__":
	main()

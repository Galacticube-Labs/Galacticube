#!/usr/bin/env python3
"""
16x16 pixel-art GUI planet/moon icons — FULL SQUARES (Minecraft item style).
Opaque 16×16 tiles, no circular mask / transparent corners.
"""

from PIL import Image
import os
import random

OUT_DIR = "src/main/resources/assets/galacticube/textures/gui"
SIZE = 16


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def make_pixel_planet(base, accent=None, kind="rocky", seed=0, ring=False):
	"""16x16 opaque square with chunky pixel noise (NOT a circle)."""
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()

	for y in range(SIZE):
		for x in range(SIZE):
			c = list(base)
			if kind == "gas" and accent:
				band = (y // 2) % 2
				if band:
					c = [
						clamp((base[0] + accent[0]) // 2),
						clamp((base[1] + accent[1]) // 2),
						clamp((base[2] + accent[2]) // 2),
					]
			elif kind == "ice" and accent and rnd.random() < 0.18:
				c = list(accent)
			elif kind == "earth" and accent and rnd.random() < 0.38:
				c = list(accent)
			elif kind == "rocky" and rnd.random() < 0.12:
				c = [clamp(c[0] - 40), clamp(c[1] - 40), clamp(c[2] - 40)]
			elif kind == "ocean" and accent and rnd.random() < 0.22:
				c = list(accent)

			n = rnd.randint(-18, 18)
			c = [clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n)]

			# Flat shade: darker bottom-right, lighter top-left
			if x + y > 20:
				c = [clamp(v * 0.72) for v in c]
			elif x + y < 8:
				c = [clamp(v * 1.12) for v in c]

			px[x, y] = (c[0], c[1], c[2], 255)

	if ring:
		style = ring if isinstance(ring, str) else "saturn"
		apply_ring_style(px, style, base, accent)

	return img


def make_earth_map():
	"""Hand-mapped continents on opaque 16×16 square (not random grass/water noise)."""
	# O ocean, L land, I ice
	rows = [
		"IIIIIIIIIIIIIIII",
		"IIIOOOLOOOOOLIII",
		"IOOOOOLOOOOOLLOI",
		"IOOLLLLOOOOLLLOI",
		"IOOLLLLOOOLLLLOI",
		"IOOLLLLOOLLLLLOI",
		"IOOOLLOOLLLLLLOI",
		"IOOOOLOLLLLLLLOI",
		"IOOOOLOLLLLLLOOI",
		"IOOOLLOLLLLLOOOI",
		"IOOOLLOOLLOOOOOI",
		"IOOOLOOOOOLLOOOI",
		"IOOOOOOOOOOLOOOI",
		"IOOOOOOOOOOOOOOI",
		"IIIOOOOOOOOOOIII",
		"IIIIIIIIIIIIIIII",
	]
	ocean_a, ocean_b = (28, 78, 168), (22, 62, 140)
	land_a, land_b, land_dry = (52, 140, 58), (78, 158, 52), (120, 150, 55)
	ice_a, ice_b = (230, 240, 250), (200, 220, 235)
	cloud = (210, 225, 240)

	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()

	def shade(c, x, y):
		r, g, b = c
		if x + y < 8:
			f = 1.10
		elif x + y > 22:
			f = 0.78
		else:
			f = 1.0
		return (clamp(r * f), clamp(g * f), clamp(b * f), 255)

	for y, row in enumerate(rows):
		for x, ch in enumerate(row):
			if ch == "I":
				c = ice_a if (x + y) % 3 else ice_b
			elif ch == "L":
				if y >= 6 and 5 <= x <= 8:
					c = land_dry
				elif (x + y * 3) % 5 == 0:
					c = land_b
				else:
					c = land_a
			else:
				c = ocean_a if (x + y) % 2 == 0 else ocean_b
			px[x, y] = shade(c, x, y)

	for x, y in [(3, 2), (4, 2), (9, 3), (10, 3), (11, 4), (2, 7), (12, 8), (13, 8), (6, 11)]:
		r, g, b, _ = px[x, y]
		px[x, y] = ((r * 2 + cloud[0]) // 3, (g * 2 + cloud[1]) // 3, (b * 2 + cloud[2]) // 3, 255)
	return img


def _dither(x, y, amp=6):
	"""Deterministic low-amplitude surface grain (no harsh 2-tone checker)."""
	h = (x * 92821 + y * 68917 + x * y * 733) & 0xFFFF
	return (h % (2 * amp + 1)) - amp


def _smooth_shade(c, x, y):
	"""Gentle top-left→bottom-right light, Earth-tile style (flat cube face)."""
	s = (x + y) / 30.0  # 0 (TL) .. 1 (BR)
	f = 1.12 - 0.30 * s
	return (clamp(c[0] * f), clamp(c[1] * f), clamp(c[2] * f), 255)


def make_face(rows, palette, amp=6):
	"""Earth-quality opaque 16×16 face: single-tone letters + soft grain + smooth light."""
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(rows):
		for x, ch in enumerate(row):
			base = palette.get(ch, (90, 90, 90))
			d = _dither(x, y, amp)
			c = (base[0] + d, base[1] + d, base[2] + d)
			px[x, y] = _smooth_shade(c, x, y)
	return img


def make_mercury_map():
	# H highland (warm gray), P plains, C crater floor, R bright ray/rim
	rows = [
		"HHHHHHHHHHHHHHHH",
		"HHHPPHHHHHHRHHHH",
		"HHPPPPHHHHRRRHHH",
		"HHPPPPHHHHHRHHHH",
		"HHHPPHHHCCHHHHHH",
		"HHHHHHHCCCCHHPPH",
		"HHHHHHHCCCCHPPPP",
		"HHCCHHHHCCHHPPPP",
		"HCCCCHHHHHHHHPPH",
		"HCCCCHHHHHHHHHHH",
		"HHCCHHHHHHHRHHHH",
		"HHHHHHHHHHRRRHHH",
		"HHHPPHHHHHHRHHHH",
		"HHPPPPHHHCCHHHHH",
		"HHHPPHHHCCCCHHHH",
		"HHHHHHHHHCCHHHHH",
	]
	return make_face(rows, {
		"H": (158, 150, 140),
		"P": (122, 114, 104),
		"C": (86, 80, 74),
		"R": (196, 188, 176),
	})


def make_venus_map():
	# A bright cloud, B mid cloud band, C dusky band, S sulfuric swirl
	rows = [
		"AAAAAAAAAAAAAAAA",
		"AAASSAAAAAAAAAAA",
		"AASSSAAAABBAAAAA",
		"ASSSAAAABBBBAAAA",
		"AAAAAAABBBBBAAAA",
		"AAAABBBBBBBAASSA",
		"AAABBBBBBAAASSSA",
		"AAAABBBBAAAASSAA",
		"AAAAAAAAAABBAAAA",
		"AASSAAAABBBBBAAA",
		"ASSSAAABBBBBBAAA",
		"AASSAAAABBBBBAAA",
		"AAAAAAAAAABBAAAA",
		"AAAABBAAAAAAAAAA",
		"AAABBBBAAAAAAAAA",
		"AAAABBAAAAAAAAAA",
	]
	return make_face(rows, {
		"A": (232, 202, 128),
		"B": (204, 168, 90),
		"C": (176, 138, 66),
		"S": (244, 224, 162),
	}, amp=5)


def make_mars_map():
	"""Original 32×32 Mars cube — dusty bands, pale caps, dark albedo (not a GC rip)."""
	n = 32
	img = Image.new("RGBA", (n, n), (0, 0, 0, 255))
	px = img.load()

	# Base dusty palette (muted terracotta — original values)
	cap_hi = (208, 186, 176)
	cap_lo = (188, 168, 160)
	dust_hi = (178, 122, 98)
	dust_mid = (158, 98, 74)
	dust_lo = (138, 82, 62)
	dark = (102, 52, 40)
	darker = (84, 40, 30)
	canyon = (72, 34, 26)

	def hash_n(x, y, salt=0):
		return (x * 374761393 + y * 668265263 + salt * 127412617) & 0x7FFFFFFF

	def lerp(a, b, t):
		return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))

	for y in range(n):
		for x in range(n):
			# Latitude bands
			ny = y / (n - 1)
			# Soft polar caps (wider, fading)
			cap_n = max(0.0, 1.0 - ny / 0.18)
			cap_s = max(0.0, 1.0 - (1.0 - ny) / 0.16)
			cap = max(cap_n, cap_s)

			# Horizontal dusty strata + gentle warp
			warp = ((hash_n(x, y // 2, 3) % 7) - 3) * 0.015
			band = (ny * 6.0 + warp + (hash_n(x // 4, y, 9) % 5) * 0.04) % 1.0
			if band < 0.22:
				base = dust_hi
			elif band < 0.55:
				base = dust_mid
			else:
				base = dust_lo

			# Dark albedo wedge (Syrtis-like) — left-center, original shape
			sx, sy = x - 7, y - 14
			if 4 <= x <= 14 and 10 <= y <= 22:
				if sx * 0.6 + (sy - 2) * 0.35 < 3.5 and sy > -2:
					base = dark if (hash_n(x, y, 1) & 3) else darker

			# Light highland blotch (Tharsis-ish) upper-right
			if 16 <= x <= 26 and 6 <= y <= 14:
				dx, dy = x - 21, y - 10
				if dx * dx + dy * dy < 28:
					base = dust_hi

			# Canyon streak across mid latitudes
			if 12 <= y <= 15 and 8 <= x <= 27:
				jag = (hash_n(x, 0, 5) % 3) - 1
				if abs((y - 13) - jag) <= 1:
					base = canyon if (hash_n(x, y, 2) & 1) else dark

			# Sparse micro-craters
			if hash_n(x, y, 11) % 97 == 0 and 3 < y < 28:
				base = darker

			# Dust grain (tight, not static)
			g = ((hash_n(x, y, 7) % 11) - 5)
			c = [clamp(v + g) for v in base]

			# Mix caps last so ice stays readable
			if cap > 0.05:
				ice = cap_hi if (hash_n(x, y, 13) & 1) else cap_lo
				t = min(1.0, cap * 1.15)
				c = list(lerp(tuple(c), ice, t))

			# Soft cube face light
			f = 1.08 - 0.22 * ((x + y) / (2 * (n - 1)))
			c = [clamp(v * f) for v in c]
			px[x, y] = (c[0], c[1], c[2], 255)
	# Crisp pixel palette (not muddy 500+ unique shades)
	q = img.convert("RGB").quantize(colors=24, method=Image.Quantize.MEDIANCUT).convert("RGBA")
	qp = q.load()
	for y in range(n):
		for x in range(n):
			r, g, b, _ = qp[x, y]
			qp[x, y] = (r, g, b, 255)
	return q


def make_moon_map():
	# H highland, M mare (dark sea), C crater floor, R bright ray
	rows = [
		"HHHHHHHHHHHHHHHH",
		"HHMMMMHHHHHHHHHH",
		"HMMMMMMHHHCCHHHH",
		"HMMMMMMMHCCCCHHH",
		"HMMMMMMMHCCCCHHH",
		"HHMMMMMMHHCCHHHH",
		"HHHMMMMHHHHHHRHH",
		"HHHHMMHHHHHRRRHH",
		"HHHHHHHHMMHHHRHH",
		"HHHHHHHMMMMHHHHH",
		"HHCCHHMMMMMMHHHH",
		"HCCCCHHMMMMHHHHH",
		"HCCCCHHHMMHHHHHH",
		"HHCCHHHHHHHHHHHH",
		"HHHHHHHHHHHHHHHH",
		"HHHHHHHHHHHHHHHH",
	]
	return make_face(rows, {
		"H": (196, 196, 202),
		"M": (108, 108, 118),
		"C": (78, 78, 86),
		"R": (226, 226, 232),
	})


def make_jupiter_map():
	"""Opaque noise cube: thick belts to every edge + Red Spot (no washed pole fade)."""
	# L=light zone, M=mid, D=dark belt, R=red spot core, S=spot rim
	# Belts run full width — corners stay filled so the tile reads as a hard square.
	rows = [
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
	]
	pal = {
		"L": (210, 175, 125),  # light zone (not near-white)
		"M": (185, 140, 95),   # mid ochre
		"D": (140, 92, 58),    # dark belt
		"R": (185, 62, 42),    # red spot core
		"S": (200, 105, 65),   # spot rim
	}
	rnd = random.Random(4044)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(rows):
		for x, ch in enumerate(row):
			c = list(pal[ch])
			n = rnd.randint(-16, 16)
			c = [clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n)]
			# Clumpy turbulence inside belts (breaks flat unfinished rows)
			if rnd.random() < 0.16:
				c = [clamp(v - 24) for v in c]
			elif rnd.random() < 0.10:
				c = [clamp(v + 18) for v in c]
			# Cube-face shade like other map icons — keeps corners opaque & readable
			if x + y > 20:
				c = [clamp(int(v * 0.78)) for v in c]
			elif x + y < 8:
				c = [clamp(int(v * 1.08)) for v in c]
			px[x, y] = (c[0], c[1], c[2], 255)
	return img


def make_pluto_map():
	"""Quiet New Horizons Pluto: soft tholins, readable heart — no chaotic voids."""
	# B=beige base, T=soft tholin, D=muted dark, W=Tombaugh white, C=cream ice
	rows = [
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
	]
	pal = {
		"B": (168, 148, 128),  # muted warm grey-beige
		"T": (175, 125, 95),   # soft tholin
		"D": (105, 78, 62),    # muted dark (not black)
		"W": (236, 230, 220),  # Tombaugh ice
		"C": (200, 185, 165),  # cream N2
	}
	# Soft grain only — Earth-style face, not random hell-noise
	return make_face(rows, pal, amp=5)


def make_ceres_map():
	"""Grey dusty crust + Occator bright salt patch + crater darks."""
	rnd = random.Random(7077)
	rows = [
		"GGGGGGGGGGGGGGGG",
		"GGGDDGGGGGGGGGGG",
		"GGDDDDGGGGSSGGGG",
		"GGDDDGGGGSSSSGGG",
		"GGGDGGGGGSSSSGGG",
		"GGGGGGGGGGSSGGGG",
		"GGGGDDGGGGGGGGGG",
		"GGGDDDDGGGGGGGGG",
		"GGDDDDDGGGGDDGGG",
		"GGGDDDGGGGDDDDGG",
		"GGGGDGGGGGDDDGGG",
		"GGGGGGGGGGGDGGGG",
		"GGGSSGGGGGGGGGGG",
		"GGSSSSGGGGGGGGGG",
		"GGGSSGGGGDDGGGGG",
		"GGGGGGGGGDDDGGGG",
	]
	pal = {
		"G": (138, 136, 142),  # grey regolith
		"D": (88, 84, 90),     # crater / dark
		"S": (210, 215, 225),  # bright salts (Occator)
	}
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(rows):
		for x, ch in enumerate(row):
			c = list(pal[ch])
			n = rnd.randint(-14, 14)
			c = [clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n)]
			if ch == "G" and rnd.random() < 0.12:
				c = [clamp(v - 20) for v in c]
			px[x, y] = _smooth_shade(c, x, y)
	return img


def make_deedee_map():
	"""Distant Kuiper body — cold dark crust, sparse bright ice flecks."""
	rnd = random.Random(9292)
	rows = [
		"NNNNNNNNNNNNNNNN",
		"NNNDDNNNNNIIINNN",
		"NNDDDDNNNNIIIIIN",
		"NNDDDNNNNNIIINNN",
		"NNNDNNNNNNNNNNNN",
		"NNNNNNNNDDDNNNNN",
		"NNNNNNNDDDDDNNNN",
		"NNNIIINNDDDDNNNN",
		"NNIIIIINNNDNNNNN",
		"NNNIIINNNNNNNNNN",
		"NNNNNNNNNNDDDNNN",
		"NNNNNNNNNDDDDDNN",
		"NNNDDNNNNNDDDNNN",
		"NNDDDDNNNNNDNNNN",
		"NNNDDNNNNNNNNNNN",
		"NNNNNNNNNNNNNNNN",
	]
	pal = {
		"N": (42, 36, 52),     # near-black purple dust
		"D": (28, 24, 34),     # deeper shadow
		"I": (120, 110, 145),  # cold ice flecks
	}
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(rows):
		for x, ch in enumerate(row):
			c = list(pal[ch])
			n = rnd.randint(-12, 12)
			c = [clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n)]
			if ch == "N" and rnd.random() < 0.10:
				c = list(pal["D"])
			px[x, y] = _smooth_shade(c, x, y)
	return img


def make_umbriel_map():
	# Soft mid-tone charcoal (Mercury style) — Wunda is a subtle bright patch, NOT a white ring sticker
	rnd = random.Random(11041)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	base, dark, light = (98, 96, 108), (68, 66, 76), (148, 146, 160)
	patches = [(4, 4, 3.6, 1), (5, 5, 1.6, -1), (12, 5, 2.2, -1), (4, 12, 2.4, -1), (11, 12, 2.0, -1), (8, 9, 1.8, -1)]
	field = [[0.0] * SIZE for _ in range(SIZE)]
	for cx, cy, r, sign in patches:
		for y in range(SIZE):
			for x in range(SIZE):
				d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
				if d >= r:
					continue
				t = (1.0 - d / r) ** 2
				w = sign * t
				if abs(w) > abs(field[y][x]):
					field[y][x] = w
	for y in range(SIZE):
		for x in range(SIZE):
			n = rnd.randint(-14, 14)
			w = field[y][x]
			if w > 0.15:
				c = [
					clamp(base[0] + (light[0] - base[0]) * (0.25 + 0.45 * w)),
					clamp(base[1] + (light[1] - base[1]) * (0.25 + 0.45 * w)),
					clamp(base[2] + (light[2] - base[2]) * (0.25 + 0.45 * w)),
				]
			elif w < -0.15:
				t = 0.35 + 0.45 * (-w)
				c = [
					clamp(base[0] + (dark[0] - base[0]) * t),
					clamp(base[1] + (dark[1] - base[1]) * t),
					clamp(base[2] + (dark[2] - base[2]) * t),
				]
			else:
				c = list(base)
				if rnd.random() < 0.10:
					c = list(dark)
				elif rnd.random() < 0.08:
					c = [
						(base[0] + light[0]) // 2,
						(base[1] + light[1]) // 2,
						(base[2] + light[2]) // 2,
					]
			c = [clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n)]
			px[x, y] = _smooth_shade(c, x, y)
	return img




def make_titania_map():
	# Soft cool-gray plains (Moon style) — Messina/Uriel as subtle albedo, not map stickers
	rnd = random.Random(18102)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	base, dark, light = (168, 172, 184), (118, 122, 136), (208, 214, 226)
	patches = [
		(4, 4, 3.4, 1), (5, 5, 1.5, 0.45),
		(10, 2, 2.5, -1), (11, 3, 2.2, -1), (12, 4, 2.0, -1),
		(3, 10, 2.4, -1), (4, 11, 2.6, -1), (5, 12, 2.2, -1),
		(13, 11, 2.0, -1), (8, 7, 1.6, -1), (14, 7, 1.5, -1),
	]
	field = [[0.0] * SIZE for _ in range(SIZE)]
	for cx, cy, r, sign in patches:
		for y in range(SIZE):
			for x in range(SIZE):
				d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
				if d >= r:
					continue
				t = (1.0 - d / r) ** 2
				w = sign * t
				if abs(w) > abs(field[y][x]):
					field[y][x] = w
	for y in range(SIZE):
		for x in range(SIZE):
			n = rnd.randint(-14, 14)
			w = field[y][x]
			if w > 0.15:
				c = [
					clamp(base[0] + (light[0] - base[0]) * (0.25 + 0.45 * w)),
					clamp(base[1] + (light[1] - base[1]) * (0.25 + 0.45 * w)),
					clamp(base[2] + (light[2] - base[2]) * (0.25 + 0.45 * w)),
				]
			elif w < -0.15:
				t = 0.35 + 0.45 * (-w)
				c = [
					clamp(base[0] + (dark[0] - base[0]) * t),
					clamp(base[1] + (dark[1] - base[1]) * t),
					clamp(base[2] + (dark[2] - base[2]) * t),
				]
			else:
				c = list(base)
				if rnd.random() < 0.10:
					c = list(dark)
				elif rnd.random() < 0.08:
					c = [
						(base[0] + light[0]) // 2,
						(base[1] + light[1]) // 2,
						(base[2] + light[2]) // 2,
					]
			c = [clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n)]
			px[x, y] = _smooth_shade(c, x, y)
	return img




def make_oberon_map():
	# Darker soft Mercury noise; Hamlet/Othello as subtle dark albedo — no stickers
	rnd = random.Random(22001)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	base, dark, light = (112, 110, 122), (78, 76, 88), (150, 148, 162)
	patches = [
		(4, 4, 3.5, -1), (5, 5, 1.8, -1), (4, 3, 2.2, 0.55), (3, 4, 2.0, 0.5),
		(12, 7, 3.0, -1), (11, 8, 1.6, -1), (13, 6, 1.8, 0.45),
		(8, 12, 2.2, -1), (14, 13, 1.8, -1),
	]
	field = [[0.0] * SIZE for _ in range(SIZE)]
	for cx, cy, r, sign in patches:
		for y in range(SIZE):
			for x in range(SIZE):
				d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
				if d >= r:
					continue
				t = (1.0 - d / r) ** 2
				w = sign * t
				if abs(w) > abs(field[y][x]):
					field[y][x] = w
	for y in range(SIZE):
		for x in range(SIZE):
			n = rnd.randint(-14, 14)
			w = field[y][x]
			if w > 0.15:
				c = [
					clamp(base[0] + (light[0] - base[0]) * (0.25 + 0.4 * w)),
					clamp(base[1] + (light[1] - base[1]) * (0.25 + 0.4 * w)),
					clamp(base[2] + (light[2] - base[2]) * (0.25 + 0.4 * w)),
				]
			elif w < -0.15:
				t = 0.4 + 0.45 * (-w)
				c = [
					clamp(base[0] + (dark[0] - base[0]) * t),
					clamp(base[1] + (dark[1] - base[1]) * t),
					clamp(base[2] + (dark[2] - base[2]) * t),
				]
			else:
				c = list(base)
				if rnd.random() < 0.12:
					c = list(dark)
				elif rnd.random() < 0.07:
					c = [(base[0] + light[0]) // 2, (base[1] + light[1]) // 2, (base[2] + light[2]) // 2]
			c = [clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n)]
			px[x, y] = _smooth_shade(c, x, y)
	return img



def apply_ring_style(px, style, base, accent):
	"""Bake distinct ring hints into 16x16 GUI squares."""
	if style == "jupiter":
		c = (clamp(base[0] - 20), clamp(base[1] - 25), clamp(base[2] - 30), 180)
		for x in range(SIZE):
			px[x, 0] = c
			px[x, SIZE - 1] = c
	elif style == "saturn":
		ring_c = (
			clamp((base[0] + (accent[0] if accent else base[0])) // 2 + 20),
			clamp((base[1] + (accent[1] if accent else base[1])) // 2 + 15),
			clamp((base[2] + (accent[2] if accent else base[2])) // 2 + 10),
			255,
		)
		gap = (clamp(ring_c[0] - 50), clamp(ring_c[1] - 45), clamp(ring_c[2] - 40), 255)
		for x in range(SIZE):
			px[x, 1] = ring_c
			px[x, 2] = ring_c
			px[x, 3] = gap
			px[x, SIZE - 4] = gap
			px[x, SIZE - 3] = ring_c
			px[x, SIZE - 2] = ring_c
	elif style == "uranus":
		c = (200, 235, 240, 220)
		c2 = (140, 200, 220, 200)
		for y in range(SIZE):
			px[0, y] = c
			px[1, y] = c2
			px[SIZE - 2, y] = c2
			px[SIZE - 1, y] = c
	elif style == "neptune":
		c = (120, 160, 220, 200)
		for x in range(SIZE):
			if 3 <= x <= 6 or 10 <= x <= 13:
				px[x, 1] = c
				px[x, SIZE - 2] = c


def save(name, img):
	os.makedirs(OUT_DIR, exist_ok=True)
	path = os.path.join(OUT_DIR, name)
	img.save(path)
	print("Wrote", path, img.size)


def main():
	planets = {
		"planet_mercury.png": dict(base=(155, 150, 145), accent=(110, 105, 100), kind="rocky", seed=1),
		"planet_venus.png": dict(base=(210, 175, 90), accent=(180, 130, 55), kind="gas", seed=2),
		"planet_mars.png": dict(base=(180, 90, 50), accent=(140, 60, 35), kind="rocky", seed=21),
		"planet_jupiter.png": dict(base=(210, 170, 125), accent=(160, 120, 85), kind="gas", seed=3, ring="jupiter"),
		"planet_saturn.png": dict(base=(230, 210, 160), accent=(190, 170, 120), kind="gas", seed=4, ring="saturn"),
		"planet_uranus.png": dict(base=(120, 200, 215), accent=(80, 170, 200), kind="gas", seed=5, ring="uranus"),
		"planet_neptune.png": dict(base=(70, 110, 210), accent=(30, 70, 170), kind="gas", seed=6, ring="neptune"),
		"planet_ceres.png": dict(base=(135, 135, 140), accent=(170, 190, 215), kind="rocky", seed=7),
		"planet_pluto.png": dict(base=(160, 185, 205), accent=(210, 225, 240), kind="ice", seed=8),
		"planet_asteroid_belt.png": dict(base=(95, 95, 105), accent=(70, 70, 80), kind="rocky", seed=9),
		"planet_moon.png": dict(base=(180, 180, 185), accent=(140, 140, 150), kind="rocky", seed=100),
		"planet_alpha_centauri_a_b.png": dict(base=(100, 140, 90), accent=(70, 110, 60), kind="earth", seed=200),
		"planet_alpha_centauri_a_c.png": dict(base=(200, 120, 50), accent=(160, 80, 30), kind="rocky", seed=201),
		"planet_alpha_centauri_a_d.png": dict(base=(80, 100, 130), accent=(50, 70, 100), kind="rocky", seed=202),
		"planet_alpha_centauri_b_b.png": dict(base=(180, 120, 70), accent=(140, 90, 45), kind="rocky", seed=203),
		"planet_alpha_centauri_b_c.png": dict(base=(210, 90, 40), accent=(160, 50, 20), kind="rocky", seed=204),
		"planet_kepler_22b.png": dict(base=(50, 110, 160), accent=(30, 80, 120), kind="ocean", seed=210),
		"planet_kepler_138b.png": dict(base=(55, 100, 145), accent=(35, 75, 110), kind="ocean", seed=211),
		"planet_kepler_138c.png": dict(base=(60, 105, 150), accent=(40, 80, 115), kind="ocean", seed=212),
		"planet_kepler_138d.png": dict(base=(50, 95, 140), accent=(30, 70, 105), kind="ocean", seed=213),
		"planet_k2_18b.png": dict(base=(40, 90, 130), accent=(25, 65, 100), kind="ocean", seed=214),
		"planet_k2_18c.png": dict(base=(55, 100, 140), accent=(35, 75, 110), kind="ocean", seed=215),
		"planet_gj_1214b.png": dict(base=(70, 100, 140), accent=(45, 70, 110), kind="gas", seed=216),
		"planet_toi_1452b.png": dict(base=(50, 105, 155), accent=(30, 80, 120), kind="ocean", seed=217),
		"planet_barnard_b.png": dict(base=(150, 70, 45), accent=(110, 48, 32), kind="rocky", seed=250),
		"planet_barnard_c.png": dict(base=(130, 108, 82), accent=(95, 78, 58), kind="rocky", seed=251),
		"planet_barnard_d.png": dict(base=(110, 130, 155), accent=(170, 195, 220), kind="ice", seed=252),
		"planet_deedee.png": dict(base=(28, 22, 36), accent=(90, 40, 120), kind="rocky", seed=999),
	}

	moons = {
		"moon_io.png": dict(base=(200, 140, 70), accent=(160, 90, 45), kind="rocky", seed=101),
		"moon_europa.png": dict(base=(185, 205, 225), accent=(150, 175, 200), kind="ice", seed=102),
		"moon_ganymede.png": dict(base=(160, 175, 210), accent=(210, 225, 240), kind="ice", seed=103),
		"moon_callisto.png": dict(base=(120, 120, 135), accent=(90, 90, 105), kind="rocky", seed=104),
		"moon_titan.png": dict(base=(210, 155, 90), accent=(170, 120, 70), kind="gas", seed=105),
		"moon_enceladus.png": dict(base=(200, 220, 240), accent=(160, 190, 220), kind="ice", seed=106),
		"moon_rhea.png": dict(base=(190, 210, 235), accent=(150, 180, 210), kind="ice", seed=107),
		"moon_iapetus.png": dict(base=(210, 220, 235), accent=(45, 40, 38), kind="rocky", seed=960),
		"moon_miranda.png": dict(base=(150, 150, 155), accent=(190, 200, 215), kind="rocky", seed=108),
		"moon_ariel.png": dict(base=(155, 155, 165), accent=(195, 205, 220), kind="rocky", seed=109),
		"moon_oberon.png": dict(base=(55, 55, 65), accent=(95, 105, 125), kind="rocky", seed=110),
		"moon_titania.png": dict(base=(135, 140, 160), accent=(175, 190, 215), kind="ice", seed=111),
		"moon_triton.png": dict(base=(170, 190, 220), accent=(210, 225, 240), kind="ice", seed=112),
		"moon_nereid.png": dict(base=(130, 135, 150), accent=(175, 185, 205), kind="rocky", seed=113),
		"phobos.png": dict(base=(100, 90, 80), accent=(70, 60, 55), kind="rocky", seed=120),
		"deimos.png": dict(base=(110, 100, 90), accent=(80, 70, 65), kind="rocky", seed=121),
	}

	save("planet_earth.png", make_earth_map())
	# mercury/venus/moon still from 2.0.5 jar; mars uses hand-mapped face (ice + albedo + canyon)
	save("planet_mars.png", make_mars_map())
	save("planet_jupiter.png", make_jupiter_map())
	# planet_pluto.png restored from galacticube-fabric-2.0.5.jar — do not overwrite
	save("planet_ceres.png", make_ceres_map())
	save("planet_deedee.png", make_deedee_map())
	save("moon_umbriel.png", make_umbriel_map())
	save("moon_titania.png", make_titania_map())
	save("moon_oberon.png", make_oberon_map())

	skip_mapped = {
		"planet_mercury.png",
		"planet_venus.png",
		"planet_mars.png",
		"planet_moon.png",
		"planet_jupiter.png",
		"planet_pluto.png",
		"planet_ceres.png",
		"planet_deedee.png",
		"moon_umbriel.png",
		"moon_titania.png",
		"moon_oberon.png",
	}

	for filename, cfg in {**planets, **moons}.items():
		if filename in skip_mapped:
			continue
		img = make_pixel_planet(**cfg)
		if filename == "moon_iapetus.png":
			px = img.load()
			for y in range(SIZE):
				for x in range(SIZE // 2):
					r, g, b, a = px[x, y]
					px[x, y] = (clamp(r * 0.28), clamp(g * 0.28), clamp(b * 0.28), 255)
		save(filename, img)


if __name__ == "__main__":
	main()

#!/usr/bin/env python3
"""
Remake Umbriel + Titania GUI icons and block textures to match Galacticube
house style (jar Mercury/Moon / Ariel blocks):

GUI: opaque 16×16 soft mid-tone noise + gentle TL→BR shade.
     Features are subtle albedo patches — NEVER high-contrast map stickers.
Blocks: tight Ariel-style 1-step palette ramps (~25–40 colors), not heavy dither.
"""

from __future__ import annotations

import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
GUI = ROOT / "src/main/resources/assets/galacticube/textures/gui"
BLOCK = ROOT / "src/main/resources/assets/galacticube/textures/block"
SIZE = 16


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def mix(a, b, t):
	return tuple(clamp(a[i] + (b[i] - a[i]) * t) for i in range(3))


def soft_shade(c, x, y):
	"""Jar Mercury/Moon light: brighter TL, darker BR — gentle."""
	s = (x + y) / 30.0
	f = 1.10 - 0.28 * s
	return (clamp(c[0] * f), clamp(c[1] * f), clamp(c[2] * f), 255)


def make_gui_face(seed, base, dark, light, patches):
	"""
	Mercury-style soft rocky face.
	patches: list of (x,y,r, color_key) where color_key in {'dark','light','mid'}
	"""
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	mid = mix(base, light, 0.35)

	# precompute soft patch field
	field = [[0.0] * SIZE for _ in range(SIZE)]
	for cx, cy, r, kind in patches:
		for y in range(SIZE):
			for x in range(SIZE):
				d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
				if d >= r:
					continue
				t = 1.0 - d / r
				t = t * t
				w = t * (1.0 if kind == "light" else (-1.0 if kind == "dark" else 0.45))
				if abs(w) > abs(field[y][x]):
					field[y][x] = w

	for y in range(SIZE):
		for x in range(SIZE):
			n = rnd.randint(-14, 14)
			w = field[y][x]
			if w > 0.15:
				c = list(mix(base, light, 0.25 + 0.45 * w))
			elif w < -0.15:
				c = list(mix(base, dark, 0.35 + 0.45 * (-w)))
			else:
				c = list(base)
				# sparse mid flecks like mercury
				if rnd.random() < 0.10:
					c = list(mix(base, dark, 0.35))
				elif rnd.random() < 0.08:
					c = list(mid)
			c = [clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n)]
			px[x, y] = soft_shade(c, x, y)
	return img


def make_umbriel_gui():
	# Dark charcoal but NOT near-black; Wunda = soft brighter patch (not white ring)
	return make_gui_face(
		seed=11041,
		base=(98, 96, 108),
		dark=(68, 66, 76),
		light=(148, 146, 160),
		patches=[
			(4, 4, 3.6, "light"),   # Wunda highlight
			(5, 5, 1.6, "dark"),    # Wunda floor dip (subtle)
			(12, 5, 2.2, "dark"),
			(4, 12, 2.4, "dark"),
			(11, 12, 2.0, "dark"),
			(8, 9, 1.8, "dark"),
		],
	)


def make_titania_gui():
	# Cool light-gray plains; Messina = soft darker bands; Uriel = soft bright patch
	return make_gui_face(
		seed=18102,
		base=(168, 172, 184),
		dark=(118, 122, 136),
		light=(208, 214, 226),
		patches=[
			(4, 4, 3.4, "light"),   # Uriel
			(5, 5, 1.5, "mid"),
			# Messina-ish soft darker streaks (not black trenches)
			(10, 2, 2.5, "dark"),
			(11, 3, 2.2, "dark"),
			(12, 4, 2.0, "dark"),
			(3, 10, 2.4, "dark"),
			(4, 11, 2.6, "dark"),
			(5, 12, 2.2, "dark"),
			(13, 11, 2.0, "dark"),
			(8, 7, 1.6, "dark"),
			(14, 7, 1.5, "dark"),
		],
	)


def ariel_style_block(path: Path, base, secondary, seed, amp=8, cracks=False, crack=None):
	"""Tight palette ramp like ariel_dust (~30 colors), soft noise."""
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y in range(SIZE):
		for x in range(SIZE):
			# smooth field 0..1
			t = 0.45 + 0.18 * ((x * 3 + y * 5 + seed) % 7) / 7.0
			t += 0.12 * (((x + y * 2) ^ seed) % 5) / 5.0
			t = max(0.0, min(1.0, t))
			c = list(mix(base, secondary, t))
			n = rnd.randint(-amp, amp)
			c = [clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n)]
			# keep channels close (Ariel ice look)
			avg = (c[0] + c[1] + c[2]) // 3
			bias = (base[0] - base[1], base[1] - base[2])
			c = [
				clamp(avg + (base[0] - avg) // 3 + bias[0] // 8),
				clamp(avg + (base[1] - avg) // 3),
				clamp(avg + (base[2] - avg) // 3 - bias[1] // 8),
			]
			px[x, y] = (c[0], c[1], c[2], 255)
	if cracks and crack:
		for _ in range(2):
			x, y = rnd.randint(0, 15), rnd.randint(0, 15)
			dx, dy = rnd.choice([-1, 0, 1]), rnd.choice([-1, 1])
			for _i in range(rnd.randint(5, 10)):
				if 0 <= x < 16 and 0 <= y < 16:
					r, g, b, _ = px[x, y]
					px[x, y] = (*mix((r, g, b), crack, 0.4), 255)
				x += dx
				y += dy
	path.parent.mkdir(parents=True, exist_ok=True)
	img.save(path)
	# quantize-ish report
	cols = {img.getpixel((x, y))[:3] for y in range(16) for x in range(16)}
	print(f"Wrote {path.relative_to(ROOT)}  unique={len(cols)}")


def patch_gui_generators():
	"""Rewrite make_umbriel_map / make_titania_map in generate_planet_gui_textures.py."""
	path = ROOT / "scripts/generate_planet_gui_textures.py"
	text = path.read_text(encoding="utf-8")

	umbriel_fn = '''def make_umbriel_map():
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


'''

	titania_fn = '''def make_titania_map():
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


'''

	import re
	text2, n1 = re.subn(
		r"def make_umbriel_map\(\):.*?return make_face\(rows, \{.*?\}, amp=4\)\n",
		umbriel_fn.rstrip() + "\n\n\n",
		text,
		count=1,
		flags=re.S,
	)
	text3, n2 = re.subn(
		r"def make_titania_map\(\):.*?return make_face\(rows, \{.*?\}, amp=4\)\n",
		titania_fn.rstrip() + "\n\n\n",
		text2,
		count=1,
		flags=re.S,
	)
	if n1 != 1 or n2 != 1:
		raise SystemExit(f"Failed to patch generators (umbriel={n1}, titania={n2})")
	path.write_text(text3, encoding="utf-8")
	print("Patched generate_planet_gui_textures.py")


def main():
	# GUI
	u = make_umbriel_gui()
	t = make_titania_gui()
	u.save(GUI / "moon_umbriel.png")
	t.save(GUI / "moon_titania.png")
	print("Wrote moon_umbriel.png / moon_titania.png")

	# Blocks — Umbriel: raised from near-black into readable charcoal (still darker than Ariel)
	ariel_style_block(BLOCK / "umbriel_stone.png", (72, 70, 80), (52, 50, 58), 9001, amp=6, cracks=True, crack=(35, 34, 40))
	ariel_style_block(BLOCK / "umbriel_dust.png", (88, 86, 96), (68, 66, 76), 9002, amp=5)
	ariel_style_block(BLOCK / "umbriel_dark_ice.png", (96, 94, 108), (74, 72, 84), 9003, amp=5, cracks=True, crack=(210, 212, 220))
	ariel_style_block(BLOCK / "umbriel_wunda_ice.png", (210, 208, 218), (230, 228, 236), 9004, amp=4, cracks=True, crack=(245, 245, 250))

	# Blocks — Titania: Ariel-like cool gray / ice
	ariel_style_block(BLOCK / "titania_stone.png", (120, 124, 136), (96, 100, 112), 9101, amp=6, cracks=True, crack=(60, 62, 70))
	ariel_style_block(BLOCK / "titania_dust.png", (168, 172, 182), (148, 152, 164), 9102, amp=5)
	ariel_style_block(BLOCK / "titania_ice.png", (198, 208, 220), (218, 226, 236), 9103, amp=4, cracks=True, crack=(235, 242, 250))
	ariel_style_block(BLOCK / "titania_chasma_ice.png", (108, 112, 128), (88, 92, 106), 9104, amp=5, cracks=True, crack=(160, 168, 180))
	ariel_style_block(BLOCK / "titania_uriel_ice.png", (214, 220, 230), (232, 236, 244), 9105, amp=4, cracks=True, crack=(245, 248, 252))

	patch_gui_generators()

	# sanity
	for name in ("moon_umbriel.png", "moon_titania.png"):
		im = Image.open(GUI / name)
		px = im.load()
		vals = [sum(px[x, y][:3]) / 3 for y in range(16) for x in range(16)]
		print(f"{name}: mean={sum(vals)/len(vals):.1f} min={min(vals):.1f} max={max(vals):.1f} uniq={len({px[x,y][:3] for y in range(16) for x in range(16)})}")


if __name__ == "__main__":
	main()

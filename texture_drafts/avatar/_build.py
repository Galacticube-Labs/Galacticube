"""Galacticube mod avatar drafts — house style.

Isometric / flat opaque cubes using approved Mars v3d_bevel face.
Draft ONLY under texture_drafts/avatar/. Never writes assets/modid/icon.png.
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parent
ROOT = OUT.parents[1]
MARS_FACE = ROOT / "texture_drafts" / "gui_mars" / "mars_v3d_bevel.png"
EARTH_FACE = ROOT / "src/main/resources/assets/galacticube/textures/gui/planet_earth.png"
MOON_FACE = ROOT / "src/main/resources/assets/galacticube/textures/gui/planet_moon.png"

PAL = {
	"0": (98, 36, 32),
	"1": (128, 50, 38),
	"2": (156, 68, 46),
	"3": (182, 88, 54),
	"4": (204, 114, 72),
	"5": (222, 140, 92),
}
MARS_GRID = [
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
]


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(round(v))))


def hue_shade(c, factor, cool=(0.85, 1.10, 0.92), warm=(245, 210, 165)):
	r, g, b = c[:3]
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


def render_face_from_grid():
	import random

	rnd = random.Random(9012)
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(MARS_GRID):
		for x, ch in enumerate(row):
			base = PAL[ch]
			n = rnd.randint(-10, 10)
			c = (clamp(base[0] + n), clamp(base[1] + n * 0.85), clamp(base[2] + n * 0.78))
			c = hue_shade(c, 1.15 - 0.36 * ((x + y) / 30.0))
			if x == 0 or y == 0:
				c = hue_shade(c, 1.15)
			elif x == 15 or y == 15:
				c = hue_shade(c, 0.78)
			px[x, y] = (*c, 255)
	return img


def load_face(path: Path) -> Image.Image:
	if path.is_file():
		im = Image.open(path).convert("RGBA")
		px = im.load()
		for y in range(im.height):
			for x in range(im.width):
				r, g, b, _a = px[x, y]
				px[x, y] = (r, g, b, 255)
		return im
	return render_face_from_grid()


def mul_rgb(c, f):
	return (clamp(c[0] * f), clamp(c[1] * f), clamp(c[2] * f), 255)


def iso_cube(face: Image.Image, scale: int = 2, *, top_mul=1.14, side_mul=0.66, front_mul=0.95) -> Image.Image:
	"""Minecraft-style isometric cube from one opaque face (nearest scale)."""
	n0 = face.width
	f = face.resize((n0 * scale, n0 * scale), Image.NEAREST)
	s = f.width
	fp = f.load()

	w = s * 2
	h = s * 2
	out = Image.new("RGBA", (w, h), (0, 0, 0, 0))
	px = out.load()

	# TOP diamond
	for v in range(s):
		for u in range(s):
			col = mul_rgb(fp[u, v], top_mul)
			x = (s - 1) + u - v
			y = (u + v) // 2
			px[x, y] = col
			if x + 1 < w:
				px[x + 1, y] = col

	# FRONT (left)
	for v in range(s):
		for u in range(s):
			col = mul_rgb(fp[u, v], front_mul)
			x = u
			y = (s // 2) + (u // 2) + v
			if 0 <= x < w and 0 <= y < h:
				px[x, y] = col

	# SIDE (right)
	for v in range(s):
		for u in range(s):
			col = mul_rgb(fp[u, v], side_mul)
			x = s + u
			y = (s // 2) + ((s - 1 - u) // 2) + v
			if 0 <= x < w and 0 <= y < h:
				px[x, y] = col

	bbox = out.getbbox()
	return out.crop(bbox) if bbox else out


def space_bg(w: int, h: int) -> Image.Image:
	img = Image.new("RGBA", (w, h), (5, 8, 18, 255))
	px = img.load()
	for y in range(h):
		for x in range(w):
			dx = abs(x - (w - 1) / 2) / (w / 2)
			dy = abs(y - (h - 1) / 2) / (h / 2)
			d = max(dx, dy)
			if d > 0.72:
				t = (d - 0.72) / 0.28
				px[x, y] = (
					clamp(5 * (1 - 0.55 * t)),
					clamp(8 * (1 - 0.55 * t)),
					clamp(18 * (1 - 0.4 * t)),
					255,
				)
	stars = [
		(3, 4, 200), (8, 2, 140), (14, 6, 255), (20, 3, 160),
		(28, 5, 210), (35, 2, 120), (42, 7, 240), (50, 4, 150),
		(58, 6, 190), (5, 14, 130), (55, 12, 170), (2, 28, 220),
		(60, 30, 140), (10, 48, 180), (52, 50, 200), (24, 56, 110),
		(40, 58, 230), (16, 22, 100), (48, 24, 160), (32, 10, 190),
		(7, 38, 150), (57, 42, 210),
	]
	for x, y, v in stars:
		if 0 <= x < w and 0 <= y < h:
			px[x, y] = (int(v * 0.92), int(v * 0.95), v, 255)
	for cx, cy in ((18, 12), (46, 40)):
		if 0 <= cx < w and 0 <= cy < h:
			px[cx, cy] = (255, 255, 255, 255)
			for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
				xx, yy = cx + dx, cy + dy
				if 0 <= xx < w and 0 <= yy < h:
					px[xx, yy] = (140, 150, 180, 255)
	return img


def paste(dst, src, xy):
	dst.paste(src, xy, src if src.mode == "RGBA" else None)


def fit_center(bg: Image.Image, sprite: Image.Image, margin: int = 3) -> Image.Image:
	canvas = bg.width
	max_w = canvas - margin * 2
	max_h = canvas - margin * 2
	sp = sprite
	if sp.width > max_w or sp.height > max_h:
		factor = min(max_w / sp.width, max_h / sp.height)
		nw = max(1, int(sp.width * factor))
		nh = max(1, int(sp.height * factor))
		sp = sp.resize((nw, nh), Image.NEAREST)
	cx = (canvas - sp.width) // 2
	cy = (canvas - sp.height) // 2
	paste(bg, sp, (cx, cy))
	return bg


def build_avatar_iso(canvas: int = 64) -> Image.Image:
	bg = space_bg(canvas, canvas)
	face = load_face(MARS_FACE)
	cube = iso_cube(face, scale=2, top_mul=1.16, side_mul=0.66, front_mul=0.95)
	return fit_center(bg, cube, margin=2)


def build_avatar_flat(canvas: int = 64) -> Image.Image:
	bg = space_bg(canvas, canvas)
	face = load_face(MARS_FACE)
	hero = face.resize((40, 40), Image.NEAREST)
	rim = Image.new("RGBA", (42, 42), (0, 0, 0, 255))
	rp, hp = rim.load(), hero.load()
	for y in range(40):
		for x in range(40):
			rp[x + 1, y + 1] = hp[x, y]
	for i in range(42):
		tl = hp[min(39, max(0, i - 1)), 0][:3]
		ll = hp[0, min(39, max(0, i - 1))][:3]
		bl = hp[min(39, max(0, i - 1)), 39][:3]
		rl = hp[39, min(39, max(0, i - 1))][:3]
		rp[i, 0] = (*hue_shade(tl, 1.2), 255)
		rp[0, i] = (*hue_shade(ll, 1.2), 255)
		rp[i, 41] = (*hue_shade(bl, 0.65), 255)
		rp[41, i] = (*hue_shade(rl, 0.65), 255)

	x = (canvas - rim.width) // 2
	y = (canvas - rim.height) // 2
	paste(bg, rim, (x, y))

	if EARTH_FACE.is_file():
		earth = Image.open(EARTH_FACE).convert("RGBA").resize((8, 8), Image.NEAREST)
		paste(bg, earth, (6, 22))
	if MOON_FACE.is_file():
		moon = Image.open(MOON_FACE).convert("RGBA").resize((6, 6), Image.NEAREST)
		paste(bg, moon, (52, 38))
	return bg


def main():
	OUT.mkdir(parents=True, exist_ok=True)

	variants = {
		"avatar_iso": build_avatar_iso(64),
		"avatar_flat": build_avatar_flat(64),
	}

	for name, im in variants.items():
		im.save(OUT / f"{name}_64.png")
		for s in (128, 256, 512):
			im.resize((s, s), Image.NEAREST).save(OUT / f"{name}_{s}.png")
		print("wrote", name)

	pref = variants["avatar_iso"]
	pref.save(OUT / "avatar_64.png")
	for s in (128, 256, 512):
		pref.resize((s, s), Image.NEAREST).save(OUT / f"avatar_{s}.png")

	prev = Image.new("RGBA", (760, 460), (10, 12, 20, 255))
	draw = ImageDraw.Draw(prev)
	draw.text((16, 10), "Galacticube avatar v2 — drafts only (never touch assets/modid/icon.png)", fill=(210, 220, 235, 255))

	x = 20
	for label, key in (("ISO Mars cube (default)", "avatar_iso"), ("Flat hero + moons", "avatar_flat")):
		im = variants[key].resize((256, 256), Image.NEAREST)
		prev.paste(im, (x, 40))
		draw.rectangle([x - 1, 39, x + 256, 40 + 256], outline=(70, 80, 110))
		draw.text((x, 304), label, fill=(200, 210, 225, 255))
		tiny = variants[key].resize((32, 32), Image.NEAREST)
		for i in range(4):
			prev.paste(tiny, (x + i * 40, 340))
		draw.text((x, 380), "32px", fill=(150, 160, 180, 255))
		x += 360

	prev.save(OUT / "_preview.png")
	print("wrote", OUT / "_preview.png")


if __name__ == "__main__":
	main()

"""Rocket entity 128² skins for GalacticubeRocketModel — hand UV regions + house grids.

Outputs under texture_drafts/rockets_concepts/ and optionally deploys to assets.
"""
from __future__ import annotations

from pathlib import Path
import math
import random
import shutil

from PIL import Image, ImageDraw, ImageFont

OUT = Path(__file__).resolve().parent
ASSETS = Path(__file__).resolve().parents[2] / "src/main/resources/assets/galacticube/textures/entity/rocket"
SIZE = 128
DEPLOY = True


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def hue_shade(c, factor, cool=(0.88, 0.96, 1.08), warm=(235, 220, 195)):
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
		clamp(g + (warm[1] - g) * t * 0.42),
		clamp(b + (warm[2] - b) * t * 0.34),
	)


def paint_grid(grid, pal, *, seed, amp=4, cool=(0.88, 0.96, 1.08), warm=(235, 220, 195), bevel=True):
	rnd = random.Random(seed)
	h, w = len(grid), len(grid[0])
	img = Image.new("RGBA", (w, h), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(grid):
		for x, ch in enumerate(row):
			base = pal[ch]
			n = rnd.randint(-amp, amp)
			c = (clamp(base[0] + n), clamp(base[1] + int(n * 0.9)), clamp(base[2] + int(n * 0.85)))
			s = (x + y) / max(30.0, w + h)
			c = hue_shade(c, 1.12 - 0.32 * s, cool=cool, warm=warm)
			if bevel:
				if x == 0 or y == 0:
					c = hue_shade(c, 1.14, cool=cool, warm=warm)
				elif x == w - 1 or y == h - 1:
					c = hue_shade(c, 0.80, cool=cool, warm=warm)
			px[x, y] = (*c, 255)
	return img


def blit_tiled(dst, tile, x0, y0, x1, y1):
	tw, th = tile.size
	for y in range(y0, y1):
		for x in range(x0, x1):
			if 0 <= x < SIZE and 0 <= y < SIZE:
				dst.putpixel((x, y), tile.getpixel((x % tw, y % th)))


def blit_rect(dst, color, x0, y0, x1, y1):
	draw = ImageDraw.Draw(dst)
	draw.rectangle([x0, y0, x1 - 1, y1 - 1], fill=(*color, 255))


# ── Shared material grids ───────────────────────────────────────────────────

HULL_G = [
	"3444333344443332",
	"4554r334455r4433",
	"455433ss33445543",
	"3444333344443332",
	"2334r334455r4322",
	"3344333344443332",
	"455433ss33445543",
	"4554r334455r4433",
	"3444333344443332",
	"2334r334455r4322",
	"334433ss33443332",
	"4554333344445543",
	"4554r334455r4433",
	"3444333344443332",
	"2334333344443321",
	"2223332233332211",
]
HULL_P = {
	"0": (48, 52, 62), "1": (72, 78, 90), "2": (98, 104, 118),
	"3": (128, 134, 148), "4": (158, 164, 176), "5": (188, 192, 202),
	"r": (96, 100, 112), "s": (168, 148, 120),
}

DARK_G = [
	"1222111122211110",
	"2332211223322111",
	"2332rr122332rr11",
	"1222111122211110",
	"0111222111122210",
	"1222111122211110",
	"2332rr122332rr11",
	"2332211223322111",
	"1222111122211110",
	"0111222111122210",
	"1222rr112221rr10",
	"2332211223322111",
	"2332211223322111",
	"1222111122211110",
	"0111222111122210",
	"0011110011110000",
]
DARK_P = {"0": (18, 20, 28), "1": (32, 34, 44), "2": (48, 50, 62), "3": (68, 70, 84), "r": (90, 70, 48)}

PANEL_G = [
	"m4444m4444m4444m",
	"m5554m5554m5554m",
	"m5543m5543m5543m",
	"m4433m4433m4433m",
	"mmmmmmmmmmmmmmmm",
	"m4444m4444m4444m",
	"m5554m5554m5554m",
	"m5543m5543m5543m",
	"m4433m4433m4433m",
	"mmmmmmmmmmmmmmmm",
	"m4444m4444m4444m",
	"m5554m5554m5554m",
	"m5543m5543m5543m",
	"m4433m4433m4433m",
	"mmmmmmmmmmmmmmmm",
	"m3332m3332m3332m",
]
PANEL_P = {
	"1": (70, 74, 86), "2": (96, 100, 112), "3": (122, 126, 138),
	"4": (148, 152, 164), "5": (174, 178, 188), "m": (52, 56, 66),
}

ACCENTS = {
	1: {
		"name": "scout", "src_tier": 1,
		"pal": {"1": (110, 58, 34), "2": (140, 78, 42), "3": (172, 102, 52),
				"4": (200, 128, 64), "5": (224, 156, 82), "6": (240, 184, 110)},
		"cool": (0.80, 0.98, 1.10), "warm": (255, 210, 140),
		"glow": (255, 150, 48), "glow2": (255, 210, 100),
		"glass": {"0": (20, 42, 64), "1": (36, 78, 110), "2": (56, 120, 160), "3": (90, 170, 210), "4": (150, 220, 240)},
		"hull_tint": None,
	},
	2: {
		"name": "ranger", "src_tier": 2,
		"pal": {"1": (28, 70, 96), "2": (36, 92, 120), "3": (48, 122, 152),
				"4": (64, 152, 180), "5": (96, 184, 206), "6": (140, 214, 228)},
		"cool": (0.92, 0.90, 1.02), "warm": (200, 230, 245),
		"glow": (70, 200, 255), "glow2": (180, 240, 255),
		"glass": {"0": (16, 48, 70), "1": (28, 90, 130), "2": (48, 140, 180), "3": (90, 200, 230), "4": (160, 235, 250)},
		"hull_tint": (0.92, 0.96, 1.05),
	},
	3: {
		"name": "hauler", "src_tier": 3,
		"pal": {"1": (90, 42, 28), "2": (120, 58, 36), "3": (152, 78, 44),
				"4": (184, 102, 54), "5": (210, 130, 70), "6": (230, 160, 96)},
		"cool": (0.78, 0.98, 1.12), "warm": (255, 200, 140),
		"glow": (255, 120, 36), "glow2": (255, 190, 80),
		"glass": {"0": (30, 40, 48), "1": (48, 70, 90), "2": (70, 110, 140), "3": (110, 160, 190), "4": (160, 200, 220)},
		"hull_tint": (1.05, 0.98, 0.90),
	},
	4: {
		"name": "starliner", "src_tier": 4,
		"pal": {"1": (40, 24, 70), "2": (58, 36, 92), "3": (86, 52, 128),
				"4": (118, 74, 168), "5": (156, 110, 206), "6": (196, 154, 236)},
		"cool": (0.95, 0.88, 1.00), "warm": (230, 200, 255),
		"glow": (190, 90, 255), "glow2": (235, 180, 255),
		"glass": {"0": (24, 30, 70), "1": (40, 50, 110), "2": (70, 90, 170), "3": (120, 150, 230), "4": (180, 210, 255)},
		"hull_tint": (0.88, 0.90, 1.08),
	},
}

ACCENT_G = [
	"3444555544444333",
	"4555666555554433",
	"4555666655554433",
	"3444555544444332",
	"3344444433333222",
	"3444555544444333",
	"4555666555554433",
	"4555666655554433",
	"3444555544444332",
	"3344444433333222",
	"3444555544444333",
	"4555666555554433",
	"4555666655554433",
	"3444555544444332",
	"2333444433333221",
	"2223333322222111",
]

GLASS_G = [
	"0111222333221110",
	"1122334444332211",
	"1223344444332211",
	"2233444444433222",
	"2334444444443322",
	"2344444444444332",
	"2344444444444332",
	"2334444444443322",
	"2233444444433222",
	"1223344444332211",
	"1122334444332211",
	"0111222333221110",
	"0011112222111100",
	"0001111111111000",
	"0000111111110000",
	"0000011111100000",
]


def tint_tile(tile: Image.Image, rgb_mul) -> Image.Image:
	if not rgb_mul:
		return tile
	out = tile.copy()
	px = out.load()
	mr, mg, mb = rgb_mul
	for y in range(out.height):
		for x in range(out.width):
			r, g, b, a = px[x, y]
			px[x, y] = (clamp(r * mr), clamp(g * mg), clamp(b * mb), a)
	return out


def paint_window(dst, x, y, w, h, glass_tile):
	# dark frame + glass inset
	blit_rect(dst, (28, 30, 40), x, y, x + w, y + h)
	inset = 1
	for yy in range(y + inset, y + h - inset):
		for xx in range(x + inset, x + w - inset):
			if 0 <= xx < SIZE and 0 <= yy < SIZE:
				dst.putpixel((xx, yy), glass_tile.getpixel(((xx - x) % 16, (yy - y) % 16)))


def paint_glow_dots(dst, x0, y0, x1, y1, c0, c1, seed):
	rnd = random.Random(seed)
	px = dst.load()
	for y in range(y0, y1):
		for x in range(x0, x1):
			if not (0 <= x < SIZE and 0 <= y < SIZE):
				continue
			# keep dark plate, punch glow cells
			if (x + y * 3) % 7 == 0 and rnd.random() < 0.35:
				t = rnd.random()
				px[x, y] = (
					clamp(c0[0] * (1 - t) + c1[0] * t),
					clamp(c0[1] * (1 - t) + c1[1] * t),
					clamp(c0[2] * (1 - t) + c1[2] * t),
					255,
				)


def build_skin(mk: int) -> Image.Image:
	cfg = ACCENTS[mk]
	bg = (26, 28, 36, 255)
	atlas = Image.new("RGBA", (SIZE, SIZE), bg)

	hull = tint_tile(paint_grid(HULL_G, HULL_P, seed=7101 + mk, amp=5), cfg["hull_tint"])
	panel = tint_tile(paint_grid(PANEL_G, PANEL_P, seed=7102 + mk, amp=4), cfg["hull_tint"])
	dark = paint_grid(DARK_G, DARK_P, seed=7103 + mk, amp=4, cool=(0.90, 0.95, 1.08), warm=(200, 180, 150))
	accent = paint_grid(ACCENT_G, cfg["pal"], seed=8200 + mk, amp=4, cool=cfg["cool"], warm=cfg["warm"])
	glass = paint_grid(GLASS_G, cfg["glass"], seed=8300 + mk, amp=3, cool=(0.95, 0.92, 1.02), warm=(200, 230, 255), bevel=False)

	# Fill whole atlas with dark plate (unused UV stays quiet)
	blit_tiled(atlas, dark, 0, 0, SIZE, SIZE)

	# ── Body faces (shared across tiers; UV from GalacticubeRocketModel) ──
	# Front / back walls ~18×44 at (0,0) and (36,0)
	blit_tiled(atlas, hull, 0, 0, 36, 52)
	blit_tiled(atlas, hull, 36, 0, 72, 52)
	# Side strips / depth faces near 36,-18 handled as 36..54 vertically via mirrored — paint panel bands
	blit_tiled(atlas, panel, 0, 52, 72, 72)

	# Corner posts (0,77) 2×44 and variants
	blit_tiled(atlas, dark, 0, 72, 12, 128)
	blit_tiled(atlas, accent, 2, 78, 8, 122)

	# Window plate ~(36,44) 12×12 — and nearby
	paint_window(atlas, 36, 44, 12, 12, glass)
	paint_window(atlas, 36, 47, 12, 12, glass)  # T2/T3 slight shift overlap ok

	# Accent body rings / straps
	blit_tiled(atlas, accent, 0, 60, 72, 68)
	blit_tiled(atlas, accent, 0, 98, 40, 104)

	# Nose cone sheets ~(65,45) 16×24
	blit_tiled(atlas, panel, 64, 40, 96, 72)
	blit_tiled(atlas, accent, 68, 44, 92, 52)

	# Nose tip / antenna ~(64..120, 67+)
	blit_tiled(atlas, accent, 64, 64, 128, 96)
	blit_tiled(atlas, hull, 80, 68, 104, 88)
	blit_tiled(atlas, accent, 104, 64, 124, 88)

	# Side pods / tanks ~(88,0)
	blit_tiled(atlas, hull, 88, 0, 128, 28)
	blit_tiled(atlas, accent, 92, 4, 124, 12)
	paint_glow_dots(atlas, 96, 14, 120, 24, cfg["glow"], cfg["glow2"], 9000 + mk)

	# Fins ~(72,0) and ~(72,21)
	blit_tiled(atlas, dark, 72, 0, 88, 48)
	blit_tiled(atlas, accent, 74, 2, 86, 20)
	blit_tiled(atlas, accent, 74, 22, 86, 44)

	# Fin sheets T2+ ~(110,46)
	blit_tiled(atlas, dark, 108, 40, 128, 72)
	blit_tiled(atlas, accent, 112, 46, 126, 66)

	# Engine / bottom ~(78,22) floor, ~(94,*) bells, ~(0,49/65)
	blit_tiled(atlas, dark, 72, 72, 128, 128)
	blit_tiled(atlas, dark, 0, 42, 36, 62)
	# nozzle glow plates
	for ox, oy in ((80, 96), (96, 96), (112, 96), (80, 112), (96, 112)):
		blit_rect(atlas, (40, 28, 24), ox, oy, ox + 12, oy + 12)
		blit_rect(atlas, cfg["glow"], ox + 3, oy + 3, ox + 9, oy + 9)
		blit_rect(atlas, cfg["glow2"], ox + 4, oy + 4, ox + 8, oy + 8)

	# Soft TL light across atlas
	px = atlas.load()
	for y in range(SIZE):
		for x in range(SIZE):
			r, g, b, a = px[x, y]
			s = (x + y) / 260.0
			c = hue_shade((r, g, b), 1.05 - 0.12 * s)
			px[x, y] = (*c, 255)

	return atlas


def project(x, y, z, *, scale, ox, oy):
	px = ox + (x - z) * scale * 0.866
	py = oy + (-y) * scale + (x + z) * scale * 0.5
	return px, py


def draw_box(draw, x0, y0, z0, x1, y1, z1, *, face, edge, scale, ox, oy):
	pts = [
		(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0),
		(x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1),
	]
	faces = [
		([3, 2, 6, 7], hue_shade(face, 1.12)),
		([1, 2, 6, 5], hue_shade(face, 0.88)),
		([0, 3, 7, 4], hue_shade(face, 0.92)),
		([4, 5, 6, 7], hue_shade(face, 0.85)),
		([0, 1, 2, 3], hue_shade(face, 0.95)),
	]

	def depth(idxs):
		return sum(pts[i][0] + pts[i][2] - pts[i][1] for i in idxs) / 4.0

	for idxs, col in sorted(faces, key=lambda t: depth(t[0])):
		poly = [project(*pts[i], scale=scale, ox=ox, oy=oy) for i in idxs]
		draw.polygon(poly, fill=(*col, 255), outline=(*edge, 255))


def render_model_preview(mk: int, skin: Image.Image, w=220, h=320) -> Image.Image:
	img = Image.new("RGBA", (w, h), (18, 20, 28, 255))
	draw = ImageDraw.Draw(img, "RGBA")
	cfg = ACCENTS[mk]

	def avg(x0, y0, x1, y1):
		crop = skin.crop((x0, y0, x1, y1))
		data = list(crop.getdata())
		opaque = [p for p in data if p[3] > 200 and sum(p[:3]) > 90]
		if not opaque:
			opaque = [p for p in data if p[3] > 200]
		n = max(1, len(opaque))
		return (sum(p[0] for p in opaque) // n, sum(p[1] for p in opaque) // n, sum(p[2] for p in opaque) // n)

	hull = avg(0, 0, 36, 44)
	dark = avg(72, 0, 88, 24)
	acc = avg(74, 2, 86, 18)
	glow = cfg["glow"]
	edge = hue_shade(dark, 0.55)
	scale = 1.55
	ox, oy = w * 0.52, h * 0.78
	body_h = {1: 44, 2: 47, 3: 52, 4: 52}[mk]
	nose_h = {1: 28, 2: 30, 3: 32, 4: 36}[mk]
	fin_out = {1: 10, 2: 11, 3: 12, 4: 14}[mk]

	draw_box(draw, -6, 0, -6, 6, 4, 6, face=hue_shade(dark, 0.7), edge=edge, scale=scale, ox=ox, oy=oy)
	draw_box(draw, -4, -0.2, -4, 4, 0.2, 4, face=glow, edge=hue_shade(glow, 0.7), scale=scale, ox=ox, oy=oy)
	draw_box(draw, -9, 4, -9, 9, 4 + body_h, 9, face=hull, edge=edge, scale=scale, ox=ox, oy=oy)
	by = 4 + body_h * 0.35
	draw_box(draw, -9.2, by, -9.2, 9.2, by + 3, 9.2, face=acc, edge=edge, scale=scale, ox=ox, oy=oy)
	wy = 4 + body_h * 0.55
	draw_box(draw, -4, wy, -9.3, 4, wy + 8, -8.5, face=(60, 140, 190), edge=edge, scale=scale, ox=ox, oy=oy)
	ny0 = 4 + body_h
	for i, s in enumerate([7, 5, 3, 1.5]):
		draw_box(draw, -s, ny0 + i * (nose_h / 4), -s, s, ny0 + (i + 1) * (nose_h / 4), s,
				 face=hue_shade(hull, 1.05 - i * 0.05), edge=edge, scale=scale, ox=ox, oy=oy)
	draw_box(draw, -1, ny0 + nose_h, -1, 1, ny0 + nose_h + 8, 1, face=acc, edge=edge, scale=scale, ox=ox, oy=oy)
	for ang in (0.785, 2.356, -2.356, -0.785):
		fx, fz = math.cos(ang) * 9, math.sin(ang) * 9
		ox2, oz2 = fx + math.cos(ang) * fin_out, fz + math.sin(ang) * fin_out
		draw_box(draw, min(fx, ox2) - 1, 2, min(fz, oz2) - 1, max(fx, ox2) + 1, 18, max(fz, oz2) + 1,
				 face=dark, edge=edge, scale=scale, ox=ox, oy=oy)
	if mk >= 2:
		ph = 12 if mk < 4 else 16
		for sx, sz in ((12, 0), (-12, 0), (0, 12), (0, -12))[: (4 if mk >= 3 else 3)]:
			draw_box(draw, sx - 3, 6, sz - 3, sx + 3, 6 + ph, sz + 3, face=hue_shade(hull, 0.92), edge=edge, scale=scale, ox=ox, oy=oy)
			draw_box(draw, sx - 2, 5, sz - 2, sx + 2, 6, sz + 2, face=glow, edge=edge, scale=scale, ox=ox, oy=oy)
	if mk == 4:
		ry = 4 + body_h - 6
		draw_box(draw, -11, ry, -11, 11, ry + 4, 11, face=acc, edge=edge, scale=scale, ox=ox, oy=oy)
	if mk == 3:
		# cargo bulge
		mid = 4 + body_h * 0.45
		draw_box(draw, -11, mid, -11, 11, mid + 10, 11, face=hue_shade(hull, 0.95), edge=edge, scale=scale, ox=ox, oy=oy)
	return img


def main():
	skins = []
	for mk, cfg in ACCENTS.items():
		skin = build_skin(mk)
		name = cfg["name"]
		path = OUT / f"entity_mk{mk}_{name}.png"
		skin.save(path)
		print("wrote", path.name)
		if DEPLOY:
			dst = ASSETS / f"tier_{mk}_rocket.png"
			shutil.copy2(path, dst)
			print("deployed", dst.name)
		skins.append((mk, name, skin))

	gap = 16
	atlas_s = 128
	model_w, model_h = 200, 300
	cols = 4
	header = 48
	cell_w = max(atlas_s, model_w)
	W = gap + cols * (cell_w + gap)
	H = header + gap + atlas_s + gap + 28 + model_h + gap
	sheet = Image.new("RGBA", (W, H), (14, 16, 22, 255))
	draw = ImageDraw.Draw(sheet)
	try:
		font = ImageFont.truetype("arial.ttf", 18)
		font_sm = ImageFont.truetype("arial.ttf", 13)
	except OSError:
		font = ImageFont.load_default()
		font_sm = font
	draw.text((gap, 14), "Rocket — entity skins + GalacticubeRocketModel mockups", fill=(230, 230, 235), font=font)
	draw.text((gap, 34), "Deployed to textures/entity/rocket/tier_*_rocket.png", fill=(140, 150, 170), font=font_sm)
	labels = {1: "Mk I Scout", 2: "Mk II Ranger", 3: "Mk III Hauler", 4: "Mk IV Starliner"}
	for i, (mk, name, skin) in enumerate(skins):
		x = gap + i * (cell_w + gap)
		y = header + gap
		sheet.paste(skin, (x + (cell_w - atlas_s) // 2, y))
		draw.text((x, y + atlas_s + 6), f"tier_{mk}_rocket.png", fill=(200, 205, 215), font=font_sm)
		mock = render_model_preview(mk, skin, w=model_w, h=model_h)
		sheet.paste(mock, (x + (cell_w - model_w) // 2, y + atlas_s + 28))
		draw.text((x + 8, y + atlas_s + 28 + 8), labels[mk], fill=(240, 240, 245), font=font_sm)
	sheet.save(OUT / "_entity_preview.png")
	print("preview ok")


if __name__ == "__main__":
	main()

"""Hand-painted-style Galacticube lander/parachute atlases.

Goal: soft brushed metal with directional (top-left) light, gentle ambient
occlusion on panel seams, sparse subtle rivets, smooth glass — matching the
look of the rocket/suit textures (NOT flat Win95 bevels / busy checker grids).
"""
from __future__ import annotations

import math
import random
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(r"D:\Galacticube\src\main\resources\assets\galacticube\textures")
ENTITY = ROOT / "entity" / "rocket"
ITEM = ROOT / "item"
RNG = random.Random(7)

PAL = {
	"hull": (176, 183, 194),
	"hull_hi": (232, 237, 243),
	"hull_lo": (108, 115, 126),
	"dark": (44, 48, 57),
	"dark_hi": (78, 84, 95),
	"dark_lo": (26, 29, 35),
	"orange": (222, 92, 46),
	"orange_hi": (255, 168, 86),
	"orange_lo": (120, 44, 22),
	"copper": (196, 124, 74),
	"glass": (64, 150, 196),
	"glass_hi": (190, 232, 248),
	"glass_lo": (22, 58, 92),
	"teal": (46, 158, 168),
	"teal_hi": (120, 220, 226),
	"cream": (236, 238, 230),
	"cream_lo": (150, 154, 142),
}


def c(v):
	return max(0, min(255, int(v)))


def mix(a, b, t):
	return (c(a[0] + (b[0] - a[0]) * t), c(a[1] + (b[1] - a[1]) * t), c(a[2] + (b[2] - a[2]) * t))


def put(im, x, y, col, a=255):
	if 0 <= x < im.width and 0 <= y < im.height:
		im.putpixel((x, y), (col[0], col[1], col[2], a))


def shade_panel(im, box, base, hi, lo, light=(-0.6, -0.8), brushed=True, ao=2):
	"""Fill a panel with a smooth diagonal gradient + optional vertical brushing."""
	x0, y0, x1, y1 = box
	w, h = max(1, x1 - x0), max(1, y1 - y0)
	lx, ly = light
	for y in range(y0, y1):
		for x in range(x0, x1):
			# normalized position
			u = (x - x0) / w
			v = (y - y0) / h
			# directional gradient: brighter top-left
			d = (u * lx + v * ly) * 0.5 + 0.5  # 0..1 (0 = lit)
			t = 1.0 - d  # 1 = lit
			if t >= 0.5:
				col = mix(base, hi, (t - 0.5) * 2 * 0.7)
			else:
				col = mix(base, lo, (0.5 - t) * 2 * 0.7)
			# vertical brushed streaks
			if brushed:
				streak = (RNG.random() - 0.5) * 10 if RNG.random() < 0.4 else 0
				# coherent column streak
				streak += math.sin(x * 1.7) * 4
				col = (c(col[0] + streak), c(col[1] + streak), c(col[2] + streak))
			# ambient occlusion near edges
			edist = min(x - x0, x1 - 1 - x, y - y0, y1 - 1 - y)
			if edist < ao:
				k = (ao - edist) / ao * 0.45
				col = mix(col, lo, k)
			put(im, x, y, col)


def seam(im, x0, y0, x1, y1):
	d = ImageDraw.Draw(im)
	d.line([(x0, y0), (x1, y1)], fill=(PAL["dark_lo"][0], PAL["dark_lo"][1], PAL["dark_lo"][2], 180))


def rivet(im, x, y, base):
	put(im, x, y, mix(base, PAL["dark_lo"], 0.6))
	put(im, x - 1, y - 1, mix(base, (255, 255, 255), 0.6))


def sparse_rivets(im, box, base, step=9):
	x0, y0, x1, y1 = box
	for y in range(y0 + 3, y1 - 2, step):
		for x in range(x0 + 3, x1 - 2, step):
			rivet(im, x, y, base)


def hull(im, box, tone="mid"):
	base = {"mid": PAL["hull"], "lo": PAL["hull_lo"], "hi": PAL["hull_hi"]}[tone]
	shade_panel(im, box, base, PAL["hull_hi"], PAL["hull_lo"])
	sparse_rivets(im, box, base)


def dark_panel(im, box):
	shade_panel(im, box, PAL["dark"], PAL["dark_hi"], PAL["dark_lo"], brushed=True)
	sparse_rivets(im, box, PAL["dark"], step=7)


def copper_band(im, box):
	x0, y0, x1, y1 = box
	for y in range(y0, y1):
		t = (y - y0) / max(1, y1 - y0 - 1)
		col = mix(PAL["copper"], PAL["orange_hi"], (1 - abs(0.5 - t) * 2) * 0.5)
		col = mix(col, PAL["orange_lo"], abs(0.5 - t) * 0.5)
		for x in range(x0, x1):
			s = math.sin(x * 2.0) * 4
			put(im, x, y, (c(col[0] + s), c(col[1] + s), c(col[2] + s)))


def glass(im, box):
	x0, y0, x1, y1 = box
	# frame
	shade_panel(im, box, PAL["dark"], PAL["dark_hi"], PAL["dark_lo"], brushed=False, ao=1)
	ix0, iy0, ix1, iy1 = x0 + 2, y0 + 2, x1 - 2, y1 - 2
	for y in range(iy0, iy1):
		for x in range(ix0, ix1):
			v = (y - iy0) / max(1, iy1 - iy0)
			u = (x - ix0) / max(1, ix1 - ix0)
			col = mix(PAL["glass_hi"], PAL["glass"], v * 0.8)
			col = mix(col, PAL["glass_lo"], v * 0.4)
			# diagonal sheen band
			if abs((u + v) - 0.6) < 0.10:
				col = mix(col, PAL["glass_hi"], 0.6)
			put(im, x, y, col)
	# top-left specular dot
	put(im, ix0 + 1, iy0 + 1, (255, 255, 255))
	put(im, ix0 + 2, iy0 + 1, mix(PAL["glass_hi"], (255, 255, 255), 0.5))


def nozzle(im, box):
	x0, y0, x1, y1 = box
	shade_panel(im, box, PAL["dark"], PAL["dark_hi"], PAL["dark_lo"], brushed=False)
	cx, cy = (x0 + x1) / 2, (y0 + y1) / 2
	rmax = min(x1 - x0, y1 - y0) / 2 - 1
	for y in range(y0, y1):
		for x in range(x0, x1):
			dx, dy = x - cx, y - cy
			r = math.hypot(dx, dy)
			if r <= rmax:
				t = r / rmax
				col = mix(PAL["orange_hi"], PAL["orange"], t)
				col = mix(col, PAL["orange_lo"], t * t * 0.7)
				put(im, x, y, col)
	put(im, int(cx), int(cy), (255, 244, 210))


def led(im, x, y, col):
	put(im, x, y, col)
	put(im, x + 1, y, col)
	put(im, x, y + 1, mix(col, (0, 0, 0), 0.3))
	put(im, x - 1, y - 1, (255, 255, 255))


def soft_noise(im, amp=3, dens=0.10):
	px = im.load()
	for y in range(im.height):
		for x in range(im.width):
			r, g, b, a = px[x, y]
			if a < 10 or RNG.random() > dens:
				continue
			d = RNG.randint(-amp, amp)
			px[x, y] = (c(r + d), c(g + d), c(b + d), a)


# ---------------------------------------------------------------- lander

def make_lander():
	im = Image.new("RGBA", (128, 128), (0, 0, 0, 0))

	# Heat shield uv(0,0)-(56,28): ceramic plates, warm, lit top-left
	shade_panel(im, (0, 0, 56, 28), PAL["orange"], PAL["orange_hi"], PAL["orange_lo"], brushed=False, ao=1)
	for sy in range(0, 28, 7):
		seam(im, 0, sy, 55, sy)
	for sx in range(0, 56, 9):
		seam(im, sx, 0, sx, 27)
	# scorch toward bottom
	for y in range(20, 28):
		for x in range(0, 56):
			k = (y - 20) / 8 * 0.5
			r, g, b, a = im.getpixel((x, y))
			im.putpixel((x, y), (c(r * (1 - k) + 40 * k), c(g * (1 - k) + 24 * k), c(b * (1 - k) + 18 * k), a))

	# Hull panels uv(56,0)-(128,28)
	hull(im, (56, 0, 128, 13), "mid")
	hull(im, (56, 15, 128, 28), "lo")
	copper_band(im, (56, 13, 128, 15))
	seam(im, 92, 0, 92, 27)

	# Window uv(0,28)-(40,52)
	glass(im, (0, 28, 40, 52))

	# Beacon uv(40,28)-(56,52)
	shade_panel(im, (40, 28, 56, 52), PAL["teal"], PAL["teal_hi"], mix(PAL["teal"], (0, 0, 0), 0.4), brushed=False)
	glass(im, (42, 33, 54, 49))
	led(im, 45, 30, (80, 255, 110))
	led(im, 49, 30, (255, 80, 60))
	led(im, 53, 30, (255, 210, 70))

	# Floor uv(72,28)-(112,52)
	dark_panel(im, (72, 28, 112, 52))
	for sx in range(72, 112, 8):
		seam(im, sx, 28, sx, 51)

	# Hatch uv(112,28)-(128,52)
	shade_panel(im, (112, 28, 128, 52), PAL["orange"], PAL["orange_hi"], PAL["orange_lo"], brushed=False)
	shade_panel(im, (115, 33, 125, 47), PAL["dark"], PAL["dark_hi"], PAL["dark_lo"], brushed=False, ao=1)
	put(im, 120, 40, PAL["hull_hi"])
	put(im, 120, 41, PAL["hull_hi"])

	# Thruster block uv(0,52)-(24,84)
	dark_panel(im, (0, 52, 24, 68))
	nozzle(im, (3, 68, 21, 84))

	# Hazard band uv(24,52)-(72,84): subtle, not garish
	shade_panel(im, (24, 52, 72, 84), PAL["dark"], PAL["dark_hi"], PAL["dark_lo"], brushed=True)
	for y in range(52, 84):
		for x in range(24, 72):
			if ((x + y) // 5) % 2 == 0:
				r, g, b, a = im.getpixel((x, y))
				col = mix((214, 176, 54), (150, 120, 36), ((x + y) % 5) / 5)
				im.putpixel((x, y), (col[0], col[1], col[2], a))
	soft_noise_box(im, (24, 52, 72, 84))
	sparse_rivets(im, (24, 52, 72, 84), PAL["dark"], step=10)

	# Nose uv(72,52)-(128,84)
	hull(im, (72, 52, 128, 67), "hi")
	shade_panel(im, (72, 67, 128, 84), PAL["teal"], PAL["teal_hi"], mix(PAL["teal"], (0, 0, 0), 0.4))
	nozzle(im, (102, 69, 120, 83))

	# Legs uv(0,84)-(32,128)
	hull(im, (0, 84, 15, 116), "lo")
	dark_panel(im, (16, 84, 32, 116))
	shade_panel(im, (0, 116, 32, 128), PAL["dark"], PAL["dark_hi"], PAL["dark_lo"], brushed=False)

	# Cabin plate + window uv(32,84)-(72,112)
	hull(im, (32, 84, 72, 112), "mid")
	glass(im, (40, 90, 64, 106))

	# Chevron feet uv(32,112)-(72,128)
	shade_panel(im, (32, 112, 72, 128), PAL["dark"], PAL["dark_hi"], PAL["dark_lo"], brushed=False)
	for i, x in enumerate(range(32, 72, 6)):
		col = (214, 176, 54) if i % 2 == 0 else PAL["dark"]
		ImageDraw.Draw(im).polygon([(x, 112), (x + 6, 112), (x + 3, 127)], fill=(col[0], col[1], col[2], 255))

	# Logo plate uv(112,84)-(128,100)
	shade_panel(im, (112, 84, 128, 100), PAL["dark"], PAL["dark_hi"], PAL["dark_lo"], brushed=False)
	glass(im, (115, 87, 125, 97))

	soft_noise(im, amp=3, dens=0.08)
	return im


def soft_noise_box(im, box, amp=4, dens=0.2):
	x0, y0, x1, y1 = box
	px = im.load()
	for y in range(y0, y1):
		for x in range(x0, x1):
			r, g, b, a = px[x, y]
			if a < 10 or RNG.random() > dens:
				continue
			d = RNG.randint(-amp, amp)
			px[x, y] = (c(r + d), c(g + d), c(b + d), a)


# ---------------------------------------------------------------- parachute

def gore(im, box, light, dark):
	x0, y0, x1, y1 = box
	w = max(1, x1 - x0)
	for x in range(x0, x1):
		u = (x - x0) / w
		# rounded fabric fold: bright center, dark seams
		fold = math.sin(u * math.pi)
		col_top = mix(dark, light, fold)
		for y in range(y0, y1):
			v = (y - y0) / max(1, y1 - y0)
			col = mix(col_top, dark, v * 0.25)  # slight downward shade
			put(im, x, y, col)
	# seam shadows
	ImageDraw.Draw(im).line([(x0, y0), (x0, y1 - 1)], fill=(dark[0], dark[1], dark[2], 200))


def rope(im, box):
	x0, y0, x1, y1 = box
	a, b = (168, 150, 116), (92, 76, 52)
	for y in range(y0, y1):
		ph = (math.sin(y * 0.8) + 1) * 0.5
		col = mix(a, b, ph)
		for x in range(x0, x1):
			put(im, x, y, col)
		put(im, x0 + 1 + (y % 3), y, mix(a, (255, 244, 210), 0.4))


def make_parachute():
	im = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
	tl, td = PAL["teal_hi"], mix(PAL["teal"], (0, 0, 0), 0.25)
	cl, cd = PAL["cream"], PAL["cream_lo"]

	# Canopy uv(0,0)-(64,40)
	for i in range(8):
		box = (i * 8, 0, i * 8 + 8, 40)
		gore(im, box, tl if i % 2 == 0 else cl, td if i % 2 == 0 else cd)
	# apex
	shade_panel(im, (28, 0, 36, 5), PAL["teal"], PAL["teal_hi"], td, brushed=False)
	ImageDraw.Draw(im).rectangle([0, 37, 63, 39], fill=(td[0], td[1], td[2], 255))

	# Underside uv(0,40)-(64,64)
	for i in range(8):
		box = (i * 8, 40, i * 8 + 8, 64)
		gore(im, box, mix(td, (0, 0, 0), 0.1) if i % 2 == 0 else mix(cd, (0, 0, 0), 0.1),
			 mix(td, (0, 0, 0), 0.4) if i % 2 == 0 else mix(cd, (0, 0, 0), 0.4))

	# Rope uv(64,0)-(80,64)
	rope(im, (64, 0, 80, 64))

	# Harness uv(80,0)-(112,32)
	dark_panel(im, (80, 0, 112, 32))
	shade_panel(im, (90, 10, 102, 22), PAL["hull_lo"], PAL["hull_hi"], PAL["dark_lo"], brushed=False, ao=1)
	ImageDraw.Draw(im).rectangle([93, 13, 99, 19], fill=(PAL["dark"][0], PAL["dark"][1], PAL["dark"][2], 255))

	# D-ring uv(112,0)-(128,24)
	shade_panel(im, (112, 0, 128, 24), PAL["hull_lo"], PAL["hull_hi"], PAL["dark_lo"], brushed=False)
	ImageDraw.Draw(im).ellipse([115, 5, 125, 19], outline=(PAL["hull_hi"][0], PAL["hull_hi"][1], PAL["hull_hi"][2], 255), width=2)

	# Extra gores uv(80,32)-(128,64)
	for i in range(6):
		x0 = 80 + i * 8
		box = (x0, 32, min(x0 + 8, 128), 64)
		gore(im, box, tl if i % 2 == 0 else cl, td if i % 2 == 0 else cd)

	# Pack cloth uv(48,64)-(96,96)
	dark_panel(im, (48, 64, 96, 96))
	copper_band(im, (48, 78, 96, 81))

	# Hardware uv(96,64)-(128,96)
	hull(im, (96, 64, 128, 96), "lo")

	# Label uv(0,64)-(48,80)
	shade_panel(im, (0, 64, 48, 80), PAL["dark"], PAL["dark_hi"], PAL["dark_lo"], brushed=False)
	glass(im, (4, 67, 44, 77))

	soft_noise(im, amp=3, dens=0.08)
	return im


def make_icon(chute):
	icon = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	can = chute.crop((0, 2, 64, 30)).resize((14, 7), Image.Resampling.LANCZOS)
	icon.paste(can, (1, 1), can)
	d = ImageDraw.Draw(icon)
	d.line([(4, 8), (7, 13)], fill=(160, 142, 108, 255))
	d.line([(12, 8), (9, 13)], fill=(160, 142, 108, 255))
	d.line([(8, 8), (8, 13)], fill=(120, 104, 80, 255))
	d.rectangle([5, 13, 11, 15], fill=(52, 55, 62, 255))
	d.point((6, 14), fill=(190, 196, 202, 255))
	return icon


def main():
	ENTITY.mkdir(parents=True, exist_ok=True)
	ITEM.mkdir(parents=True, exist_ok=True)
	lander = make_lander()
	chute = make_parachute()
	lander.save(ENTITY / "landing_module.png")
	chute.save(ENTITY / "parachute.png")
	make_icon(chute).save(ITEM / "parachute.png")
	prev = Path(r"D:\Galacticube\.tmp_suit_preview")
	lander.resize((256, 256), Image.Resampling.NEAREST).save(prev / "landing_module_preview.png")
	chute.resize((256, 256), Image.Resampling.NEAREST).save(prev / "parachute_preview.png")
	print("saved", ENTITY / "landing_module.png")


if __name__ == "__main__":
	main()

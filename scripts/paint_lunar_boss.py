"""Paint full 128×128 Selene Guardian atlas — every UV island filled (no empty faces)."""
from __future__ import annotations

import random
from pathlib import Path

from PIL import Image, ImageDraw

OUT = Path(r"d:\Galacticube\src\main\resources\assets\galacticube\textures\entity\lunar_boss.png")
HEAD = Path(r"d:\Galacticube\src\main\resources\assets\galacticube\textures\item\lunar_boss_head.png")

ROCK = (170, 166, 154, 255)
ROCK_L = (205, 200, 188, 255)
ROCK_D = (105, 100, 90, 255)
CRATER = (68, 65, 58, 255)
SHADOW = (42, 40, 36, 255)
GLOW = (235, 240, 255, 255)
GLOW_M = (175, 195, 225, 255)
GLOW_D = (110, 130, 170, 255)
SILVER = (200, 205, 215, 255)
GOLD = (190, 165, 95, 255)
CAPE = (75, 72, 88, 255)
CAPE_D = (48, 45, 58, 255)
HOOD = (88, 85, 98, 255)


def put(im, x, y, c):
	if 0 <= x < im.width and 0 <= y < im.height:
		im.putpixel((x, y), c)


def fill(im, x0, y0, w, h, c):
	for y in range(y0, y0 + h):
		for x in range(x0, x0 + w):
			put(im, x, y, c)


def noise(im, x0, y0, w, h, base, amp, seed):
	rng = random.Random(seed)
	r, g, b, a = base
	for y in range(y0, y0 + h):
		for x in range(x0, x0 + w):
			d = rng.randint(-amp, amp)
			put(im, x, y, (max(0, min(255, r + d)), max(0, min(255, g + d)), max(0, min(255, b + d)), a))


def edge(im, x0, y0, w, h):
	for x in range(x0, x0 + w):
		put(im, x, y0, ROCK_L)
		put(im, x, y0 + h - 1, ROCK_D)
	for y in range(y0, y0 + h):
		put(im, x0, y, ROCK_D)
		put(im, x0 + w - 1, y, ROCK_D)


def crater(im, cx, cy, r):
	for y in range(cy - r - 1, cy + r + 2):
		for x in range(cx - r - 1, cx + r + 2):
			dx, dy = x - cx, y - cy
			d2 = dx * dx + dy * dy
			if d2 <= (r + 1) * (r + 1) and d2 > r * r:
				put(im, x, y, ROCK_L)
			elif d2 <= r * r:
				put(im, x, y, SHADOW if d2 < max(1, (r - 1) ** 2) else CRATER)


def stone_rect(im, x0, y0, w, h, seed, craters=2):
	noise(im, x0, y0, w, h, ROCK, 12, seed)
	edge(im, x0, y0, w, h)
	rng = random.Random(seed + 50)
	for _ in range(craters):
		if w > 4 and h > 4:
			crater(im, rng.randint(x0 + 2, x0 + w - 3), rng.randint(y0 + 2, y0 + h - 3), 1)


def paint_cuboid_island(im, u, v, tw, th, td, seed, face_fn=None):
	"""
	Paint full Minecraft cuboid UV island for size tw×th×td at (u,v).
	Layout:
	      [td x tw]  top
	      [td x tw]  bottom   — actually:
	  [td][tw][td][tw]  sides row
	      [td] under? Standard:
	      D W
	  D W D W
	      D
	width = 2*td + 2*tw, height = td + th  (bottom sits under top in first columns)
	Actually vanilla:
	  empty | top(tw×td) | bottom(tw×td)
	  right(td×th) | front(tw×th) | left(td×th) | back(tw×th)
	So width = 2*td + 2*tw, height = td + th
	Top at (u+td, v), bottom at (u+td+tw, v)
	Right (u, v+td), front (u+td, v+td), left (u+td+tw, v+td), back (u+td+2*tw, v+td)
	"""
	# top
	stone_rect(im, u + td, v, tw, td, seed, 2)
	# bottom
	stone_rect(im, u + td + tw, v, tw, td, seed + 1, 1)
	# right, front, left, back
	stone_rect(im, u, v + td, td, th, seed + 2, 1)
	stone_rect(im, u + td, v + td, tw, th, seed + 3, 3)
	stone_rect(im, u + td + tw, v + td, td, th, seed + 4, 1)
	stone_rect(im, u + td + 2 * tw, v + td, tw, th, seed + 5, 2)
	if face_fn:
		face_fn(im, u + td, v + td, tw, th)


def face_details(im, fx, fy, fw, fh):
	# moonlight eyes on front
	ey = fy + fh // 3
	ex1 = fx + fw // 4
	ex2 = fx + (fw * 3) // 5
	fill(im, ex1, ey, 2, 2, GLOW_D)
	fill(im, ex2, ey, 2, 2, GLOW_D)
	put(im, ex1, ey, GLOW)
	put(im, ex1 + 1, ey, GLOW_M)
	put(im, ex2, ey, GLOW_M)
	put(im, ex2 + 1, ey, GLOW)
	fill(im, ex1, ey - 1, ex2 - ex1 + 2, 1, ROCK_D)
	my = fy + (fh * 2) // 3
	fill(im, fx + fw // 3, my, fw // 3, 1, SHADOW)
	put(im, fx + fw // 2 - 1, my - 1, GOLD)
	put(im, fx + fw // 2, my - 1, GOLD)


def body_front_details(im, fx, fy, fw, fh):
	# moon core
	cx, cy = fx + fw // 2 - 2, fy + fh // 3
	fill(im, cx, cy, 5, 5, ROCK_D)
	fill(im, cx + 1, cy + 1, 3, 3, GLOW_D)
	put(im, cx + 1, cy + 1, GLOW_M)
	put(im, cx + 2, cy + 2, GLOW)
	put(im, cx + 3, cy + 1, ROCK_D)  # crescent bite
	for x, y in [(fx + 2, fy + 4), (fx + 3, fy + 5), (fx + fw - 4, fy + 6)]:
		put(im, x, y, SILVER)


def main():
	im = Image.new("RGBA", (128, 128), (0, 0, 0, 0))

	# Fill entire atlas with base rock so ANY stray UV still has texture
	noise(im, 0, 0, 128, 128, ROCK, 8, 0)

	# Head 10³ @ 0,0  → island 40×20
	paint_cuboid_island(im, 0, 0, 10, 10, 10, 10, face_details)

	# Body 16×18×10 @ 0,32 → island 52×28
	paint_cuboid_island(im, 0, 32, 16, 18, 10, 20, body_front_details)

	# Chest plate 12×10×2 @ 52,32 → island 28×12
	paint_cuboid_island(im, 52, 32, 12, 10, 2, 30)

	# Right arm 7×20×7 @ 64,0 → island 28×27
	paint_cuboid_island(im, 64, 0, 7, 20, 7, 40)
	# Left arm 7×20×7 @ 96,0 → island 28×27
	paint_cuboid_island(im, 96, 0, 7, 20, 7, 50)

	# Right leg 7×14×7 @ 64,48 → island 28×21
	paint_cuboid_island(im, 64, 48, 7, 14, 7, 60)
	# Left leg 7×14×7 @ 96,48 → island 28×21
	paint_cuboid_island(im, 96, 48, 7, 14, 7, 70)

	# Horns @ 0,80 and 8,80 — paint solid silver-stone blocks large enough
	stone_rect(im, 0, 80, 8, 16, 80, 0)
	noise(im, 0, 80, 8, 16, SILVER, 10, 81)
	stone_rect(im, 8, 80, 8, 16, 82, 0)
	noise(im, 8, 80, 8, 16, SILVER, 10, 83)
	fill(im, 0, 80, 4, 3, GLOW_M)
	fill(im, 8, 80, 4, 3, GLOW_M)

	# Moon disk 6×6×1 @ 16,80 → island 14×7
	paint_cuboid_island(im, 16, 80, 6, 6, 1, 90)
	fill(im, 17, 81, 4, 4, GLOW_M)
	put(im, 18, 82, GLOW)
	put(im, 19, 82, GLOW)
	put(im, 20, 81, ROCK_D)
	put(im, 20, 83, SHADOW)

	# Cape 14×20×1 @ 32,80 → island 30×21
	noise(im, 32, 80, 30, 21, CAPE, 10, 100)
	edge(im, 32, 80, 30, 21)
	for x in range(32, 62):
		put(im, x, 80, CAPE_D)
		put(im, x, 100, CAPE_D)
	put(im, 46, 88, GLOW_D)
	put(im, 47, 88, GLOW_M)
	put(im, 48, 88, GLOW_D)
	put(im, 47, 89, GOLD)

	# Hood 12×8×9 @ 0,96 → island 42×17
	noise(im, 0, 96, 42, 17, HOOD, 10, 110)
	edge(im, 0, 96, 42, 17)

	# Ensure no fully transparent pixels remain
	px = im.load()
	for y in range(128):
		for x in range(128):
			r, g, b, a = px[x, y]
			if a < 255:
				px[x, y] = (r if a else ROCK[0], g if a else ROCK[1], b if a else ROCK[2], 255)

	OUT.parent.mkdir(parents=True, exist_ok=True)
	im.save(OUT)
	print("wrote", OUT, im.size)

	# Item icon
	icon = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	noise(icon, 2, 3, 12, 11, ROCK, 10, 7)
	edge(icon, 2, 3, 12, 11)
	fill(icon, 1, 1, 14, 3, CAPE)
	put(icon, 2, 0, SILVER)
	put(icon, 3, 1, ROCK_L)
	put(icon, 13, 0, SILVER)
	put(icon, 12, 1, ROCK_L)
	fill(icon, 4, 7, 3, 2, GLOW_D)
	fill(icon, 9, 7, 3, 2, GLOW_D)
	put(icon, 5, 7, GLOW)
	put(icon, 10, 7, GLOW)
	put(icon, 7, 10, GOLD)
	put(icon, 8, 10, GOLD)
	fill(icon, 6, 12, 4, 1, SHADOW)
	icon.save(HEAD)
	print("wrote", HEAD)


if __name__ == "__main__":
	main()

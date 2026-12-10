"""Generate clear EVA spacesuit (worker) and bandage mummy entity textures (64x64)."""
from PIL import Image
import os

OUT = os.path.join(
	os.path.dirname(__file__),
	"..",
	"src",
	"main",
	"resources",
	"assets",
	"galacticube",
	"textures",
	"entity",
)


def new64():
	return Image.new("RGBA", (64, 64), (0, 0, 0, 0))


def fill(im, x, y, w, h, c):
	for yy in range(y, y + h):
		for xx in range(x, x + w):
			if 0 <= xx < 64 and 0 <= yy < 64:
				im.putpixel((xx, yy), c)


def hline(im, x, y, w, c):
	fill(im, x, y, w, 1, c)


def vline(im, x, y, h, c):
	fill(im, x, y, 1, h, c)


def make_space_worker():
	W = new64()
	white = (235, 240, 245, 255)
	lt = (210, 218, 228, 255)
	mid = (170, 180, 195, 255)
	dk = (90, 100, 115, 255)
	visor = (40, 140, 220, 255)
	visor_hi = (120, 200, 255, 255)
	orange = (220, 110, 40, 255)
	red = (200, 40, 40, 255)
	green = (40, 180, 70, 255)
	black = (25, 30, 40, 255)

	# Head cube
	fill(W, 8, 0, 8, 8, white)
	fill(W, 16, 0, 8, 8, lt)
	for ox in (0, 8, 16, 24):
		fill(W, ox, 8, 8, 8, white)
	# Helmet + visor (front)
	fill(W, 8, 8, 8, 8, lt)
	fill(W, 9, 10, 6, 5, visor)
	fill(W, 10, 11, 4, 2, visor_hi)
	hline(W, 9, 10, 6, black)
	hline(W, 9, 14, 6, black)
	# Back vents
	fill(W, 24, 10, 8, 4, mid)
	vline(W, 26, 10, 4, dk)
	vline(W, 28, 10, 4, dk)
	vline(W, 30, 10, 4, dk)
	# Hat overlay rim
	fill(W, 32, 0, 8, 8, mid)
	fill(W, 40, 0, 8, 8, dk)
	fill(W, 40, 8, 8, 2, orange)

	# Torso
	fill(W, 16, 20, 24, 12, white)
	fill(W, 21, 22, 6, 5, lt)
	fill(W, 22, 23, 4, 2, mid)
	W.putpixel((23, 24), red)
	W.putpixel((25, 24), green)
	hline(W, 20, 30, 8, orange)
	hline(W, 32, 30, 8, orange)
	# Backpack
	fill(W, 33, 21, 6, 8, mid)
	fill(W, 34, 22, 4, 6, dk)
	W.putpixel((35, 23), visor)
	W.putpixel((37, 25), green)

	# Right arm
	for ax in (40, 44, 48, 52):
		fill(W, ax, 20, 4, 12, white)
	fill(W, 44, 16, 4, 4, white)
	fill(W, 48, 16, 4, 4, lt)
	hline(W, 40, 24, 16, mid)
	hline(W, 40, 28, 16, orange)

	# Left arm
	for ax in (32, 36, 40, 44):
		fill(W, ax, 52, 4, 12, white)
	fill(W, 36, 48, 4, 4, white)
	fill(W, 40, 48, 4, 4, lt)
	hline(W, 32, 56, 16, mid)
	hline(W, 32, 60, 16, orange)

	# Right leg
	for lx in (0, 4, 8, 12):
		fill(W, lx, 20, 4, 12, white)
	fill(W, 4, 16, 4, 4, white)
	fill(W, 8, 16, 4, 4, lt)
	hline(W, 0, 28, 16, mid)
	fill(W, 4, 29, 4, 3, orange)

	# Left leg
	for lx in (16, 20, 24, 28):
		fill(W, lx, 52, 4, 12, white)
	fill(W, 20, 48, 4, 4, white)
	fill(W, 24, 48, 4, 4, lt)
	hline(W, 16, 60, 16, mid)
	fill(W, 20, 61, 4, 3, orange)

	path = os.path.join(OUT, "space_worker.png")
	W.save(path)
	print("wrote", path)


def bandage_fill(im, x, y, w, h):
	cloth = (210, 195, 165, 255)
	cloth2 = (185, 168, 135, 255)
	cloth3 = (155, 138, 108, 255)
	shadow = (90, 75, 55, 255)
	gap = (120, 100, 75, 255)
	for yy in range(y, y + h):
		for xx in range(x, x + w):
			band = ((yy + xx // 3) // 2) % 3
			c = [cloth, cloth2, cloth3][band]
			if ((xx * 17 + yy * 31) % 23) == 0:
				c = gap
			if ((xx + yy) % 11) == 0:
				c = shadow if band == 2 else cloth3
			im.putpixel((xx, yy), c)


def make_mummy():
	M = new64()
	cloth2 = (185, 168, 135, 255)
	shadow = (90, 75, 55, 255)
	eye = (25, 18, 12, 255)
	glow = (180, 40, 30, 255)
	cloth = (210, 195, 165, 255)

	bandage_fill(M, 8, 0, 8, 8)
	bandage_fill(M, 16, 0, 8, 8)
	for ox in (0, 8, 16, 24):
		bandage_fill(M, ox, 8, 8, 8)
	# Face
	fill(M, 8, 8, 8, 8, cloth2)
	fill(M, 9, 11, 2, 2, eye)
	fill(M, 13, 11, 2, 2, eye)
	M.putpixel((10, 11), glow)
	M.putpixel((14, 11), glow)
	hline(M, 10, 14, 4, shadow)
	vline(M, 11, 12, 2, (155, 138, 108, 255))
	vline(M, 12, 12, 2, (155, 138, 108, 255))

	bandage_fill(M, 16, 20, 24, 12)
	fill(M, 22, 24, 4, 3, shadow)
	hline(M, 20, 22, 8, (120, 100, 75, 255))
	hline(M, 32, 26, 8, (120, 100, 75, 255))

	for ax in (40, 44, 48, 52):
		bandage_fill(M, ax, 20, 4, 12)
	bandage_fill(M, 44, 16, 4, 4)
	bandage_fill(M, 48, 16, 4, 4)

	for ax in (32, 36, 40, 44):
		bandage_fill(M, ax, 52, 4, 12)
	bandage_fill(M, 36, 48, 4, 4)
	bandage_fill(M, 40, 48, 4, 4)

	for lx in (0, 4, 8, 12):
		bandage_fill(M, lx, 20, 4, 12)
	bandage_fill(M, 4, 16, 4, 4)
	bandage_fill(M, 8, 16, 4, 4)

	for lx in (16, 20, 24, 28):
		bandage_fill(M, lx, 52, 4, 12)
	bandage_fill(M, 20, 48, 4, 4)
	bandage_fill(M, 24, 48, 4, 4)

	# Frayed wrap overlay
	bandage_fill(M, 32, 0, 8, 8)
	bandage_fill(M, 40, 0, 8, 8)
	for ox, oy in [(40, 8), (41, 9), (42, 10), (45, 9), (46, 11)]:
		M.putpixel((ox, oy), cloth)
		M.putpixel((ox, oy + 1), cloth2)

	path = os.path.join(OUT, "mummy.png")
	M.save(path)
	print("wrote", path)


if __name__ == "__main__":
	os.makedirs(OUT, exist_ok=True)
	make_space_worker()
	make_mummy()

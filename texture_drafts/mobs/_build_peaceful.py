"""Peaceful Moon / Mars critters + mission log + Mars dust sheet.

Hand-authored UV boxes, hue-shifted palettes. No fbm / salt / blur.
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ENT = ROOT / "src/main/resources/assets/galacticube/textures/entity"
ITEM = ROOT / "src/main/resources/assets/galacticube/textures/item"
ENV = ROOT / "src/main/resources/assets/galacticube/textures/environment"
DRAFT = Path(__file__).resolve().parent / "peaceful"
SIZE = 64


def C(r, g, b, a=255):
	return (r, g, b, a)


def clamp(v):
	return max(0, min(255, int(v)))


def shade(c, f):
	return C(clamp(c[0] * f), clamp(c[1] * f), clamp(c[2] * f), 255)


def hue_light(c):
	return C(clamp(c[0] + 12), clamp(c[1] + 10), clamp(c[2] - 4), 255)


def hue_shadow(c):
	return C(clamp(c[0] - 8), clamp(c[1] - 6), clamp(c[2] + 10), 255)


def grain(x, y, s=0):
	return ((x * 17 + y * 31 + s * 13) & 7) - 3


class Canvas:
	def __init__(self, size=SIZE):
		self.size = size
		self.img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
		self.px = self.img.load()

	def put(self, x, y, c):
		if 0 <= x < self.size and 0 <= y < self.size:
			self.px[x, y] = c

	def fill_rect(self, x0, y0, w, h, col, seed=0):
		for yy in range(h):
			for xx in range(w):
				n = grain(xx, yy, seed)
				bias = (w / 2 - xx) + (h / 2 - yy)
				f = 1.06 if bias > 1.5 else (0.90 if bias < -1.5 else 1.0)
				c = shade(col, f)
				if f >= 1.04:
					c = hue_light(c)
				elif f <= 0.94:
					c = hue_shadow(c)
				c = C(clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n // 2), 255)
				if xx == 0 or yy == 0:
					c = shade(c, 1.08)
				elif xx == w - 1 or yy == h - 1:
					c = shade(c, 0.80)
				self.put(x0 + xx, y0 + yy, c)

	def paint_box(self, u, v, w, h, d, base, seed=0, face=None):
		# Minecraft cuboid UV: top, bottom, right, front, left, back
		self.fill_rect(u + d, v, w, d, hue_light(base), seed + 1)  # top
		self.fill_rect(u + d + w, v, w, d, shade(base, 0.72), seed + 2)  # bottom
		self.fill_rect(u, v + d, d, h, shade(base, 0.88), seed + 3)  # right
		self.fill_rect(u + d, v + d, w, h, base, seed + 4)  # front
		self.fill_rect(u + d + w, v + d, d, h, shade(base, 0.92), seed + 5)  # left
		self.fill_rect(u + d + w + d, v + d, w, h, shade(base, 0.84), seed + 6)  # back
		if face:
			face(self, u + d, v + d, w, h)

	def save(self, path: Path):
		path.parent.mkdir(parents=True, exist_ok=True)
		self.img.save(path)
		preview = self.img.resize((self.size * 6, self.size * 6), Image.NEAREST)
		preview.save(DRAFT / (path.stem + "_preview.png"))


def hopper_face(c: Canvas, x, y, w, h):
	# cyan crystal eyes
	c.put(x + 1, y + 1, C(90, 210, 230))
	c.put(x + w - 2, y + 1, C(90, 210, 230))
	c.put(x + 1, y + 2, C(40, 90, 120))
	c.put(x + w - 2, y + 2, C(40, 90, 120))
	c.put(x + w // 2, y + h - 2, C(180, 170, 190))


def beetle_face(c: Canvas, x, y, w, h):
	c.put(x + 1, y + 1, C(220, 230, 160))
	c.put(x + w - 2, y + 1, C(220, 230, 160))
	c.put(x + w // 2, y + 2, C(70, 90, 70))


def hare_face(c: Canvas, x, y, w, h):
	c.put(x + 1, y + 1, C(40, 28, 22))
	c.put(x + w - 2, y + 1, C(40, 28, 22))
	c.put(x + 1, y + 2, C(210, 150, 70))
	c.put(x + w - 2, y + 2, C(210, 150, 70))
	c.put(x + w // 2, y + h - 2, C(90, 50, 36))


def skink_face(c: Canvas, x, y, w, h):
	c.put(x + 1, y + 1, C(240, 200, 80))
	c.put(x + w - 2, y + 1, C(240, 200, 80))
	c.put(x + 1, y + 1, C(30, 22, 16))
	c.put(x + w - 2, y + 1, C(30, 22, 16))


def build_hopper():
	c = Canvas()
	fur = C(168, 172, 186)
	belly = C(198, 200, 210)
	ear = C(140, 148, 168)
	# body 6x5x8 @ 0,0
	c.paint_box(0, 0, 6, 5, 8, fur, 1)
	# head 5x4x5 @ 28,0
	c.paint_box(28, 0, 5, 4, 5, belly, 2, hopper_face)
	# ear 1x4x2 @ 0,18
	c.paint_box(0, 18, 1, 4, 2, ear, 3)
	# ear inner
	c.paint_box(8, 18, 1, 4, 2, C(190, 150, 170), 4)
	# leg 2x3x2 @ 16,18
	c.paint_box(16, 18, 2, 3, 2, shade(fur, 0.85), 5)
	# tail 2x2x3 @ 32,18
	c.paint_box(32, 18, 2, 2, 3, C(210, 214, 222), 6)
	# crystal speck on back
	c.put(10, 2, C(80, 190, 210))
	c.put(11, 3, C(50, 120, 150))
	c.save(ENT / "lunar_hopper.png")
	c.save(DRAFT / "lunar_hopper.png")


def build_beetle():
	c = Canvas()
	shell = C(92, 108, 118)
	plate = C(140, 156, 168)
	leg = C(60, 70, 78)
	c.paint_box(0, 0, 7, 3, 9, shell, 11)
	c.paint_box(0, 16, 6, 2, 8, plate, 12)  # shell ridge
	c.paint_box(32, 0, 4, 3, 4, C(110, 124, 132), 13, beetle_face)
	c.paint_box(48, 0, 1, 2, 1, leg, 14)
	c.paint_box(0, 28, 2, 1, 3, C(180, 200, 140), 15)  # glow node
	c.save(ENT / "selenite_beetle.png")
	c.save(DRAFT / "selenite_beetle.png")


def build_hare():
	c = Canvas()
	fur = C(168, 96, 52)
	cream = C(206, 150, 96)
	ear = C(120, 64, 40)
	c.paint_box(0, 0, 5, 5, 9, fur, 21)
	c.paint_box(28, 0, 4, 4, 4, cream, 22, hare_face)
	c.paint_box(0, 20, 1, 5, 2, ear, 23)
	c.paint_box(8, 20, 1, 5, 2, C(190, 110, 90), 24)
	c.paint_box(16, 20, 2, 4, 2, shade(fur, 0.82), 25)
	c.paint_box(32, 20, 2, 2, 2, C(220, 180, 130), 26)
	# dust stripe
	c.put(8, 3, C(120, 60, 32))
	c.put(9, 4, C(140, 72, 40))
	c.save(ENT / "dust_hare.png")
	c.save(DRAFT / "dust_hare.png")


def grazer_face(c: Canvas, x, y, w, h, eye, pupil):
	c.put(x + 1, y + 2, eye)
	c.put(x + w - 2, y + 2, eye)
	c.put(x + 1, y + 3, pupil)
	c.put(x + w - 2, y + 3, pupil)
	c.put(x + w // 2, y + h - 2, pupil)


def build_lunar_grazer():
	"""Tall thin strider: narrow body, long neck, crystal antlers."""
	c = Canvas(128)
	hide = C(186, 192, 204)
	belly = C(214, 218, 226)
	crystal = C(78, 198, 220)
	hoof = C(88, 98, 120)
	# body 7x6x12 @ 0,0
	c.paint_box(0, 0, 7, 6, 12, hide, 41)
	# neck 3x10x3 @ 40,0
	c.paint_box(40, 0, 3, 10, 3, shade(hide, 0.94), 42)
	# head 5x4x6 @ 54,0
	c.paint_box(54, 0, 5, 4, 6, belly, 43, lambda cv, x, y, w, h: grazer_face(cv, x, y, w, h, C(90, 220, 236), C(24, 70, 100)))
	# snout 3x2x3 @ 54,12
	c.paint_box(54, 12, 3, 2, 3, C(168, 176, 190), 44)
	# antler beams + tines
	c.paint_box(78, 0, 1, 8, 1, crystal, 45)
	c.paint_box(84, 0, 2, 1, 1, crystal, 46)
	c.paint_box(84, 4, 1, 1, 2, crystal, 47)
	c.paint_box(90, 0, 1, 8, 1, crystal, 48)
	c.paint_box(96, 0, 2, 1, 1, crystal, 49)
	c.paint_box(96, 4, 1, 1, 2, crystal, 50)
	# long thin legs
	for i, u in enumerate((40, 50, 60, 70)):
		c.paint_box(u, 20, 2, 16, 2, shade(hide, 0.88), 51 + i)
		c.fill_rect(u + 2, 20 + 2 + 14, 2, 2, hoof, 55 + i)
	# shoulder crystals
	c.paint_box(0, 36, 2, 3, 3, crystal, 59)
	c.paint_box(12, 36, 2, 3, 3, crystal, 60)
	# pale seam down the back
	for y in range(13, 24):
		c.put(16, y, C(120, 200, 214))
	c.save(ENT / "lunar_grazer.png")
	c.save(DRAFT / "lunar_grazer.png")


def build_mars_grazer():
	"""Low wide carapace: plated shell, six short legs, tucked head."""
	c = Canvas(128)
	shell = C(156, 82, 40)
	plate = C(196, 118, 62)
	belly = C(120, 68, 38)
	ridge = C(108, 54, 28)
	# shell 16x6x20 @ 0,0
	c.paint_box(0, 0, 16, 6, 20, shell, 61)
	# ridge 10x3x14 @ 0,28
	c.paint_box(0, 28, 10, 3, 14, ridge, 62)
	# side plates
	c.paint_box(52, 28, 2, 4, 12, plate, 63)
	c.paint_box(80, 28, 2, 4, 12, plate, 64)
	# belly 12x3x14 @ 0,48
	c.paint_box(0, 48, 12, 3, 14, belly, 65)
	# head 6x4x6 @ 72,0
	c.paint_box(72, 0, 6, 4, 6, C(178, 104, 54), 66, lambda cv, x, y, w, h: grazer_face(cv, x, y, w, h, C(40, 26, 18), C(230, 170, 70)))
	# snout 4x2x3 @ 72,12
	c.paint_box(72, 12, 4, 2, 3, C(132, 70, 36), 67)
	# six short legs
	for i, u in enumerate((0, 16, 32, 48, 64, 80)):
		c.paint_box(u, 68, 3, 4, 3, shade(shell, 0.78), 68 + i)
	# shell plates: hand-placed ochre tiles
	for x, y in ((22, 22), (28, 24), (34, 21), (40, 25), (26, 27), (36, 28)):
		c.put(x, y, C(214, 140, 74))
		c.put(x + 1, y, C(96, 48, 26))
	c.save(ENT / "mars_grazer.png")
	c.save(DRAFT / "mars_grazer.png")


def build_skink():
	c = Canvas()
	hide = C(176, 108, 48)
	belly = C(210, 160, 90)
	c.paint_box(0, 0, 4, 2, 10, hide, 31)
	c.paint_box(28, 0, 3, 2, 3, belly, 32, skink_face)
	c.paint_box(0, 16, 2, 1, 8, shade(hide, 0.8), 33)  # tail
	c.paint_box(24, 16, 1, 1, 2, shade(hide, 0.75), 34)
	# ochre bands
	for x in range(12, 22, 3):
		c.put(x, 12, C(120, 64, 28))
		c.put(x, 13, C(140, 78, 34))
	c.save(ENT / "ochre_skink.png")
	c.save(DRAFT / "ochre_skink.png")


def raster_item(rows, pal):
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()
	for y, row in enumerate(rows):
		for x, ch in enumerate(row):
			col = pal.get(ch)
			if col:
				px[x, y] = col
	return img


def build_book():
	pal = {
		".": None,
		"0": C(42, 28, 22),
		"1": C(92, 48, 32),
		"2": C(140, 72, 40),
		"3": C(186, 112, 58),
		"4": C(220, 168, 96),
		"p": C(232, 220, 196),
		"q": C(196, 180, 150),
		"c": C(70, 160, 190),
		"g": C(40, 90, 120),
	}
	rows = [
		"................",
		"..00000000000...",
		".0322222222230..",
		".03ppppppppp20..",
		".03pccccccqp20..",
		".03pcggggcqp20..",
		".03pccccccqp20..",
		".03ppppppppp20..",
		".03pqqqqqqqp20..",
		".03ppppppppp20..",
		".0322222222230..",
		"..01111111110...",
		"...000000000....",
		"................",
		"................",
		"................",
	]
	img = raster_item(rows, pal)
	ITEM.mkdir(parents=True, exist_ok=True)
	img.save(ITEM / "mission_log.png")
	img.resize((128, 128), Image.NEAREST).save(DRAFT / "mission_log_preview.png")


def build_dust():
	"""64x64 wind-blown dust sheet: ochre streaks, not snow flakes."""
	img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
	px = img.load()
	# hand-placed streak columns
	streaks = [
		(2, 0, 18, C(196, 112, 58, 90)),
		(3, 4, 28, C(168, 84, 42, 140)),
		(4, 10, 22, C(214, 140, 78, 110)),
		(9, 0, 40, C(150, 72, 36, 160)),
		(10, 8, 36, C(188, 104, 52, 120)),
		(16, 2, 30, C(176, 96, 48, 150)),
		(17, 14, 26, C(210, 132, 70, 100)),
		(23, 0, 48, C(142, 68, 34, 170)),
		(24, 6, 40, C(184, 100, 50, 130)),
		(30, 4, 34, C(200, 120, 64, 115)),
		(31, 18, 28, C(160, 80, 40, 145)),
		(38, 0, 44, C(172, 90, 44, 155)),
		(39, 12, 32, C(206, 128, 68, 105)),
		(45, 2, 38, C(154, 76, 38, 165)),
		(46, 16, 30, C(190, 108, 56, 125)),
		(52, 0, 50, C(148, 70, 34, 175)),
		(53, 10, 36, C(198, 116, 60, 120)),
		(58, 6, 28, C(180, 98, 48, 135)),
		(59, 20, 22, C(216, 146, 82, 95)),
	]
	for x, y0, length, col in streaks:
		for i in range(length):
			y = (y0 + i) % 64
			px[x, y] = col
			if x + 1 < 64 and i % 3 != 0:
				fade = (col[0], col[1], col[2], max(40, col[3] - 50))
				px[x + 1, y] = fade
	# sparse grit
	grit = [(7, 11), (13, 27), (21, 5), (28, 41), (35, 19), (42, 50), (49, 8), (56, 33), (61, 47)]
	for x, y in grit:
		px[x, y] = C(230, 170, 100, 180)
	ENV.mkdir(parents=True, exist_ok=True)
	img.save(ENV / "dust_storm.png")
	img.resize((256, 256), Image.NEAREST).save(DRAFT / "dust_storm_preview.png")


def main():
	DRAFT.mkdir(parents=True, exist_ok=True)
	ENT.mkdir(parents=True, exist_ok=True)
	build_hopper()
	build_beetle()
	build_hare()
	build_skink()
	build_lunar_grazer()
	build_mars_grazer()
	build_book()
	build_dust()
	print("peaceful drafts + assets written")


if __name__ == "__main__":
	main()

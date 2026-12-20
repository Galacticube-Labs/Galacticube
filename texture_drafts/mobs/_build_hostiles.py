"""Crater Wight + Dust Stalker entity skins.

Same craft bar as planet blocks: hand-authored grids + hue-shifted house palette.
Wight uses the lunar stone/dust family (texture_drafts/moon) on original mob UV layouts —
never paste block PNGs onto the atlas.
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "src/main/resources/assets/galacticube/textures/entity"
DRAFT = Path(__file__).resolve().parent
SIZE = 128


def C(r, g, b, a=255):
	return (r, g, b, a)


def clamp(v):
	return max(0, min(255, int(v)))


def shade(c, f):
	return C(clamp(c[0] * f), clamp(c[1] * f), clamp(c[2] * f), c[3] if len(c) > 3 else 255)


def hue_light(c):
	return C(clamp(c[0] + 14), clamp(c[1] + 8), clamp(c[2] - 6), 255)


def hue_shadow(c):
	return C(clamp(c[0] - 10), clamp(c[1] - 4), clamp(c[2] + 12), 255)


def grain(x, y, s=0):
	return ((x * 19 + y * 37 + s * 11) & 7) - 3


class Canvas:
	def __init__(self):
		self.img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
		self.px = self.img.load()

	def put(self, x, y, c):
		if 0 <= x < SIZE and 0 <= y < SIZE:
			self.px[x, y] = c

	def fill_rect(self, x0, y0, w, h, col, seed=0, rim=True):
		for yy in range(h):
			for xx in range(w):
				n = grain(xx, yy, seed)
				f = 1.0
				bias = (w / 2 - xx) + (h / 2 - yy)
				if bias > 2:
					f = 1.06
				elif bias < -2:
					f = 0.92
				c = shade(col, f)
				if f >= 1.04:
					c = hue_light(c)
				elif f <= 0.94:
					c = hue_shadow(c)
				c = C(clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n // 2), 255)
				if rim and (xx == 0 or yy == 0):
					c = shade(c, 1.1)
				elif rim and (xx == w - 1 or yy == h - 1):
					c = shade(c, 0.78)
				self.put(x0 + xx, y0 + yy, c)

	def paint_box(self, u, v, w, h, d, base, seed=0, front_art=None, top_art=None):
		self.fill_rect(u + d, v, w, d, hue_light(base), seed + 1)
		if top_art:
			for yy in range(d):
				for xx in range(w):
					ov = top_art(xx, yy, w, d)
					if ov:
						self.put(u + d + xx, v + yy, ov)
		self.fill_rect(u + d + w, v, w, d, hue_shadow(base), seed + 2)
		self.fill_rect(u, v + d, d, h, hue_shadow(base), seed + 3)
		self.fill_rect(u + d, v + d, w, h, base, seed + 4)
		if front_art:
			for yy in range(h):
				for xx in range(w):
					ov = front_art(xx, yy, w, h)
					if ov:
						self.put(u + d + xx, v + d + yy, ov)
		self.fill_rect(u + d + w, v + d, d, h, hue_light(base), seed + 5)
		self.fill_rect(u + d + w + d, v + d, w, h, hue_shadow(base), seed + 6)


# Lunar house palette — same hue family as texture_drafts/moon (cool slate shadows, silver-ash lights).
# Digits = stone strata; letters = entity accents (not block PNGs — original mob layouts).
LUNAR = {
	"0": C(52, 56, 68),
	"1": C(72, 76, 88),
	"2": C(92, 96, 108),
	"3": C(109, 113, 123),
	"4": C(125, 129, 138),
	"5": C(142, 145, 152),
	"6": C(158, 160, 166),
	"7": C(181, 183, 188),  # dust highlight
	"8": C(210, 211, 213),  # bright ash rim
	"v": C(14, 16, 24),     # visor void
	"c": C(110, 220, 248),  # cyan slit
	"g": C(176, 242, 255),  # cyan glow
	"d": C(36, 88, 132),    # cyan depth
	"k": C(36, 40, 50),     # claw / pick
	"m": C(58, 62, 72),     # claw mid
	"s": C(48, 52, 64),     # seam / mortar
}

# Keep STALK keys below; WIGHT alias for any leftover refs
WIGHT = LUNAR

STALK = {
	"hide": C(172, 98, 54),
	"hide_l": C(222, 152, 90),
	"hide_d": C(96, 48, 30),
	"plate": C(72, 36, 24),
	"sand": C(214, 164, 104),
	"amber": C(255, 200, 72),
	"amber_d": C(200, 110, 28),
	"dark": C(32, 18, 12),
	"plume": C(148, 92, 54),
	"plume_d": C(78, 42, 26),
	"tooth": C(236, 214, 176),
	"scar": C(48, 24, 16),
}


def stamp_grid(cv: Canvas, x0: int, y0: int, rows: list[str], pal: dict, light_tl: bool = True):
	"""Paint a hand-authored face grid (moon-block style)."""
	for yy, row in enumerate(rows):
		for xx, ch in enumerate(row):
			col = pal.get(ch)
			if col is None:
				continue
			c = col
			if light_tl:
				bias = (len(row) / 2 - xx) + (len(rows) / 2 - yy)
				if bias > 2:
					c = hue_light(c)
				elif bias < -2:
					c = hue_shadow(c)
			cv.put(x0 + xx, y0 + yy, c)


def paint_box_grids(cv: Canvas, u: int, v: int, w: int, h: int, d: int,
		front: list[str], top: list[str] | None, pal: dict, side_ch: str = "2"):
	"""Vanilla cuboid UV with hand grids on front + top; sides from palette digit."""
	side = pal[side_ch]
	# top / bottom
	if top is not None:
		stamp_grid(cv, u + d, v, top, pal)
	else:
		cv.fill_rect(u + d, v, w, d, hue_light(side), 1, rim=False)
	cv.fill_rect(u + d + w, v, w, d, hue_shadow(side), 2, rim=False)
	# left / front / right / back
	cv.fill_rect(u, v + d, d, h, hue_shadow(side), 3, rim=False)
	stamp_grid(cv, u + d, v + d, front, pal)
	cv.fill_rect(u + d + w, v + d, d, h, hue_light(side), 5, rim=False)
	cv.fill_rect(u + d + w + d, v + d, w, h, hue_shadow(side), 6, rim=False)


def build_wight() -> Image.Image:
	"""Crater Wight — hand-grid lunar regolith skin (same craft bar as moon blocks)."""
	cv = Canvas()
	P = LUNAR

	# Body chassis 16×8×18 @ (0,0) — interlocking plates + two chest craters
	body_front = [
		"4554332212345543",
		"3443211011234432",
		"s33321001233333s",
		"2334011101433223",
		"3443200000234432",
		"s23321111233223s",
		"1223344334433211",
		"0112233443322110",
	]
	body_top = [
		"4554433223344554",
		"3443322112233443",
		"2332211001122332",
		"1221010000011221",
		"2332001111002332",
		"3443011111103443",
		"2332100000012332",
		"1221012222101221",
		"2332110111122332",
		"3443221221233443",
		"4554332332344554",
		"3443221221233443",
		"2332110111122332",
		"1221000000011221",
		"2332111221122332",
		"3443222332233443",
		"4554333443344554",
		"3443222332233443",
	]
	paint_box_grids(cv, 0, 0, 16, 8, 18, body_front, body_top, P, "3")

	# Upper deck 14×4×14 @ (0,26)
	deck_front = [
		"34433221122334",
		"23321000112332",
		"12210111101221",
		"01122333322110",
	]
	deck_top = [
		"45544332233445",
		"34430111103443",
		"23320000002332",
		"12210111101221",
		"23321101112332",
		"34432212223443",
		"23321000002332",
		"12210122201221",
		"23321101112332",
		"34432212223443",
		"45543323334554",
		"34432212223443",
		"23321101112332",
		"12210000001221",
	]
	paint_box_grids(cv, 0, 26, 14, 4, 14, deck_front, deck_top, P, "2")

	# Side plates 3×7×12
	plate_f = [
		"543",
		"432",
		"321",
		"210",
		"321",
		"432",
		"543",
	]
	plate_t = ["455443322334", "344332211223"] * 6
	plate_t = plate_t[:12]
	# depth 12 → top rows need width 3; rebuild
	plate_top = [
		"455", "344", "233", "122", "233", "344",
		"233", "122", "011", "122", "233", "344",
	]
	paint_box_grids(cv, 68, 0, 3, 7, 12, plate_f, plate_top, P, "1")
	paint_box_grids(cv, 98, 0, 3, 7, 12, plate_f, plate_top, P, "1")

	# Crater bosses — dark bowls
	ca_front = ["455445", "301103"]
	ca_top = [
		"455445",
		"340043",
		"301103",
		"301103",
		"340043",
		"455445",
	]
	paint_box_grids(cv, 68, 20, 6, 2, 6, ca_front, ca_top, P, "1")
	cb_front = ["45454", "30103"]
	cb_top = [
		"45454",
		"30103",
		"30003",
		"30103",
		"45454",
	]
	paint_box_grids(cv, 92, 20, 5, 2, 5, cb_front, cb_top, P, "1")
	cc_front = ["4545"]
	cc_top = [
		"4545",
		"3013",
		"3013",
		"4545",
	]
	paint_box_grids(cv, 112, 20, 4, 1, 4, cc_front, cc_top, P, "1")

	# Rump 12×6×5
	rump_f = [
		"455443322334",
		"344332211223",
		"233221101122",
		"122110011221",
		"233221122332",
		"122111223321",
	]
	rump_t = [
		"455443322334",
		"344332211223",
		"233221101122",
		"122110011221",
		"233221122332",
	]
	paint_box_grids(cv, 0, 44, 12, 6, 5, rump_f, rump_t, P, "2")

	# Head 11×9×9 — heavy brow + cyan slit eyes
	head_front = [
		"67888888876",
		"56777777765",
		"sssssssssss",
		"vvvvvvvvvvv",
		"vgcvvvvvcgv",
		"vdcvvvvvcdv",
		"23321012332",
		"12210101221",
		"01122322110",
	]
	head_top = [
		"56777666775",
		"45665055664",
		"34550101553",
		"23440000442",
		"34550101553",
		"45665055664",
		"56777666775",
		"45666555664",
		"34555444553",
	]
	paint_box_grids(cv, 0, 56, 11, 9, 9, head_front, head_top, P, "3")

	# Brow shelf 10×3×2
	brow_f = [
		"7888888887",
		"6777777776",
		"ssssssssss",
	]
	brow_t = [
		"7888888887",
		"6777777776",
	]
	paint_box_grids(cv, 40, 56, 10, 3, 2, brow_f, brow_t, P, "4")

	# Visor plate 8×3×1 (mostly void — eyes live on head)
	visor_f = [
		"vvvvvvvv",
		"vgcvcgv",
		"vdvvdvdv",
	]
	# fix width 8
	visor_f = [
		"vvvvvvvv",
		"vgcvcgvv",
		"vdvvdvdv",
	]
	visor_t = ["vvvvvvvv"]
	paint_box_grids(cv, 40, 61, 8, 3, 1, visor_f, visor_t, P, "v")

	# Cheeks 2×4×5
	cheek_f = ["54", "43", "32", "21"]
	cheek_t = ["54", "43", "32", "21", "32"]
	paint_box_grids(cv, 40, 66, 2, 4, 5, cheek_f, cheek_t, P, "2")
	paint_box_grids(cv, 54, 66, 2, 4, 5, cheek_f, cheek_t, P, "2")

	# Jaw 8×2×6
	jaw_f = [
		"23322112",
		"12211021",
	]
	jaw_t = [
		"34433223",
		"23322112",
		"12211021",
		"01100110",
		"12211021",
		"23322112",
	]
	paint_box_grids(cv, 96, 56, 8, 2, 6, jaw_f, jaw_t, P, "1")

	# Arms 4×9×4
	arm_f = [
		"4554",
		"3443",
		"s22s",
		"2332",
		"1221",
		"s22s",
		"mmmm",
		"kkkk",
		"kmmk",
	]
	arm_t = [
		"4554",
		"3443",
		"2332",
		"1221",
	]
	paint_box_grids(cv, 34, 44, 4, 9, 4, arm_f, arm_t, P, "2")
	paint_box_grids(cv, 70, 44, 4, 9, 4, arm_f, arm_t, P, "2")

	# Hooks
	hook1_f = ["mk", "kk"]
	hook1_t = ["mk", "kk", "kk", "kk", "kk", "kk", "kk", "km"]
	paint_box_grids(cv, 50, 44, 2, 2, 8, hook1_f, hook1_t, P, "k")
	hook2_f = ["k"]
	hook2_t = ["k"] * 7
	paint_box_grids(cv, 50, 54, 1, 1, 7, hook2_f, hook2_t, P, "k")
	hook3_t = ["k"] * 6
	paint_box_grids(cv, 66, 54, 1, 1, 6, hook2_f, hook3_t, P, "k")

	# Legs 6×10×6
	leg_f = [
		"455445",
		"344334",
		"s2222s",
		"233332",
		"122221",
		"233332",
		"s2222s",
		"122221",
		"011110",
		"001100",
	]
	leg_t = [
		"455445",
		"344334",
		"233332",
		"122221",
		"233332",
		"344334",
	]
	foot_f = [
		"3444334",
		"1222121",
	]
	foot_t = [
		"4554454",
		"3400043",
		"3011103",
		"3011103",
		"3011103",
		"3400043",
		"4554454",
	]
	paint_box_grids(cv, 0, 76, 6, 10, 6, leg_f, leg_t, P, "2")
	paint_box_grids(cv, 24, 76, 7, 2, 7, foot_f, foot_t, P, "1")
	paint_box_grids(cv, 52, 76, 6, 10, 6, leg_f, leg_t, P, "2")
	paint_box_grids(cv, 76, 76, 7, 2, 7, foot_f, foot_t, P, "1")
	paint_box_grids(cv, 0, 100, 6, 10, 6, leg_f, leg_t, P, "1")
	paint_box_grids(cv, 24, 100, 7, 2, 7, foot_f, foot_t, P, "1")
	paint_box_grids(cv, 52, 100, 6, 10, 6, leg_f, leg_t, P, "1")
	paint_box_grids(cv, 76, 100, 7, 2, 7, foot_f, foot_t, P, "1")
	return cv.img


def build_stalker() -> Image.Image:
	cv = Canvas()
	T = STALK

	def body_front(x, y, w, h):
		if y in (1, 4) and 1 <= x <= 8:
			return T["plate"]
		if x in (0, 9):
			return T["hide_d"]
		if (x + y) % 5 == 0:
			return shade(T["sand"], 0.92)
		return None

	def body_top(x, y, w, h):
		if y in (2, 6, 10, 14) and 1 <= x <= 8:
			return T["plate"]
		if (x * 3 + y) % 7 == 0:
			return shade(T["sand"], 0.9)
		return None

	cv.paint_box(0, 0, 10, 7, 16, T["hide"], 31, body_front, body_top)
	cv.paint_box(0, 40, 7, 3, 12, T["plate"], 32)
	cv.paint_box(52, 40, 2, 4, 7, T["hide"], 33)
	cv.paint_box(72, 40, 2, 4, 7, T["hide"], 34)

	def head_front(x, y, w, h):
		if y == 0 and 1 <= x <= 6:
			return T["plate"]
		if y == 2 and x in (1, 2, 5, 6):
			return T["amber"]
		if y == 3 and x in (1, 6):
			return T["amber_d"]
		if x == 4 and 1 <= y <= 4:
			return T["scar"]
		if y == 4 and x in (3, 5):
			return T["dark"]
		if y == 5 and 2 <= x <= 5:
			return T["hide_d"]
		return None

	cv.paint_box(0, 64, 8, 6, 9, T["hide"], 41, head_front)

	def snout_front(x, y, w, h):
		if y == 1 and x in (1, 3):
			return T["dark"]
		return None

	cv.paint_box(40, 64, 5, 3, 4, T["hide_d"], 42, snout_front)

	def jaw_front(x, y, w, h):
		if y == 0:
			return T["dark"]
		return T["hide_d"]

	cv.paint_box(64, 64, 5, 2, 8, T["dark"], 43, jaw_front)
	cv.paint_box(96, 64, 1, 2, 1, T["tooth"], 44)
	cv.paint_box(100, 64, 1, 2, 1, T["tooth"], 45)
	cv.paint_box(104, 64, 1, 2, 1, T["tooth"], 46)
	cv.paint_box(0, 96, 2, 4, 9, T["plate"], 47)
	cv.paint_box(24, 96, 1, 2, 2, T["hide_d"], 48)
	cv.paint_box(28, 96, 1, 2, 2, T["hide_d"], 49)

	def leg_front(x, y, w, h):
		if y in (2, 5):
			return T["plate"]
		return None

	cv.paint_box(64, 0, 4, 9, 4, T["hide"], 50, leg_front)
	cv.paint_box(80, 0, 5, 2, 5, T["plate"], 51)
	cv.paint_box(96, 0, 4, 9, 4, T["hide"], 52, leg_front)
	cv.paint_box(112, 0, 5, 2, 5, T["plate"], 53)
	cv.paint_box(64, 24, 4, 9, 4, T["hide_d"], 54, leg_front)
	cv.paint_box(80, 24, 5, 2, 5, T["plate"], 55)
	cv.paint_box(96, 24, 4, 9, 4, T["hide_d"], 56, leg_front)
	cv.paint_box(112, 24, 5, 2, 5, T["plate"], 57)

	def plume_front(x, y, w, h):
		if (x * 5 + y * 3) % 6 == 0:
			return shade(T["sand"], 0.88)
		if y == 0:
			return T["plume"]
		return None

	cv.paint_box(40, 96, 7, 7, 9, T["plume"], 60, plume_front)
	cv.paint_box(80, 96, 5, 5, 6, T["plume_d"], 61)
	return cv.img


def build_wight_eyes(skin: Image.Image) -> Image.Image:
	"""Emissive overlay — only cyan visor pixels, rest transparent."""
	eyes = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
	sp = skin.load()
	ep = eyes.load()
	for y in range(SIZE):
		for x in range(SIZE):
			r, g, b, a = sp[x, y]
			# Cyan / ice glow from the visor slit
			if a > 200 and b > 200 and g > 160 and r < 200 and (g + b) > r * 2:
				ep[x, y] = (min(255, r + 40), min(255, g + 20), 255, 255)
	return eyes


def main():
	OUT.mkdir(parents=True, exist_ok=True)
	DRAFT.mkdir(parents=True, exist_ok=True)
	wight = build_wight()
	stalk = build_stalker()
	eyes = build_wight_eyes(wight)
	wight.save(OUT / "crater_wight.png")
	eyes.save(OUT / "crater_wight_eyes.png")
	stalk.save(OUT / "dust_stalker.png")
	wight.resize((512, 512), Image.NEAREST).save(DRAFT / "crater_wight_skin.png")
	stalk.resize((512, 512), Image.NEAREST).save(DRAFT / "dust_stalker_skin.png")
	wight.crop((9, 65, 20, 74)).resize((176, 144), Image.NEAREST).save(DRAFT / "crater_wight_face.png")
	stalk.crop((9, 73, 17, 79)).resize((160, 120), Image.NEAREST).save(DRAFT / "dust_stalker_face.png")
	print("deployed", OUT / "crater_wight.png", OUT / "crater_wight_eyes.png", OUT / "dust_stalker.png")


if __name__ == "__main__":
	main()

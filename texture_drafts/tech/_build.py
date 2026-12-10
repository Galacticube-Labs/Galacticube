"""Tech / station / fluid block drafts — Galacticube house style.

Hand grids only (cool metal + cyan HUD + amber oil). No noise/fbm.
ship_constructor = 64×64 atlas of 16×16 tiles (matches model UV layout).
crude_oil_flow = 32×32 (vanilla flowing-fluid convention).

Run: python _build.py
Draft only — deploy after approval.
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

OUT = Path(__file__).resolve().parent

METAL = {
	"0": (24, 28, 36),
	"1": (40, 44, 54),
	"2": (58, 62, 74),
	"3": (80, 84, 96),
	"4": (108, 112, 122),
	"5": (144, 146, 152),
	"6": (180, 180, 182),
	"7": (214, 212, 206),
}
CYAN = {
	"p": (12, 44, 68),
	"q": (20, 88, 112),
	"r": (42, 158, 178),
	"s": (88, 214, 228),
	"t": (180, 244, 250),
}
AMBER = {
	"a": (72, 36, 14),
	"b": (110, 56, 18),
	"c": (158, 82, 24),
	"d": (200, 118, 36),
	"e": (236, 168, 72),
}
OIL = {
	"i": (12, 10, 14),
	"j": (28, 20, 16),
	"k": (48, 32, 22),
	"l": (72, 48, 28),
	"m": (96, 64, 34),
	"n": (58, 40, 48),  # cool shadow pocket
}


def merge(*ds):
	o = {}
	for d in ds:
		o.update(d)
	return o


PAL_TECH = merge(METAL, CYAN)
PAL_CRATE = merge(METAL, AMBER)
PAL_OIL = merge(OIL, AMBER)
PAL_GLASS = merge(METAL, CYAN)


def G(*rows: str) -> list[str]:
	assert len(rows) == 16
	for i, r in enumerate(rows):
		assert len(r) == 16, f"row {i} len={len(r)} {r!r}"
	return list(rows)


def paint(grid: list[str], pal: dict, size: int = 16, alpha: dict[str, int] | None = None) -> Image.Image:
	img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
	px = img.load()
	for y, row in enumerate(grid):
		for x, ch in enumerate(row):
			a = 255 if alpha is None else alpha.get(ch, 255)
			if a <= 0:
				px[x, y] = (0, 0, 0, 0)
			else:
				px[x, y] = (*pal[ch], a)
	return img


def save(name: str, img: Image.Image) -> Image.Image:
	img.save(OUT / f"{name}.png")
	return img


def hull_bevel(inner: list[str]) -> list[str]:
	"""Wrap a 14×14-ish face with standard 1px cube bevel using metal digits."""
	# Expect full 16 rows already with bevel baked in maps — helper unused if maps complete.
	return inner


# ── Shared metal plate (corner filler / floor) ────────────────

METAL_PLATE = G(
	"7665555555555430",
	"6544444444444320",
	"5433334333334310",
	"5433222222234310",
	"5433211111234310",
	"5433212221234310",
	"5433223332234310",
	"5434333333344310",
	"5434333333344310",
	"5433223332234310",
	"5433212221234310",
	"5433211111234310",
	"5433222222234310",
	"5433333333334310",
	"5321111111113210",
	"4100000000000010",
)

METAL_VENT = G(
	"7665555555555430",
	"6544444444444320",
	"5430000000004310",
	"5432222222224310",
	"5430000000004310",
	"5432222222224310",
	"5430000000004310",
	"5432222222224310",
	"5430000000004310",
	"5432222222224310",
	"5430000000004310",
	"543222s222224310",
	"5433333333334310",
	"5432222222224310",
	"5321111111113210",
	"4100000000000010",
)

ARM_BONE = G(
	"4333333333333320",
	"3555555555555530",
	"3666666666666630",
	"3555555555555530",
	"4333333333333320",
	"3222222222222210",
	"2111111111111100",
	"1000000000000000",
	"1000000000000000",
	"2111111111111100",
	"3222222222222210",
	"4333333333333320",
	"3555555555555530",
	"3666666666666630",
	"3555555555555530",
	"4333333333333320",
)

# trim bone to readable vertical strip look when sampled as thin UV
JOINT = G(
	"4333333333333320",
	"3555555555555530",
	"36sssssssssss630",
	"35rrrrrrrrrrr530",
	"36sssssssssss630",
	"3555555555555530",
	"4333333333333320",
	"3222222222222210",
	"2111111111111100",
	"3222222222222210",
	"4333333333333320",
	"3555555555555530",
	"36ttttttttttt630",
	"35sssssssssss530",
	"3555555555555530",
	"4333333333333320",
)

CLAW = G(
	"4333333333333320",
	"3555555555555530",
	"36ss66666666s630",
	"35s744444447s530",
	"36s744444447s630",
	"35s744444447s530",
	"36ss66666666s630",
	"3555555555555530",
	"4333333333333320",
	"3222222222222210",
	"2111111111111100",
	"3222222222222210",
	"4333333333333320",
	"3555555555555530",
	"3666666666666630",
	"4333333333333320",
)

def _fix_screen():
	return G(
		"7665555555555430",
		"6544444444444320",
		"543pppppppppp310",
		"543pqqrrrrqqp310",
		"543pqrssttrqp310",
		"543pqrtttttrq310",
		"543pqrtttttrq310",
		"543pqrssttrqp310",
		"543pqqrrrrqqp310",
		"543ppppsspppp310",
		"543ppppttpppp310",
		"543pppppppppp310",
		"5433333333334310",
		"5432222222224310",
		"5321111111113210",
		"4100000000000010",
	)

FLOOR = G(
	"7665555555555430",
	"6544444444444320",
	"5432223222234310",
	"5432112111124310",
	"5432223222234310",
	"5432112111124310",
	"5432223222234310",
	"5432112111124310",
	"5432223222234310",
	"5432112111124310",
	"5432223222234310",
	"5432112111124310",
	"5432223222234310",
	"5433333333334310",
	"5321111111113210",
	"4100000000000010",
)


def blit16(atlas: Image.Image, tile: Image.Image, col: int, row: int):
	"""Place 16×16 tile into 64×64 atlas at grid cell (col,row) 0..3."""
	atlas.paste(tile, (col * 16, row * 16))


def ship_constructor() -> Image.Image:
	"""64×64 atlas. UV cells (in 0–16 space → ×4 px):
	  (0,0) sides/base metal   (1,0) top panel
	  (0,1) arm face/vent      (1,1) joints / tools
	  (0,2) floor/underside    (2,0) screen
	"""
	atlas = Image.new("RGBA", (64, 64), (20, 22, 28, 255))
	tiles = {
		(0, 0): paint(METAL_PLATE, PAL_TECH),
		(1, 0): paint(METAL_PLATE, PAL_TECH),  # top — slightly different below
		(2, 0): paint(_fix_screen(), PAL_TECH),
		(3, 0): paint(JOINT, PAL_TECH),
		(0, 1): paint(METAL_VENT, PAL_TECH),
		(1, 1): paint(CLAW, PAL_TECH),
		(2, 1): paint(ARM_BONE, PAL_TECH),
		(3, 1): paint(JOINT, PAL_TECH),
		(0, 2): paint(FLOOR, PAL_TECH),
		(1, 2): paint(METAL_PLATE, PAL_TECH),
		(2, 2): paint(METAL_VENT, PAL_TECH),
		(3, 2): paint(CLAW, PAL_TECH),
		(0, 3): paint(FLOOR, PAL_TECH),
		(1, 3): paint(ARM_BONE, PAL_TECH),
		(2, 3): paint(_fix_screen(), PAL_TECH),
		(3, 3): paint(METAL_PLATE, PAL_TECH),
	}
	# top face: cyan docking cross on metal
	top = paint(G(
		"7665555555555430",
		"6544444444444320",
		"5433333333334310",
		"5433222ss2224310",
		"5433222tt2224310",
		"5433ssstttsss310",
		"5433ttttttttt310",
		"5433ssstttsss310",
		"5433ssstttsss310",
		"5433ttttttttt310",
		"5433ssstttsss310",
		"5433222tt2224310",
		"5433222ss2224310",
		"5433333333334310",
		"5321111111113210",
		"4100000000000010",
	), PAL_TECH)
	tiles[(1, 0)] = top

	for (c, r), im in tiles.items():
		blit16(atlas, im, c, r)
	return save("ship_constructor", atlas)


# ── STATION CORE ──────────────────────────────────────────────

def station_core() -> Image.Image:
	rows = G(
		"7665555555555430",
		"6544444444444320",
		"5433ss3333ss4310",
		"543s3222223s4310",
		"543s21pppp12s310",
		"543321qttqq12310",
		"543321rtttt12310",
		"54332prtttrp4310",
		"54332prtttrp4310",
		"543321rtttt12310",
		"543321qttqq12310",
		"543s21pppp12s310",
		"543s3222223s4310",
		"5433ss3333ss4310",
		"5321111111113210",
		"4100000000000010",
	)
	return save("station_core", paint(rows, PAL_TECH))
# ── WORKER CONSOLE ────────────────────────────────────────────

WORKER_CONSOLE = G(
	"7665555555555430",
	"6544444444444320",
	"543pppppppppp310",
	"543pqqrrrrqqp310",
	"543pqrssttrqp310",
	"543pqrtttttrq310",
	"543pqrtttttrq310",
	"543pqrssttrqp310",
	"543pqqrrrrqqp310",
	"543ppppttpppp310",
	"5433333ss3334310",
	"5433a33s33b33410",
	"5433333333334310",
	"5432222222224310",
	"5321111111113210",
	"4100000000000010",
)


def worker_console() -> Image.Image:
	# amber + cyan status LEDs under screen
	pal = merge(PAL_TECH, AMBER)
	return save("worker_console", paint(WORKER_CONSOLE, pal))


# ── WORKER CRATE ──────────────────────────────────────────────

WORKER_CRATE = G(
	"7665555555555430",
	"6544444444444320",
	"543bbbbbbbbbb310",
	"543bcccccccab310",
	"543bcdddddcab310",
	"543bcdeeedcab310",
	"543bcdeeedcab310",
	"543bcdddddcab310",
	"543bcccccccab310",
	"543bbbbbbbbbb310",
	"5433333aa3334310",
	"5432222222224310",
	"5433333333334310",
	"5432222222224310",
	"5321111111113210",
	"4100000000000010",
)


def worker_crate() -> Image.Image:
	return save("worker_crate", paint(WORKER_CRATE, PAL_CRATE))


# ── SPACE GLASS ───────────────────────────────────────────────

# Pane side: translucent cyan field + denser rim (matches live alpha range ~85–255).
# '_' = fully cut (pane edge), glass mid = ~110, highlights denser.
SPACE_GLASS_PANE = G(
	"_qqqqqqqqqqqqq__",
	"_qrrssttttssrq__",
	"_qrssttttttsrq__",
	"_qrssttttttsrq__",
	"_qrsssttttssrq__",
	"_qrrssttttssrq__",
	"_qrrrsstttssrq__",
	"_qrrrsstttssrq__",
	"_qrrrsstttssrq__",
	"_qrrssttttssrq__",
	"_qrsssttttssrq__",
	"_qrssttttttsrq__",
	"_qrssttttttsrq__",
	"_qrrssttttssrq__",
	"_qppppppppppppq_",
	"________________",
)

SPACE_GLASS_PANE_TOP = G(
	"________________",
	"_6555555555556__",
	"_5qqqqqqqqqqq5__",
	"_5qrrrrrrrrrq5__",
	"_5qrsssssssrq5__",
	"_5qrstttttsrq5__",
	"_5qrstttttsrq5__",
	"_5qrstttttsrq5__",
	"_5qrstttttsrq5__",
	"_5qrstttttsrq5__",
	"_5qrsssssssrq5__",
	"_5qrrrrrrrrrq5__",
	"_5qqqqqqqqqqq5__",
	"_6555555555556__",
	"________________",
	"________________",
)

GLASS_ALPHA = {
	"_": 0,
	"0": 0,
	"1": 40,
	"2": 60,
	"3": 90,
	"4": 120,
	"5": 160,
	"6": 200,
	"7": 230,
	"p": 90,
	"q": 110,
	"r": 140,
	"s": 180,
	"t": 220,
}


def space_glass_pane() -> Image.Image:
	return save("space_glass_pane", paint(SPACE_GLASS_PANE, PAL_GLASS, alpha=GLASS_ALPHA))


def space_glass_pane_top() -> Image.Image:
	return save("space_glass_pane_top", paint(SPACE_GLASS_PANE_TOP, PAL_GLASS, alpha=GLASS_ALPHA))


# ── CRUDE OIL ─────────────────────────────────────────────────

CRUDE_OIL_STILL = G(
	"ikkjjkkjjkkjjkki",
	"kjllljkknkjllljk",
	"jllmljjkkjjlmmlj",
	"jlmmmljkknjlmmmj",
	"kjllljkkjjkjlllk",
	"ikkjjkknnkjjkkki",
	"kjllljkkjjkjlllk",
	"jllmljkkknjlmmmj",
	"jlmmmljjkkjlmmmj",
	"kjllljkknnkjlllk",
	"ikkjjkkjjkkjjkki",
	"kjllljkkjjkjlllk",
	"jllmljkknnjlmmmj",
	"jlmmmljjkkjlmmmj",
	"kjllljkkjjkjlllk",
	"ikkjjkknnkjjkkki",
)


def crude_oil_still() -> Image.Image:
	return save("crude_oil_still", paint(CRUDE_OIL_STILL, PAL_OIL))


def crude_oil_flow() -> Image.Image:
	"""32×32 flowing fluid: vertical streams + cool pockets, hand grid (no noise)."""
	# Build from 2×2 of 16 patterns with phase shift for flow feel
	base = CRUDE_OIL_STILL
	shifted = base[2:] + base[:2]
	img = Image.new("RGBA", (32, 32), (0, 0, 0, 255))
	px = img.load()
	# left column: base, right: shifted; bottom half further phase
	phases = [
		(0, 0, base),
		(16, 0, shifted),
		(0, 16, shifted[1:] + shifted[:1]),
		(16, 16, base[3:] + base[:3]),
	]
	for ox, oy, grid in phases:
		for y, row in enumerate(grid):
			for x, ch in enumerate(row):
				# brighten center of each stream band for “flow ridge”
				rgb = PAL_OIL[ch]
				if ch in ("l", "m") and (x + y) % 4 == 0:
					rgb = PAL_OIL["m"] if ch == "l" else AMBER["d"]
				px[ox + x, oy + y] = (*rgb, 255)
	return save("crude_oil_flow", img)


# ── PREVIEW ───────────────────────────────────────────────────

def _font(size: int):
	for p in ("C:/Windows/Fonts/segoeui.ttf", "C:/Windows/Fonts/arial.ttf"):
		try:
			return ImageFont.truetype(p, size)
		except OSError:
			pass
	return ImageFont.load_default()


def preview(imgs: dict[str, Image.Image]):
	scale = 10
	cols = 4
	names = list(imgs.keys())
	# show ship_constructor smaller relative — already 64
	gap = 14
	label_h = 20
	# normalize display size: 16→160, 32→160, 64→160
	disp = 160
	rows_n = (len(names) + cols - 1) // cols
	W = cols * disp + (cols + 1) * gap
	H = rows_n * (disp + label_h) + (rows_n + 1) * gap + 40
	sheet = Image.new("RGBA", (W, H), (16, 18, 24, 255))
	draw = ImageDraw.Draw(sheet)
	font = _font(13)
	for i, name in enumerate(names):
		r, c = divmod(i, cols)
		im = imgs[name]
		up = im.resize((disp, disp), Image.NEAREST)
		x = gap + c * (disp + gap)
		y = gap + r * (disp + label_h + gap)
		sheet.alpha_composite(up, (x, y))
		draw.text((x, y + disp + 2), f"{name} {im.size[0]}²", fill=(170, 180, 190), font=font)
	draw.text((gap, H - 30), "DRAFT — texture_drafts/tech · atlas sheet", fill=(130, 140, 150), font=_font(16))
	sheet.save(OUT / "_preview_atlas.png")
	print("wrote _preview_atlas.png")


def main():
	imgs = {
		"ship_constructor": ship_constructor(),
		"station_core": station_core(),
		"worker_console": worker_console(),
		"worker_crate": worker_crate(),
		"space_glass_pane": space_glass_pane(),
		"space_glass_pane_top": space_glass_pane_top(),
		"crude_oil_still": crude_oil_still(),
		"crude_oil_flow": crude_oil_flow(),
	}
	preview(imgs)
	print("wrote", len(imgs), "draft textures")
	# 3D model turns (ship_constructor) becomes primary _preview.png
	from _preview_3d import main as preview_3d

	preview_3d()


if __name__ == "__main__":
	main()

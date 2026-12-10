"""Hand-authored 16×16 machine block drafts — Galacticube house style.

Same authorship rules as planet blocks (Mars/Moon):
  · 16-line char maps + hue-shifted palettes (cool shadows / warm lights)
  · readable structure — NO noise/fbm/salt
  · 1px cube bevel; amber power / cyan life accents

Run:  python _build.py
Draft only under texture_drafts/machines/ — deploy after approval.
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

OUT = Path(__file__).resolve().parent

METAL = {
	"0": (28, 32, 42),
	"1": (44, 48, 60),
	"2": (62, 66, 78),
	"3": (84, 88, 100),
	"4": (112, 116, 126),
	"5": (148, 150, 156),
	"6": (186, 186, 188),
	"7": (220, 218, 212),
}
AMBER = {
	"a": (96, 44, 16),
	"b": (148, 72, 22),
	"c": (210, 118, 36),
	"d": (255, 178, 72),
	"e": (255, 220, 140),
}
CYAN = {
	"p": (14, 48, 72),
	"q": (22, 96, 118),
	"r": (48, 168, 188),
	"s": (96, 220, 232),
	"t": (188, 246, 252),
}
CELL = {
	"u": (8, 16, 36),
	"v": (18, 40, 78),
	"w": (36, 78, 132),
	"x": (78, 130, 188),
	"y": (140, 188, 230),
}
SOOT = {
	"k": (16, 14, 14),
	"g": (36, 32, 30),
	"h": (52, 46, 42),
}
OIL = {
	"i": (22, 18, 14),
	"j": (48, 36, 22),
	"n": (92, 64, 28),
	"o": (148, 102, 40),
}


def merge(*dicts):
	out = {}
	for d in dicts:
		out.update(d)
	return out


PAL_COAL = merge(METAL, AMBER, SOOT)
PAL_CABLE = merge(METAL, AMBER)
PAL_SOLAR = merge(METAL, CELL)
PAL_CHARGE = merge(METAL, CYAN)
PAL_OXY = merge(METAL, CYAN)
PAL_OIL = merge(METAL, AMBER, OIL)
PAL_GLASS = merge(METAL, CYAN)


def paint(grid: list[str], pal: dict) -> Image.Image:
	assert len(grid) == 16, f"rows={len(grid)}"
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(grid):
		assert len(row) == 16, f"row {y} len={len(row)}: {row!r}"
		for x, ch in enumerate(row):
			px[x, y] = (*pal[ch], 255)
	return img


def save(name: str, img: Image.Image) -> Image.Image:
	img.save(OUT / f"{name}.png")
	return img


def G(*rows: str) -> list[str]:
	"""Assert every row is exactly 16 chars."""
	out = list(rows)
	assert len(out) == 16, f"need 16 rows, got {len(out)}"
	for i, r in enumerate(out):
		assert len(r) == 16, f"row {i} len={len(r)}: {r!r}"
	return out


# ── ENERGY CABLE ──────────────────────────────────────────────

def energy_cable() -> Image.Image:
	g = [["1"] * 16 for _ in range(16)]

	def put(x, y, ch):
		g[y][x] = ch

	for y in range(16):
		for x in range(16):
			if (x <= 4 or x >= 11) and (y <= 4 or y >= 11):
				g[y][x] = "2" if ((x // 2) + (y // 2)) % 2 == 0 else "1"
			else:
				g[y][x] = "1"

	for y in range(16):
		put(6, y, "a")
		put(9, y, "0")
		put(7, y, "d" if y % 3 != 2 else "e")
		put(8, y, "c" if y % 3 != 1 else "d")
	for y in (4, 5, 10, 11):
		put(6, y, "6" if y in (4, 10) else "5")
		put(9, y, "4" if y in (4, 10) else "3")
		put(7, y, "e" if y in (4, 10) else "d")
		put(8, y, "d" if y in (4, 10) else "c")

	for x in range(16):
		put(x, 6, "a")
		put(x, 9, "0")
		put(x, 7, "d" if x % 3 != 2 else "e")
		put(x, 8, "c" if x % 3 != 1 else "d")
	for x in (4, 5, 10, 11):
		put(x, 6, "6" if x in (4, 10) else "5")
		put(x, 9, "4" if x in (4, 10) else "3")
		put(x, 7, "e" if x in (4, 10) else "d")
		put(x, 8, "d" if x in (4, 10) else "c")

	put(6, 6, "6"); put(7, 6, "5"); put(8, 6, "5"); put(9, 6, "4")
	put(6, 7, "5"); put(7, 7, "e"); put(8, 7, "d"); put(9, 7, "2")
	put(6, 8, "4"); put(7, 8, "d"); put(8, 8, "a"); put(9, 8, "1")
	put(6, 9, "2"); put(7, 9, "1"); put(8, 9, "1"); put(9, 9, "0")

	return save("energy_cable", paint(["".join(r) for r in g], PAL_CABLE))


# ── COAL GENERATOR ────────────────────────────────────────────

COAL_GENERATOR = G(
	"7665555555555430",
	"6544444444444320",
	"543k3k3k3k3k4310",
	"543hhhhhhhhhh310",
	"543kdkdkdkdkd310",
	"543kgkgkgkgkg310",
	"543kdkekdkekd310",
	"543kgkgkgkgkg310",
	"543kdkdkdkdkd310",
	"543kgkgkgkgkg310",
	"543kdkekdkekd310",
	"543kgkgkgkgkg310",
	"543hhhhhhhhhh310",
	"5432222222222310",
	"5321111111113210",
	"4100000000000010",
)


def coal_generator() -> Image.Image:
	return save("coal_generator", paint(COAL_GENERATOR, PAL_COAL))


# ── SOLAR PANEL ───────────────────────────────────────────────

SOLAR_PANEL_TOP = G(
	"7665555555555430",
	"65uuuuuuuuuuu320",
	"54uvwxuvwxuvwx10",
	"54uwxyuwxyuwxy10",
	"54uxyuvwxuvwxu10",
	"54uyxwuyxwuyxw10",
	"54uvwxuvwxuvwx10",
	"54uwxyuwxyuwxy10",
	"54uxyuvwxuvwxu10",
	"54uyxwuyxwuyxw10",
	"54uvwxuvwxuvwx10",
	"54uwxyuwxyuwxy10",
	"54uxyuvwxuvwxu10",
	"54uuuuuuuuuuuu10",
	"5321111111113210",
	"4100000000000010",
)

SOLAR_PANEL_SIDE = G(
	"7665555555555430",
	"6544444444444320",
	"543yyyyyyyyyy310",
	"543xxxxxxxxxx310",
	"543wwwwwwwwww310",
	"543vvvvvvvvvv310",
	"5433333333333310",
	"5434444544444310",
	"5433333333333310",
	"5434444544444310",
	"5433333333333310",
	"5432122222212310",
	"5431111111111310",
	"5432222222222310",
	"5321111111113210",
	"4100000000000010",
)


def solar_panel_top() -> Image.Image:
	return save("solar_panel_top", paint(SOLAR_PANEL_TOP, PAL_SOLAR))


def solar_panel_side() -> Image.Image:
	return save("solar_panel_side", paint(SOLAR_PANEL_SIDE, PAL_SOLAR))


# ── CHARGER ───────────────────────────────────────────────────

CHARGER_TOP = G(
	"7665555555555430",
	"6544444444444320",
	"5433333ts3334310",
	"5432200000024310",
	"5432070007024310",
	"5432070007024310",
	"5432070007024310",
	"5432070007024310",
	"5432070007024310",
	"5432070007024310",
	"5432070007024310",
	"5432000000024310",
	"5433333333334310",
	"5432222222224310",
	"5321111111113210",
	"4100000000000010",
)

CHARGER_SIDE = G(
	"7665555555555430",
	"6544444444444320",
	"5433300000034310",
	"54333pppppp33410",
	"54333pqqqqp33410",
	"54333prrrrp33410",
	"54333prrrrp33410",
	"54333pssssp33410",
	"54333pssssp33410",
	"54333pttttp33410",
	"54333pttttp33410",
	"5433300000034310",
	"5437333333374310",
	"5432222222224310",
	"5321111111113210",
	"4100000000000010",
)


def charger_top() -> Image.Image:
	return save("charger_top", paint(CHARGER_TOP, PAL_CHARGE))


def charger_side() -> Image.Image:
	return save("charger_side", paint(CHARGER_SIDE, PAL_CHARGE))


# ── OXYGEN DISTRIBUTOR ────────────────────────────────────────

OXYGEN_DISTRIBUTOR_TOP = G(
	"7665555555555430",
	"654s4444444s4320",
	"5433333333334310",
	"54332ppppp234310",
	"5432pqqqqqp24310",
	"5432pqrssrq24310",
	"5432pqrstsr24310",
	"5432pqrstsr24310",
	"5432pqrstsr24310",
	"5432pqrssrq24310",
	"5432pqqqqqp24310",
	"54332ppppp234310",
	"5433333333334310",
	"5432222222224310",
	"5321111111113210",
	"4100000000000010",
)

OXYGEN_DISTRIBUTOR_SIDE = G(
	"7665555555555430",
	"6544444444444320",
	"5433300000034310",
	"54333pppppp33410",
	"54333pqqqqp33410",
	"54333pqqqqp33410",
	"54333prrrrp33410",
	"54333prrrrp33410",
	"54333pssssp33410",
	"54333pssssp33410",
	"54333pttttp33410",
	"5433300000034310",
	"5433131313134310",
	"5432222222224310",
	"5321111111113210",
	"4100000000000010",
)


def oxygen_distributor_top() -> Image.Image:
	return save("oxygen_distributor_top", paint(OXYGEN_DISTRIBUTOR_TOP, PAL_OXY))


def oxygen_distributor_side() -> Image.Image:
	return save("oxygen_distributor_side", paint(OXYGEN_DISTRIBUTOR_SIDE, PAL_OXY))


# ── OXYGEN DOME ───────────────────────────────────────────────

OXYGEN_DOME_GLASS = G(
	"7qqqqqqqqqqqqqp0",
	"qrrrrrrrrrrrrrp0",
	"qrssstsssssssrp0",
	"qrsstttssssssrp0",
	"qrssttttsssssrp0",
	"qrsssttttssssrp0",
	"qrssssttttsssrp0",
	"qrsssssttttssrp0",
	"qrssssssttttsrp0",
	"qrssssssstttsrp0",
	"qrssssssssttsrp0",
	"qrssssssssstsrp0",
	"qrrrrrrrrrrrrrp0",
	"qpppppppppppppp0",
	"q0000000000000p0",
	"0000000000000000",
)

OXYGEN_DOME_FRAME = G(
	"7665555555555430",
	"6544444444444320",
	"5433333333334310",
	"5433222222234310",
	"5433211111234310",
	"5433210001234310",
	"5433210ss0124310",
	"5433210tt0124310",
	"5433210tt0124310",
	"5433210ss0124310",
	"5433210001234310",
	"5433211111234310",
	"5433222222234310",
	"5433333333334310",
	"5321111111113210",
	"4100000000000010",
)


def oxygen_dome_glass() -> Image.Image:
	return save("oxygen_dome_glass", paint(OXYGEN_DOME_GLASS, PAL_GLASS))


def oxygen_dome_frame() -> Image.Image:
	return save("oxygen_dome_frame", paint(OXYGEN_DOME_FRAME, PAL_OXY))


# ── OIL REFINERY ──────────────────────────────────────────────

OIL_REFINERY = G(
	"7665555555555430",
	"6544444444444320",
	"543ii3333ii34310",
	"543ijj33jjj34310",
	"543ijj33jjj34310",
	"543ii3333ii34310",
	"5433333333334310",
	"5433aaaaaaa34310",
	"5433abbbbba34310",
	"5433accccca34310",
	"5433addeeaa34310",
	"5433aaaaaaa34310",
	"5433333333334310",
	"5432222222224310",
	"5321111111113210",
	"4100000000000010",
)


def oil_refinery() -> Image.Image:
	return save("oil_refinery", paint(OIL_REFINERY, PAL_OIL))


# ── PREVIEWS ──────────────────────────────────────────────────

def _font(size: int):
	for path in ("C:/Windows/Fonts/segoeui.ttf", "C:/Windows/Fonts/arial.ttf"):
		try:
			return ImageFont.truetype(path, size)
		except OSError:
			pass
	return ImageFont.load_default()


def preview_family(imgs: dict[str, Image.Image]):
	scale = 12
	cols = 4
	names = list(imgs.keys())
	rows_n = (len(names) + cols - 1) // cols
	gap = 12
	label_h = 22
	tile = 16 * scale
	W = cols * tile + (cols + 1) * gap
	H = rows_n * (tile + label_h) + (rows_n + 1) * gap + 36
	sheet = Image.new("RGBA", (W, H), (18, 20, 26, 255))
	draw = ImageDraw.Draw(sheet)
	font = _font(13)
	for i, name in enumerate(names):
		r, c = divmod(i, cols)
		up = imgs[name].resize((tile, tile), Image.NEAREST)
		x = gap + c * (tile + gap)
		y = gap + r * (tile + label_h + gap)
		sheet.alpha_composite(up, (x, y))
		draw.text((x, y + tile + 2), name, fill=(170, 180, 190), font=font)
	draw.text((gap, H - 28), "DRAFT — texture_drafts/machines · not deployed", fill=(130, 140, 150), font=_font(16))
	sheet.save(OUT / "_preview.png")
	print("wrote _preview.png")


def preview_cable(cable: Image.Image):
	scale = 16
	big = cable.resize((16 * scale, 16 * scale), Image.NEAREST)
	tile2 = Image.new("RGBA", (32, 32), (0, 0, 0, 255))
	for ox, oy in ((0, 0), (16, 0), (0, 16), (16, 16)):
		tile2.paste(cable, (ox, oy))
	tile2b = tile2.resize((32 * 8, 32 * 8), Image.NEAREST)
	W, H = 920, 520
	sheet = Image.new("RGBA", (W, H), (18, 20, 26, 255))
	draw = ImageDraw.Draw(sheet)
	sheet.alpha_composite(big, (24, 24))
	sheet.alpha_composite(tile2b, (24 + 16 * scale + 32, 24))

	def box(x0, y0, x1, y1, color):
		draw.rectangle(
			[24 + x0 * scale, 24 + y0 * scale, 24 + x1 * scale - 1, 24 + y1 * scale - 1],
			outline=color, width=2,
		)

	box(6, 6, 10, 10, (255, 220, 120, 255))
	box(0, 6, 6, 10, (120, 190, 255, 255))
	box(10, 6, 16, 10, (120, 190, 255, 255))
	box(6, 0, 10, 6, (120, 255, 180, 255))
	box(6, 10, 10, 16, (120, 255, 180, 255))
	draw.text((24, 24 + 16 * scale + 12), "energy_cable · yellow=core · blue=side · green=end", fill=(200, 210, 220), font=_font(14))
	draw.text((24, H - 36), "DRAFT — not deployed", fill=(140, 150, 160), font=_font(18))
	sheet.save(OUT / "_preview_cable.png")
	print("wrote _preview_cable.png")


def main():
	imgs = {
		"coal_generator": coal_generator(),
		"energy_cable": energy_cable(),
		"solar_panel_top": solar_panel_top(),
		"solar_panel_side": solar_panel_side(),
		"charger_top": charger_top(),
		"charger_side": charger_side(),
		"oxygen_distributor_top": oxygen_distributor_top(),
		"oxygen_distributor_side": oxygen_distributor_side(),
		"oxygen_dome_glass": oxygen_dome_glass(),
		"oxygen_dome_frame": oxygen_dome_frame(),
		"oil_refinery": oil_refinery(),
	}
	preview_family(imgs)
	preview_cable(imgs["energy_cable"])
	print("wrote", len(imgs), "draft textures")


if __name__ == "__main__":
	main()

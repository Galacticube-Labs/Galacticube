#!/usr/bin/env python3
"""Distinct 16x16 textures: rocket parts + ship constructor block."""
from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/galacticube/textures"
ITEM = ROOT / "item"
BLOCK = ROOT / "block"


def C(r, g, b, a=255):
	return (r, g, b, a)


Z = (0, 0, 0, 0)


def save(path: Path, rows: list[list[tuple[int, int, int, int]]]) -> None:
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()
	for y, row in enumerate(rows):
		for x, c in enumerate(row):
			px[x, y] = c
	path.parent.mkdir(parents=True, exist_ok=True)
	img.save(path)
	print("wrote", path.relative_to(ROOT.parent.parent.parent.parent))


def blank():
	return [[Z] * 16 for _ in range(16)]


def put(rows, pts, col):
	for x, y in pts:
		if 0 <= x < 16 and 0 <= y < 16:
			rows[y][x] = col


def fill_rect(rows, x0, y0, x1, y1, col):
	for y in range(y0, y1 + 1):
		for x in range(x0, x1 + 1):
			rows[y][x] = col


def rocket_nose_cone() -> None:
	"""Pointed aerodynamic cone — light panel metal."""
	rows = blank()
	K = C(28, 32, 40)
	D = C(70, 82, 98)
	M = C(130, 145, 165)
	L = C(200, 215, 235)
	W = C(240, 248, 255)
	ACC = C(70, 170, 255)
	# tip
	put(rows, [(7, 1), (8, 1)], W)
	put(rows, [(6, 2), (7, 2), (8, 2), (9, 2)], L)
	put(rows, [(5, 3), (6, 3), (7, 3), (8, 3), (9, 3), (10, 3)], M)
	put(rows, [(5, 4), (6, 4), (7, 4), (8, 4), (9, 4), (10, 4)], M)
	# body taper
	for y in range(5, 13):
		x0 = 4 if y < 10 else 3
		x1 = 11 if y < 10 else 12
		for x in range(x0, x1 + 1):
			rows[y][x] = M if x0 < x < x1 else D
		rows[y][x0] = K
		rows[y][x1] = K
		rows[y][7] = L
		rows[y][8] = L
	# window / sensor band
	for x in range(6, 10):
		rows[7][x] = ACC
		rows[8][x] = C(30, 90, 160)
	rows[7][7] = W
	# base rim
	for x in range(3, 13):
		rows[13][x] = D
		rows[14][x] = K
	save(ITEM / "rocket_nose_cone.png", rows)


def rocket_fin() -> None:
	"""Stabilizer fin — triangular, dark + red trim."""
	rows = blank()
	K = C(20, 22, 28)
	D = C(55, 60, 72)
	M = C(100, 110, 128)
	L = C(160, 170, 190)
	R = C(200, 50, 45)
	R2 = C(255, 90, 70)
	# leading edge (left) → trailing (right)
	shape = {
		2: [(11, L), (12, M)],
		3: [(10, L), (11, M), (12, D)],
		4: [(9, L), (10, M), (11, M), (12, D), (13, K)],
		5: [(8, L), (9, M), (10, M), (11, D), (12, D), (13, K)],
		6: [(7, L), (8, M), (9, M), (10, D), (11, D), (12, K), (13, K)],
		7: [(6, L), (7, M), (8, M), (9, D), (10, D), (11, K), (12, K)],
		8: [(5, L), (6, M), (7, M), (8, D), (9, D), (10, K), (11, K)],
		9: [(4, L), (5, M), (6, M), (7, D), (8, D), (9, K), (10, K)],
		10: [(3, M), (4, M), (5, D), (6, D), (7, K), (8, K)],
		11: [(3, D), (4, D), (5, K), (6, K), (7, K)],
		12: [(3, K), (4, K), (5, K)],
		13: [(3, K), (4, K)],
	}
	for y, cells in shape.items():
		for x, col in cells:
			rows[y][x] = col
	# red leading stripe
	for y, x in [(4, 9), (5, 8), (6, 7), (7, 6), (8, 5), (9, 4)]:
		rows[y][x] = R2 if y % 2 == 0 else R
	save(ITEM / "rocket_fin.png", rows)


def rocket_tank() -> None:
	"""Cylindrical fuel tank with banding."""
	rows = blank()
	K = C(25, 28, 34)
	D = C(60, 70, 85)
	M = C(110, 125, 145)
	L = C(180, 195, 215)
	W = C(230, 240, 250)
	BAND = C(45, 140, 210)
	BAND2 = C(90, 200, 255)
	ORANGE = C(220, 120, 40)
	# top cap
	fill_rect(rows, 5, 1, 10, 2, L)
	rows[1][5] = D
	rows[1][10] = D
	# cylinder
	for y in range(3, 14):
		for x in range(4, 12):
			rows[y][x] = M
		rows[y][4] = K
		rows[y][11] = K
		rows[y][5] = L
		rows[y][10] = D
	# highlight
	for y in range(3, 14):
		rows[y][6] = W if y % 3 != 0 else L
	# fuel bands
	for y in (5, 9, 12):
		for x in range(5, 11):
			rows[y][x] = BAND2 if x in (6, 7) else BAND
	# hazard stripe mid
	for x in range(5, 11):
		rows[7][x] = ORANGE if (x + 7) % 2 == 0 else K
	# bottom
	for x in range(5, 11):
		rows[14][x] = K
	save(ITEM / "rocket_tank.png", rows)


def rocket_engine() -> None:
	"""Bell nozzle + chamber, hint of exhaust."""
	rows = blank()
	K = C(18, 18, 22)
	D = C(48, 50, 58)
	M = C(95, 100, 115)
	L = C(150, 155, 170)
	RIM = C(200, 120, 40)
	FLAME = C(255, 180, 50)
	FLAME2 = C(255, 90, 30)
	CORE = C(255, 240, 180)
	# mount plate
	fill_rect(rows, 5, 1, 10, 3, M)
	for x in range(5, 11):
		rows[1][x] = L
		rows[3][x] = D
	# chamber
	fill_rect(rows, 6, 4, 9, 7, D)
	rows[4][6] = L
	rows[4][9] = K
	rows[5][7] = RIM
	rows[5][8] = RIM
	# nozzle flare
	for y, x0, x1 in [(8, 5, 10), (9, 4, 11), (10, 3, 12), (11, 2, 13), (12, 2, 13)]:
		for x in range(x0, x1 + 1):
			rows[y][x] = M if x0 < x < x1 else D
		rows[y][x0] = K
		rows[y][x1] = K
	# inner nozzle
	for y in range(9, 13):
		rows[y][7] = D
		rows[y][8] = D
	# exhaust
	put(rows, [(6, 13), (7, 13), (8, 13), (9, 13)], FLAME)
	put(rows, [(7, 14), (8, 14)], CORE)
	put(rows, [(5, 14), (6, 14), (9, 14), (10, 14)], FLAME2)
	put(rows, [(7, 15), (8, 15)], FLAME2)
	save(ITEM / "rocket_engine.png", rows)


def ship_constructor_block() -> None:
	"""Industrial workbench: dark hull, cyan CAD screen, rivets."""
	rows = blank()
	rnd_base = C(42, 48, 58)
	panel = C(58, 66, 80)
	dark = C(28, 32, 40)
	edge = C(18, 20, 26)
	neon = C(60, 180, 255)
	neon2 = C(140, 230, 255)
	screen = C(12, 28, 48)
	gold = C(210, 160, 50)
	for y in range(16):
		for x in range(16):
			n = ((x * 3 + y * 7) % 5) - 2
			r = max(0, min(255, rnd_base[0] + n * 3))
			g = max(0, min(255, rnd_base[1] + n * 3))
			b = max(0, min(255, rnd_base[2] + n * 3))
			rows[y][x] = C(r, g, b)
	# frame
	for i in range(16):
		rows[0][i] = edge
		rows[15][i] = edge
		rows[i][0] = edge
		rows[i][15] = edge
	# panels
	fill_rect(rows, 2, 2, 7, 7, panel)
	fill_rect(rows, 9, 2, 13, 6, screen)
	# screen pixels (schematic)
	for x, y in [(10, 3), (11, 3), (12, 3), (11, 4), (11, 5), (10, 5), (12, 5)]:
		rows[y][x] = neon2 if y == 3 else neon
	# work slots hint
	fill_rect(rows, 2, 9, 6, 13, dark)
	fill_rect(rows, 8, 9, 13, 13, dark)
	rows[10][4] = gold
	rows[11][4] = gold
	rows[10][10] = neon
	rows[11][11] = neon2
	# rivets
	for x, y in [(1, 1), (14, 1), (1, 14), (14, 14), (7, 1), (1, 8)]:
		rows[y][x] = C(160, 170, 185)
	save(BLOCK / "ship_constructor.png", rows)


def main() -> None:
	rocket_nose_cone()
	rocket_fin()
	rocket_tank()
	rocket_engine()
	ship_constructor_block()


if __name__ == "__main__":
	main()

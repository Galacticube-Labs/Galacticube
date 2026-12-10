"""Regenerate battery, oxygen tank, and crystal item icons (16x16)."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/galacticube/textures/item"


def save(name: str, pixels: list[list[tuple[int, int, int, int]]]) -> None:
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()
	for y, row in enumerate(pixels):
		for x, c in enumerate(row):
			px[x, y] = c
	path = OUT / name
	img.save(path)
	print("wrote", path.name)


def C(r, g, b, a=255):
	return (r, g, b, a)


Z = (0, 0, 0, 0)


def battery() -> None:
	# Vertical prismatic cell + gold terminal + green charge window
	K = C(28, 30, 34)
	M = C(70, 78, 90)
	L = C(140, 150, 165)
	H = C(210, 220, 230)
	G = C(40, 180, 70)
	G2 = C(90, 230, 110)
	GOLD = C(220, 170, 40)
	GOLD2 = C(255, 220, 90)
	rows = [[Z] * 16 for _ in range(16)]
	# terminal
	for x in range(6, 10):
		rows[1][x] = GOLD
		rows[2][x] = GOLD2
	# body
	for y in range(3, 15):
		for x in range(4, 12):
			rows[y][x] = M
		rows[y][4] = K
		rows[y][11] = K
		rows[y][5] = L
		rows[y][10] = L
	for x in range(5, 11):
		rows[3][x] = H
		rows[14][x] = K
	# charge bars
	for i, yy in enumerate((5, 7, 9, 11)):
		for x in range(6, 10):
			rows[yy][x] = G2 if i < 3 else G
			rows[yy + 1][x] = G
	save("battery.png", rows)


def oxygen_tank() -> None:
	# Round cylinder, cyan O2 band, valve on top — distinct from battery
	K = C(20, 24, 32)
	W = C(210, 220, 230)
	W2 = C(255, 255, 255)
	S = C(150, 160, 175)
	CYAN = C(40, 160, 230)
	CYAN2 = C(120, 220, 255)
	VALVE = C(90, 100, 110)
	rows = [[Z] * 16 for _ in range(16)]
	# valve / nozzle
	rows[1][7] = VALVE
	rows[1][8] = VALVE
	rows[2][6] = VALVE
	rows[2][7] = W2
	rows[2][8] = W2
	rows[2][9] = CYAN
	rows[2][10] = CYAN2  # side nozzle
	# cylinder body
	for y in range(3, 15):
		for x in range(5, 11):
			rows[y][x] = W
		rows[y][5] = S
		rows[y][10] = S
		rows[y][4] = K
		rows[y][11] = K
	for x in range(5, 11):
		rows[3][x] = W2
		rows[14][x] = K
	# cyan O2 stripe
	for y in range(7, 11):
		for x in range(5, 11):
			rows[y][x] = CYAN if x in (5, 10) else CYAN2
	rows[8][7] = W2
	rows[8][8] = W2
	save("oxygen_tank.png", rows)


def solar_crystal() -> None:
	# Tall golden spear crystal (pointy, warm) — sun / mercury vibe
	rows = [[Z] * 16 for _ in range(16)]
	A = C(255, 230, 90)
	B = C(255, 180, 40)
	C_ = C(200, 110, 20)
	D = C(120, 60, 10)
	# diamond spear silhouette
	shape = {
		1: [(7, A), (8, A)],
		2: [(6, A), (7, A), (8, B), (9, B)],
		3: [(5, B), (6, A), (7, A), (8, B), (9, C_), (10, C_)],
		4: [(5, B), (6, A), (7, A), (8, B), (9, C_), (10, C_)],
		5: [(4, C_), (5, B), (6, A), (7, A), (8, B), (9, C_), (10, D), (11, D)],
		6: [(4, C_), (5, B), (6, A), (7, A), (8, B), (9, C_), (10, D), (11, D)],
		7: [(5, B), (6, A), (7, A), (8, B), (9, C_), (10, C_)],
		8: [(5, B), (6, A), (7, B), (8, C_), (9, C_), (10, D)],
		9: [(6, B), (7, C_), (8, C_), (9, D)],
		10: [(6, C_), (7, C_), (8, D)],
		11: [(7, D), (8, D)],
		12: [(7, D)],
	}
	for y, cells in shape.items():
		for x, col in cells:
			rows[y][x] = col
	save("solar_crystal.png", rows)


def enceladus_ice_crystal() -> None:
	# Wide faceted ice hex — cold blue/white, different silhouette
	rows = [[Z] * 16 for _ in range(16)]
	W = C(240, 250, 255)
	A = C(160, 230, 255)
	B = C(80, 180, 240)
	C_ = C(30, 110, 180)
	D = C(15, 60, 110)
	shape = {
		2: [(6, A), (7, W), (8, W), (9, A)],
		3: [(5, B), (6, A), (7, W), (8, W), (9, A), (10, B)],
		4: [(4, C_), (5, B), (6, A), (7, W), (8, A), (9, B), (10, C_), (11, C_)],
		5: [(3, D), (4, C_), (5, B), (6, A), (7, W), (8, A), (9, B), (10, C_), (11, D), (12, D)],
		6: [(3, D), (4, C_), (5, B), (6, A), (7, A), (8, B), (9, C_), (10, C_), (11, D), (12, D)],
		7: [(4, C_), (5, B), (6, A), (7, B), (8, C_), (9, C_), (10, D), (11, D)],
		8: [(5, B), (6, C_), (7, C_), (8, D), (9, D), (10, D)],
		9: [(6, C_), (7, D), (8, D), (9, D)],
		10: [(7, D), (8, D)],
	}
	for y, cells in shape.items():
		for x, col in cells:
			rows[y][x] = col
	save("enceladus_ice_crystal.png", rows)


def organic_ice_shard() -> None:
	# Irregular mint/green shard — organic, asymmetric on purpose but readable
	rows = [[Z] * 16 for _ in range(16)]
	W = C(220, 255, 230)
	A = C(140, 230, 170)
	B = C(60, 180, 120)
	C_ = C(20, 110, 70)
	D = C(10, 60, 40)
	shape = {
		2: [(8, A), (9, W)],
		3: [(7, B), (8, A), (9, W), (10, A)],
		4: [(6, C_), (7, B), (8, A), (9, W), (10, A), (11, B)],
		5: [(5, D), (6, C_), (7, B), (8, A), (9, A), (10, B), (11, C_)],
		6: [(4, D), (5, C_), (6, B), (7, A), (8, A), (9, B), (10, C_), (11, D)],
		7: [(5, C_), (6, B), (7, A), (8, B), (9, C_), (10, D)],
		8: [(6, B), (7, C_), (8, C_), (9, D), (12, B)],  # side spur
		9: [(7, C_), (8, D), (11, C_), (12, B)],
		10: [(7, D), (8, D), (10, D), (11, C_)],
		11: [(8, D), (9, D)],
		12: [(8, D)],
	}
	for y, cells in shape.items():
		for x, col in cells:
			rows[y][x] = col
	save("organic_ice_shard.png", rows)


def main() -> None:
	OUT.mkdir(parents=True, exist_ok=True)
	battery()
	oxygen_tank()
	solar_crystal()
	enceladus_ice_crystal()
	organic_ice_shard()


if __name__ == "__main__":
	main()

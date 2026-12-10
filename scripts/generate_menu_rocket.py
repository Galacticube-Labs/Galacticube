"""Generate updated main-menu flying rocket sprite (Ad Astra / Galacticube style)."""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "src/main/resources/assets/galacticube/textures/gui/rocket_menu.png"
OUT_HI = ROOT / "src/main/resources/assets/galacticube/textures/gui/rocket_menu_hi.png"

W, H = 128, 64


def main() -> None:
	img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
	px = img.load()

	def put(x: int, y: int, c: tuple[int, int, int, int]) -> None:
		if 0 <= x < W and 0 <= y < H:
			px[x, y] = c

	def fill_rect(x0: int, y0: int, x1: int, y1: int, c: tuple[int, int, int, int]) -> None:
		for y in range(y0, y1):
			for x in range(x0, x1):
				put(x, y, c)

	WHITE = (232, 236, 242, 255)
	WHITE_H = (248, 250, 255, 255)
	WHITE_S = (180, 186, 198, 255)
	METAL = (120, 128, 140, 255)
	METAL_D = (70, 76, 88, 255)
	METAL_L = (160, 168, 180, 255)
	ORANGE = (255, 140, 48, 255)
	ORANGE_D = (210, 90, 28, 255)
	ORANGE_L = (255, 190, 100, 255)
	CYAN = (90, 200, 240, 255)
	CYAN_L = (180, 240, 255, 255)
	CYAN_D = (30, 120, 180, 255)
	NOZZLE = (40, 44, 52, 255)
	NOZZLE_L = (90, 96, 110, 255)
	RIVET = (100, 108, 120, 255)
	OUTLINE = (28, 32, 40, 255)

	cy = 32

	# Engine nozzle (left)
	fill_rect(8, cy - 8, 18, cy + 8, NOZZLE)
	fill_rect(6, cy - 6, 10, cy + 6, NOZZLE_L)
	fill_rect(4, cy - 4, 8, cy + 4, NOZZLE)
	for y in range(cy - 9, cy + 9):
		put(18, y, METAL_D)
		put(17, y, METAL)

	# Fuselage
	fill_rect(18, cy - 10, 98, cy + 10, WHITE)
	fill_rect(20, cy - 10, 96, cy - 6, WHITE_H)
	fill_rect(20, cy + 6, 96, cy + 10, WHITE_S)
	fill_rect(22, cy - 1, 94, cy + 2, (210, 216, 226, 255))

	for x in (36, 54, 72):
		for y in range(cy - 9, cy + 9):
			put(x, y, (200, 206, 216, 255))

	for x in range(24, 92, 6):
		put(x, cy - 8, RIVET)
		put(x, cy + 7, RIVET)

	# Orange accent band
	fill_rect(86, cy - 10, 92, cy + 10, ORANGE)
	fill_rect(87, cy - 9, 91, cy + 9, ORANGE_L)
	fill_rect(86, cy + 6, 92, cy + 10, ORANGE_D)

	# Cockpit window
	fill_rect(74, cy - 6, 84, cy + 4, CYAN_D)
	fill_rect(75, cy - 5, 83, cy + 3, CYAN)
	fill_rect(76, cy - 4, 80, cy - 1, CYAN_L)
	put(82, cy + 1, CYAN_D)

	# Nose cone
	for x in range(98, 122):
		t = (x - 98) / 24.0
		half = int(10 * (1.0 - t * 0.92))
		for y in range(cy - half, cy + half + 1):
			shade = 1.0 - abs(y - cy) / max(half, 1) * 0.35
			if y < cy - half + 2:
				c = ORANGE_L
			elif y > cy + half - 2:
				c = ORANGE_D
			else:
				c = (
					int(ORANGE[0] * shade),
					int(ORANGE[1] * shade),
					int(ORANGE[2] * shade),
					255,
				)
			put(x, y, c)
	fill_rect(120, cy - 2, 124, cy + 3, ORANGE_L)
	put(124, cy, ORANGE)
	put(125, cy, ORANGE_D)

	# Upper fin
	for i, x in enumerate(range(22, 40)):
		top = cy - 10 - (i // 2) - 2
		for y in range(top, cy - 9):
			put(x, y, METAL if y > top else OUTLINE)
			if y == top + 1:
				put(x, y, METAL_L)

	# Lower fin
	for i, x in enumerate(range(22, 40)):
		bot = cy + 10 + (i // 2) + 2
		for y in range(cy + 10, bot + 1):
			put(x, y, METAL if y < bot else OUTLINE)
			if y == bot - 1:
				put(x, y, METAL_D)

	for x in range(34, 40):
		put(x, cy - 18 + (39 - x), ORANGE)
		put(x, cy + 17 - (39 - x), ORANGE_D)

	for x in range(18, 98):
		put(x, cy - 11, OUTLINE)
		put(x, cy + 10, OUTLINE)

	for y in range(cy - 3, cy + 4):
		put(5, y, (255, 180, 60, 90))
		put(3, y, (255, 120, 30, 50))

	OUT_HI.parent.mkdir(parents=True, exist_ok=True)
	img.save(OUT_HI)
	out64 = img.resize((64, 32), Image.NEAREST)
	out64.save(OUT)
	print(f"Wrote {OUT} ({out64.size}) and {OUT_HI} ({img.size})")


if __name__ == "__main__":
	main()

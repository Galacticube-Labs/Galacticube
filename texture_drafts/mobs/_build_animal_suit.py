"""Animal space suit — item + overlay. Same craft bar as space_helmet / oxygen tank."""
from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ITEM = ROOT / "src/main/resources/assets/galacticube/textures/item"
ENT = ROOT / "src/main/resources/assets/galacticube/textures/entity"
DRAFT = Path(__file__).resolve().parent

# Lifted from space_helmet.png (house item look)
PAL = {
	".": None,
	# outline / deep shadow
	"K": (0x30, 0x24, 0x34, 255),
	"D": (0x46, 0x44, 0x52, 255),
	"S": (0x6E, 0x60, 0x76, 255),
	"M": (0x78, 0x76, 0x84, 255),
	"G": (0x48, 0x4E, 0x5C, 255),
	# white EVA plates
	"w": (0xFF, 0xFF, 0xFF, 255),
	"a": (0xEC, 0xEC, 0xF5, 255),
	"b": (0xD2, 0xDC, 0xEB, 255),
	"c": (0xD2, 0xD0, 0xDE, 255),
	# glass / cyan tech (from helmet teal)
	"C": (0x48, 0xBE, 0xC8, 255),
	"T": (0x30, 0x8C, 0x9B, 255),
	"H": (0xA8, 0xE8, 0xF0, 200),  # glass highlight
	"V": (0x70, 0xC8, 0xD8, 180),  # glass mid
	"v": (0x40, 0x88, 0xA0, 160),  # glass deep
	# hazard + LED
	"O": (0xF0, 0xA0, 0x38, 255),
	"o": (0xC0, 0x70, 0x20, 255),
	"L": (0x60, 0xF0, 0x90, 255),
	# snout peek
	"P": (0xE8, 0xB0, 0x98, 255),
	"p": (0xC0, 0x80, 0x70, 255),
	"e": (0x28, 0x26, 0x30, 255),
}


def paint(rows: list[str]) -> Image.Image:
	h = len(rows)
	w = len(rows[0])
	img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
	px = img.load()
	for y, row in enumerate(rows):
		assert len(row) == w, f"row {y} len {len(row)} != {w}"
		for x, ch in enumerate(row):
			c = PAL.get(ch)
			if c:
				px[x, y] = c
	return img


def build_item() -> Image.Image:
	"""16×16 side ¾ quadruped EVA — readable like space_helmet."""
	#          0123456789ABCDEF
	rows = [
		".....CL.........",  # antenna
		"....KaaSK.......",
		"...KawwwSK......",
		"..KawHHHwSK.....",  # glass shine
		".KawHPPHHwSK....",  # snout glass
		"KawVPepVVaSKL...",  # eye + pack LED
		"KawVVVVVwaSCCK..",  # dual O2
		".KawaaaawObTCTK.",  # hazard stripe
		"..KbbaaaaabTTTK.",
		"..KbbbbbbbGGGTK.",
		"...KcbbbbbKT.TK.",
		"...KabK.KabKK...",  # front + mid legs
		"...KabK.KabK....",
		"...KeeK.KeeK....",  # boots
		"....KK...KK.....",
		"................",
	]
	return paint(rows)


def build_overlay() -> Image.Image:
	"""64×64 atlas — plate faces with bevel like item art."""
	img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
	px = img.load()

	def put(x, y, c):
		if 0 <= x < 64 and 0 <= y < 64 and c:
			px[x, y] = c

	def rect(x0, y0, w, h, c):
		for y in range(y0, y0 + h):
			for x in range(x0, x0 + w):
				put(x, y, c)

	def plate(x0, y0, w, h):
		# dark outline
		rect(x0, y0, w, h, PAL["K"])
		rect(x0 + 1, y0 + 1, w - 2, h - 2, PAL["a"])
		# TL light / BR shadow
		for y in range(y0 + 1, y0 + h - 1):
			for x in range(x0 + 1, x0 + w - 1):
				bias = (x0 + w // 2 - x) + (y0 + h // 2 - y)
				if bias > 3:
					put(x, y, PAL["w"])
				elif bias < -3:
					put(x, y, PAL["b"])
		# seam
		mid = y0 + h // 2
		for x in range(x0 + 2, x0 + w - 2):
			put(x, mid, PAL["S"])
		# cyan port
		rect(x0 + w // 2 - 2, mid - 1, 4, 2, PAL["C"])

	def glass(x0, y0, w, h):
		rect(x0, y0, w, h, PAL["K"])
		rect(x0 + 1, y0 + 1, w - 2, h - 2, PAL["V"])
		rect(x0 + 2, y0 + 2, w // 3, h // 4, PAL["H"])
		# neck cyan
		rect(x0 + w // 4, y0 + h - 3, w // 2, 2, PAL["C"])

	def tank(x0, y0, w, h):
		rect(x0, y0, w, h, PAL["K"])
		rect(x0 + 1, y0 + 1, w - 2, h - 2, PAL["T"])
		rect(x0 + 2, y0 + 2, w - 4, h - 4, PAL["C"])
		for x in range(x0 + 1, x0 + w - 1):
			put(x, y0 + h // 3, PAL["K"])
			put(x, y0 + 2 * h // 3, PAL["K"])
		rect(x0 + w // 2 - 1, y0 + 1, 2, 2, PAL["w"])
		rect(x0 + w // 2 - 1, y0 + h - 4, 2, 2, PAL["L"])

	def strap(x0, y0, w, h):
		rect(x0, y0, w, h, PAL["K"])
		rect(x0 + 1, y0 + 1, w - 2, h - 2, PAL["a"])
		for x in range(x0 + 2, x0 + w - 2):
			put(x, y0 + h // 2, PAL["C"])

	glass(0, 0, 16, 16)
	plate(16, 0, 16, 16)
	tank(32, 0, 16, 16)
	strap(0, 16, 16, 8)
	strap(16, 16, 16, 8)
	plate(32, 16, 16, 16)
	# hazard accent strip for body
	rect(18, 2, 4, 2, PAL["O"])
	rect(18, 3, 4, 1, PAL["o"])
	return img


def main():
	ITEM.mkdir(parents=True, exist_ok=True)
	ENT.mkdir(parents=True, exist_ok=True)
	item = build_item()
	over = build_overlay()
	item.save(ITEM / "animal_space_suit.png")
	over.save(ENT / "animal_space_suit_overlay.png")
	item.resize((256, 256), Image.NEAREST).save(DRAFT / "animal_space_suit_item_preview.png")
	over.resize((256, 256), Image.NEAREST).save(DRAFT / "animal_space_suit_overlay_preview.png")
	print("ok", item.size, over.size)


if __name__ == "__main__":
	main()

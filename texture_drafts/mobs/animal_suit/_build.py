"""Animal space suit — hand-grid drafts (planet-block craft bar).

Same rules as texture_drafts/moon|mars:
- 16×16 hand char maps + hue-shifted palette
- cool shadows / warm lights (never flat one-tone)
- NO procedural rect fills, noise, blur, or Ad Astra clones

Draft-only until user approves → then copy into assets.
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parent

# EVA white: shadows cool slate-violet, lights warm silver-cream (house hue-shift)
EVA = {
	".": None,
	"0": (42, 36, 52),      # outline / deep pocket
	"1": (72, 68, 88),      # cool shadow plate
	"2": (108, 106, 124),   # mid-cool
	"3": (148, 148, 162),   # mid
	"4": (186, 188, 198),   # light plate
	"5": (218, 220, 228),   # bright plate
	"6": (244, 246, 250),   # top-left highlight
	# glass (cool cyan, not flat fill)
	"g": (36, 88, 108),
	"h": (56, 132, 152),
	"i": (96, 186, 204),
	"j": (160, 224, 236),
	"k": (210, 244, 250),
	# snout peek
	"p": (196, 140, 118),
	"q": (158, 100, 84),
	"e": (32, 28, 40),
	# hazard
	"o": (220, 140, 48),
	"r": (168, 88, 28),
	# status
	"l": (72, 220, 120),
	# tank metal (cool steel-cyan)
	"t": (28, 72, 92),
	"u": (40, 112, 140),
	"v": (64, 168, 196),
	"w": (120, 210, 228),
}


def raster(rows: list[str], pal: dict) -> Image.Image:
	h = len(rows)
	w = max(len(r) for r in rows)
	img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
	px = img.load()
	for y, row in enumerate(rows):
		for x, ch in enumerate(row):
			c = pal.get(ch)
			if c is None:
				continue
			if isinstance(c, tuple) and len(c) == 3:
				c = (*c, 255)
			px[x, y] = c
	return img


# --- ITEM ICON 16×16 (side ¾ quadruped EVA) — every texel authored ---
ITEM = [
	"......l.........",
	".....060........",
	"....06560.......",
	"...065kk560.....",
	"..065jppj560....",
	".065iqeqi4560...",
	".05ihhhh456vw0..",
	"..055554o4tvw0..",
	"..14555554tuv0..",
	"..134444433tu0..",
	"...1333332t.u0..",
	"...140.14000....",
	"...140.140......",
	"...100.100......",
	"....00..00......",
	"................",
]

# --- OVERLAY ATLAS faces (16×16 each), planet-block style interlocking plates ---

# Glass dome face — soft cyan strata + rim light
GLASS = [
	"0000000000000000",
	"0gggghhhhhhgggg0",
	"0ghhiiijjjiihhg0",
	"0ghijkkkkkkjihg0",
	"0giikkkkkkkkiih0",
	"0hijjkkkkkkjjih0",
	"0hijjkkkkkkjjih0",
	"0giikkkkkkkkiih0",
	"0ghijkkkkkkjihg0",
	"0ghhiiijjjiihhg0",
	"0gghhiiiiiihhgg0",
	"0gggghhhhhhgggg0",
	"001122vvvv221100",
	"0011vvvvvvvv1100",
	"0000vvvvvvvv0000",
	"0000000000000000",
]

# White EVA plate — interlocking panels, TL light / BR cool shadow
PLATE = [
	"0011223344556600",
	"0123455566543210",
	"1234556666544321",
	"234556o665544332",
	"3455666555544332",
	"3455555555544332",
	"234444vvvv444332",
	"23444vvvvvv44332",
	"3455555555544332",
	"3455666555544332",
	"2345566655443321",
	"1234555555433210",
	"0123444444322100",
	"0012333333211000",
	"0001222222110000",
	"0000011111000000",
]

# Oxygen tank — cylindrical bands, cool cyan steel
TANK = [
	"0000000000000000",
	"00ttuuuuuuuutt00",
	"0tuuvwwwwwwvuut0",
	"0tuvww6666wwvut0",
	"0tuvwwwwwwwwvut0",
	"0ttttttttttttt0",
	"0tuvwwwwwwwwvut0",
	"0tuvwwwwwwwwvut0",
	"0tuvwwwwwwwwvut0",
	"0ttttttttttttt0",
	"0tuvwwwwwwwwvut0",
	"0tuvwwwwwwwwvut0",
	"0tuuvwwllwwvuut0",
	"00ttuuuuuuuutt00",
	"0000tttttttt0000",
	"0000000000000000",
]

# Collar / strap — thin plate with cyan seal
STRAP = [
	"0000000000000000",
	"0123455555432100",
	"1234566666543210",
	"23455vvvvv554321",
	"23455vvvvv554321",
	"1234566666543210",
	"0123455555432100",
	"0000000000000000",
]

# Side pauldron
PAULDRON = [
	"0000000000000000",
	"0011223344556000",
	"0123455566543210",
	"1234566666543210",
	"234556vv66543321",
	"34555vvvv5543321",
	"34555vvvv5543321",
	"2345566665543321",
	"1234555555433210",
	"0123444444322100",
	"0012333333211000",
	"0001222222110000",
	"0000122222100000",
	"0000011111000000",
	"0000000000000000",
	"0000000000000000",
]


def stamp(canvas: Image.Image, x0: int, y0: int, rows: list[str], pal: dict):
	tile = raster(rows, pal)
	canvas.paste(tile, (x0, y0), tile)


def build_overlay() -> Image.Image:
	atlas = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
	stamp(atlas, 0, 0, GLASS, EVA)
	stamp(atlas, 16, 0, PLATE, EVA)
	stamp(atlas, 32, 0, TANK, EVA)
	stamp(atlas, 0, 16, STRAP, EVA)
	stamp(atlas, 16, 16, STRAP, EVA)
	stamp(atlas, 32, 16, PAULDRON, EVA)
	return atlas


def main():
	OUT.mkdir(parents=True, exist_ok=True)
	item = raster(ITEM, EVA)
	overlay = build_overlay()
	item.save(OUT / "animal_space_suit.png")
	overlay.save(OUT / "animal_space_suit_overlay.png")
	item.resize((256, 256), Image.NEAREST).save(OUT / "_item_preview.png")
	overlay.resize((256, 256), Image.NEAREST).save(OUT / "_overlay_preview.png")
	# family strip: item + glass + plate + tank
	fam = Image.new("RGBA", (16 * 4 * 8, 16 * 8), (20, 18, 28, 255))
	for i, im in enumerate([item, raster(GLASS, EVA), raster(PLATE, EVA), raster(TANK, EVA)]):
		fam.paste(im.resize((16 * 8, 16 * 8), Image.NEAREST), (i * 16 * 8, 0))
	fam.save(OUT / "_family_preview.png")
	print("drafts →", OUT)
	print("REVIEW: _item_preview.png  _overlay_preview.png  _family_preview.png")
	print("Do NOT deploy to assets until approved.")


if __name__ == "__main__":
	main()

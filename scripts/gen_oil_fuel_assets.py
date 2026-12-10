#!/usr/bin/env python3
"""Oil/fuel bucket textures (from water_bucket) + clear refinery/fuel GUIs."""
from __future__ import annotations

from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
TMP = ROOT / "tmp_mc"
ITEM = ROOT / "src/main/resources/assets/galacticube/textures/item"
GUI = ROOT / "src/main/resources/assets/galacticube/textures/gui"


def clamp(v: int) -> int:
	return max(0, min(255, int(v)))


def recolor_bucket_liquid(src: Path, dst: Path, liquid_rgb: tuple[int, int, int]) -> None:
	"""Keep metal bucket, remap blue water pixels onto liquid_rgb by luminance."""
	im = Image.open(src).convert("RGBA")
	px = im.load()
	w, h = im.size
	out = Image.new("RGBA", (w, h), (0, 0, 0, 0))
	op = out.load()
	lr, lg, lb = liquid_rgb
	for y in range(h):
		for x in range(w):
			r, g, b, a = px[x, y]
			if a < 8:
				op[x, y] = (0, 0, 0, 0)
				continue
			# Water in vanilla bucket is blue-ish / cyan; metal is grey
			is_water = b > r + 15 and b > g + 5 and b > 70
			is_water_highlight = b > 160 and r < 180 and g < 210
			if is_water or is_water_highlight:
				# Preserve brightness variation from source
				lum = (0.25 * r + 0.35 * g + 0.40 * b) / 255.0
				# dark→bright around target liquid
				f = 0.55 + 0.75 * lum
				op[x, y] = (clamp(lr * f), clamp(lg * f), clamp(lb * f), 255)
			else:
				op[x, y] = (r, g, b, a)
	dst.parent.mkdir(parents=True, exist_ok=True)
	out.save(dst)
	print("wrote", dst.relative_to(ROOT))


def slot(draw: ImageDraw.ImageDraw, x: int, y: int) -> None:
	# Vanilla-ish 18x18 inventory slot (dark inset)
	draw.rectangle([x, y, x + 17, y + 17], fill=(8, 8, 8))
	draw.rectangle([x, y, x + 17, y + 17], outline=(55, 55, 55))
	draw.line([(x + 1, y + 1), (x + 16, y + 1)], fill=(139, 139, 139))
	draw.line([(x + 1, y + 1), (x + 1, y + 16)], fill=(139, 139, 139))
	draw.line([(x + 1, y + 16), (x + 16, y + 16)], fill=(55, 55, 55))
	draw.line([(x + 16, y + 1), (x + 16, y + 16)], fill=(55, 55, 55))


def draw_player_inv(draw: ImageDraw.ImageDraw, top: int = 84) -> None:
	for row in range(3):
		for col in range(9):
			slot(draw, 7 + col * 18, top + row * 18)
	for col in range(9):
		slot(draw, 7 + col * 18, top + 58)


def arrow_progress_bg(draw: ImageDraw.ImageDraw, x: int, y: int) -> None:
	# Empty arrow silhouette (24x17) like furnace
	pts = [
		(x, y + 5), (x + 14, y + 5), (x + 14, y), (x + 24, y + 8),
		(x + 14, y + 16), (x + 14, y + 11), (x, y + 11),
	]
	draw.polygon(pts, fill=(55, 55, 55))


def make_refinery_gui() -> None:
	"""176x166 — oil left, arrow, fuel+empty bucket right."""
	img = Image.new("RGBA", (176, 166), (0, 0, 0, 0))
	d = ImageDraw.Draw(img)
	# panel
	d.rectangle([0, 0, 175, 165], fill=(198, 198, 198))
	d.rectangle([0, 0, 175, 165], outline=(80, 80, 80))
	d.rectangle([3, 3, 172, 80], fill=(176, 176, 176))
	# labels strips (dark text areas under titles drawn in code)
	# Input slot (oil) — left center
	slot(d, 43, 34)
	# oil hint tint inside empty slot
	d.rectangle([45, 36, 58, 49], fill=(42, 28, 14))
	# Output fuel
	slot(d, 115, 20)
	d.rectangle([117, 22, 130, 35], fill=(180, 110, 30))
	# Empty bucket return
	slot(d, 115, 48)
	# arrow
	arrow_progress_bg(d, 76, 35)
	draw_player_inv(d, 84)
	# progress arrow atlas region at (176,0) for filled arrow — extend canvas width
	wide = Image.new("RGBA", (256, 166), (0, 0, 0, 0))
	wide.paste(img, (0, 0))
	wd = ImageDraw.Draw(wide)
	# filled amber arrow for progress overlay
	pts = [
		(176, 5), (190, 5), (190, 0), (200, 8),
		(190, 16), (190, 11), (176, 11),
	]
	wd.polygon(pts, fill=(210, 140, 40))
	out = GUI / "oil_refinery.png"
	out.parent.mkdir(parents=True, exist_ok=True)
	wide.save(out)
	print("wrote", out.relative_to(ROOT))


def make_fuel_gui() -> None:
	"""176x166 — single fuel slot + tank gauge on left."""
	img = Image.new("RGBA", (176, 166), (0, 0, 0, 0))
	d = ImageDraw.Draw(img)
	d.rectangle([0, 0, 175, 165], fill=(198, 198, 198))
	d.rectangle([0, 0, 175, 165], outline=(80, 80, 80))
	d.rectangle([3, 3, 172, 80], fill=(176, 176, 176))
	# tank outline
	d.rectangle([20, 18, 42, 66], fill=(40, 40, 40), outline=(20, 20, 20))
	d.rectangle([22, 20, 40, 64], fill=(25, 25, 25))
	# empty tank fill marker (amber bottom guide)
	d.rectangle([23, 50, 39, 63], fill=(60, 40, 15))
	# fuel insert slot
	slot(d, 79, 34)
	d.rectangle([81, 36, 94, 49], fill=(180, 110, 30))
	draw_player_inv(d, 84)
	# fuel bar overlay atlas at x=176
	wide = Image.new("RGBA", (256, 166), (0, 0, 0, 0))
	wide.paste(img, (0, 0))
	wd = ImageDraw.Draw(wide)
	# full tank liquid column (44 px tall) for clipping
	wd.rectangle([176, 0, 192, 44], fill=(210, 130, 30))
	out = GUI / "rocket_fuel.png"
	wide.save(out)
	print("wrote", out.relative_to(ROOT))


def main() -> None:
	wb = TMP / "water_bucket.png"
	if not wb.exists():
		raise SystemExit(f"missing {wb} — extract vanilla water_bucket first")
	recolor_bucket_liquid(wb, ITEM / "crude_oil_bucket.png", (28, 18, 10))
	recolor_bucket_liquid(wb, ITEM / "rocket_fuel.png", (210, 130, 28))
	make_refinery_gui()
	make_fuel_gui()
	print("oil/fuel assets done")


if __name__ == "__main__":
	main()

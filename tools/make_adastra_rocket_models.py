#!/usr/bin/env python3
"""Generate Ad Astra–inspired rocket block models + textures (original art)."""
from __future__ import annotations

import json
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/galacticube"
TEX = ASSETS / "textures/block"
MODELS = ASSETS / "models/block"
ITEMS = ASSETS / "models/item"


def shade(c, f):
	return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + (255,)


def make_panel(size, base, accent=None):
	im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
	px = im.load()
	for y in range(size):
		for x in range(size):
			# soft top-left light
			f = 1.08 - (x + y) / (size * 3.2)
			col = shade(base, f)
			# panel grid
			if x % 8 == 0 or y % 8 == 0:
				col = shade(base, 0.72)
			# rivets
			if (x % 8 == 2 and y % 8 == 2) or (x % 8 == 6 and y % 8 == 6):
				col = shade(base, 1.25)
			px[x, y] = col
	# edge bevel
	d = ImageDraw.Draw(im)
	d.rectangle([0, 0, size - 1, size - 1], outline=shade(base, 0.55))
	d.line([(1, 1), (size - 2, 1)], fill=shade(base, 1.2))
	d.line([(1, 1), (1, size - 2)], fill=shade(base, 1.15))
	if accent:
		# horizontal stripe
		for y in range(size // 2 - 1, size // 2 + 2):
			for x in range(2, size - 2):
				px[x, y] = shade(accent, 0.95 + (x % 3) * 0.02)
	return im


def make_engine(size=16):
	im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
	px = im.load()
	dark = (55, 58, 66)
	glow = (255, 140, 40)
	for y in range(size):
		for x in range(size):
			cx, cy = size / 2 - 0.5, size / 2 - 0.5
			dx, dy = x - cx, y - cy
			r = (dx * dx + dy * dy) ** 0.5
			if r < size * 0.22:
				t = 1 - r / (size * 0.22)
				px[x, y] = shade(glow, 0.7 + t * 0.5)
			elif r < size * 0.48:
				px[x, y] = shade(dark, 0.9 + (y / size) * 0.2)
			else:
				px[x, y] = shade(dark, 0.7)
	return im


def make_glass(size=16):
	im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
	d = ImageDraw.Draw(im)
	d.rectangle([1, 1, size - 2, size - 2], fill=(80, 200, 230, 160))
	d.rectangle([2, 2, size // 2, size // 2], fill=(180, 240, 255, 100))
	d.rectangle([1, 1, size - 2, size - 2], outline=(40, 120, 150, 220))
	return im


def make_fin(size, accent):
	im = Image.new("RGBA", (size, size), (0, 0, 0, 0))
	px = im.load()
	for y in range(size):
		for x in range(size):
			# triangular fin silhouette baked as opaque panel
			if x + y * 0.4 < size * 0.95 and x > 1:
				f = 1.1 - y / (size * 1.8)
				col = shade(accent, f)
				if x % 4 == 0:
					col = shade(accent, 0.75)
				px[x, y] = col
	return im


def face(tex, cull=None):
	f = {"texture": tex}
	if cull:
		f["cullface"] = cull
	return f


def box(from_, to, tex, cull_down=False):
	faces = {
		"north": face(tex),
		"south": face(tex),
		"east": face(tex),
		"west": face(tex),
		"up": face(tex, "up" if False else None),
		"down": face(tex, "down" if cull_down else None),
	}
	# clean None cullface
	for k, v in list(faces.items()):
		if "cullface" in v and v["cullface"] is None:
			del v["cullface"]
	return {"from": from_, "to": to, "faces": faces}


def rotated_box(from_, to, tex, angle, axis, origin):
	el = box(from_, to, tex)
	el["rotation"] = {"angle": angle, "axis": axis, "origin": origin}
	return el


def build_rocket_elements(accent_tex: str) -> list:
	"""Ad Astra–inspired silhouette in 0–16 block space (then BER scales 2× / 5.5×)."""
	H = "#hull"
	A = accent_tex
	E = "#engine"
	G = "#glass"
	N = "#nose"
	els = []

	# Engine bell / nozzle
	els.append(box([5.5, 0.0, 5.5], [10.5, 0.8, 10.5], E, cull_down=True))
	els.append(box([4.5, 0.8, 4.5], [11.5, 1.6, 11.5], E))
	els.append(box([5.0, 1.6, 5.0], [11.0, 2.4, 11.0], E))

	# Lower booster ring (accent)
	els.append(box([4.2, 2.4, 4.2], [11.8, 3.4, 11.8], A))

	# Main fuselage (hollow look via thick walls)
	# Floor
	els.append(box([4.5, 3.4, 4.5], [11.5, 3.8, 11.5], H))
	# Walls
	els.append(box([4.5, 3.8, 4.5], [11.5, 10.2, 5.0], H))  # N
	els.append(box([4.5, 3.8, 11.0], [11.5, 10.2, 11.5], H))  # S
	els.append(box([4.5, 3.8, 5.0], [5.0, 10.2, 11.0], H))  # W
	els.append(box([11.0, 3.8, 5.0], [11.5, 10.2, 11.0], H))  # E
	# Ceiling
	els.append(box([4.5, 10.2, 4.5], [11.5, 10.6, 11.5], H))

	# Accent mid band
	els.append(box([4.3, 6.2, 4.3], [11.7, 7.0, 11.7], A))

	# Cockpit window (north)
	els.append(box([6.2, 7.4, 4.35], [9.8, 9.4, 4.55], G))

	# Side tanks (Ad Astra style pods)
	els.append(box([2.8, 4.5, 6.2], [4.5, 8.0, 9.8], A))
	els.append(box([11.5, 4.5, 6.2], [13.2, 8.0, 9.8], A))

	# Upper collar
	els.append(box([5.0, 10.6, 5.0], [11.0, 11.2, 11.0], H))

	# Nose cone steps + tip
	els.append(box([5.5, 11.2, 5.5], [10.5, 12.4, 10.5], N))
	els.append(box([6.2, 12.4, 6.2], [9.8, 13.6, 9.8], N))
	els.append(box([6.8, 13.6, 6.8], [9.2, 14.6, 9.2], N))
	els.append(box([7.3, 14.6, 7.3], [8.7, 15.4, 8.7], N))
	els.append(box([7.6, 15.4, 7.6], [8.4, 16.0, 8.4], A))

	# Corner fins (45°) — posts + blades
	# NE
	els.append(rotated_box([10.5, 2.0, 10.5], [12.5, 7.5, 12.5], A, 0, "y", [8, 0, 8]))
	els.append(rotated_box([11.2, 2.2, 11.2], [15.5, 6.8, 12.0], A, 45, "y", [12, 4, 12]))
	# NW
	els.append(rotated_box([3.5, 2.0, 10.5], [5.5, 7.5, 12.5], A, 0, "y", [8, 0, 8]))
	els.append(rotated_box([0.5, 2.2, 11.2], [4.8, 6.8, 12.0], A, -45, "y", [4, 4, 12]))
	# SE
	els.append(rotated_box([10.5, 2.0, 3.5], [12.5, 7.5, 5.5], A, 0, "y", [8, 0, 8]))
	els.append(rotated_box([11.2, 2.2, 4.0], [15.5, 6.8, 4.8], A, -45, "y", [12, 4, 4]))
	# SW
	els.append(rotated_box([3.5, 2.0, 3.5], [5.5, 7.5, 5.5], A, 0, "y", [8, 0, 8]))
	els.append(rotated_box([0.5, 2.2, 4.0], [4.8, 6.8, 4.8], A, 45, "y", [4, 4, 4]))

	return els


def write_model(path: Path, accent_key: str, accent_path: str):
	model = {
		"ambientocclusion": False,
		"textures": {
			"hull": "galacticube:block/rocket_hull",
			"nose": "galacticube:block/rocket_nose",
			"engine": "galacticube:block/rocket_engine_block",
			"glass": "galacticube:block/rocket_window",
			"particle": "galacticube:block/rocket_hull",
			accent_key.lstrip("#"): accent_path,
		},
		"elements": build_rocket_elements(accent_key if accent_key.startswith("#") else f"#{accent_key}"),
	}
	# Fix accent texture key — we use #accent in elements
	model["textures"]["accent"] = accent_path
	# Rebuild elements with #accent
	model["elements"] = build_rocket_elements("#accent")
	path.write_text(json.dumps(model, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
	print("model", path.name)


def make_item_icon(path: Path, accent):
	"""16×16 side-view rocket icon."""
	im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	d = ImageDraw.Draw(im)
	hull = (210, 215, 225, 255)
	# tip
	d.polygon([(8, 0), (10, 3), (6, 3)], fill=accent)
	# nose
	d.rectangle([6, 3, 9, 5], fill=shade(hull, 0.9)[:3] + (255,))
	# body
	d.rectangle([5, 5, 10, 12], fill=hull)
	d.rectangle([5, 8, 10, 9], fill=accent)
	# window
	d.rectangle([6, 6, 9, 7], fill=(100, 210, 240, 220))
	# fins
	d.polygon([(5, 10), (2, 14), (5, 13)], fill=accent)
	d.polygon([(10, 10), (13, 14), (10, 13)], fill=accent)
	# engine
	d.rectangle([6, 12, 9, 14], fill=(50, 52, 60, 255))
	d.rectangle([7, 14, 8, 15], fill=(255, 150, 40, 255))
	im.save(path)
	print("icon", path.name)


def main():
	TEX.mkdir(parents=True, exist_ok=True)
	MODELS.mkdir(parents=True, exist_ok=True)

	# Shared textures
	make_panel(16, (198, 204, 214)).save(TEX / "rocket_hull.png")
	make_panel(16, (160, 168, 180)).save(TEX / "rocket_nose.png")
	make_engine(16).save(TEX / "rocket_engine_block.png")
	make_glass(16).save(TEX / "rocket_window.png")

	tiers = {
		"mk1": ((200, 70, 60), "lunar_rocket"),
		"mk2": ((90, 160, 220), "lunar_rocket_level_2"),
		"mk3": ((210, 120, 50), "lunar_rocket_level_3"),
		"mk4": ((140, 90, 210), "lunar_rocket_level_4"),
	}

	for mk, (accent, name) in tiers.items():
		acc_path = f"rocket_accent_{mk}"
		make_panel(16, accent).save(TEX / f"{acc_path}.png")
		make_fin(16, accent).save(TEX / f"rocket_fin_{mk}.png")
		write_model(MODELS / f"{name}.json", "#accent", f"galacticube:block/{acc_path}")
		# scaled = same geometry (BER applies scale); keep alias file for blockstate
		write_model(MODELS / f"{name}_adastra.json", "#accent", f"galacticube:block/{acc_path}")
		make_item_icon(ASSETS / "textures/item" / f"{name}.png", accent)

	# World render model for mk1 uses *_scaled name historically
	write_model(MODELS / "lunar_rocket_scaled.json", "#accent", "galacticube:block/rocket_accent_mk1")

	# Item models: prefer 2D icon for inventory clarity; block parent still for hand if needed
	for _, name in tiers.values():
		(ITEMS / f"{name}.json").write_text(
			json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": f"galacticube:item/{name}"}}, indent=2)
			+ "\n",
			encoding="utf-8",
		)
		print("item model", name)

	# Classic item keeps 3D old model
	(ITEMS / "classic_lunar_rocket.json").write_text(
		json.dumps({"parent": "galacticube:block/classic_lunar_rocket"}, indent=2) + "\n",
		encoding="utf-8",
	)
	print("done")


if __name__ == "__main__":
	main()

"""Build multi-page atlas sheets of EVERY Galacticube texture currently in the mod.

Output: texture_drafts/atlas_all/_sheet_*.png
"""
from __future__ import annotations

from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

TEX = Path(r"d:\Galacticube\src\main\resources\assets\galacticube\textures")
OUT = Path(__file__).resolve().parent
OUT.mkdir(parents=True, exist_ok=True)

# Clear previous sheets
for old in OUT.glob("_sheet_*.png"):
	old.unlink()


def short_label(name: str, limit: int = 18) -> str:
	return name if len(name) <= limit else name[: limit - 1] + "."


def load_rgba(path: Path) -> Image.Image:
	return Image.open(path).convert("RGBA")


def tile_2x2(im: Image.Image) -> Image.Image:
	"""2x2 tile for small square textures so structure reads better."""
	w, h = im.size
	out = Image.new("RGBA", (w * 2, h * 2))
	for ty in (0, h):
		for tx in (0, w):
			out.paste(im, (tx, ty))
	return out


def try_font(size: int = 12):
	for name in ("arial.ttf", "segoeui.ttf", "DejaVuSans.ttf"):
		try:
			return ImageFont.truetype(name, size)
		except OSError:
			continue
	return ImageFont.load_default()


FONT = try_font(12)
FONT_TITLE = try_font(16)


def save_grid_sheet(
	filename: str,
	entries: list[tuple[str, Image.Image]],
	title: str,
	*,
	cols: int = 8,
	cell: int = 96,
	gap: int = 8,
	label_h: int = 16,
	bg=(18, 18, 22),
	do_tile: bool = True,
) -> Path:
	if not entries:
		return OUT / filename
	rows = (len(entries) + cols - 1) // cols
	w = gap + cols * (cell + gap)
	h = 28 + gap + rows * (cell + label_h + gap)
	sheet = Image.new("RGB", (w, h), bg)
	dr = ImageDraw.Draw(sheet)
	dr.text((gap, 6), title, fill=(225, 230, 240), font=FONT_TITLE)

	for i, (label, im) in enumerate(entries):
		src = tile_2x2(im) if do_tile and im.size[0] <= 32 and im.size[1] <= 32 else im
		# fit into cell keeping aspect
		sw, sh = src.size
		scale = min(cell / sw, cell / sh)
		nw, nh = max(1, int(sw * scale)), max(1, int(sh * scale))
		resized = src.resize((nw, nh), Image.NEAREST)
		x = gap + (i % cols) * (cell + gap)
		y = 28 + gap + (i // cols) * (cell + label_h + gap)
		# checker for alpha
		checker = Image.new("RGBA", (cell, cell), (28, 28, 34, 255))
		for cy in range(0, cell, 8):
			for cx in range(0, cell, 8):
				if ((cx // 8) + (cy // 8)) % 2 == 0:
					ImageDraw.Draw(checker).rectangle([cx, cy, cx + 7, cy + 7], fill=(40, 40, 48, 255))
		ox = (cell - nw) // 2
		oy = (cell - nh) // 2
		checker.paste(resized, (ox, oy), resized)
		sheet.paste(checker.convert("RGB"), (x, y))
		dr.text((x, y + cell + 1), short_label(label), fill=(210, 212, 220), font=FONT)

	path = OUT / filename
	sheet.save(path)
	return path


def paginate(entries: list, page_size: int) -> list[list]:
	return [entries[i : i + page_size] for i in range(0, len(entries), page_size)]


def body_group(name: str) -> str:
	n = name.lower()
	if n.startswith(("mars_", "martian_", "lunar_", "moon_", "venus_", "mercury_")):
		return "blocks_01_inner_rocky"
	if n.startswith(("io_", "europa_", "ganymede_", "callisto_", "titan_", "enceladus_")):
		return "blocks_02_jupiter_saturn_moons"
	if n.startswith(("rhea_", "iapetus_", "miranda_", "ariel_", "umbriel_", "titania_", "oberon_", "triton_", "nereid_")):
		return "blocks_03_outer_moons"
	if n.startswith(("pluto_", "deedee_", "ceres_", "phobos_", "deimos_", "asteroid", "saturn_ring")):
		return "blocks_04_dwarfs_minor"
	if n.startswith(("alpha_centauri_", "proxima_", "kepler_", "k2_", "gj_", "toi_", "barnard_")):
		return "blocks_05_exoplanets"
	if n.startswith(("methane_", "nitrogen_", "organic_", "cassini_", "chevron_", "plume_", "solar_", "turquoise_")):
		return "blocks_06_shared_special"
	if n.startswith(("crude_", "oil_", "ship_", "worker_", "rocket_", "space_")) or n in {
		"nickel_ore", "nickel_ore_deepslate", "titanium_ore", "titanium_ore_deepslate",
		"uranium_ore", "uranium_ore_deepslate",
	} or n.startswith(("nickel_ore", "titanium_ore", "uranium_ore")):
		return "blocks_07_tech_overworld"
	return "blocks_08_other"


def collect_flat(folder: str, rel_label: bool = True) -> list[tuple[str, Image.Image]]:
	root = TEX / folder
	out: list[tuple[str, Image.Image]] = []
	for p in sorted(root.rglob("*.png")):
		label = p.relative_to(root).as_posix().removesuffix(".png") if rel_label else p.stem
		out.append((label.replace("/", "_"), load_rgba(p)))
	return out


def main():
	written: list[str] = []

	# ---- BLOCKS ----
	by_group: dict[str, list[tuple[str, Image.Image]]] = {}
	for p in sorted((TEX / "block").glob("*.png")):
		by_group.setdefault(body_group(p.stem), []).append((p.stem, load_rgba(p)))
	for g in sorted(by_group):
		items = by_group[g]
		pages = paginate(items, 48)
		for pi, chunk in enumerate(pages, start=1):
			suffix = f"_p{pi}" if len(pages) > 1 else ""
			title = f"Galacticube {g.replace('_', ' ')} — {len(items)} textures"
			if len(pages) > 1:
				title += f" (page {pi}/{len(pages)})"
			fn = f"_sheet_{g}{suffix}.png"
			save_grid_sheet(fn, chunk, title, cols=8, cell=96, do_tile=True)
			written.append(fn)

	# ---- ITEMS ----
	items = collect_flat("item")
	item_pages = paginate(items, 64)
	for pi, chunk in enumerate(item_pages, start=1):
		fn = "_sheet_items.png" if len(item_pages) == 1 else f"_sheet_items_p{pi}.png"
		title = f"Galacticube items — {len(items)} textures"
		if len(item_pages) > 1:
			title += f" (page {pi}/{len(item_pages)})"
		save_grid_sheet(fn, chunk, title, cols=8, cell=80, do_tile=True)
		written.append(fn)

	# ---- GUI ----
	gui_all = collect_flat("gui")
	gui_small = [(n, im) for n, im in gui_all if im.size[0] <= 64 and im.size[1] <= 64]
	gui_large = [(n, im) for n, im in gui_all if not (im.size[0] <= 64 and im.size[1] <= 64)]
	for pi, chunk in enumerate(paginate(gui_small, 48), start=1):
		pages = (len(gui_small) + 47) // 48
		fn = "_sheet_gui_icons.png" if pages == 1 else f"_sheet_gui_icons_p{pi}.png"
		title = f"Galacticube GUI icons — {len(gui_small)} textures"
		if pages > 1:
			title += f" (page {pi}/{pages})"
		save_grid_sheet(fn, chunk, title, cols=8, cell=96, do_tile=False)
		written.append(fn)
	if gui_large:
		# larger cells, no 2x2 tile
		for pi, chunk in enumerate(paginate(gui_large, 12), start=1):
			pages = (len(gui_large) + 11) // 12
			fn = "_sheet_gui_large.png" if pages == 1 else f"_sheet_gui_large_p{pi}.png"
			title = f"Galacticube GUI large — {len(gui_large)} textures"
			if pages > 1:
				title += f" (page {pi}/{pages})"
			save_grid_sheet(fn, chunk, title, cols=3, cell=220, label_h=18, do_tile=False)
			written.append(fn)

	# ---- ENTITY ----
	ents = collect_flat("entity")
	for pi, chunk in enumerate(paginate(ents, 24), start=1):
		pages = (len(ents) + 23) // 24
		fn = "_sheet_entity.png" if pages == 1 else f"_sheet_entity_p{pi}.png"
		title = f"Galacticube entity — {len(ents)} textures"
		if pages > 1:
			title += f" (page {pi}/{pages})"
		save_grid_sheet(fn, chunk, title, cols=6, cell=128, do_tile=False)
		written.append(fn)

	# ---- MODELS + ENVIRONMENT ----
	misc = collect_flat("models") + collect_flat("environment")
	if misc:
		save_grid_sheet(
			"_sheet_models_environment.png",
			misc,
			f"Galacticube models + environment — {len(misc)} textures",
			cols=6,
			cell=128,
			do_tile=False,
		)
		written.append("_sheet_models_environment.png")

	# index text
	index = OUT / "_INDEX.txt"
	lines = [f"Galacticube texture atlas — {len(written)} sheets", ""]
	total_png = sum(1 for _ in TEX.rglob("*.png"))
	lines.append(f"Source PNGs under textures/: {total_png}")
	lines.append("")
	for fn in written:
		lines.append(fn)
	index.write_text("\n".join(lines) + "\n", encoding="utf-8")
	print(f"wrote {len(written)} atlas sheets to {OUT}")
	for fn in written:
		print(" ", fn)


if __name__ == "__main__":
	main()

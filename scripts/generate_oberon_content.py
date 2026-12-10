#!/usr/bin/env python3
"""Oberon assets: house-style GUI/blocks + models/loot/structures/langs."""

from __future__ import annotations

import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/galacticube"
DATA = ROOT / "src/main/resources/data"
GUI = ASSETS / "textures/gui"
BLOCK = ASSETS / "textures/block"
ITEM = ASSETS / "textures/item"
SIZE = 16


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def mix(a, b, t):
	return tuple(clamp(a[i] + (b[i] - a[i]) * t) for i in range(3))


def write_json(path: Path, obj):
	path.parent.mkdir(parents=True, exist_ok=True)
	path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
	print("Wrote", path.relative_to(ROOT))


def soft_shade(c, x, y):
	s = (x + y) / 30.0
	f = 1.10 - 0.28 * s
	return (clamp(c[0] * f), clamp(c[1] * f), clamp(c[2] * f), 255)


def make_oberon_gui():
	"""Darker-than-Titania soft Mercury noise; Hamlet/Othello = subtle dark patches."""
	rnd = random.Random(22001)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	base, dark, light = (112, 110, 122), (78, 76, 88), (150, 148, 162)
	# soft dark floors (Hamlet TL, Othello mid-right) + light rim hints — NOT stickers
	patches = [
		(4, 4, 3.5, -1), (5, 5, 1.8, -1),   # Hamlet floor
		(4, 3, 2.2, 0.55), (3, 4, 2.0, 0.5),  # Hamlet rim hint
		(12, 7, 3.0, -1), (11, 8, 1.6, -1),  # Othello floor
		(13, 6, 1.8, 0.45),
		(8, 12, 2.2, -1), (14, 13, 1.8, -1),
	]
	field = [[0.0] * SIZE for _ in range(SIZE)]
	for cx, cy, r, sign in patches:
		for y in range(SIZE):
			for x in range(SIZE):
				d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
				if d >= r:
					continue
				t = (1.0 - d / r) ** 2
				w = sign * t
				if abs(w) > abs(field[y][x]):
					field[y][x] = w
	for y in range(SIZE):
		for x in range(SIZE):
			n = rnd.randint(-14, 14)
			w = field[y][x]
			if w > 0.15:
				c = list(mix(base, light, 0.25 + 0.4 * w))
			elif w < -0.15:
				c = list(mix(base, dark, 0.4 + 0.45 * (-w)))
			else:
				c = list(base)
				if rnd.random() < 0.12:
					c = list(dark)
				elif rnd.random() < 0.07:
					c = list(mix(base, light, 0.35))
			c = [clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n)]
			px[x, y] = soft_shade(c, x, y)
	out = GUI / "moon_oberon.png"
	img.save(out)
	vals = [sum(px[x, y][:3]) / 3 for y in range(16) for x in range(16)]
	print(f"Wrote {out.relative_to(ROOT)} mean={sum(vals)/len(vals):.1f}")


def ariel_block(path: Path, base, secondary, seed, amp=6, cracks=False, crack=None):
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y in range(SIZE):
		for x in range(SIZE):
			t = 0.45 + 0.18 * ((x * 3 + y * 5 + seed) % 7) / 7.0
			t += 0.12 * (((x + y * 2) ^ seed) % 5) / 5.0
			t = max(0.0, min(1.0, t))
			c = list(mix(base, secondary, t))
			n = rnd.randint(-amp, amp)
			c = [clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n)]
			avg = (c[0] + c[1] + c[2]) // 3
			c = [
				clamp(avg + (base[0] - avg) // 3),
				clamp(avg + (base[1] - avg) // 3),
				clamp(avg + (base[2] - avg) // 3),
			]
			px[x, y] = (c[0], c[1], c[2], 255)
	if cracks and crack:
		for _ in range(2):
			x, y = rnd.randint(0, 15), rnd.randint(0, 15)
			dx, dy = rnd.choice([-1, 0, 1]), rnd.choice([-1, 1])
			for _i in range(rnd.randint(5, 10)):
				if 0 <= x < 16 and 0 <= y < 16:
					r, g, b, _ = px[x, y]
					px[x, y] = (*mix((r, g, b), crack, 0.4), 255)
				x += dx
				y += dy
	path.parent.mkdir(parents=True, exist_ok=True)
	img.save(path)
	cols = {img.getpixel((x, y))[:3] for y in range(16) for x in range(16)}
	print(f"Wrote {path.relative_to(ROOT)} unique={len(cols)}")


def item_chip(path: Path, bg, accent, seed, kind="log"):
	rnd = random.Random(seed)
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
	px = img.load()
	if kind == "log":
		for y in range(3, 13):
			for x in range(4, 12):
				c = list(bg)
				if y in (4, 6, 8, 10) and 5 <= x <= 10:
					c = list(accent)
				n = rnd.randint(-8, 8)
				px[x, y] = (clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n), 255)
		for y in range(3, 13):
			px[3, y] = (*accent, 255)
	else:
		for y in range(4, 13):
			for x in range(5, 11):
				if abs(x - 8) + abs(y - 8) < 5:
					c = mix(bg, accent, 0.35 + 0.1 * ((x + y) % 3))
					px[x, y] = (*c, 255)
	img.save(path)
	print("Wrote", path.relative_to(ROOT))


def simple_loot(name):
	return {
		"type": "minecraft:block",
		"pools": [{
			"rolls": 1,
			"entries": [{"type": "minecraft:item", "name": f"galacticube:{name}"}],
			"conditions": [{"condition": "minecraft:survives_explosion"}],
		}],
	}


def patch_tag(path: Path, entries):
	data = json.loads(path.read_text(encoding="utf-8"))
	vals = data.setdefault("values", [])
	changed = False
	for e in entries:
		if e not in vals:
			vals.append(e)
			changed = True
	if changed:
		write_json(path, data)


def patch_lang(path: Path, updates):
	data = json.loads(path.read_text(encoding="utf-8"))
	data.update(updates)
	write_json(path, data)


def main():
	make_oberon_gui()

	# Blocks — darker than Titania, still readable (house style)
	ariel_block(BLOCK / "oberon_stone.png", (86, 84, 96), (64, 62, 74), 9301, amp=6, cracks=True, crack=(40, 38, 46))
	ariel_block(BLOCK / "oberon_dust.png", (108, 106, 118), (88, 86, 98), 9302, amp=5)
	ariel_block(BLOCK / "oberon_ice.png", (150, 154, 168), (172, 176, 190), 9303, amp=4, cracks=True, crack=(200, 205, 215))
	ariel_block(BLOCK / "oberon_dark_deposit.png", (62, 60, 70), (48, 46, 56), 9304, amp=5, cracks=True, crack=(90, 88, 100))
	ariel_block(BLOCK / "oberon_rim_ice.png", (176, 178, 190), (198, 200, 212), 9305, amp=4, cracks=True, crack=(220, 222, 232))

	for name in ("oberon_dust", "oberon_dark_deposit", "oberon_rim_ice"):
		write_json(ASSETS / f"blockstates/{name}.json", {"variants": {"": {"model": f"galacticube:block/{name}"}}})
		write_json(ASSETS / f"models/block/{name}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"galacticube:block/{name}"}})
		write_json(ASSETS / f"models/item/{name}.json", {"parent": f"galacticube:block/{name}"})
		write_json(DATA / f"galacticube/loot_tables/blocks/{name}.json", simple_loot(name))

	# refresh ice/stone loot if missing
	for name in ("oberon_stone", "oberon_ice"):
		loot = DATA / f"galacticube/loot_tables/blocks/{name}.json"
		if not loot.exists():
			write_json(loot, simple_loot(name))

	item_chip(ITEM / "oberon_probe_log.png", (55, 52, 64), (150, 148, 165), 9310, "log")
	item_chip(ITEM / "oberon_sample.png", (70, 68, 80), (120, 118, 135), 9311, "sample")
	write_json(ASSETS / "models/item/oberon_probe_log.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "galacticube:item/oberon_probe_log"}})
	write_json(ASSETS / "models/item/oberon_sample.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "galacticube:item/oberon_sample"}})

	for sid, salt, spacing, sep in (
		("oberon_research_probe", 661301, 56, 24),
		("oberon_hamlet_scan", 661302, 20, 8),
		("oberon_othello_archive", 661303, 16, 6),
	):
		write_json(DATA / f"galacticube/worldgen/structure/{sid}.json", {
			"type": f"galacticube:{sid}",
			"biomes": "galacticube:oberon",
			"step": "surface_structures",
			"terrain_adaptation": "beard_thin",
			"spawn_overrides": {},
		})
		write_json(DATA / f"galacticube/worldgen/structure_set/{sid}.json", {
			"structures": [{"structure": f"galacticube:{sid}", "weight": 1}],
			"placement": {"type": "minecraft:random_spread", "spacing": spacing, "separation": sep, "salt": salt},
		})

	write_json(DATA / "galacticube/loot_tables/chests/oberon_research_probe.json", {
		"type": "minecraft:chest",
		"pools": [{
			"rolls": {"type": "minecraft:uniform", "min": 2, "max": 4},
			"entries": [
				{"type": "minecraft:item", "name": "galacticube:oberon_probe_log", "weight": 14},
				{"type": "minecraft:item", "name": "galacticube:oberon_sample", "weight": 12,
				 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 5}}]},
				{"type": "minecraft:item", "name": "galacticube:battery", "weight": 4},
				{"type": "minecraft:item", "name": "galacticube:oberon_rim_ice", "weight": 5,
				 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}]},
				{"type": "minecraft:item", "name": "galacticube:oberon_dark_deposit", "weight": 4,
				 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 6}}]},
			],
		}],
	})
	write_json(DATA / "galacticube/loot_tables/chests/oberon_hamlet_scan.json", {
		"type": "minecraft:chest",
		"pools": [{
			"rolls": {"type": "minecraft:uniform", "min": 1, "max": 3},
			"entries": [
				{"type": "minecraft:item", "name": "galacticube:oberon_probe_log", "weight": 12},
				{"type": "minecraft:item", "name": "galacticube:oberon_sample", "weight": 8,
				 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}]},
				{"type": "minecraft:item", "name": "galacticube:oberon_dark_deposit", "weight": 7,
				 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 5}}]},
				{"type": "minecraft:item", "name": "galacticube:battery", "weight": 3},
			],
		}],
	})
	write_json(DATA / "galacticube/loot_tables/chests/oberon_othello_archive.json", {
		"type": "minecraft:chest",
		"pools": [{
			"rolls": {"type": "minecraft:uniform", "min": 2, "max": 4},
			"entries": [
				{"type": "minecraft:item", "name": "galacticube:oberon_probe_log", "weight": 10},
				{"type": "minecraft:item", "name": "galacticube:oberon_sample", "weight": 16,
				 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 3, "max": 8}}]},
				{"type": "minecraft:item", "name": "galacticube:oberon_dark_deposit", "weight": 8,
				 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 5}}]},
				{"type": "minecraft:item", "name": "galacticube:oberon_stone", "weight": 5,
				 "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 6}}]},
			],
		}],
	})

	write_json(DATA / "galacticube/advancements/resources/oberon_probe_log.json", {
		"display": {
			"icon": {"item": "galacticube:oberon_probe_log"},
			"title": {"translate": "advancements.galacticube.resources.oberon_probe_log.title"},
			"description": {"translate": "advancements.galacticube.resources.oberon_probe_log.description"},
			"frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False,
		},
		"criteria": {"has": {"trigger": "minecraft:inventory_changed",
			"conditions": {"items": [{"items": ["galacticube:oberon_probe_log"]}]}}},
		"requirements": [["has"]],
		"parent": "galacticube:exploration/visit_oberon",
		"rewards": {"experience": 15},
	})
	write_json(DATA / "galacticube/advancements/resources/oberon_othello_archive.json", {
		"display": {
			"icon": {"item": "galacticube:oberon_sample"},
			"title": {"translate": "advancements.galacticube.resources.oberon_othello_archive.title"},
			"description": {"translate": "advancements.galacticube.resources.oberon_othello_archive.description"},
			"frame": "goal", "show_toast": True, "announce_to_chat": True, "hidden": False,
		},
		"criteria": {"has": {"trigger": "minecraft:inventory_changed",
			"conditions": {"items": [{"items": ["galacticube:oberon_sample"]}]}}},
		"requirements": [["has"]],
		"parent": "galacticube:resources/oberon_probe_log",
		"rewards": {"experience": 25},
	})

	visit = DATA / "galacticube/advancements/exploration/visit_oberon.json"
	vj = json.loads(visit.read_text(encoding="utf-8"))
	vj["display"]["icon"]["item"] = "galacticube:oberon_dark_deposit"
	write_json(visit, vj)

	patch_tag(DATA / "minecraft/tags/blocks/mineable/pickaxe.json", [
		"galacticube:oberon_stone",
		"galacticube:oberon_ice",
		"galacticube:oberon_dark_deposit",
		"galacticube:oberon_rim_ice",
	])
	patch_tag(DATA / "minecraft/tags/blocks/mineable/shovel.json", [
		"galacticube:oberon_dust",
	])

	patch_lang(ASSETS / "lang/en_us.json", {
		"block.galacticube.oberon_dust": "Oberon Dust",
		"block.galacticube.oberon_ice": "Oberon Ice",
		"block.galacticube.oberon_dark_deposit": "Oberon Dark Deposit",
		"block.galacticube.oberon_rim_ice": "Oberon Rim Ice",
		"item.galacticube.oberon_probe_log": "Oberon Probe Log",
		"item.galacticube.oberon_sample": "Oberon Crater Sample",
		"advancements.galacticube.exploration.visit_oberon.title": "Hamlet's Shadow",
		"advancements.galacticube.exploration.visit_oberon.description": "Land on Oberon — find Hamlet's dark floor among ancient craters.",
		"advancements.galacticube.resources.oberon_probe_log.title": "Crater Census",
		"advancements.galacticube.resources.oberon_probe_log.description": "Recover an Oberon Probe Log from an abandoned research probe",
		"advancements.galacticube.resources.oberon_othello_archive.title": "Othello Samples",
		"advancements.galacticube.resources.oberon_othello_archive.description": "Collect dark ice-rock samples from the Othello crater archive",
	})
	patch_lang(ASSETS / "lang/ru_ru.json", {
		"block.galacticube.oberon_dust": "Обероновая пыль",
		"block.galacticube.oberon_ice": "Обероновый лёд",
		"block.galacticube.oberon_dark_deposit": "Тёмные отложения Оберона",
		"block.galacticube.oberon_rim_ice": "Лёд вала Оберона",
		"item.galacticube.oberon_probe_log": "Журнал зонда Оберона",
		"item.galacticube.oberon_sample": "Образец кратера Оберона",
		"advancements.galacticube.exploration.visit_oberon.title": "Тень Гамлета",
		"advancements.galacticube.exploration.visit_oberon.description": "Высадись на Оберон — найди тёмное дно Гамлета среди древних кратеров.",
		"advancements.galacticube.resources.oberon_probe_log.title": "Перепись кратеров",
		"advancements.galacticube.resources.oberon_probe_log.description": "Найди журнал зонда на заброшенном исследовательском зонде Оберона",
		"advancements.galacticube.resources.oberon_othello_archive.title": "Образцы Отелло",
		"advancements.galacticube.resources.oberon_othello_archive.description": "Собери образцы тёмной ледяной породы из архива кратера Отелло",
	})

	# Keep generator in sync for future regenerations
	gen = ROOT / "scripts/generate_planet_gui_textures.py"
	text = gen.read_text(encoding="utf-8")
	if "def make_oberon_map():" not in text:
		# insert before moons dict usage — append helper after make_titania_map
		marker = "def make_titania_map():"
		# find end of make_titania_map by next def or apply_ring
		idx = text.find("def make_titania_map():")
		if idx < 0:
			print("WARN: could not find make_titania_map")
		else:
			# find next top-level def after titania
			rest = text[idx + 10:]
			nxt = rest.find("\ndef ")
			insert_at = idx + 10 + nxt
			helper = '''
def make_oberon_map():
	# Darker soft Mercury noise; Hamlet/Othello as subtle dark albedo — no stickers
	rnd = random.Random(22001)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	base, dark, light = (112, 110, 122), (78, 76, 88), (150, 148, 162)
	patches = [
		(4, 4, 3.5, -1), (5, 5, 1.8, -1), (4, 3, 2.2, 0.55), (3, 4, 2.0, 0.5),
		(12, 7, 3.0, -1), (11, 8, 1.6, -1), (13, 6, 1.8, 0.45),
		(8, 12, 2.2, -1), (14, 13, 1.8, -1),
	]
	field = [[0.0] * SIZE for _ in range(SIZE)]
	for cx, cy, r, sign in patches:
		for y in range(SIZE):
			for x in range(SIZE):
				d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
				if d >= r:
					continue
				t = (1.0 - d / r) ** 2
				w = sign * t
				if abs(w) > abs(field[y][x]):
					field[y][x] = w
	for y in range(SIZE):
		for x in range(SIZE):
			n = rnd.randint(-14, 14)
			w = field[y][x]
			if w > 0.15:
				c = [
					clamp(base[0] + (light[0] - base[0]) * (0.25 + 0.4 * w)),
					clamp(base[1] + (light[1] - base[1]) * (0.25 + 0.4 * w)),
					clamp(base[2] + (light[2] - base[2]) * (0.25 + 0.4 * w)),
				]
			elif w < -0.15:
				t = 0.4 + 0.45 * (-w)
				c = [
					clamp(base[0] + (dark[0] - base[0]) * t),
					clamp(base[1] + (dark[1] - base[1]) * t),
					clamp(base[2] + (dark[2] - base[2]) * t),
				]
			else:
				c = list(base)
				if rnd.random() < 0.12:
					c = list(dark)
				elif rnd.random() < 0.07:
					c = [(base[0] + light[0]) // 2, (base[1] + light[1]) // 2, (base[2] + light[2]) // 2]
			c = [clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n)]
			px[x, y] = _smooth_shade(c, x, y)
	return img


'''
			text = text[:insert_at] + helper + text[insert_at:]
			text = text.replace(
				'save("moon_titania.png", make_titania_map())',
				'save("moon_titania.png", make_titania_map())\n\tsave("moon_oberon.png", make_oberon_map())',
			)
			text = text.replace(
				'"moon_titania.png",\n\t}',
				'"moon_titania.png",\n\t\t"moon_oberon.png",\n\t}',
			)
			# also remove from moons noise dict by skip — if still in moons, skip_mapped handles it
			if '"moon_oberon.png"' not in text.split("skip_mapped")[1][:400]:
				pass
			gen.write_text(text, encoding="utf-8")
			print("Patched generate_planet_gui_textures.py with make_oberon_map")

	print("Oberon content done.")


if __name__ == "__main__":
	main()

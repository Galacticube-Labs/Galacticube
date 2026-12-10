#!/usr/bin/env python3
"""Generate Titania block/item textures, models, loot, structures, GUI icon."""

from __future__ import annotations

import json
import os
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/galacticube"
DATA = ROOT / "src/main/resources/data"
BLOCK_TEX = ASSETS / "textures/block"
ITEM_TEX = ASSETS / "textures/item"
GUI_TEX = ASSETS / "textures/gui"


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def mix(a, b, t):
	return tuple(clamp(a[i] + (b[i] - a[i]) * t) for i in range(3))


def write_json(path: Path, obj):
	path.parent.mkdir(parents=True, exist_ok=True)
	path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
	print("Wrote", path.relative_to(ROOT))


def simple_block_loot(name: str):
	return {
		"type": "minecraft:block",
		"pools": [{
			"rolls": 1,
			"entries": [{"type": "minecraft:item", "name": f"galacticube:{name}"}],
			"conditions": [{"condition": "minecraft:survives_explosion"}],
		}],
	}


def blockstate(name: str):
	return {"variants": {"": {"model": f"galacticube:block/{name}"}}}


def block_model(name: str):
	return {"parent": "minecraft:block/cube_all", "textures": {"all": f"galacticube:block/{name}"}}


def item_model_block(name: str):
	return {"parent": f"galacticube:block/{name}"}


def item_model_gen(name: str):
	return {"parent": "minecraft:item/generated", "textures": {"layer0": f"galacticube:item/{name}"}}


def noise_tex(path: Path, base, secondary, seed, cracks=False, crack_c=(40, 40, 48), amp=12):
	rnd = random.Random(seed)
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
	px = img.load()
	for y in range(16):
		for x in range(16):
			t = 0.35 + 0.3 * ((x * 13 + y * 7 + seed) % 10) / 10.0
			c = mix(base, secondary, t)
			n = rnd.randint(-amp, amp)
			c = (clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n))
			# soft TL light
			f = 1.08 - 0.22 * ((x + y) / 30.0)
			c = (clamp(c[0] * f), clamp(c[1] * f), clamp(c[2] * f))
			px[x, y] = (*c, 255)
	if cracks:
		for _ in range(2):
			x, y = rnd.randint(0, 15), rnd.randint(0, 15)
			dx, dy = rnd.choice([-1, 0, 1]), rnd.choice([-1, 1])
			for _i in range(rnd.randint(6, 12)):
				if 0 <= x < 16 and 0 <= y < 16:
					r, g, b, _ = px[x, y]
					px[x, y] = (*mix((r, g, b), crack_c, 0.55), 255)
				x += dx
				y += dy
				if rnd.random() < 0.3:
					dx = rnd.choice([-1, 0, 1])
	path.parent.mkdir(parents=True, exist_ok=True)
	img.save(path)
	print("Wrote", path.relative_to(ROOT))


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
		# binder
		for y in range(3, 13):
			px[3, y] = (*accent, 255)
	else:
		# sample crystal chunk
		for y in range(4, 13):
			for x in range(5, 11):
				if abs(x - 8) + abs(y - 8) < 5:
					c = mix(bg, accent, 0.35 + 0.1 * ((x + y) % 3))
					px[x, y] = (*c, 255)
		px[7, 5] = (*accent, 255)
		px[8, 5] = (*accent, 255)
	img.save(path)
	print("Wrote", path.relative_to(ROOT))


def make_titania_gui():
	# D dust plain, I ice, C chasma, U Uriel rim, F Uriel floor, R small crater
	rows = [
		"DDDIDDDICCCCIDDD",
		"DDIIDDICCCCCIDDD",
		"DUUUUDDICCCCIDRD",
		"DUFFUDDDICCIDDDD",
		"DUFFUDDDDIDDDIDD",
		"DUUUUDDRDDDIDDDD",
		"DDDIDDDDDICCCCID",
		"DDIDDDRDDICCCCCI",
		"DIDDDDDDDDICCCCI",
		"DDDDRDDDDDDICCID",
		"DICCCCIDDDRDDDDD",
		"DICCCCCIDDDDIDDD",
		"DDICCCCIDDDRDDDD",
		"DDDICCIDDDDDIDDD",
		"DDDIDDDDRDDDIDDD",
		"DIDDDDIDDDDIDDDD",
	]
	pal = {
		"D": (168, 172, 182),
		"I": (198, 210, 222),
		"C": (78, 82, 96),
		"U": (230, 235, 245),
		"F": (150, 160, 175),
		"R": (120, 124, 136),
	}
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
	px = img.load()
	rnd = random.Random(1810)
	for y, row in enumerate(rows):
		for x, ch in enumerate(row):
			base = pal[ch]
			n = rnd.randint(-6, 6)
			c = [clamp(base[0] + n), clamp(base[1] + n), clamp(base[2] + n)]
			s = (x + y) / 30.0
			f = 1.10 - 0.28 * s
			px[x, y] = (clamp(c[0] * f), clamp(c[1] * f), clamp(c[2] * f), 255)
	out = GUI_TEX / "moon_titania.png"
	img.save(out)
	print("Wrote", out.relative_to(ROOT))


def chest_loot(primary_log, sample, extras):
	entries = [
		{"type": "minecraft:item", "name": f"galacticube:{primary_log}", "weight": 14},
		{
			"type": "minecraft:item",
			"name": f"galacticube:{sample}",
			"weight": 12,
			"functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 5}}],
		},
		{"type": "minecraft:item", "name": "galacticube:battery", "weight": 4},
	]
	entries.extend(extras)
	return {
		"type": "minecraft:chest",
		"pools": [{"rolls": {"type": "minecraft:uniform", "min": 2, "max": 4}, "entries": entries}],
	}


def patch_tag(path: Path, entries: list[str]):
	data = json.loads(path.read_text(encoding="utf-8"))
	vals = data.setdefault("values", [])
	changed = False
	for e in entries:
		if e not in vals:
			vals.append(e)
			changed = True
	if changed:
		write_json(path, data)


def patch_lang(path: Path, updates: dict[str, str]):
	data = json.loads(path.read_text(encoding="utf-8"))
	data.update(updates)
	write_json(path, data)


def main():
	blocks = {
		"titania_dust": ((160, 165, 175), (130, 135, 148), 810, False),
		"titania_ice": ((190, 205, 220), (220, 235, 245), 811, True),
		"titania_chasma_ice": ((70, 74, 88), (100, 108, 125), 812, True),
		"titania_uriel_ice": ((220, 228, 240), (245, 248, 255), 813, True),
	}
	# refresh stone a bit lighter plains look
	noise_tex(BLOCK_TEX / "titania_stone.png", (118, 122, 136), (88, 92, 106), 809, cracks=True, amp=10)
	for name, (base, sec, seed, cracks) in blocks.items():
		noise_tex(BLOCK_TEX / f"{name}.png", base, sec, seed, cracks=cracks,
				  crack_c=(40, 42, 50) if "chasma" in name else (230, 240, 255), amp=9)
		write_json(ASSETS / f"blockstates/{name}.json", blockstate(name))
		write_json(ASSETS / f"models/block/{name}.json", block_model(name))
		write_json(ASSETS / f"models/item/{name}.json", item_model_block(name))
		write_json(DATA / f"galacticube/loot_tables/blocks/{name}.json", simple_block_loot(name))

	# ensure titania_stone/ice loot/models exist (ice already did)
	for name in ("titania_stone", "titania_ice"):
		if not (ASSETS / f"blockstates/{name}.json").exists():
			write_json(ASSETS / f"blockstates/{name}.json", blockstate(name))
		if not (ASSETS / f"models/block/{name}.json").exists():
			write_json(ASSETS / f"models/block/{name}.json", block_model(name))
		if not (ASSETS / f"models/item/{name}.json").exists():
			write_json(ASSETS / f"models/item/{name}.json", item_model_block(name))
		loot = DATA / f"galacticube/loot_tables/blocks/{name}.json"
		if not loot.exists():
			write_json(loot, simple_block_loot(name))

	item_chip(ITEM_TEX / "titania_probe_log.png", (70, 78, 95), (180, 200, 220), 820, "log")
	item_chip(ITEM_TEX / "titania_sample.png", (150, 165, 185), (230, 240, 250), 821, "sample")
	write_json(ASSETS / "models/item/titania_probe_log.json", item_model_gen("titania_probe_log"))
	write_json(ASSETS / "models/item/titania_sample.json", item_model_gen("titania_sample"))

	make_titania_gui()

	# structures
	for sid, salt, spacing, sep in (
		("titania_research_probe", 551201, 56, 24),
		("titania_canyon_scan", 551202, 40, 18),
		("titania_geological_archive", 551203, 12, 6),
	):
		write_json(DATA / f"galacticube/worldgen/structure/{sid}.json", {
			"type": f"galacticube:{sid}",
			"biomes": "galacticube:titania",
			"step": "surface_structures",
			"terrain_adaptation": "beard_thin",
			"spawn_overrides": {},
		})
		write_json(DATA / f"galacticube/worldgen/structure_set/{sid}.json", {
			"structures": [{"structure": f"galacticube:{sid}", "weight": 1}],
			"placement": {
				"type": "minecraft:random_spread",
				"spacing": spacing,
				"separation": sep,
				"salt": salt,
			},
		})

	write_json(DATA / "galacticube/loot_tables/chests/titania_research_probe.json", chest_loot(
		"titania_probe_log", "titania_sample",
		[
			{
				"type": "minecraft:item",
				"name": "galacticube:titania_uriel_ice",
				"weight": 5,
				"functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}],
			},
			{
				"type": "minecraft:item",
				"name": "galacticube:titania_ice",
				"weight": 4,
				"functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 6}}],
			},
		],
	))
	write_json(DATA / "galacticube/loot_tables/chests/titania_canyon_scan.json", {
		"type": "minecraft:chest",
		"pools": [{
			"rolls": {"type": "minecraft:uniform", "min": 1, "max": 3},
			"entries": [
				{"type": "minecraft:item", "name": "galacticube:titania_probe_log", "weight": 12},
				{
					"type": "minecraft:item",
					"name": "galacticube:titania_sample",
					"weight": 8,
					"functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}],
				},
				{
					"type": "minecraft:item",
					"name": "galacticube:titania_chasma_ice",
					"weight": 6,
					"functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 5}}],
				},
				{"type": "minecraft:item", "name": "galacticube:battery", "weight": 3},
			],
		}],
	})
	write_json(DATA / "galacticube/loot_tables/chests/titania_geological_archive.json", chest_loot(
		"titania_probe_log", "titania_sample",
		[
			{
				"type": "minecraft:item",
				"name": "galacticube:titania_sample",
				"weight": 16,
				"functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 3, "max": 8}}],
			},
			{
				"type": "minecraft:item",
				"name": "galacticube:titania_uriel_ice",
				"weight": 8,
				"functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 4}}],
			},
			{
				"type": "minecraft:item",
				"name": "galacticube:titania_stone",
				"weight": 5,
				"functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 6}}],
			},
		],
	))

	# advancements
	write_json(DATA / "galacticube/advancements/resources/titania_probe_log.json", {
		"display": {
			"icon": {"item": "galacticube:titania_probe_log"},
			"title": {"translate": "advancements.galacticube.resources.titania_probe_log.title"},
			"description": {"translate": "advancements.galacticube.resources.titania_probe_log.description"},
			"frame": "task",
			"show_toast": True,
			"announce_to_chat": True,
			"hidden": False,
		},
		"criteria": {
			"has": {
				"trigger": "minecraft:inventory_changed",
				"conditions": {"items": [{"items": ["galacticube:titania_probe_log"]}]},
			}
		},
		"requirements": [["has"]],
		"parent": "galacticube:exploration/visit_titania",
		"rewards": {"experience": 15},
	})
	write_json(DATA / "galacticube/advancements/resources/titania_geological_archive.json", {
		"display": {
			"icon": {"item": "galacticube:titania_sample"},
			"title": {"translate": "advancements.galacticube.resources.titania_geological_archive.title"},
			"description": {"translate": "advancements.galacticube.resources.titania_geological_archive.description"},
			"frame": "goal",
			"show_toast": True,
			"announce_to_chat": True,
			"hidden": False,
		},
		"criteria": {
			"has": {
				"trigger": "minecraft:inventory_changed",
				"conditions": {"items": [{"items": ["galacticube:titania_sample"]}]},
			}
		},
		"requirements": [["has"]],
		"parent": "galacticube:resources/titania_probe_log",
		"rewards": {"experience": 25},
	})

	# visit icon → Uriel ice
	visit = DATA / "galacticube/advancements/exploration/visit_titania.json"
	vj = json.loads(visit.read_text(encoding="utf-8"))
	vj["display"]["icon"]["item"] = "galacticube:titania_uriel_ice"
	write_json(visit, vj)

	patch_tag(DATA / "minecraft/tags/blocks/mineable/pickaxe.json", [
		"galacticube:titania_stone",
		"galacticube:titania_ice",
		"galacticube:titania_chasma_ice",
		"galacticube:titania_uriel_ice",
	])
	patch_tag(DATA / "minecraft/tags/blocks/mineable/shovel.json", [
		"galacticube:titania_dust",
	])

	patch_lang(ASSETS / "lang/en_us.json", {
		"block.galacticube.titania_dust": "Titania Dust",
		"block.galacticube.titania_ice": "Titania Ice",
		"block.galacticube.titania_chasma_ice": "Messina Chasma Ice",
		"block.galacticube.titania_uriel_ice": "Uriel Bright Ice",
		"item.galacticube.titania_probe_log": "Titania Probe Log",
		"item.galacticube.titania_sample": "Titania Ice Sample",
		"advancements.galacticube.exploration.visit_titania.title": "Messina's Edge",
		"advancements.galacticube.exploration.visit_titania.description": "Stand on Titania — find Uriel's rim above the Messina Chasmata.",
		"advancements.galacticube.resources.titania_probe_log.title": "Canyon Survey",
		"advancements.galacticube.resources.titania_probe_log.description": "Recover a Titania Probe Log from an abandoned research station",
		"advancements.galacticube.resources.titania_geological_archive.title": "Uriel Archive",
		"advancements.galacticube.resources.titania_geological_archive.description": "Collect ice-rock samples from the geological archive in Uriel crater",
	})
	patch_lang(ASSETS / "lang/ru_ru.json", {
		"block.galacticube.titania_dust": "Титаниевая пыль",
		"block.galacticube.titania_ice": "Титаниевый лёд",
		"block.galacticube.titania_chasma_ice": "Лёд Мессинской долины",
		"block.galacticube.titania_uriel_ice": "Яркий лёд Уриэля",
		"item.galacticube.titania_probe_log": "Журнал зонда Титании",
		"item.galacticube.titania_sample": "Ледяной образец Титании",
		"advancements.galacticube.exploration.visit_titania.title": "Край Мессины",
		"advancements.galacticube.exploration.visit_titania.description": "Высадись на Титанию — найди кромку Уриэля над Мессинской долиной.",
		"advancements.galacticube.resources.titania_probe_log.title": "Съёмка каньона",
		"advancements.galacticube.resources.titania_probe_log.description": "Найди журнал зонда на заброшенной научной станции Титании",
		"advancements.galacticube.resources.titania_geological_archive.title": "Архив Уриэля",
		"advancements.galacticube.resources.titania_geological_archive.description": "Собери образцы ледяной породы из геологического архива на дне кратера Уриэль",
	})

	print("Titania content assets done.")


if __name__ == "__main__":
	main()

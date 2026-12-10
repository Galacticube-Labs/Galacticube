#!/usr/bin/env python3
"""
Generate Galacticube advancements as a branching TREE (not a flat fan-out).
K2V worlds are excluded (hidden from galactic map — user «KV2»).
"""
from __future__ import annotations

import json
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ADV = ROOT / "src/main/resources/data/galacticube/advancements"
EN = ROOT / "src/main/resources/assets/galacticube/lang/en_us.json"
RU = ROOT / "src/main/resources/assets/galacticube/lang/ru_ru.json"

# Reachable worlds only (no K2V).
WORLD_ICONS = {
	"moon": "galacticube:moon_rock",
	"mars": "galacticube:mars_stone",
	"phobos": "galacticube:phobos_regolith",
	"deimos": "galacticube:deimos_dust",
	"venus": "galacticube:venus_stone",
	"mercury": "galacticube:mercury_stone",
	"io": "galacticube:io_basalt",
	"europa": "galacticube:europa_ice",
	"ganymede": "galacticube:ganymede_stone",
	"callisto": "galacticube:callisto_stone",
	"titan": "galacticube:titan_stone",
	"enceladus": "galacticube:enceladus_ice",
	"rhea": "galacticube:rhea_ice",
	"iapetus": "galacticube:iapetus_stone",
	"miranda": "galacticube:miranda_stone",
	"ariel": "galacticube:ariel_stone",
	"titania": "galacticube:titania_ice",
	"oberon": "galacticube:oberon_ice",
	"triton": "galacticube:triton_stone",
	"nereid": "galacticube:nereid_stone",
	"pluto": "galacticube:pluto_ice",
	"ceres": "galacticube:ceres_stone",
	"deedee": "galacticube:deedee_stone",
	"asteroid_belt": "galacticube:asteroid_stone",
	"alpha_centauri_a_b": "galacticube:alpha_centauri_a_b_stone",
	"alpha_centauri_a_c": "galacticube:alpha_centauri_a_c_stone",
	"alpha_centauri_a_d": "galacticube:alpha_centauri_a_d_stone",
	"alpha_centauri_b_b": "galacticube:alpha_centauri_b_b_stone",
	"alpha_centauri_b_c": "galacticube:alpha_centauri_b_c_stone",
	"kepler_22b": "galacticube:kepler_22b_stone",
	"kepler_138b": "galacticube:kepler_138b_stone",
	"kepler_138c": "galacticube:kepler_138c_stone",
	"kepler_138d": "galacticube:kepler_138d_stone",
	"k2_18b": "galacticube:k2_18b_stone",
	"k2_18c": "galacticube:k2_18c_stone",
	"gj_1214b": "galacticube:gj_1214b_stone",
	"toi_1452b": "galacticube:toi_1452b_stone",
}

NAMES = {
	"moon": ("Moon", "Луна"),
	"mars": ("Mars", "Марс"),
	"phobos": ("Phobos", "Фобос"),
	"deimos": ("Deimos", "Деймос"),
	"venus": ("Venus", "Венера"),
	"mercury": ("Mercury", "Меркурий"),
	"io": ("Io", "Ио"),
	"europa": ("Europa", "Европа"),
	"ganymede": ("Ganymede", "Ганимед"),
	"callisto": ("Callisto", "Каллисто"),
	"titan": ("Titan", "Титан"),
	"enceladus": ("Enceladus", "Энцелад"),
	"rhea": ("Rhea", "Рея"),
	"iapetus": ("Iapetus", "Япет"),
	"miranda": ("Miranda", "Миранда"),
	"ariel": ("Ariel", "Ариэль"),
	"titania": ("Titania", "Титания"),
	"oberon": ("Oberon", "Оберон"),
	"triton": ("Triton", "Тритон"),
	"nereid": ("Nereid", "Нереида"),
	"pluto": ("Pluto", "Плутон"),
	"ceres": ("Ceres", "Церера"),
	"deedee": ("DeeDee", "ДиДи"),
	"asteroid_belt": ("Asteroid Belt", "Пояс астероидов"),
	"alpha_centauri_a_b": ("Alpha Centauri A-b", "Альфа Центавра A-b"),
	"alpha_centauri_a_c": ("Alpha Centauri A-c", "Альфа Центавра A-c"),
	"alpha_centauri_a_d": ("Alpha Centauri A-d", "Альфа Центавра A-d"),
	"alpha_centauri_b_b": ("Alpha Centauri B-b", "Альфа Центавра B-b"),
	"alpha_centauri_b_c": ("Alpha Centauri B-c", "Альфа Центавра B-c"),
	"kepler_22b": ("Kepler-22b", "Кеплер-22b"),
	"kepler_138b": ("Kepler-138b", "Кеплер-138b"),
	"kepler_138c": ("Kepler-138c", "Кеплер-138c"),
	"kepler_138d": ("Kepler-138d", "Кеплер-138d"),
	"k2_18b": ("K2-18b", "K2-18b"),
	"k2_18c": ("K2-18c", "K2-18c"),
	"gj_1214b": ("GJ 1214b", "GJ 1214b"),
	"toi_1452b": ("TOI-1452b", "TOI-1452b"),
}


def has_tex(item_id: str) -> bool:
	name = item_id.split(":")[-1]
	b = ROOT / f"src/main/resources/assets/galacticube/textures/block/{name}.png"
	i = ROOT / f"src/main/resources/assets/galacticube/textures/item/{name}.png"
	return b.exists() or i.exists()


def pick_icon(item: str, fallback: str = "galacticube:moon_rock") -> str:
	if item.startswith("minecraft:") or has_tex(item):
		return item
	if has_tex(fallback):
		return fallback
	return "minecraft:ender_pearl"


def dim_crit(dim: str) -> dict:
	return {
		"entered": {
			"trigger": "minecraft:changed_dimension",
			"conditions": {"to": dim},
		}
	}


def item_crit(item: str, key: str = "has_item") -> dict:
	return {
		key: {
			"trigger": "minecraft:inventory_changed",
			"conditions": {"items": [{"items": [item]}]},
		}
	}


def multi_item_all(items: list[str]) -> tuple[dict, list[list[str]]]:
	crit, req = {}, []
	for i, it in enumerate(items):
		k = f"item_{i}"
		crit[k] = {
			"trigger": "minecraft:inventory_changed",
			"conditions": {"items": [{"items": [it]}]},
		}
		req.append([k])
	return crit, req


def multi_dim_all(dims: list[str]) -> tuple[dict, list[list[str]]]:
	crit, req = {}, []
	for d in dims:
		k = d.replace(":", "_").replace("/", "_")
		crit[k] = {
			"trigger": "minecraft:changed_dimension",
			"conditions": {"to": d},
		}
		req.append([k])
	return crit, req


def kill_crit(entity: str, key: str = "killed") -> dict:
	return {
		key: {
			"trigger": "minecraft:player_killed_entity",
			"conditions": {
				"entity": [
					{
						"condition": "minecraft:entity_properties",
						"entity": "this",
						"predicate": {"type": entity},
					}
				]
			},
		}
	}


def write_adv(
	path: Path,
	*,
	parent: str | None,
	title_key: str,
	desc_key: str,
	icon_item: str,
	criteria: dict,
	requirements: list[list[str]] | None = None,
	frame: str = "task",
	toast: bool = True,
	chat: bool = True,
	hidden: bool = False,
	background: str | None = None,
	xp: int | None = None,
):
	data: dict = {
		"display": {
			"icon": {"item": pick_icon(icon_item)},
			"title": {"translate": title_key},
			"description": {"translate": desc_key},
			"frame": frame,
			"show_toast": toast,
			"announce_to_chat": chat,
			"hidden": hidden,
		},
		"criteria": criteria,
		"requirements": requirements or [[k] for k in criteria.keys()],
	}
	if parent:
		data["parent"] = parent
	if background:
		data["display"]["background"] = background
	if xp is not None:
		data["rewards"] = {"experience": xp}
	path.parent.mkdir(parents=True, exist_ok=True)
	path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def main() -> None:
	if ADV.exists():
		shutil.rmtree(ADV)
	ADV.mkdir(parents=True)

	lang_en: dict[str, str] = {}
	lang_ru: dict[str, str] = {}
	count = 0

	def L(key_base: str, en_t: str, en_d: str, ru_t: str, ru_d: str):
		safe = key_base.replace("/", ".")
		tk = f"advancements.galacticube.{safe}.title"
		dk = f"advancements.galacticube.{safe}.description"
		lang_en[tk] = en_t
		lang_en[dk] = en_d
		lang_ru[tk] = ru_t
		lang_ru[dk] = ru_d
		return tk, dk

	def make(
		rel: str,
		parent: str | None,
		key: str,
		en_t: str,
		en_d: str,
		ru_t: str,
		ru_d: str,
		icon_item: str,
		criteria: dict,
		requirements: list[list[str]] | None = None,
		**kw,
	) -> str:
		nonlocal count
		tk, dk = L(key, en_t, en_d, ru_t, ru_d)
		write_adv(
			ADV / f"{rel}.json",
			parent=parent,
			title_key=tk,
			desc_key=dk,
			icon_item=icon_item,
			criteria=criteria,
			requirements=requirements,
			**kw,
		)
		count += 1
		return f"galacticube:{rel}"

	def visit(wid: str, parent: str) -> str:
		en, ru = NAMES[wid]
		return make(
			f"exploration/visit_{wid}",
			parent,
			f"exploration.visit_{wid}",
			f"Landfall: {en}",
			f"Set foot on {en}",
			f"Высадка: {ru}",
			f"Ступи на поверхность: {ru}",
			WORLD_ICONS[wid],
			dim_crit(f"galacticube:{wid}"),
			xp=25,
		)

	# ── ROOT ──────────────────────────────────────────────────
	make(
		"root",
		None,
		"root",
		"Galacticube",
		"Leave the cradle of Earth — the Solar System awaits",
		"Galacticube",
		"Покинь колыбель Земли — Солнечная система ждёт",
		"galacticube:space_helmet",
		{"tick": {"trigger": "minecraft:tick"}},
		toast=False,
		chat=False,
		background="galacticube:textures/gui/advancements/backgrounds/galacticube.png",
	)

	# ── EXPLORATION: single-file chain (vanilla-style reveal) ─
	# Only the NEXT node is visible until its parent is granted.
	leave = make(
		"exploration/root",
		"galacticube:root",
		"exploration.root",
		"Leave Earth",
		"Craft a space helmet — your ticket off-world",
		"Покинуть Землю",
		"Скрафти космический шлем — билет за пределы мира",
		"galacticube:space_helmet",
		item_crit("galacticube:space_helmet"),
	)

	def chain_visits(parent: str, worlds: list[str]) -> str:
		cur = parent
		for w in worlds:
			cur = visit(w, cur)
		return cur

	def region_goal(parent: str, rel: str, key: str, en_t, en_d, ru_t, ru_d, icon, dims, xp):
		crit, req = multi_dim_all(dims)
		return make(
			rel, parent, key, en_t, en_d, ru_t, ru_d, icon,
			crit, req, frame="goal", xp=xp, hidden=True,
		)

	# Progressive solar chain — one world at a time
	moon = visit("moon", leave)
	mercury = visit("mercury", moon)
	venus = visit("venus", mercury)
	mars = visit("mars", venus)
	phobos = visit("phobos", mars)
	deimos = visit("deimos", phobos)
	inner_g = region_goal(
		deimos, "exploration/inner_planets", "exploration.inner_planets",
		"Inner System Tour", "Visit Mercury, Venus, Moon and Mars",
		"Тур по внутренней системе", "Посети Меркурий, Венеру, Луну и Марс",
		"galacticube:mars_stone",
		["galacticube:mercury", "galacticube:venus", "galacticube:moon", "galacticube:mars"],
		100,
	)
	mars_g = region_goal(
		inner_g, "exploration/mars_system", "exploration.mars_system",
		"Martian Family", "Visit Mars, Phobos and Deimos",
		"Марсианская семья", "Посети Марс, Фобос и Деймос",
		"galacticube:mars_dust",
		["galacticube:mars", "galacticube:phobos", "galacticube:deimos"],
		75,
	)

	jov = chain_visits(mars_g, ["io", "europa", "ganymede", "callisto"])
	jov_g = region_goal(
		jov, "exploration/jovian_moons", "exploration.jovian_moons",
		"Jovian Tour", "Visit Io, Europa, Ganymede and Callisto",
		"Юпитерианский тур", "Посети Ио, Европу, Ганимед и Каллисто",
		"galacticube:europa_ice",
		["galacticube:io", "galacticube:europa", "galacticube:ganymede", "galacticube:callisto"],
		150,
	)

	sat = chain_visits(jov_g, ["titan", "enceladus", "rhea", "iapetus"])
	sat_g = region_goal(
		sat, "exploration/saturnian_moons", "exploration.saturnian_moons",
		"Ringside Seats", "Visit Titan, Enceladus, Rhea and Iapetus",
		"У колец Сатурна", "Посети Титан, Энцелад, Рею и Япет",
		"galacticube:titan_stone",
		["galacticube:titan", "galacticube:enceladus", "galacticube:rhea", "galacticube:iapetus"],
		150,
	)

	ura = chain_visits(sat_g, ["miranda", "ariel", "titania", "oberon"])
	ura_g = region_goal(
		ura, "exploration/uranian_moons", "exploration.uranian_moons",
		"Ice Giants' Moons", "Visit Miranda, Ariel, Titania and Oberon",
		"Луны ледяных гигантов", "Посети Миранду, Ариэль, Титанию и Оберон",
		"galacticube:miranda_ice",
		["galacticube:miranda", "galacticube:ariel", "galacticube:titania", "galacticube:oberon"],
		150,
	)

	nep = chain_visits(ura_g, ["triton", "nereid"])
	nep_g = region_goal(
		nep, "exploration/neptunian", "exploration.neptunian",
		"Far Blue Cold", "Visit Triton and Nereid",
		"Дальний синий холод", "Посети Тритон и Нереиду",
		"galacticube:triton_stone",
		["galacticube:triton", "galacticube:nereid"],
		75,
	)

	belt = chain_visits(nep_g, ["ceres", "pluto", "deedee", "asteroid_belt"])
	belt_g = region_goal(
		belt, "exploration/belt_and_dwarfs", "exploration.belt_and_dwarfs",
		"Belt & Dwarfs", "Visit Ceres, Pluto, DeeDee and the Asteroid Belt",
		"Пояс и карлики", "Посети Цереру, Плутон, ДиДи и пояс астероидов",
		"galacticube:asteroid_stone",
		["galacticube:ceres", "galacticube:pluto", "galacticube:deedee", "galacticube:asteroid_belt"],
		120,
	)

	# Exoplanets unlock only after the belt — still a chain
	exo_gate = make(
		"exploration/exoplanets",
		belt_g,
		"exploration.exoplanets",
		"Beyond the Sun",
		"Reach Alpha Centauri A-b",
		"За пределами Солнца",
		"Доберись до Альфа Центавра A-b",
		"minecraft:end_crystal",
		dim_crit("galacticube:alpha_centauri_a_b"),
		frame="goal",
		xp=50,
	)
	ac = chain_visits(exo_gate, [
		"alpha_centauri_a_b", "alpha_centauri_a_c", "alpha_centauri_a_d",
		"alpha_centauri_b_b", "alpha_centauri_b_c",
	])
	ac_g = region_goal(
		ac, "exploration/alpha_centauri", "exploration.alpha_centauri",
		"Nearest Star", "Visit every Alpha Centauri world",
		"Ближайшая звезда", "Посети все миры Альфа Центавра",
		"minecraft:glowstone",
		[
			"galacticube:alpha_centauri_a_b", "galacticube:alpha_centauri_a_c",
			"galacticube:alpha_centauri_a_d", "galacticube:alpha_centauri_b_b",
			"galacticube:alpha_centauri_b_c",
		],
		200,
	)

	kep = chain_visits(ac_g, ["kepler_22b", "kepler_138b", "kepler_138c", "kepler_138d"])
	kep_g = region_goal(
		kep, "exploration/kepler_worlds", "exploration.kepler_worlds",
		"Kepler Catalog", "Visit Kepler-22b and Kepler-138 b/c/d",
		"Каталог Кеплера", "Посети Kepler-22b и Kepler-138 b/c/d",
		"galacticube:kepler_138d_stone",
		[
			"galacticube:kepler_22b", "galacticube:kepler_138b",
			"galacticube:kepler_138c", "galacticube:kepler_138d",
		],
		200,
	)

	k2 = chain_visits(kep_g, ["k2_18b", "k2_18c", "gj_1214b", "toi_1452b"])
	k2_g = region_goal(
		k2, "exploration/k2_worlds", "exploration.k2_worlds",
		"K2-18 Survey", "Visit K2-18b and K2-18c",
		"Обзор K2-18", "Посети K2-18b и K2-18c",
		"galacticube:k2_18b_stone",
		["galacticube:k2_18b", "galacticube:k2_18c"],
		150,
	)

	all_ids = list(WORLD_ICONS.keys())
	crit, req = multi_dim_all([f"galacticube:{w}" for w in all_ids])
	make(
		"exploration/all_worlds",
		k2_g,
		"exploration.all_worlds",
		"Cartographer of the Void",
		"Visit every reachable world in Galacticube (K2V excluded)",
		"Картограф пустоты",
		"Посети все доступные миры Galacticube (без K2V)",
		"minecraft:writable_book",
		crit, req, frame="challenge", xp=1000, hidden=True,
	)

	# ── ROCKETRY TREE ─────────────────────────────────────────
	# constructor → metal → panel → alloys → parts chain → kit → mk1→4
	#                                  ↘ console, capsule, parachute
	ship = make(
		"rocketry/root",
		moon,
		"rocketry.root",
		"Shipwright",
		"Obtain a Ship Constructor",
		"Корабел",
		"Получи Конструктор космических кораблей",
		"galacticube:ship_constructor",
		item_crit("galacticube:ship_constructor"),
	)
	metal = make(
		"rocketry/rocket_metal",
		ship,
		"rocketry.rocket_metal",
		"Hull Alloy",
		"Craft Rocket Metal",
		"Сплав корпуса",
		"Скрафти ракетный металл",
		"galacticube:rocket_metal",
		item_crit("galacticube:rocket_metal"),
		xp=15,
	)
	panel = make(
		"rocketry/rocket_panel",
		metal,
		"rocketry.rocket_panel",
		"Hull Plating",
		"Craft a Rocket Panel",
		"Обшивка",
		"Скрафти ракетную панель",
		"galacticube:rocket_panel",
		item_crit("galacticube:rocket_panel"),
		xp=15,
	)
	dark = make(
		"rocketry/rocket_dark",
		panel,
		"rocketry.rocket_dark",
		"Dark Alloy",
		"Craft Rocket Dark metal",
		"Тёмный сплав",
		"Скрафти тёмный ракетный металл",
		"galacticube:rocket_dark",
		item_crit("galacticube:rocket_dark"),
		xp=15,
	)
	red = make(
		"rocketry/rocket_red",
		dark,
		"rocketry.rocket_red",
		"Red Alloy",
		"Craft Rocket Red metal",
		"Красный сплав",
		"Скрафти красный ракетный металл",
		"galacticube:rocket_red",
		item_crit("galacticube:rocket_red"),
		xp=15,
	)
	nose = make(
		"rocketry/rocket_nose_cone",
		red,
		"rocketry.rocket_nose_cone",
		"Nose Cone",
		"Craft a Rocket Nose Cone",
		"Носовой обтекатель",
		"Скрафти носовой обтекатель",
		"galacticube:rocket_nose_cone",
		item_crit("galacticube:rocket_nose_cone"),
		xp=15,
	)
	fin = make(
		"rocketry/rocket_fin",
		nose,
		"rocketry.rocket_fin",
		"Stabilizers",
		"Craft Rocket Fins",
		"Стабилизаторы",
		"Скрафти стабилизаторы ракеты",
		"galacticube:rocket_fin",
		item_crit("galacticube:rocket_fin"),
		xp=15,
	)
	tank = make(
		"rocketry/rocket_tank",
		fin,
		"rocketry.rocket_tank",
		"Fuel Tank",
		"Craft a Rocket Tank",
		"Топливный бак",
		"Скрафти топливный бак",
		"galacticube:rocket_tank",
		item_crit("galacticube:rocket_tank"),
		xp=15,
	)
	engine = make(
		"rocketry/rocket_engine",
		tank,
		"rocketry.rocket_engine",
		"Ignition",
		"Craft a Rocket Engine",
		"Зажигание",
		"Скрафти ракетный двигатель",
		"galacticube:rocket_engine",
		item_crit("galacticube:rocket_engine"),
		xp=15,
	)
	crit, req = multi_item_all(
		[
			"galacticube:rocket_nose_cone",
			"galacticube:rocket_fin",
			"galacticube:rocket_tank",
			"galacticube:rocket_engine",
		]
	)
	kit = make(
		"rocketry/full_kit",
		engine,
		"rocketry.full_kit",
		"Assembly Kit",
		"Have nose cone, fin, tank and engine at once",
		"Комплект сборки",
		"Собери обтекатель, стабилизатор, бак и двигатель",
		"galacticube:rocket_engine",
		crit,
		req,
		frame="goal",
		xp=50,
	)
	mk1 = make(
		"rocketry/mk1",
		kit,
		"rocketry.mk1",
		"Mk I Rocket",
		"Obtain a Mk I Rocket",
		"Ракета Mk I",
		"Получи Ракету Mk I",
		"galacticube:lunar_rocket",
		item_crit("galacticube:lunar_rocket"),
		frame="goal",
		xp=40,
	)
	mk2 = make(
		"rocketry/mk2",
		mk1,
		"rocketry.mk2",
		"Mk II Rocket",
		"Obtain a Mk II Rocket",
		"Ракета Mk II",
		"Получи Ракету Mk II",
		"galacticube:lunar_rocket_level_2",
		item_crit("galacticube:lunar_rocket_level_2"),
		frame="goal",
		xp=40,
	)
	mk3 = make(
		"rocketry/mk3",
		mk2,
		"rocketry.mk3",
		"Mk III Rocket",
		"Obtain a Mk III Rocket",
		"Ракета Mk III",
		"Получи Ракету Mk III",
		"galacticube:lunar_rocket_level_3",
		item_crit("galacticube:lunar_rocket_level_3"),
		frame="goal",
		xp=40,
	)
	make(
		"rocketry/mk4",
		mk3,
		"rocketry.mk4",
		"Mk IV Rocket",
		"Obtain a Mk IV Rocket",
		"Ракета Mk IV",
		"Получи Ракету Mk IV",
		"galacticube:lunar_rocket_level_4",
		item_crit("galacticube:lunar_rocket_level_4"),
		frame="challenge",
		xp=100,
		hidden=True,
	)
	# Side branches from ship constructor
	make(
		"rocketry/worker_console",
		ship,
		"rocketry.worker_console",
		"Mission Control",
		"Craft a Worker Console",
		"ЦУП",
		"Скрафти консоль рабочего",
		"galacticube:worker_console",
		item_crit("galacticube:worker_console"),
		xp=15,
	)
	make(
		"rocketry/classic",
		kit,
		"rocketry.classic",
		"Classic Rocket",
		"Obtain a Classic Rocket",
		"Классическая ракета",
		"Получи классическую ракету",
		"galacticube:classic_lunar_rocket",
		item_crit("galacticube:classic_lunar_rocket"),
		frame="goal",
		xp=40,
	)
	para = make(
		"rocketry/parachute",
		ship,
		"rocketry.parachute",
		"Soft Landing",
		"Obtain a Parachute",
		"Мягкая посадка",
		"Получи парашют",
		"galacticube:parachute",
		item_crit("galacticube:parachute"),
	)
	make(
		"rocketry/return_capsule",
		para,
		"rocketry.return_capsule",
		"Emergency Return",
		"Craft a Return Capsule",
		"Аварийный возврат",
		"Скрафти возвращаемую капсулу",
		"galacticube:return_capsule",
		item_crit("galacticube:return_capsule"),
	)

	# ── SURVIVAL TREE ─────────────────────────────────────────
	# helmet → cosmic pieces → full cosmic → thermal → acid → cryo → flight
	#                                     ↘ battery → pack → oxygen → matrix
	surv = make(
		"survival/root",
		moon,
		"survival.root",
		"Sealed Against the Void",
		"Obtain a Cosmic Suit Helmet",
		"Герметика против пустоты",
		"Получи шлем космического скафандра",
		"galacticube:space_helmet",
		item_crit("galacticube:space_helmet"),
	)

	def suit_chain(parent: str, pieces: list[tuple[str, str, str]], set_meta) -> str:
		"""pieces: (id, en, ru). set_meta: (set_id, en_t, en_d, ru_t, ru_d, frame, xp)"""
		cur = parent
		ids = []
		for sid, en, ru in pieces:
			ids.append(sid)
			cur = make(
				f"survival/{sid}",
				cur,
				f"survival.{sid}",
				en,
				f"Obtain {en}",
				ru,
				f"Получи: {ru}",
				f"galacticube:{sid}",
				item_crit(f"galacticube:{sid}"),
			)
		set_id, en_t, en_d, ru_t, ru_d, frame, xp = set_meta
		crit, req = multi_item_all([f"galacticube:{p}" for p in ids])
		return make(
			f"survival/{set_id}",
			cur,
			f"survival.{set_id}",
			en_t,
			en_d,
			ru_t,
			ru_d,
			f"galacticube:{ids[1]}",
			crit,
			req,
			frame=frame,
			xp=xp,
			hidden=True,
		)

	# Helmet already unlocked survival/root — continue with the rest of the set
	plate = make(
		"survival/space_plate",
		surv,
		"survival.space_plate",
		"Cosmic Chestplate",
		"Obtain Cosmic Chestplate",
		"Космический нагрудник",
		"Получи: Космический нагрудник",
		"galacticube:space_plate",
		item_crit("galacticube:space_plate"),
	)
	legs = make(
		"survival/space_legs",
		plate,
		"survival.space_legs",
		"Cosmic Leggings",
		"Obtain Cosmic Leggings",
		"Космические поножи",
		"Получи: Космические поножи",
		"galacticube:space_legs",
		item_crit("galacticube:space_legs"),
	)
	boots = make(
		"survival/space_boots",
		legs,
		"survival.space_boots",
		"Cosmic Boots",
		"Obtain Cosmic Boots",
		"Космические ботинки",
		"Получи: Космические ботинки",
		"galacticube:space_boots",
		item_crit("galacticube:space_boots"),
	)
	crit, req = multi_item_all(
		["galacticube:space_helmet", "galacticube:space_plate", "galacticube:space_legs", "galacticube:space_boots"]
	)
	cosmic = make(
		"survival/full_cosmic",
		boots,
		"survival.full_cosmic",
		"Full Cosmic EVA",
		"Collect the complete Cosmic Suit",
		"Полный космический EVA",
		"Собери весь космический скафандр",
		"galacticube:space_plate",
		crit,
		req,
		frame="goal",
		xp=50,
	)
	# Keep lang key for helmet piece (for completeness in UI search)
	L(
		"survival.space_helmet",
		"Cosmic Helmet",
		"Obtain Cosmic Helmet",
		"Космический шлем",
		"Получи: Космический шлем",
	)
	thermal = suit_chain(
		cosmic,
		[
			("thermal_helmet", "Thermal Helmet", "Термошлем"),
			("thermal_chestplate", "Thermal Chestplate", "Термонагрудник"),
			("thermal_leggings", "Thermal Leggings", "Термопоножи"),
			("thermal_boots", "Thermal Boots", "Термоботинки"),
		],
		("full_thermal", "Heat Shield", "Collect the complete Thermal Suit", "Тепловой щит", "Собери весь термоскафандр", "goal", 50),
	)
	acid = suit_chain(
		thermal,
		[
			("acid_helmet", "Acid Helmet", "Кислотный шлем"),
			("acid_chestplate", "Acid Chestplate", "Кислотный нагрудник"),
			("acid_leggings", "Acid Leggings", "Кислотные поножи"),
			("acid_boots", "Acid Boots", "Кислотные ботинки"),
		],
		("full_acid", "Acid Proof", "Collect the complete Acid Suit", "Кислотостойкий", "Собери весь кислотный скафандр", "goal", 50),
	)
	cryo = suit_chain(
		acid,
		[
			("cryo_helmet", "Cryo Helmet", "Криошлем"),
			("cryo_chestplate", "Cryo Chestplate", "Крионагрудник"),
			("cryo_leggings", "Cryo Leggings", "Криопоножи"),
			("cryo_boots", "Cryo Boots", "Криоботинки"),
		],
		("full_cryo", "Absolute Zero Ready", "Collect the complete Cryo Suit", "Готов к абсолютному нулю", "Собери весь криоскафандр", "goal", 50),
	)
	suit_chain(
		cryo,
		[
			("flight_helmet", "Flight Helmet", "Полётный шлем"),
			("flight_chestplate", "Flight Chestplate", "Полётный нагрудник"),
			("flight_leggings", "Flight Leggings", "Полётные поножи"),
			("flight_boots", "Flight Boots", "Полётные ботинки"),
		],
		("full_flight", "Jetpack Ace", "Collect the complete Flight Suit", "Ас реактивного ранца", "Собери весь полётный скафандр", "challenge", 100),
	)

	# Power side-branch
	bat = make(
		"survival/battery",
		surv,
		"survival.battery",
		"Power Cell",
		"Craft a Battery",
		"Элемент питания",
		"Скрафти батарею",
		"galacticube:battery",
		item_crit("galacticube:battery"),
	)
	pack = make(
		"survival/battery_pack",
		bat,
		"survival.battery_pack",
		"High Capacity",
		"Craft a Battery Pack",
		"Высокая ёмкость",
		"Скрафти батарею повышенной ёмкости",
		"galacticube:battery_pack",
		item_crit("galacticube:battery_pack"),
	)
	oxy = make(
		"survival/oxygen_tank",
		pack,
		"survival.oxygen_tank",
		"Breathing Room",
		"Craft an Oxygen Tank",
		"Запас воздуха",
		"Скрафти кислородный баллон",
		"galacticube:oxygen_tank",
		item_crit("galacticube:oxygen_tank"),
	)
	make(
		"survival/energy_matrix",
		oxy,
		"survival.energy_matrix",
		"Matrix Online",
		"Craft an Energy Matrix",
		"Матрица онлайн",
		"Скрафти энергетическую матрицу",
		"galacticube:energy_matrix",
		item_crit("galacticube:energy_matrix"),
	)

	# ── RESOURCES TREE ────────────────────────────────────────
	res = make(
		"resources/root",
		moon,
		"resources.root",
		"Off-World Ore",
		"Obtain a Lunar Iron Ingot",
		"Внеземная руда",
		"Получи слиток лунного железа",
		"galacticube:lunar_iron_ingot",
		item_crit("galacticube:lunar_iron_ingot"),
	)
	lunar = make(
		"resources/lunar_iron_ingot",
		res,
		"resources.lunar_iron_ingot",
		"Lunar Iron",
		"Obtain Lunar Iron",
		"Лунное железо",
		"Получи: Лунное железо",
		"galacticube:lunar_iron_ingot",
		item_crit("galacticube:lunar_iron_ingot"),
	)
	mars_i = make(
		"resources/mars_iron_ingot",
		lunar,
		"resources.mars_iron_ingot",
		"Martian Iron",
		"Obtain Martian Iron",
		"Марсианское железо",
		"Получи: Марсианское железо",
		"galacticube:mars_iron_ingot",
		item_crit("galacticube:mars_iron_ingot"),
	)
	ti = make(
		"resources/titanium_ingot",
		mars_i,
		"resources.titanium_ingot",
		"Titanium",
		"Obtain Titanium",
		"Титан",
		"Получи: Титан",
		"galacticube:titanium_ingot",
		item_crit("galacticube:titanium_ingot"),
	)
	ni = make(
		"resources/nickel_ingot",
		ti,
		"resources.nickel_ingot",
		"Nickel",
		"Obtain Nickel",
		"Никель",
		"Получи: Никель",
		"galacticube:nickel_ingot",
		item_crit("galacticube:nickel_ingot"),
	)
	ur = make(
		"resources/uranium_ingot",
		ni,
		"resources.uranium_ingot",
		"Uranium",
		"Obtain Uranium",
		"Уран",
		"Получи: Уран",
		"galacticube:uranium_ingot",
		item_crit("galacticube:uranium_ingot"),
	)
	crit, req = multi_item_all(
		["galacticube:titanium_ingot", "galacticube:nickel_ingot", "galacticube:uranium_ingot"]
	)
	trio = make(
		"resources/metal_trio",
		ur,
		"resources.metal_trio",
		"Exotic Metals",
		"Have Titanium, Nickel and Uranium ingots",
		"Экзотические металлы",
		"Собери слитки титана, никеля и урана",
		"galacticube:titanium_ingot",
		crit,
		req,
		frame="goal",
		xp=75,
	)

	# Gems branch
	turq = make(
		"resources/turquoise",
		res,
		"resources.turquoise",
		"Turquoise",
		"Obtain Turquoise",
		"Бирюза",
		"Получи: Бирюза",
		"galacticube:turquoise",
		item_crit("galacticube:turquoise"),
	)
	solar = make(
		"resources/solar_crystal",
		turq,
		"resources.solar_crystal",
		"Solar Crystal",
		"Obtain Solar Crystal",
		"Солнечный кристалл",
		"Получи: Солнечный кристалл",
		"galacticube:solar_crystal",
		item_crit("galacticube:solar_crystal"),
	)
	alloy = make(
		"resources/ancient_alloy",
		solar,
		"resources.ancient_alloy",
		"Ancient Alloy",
		"Obtain Ancient Alloy",
		"Древний сплав",
		"Получи: Древний сплав",
		"galacticube:ancient_alloy",
		item_crit("galacticube:ancient_alloy"),
	)
	ice_c = make(
		"resources/enceladus_ice_crystal",
		alloy,
		"resources.enceladus_ice_crystal",
		"Enceladus Ice Crystal",
		"Obtain Enceladus Ice Crystal",
		"Ледяной кристалл Энцелада",
		"Получи: Ледяной кристалл Энцелада",
		"galacticube:enceladus_ice_crystal",
		item_crit("galacticube:enceladus_ice_crystal"),
	)

	# Saturn samples branch
	plume = make(
		"resources/plume_salt",
		res,
		"resources.plume_salt",
		"Plume Salt",
		"Obtain Plume Salt",
		"Плюмовая соль",
		"Получи: Плюмовая соль",
		"galacticube:plume_salt",
		item_crit("galacticube:plume_salt"),
	)
	org = make(
		"resources/organic_ice_shard",
		plume,
		"resources.organic_ice_shard",
		"Organic Ice Shard",
		"Obtain Organic Ice Shard",
		"Органический осколок льда",
		"Получи: Органический осколок льда",
		"galacticube:organic_ice_shard",
		item_crit("galacticube:organic_ice_shard"),
	)
	sludge = make(
		"resources/hydrocarbon_sludge",
		org,
		"resources.hydrocarbon_sludge",
		"Hydrocarbon Sludge",
		"Obtain Hydrocarbon Sludge",
		"Углеводородный шлам",
		"Получи: Углеводородный шлам",
		"galacticube:hydrocarbon_sludge",
		item_crit("galacticube:hydrocarbon_sludge"),
	)
	thol = make(
		"resources/tholins",
		sludge,
		"resources.tholins",
		"Tholins",
		"Obtain Tholins",
		"Толины",
		"Получи: Толины",
		"galacticube:tholins",
		item_crit("galacticube:tholins"),
	)
	cass = make(
		"resources/cassini_regolith",
		thol,
		"resources.cassini_regolith",
		"Cassini Regolith",
		"Obtain Cassini Regolith",
		"Реголит Кассини",
		"Получи: Реголит Кассини",
		"galacticube:cassini_regolith",
		item_crit("galacticube:cassini_regolith"),
	)
	meth = make(
		"resources/methane_bucket",
		cass,
		"resources.methane_bucket",
		"Methane Bucket",
		"Obtain Methane Bucket",
		"Ведро метана",
		"Получи: Ведро метана",
		"galacticube:methane_bucket",
		item_crit("galacticube:methane_bucket"),
	)
	crit, req = multi_item_all(
		[
			"galacticube:tholins",
			"galacticube:hydrocarbon_sludge",
			"galacticube:plume_salt",
			"galacticube:cassini_regolith",
		]
	)
	make(
		"resources/saturn_samples",
		meth,
		"resources.saturn_samples",
		"Saturn Sample Return",
		"Collect tholins, sludge, plume salt and Cassini regolith",
		"Образцы с Сатурна",
		"Собери толины, шлам, соль плюма и реголит Кассини",
		"galacticube:tholins",
		crit,
		req,
		frame="goal",
		xp=80,
	)

	# Miranda / misc
	chev = make(
		"resources/chevron_crystal",
		ice_c,
		"resources.chevron_crystal",
		"Chevron Crystal",
		"Obtain Chevron Crystal",
		"Шевронный кристалл",
		"Получи: Шевронный кристалл",
		"galacticube:chevron_crystal",
		item_crit("galacticube:chevron_crystal"),
	)
	log = make(
		"resources/miranda_worker_log",
		chev,
		"resources.miranda_worker_log",
		"Miranda Log",
		"Obtain Miranda Worker Log",
		"Журнал Миранды",
		"Получи: Журнал Миранды",
		"galacticube:miranda_worker_log",
		item_crit("galacticube:miranda_worker_log"),
	)
	crit, req = multi_item_all(
		["galacticube:chevron_crystal", "galacticube:miranda_worker_log"]
	)
	make(
		"resources/miranda_haul",
		log,
		"resources.miranda_haul",
		"Torn World Haul",
		"Obtain Chevron Crystal and Miranda Worker Log",
		"Добыча разорванного мира",
		"Получи шевронный кристалл и журнал Миранды",
		"galacticube:chevron_crystal",
		crit,
		req,
		frame="goal",
		xp=60,
	)
	make(
		"resources/martian_fiber",
		mars_i,
		"resources.martian_fiber",
		"Martian Fiber",
		"Obtain Martian Fiber",
		"Марсианское волокно",
		"Получи: Марсианское волокно",
		"galacticube:martian_fiber",
		item_crit("galacticube:martian_fiber"),
	)
	stick = make(
		"resources/lunar_stick",
		lunar,
		"resources.lunar_stick",
		"Lunar Stick",
		"Obtain Lunar Stick",
		"Лунная палка",
		"Получи: Лунная палка",
		"galacticube:lunar_stick",
		item_crit("galacticube:lunar_stick"),
	)
	make(
		"resources/lunar_boss_head",
		stick,
		"resources.lunar_boss_head",
		"Lunar Boss Head",
		"Obtain Lunar Boss Head",
		"Голова лунного босса",
		"Получи: Голова лунного босса",
		"galacticube:lunar_boss_head",
		item_crit("galacticube:lunar_boss_head"),
	)

	# Tools — chains from metal trio
	def tool_chain(parent: str, tools: list[str]) -> str:
		cur = parent
		for tid in tools:
			name = tid.replace("_", " ").title()
			cur = make(
				f"resources/{tid}",
				cur,
				f"resources.{tid}",
				name,
				f"Obtain a {name}",
				name,
				f"Получи: {name}",
				f"galacticube:{tid}",
				item_crit(f"galacticube:{tid}"),
			)
		return cur

	tool_chain(
		trio,
		[
			"lunar_iron_pickaxe",
			"lunar_iron_sword",
			"lunar_iron_spear",
			"mars_iron_pickaxe",
			"titanium_pickaxe",
			"titanium_sword",
			"titanium_spear",
			"nickel_pickaxe",
			"nickel_sword",
			"uranium_pickaxe",
			"uranium_sword",
			"uranium_spear",
		],
	)

	# ── COMBAT TREE ───────────────────────────────────────────
	boss = make(
		"combat/root",
		moon,
		"combat.root",
		"Hostile Horizon",
		"Defeat the Lunar Boss",
		"Враждебный горизонт",
		"Победи лунного босса",
		"galacticube:lunar_boss_head",
		kill_crit("galacticube:lunar_boss", "lunar_boss_defeated"),
		frame="challenge",
		xp=100,
	)
	make(
		"combat/sand_golem",
		boss,
		"combat.sand_golem",
		"Dust to Dust",
		"Defeat a Sand Golem",
		"Пыль к пыли",
		"Победи песчаного голема",
		"galacticube:mars_stone",
		kill_crit("galacticube:sand_golem", "sand_golem_defeated"),
		frame="goal",
		xp=50,
	)
	# Hidden aliases for Java grantCriterion IDs
	write_adv(
		ADV / "adventure/lunar_boss_defeated.json",
		parent="galacticube:combat/root",
		title_key="advancements.galacticube.combat.root.title",
		desc_key="advancements.galacticube.combat.root.description",
		icon_item="galacticube:lunar_boss_head",
		criteria=kill_crit("galacticube:lunar_boss", "lunar_boss_defeated"),
		frame="challenge",
		xp=100,
		hidden=True,
	)
	count += 1
	write_adv(
		ADV / "adventure/sand_golem_defeated.json",
		parent="galacticube:combat/sand_golem",
		title_key="advancements.galacticube.combat.sand_golem.title",
		desc_key="advancements.galacticube.combat.sand_golem.description",
		icon_item="galacticube:mars_stone",
		criteria=kill_crit("galacticube:sand_golem", "sand_golem_defeated"),
		frame="goal",
		xp=50,
		hidden=True,
	)
	count += 1

	# Merge lang
	for lang_path, extra in ((EN, lang_en), (RU, lang_ru)):
		data = json.loads(lang_path.read_text(encoding="utf-8"))
		for k in list(data.keys()):
			if k.startswith("advancements.galacticube.") or k.startswith("advancement.galacticube."):
				del data[k]
		data.update(extra)
		lang_path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

	old = ROOT / "src/main/resources/data/galacticube/advancement"
	if old.exists():
		shutil.rmtree(old)

	# Sanity: no K2V references
	for f in ADV.rglob("*.json"):
		txt = f.read_text(encoding="utf-8")
		if "k2v_" in txt:
			raise SystemExit(f"K2V leak in {f}")

	print(f"Generated {count} advancements (tree layout, K2V excluded)")


if __name__ == "__main__":
	main()

#!/usr/bin/env python3
"""Strip old advancement lang keys and write the new Galacticube set."""
from __future__ import annotations

import json
from pathlib import Path

LANG = Path(r"d:\Galacticube\src\main\resources\assets\galacticube\lang")
ADV = Path(r"d:\Galacticube\src\main\resources\data\galacticube\advancements")

WORLDS = [
	"moon", "earth_orbit", "mercury", "venus", "mars", "phobos", "deimos", "asteroid_belt", "ceres",
	"io", "europa", "ganymede", "callisto", "saturn_rings", "titan", "enceladus", "rhea", "iapetus",
	"miranda", "ariel", "umbriel", "titania", "oberon", "triton", "nereid", "pluto", "deedee",
	"proxima_b", "proxima_c", "proxima_d",
	"alpha_centauri_a_b", "alpha_centauri_a_c", "alpha_centauri_a_d", "alpha_centauri_b_b", "alpha_centauri_b_c",
	"barnard_b", "barnard_c", "barnard_d", "kepler_22b", "kepler_138b", "kepler_138c", "kepler_138d",
	"k2_18b", "k2_18c", "gj_1214b", "toi_1452b", "k2v_b", "k2v_c", "k2v_d_e",
]

SYSTEMS = {
	"inner_sol": (
		"Inner Solar System", "Внутренняя Солнечная система",
		"Visit Mercury, Venus, the Moon and Mars",
		"Побывайте на Меркурии, Венере, Луне и Марсе",
	),
	"mars_family": (
		"Mars Family", "Семья Марса",
		"Visit Mars, Phobos and Deimos",
		"Побывайте на Марсе, Фобосе и Деймосе",
	),
	"jovian": (
		"Jovian Tour", "Юпитерианский тур",
		"Visit Io, Europa, Ganymede and Callisto",
		"Побывайте на Ио, Европе, Ганимеде и Каллисто",
	),
	"saturnian": (
		"Saturnian Tour", "Сатурнианский тур",
		"Visit Titan, Enceladus, Rhea, Iapetus and the rings",
		"Побывайте на Титане, Энцеладе, Рее, Япете и в кольцах",
	),
	"uranian": (
		"Uranian Moons", "Уранианские луны",
		"Visit all five major Uranian moons",
		"Побывайте на всех пяти крупных лунах Урана",
	),
	"neptunian": (
		"Neptunian Pair", "Нептунианская пара",
		"Visit Triton and Nereid",
		"Побывайте на Тритоне и Нереиде",
	),
	"kuiper": (
		"Kuiper & Belt", "Пояс и Койпер",
		"Visit Ceres, Pluto, DeeDee and the asteroid belt",
		"Побывайте на Церере, Плутоне, ДиДи и в поясе астероидов",
	),
	"proxima": (
		"Proxima Centauri", "Проксима Центавра",
		"Visit Proxima b, c and d",
		"Побывайте на Проксиме b, c и d",
	),
	"alpha_centauri_a": (
		"Alpha Centauri A", "Альфа Центавра A",
		"Visit all Alpha Centauri A worlds",
		"Побывайте на всех мирах Альфы Центавра A",
	),
	"alpha_centauri_b": (
		"Alpha Centauri B", "Альфа Центавра B",
		"Visit both Alpha Centauri B worlds",
		"Побывайте на обоих мирах Альфы Центавра B",
	),
	"barnard": (
		"Barnard's Star", "Звезда Барнарда",
		"Visit Barnard b, c and d",
		"Побывайте на Барнарде b, c и d",
	),
	"kepler_138": (
		"Kepler-138", "Кеплер-138",
		"Visit Kepler-138 b, c and d",
		"Побывайте на Кеплер-138 b, c и d",
	),
	"k2_18": (
		"K2-18", "K2-18",
		"Visit K2-18 b and c",
		"Побывайте на K2-18 b и c",
	),
	"sol_complete": (
		"Sol Complete", "Солнечная система целиком",
		"Land on every Sol destination",
		"Побывайте на всех мирах Солнечной системы",
	),
}


def patch(lang_name: str) -> None:
	path = LANG / lang_name
	data = json.loads(path.read_text(encoding="utf-8"))
	old = [k for k in data if k.startswith("advancements.galacticube.")]
	for k in old:
		del data[k]
	ru = lang_name.startswith("ru")

	def put(key: str, en: str, r: str) -> None:
		data[key] = r if ru else en

	put("advancements.galacticube.root.title", "Galacticube", "Galacticube")
	put("advancements.galacticube.root.description", "Leave Earth behind — the galaxy awaits", "Покинь Землю — галактика ждёт")

	put("advancements.galacticube.rockets.root.title", "Ignition", "Зажигание")
	put("advancements.galacticube.rockets.root.description", "Obtain any rocket", "Получи любую ракету")
	put("advancements.galacticube.rockets.mk1.title", "Mk I Rocket", "Ракета Mk I")
	put("advancements.galacticube.rockets.mk1.description", "Get a Mk I lunar rocket", "Получи ракету Mk I")
	put("advancements.galacticube.rockets.mk2.title", "Mk II Rocket", "Ракета Mk II")
	put("advancements.galacticube.rockets.mk2.description", "Upgrade to a Mk II rocket", "Получи ракету Mk II")
	put("advancements.galacticube.rockets.mk3.title", "Mk III Rocket", "Ракета Mk III")
	put("advancements.galacticube.rockets.mk3.description", "Build a Mk III deep-space rocket", "Получи ракету Mk III")
	put("advancements.galacticube.rockets.mk4.title", "Mk IV Rocket", "Ракета Mk IV")
	put("advancements.galacticube.rockets.mk4.description", "Master the Mk IV — farthest reaches unlocked", "Получи ракету Mk IV — открыты дальние миры")

	put("advancements.galacticube.tools.root.title", "Orbital Craft", "Орбитальное ремесло")
	put("advancements.galacticube.tools.root.description", "Tools forged beyond Earth", "Инструменты не с Земли")
	put("advancements.galacticube.tools.any_tool.title", "Off-World Toolkit", "Неземной набор")
	put("advancements.galacticube.tools.any_tool.description", "Craft or obtain any Galacticube tool", "Получи любой инструмент Galacticube")
	put("advancements.galacticube.tools.lunar_iron.title", "Lunar Iron Tools", "Лунное железо")
	put("advancements.galacticube.tools.lunar_iron.description", "Get any lunar iron tool", "Получи любой инструмент из лунного железа")
	put("advancements.galacticube.tools.mars_iron.title", "Martian Iron Tools", "Марсианское железо")
	put("advancements.galacticube.tools.mars_iron.description", "Get any mars iron tool", "Получи любой инструмент из марсианского железа")
	put("advancements.galacticube.tools.titanium.title", "Titanium Tools", "Титан")
	put("advancements.galacticube.tools.titanium.description", "Get any titanium tool", "Получи любой титановый инструмент")
	put("advancements.galacticube.tools.nickel.title", "Nickel Tools", "Никель")
	put("advancements.galacticube.tools.nickel.description", "Get any nickel tool", "Получи любой никелевый инструмент")
	put("advancements.galacticube.tools.uranium.title", "Uranium Tools", "Уран")
	put("advancements.galacticube.tools.uranium.description", "Get any uranium tool", "Получи любой урановый инструмент")

	put("advancements.galacticube.exploration.root.title", "First Contact", "Первый контакт")
	put("advancements.galacticube.exploration.root.description", "Land on alien worlds", "Высаживайся на чужие миры")

	dest = {}
	for k, v in data.items():
		if k.startswith("gui.galacticube.destination."):
			dest[k.rsplit(".", 1)[-1]] = v

	for dim in WORLDS:
		name = dest.get(dim, dim.replace("_", " ").title())
		put(
			f"advancements.galacticube.exploration.visit_{dim}.title",
			f"Landed: {name}",
			f"Высадка: {name}",
		)
		put(
			f"advancements.galacticube.exploration.visit_{dim}.description",
			f"Reach {name}",
			f"Приземлитесь на мире: {name}",
		)

	for sid, (te, tr, de, dr) in SYSTEMS.items():
		put(f"advancements.galacticube.exploration.system_{sid}.title", te, tr)
		put(f"advancements.galacticube.exploration.system_{sid}.description", de, dr)

	path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
	print(f"{lang_name}: removed {len(old)} old adv keys, now {len(data)} keys")


def fix_k2v_icons() -> None:
	for rel, icon in (
		("exploration/visit_k2v_c.json", "galacticube:k2v_b_dust"),
		("exploration/visit_k2v_d_e.json", "galacticube:k2v_b_stone"),
		("exploration/visit_k2v_b.json", "galacticube:k2v_b_stone"),
	):
		p = ADV / rel
		if not p.exists():
			continue
		obj = json.loads(p.read_text(encoding="utf-8"))
		obj["display"]["icon"]["item"] = icon
		p.write_text(json.dumps(obj, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
		print("fixed icon", rel, "->", icon)


if __name__ == "__main__":
	fix_k2v_icons()
	patch("en_us.json")
	patch("ru_ru.json")
	print("adv count", len(list(ADV.rglob("*.json"))))

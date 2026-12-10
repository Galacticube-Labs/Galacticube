from pathlib import Path

p = Path(r"d:/Galacticube/scripts/generate_galacticube_advancements.py")
text = p.read_text(encoding="utf-8")
start = text.index("\t# ── EXPLORATION spine")
end = text.index("\t# ── ROCKETRY TREE")

new = r'''	# ── EXPLORATION: regional branching tree ─────────────────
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

	def region(hub_rel, hub_key, parent, en_t, en_d, ru_t, ru_d, icon_item, worlds, goal_rel, goal_key, goal_en_t, goal_en_d, goal_ru_t, goal_ru_d, goal_icon, xp_goal, goal_dims=None):
		first = worlds[0]
		hub = make(
			hub_rel, parent, hub_key, en_t, en_d, ru_t, ru_d, icon_item,
			dim_crit(f"galacticube:{first}"), frame="task", xp=10,
		)
		for w in worlds:
			visit(w, hub)
		dims = goal_dims or [f"galacticube:{w}" for w in worlds]
		crit, req = multi_dim_all(dims)
		goal = make(
			goal_rel, hub, goal_key, goal_en_t, goal_en_d, goal_ru_t, goal_ru_d, goal_icon,
			crit, req, frame="goal", xp=xp_goal,
		)
		return goal

	moon = visit("moon", leave)

	inner = region(
		"exploration/inner_gate", "exploration.inner_gate", moon,
		"Inner System", "Reach Mercury — the inner worlds open",
		"Внутренняя система", "Доберись до Меркурия — откроются внутренние миры",
		"galacticube:mercury_stone",
		["mercury", "venus", "mars"],
		"exploration/inner_planets", "exploration.inner_planets",
		"Inner System Tour", "Visit Mercury, Venus, Moon and Mars",
		"Тур по внутренней системе", "Посети Меркурий, Венеру, Луну и Марс",
		"galacticube:mars_stone", 100,
		goal_dims=["galacticube:mercury", "galacticube:venus", "galacticube:moon", "galacticube:mars"],
	)

	mars_goal = region(
		"exploration/mars_gate", "exploration.mars_gate", inner,
		"Martian Moons", "Reach Phobos",
		"Луны Марса", "Доберись до Фобоса",
		"galacticube:phobos_regolith",
		["phobos", "deimos"],
		"exploration/mars_system", "exploration.mars_system",
		"Martian Family", "Visit Mars, Phobos and Deimos",
		"Марсианская семья", "Посети Марс, Фобос и Деймос",
		"galacticube:mars_dust", 75,
		goal_dims=["galacticube:mars", "galacticube:phobos", "galacticube:deimos"],
	)

	jovian = region(
		"exploration/jovian_gate", "exploration.jovian_gate", mars_goal,
		"Jupiter System", "Reach Io",
		"Система Юпитера", "Доберись до Ио",
		"galacticube:io_basalt",
		["io", "europa", "ganymede", "callisto"],
		"exploration/jovian_moons", "exploration.jovian_moons",
		"Jovian Tour", "Visit Io, Europa, Ganymede and Callisto",
		"Юпитерианский тур", "Посети Ио, Европу, Ганимед и Каллисто",
		"galacticube:europa_ice", 150,
	)

	saturnian = region(
		"exploration/saturn_gate", "exploration.saturn_gate", jovian,
		"Saturn System", "Reach Titan",
		"Система Сатурна", "Доберись до Титана",
		"galacticube:titan_stone",
		["titan", "enceladus", "rhea", "iapetus"],
		"exploration/saturnian_moons", "exploration.saturnian_moons",
		"Ringside Seats", "Visit Titan, Enceladus, Rhea and Iapetus",
		"У колец Сатурна", "Посети Титан, Энцелад, Рею и Япет",
		"galacticube:titan_stone", 150,
	)

	uranian = region(
		"exploration/uranus_gate", "exploration.uranus_gate", saturnian,
		"Uranus System", "Reach Miranda",
		"Система Урана", "Доберись до Миранды",
		"galacticube:miranda_stone",
		["miranda", "ariel", "titania", "oberon"],
		"exploration/uranian_moons", "exploration.uranian_moons",
		"Ice Giants' Moons", "Visit Miranda, Ariel, Titania and Oberon",
		"Луны ледяных гигантов", "Посети Миранду, Ариэль, Титанию и Оберон",
		"galacticube:miranda_ice", 150,
	)

	neptunian = region(
		"exploration/neptune_gate", "exploration.neptune_gate", uranian,
		"Neptune System", "Reach Triton",
		"Система Нептуна", "Доберись до Тритона",
		"galacticube:triton_stone",
		["triton", "nereid"],
		"exploration/neptunian", "exploration.neptunian",
		"Far Blue Cold", "Visit Triton and Nereid",
		"Дальний синий холод", "Посети Тритон и Нереиду",
		"galacticube:triton_stone", 75,
	)

	belt_hub = region(
		"exploration/belt_gate", "exploration.belt_gate", neptunian,
		"Belt Gate", "Reach Ceres",
		"Врата пояса", "Доберись до Цереры",
		"galacticube:ceres_stone",
		["ceres", "pluto", "deedee", "asteroid_belt"],
		"exploration/belt_and_dwarfs", "exploration.belt_and_dwarfs",
		"Belt & Dwarfs", "Visit Ceres, Pluto, DeeDee and the Asteroid Belt",
		"Пояс и карлики", "Посети Цереру, Плутон, ДиДи и пояс астероидов",
		"galacticube:asteroid_stone", 120,
	)

	exo = region(
		"exploration/exoplanets", "exploration.exoplanets", belt_hub,
		"Beyond the Sun", "Reach Alpha Centauri A-b",
		"За пределами Солнца", "Доберись до Альфа Центавра A-b",
		"minecraft:end_crystal",
		[
			"alpha_centauri_a_b", "alpha_centauri_a_c", "alpha_centauri_a_d",
			"alpha_centauri_b_b", "alpha_centauri_b_c",
		],
		"exploration/alpha_centauri", "exploration.alpha_centauri",
		"Nearest Star", "Visit every Alpha Centauri world",
		"Ближайшая звезда", "Посети все миры Альфа Центавра",
		"minecraft:glowstone", 200,
	)

	kepler = region(
		"exploration/kepler_gate", "exploration.kepler_gate", exo,
		"Kepler Worlds", "Reach Kepler-22b",
		"Миры Кеплера", "Доберись до Kepler-22b",
		"galacticube:kepler_22b_stone",
		["kepler_22b", "kepler_138b", "kepler_138c", "kepler_138d"],
		"exploration/kepler_worlds", "exploration.kepler_worlds",
		"Kepler Catalog", "Visit Kepler-22b and Kepler-138 b/c/d",
		"Каталог Кеплера", "Посети Kepler-22b и Kepler-138 b/c/d",
		"galacticube:kepler_138d_stone", 200,
	)

	region(
		"exploration/k2_gate", "exploration.k2_gate", kepler,
		"K2-18 & Neighbors", "Reach K2-18b",
		"K2-18 и соседи", "Доберись до K2-18b",
		"galacticube:k2_18b_stone",
		["k2_18b", "k2_18c", "gj_1214b", "toi_1452b"],
		"exploration/k2_worlds", "exploration.k2_worlds",
		"K2-18 Survey", "Visit K2-18b and K2-18c",
		"Обзор K2-18", "Посети K2-18b и K2-18c",
		"galacticube:k2_18b_stone", 150,
		goal_dims=["galacticube:k2_18b", "galacticube:k2_18c"],
	)

	all_ids = list(WORLD_ICONS.keys())
	crit, req = multi_dim_all([f"galacticube:{w}" for w in all_ids])
	make(
		"exploration/all_worlds",
		"galacticube:exploration/k2_worlds",
		"exploration.all_worlds",
		"Cartographer of the Void",
		"Visit every reachable world in Galacticube (K2V excluded)",
		"Картограф пустоты",
		"Посети все доступные миры Galacticube (без K2V)",
		"minecraft:writable_book",
		crit, req, frame="challenge", xp=1000,
	)

'''

p.write_text(text[:start] + new + text[end:], encoding="utf-8")
print("patched OK")

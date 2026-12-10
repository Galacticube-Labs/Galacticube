"""Rewrite exploration + branch parents for vanilla-style progressive reveal."""
from pathlib import Path

p = Path(r"d:/Galacticube/scripts/generate_galacticube_advancements.py")
text = p.read_text(encoding="utf-8")

# Replace from EXPLORATION section through start of ROCKETRY
start = text.index("\t# ── EXPLORATION:")
end = text.index("\t# ── ROCKETRY TREE")

new = r'''	# ── EXPLORATION: single-file chain (vanilla-style reveal) ─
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

'''

# Also change rocketry/survival/resources/combat parents from root → moon
# so they only appear after first landfall (like vanilla gated branches)
text2 = text[:start] + new + text[end:]
text2 = text2.replace(
	'''	ship = make(
		"rocketry/root",
		"galacticube:root",''',
	'''	ship = make(
		"rocketry/root",
		moon,''',
)
text2 = text2.replace(
	'''	surv = make(
		"survival/root",
		"galacticube:root",''',
	'''	surv = make(
		"survival/root",
		moon,''',
)
text2 = text2.replace(
	'''	res = make(
		"resources/root",
		"galacticube:root",''',
	'''	res = make(
		"resources/root",
		moon,''',
)
text2 = text2.replace(
	'''	boss = make(
		"combat/root",
		"galacticube:root",''',
	'''	boss = make(
		"combat/root",
		moon,''',
)

# Hide endgame rockets / full flight / metal trio style goals
# Add hidden=True to mk4 and full_flight and all_worlds already done
text2 = text2.replace(
	'''		item_crit("galacticube:lunar_rocket_level_4"),
		frame="challenge",
		xp=100,
	)''',
	'''		item_crit("galacticube:lunar_rocket_level_4"),
		frame="challenge",
		xp=100,
		hidden=True,
	)''',
)

p.write_text(text2, encoding="utf-8")
print("patched progressive advancements")

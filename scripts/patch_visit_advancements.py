#!/usr/bin/env python3
import json

RU = {
	"advancements.galacticube.exploration.visit_moon.title": "Серый горизонт",
	"advancements.galacticube.exploration.visit_moon.description": "Оставь Землю позади и ступи в пыль Луны.",
	"advancements.galacticube.exploration.visit_mercury.title": "Сожжённый рассвет",
	"advancements.galacticube.exploration.visit_mercury.description": "Выйди на сторону, где Солнце никогда не садится.",
	"advancements.galacticube.exploration.visit_venus.title": "Под кислотным небом",
	"advancements.galacticube.exploration.visit_venus.description": "Ступи в пекло соседней планеты.",
	"advancements.galacticube.exploration.visit_mars.title": "Красная пыль под ногами",
	"advancements.galacticube.exploration.visit_mars.description": "Сделай шаг по чужой пустыне.",
	"advancements.galacticube.exploration.visit_phobos.title": "Тень Марса",
	"advancements.galacticube.exploration.visit_phobos.description": "Приземлись на крошечный спутник-камень.",
	"advancements.galacticube.exploration.visit_deimos.title": "Дальний брат",
	"advancements.galacticube.exploration.visit_deimos.description": "Найди второй камень у красной планеты.",
	"advancements.galacticube.exploration.visit_io.title": "Серная кузница",
	"advancements.galacticube.exploration.visit_io.description": "Выйди на вулканический ад Ио.",
	"advancements.galacticube.exploration.visit_europa.title": "Лёд над бездной",
	"advancements.galacticube.exploration.visit_europa.description": "Ступи на замёрзший океан.",
	"advancements.galacticube.exploration.visit_ganymede.title": "Король льдов",
	"advancements.galacticube.exploration.visit_ganymede.description": "Высадись на крупнейший спутник Солнечной системы.",
	"advancements.galacticube.exploration.visit_callisto.title": "Шрамы ударов",
	"advancements.galacticube.exploration.visit_callisto.description": "Пройди по древней кратерной коре.",
	"advancements.galacticube.exploration.visit_titan.title": "Оранжевый туман",
	"advancements.galacticube.exploration.visit_titan.description": "Спустись под плотную атмосферу Титана.",
	"advancements.galacticube.exploration.visit_enceladus.title": "Белая вспышка",
	"advancements.galacticube.exploration.visit_enceladus.description": "Выйди к криогейзерам Энцелада.",
	"advancements.galacticube.exploration.visit_rhea.title": "Серебряный лёд",
	"advancements.galacticube.exploration.visit_rhea.description": "Ступи на спокойный спутник у колец.",
	"advancements.galacticube.exploration.visit_iapetus.title": "Двуликий",
	"advancements.galacticube.exploration.visit_iapetus.description": "Найди границу света и тьмы на Япете.",
	"advancements.galacticube.exploration.visit_miranda.title": "Разломанный мир",
	"advancements.galacticube.exploration.visit_miranda.description": "Высадись среди хаоса каньонов Миранды.",
	"advancements.galacticube.exploration.visit_ariel.title": "Яркая трещина",
	"advancements.galacticube.exploration.visit_ariel.description": "Пройди по ледяным грабенам Ариэля.",
	"advancements.galacticube.exploration.visit_umbriel.title": "Тёмное кольцо",
	"advancements.galacticube.exploration.visit_umbriel.description": "Найди светлое кольцо Вунды в почти полной тьме.",
	"advancements.galacticube.exploration.visit_titania.title": "Госпожа Урана",
	"advancements.galacticube.exploration.visit_titania.description": "Высадись на крупнейший спутник Урана.",
	"advancements.galacticube.exploration.visit_oberon.title": "Крайние льды",
	"advancements.galacticube.exploration.visit_oberon.description": "Дойди до внешнего спутника Урана.",
	"advancements.galacticube.exploration.visit_triton.title": "Обратный путь",
	"advancements.galacticube.exploration.visit_triton.description": "Ступи на ретроградный спутник Нептуна.",
	"advancements.galacticube.exploration.visit_nereid.title": "Блуждающий камень",
	"advancements.galacticube.exploration.visit_nereid.description": "Найди самый эксцентричный спутник.",
	"advancements.galacticube.exploration.visit_deedee.title": "?????",
	"advancements.galacticube.exploration.visit_deedee.description": "Покинь свет.",
}

EN = {
	"advancements.galacticube.exploration.visit_moon.title": "Grey Horizon",
	"advancements.galacticube.exploration.visit_moon.description": "Leave Earth behind and step into lunar dust.",
	"advancements.galacticube.exploration.visit_mercury.title": "Burned Dawn",
	"advancements.galacticube.exploration.visit_mercury.description": "Stand on the side where the Sun never sets.",
	"advancements.galacticube.exploration.visit_venus.title": "Under Acid Skies",
	"advancements.galacticube.exploration.visit_venus.description": "Walk the furnace next door.",
	"advancements.galacticube.exploration.visit_mars.title": "Red Dust Underfoot",
	"advancements.galacticube.exploration.visit_mars.description": "Take a step across another world's desert.",
	"advancements.galacticube.exploration.visit_phobos.title": "Shadow of Mars",
	"advancements.galacticube.exploration.visit_phobos.description": "Land on a tiny rock-moon.",
	"advancements.galacticube.exploration.visit_deimos.title": "The Far Brother",
	"advancements.galacticube.exploration.visit_deimos.description": "Find Mars' quieter companion.",
	"advancements.galacticube.exploration.visit_io.title": "Sulfur Forge",
	"advancements.galacticube.exploration.visit_io.description": "Step onto Io's volcanic hellscape.",
	"advancements.galacticube.exploration.visit_europa.title": "Ice Above the Abyss",
	"advancements.galacticube.exploration.visit_europa.description": "Walk a frozen ocean.",
	"advancements.galacticube.exploration.visit_ganymede.title": "King of Ice",
	"advancements.galacticube.exploration.visit_ganymede.description": "Land on the Solar System's largest moon.",
	"advancements.galacticube.exploration.visit_callisto.title": "Scarred Crust",
	"advancements.galacticube.exploration.visit_callisto.description": "Cross an ancient cratered shell.",
	"advancements.galacticube.exploration.visit_titan.title": "Orange Haze",
	"advancements.galacticube.exploration.visit_titan.description": "Descend beneath Titan's thick atmosphere.",
	"advancements.galacticube.exploration.visit_enceladus.title": "White Plume",
	"advancements.galacticube.exploration.visit_enceladus.description": "Stand by Enceladus' cryovolcanoes.",
	"advancements.galacticube.exploration.visit_rhea.title": "Silver Ice",
	"advancements.galacticube.exploration.visit_rhea.description": "Step onto a quiet moon by the rings.",
	"advancements.galacticube.exploration.visit_iapetus.title": "Two-Faced",
	"advancements.galacticube.exploration.visit_iapetus.description": "Find the border of light and dark on Iapetus.",
	"advancements.galacticube.exploration.visit_miranda.title": "Broken World",
	"advancements.galacticube.exploration.visit_miranda.description": "Land amid Miranda's canyon chaos.",
	"advancements.galacticube.exploration.visit_ariel.title": "Bright Fracture",
	"advancements.galacticube.exploration.visit_ariel.description": "Walk Ariel's icy grabens.",
	"advancements.galacticube.exploration.visit_umbriel.title": "Dark Ring",
	"advancements.galacticube.exploration.visit_umbriel.description": "Find Wunda's bright ring in near-total darkness.",
	"advancements.galacticube.exploration.visit_titania.title": "Lady of Uranus",
	"advancements.galacticube.exploration.visit_titania.description": "Land on Uranus' largest moon.",
	"advancements.galacticube.exploration.visit_oberon.title": "Outer Ice",
	"advancements.galacticube.exploration.visit_oberon.description": "Reach Uranus' outermost major moon.",
	"advancements.galacticube.exploration.visit_triton.title": "Wrong-Way Moon",
	"advancements.galacticube.exploration.visit_triton.description": "Stand on Neptune's retrograde moon.",
	"advancements.galacticube.exploration.visit_nereid.title": "Wandering Stone",
	"advancements.galacticube.exploration.visit_nereid.description": "Find the most eccentric moon.",
	"advancements.galacticube.exploration.visit_deedee.title": "?????",
	"advancements.galacticube.exploration.visit_deedee.description": "Leave the light.",
}


def patch(path, updates):
	with open(path, encoding="utf-8") as f:
		data = json.load(f)
	data.update(updates)
	with open(path, "w", encoding="utf-8") as f:
		json.dump(data, f, indent=2, ensure_ascii=False)
		f.write("\n")
	print("updated", path, len(updates))


if __name__ == "__main__":
	patch("src/main/resources/assets/galacticube/lang/ru_ru.json", RU)
	patch("src/main/resources/assets/galacticube/lang/en_us.json", EN)

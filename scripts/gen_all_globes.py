#!/usr/bin/env python3
"""Generate globe assets + GCGlobes.java for every planet/moon, and patch advancement icons."""
from __future__ import annotations

import json
import shutil
from pathlib import Path

ROOT = Path(r"d:\Galacticube")
GUI = ROOT / "src/main/resources/assets/galacticube/textures/gui"
BLOCK_TEX = ROOT / "src/main/resources/assets/galacticube/textures/block"
GLOBE_TEX = BLOCK_TEX / "globe"
ASSETS = ROOT / "src/main/resources/assets/galacticube"
DATA = ROOT / "src/main/resources/data/galacticube"
ADV = DATA / "advancements"
JAVA = ROOT / "src/main/java/ru/galacticube/content/GCGlobes.java"
LANG = ASSETS / "lang"

# id -> (gui_or_block_rel, craft_item, en_name, ru_name)
# craft_item is full item id (galacticube:… or minecraft:…)
GLOBES: list[tuple[str, str, str, str, str]] = [
	("mercury", "gui/planet_mercury.png", "galacticube:mercury_dust", "Mercury Globe", "Глобус Меркурия"),
	("venus", "gui/planet_venus.png", "galacticube:venus_dust", "Venus Globe", "Глобус Венеры"),
	("earth", "gui/planet_earth.png", "minecraft:grass_block", "Earth Globe", "Глобус Земли"),
	("moon", "gui/planet_moon.png", "galacticube:lunar_dust", "Moon Globe", "Глобус Луны"),
	("mars", "gui/planet_mars.png", "galacticube:mars_dust", "Mars Globe", "Глобус Марса"),
	("jupiter", "gui/planet_jupiter.png", "minecraft:orange_dye", "Jupiter Globe", "Глобус Юпитера"),
	("saturn", "gui/planet_saturn.png", "minecraft:yellow_dye", "Saturn Globe", "Глобус Сатурна"),
	("uranus", "gui/planet_uranus.png", "minecraft:cyan_dye", "Uranus Globe", "Глобус Урана"),
	("neptune", "gui/planet_neptune.png", "minecraft:blue_dye", "Neptune Globe", "Глобус Нептуна"),
	("pluto", "gui/planet_pluto.png", "galacticube:pluto_stone", "Pluto Globe", "Глобус Плутона"),
	("ceres", "gui/planet_ceres.png", "galacticube:ceres_dust", "Ceres Globe", "Глобус Цереры"),
	("phobos", "gui/phobos.png", "galacticube:phobos_regolith", "Phobos Globe", "Глобус Фобоса"),
	("deimos", "gui/deimos.png", "galacticube:deimos_dust", "Deimos Globe", "Глобус Деймоса"),
	("io", "gui/moon_io.png", "galacticube:io_dust", "Io Globe", "Глобус Ио"),
	("europa", "gui/moon_europa.png", "galacticube:europa_dust", "Europa Globe", "Глобус Европы"),
	("ganymede", "gui/moon_ganymede.png", "galacticube:ganymede_stone", "Ganymede Globe", "Глобус Ганимеда"),
	("callisto", "gui/moon_callisto.png", "galacticube:callisto_stone", "Callisto Globe", "Глобус Каллисто"),
	("titan", "gui/moon_titan.png", "galacticube:titan_dust", "Titan Globe", "Глобус Титана"),
	("enceladus", "gui/moon_enceladus.png", "galacticube:enceladus_dust", "Enceladus Globe", "Глобус Энцелада"),
	("rhea", "gui/moon_rhea.png", "galacticube:rhea_ice", "Rhea Globe", "Глобус Реи"),
	("iapetus", "gui/moon_iapetus.png", "galacticube:iapetus_stone", "Iapetus Globe", "Глобус Япета"),
	("miranda", "gui/moon_miranda.png", "galacticube:miranda_dust", "Miranda Globe", "Глобус Миранды"),
	("ariel", "gui/moon_ariel.png", "galacticube:ariel_dust", "Ariel Globe", "Глобус Ариэля"),
	("umbriel", "gui/moon_umbriel.png", "galacticube:umbriel_dust", "Umbriel Globe", "Глобус Умбриэля"),
	("titania", "gui/moon_titania.png", "galacticube:titania_dust", "Titania Globe", "Глобус Титании"),
	("oberon", "gui/moon_oberon.png", "galacticube:oberon_dust", "Oberon Globe", "Глобус Оберона"),
	("triton", "gui/moon_triton.png", "galacticube:triton_dust", "Triton Globe", "Глобус Тритона"),
	("nereid", "gui/moon_nereid.png", "galacticube:nereid_dust", "Nereid Globe", "Глобус Нереиды"),
	("asteroid_belt", "gui/planet_asteroid_belt.png", "galacticube:asteroid_dust", "Asteroid Belt Globe", "Глобус пояса астероидов"),
	("saturn_rings", "gui/saturn_rings.png", "galacticube:saturn_ring_dust", "Saturn Rings Globe", "Глобус колец Сатурна"),
	("deedee", "gui/planet_deedee.png", "galacticube:deedee_dust", "DeeDee Globe", "Глобус ДиДи"),
	("proxima_b", "gui/planet_proxima_b.png", "galacticube:proxima_b_dust", "Proxima b Globe", "Глобус Проксимы b"),
	("proxima_c", "gui/planet_proxima_c.png", "galacticube:proxima_c_dust", "Proxima c Globe", "Глобус Проксимы c"),
	("proxima_d", "gui/planet_proxima_d.png", "galacticube:proxima_d_dust", "Proxima d Globe", "Глобус Проксимы d"),
	("alpha_centauri_a_b", "gui/planet_alpha_centauri_a_b.png", "galacticube:alpha_centauri_a_b_dust", "Alpha Centauri A b Globe", "Глобус Альфы Центавра A b"),
	("alpha_centauri_a_c", "gui/planet_alpha_centauri_a_c.png", "galacticube:alpha_centauri_a_c_dust", "Alpha Centauri A c Globe", "Глобус Альфы Центавра A c"),
	("alpha_centauri_a_d", "gui/planet_alpha_centauri_a_d.png", "galacticube:alpha_centauri_a_d_dust", "Alpha Centauri A d Globe", "Глобус Альфы Центавра A d"),
	("alpha_centauri_b_b", "gui/planet_alpha_centauri_b_b.png", "galacticube:alpha_centauri_b_b_dust", "Alpha Centauri B b Globe", "Глобус Альфы Центавра B b"),
	("alpha_centauri_b_c", "gui/planet_alpha_centauri_b_c.png", "galacticube:alpha_centauri_b_c_dust", "Alpha Centauri B c Globe", "Глобус Альфы Центавра B c"),
	("barnard_b", "gui/planet_barnard_b.png", "galacticube:barnard_b_dust", "Barnard b Globe", "Глобус Барнарда b"),
	("barnard_c", "gui/planet_barnard_c.png", "galacticube:barnard_c_dust", "Barnard c Globe", "Глобус Барнарда c"),
	("barnard_d", "gui/planet_barnard_d.png", "galacticube:barnard_d_dust", "Barnard d Globe", "Глобус Барнарда d"),
	("kepler_22b", "gui/planet_kepler_22b.png", "galacticube:kepler_22b_dust", "Kepler-22b Globe", "Глобус Кеплер-22b"),
	("kepler_138b", "gui/planet_kepler_138b.png", "galacticube:kepler_138b_dust", "Kepler-138b Globe", "Глобус Кеплер-138b"),
	("kepler_138c", "gui/planet_kepler_138c.png", "galacticube:kepler_138c_dust", "Kepler-138c Globe", "Глобус Кеплер-138c"),
	("kepler_138d", "gui/planet_kepler_138d.png", "galacticube:kepler_138d_dust", "Kepler-138d Globe", "Глобус Кеплер-138d"),
	("k2_18b", "gui/planet_k2_18b.png", "galacticube:k2_18b_dust", "K2-18b Globe", "Глобус K2-18b"),
	("k2_18c", "gui/planet_k2_18c.png", "galacticube:k2_18c_dust", "K2-18c Globe", "Глобус K2-18c"),
	("gj_1214b", "gui/planet_gj_1214b.png", "galacticube:gj_1214b_dust", "GJ 1214b Globe", "Глобус GJ 1214b"),
	("toi_1452b", "gui/planet_toi_1452b.png", "galacticube:toi_1452b_dust", "TOI-1452b Globe", "Глобус TOI-1452b"),
	("k2v_b", "block/k2v_b_stone.png", "galacticube:k2v_b_dust", "K2V b Globe", "Глобус K2V b"),
	("k2v_c", "block/k2v_b_dust.png", "galacticube:k2v_b_dust", "K2V c Globe", "Глобус K2V c"),
	("k2v_d_e", "block/k2v_b_stone.png", "galacticube:k2v_b_dust", "K2V d/e Globe", "Глобус K2V d/e"),
]

BLOCK_MODEL = {
	"textures": {"particle": "PARTICLE"},
	"elements": [{
		"from": [0, 0, 0], "to": [0, 0, 0],
		"faces": {"down": {"texture": "#particle", "uv": [0, 0, 0, 0]}},
	}],
}

ITEM_MODEL = {
	"parent": "minecraft:builtin/entity",
	"gui_light": "front",
	"textures": {"particle": "PARTICLE"},
}

LOOT = {
	"type": "minecraft:block",
	"pools": [{
		"rolls": 1,
		"entries": [{"type": "minecraft:item", "name": "ITEM"}],
		"conditions": [{"condition": "minecraft:survives_explosion"}],
	}],
}


def field_name(gid: str) -> str:
	return gid.upper()


def resolve_src(rel: str) -> Path:
	if rel.startswith("gui/"):
		return ASSETS / "textures" / rel
	return ASSETS / "textures" / rel


def write_json(path: Path, obj) -> None:
	path.parent.mkdir(parents=True, exist_ok=True)
	path.write_text(json.dumps(obj, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def gen_assets() -> None:
	GLOBE_TEX.mkdir(parents=True, exist_ok=True)
	for gid, tex_rel, craft, _en, _ru in GLOBES:
		src = resolve_src(tex_rel)
		if not src.exists():
			raise SystemExit(f"missing texture for {gid}: {src}")
		shutil.copy2(src, GLOBE_TEX / f"{gid}.png")

		particle = f"galacticube:block/globe/{gid}"
		bm = json.loads(json.dumps(BLOCK_MODEL))
		bm["textures"]["particle"] = particle
		write_json(ASSETS / f"models/block/globe_{gid}.json", bm)

		im = json.loads(json.dumps(ITEM_MODEL))
		im["textures"]["particle"] = particle
		write_json(ASSETS / f"models/item/globe_{gid}.json", im)

		write_json(ASSETS / f"blockstates/globe_{gid}.json", {
			"variants": {"": {"model": f"galacticube:block/globe_{gid}"}}
		})

		loot = json.loads(json.dumps(LOOT))
		loot["pools"][0]["entries"][0]["name"] = f"galacticube:globe_{gid}"
		write_json(DATA / f"loot_tables/blocks/globe_{gid}.json", loot)

		write_json(DATA / f"recipes/globe_{gid}.json", {
			"type": "minecraft:crafting_shapeless",
			"category": "misc",
			"ingredients": [
				{"item": "galacticube:rocket_metal"},
				{"item": craft},
			],
			"result": {"item": f"galacticube:globe_{gid}", "count": 1},
		})
		print("assets", gid)


def gen_java() -> None:
	lines = [
		"package ru.galacticube.content;",
		"",
		"import net.minecraft.block.AbstractBlock;",
		"import net.minecraft.block.Block;",
		"import net.minecraft.block.MapColor;",
		"import net.minecraft.block.enums.Instrument;",
		"import net.minecraft.sound.BlockSoundGroup;",
		"import ru.galacticube.GalacticubeMod;",
		"import ru.galacticube.content.blocks.PlanetGlobeBlock;",
		"",
		"import java.util.ArrayList;",
		"import java.util.List;",
		"",
		"/** All planet/moon desk globes. Registered via {@link #register()}. */",
		"public final class GCGlobes {",
		"\tprivate GCGlobes() {}",
		"",
		"\tprivate static AbstractBlock.Settings settings() {",
		"\t\treturn AbstractBlock.Settings.create()",
		"\t\t\t\t.mapColor(MapColor.IRON_GRAY)",
		"\t\t\t\t.instrument(Instrument.BASEDRUM)",
		"\t\t\t\t.strength(1.2f, 3.0f)",
		"\t\t\t\t.sounds(BlockSoundGroup.METAL)",
		"\t\t\t\t.nonOpaque();",
		"\t}",
		"",
		"\tprivate static final List<Block> ALL = new ArrayList<>();",
		"",
		"\tprivate static Block create(String id) {",
		"\t\tBlock block = new PlanetGlobeBlock(settings(), GalacticubeMod.id(\"textures/block/globe/\" + id + \".png\"));",
		"\t\tALL.add(block);",
		"\t\treturn block;",
		"\t}",
		"",
	]
	for gid, *_ in GLOBES:
		lines.append(f"\tpublic static final Block {field_name(gid)} = create(\"{gid}\");")
	lines += [
		"",
		"\t/** Every globe block, in registration order. */",
		"\tpublic static Block[] all() {",
		"\t\treturn ALL.toArray(Block[]::new);",
		"\t}",
		"",
		"\tpublic static void register() {",
	]
	for gid, *_ in GLOBES:
		lines.append(f"\t\tGCBlocks.registerBlock(\"globe_{gid}\", {field_name(gid)});")
	lines += [
		"\t}",
		"}",
		"",
	]
	JAVA.write_text("\n".join(lines), encoding="utf-8")
	print("wrote", JAVA)


def patch_lang() -> None:
	for lang_name, idx in (("en_us.json", 3), ("ru_ru.json", 4)):
		path = LANG / lang_name
		data = json.loads(path.read_text(encoding="utf-8"))
		for gid, _tex, _craft, en, ru in GLOBES:
			data[f"block.galacticube.globe_{gid}"] = en if idx == 3 else ru
		path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
		print("lang", lang_name)


def patch_advancements() -> None:
	"""Visit / system icons that correspond to a body -> globe item."""
	changed = 0
	for path in ADV.rglob("*.json"):
		data = json.loads(path.read_text(encoding="utf-8"))
		display = data.get("display")
		if not display or "icon" not in display:
			continue
		icon = display["icon"]
		item = icon.get("item", "")
		# Map visit_X advancement id to globe
		stem = path.stem
		body = None
		if stem.startswith("visit_"):
			body = stem[len("visit_"):]
		# Keep system_* using a representative globe if we can parse
		if body and any(g[0] == body for g in GLOBES):
			new_item = f"galacticube:globe_{body}"
			if item != new_item:
				icon["item"] = new_item
				path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
				changed += 1
	# Root exploration / galacticube root: earth / space helmet stay, but exploration root -> moon globe
	for rel, item in (
		("exploration/root.json", "galacticube:globe_moon"),
		("root.json", "galacticube:globe_earth"),
		("exploration/system_inner_sol.json", "galacticube:globe_mars"),
		("exploration/system_mars_family.json", "galacticube:globe_phobos"),
		("exploration/system_jovian.json", "galacticube:globe_io"),
		("exploration/system_saturnian.json", "galacticube:globe_titan"),
		("exploration/system_uranian.json", "galacticube:globe_miranda"),
		("exploration/system_neptunian.json", "galacticube:globe_triton"),
		("exploration/system_kuiper.json", "galacticube:globe_pluto"),
		("exploration/system_sol_complete.json", "galacticube:globe_earth"),
		("exploration/system_proxima.json", "galacticube:globe_proxima_b"),
		("exploration/system_alpha_centauri_a.json", "galacticube:globe_alpha_centauri_a_b"),
		("exploration/system_alpha_centauri_b.json", "galacticube:globe_alpha_centauri_b_b"),
		("exploration/system_barnard.json", "galacticube:globe_barnard_b"),
		("exploration/system_kepler_138.json", "galacticube:globe_kepler_138b"),
		("exploration/system_k2_18.json", "galacticube:globe_k2_18b"),
	):
		p = ADV / rel
		if not p.exists():
			continue
		data = json.loads(p.read_text(encoding="utf-8"))
		if data.get("display", {}).get("icon", {}).get("item") != item:
			data["display"]["icon"]["item"] = item
			p.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
			changed += 1
	print("advancement icons updated:", changed)


def main() -> None:
	gen_assets()
	gen_java()
	patch_lang()
	patch_advancements()
	print("done,", len(GLOBES), "globes")


if __name__ == "__main__":
	main()

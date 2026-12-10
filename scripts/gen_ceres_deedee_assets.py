#!/usr/bin/env python3
"""Generate Ceres/DeeDee item textures + block/item JSON for 2.0.9."""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/main/resources/assets/galacticube"
DATA = ROOT / "src/main/resources/data/galacticube"
ITEM_TEX = ASSETS / "textures/item"


def tint_item(src: Path, dst_name: str, shift: tuple[int, int, int]) -> None:
	im = Image.open(src).convert("RGBA")
	px = im.load()
	w, h = im.size
	out = Image.new("RGBA", (w, h))
	op = out.load()
	for y in range(h):
		for x in range(w):
			r, g, b, a = px[x, y]
			if a < 16:
				op[x, y] = (0, 0, 0, 0)
				continue
			op[x, y] = (
				max(0, min(255, r + shift[0])),
				max(0, min(255, g + shift[1])),
				max(0, min(255, b + shift[2])),
				a,
			)
	ITEM_TEX.mkdir(parents=True, exist_ok=True)
	out.save(ITEM_TEX / dst_name)
	print("item tex", dst_name)


def write(path: Path, text: str) -> None:
	path.parent.mkdir(parents=True, exist_ok=True)
	path.write_text(text, encoding="utf-8")
	print("wrote", path.relative_to(ROOT))


def main() -> None:
	src = ITEM_TEX / "nereid_rock_sample.png"
	if not src.exists():
		src = ITEM_TEX / "triton_frost_sample.png"
	tint_item(src, "ceres_salt_sample.png", (40, 35, 20))
	tint_item(src, "ceres_ice_core.png", (10, 30, 50))
	tint_item(src, "ceres_survey_log.png", (20, 10, -10))
	tint_item(src, "deedee_ice_sample.png", (-20, -10, 40))
	tint_item(src, "deedee_void_fragment.png", (-40, -50, -20))
	tint_item(src, "deedee_expedition_log.png", (-30, -40, -10))

	blocks = [
		"ceres_dust",
		"ceres_salt",
		"ceres_bricks",
		"ceres_salt_ore",
		"deedee_ice",
		"deedee_ridge",
		"deedee_crater_ice",
	]
	for b in blocks:
		write(
			ASSETS / "blockstates" / f"{b}.json",
			'{\n  "variants": {\n    "": { "model": "galacticube:block/%s" }\n  }\n}\n' % b,
		)
		write(
			ASSETS / "models" / "block" / f"{b}.json",
			'{\n  "parent": "minecraft:block/cube_all",\n  "textures": {\n    "all": "galacticube:block/%s"\n  }\n}\n' % b,
		)
		write(
			ASSETS / "models" / "item" / f"{b}.json",
			'{\n  "parent": "galacticube:block/%s"\n}\n' % b,
		)
		loot = DATA / "loot_tables" / "blocks" / f"{b}.json"
		if b == "ceres_salt_ore":
			write(
				loot,
				"""{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [
        {
          "type": "minecraft:alternatives",
          "children": [
            {
              "type": "minecraft:item",
              "name": "galacticube:ceres_salt_ore",
              "conditions": [
                {
                  "condition": "minecraft:match_tool",
                  "predicate": {
                    "enchantments": [
                      {
                        "enchantment": "minecraft:silk_touch",
                        "levels": { "min": 1 }
                      }
                    ]
                  }
                }
              ]
            },
            {
              "type": "minecraft:item",
              "name": "galacticube:ceres_salt_sample",
              "functions": [
                {
                  "function": "minecraft:apply_bonus",
                  "enchantment": "minecraft:fortune",
                  "formula": "minecraft:ore_drops"
                },
                { "function": "minecraft:explosion_decay" }
              ]
            }
          ]
        }
      ]
    }
  ]
}
""",
			)
		else:
			write(
				loot,
				"""{
  "type": "minecraft:block",
  "pools": [
    {
      "rolls": 1,
      "entries": [
        { "type": "minecraft:item", "name": "galacticube:%s" }
      ],
      "conditions": [
        { "condition": "minecraft:survives_explosion" }
      ]
    }
  ]
}
"""
				% b,
			)

	for it in (
		"ceres_salt_sample",
		"ceres_ice_core",
		"ceres_survey_log",
		"deedee_ice_sample",
		"deedee_void_fragment",
		"deedee_expedition_log",
	):
		write(
			ASSETS / "models" / "item" / f"{it}.json",
			'{\n  "parent": "minecraft:item/generated",\n  "textures": {\n    "layer0": "galacticube:item/%s"\n  }\n}\n' % it,
		)

	print("done")


if __name__ == "__main__":
	main()

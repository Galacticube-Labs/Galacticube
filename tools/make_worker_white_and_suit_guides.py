"""White worker skin + complex suit recipes + craft-guide PNGs."""
from PIL import Image, ImageDraw, ImageFont
import json, os

ROOT = r"d:\Galacticube"
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube")
DATA = os.path.join(ROOT, "src", "main", "resources", "data", "galacticube")
ENTITY = os.path.join(ASSETS, "textures", "entity")
ITEM = os.path.join(ASSETS, "textures", "item")
GUIDES = os.path.join(ASSETS, "textures", "gui", "craft_guides")
RECIPES = os.path.join(DATA, "recipes")
os.makedirs(GUIDES, exist_ok=True)
os.makedirs(ENTITY, exist_ok=True)


def white_worker():
	"""64x64 Steve layout — solid white body (suit is armor overlay)."""
	im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
	w = (245, 245, 248, 255)
	shade = (220, 220, 225, 255)
	# Head
	for box in [(8, 0, 16, 8), (16, 0, 24, 8), (0, 8, 8, 16), (8, 8, 16, 16), (16, 8, 24, 16), (24, 8, 32, 16)]:
		for y in range(box[1], box[3]):
			for x in range(box[0], box[2]):
				im.putpixel((x, y), w if (x + y) % 7 else shade)
	# Body + arms + legs (classic regions)
	regions = [
		(16, 16, 40, 32),  # body band
		(40, 16, 56, 32),  # right arm
		(0, 16, 16, 32),   # right leg
		(16, 48, 32, 64),  # left leg
		(32, 48, 48, 64),  # left arm
		(40, 48, 56, 64),
	]
	for x0, y0, x1, y1 in regions:
		for y in range(y0, y1):
			for x in range(x0, x1):
				im.putpixel((x, y), w)
	# tiny eyes so it's not a blank blob when undressed
	im.putpixel((10, 12), (40, 40, 50, 255))
	im.putpixel((13, 12), (40, 40, 50, 255))
	path = os.path.join(ENTITY, "space_worker.png")
	im.save(path)
	# remove outer layer dependency
	outer = os.path.join(ENTITY, "space_worker_outer.png")
	if os.path.exists(outer):
		os.remove(outer)
	print("white worker", path)


def write_recipe(name, pattern, key, result):
	data = {
		"type": "minecraft:crafting_shaped",
		"pattern": pattern,
		"key": {k: {"item": v} for k, v in key.items()},
		"result": {"item": result, "count": 1},
	}
	path = os.path.join(RECIPES, name + ".json")
	with open(path, "w", encoding="utf-8") as f:
		json.dump(data, f, indent=2)
		f.write("\n")


def complex_recipes():
	"""Specialized suits upgrade FROM cosmic pieces + rare materials (full 3x3)."""
	# One cosmic piece in the center, rare mats around (full 3x3).
	write_recipe("thermal_helmet",
		["TMT", "TCT", "TBT"],
		{"C": "galacticube:space_helmet", "T": "galacticube:titanium_ingot",
		 "M": "minecraft:magma_cream", "B": "galacticube:battery"},
		"galacticube:thermal_helmet")
	write_recipe("thermal_chestplate",
		["TMT", "TCT", "THT"],
		{"C": "galacticube:space_plate", "T": "galacticube:titanium_ingot",
		 "M": "minecraft:magma_block", "H": "minecraft:blaze_rod"},
		"galacticube:thermal_chestplate")
	write_recipe("thermal_leggings",
		["TTT", "MCM", "T T"],
		{"C": "galacticube:space_legs", "T": "galacticube:titanium_ingot", "M": "minecraft:magma_cream"},
		"galacticube:thermal_leggings")
	write_recipe("thermal_boots",
		["M M", "TCT", "TBT"],
		{"C": "galacticube:space_boots", "T": "galacticube:titanium_ingot",
		 "M": "minecraft:magma_cream", "B": "minecraft:blaze_powder"},
		"galacticube:thermal_boots")

	write_recipe("acid_helmet",
		["NON", "GCG", "NSN"],
		{"C": "galacticube:space_helmet", "N": "galacticube:nickel_ingot",
		 "O": "minecraft:obsidian", "G": "minecraft:glass", "S": "minecraft:slime_ball"},
		"galacticube:acid_helmet")
	write_recipe("acid_chestplate",
		["NON", "SCS", "N N"],
		{"C": "galacticube:space_plate", "N": "galacticube:nickel_ingot",
		 "S": "minecraft:slime_block", "O": "minecraft:obsidian"},
		"galacticube:acid_chestplate")
	write_recipe("acid_leggings",
		["NNN", "SCS", "N N"],
		{"C": "galacticube:space_legs", "N": "galacticube:nickel_ingot", "S": "minecraft:slime_ball"},
		"galacticube:acid_leggings")
	write_recipe("acid_boots",
		["S S", "NCN", "O O"],
		{"C": "galacticube:space_boots", "N": "galacticube:nickel_ingot",
		 "S": "minecraft:slime_ball", "O": "minecraft:obsidian"},
		"galacticube:acid_boots")

	write_recipe("cryo_helmet",
		["UIU", "BCB", "UIU"],
		{"C": "galacticube:space_helmet", "U": "galacticube:uranium_ingot",
		 "I": "minecraft:blue_ice", "B": "galacticube:battery"},
		"galacticube:cryo_helmet")
	write_recipe("cryo_chestplate",
		["U U", "ICI", "UBU"],
		{"C": "galacticube:space_plate", "U": "galacticube:uranium_ingot",
		 "I": "minecraft:blue_ice", "B": "galacticube:battery"},
		"galacticube:cryo_chestplate")
	write_recipe("cryo_leggings",
		["UIU", "UCU", "U U"],
		{"C": "galacticube:space_legs", "U": "galacticube:uranium_ingot", "I": "minecraft:packed_ice"},
		"galacticube:cryo_leggings")
	write_recipe("cryo_boots",
		["I I", "UCU", "B B"],
		{"C": "galacticube:space_boots", "U": "galacticube:uranium_ingot",
		 "I": "minecraft:blue_ice", "B": "galacticube:battery"},
		"galacticube:cryo_boots")

	write_recipe("flight_helmet",
		["LGL", "RCR", "LBL"],
		{"C": "galacticube:space_helmet", "L": "galacticube:lunar_iron_ingot",
		 "G": "minecraft:glass_pane", "B": "galacticube:battery", "R": "galacticube:rocket_fin"},
		"galacticube:flight_helmet")
	write_recipe("flight_chestplate",
		["L L", "ECE", "LBL"],
		{"C": "galacticube:space_plate", "L": "galacticube:lunar_iron_ingot",
		 "E": "galacticube:rocket_engine", "B": "galacticube:battery"},
		"galacticube:flight_chestplate")
	write_recipe("flight_leggings",
		["LTL", "LCL", "L L"],
		{"C": "galacticube:space_legs", "L": "galacticube:lunar_iron_ingot", "T": "galacticube:rocket_tank"},
		"galacticube:flight_leggings")
	write_recipe("flight_boots",
		["F F", "LCL", "B B"],
		{"C": "galacticube:space_boots", "L": "galacticube:lunar_iron_ingot",
		 "F": "galacticube:rocket_fin", "B": "galacticube:battery"},
		"galacticube:flight_boots")
	print("complex recipes written")


# ---- Craft guide images ----
ITEM_ALIASES = {
	"galacticube:space_helmet": "space_helmet.png",
	"galacticube:space_plate": "space_plate.png",
	"galacticube:space_legs": "space_legs.png",
	"galacticube:space_boots": "space_boots.png",
	"galacticube:thermal_helmet": "thermal_helmet.png",
	"galacticube:thermal_chestplate": "thermal_chestplate.png",
	"galacticube:thermal_leggings": "thermal_leggings.png",
	"galacticube:thermal_boots": "thermal_boots.png",
	"galacticube:acid_helmet": "acid_helmet.png",
	"galacticube:acid_chestplate": "acid_chestplate.png",
	"galacticube:acid_leggings": "acid_leggings.png",
	"galacticube:acid_boots": "acid_boots.png",
	"galacticube:cryo_helmet": "cryo_helmet.png",
	"galacticube:cryo_chestplate": "cryo_chestplate.png",
	"galacticube:cryo_leggings": "cryo_leggings.png",
	"galacticube:cryo_boots": "cryo_boots.png",
	"galacticube:flight_helmet": "flight_helmet.png",
	"galacticube:flight_chestplate": "flight_chestplate.png",
	"galacticube:flight_leggings": "flight_leggings.png",
	"galacticube:flight_boots": "flight_boots.png",
	"galacticube:battery": "battery.png",
	"galacticube:titanium_ingot": "titanium_ingot.png",
	"galacticube:nickel_ingot": "nickel_ingot.png",
	"galacticube:uranium_ingot": "uranium_ingot.png",
	"galacticube:lunar_iron_ingot": "lunar_iron_ingot.png",
	"galacticube:rocket_engine": "rocket_engine.png",
	"galacticube:rocket_fin": "rocket_fin.png",
	"galacticube:rocket_tank": "rocket_tank.png",
}

VANILLA_COLORS = {
	"minecraft:glass": (180, 220, 255),
	"minecraft:glass_pane": (180, 220, 255),
	"minecraft:iron_ingot": (200, 200, 210),
	"minecraft:magma_cream": (255, 140, 40),
	"minecraft:magma_block": (200, 60, 20),
	"minecraft:blaze_powder": (255, 200, 40),
	"minecraft:blaze_rod": (255, 180, 30),
	"minecraft:obsidian": (30, 10, 50),
	"minecraft:slime_ball": (100, 200, 60),
	"minecraft:slime_block": (80, 180, 50),
	"minecraft:blue_ice": (100, 180, 255),
	"minecraft:packed_ice": (140, 200, 255),
}


def load_icon(item_id, size=48):
	name = ITEM_ALIASES.get(item_id)
	if name:
		p = os.path.join(ITEM, name)
		if os.path.exists(p):
			im = Image.open(p).convert("RGBA").resize((size, size), Image.NEAREST)
			return im
	col = VANILLA_COLORS.get(item_id, (160, 160, 170))
	im = Image.new("RGBA", (size, size), (*col, 255))
	d = ImageDraw.Draw(im)
	d.rectangle([2, 2, size - 3, size - 3], outline=(40, 40, 50, 255))
	short = item_id.split(":")[-1][:6]
	d.text((4, size // 2 - 4), short, fill=(20, 20, 30, 255))
	return im


def draw_craft_card(title, pattern, key, result_id, out_path):
	W, H = 720, 420
	img = Image.new("RGBA", (W, H), (18, 22, 32, 255))
	d = ImageDraw.Draw(img)
	# panel
	d.rounded_rectangle([20, 20, W - 20, H - 20], radius=16, fill=(32, 40, 56, 255), outline=(80, 140, 200, 255), width=3)
	d.text((40, 36), title, fill=(230, 240, 255, 255))
	# grid
	cell, gap, ox, oy = 64, 10, 60, 90
	for r in range(3):
		for c in range(3):
			x = ox + c * (cell + gap)
			y = oy + r * (cell + gap)
			d.rounded_rectangle([x, y, x + cell, y + cell], radius=8, fill=(22, 28, 40, 255), outline=(70, 90, 120, 255), width=2)
			ch = pattern[r][c] if r < len(pattern) and c < len(pattern[r]) else " "
			if ch != " " and ch in key:
				icon = load_icon(key[ch], 48)
				img.paste(icon, (x + 8, y + 8), icon)
	# arrow
	ax = ox + 3 * (cell + gap) + 20
	ay = oy + cell + gap // 2 + 10
	d.polygon([(ax, ay), (ax + 40, ay + 20), (ax, ay + 40)], fill=(100, 180, 255, 255))
	# result
	rx, ry = ax + 70, oy + cell
	d.rounded_rectangle([rx, ry, rx + 80, ry + 80], radius=10, fill=(22, 28, 40, 255), outline=(120, 200, 255, 255), width=3)
	res = load_icon(result_id, 64)
	img.paste(res, (rx + 8, ry + 8), res)
	# legend
	ly = oy + 3 * (cell + gap) + 20
	d.text((40, ly), "Upgrade: cosmic suit piece + rare materials (crafting table 3x3)", fill=(160, 180, 210, 255))
	img.save(out_path)
	print("guide", out_path)


def craft_guides():
	guides = [
		("Cosmic Suit Helmet (tier 1)",
		 ["GGG", "GIG", "   "],
		 {"G": "minecraft:glass", "I": "minecraft:iron_ingot"},
		 "galacticube:space_helmet", "guide_cosmic_helmet.png"),
		("Cosmic Suit Chestplate (tier 1)",
		 ["I I", "III", "III"],
		 {"I": "minecraft:iron_ingot"},
		 "galacticube:space_plate", "guide_cosmic_chestplate.png"),
		("Thermal Helmet",
		 ["TMT", "TCT", "TBT"],
		 {"C": "galacticube:space_helmet", "T": "galacticube:titanium_ingot",
		  "M": "minecraft:magma_cream", "B": "galacticube:battery"},
		 "galacticube:thermal_helmet", "guide_thermal_helmet.png"),
		("Thermal Chestplate",
		 ["TMT", "TCT", "THT"],
		 {"C": "galacticube:space_plate", "T": "galacticube:titanium_ingot",
		  "M": "minecraft:magma_block", "H": "minecraft:blaze_rod"},
		 "galacticube:thermal_chestplate", "guide_thermal_chestplate.png"),
		("Acid Helmet",
		 ["NON", "GCG", "NSN"],
		 {"C": "galacticube:space_helmet", "N": "galacticube:nickel_ingot",
		  "O": "minecraft:obsidian", "G": "minecraft:glass", "S": "minecraft:slime_ball"},
		 "galacticube:acid_helmet", "guide_acid_helmet.png"),
		("Acid Chestplate",
		 ["NON", "SCS", "N N"],
		 {"C": "galacticube:space_plate", "N": "galacticube:nickel_ingot",
		  "S": "minecraft:slime_block", "O": "minecraft:obsidian"},
		 "galacticube:acid_chestplate", "guide_acid_chestplate.png"),
		("Cryo Helmet",
		 ["UIU", "BCB", "UIU"],
		 {"C": "galacticube:space_helmet", "U": "galacticube:uranium_ingot",
		  "I": "minecraft:blue_ice", "B": "galacticube:battery"},
		 "galacticube:cryo_helmet", "guide_cryo_helmet.png"),
		("Cryo Chestplate",
		 ["U U", "ICI", "UBU"],
		 {"C": "galacticube:space_plate", "U": "galacticube:uranium_ingot",
		  "I": "minecraft:blue_ice", "B": "galacticube:battery"},
		 "galacticube:cryo_chestplate", "guide_cryo_chestplate.png"),
		("Flight Helmet",
		 ["LGL", "RCR", "LBL"],
		 {"C": "galacticube:space_helmet", "L": "galacticube:lunar_iron_ingot",
		  "G": "minecraft:glass_pane", "B": "galacticube:battery", "R": "galacticube:rocket_fin"},
		 "galacticube:flight_helmet", "guide_flight_helmet.png"),
		("Flight Chestplate (jetpack)",
		 ["L L", "ECE", "LBL"],
		 {"C": "galacticube:space_plate", "L": "galacticube:lunar_iron_ingot",
		  "E": "galacticube:rocket_engine", "B": "galacticube:battery"},
		 "galacticube:flight_chestplate", "guide_flight_chestplate.png"),
	]
	# overview collage
	for title, pattern, key, result, fname in guides:
		draw_craft_card(title, pattern, key, result, os.path.join(GUIDES, fname))

	# one big overview
	overview = Image.new("RGBA", (1480, 900), (12, 16, 24, 255))
	od = ImageDraw.Draw(overview)
	od.text((40, 24), "Galacticube — EVA Suit Crafting Guide", fill=(220, 235, 255, 255))
	files = [g[4] for g in guides[:6]]
	for i, fn in enumerate(files):
		p = os.path.join(GUIDES, fn)
		if not os.path.exists(p):
			continue
		tile = Image.open(p).convert("RGBA").resize((700, 400), Image.NEAREST)
		x = 30 + (i % 2) * 720
		y = 60 + (i // 2) * 270
		overview.paste(tile.resize((700, 250), Image.NEAREST), (x, y))
	overview.save(os.path.join(GUIDES, "guide_suits_overview.png"))
	# also copy overview to project docs-friendly path
	docs = os.path.join(ROOT, "docs", "craft_guides")
	os.makedirs(docs, exist_ok=True)
	for fn in os.listdir(GUIDES):
		if fn.endswith(".png"):
			src = os.path.join(GUIDES, fn)
			Image.open(src).save(os.path.join(docs, fn))
	print("guides in", GUIDES, "and", docs)


if __name__ == "__main__":
	white_worker()
	complex_recipes()
	craft_guides()

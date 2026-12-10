#!/usr/bin/env python3
import json
from pathlib import Path

ADV = Path(r"d:\Galacticube\src\main\resources\data\galacticube\advancements")
BLOCKS = Path(r"d:\Galacticube\src\main\java\ru\galacticube\content\GCBlocks.java").read_text(encoding="utf-8")

fixes = {
	"exploration/visit_asteroid_belt.json": "galacticube:asteroid_stone",
	"exploration/visit_k2v_c.json": "galacticube:k2v_c_regolith",
	"exploration/visit_k2v_d_e.json": "galacticube:k2v_d_e_ice",
}

for rel, icon in list(fixes.items()):
	short = icon.split(":", 1)[1]
	needle = f'"{short}"'
	if needle not in BLOCKS:
		print("MISSING", short, "- skip")
		del fixes[rel]
	else:
		print("ok", short)

for rel, icon in fixes.items():
	path = ADV / rel
	data = json.loads(path.read_text(encoding="utf-8"))
	data["display"]["icon"]["item"] = icon
	path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

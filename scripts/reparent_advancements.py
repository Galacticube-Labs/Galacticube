#!/usr/bin/env python3
"""Rebuild advancement parent links into a proper branching tree."""
from __future__ import annotations

import json
from collections import defaultdict
from pathlib import Path

ADV = Path(r"d:\Galacticube\src\main\resources\data\galacticube\advancements")

# Relative path (no .json) -> parent id
PARENTS: dict[str, str] = {
	# Earth neighborhood
	"exploration/visit_moon": "galacticube:exploration/root",
	"exploration/visit_earth_orbit": "galacticube:exploration/visit_moon",
	"exploration/visit_mercury": "galacticube:exploration/visit_moon",
	"exploration/visit_venus": "galacticube:exploration/visit_moon",
	"exploration/visit_mars": "galacticube:exploration/visit_moon",
	"exploration/system_inner_sol": "galacticube:exploration/visit_mars",
	# Mars family
	"exploration/visit_phobos": "galacticube:exploration/visit_mars",
	"exploration/visit_deimos": "galacticube:exploration/visit_mars",
	"exploration/system_mars_family": "galacticube:exploration/visit_deimos",
	# Belt
	"exploration/visit_asteroid_belt": "galacticube:exploration/visit_mars",
	"exploration/visit_ceres": "galacticube:exploration/visit_asteroid_belt",
	# Jupiter
	"exploration/visit_io": "galacticube:exploration/visit_asteroid_belt",
	"exploration/visit_europa": "galacticube:exploration/visit_io",
	"exploration/visit_ganymede": "galacticube:exploration/visit_io",
	"exploration/visit_callisto": "galacticube:exploration/visit_io",
	"exploration/system_jovian": "galacticube:exploration/visit_callisto",
	# Saturn
	"exploration/visit_saturn_rings": "galacticube:exploration/system_jovian",
	"exploration/visit_titan": "galacticube:exploration/visit_saturn_rings",
	"exploration/visit_enceladus": "galacticube:exploration/visit_saturn_rings",
	"exploration/visit_rhea": "galacticube:exploration/visit_saturn_rings",
	"exploration/visit_iapetus": "galacticube:exploration/visit_saturn_rings",
	"exploration/system_saturnian": "galacticube:exploration/visit_iapetus",
	# Uranus
	"exploration/visit_miranda": "galacticube:exploration/system_saturnian",
	"exploration/visit_ariel": "galacticube:exploration/visit_miranda",
	"exploration/visit_umbriel": "galacticube:exploration/visit_miranda",
	"exploration/visit_titania": "galacticube:exploration/visit_miranda",
	"exploration/visit_oberon": "galacticube:exploration/visit_miranda",
	"exploration/system_uranian": "galacticube:exploration/visit_oberon",
	# Neptune
	"exploration/visit_triton": "galacticube:exploration/system_uranian",
	"exploration/visit_nereid": "galacticube:exploration/visit_triton",
	"exploration/system_neptunian": "galacticube:exploration/visit_nereid",
	# Kuiper
	"exploration/visit_pluto": "galacticube:exploration/system_neptunian",
	"exploration/visit_deedee": "galacticube:exploration/visit_pluto",
	"exploration/system_kuiper": "galacticube:exploration/visit_deedee",
	"exploration/system_sol_complete": "galacticube:exploration/system_kuiper",
	# Exoplanets from Sol complete
	"exploration/visit_proxima_b": "galacticube:exploration/system_sol_complete",
	"exploration/visit_proxima_c": "galacticube:exploration/visit_proxima_b",
	"exploration/visit_proxima_d": "galacticube:exploration/visit_proxima_b",
	"exploration/system_proxima": "galacticube:exploration/visit_proxima_d",
	"exploration/visit_alpha_centauri_a_b": "galacticube:exploration/system_sol_complete",
	"exploration/visit_alpha_centauri_a_c": "galacticube:exploration/visit_alpha_centauri_a_b",
	"exploration/visit_alpha_centauri_a_d": "galacticube:exploration/visit_alpha_centauri_a_b",
	"exploration/system_alpha_centauri_a": "galacticube:exploration/visit_alpha_centauri_a_d",
	"exploration/visit_alpha_centauri_b_b": "galacticube:exploration/system_alpha_centauri_a",
	"exploration/visit_alpha_centauri_b_c": "galacticube:exploration/visit_alpha_centauri_b_b",
	"exploration/system_alpha_centauri_b": "galacticube:exploration/visit_alpha_centauri_b_c",
	"exploration/visit_barnard_b": "galacticube:exploration/system_sol_complete",
	"exploration/visit_barnard_c": "galacticube:exploration/visit_barnard_b",
	"exploration/visit_barnard_d": "galacticube:exploration/visit_barnard_b",
	"exploration/system_barnard": "galacticube:exploration/visit_barnard_d",
	"exploration/visit_kepler_22b": "galacticube:exploration/system_sol_complete",
	"exploration/visit_kepler_138b": "galacticube:exploration/visit_kepler_22b",
	"exploration/visit_kepler_138c": "galacticube:exploration/visit_kepler_138b",
	"exploration/visit_kepler_138d": "galacticube:exploration/visit_kepler_138b",
	"exploration/system_kepler_138": "galacticube:exploration/visit_kepler_138d",
	"exploration/visit_k2_18b": "galacticube:exploration/system_sol_complete",
	"exploration/visit_k2_18c": "galacticube:exploration/visit_k2_18b",
	"exploration/system_k2_18": "galacticube:exploration/visit_k2_18c",
	"exploration/visit_gj_1214b": "galacticube:exploration/system_k2_18",
	"exploration/visit_toi_1452b": "galacticube:exploration/visit_gj_1214b",
	"exploration/visit_k2v_b": "galacticube:exploration/system_sol_complete",
	"exploration/visit_k2v_c": "galacticube:exploration/visit_k2v_b",
	"exploration/visit_k2v_d_e": "galacticube:exploration/visit_k2v_b",
	# Tools
	"tools/any_tool": "galacticube:tools/root",
	"tools/lunar_iron": "galacticube:tools/any_tool",
	"tools/mars_iron": "galacticube:tools/any_tool",
	"tools/titanium": "galacticube:tools/any_tool",
	"tools/nickel": "galacticube:tools/any_tool",
	"tools/uranium": "galacticube:tools/any_tool",
}


def main() -> None:
	changed = 0
	missing: list[str] = []
	for rel, parent in PARENTS.items():
		path = ADV / f"{rel}.json"
		if not path.exists():
			missing.append(rel)
			continue
		data = json.loads(path.read_text(encoding="utf-8"))
		if data.get("parent") != parent:
			data["parent"] = parent
			path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
			changed += 1

	print(f"updated parents: {changed}")
	if missing:
		print("missing:", missing)

	children: dict[str | None, list[str]] = defaultdict(list)
	for path in ADV.rglob("*.json"):
		data = json.loads(path.read_text(encoding="utf-8"))
		rel = str(path.relative_to(ADV)).replace("\\", "/").replace(".json", "")
		children[data.get("parent")].append(rel)

	print("exploration/root ->", sorted(children.get("galacticube:exploration/root", [])))
	print("visit_moon ->", sorted(children.get("galacticube:exploration/visit_moon", [])))
	print("visit_mars ->", sorted(children.get("galacticube:exploration/visit_mars", [])))
	print("system_sol_complete ->", sorted(children.get("galacticube:exploration/system_sol_complete", [])))
	print("tools/any_tool ->", sorted(children.get("galacticube:tools/any_tool", [])))


if __name__ == "__main__":
	main()

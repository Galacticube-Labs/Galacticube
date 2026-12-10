#!/usr/bin/env python3
"""Nickel & uranium ores require diamond pickaxe; titanium stays iron; iron stays stone."""
from __future__ import annotations

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/data/minecraft/tags/blocks"


def load(name: str) -> dict:
	path = ROOT / name
	if path.exists():
		return json.loads(path.read_text(encoding="utf-8"))
	return {"replace": False, "values": []}


def save(name: str, data: dict) -> None:
	path = ROOT / name
	path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
	print(f"wrote {path.relative_to(ROOT.parent.parent.parent.parent)} ({len(data['values'])} entries)")


def main() -> None:
	stone = load("needs_stone_tool.json")
	iron = load("needs_iron_tool.json")
	diamond = load("needs_diamond_tool.json")

	all_vals = set(stone.get("values", [])) | set(iron.get("values", [])) | set(diamond.get("values", []))

	def is_nickel(s: str) -> bool:
		return "nickel_ore" in s

	def is_uranium(s: str) -> bool:
		return "uranium_ore" in s

	diamond_vals = sorted(v for v in all_vals if is_nickel(v) or is_uranium(v))
	for g in ("galacticube:nickel_ore", "galacticube:uranium_ore"):
		if g not in diamond_vals:
			diamond_vals.append(g)
	diamond_vals = sorted(set(diamond_vals))

	stone["values"] = sorted(v for v in stone.get("values", []) if not is_nickel(v) and not is_uranium(v))
	iron["values"] = sorted(v for v in iron.get("values", []) if not is_nickel(v) and not is_uranium(v))
	diamond["replace"] = False
	diamond["values"] = diamond_vals

	save("needs_stone_tool.json", stone)
	save("needs_iron_tool.json", iron)
	save("needs_diamond_tool.json", diamond)


if __name__ == "__main__":
	main()

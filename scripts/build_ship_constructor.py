#!/usr/bin/env python3
"""
Build the ORIGINAL Ship Constructor model JSON from a compact element list.
Concept (like a real ship assembler): flared housing + big front MONITOR +
central holographic ROCKET + articulated ROBOTIC ARMS (tentacles) with elbows
and claws reaching in to assemble it. Original geometry; our own cyan-metal atlas.
"""

import json

OUT = "src/main/resources/assets/galacticube/models/block/ship_constructor.json"

# region -> uv (texture_size 64 => uv unit = 4px; 4x2 grid of 16px cells)
UV = {
	"M": [0, 0, 4, 4],    # metal
	"G": [4, 0, 8, 4],    # grate
	"D": [8, 0, 12, 4],   # dark trim
	"Y": [12, 0, 16, 4],  # hazard
	"S": [0, 4, 4, 8],    # screen
	"P": [4, 4, 8, 8],    # emitter pad
	"H": [8, 4, 12, 8],   # hologram
}

FACENAMES = ["north", "east", "south", "west", "up", "down"]


def box(name, f, t, tex="M", rot=None, ov=None):
	ov = ov or {}
	faces = {}
	for fn in FACENAMES:
		region = ov.get(fn, tex)
		faces[fn] = {"uv": UV[region], "texture": "#0"}
	el = {"name": name, "from": f, "to": t, "faces": faces}
	if rot:
		el["rotation"] = {"angle": rot[0], "axis": rot[1], "origin": rot[2]}
	return el


def main():
	E = []
	A = E.append

	# ---- FULL-BLOCK housing (fills the whole 16^3 cube, like Ad Astra) ----
	A(box("plinth", [0, 0, 0], [16, 2, 16], "D"))
	A(box("base", [1, 2, 1], [15, 15, 15], "M"))
	A(box("collar", [0, 15, 0], [16, 18, 16], "M"))          # wide overhanging top
	A(box("deck", [1, 18, 1], [15, 19, 15], "G"))            # inset work deck

	# ---- big front monitor on top of the body ----
	A(box("monitor", [2, 19, 1], [14, 30, 3.5], "M",
		  rot=[-22.5, "x", [8, 19, 2]], ov={"north": "S", "up": "D"}))
	A(box("monitor_hood", [2, 29.5, 1.3], [14, 31.5, 3.0], "D",
		  rot=[-22.5, "x", [8, 19, 2]]))

	# ---- central lit work platform (no ship shown; arms do the work) ----
	A(box("pad", [5, 19, 5], [11, 20, 11], "M", ov={"up": "P"}))
	A(box("pad_core", [7, 20, 7], [9, 20.6, 9], "H"))

	# ============================================================
	# Three big articulated ARMS, claws splayed FAR OUTSIDE the cube.
	# Each: shoulder -> upper bone (rises/out) -> elbow -> forearm (out) -> claw
	# ============================================================

	# ---- RIGHT arm -> sweeps up and far to +X (well past x=16)
	A(box("r_shoulder", [12, 18, 6.5], [16, 22, 9.5], "D"))
	A(box("r_upper", [14, 20.5, 7], [16, 31, 9], "M", rot=[-45, "z", [15, 21, 8]]))
	A(box("r_elbow", [21.1, 26.4, 6.6], [23.9, 29.2, 9.4], "D"))
	A(box("r_fore", [22.5, 27, 7], [30, 29, 9], "M", rot=[-22.5, "z", [23, 28, 8]]))
	A(box("r_claw_a", [28.4, 26, 7.1], [30.8, 27.9, 7.9], "D"))
	A(box("r_claw_b", [28.4, 28.3, 7.1], [30.8, 30.2, 7.9], "D"))
	A(box("r_claw_c", [28.4, 26, 8.1], [30.8, 27.9, 8.9], "D"))
	A(box("r_claw_d", [28.4, 28.3, 8.1], [30.8, 30.2, 8.9], "D"))

	# ---- LEFT arm -> sweeps up and far to -X (well past x=0)
	A(box("l_shoulder", [0, 18, 6.5], [4, 22, 9.5], "D"))
	A(box("l_upper", [0, 20.5, 7], [2, 31, 9], "M", rot=[45, "z", [1, 21, 8]]))
	A(box("l_elbow", [-7.9, 26.4, 6.6], [-5.1, 29.2, 9.4], "D"))
	A(box("l_fore", [-14, 27, 7], [-6.5, 29, 9], "M", rot=[22.5, "z", [-7, 28, 8]]))
	A(box("l_claw_a", [-14.8, 26, 7.1], [-12.4, 27.9, 7.9], "D"))
	A(box("l_claw_b", [-14.8, 28.3, 7.1], [-12.4, 30.2, 7.9], "D"))
	A(box("l_claw_c", [-14.8, 26, 8.1], [-12.4, 27.9, 8.9], "D"))
	A(box("l_claw_d", [-14.8, 28.3, 8.1], [-12.4, 30.2, 8.9], "D"))

	# ---- BACK arm -> rises tall and reaches up/back (well past z=16)
	A(box("b_shoulder", [6.5, 18, 12], [9.5, 22, 16], "D"))
	A(box("b_upper", [7, 21, 13], [9, 31, 15], "M", rot=[45, "x", [8, 21, 14]]))
	A(box("b_elbow", [6.6, 28, 19.4], [9.4, 30.8, 22.2], "D"))
	A(box("b_fore", [7, 29, 20], [9, 31, 27], "M", rot=[22.5, "x", [8, 30, 21]]))
	A(box("b_claw_a", [7.1, 28, 26], [7.9, 29.9, 28.4], "D"))
	A(box("b_claw_b", [8.1, 28, 26], [8.9, 29.9, 28.4], "D"))

	model = {
		"credit": "Original Galacticube model + texture (robotic ship assembler, not derived from other mods)",
		"parent": "block/block",
		"texture_size": [64, 64],
		"textures": {"0": "galacticube:block/ship_constructor", "particle": "galacticube:block/ship_constructor"},
		"elements": E,
		"display": {
			"thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.2, 0.2, 0.2]},
			"thirdperson_lefthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.2, 0.2, 0.2]},
			"firstperson_righthand": {"rotation": [0, 45, 0], "scale": [0.22, 0.22, 0.22]},
			"firstperson_lefthand": {"rotation": [0, 225, 0], "scale": [0.22, 0.22, 0.22]},
			"ground": {"translation": [0, 3, 0], "scale": [0.14, 0.14, 0.14]},
			"gui": {"rotation": [30, 135, 0], "translation": [0, -4, 0], "scale": [0.22, 0.22, 0.22]},
			"fixed": {"scale": [0.3, 0.3, 0.3]},
		},
	}
	with open(OUT, "w", encoding="utf-8") as f:
		json.dump(model, f, indent="\t")
	print("Wrote", OUT, "elements:", len(E))


if __name__ == "__main__":
	main()

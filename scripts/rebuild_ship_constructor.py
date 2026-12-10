#!/usr/bin/env python3
"""
Ship Constructor — Blockbench quality matching Ad Astra NASA Workbench silhouette.

Geometry: proven NASA-workbench layout (cube + 4 tilted bays + 3 arms + screen).
Textures: ORIGINAL 64×64 Galacticube atlas (gunmetal + cyan + cube mark).
           No Ad Astra pixels are copied.
"""
from __future__ import annotations

import json
import shutil
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
TEX = ROOT / "src/main/resources/assets/galacticube/textures/block/ship_constructor.png"
MODEL = ROOT / "src/main/resources/assets/galacticube/models/block/ship_constructor.json"
AA_MODEL = ROOT / ".tmp_adastra/nasa_workbench_ref/nasa_workbench.json"

# Galacticube palette (NOT Ad Astra orange)
MD = (32, 36, 48)
MM = (58, 66, 82)
ML = (98, 112, 132)
MH = (150, 168, 190)
DK = (18, 20, 28)
CYAN = (56, 210, 235)
CYAN_DK = (24, 90, 120)
CYAN_HI = (190, 248, 255)
ACCENT = (80, 200, 160)  # teal accent instead of AA copper
HAZ = (220, 170, 40)


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def lerp(a, b, t):
	t = max(0.0, min(1.0, t))
	return tuple(clamp(a[i] + (b[i] - a[i]) * t) for i in range(3))


def grain(x, y, amp=6, salt=0):
	h = (x * 92821 + y * 68917 + x * y * 733 + salt * 40503) & 0xFFFF
	return (h % (2 * amp + 1)) - amp


def metal(t):
	if t < 0.45:
		return lerp(MD, MM, t / 0.45)
	if t < 0.78:
		return lerp(MM, ML, (t - 0.45) / 0.33)
	return lerp(ML, MH, (t - 0.78) / 0.22)


def paint_rect(px, x0, y0, x1, y1, fn):
	for y in range(y0, y1):
		for x in range(x0, x1):
			px[x, y] = (*fn(x - x0, y - y0, x1 - x0, y1 - y0), 255)


def paint_atlas() -> None:
	"""Paint atlas regions that match AA UV layout (same zones, original art)."""
	img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
	px = img.load()

	# --- side panel 16×16 @ (0,0) UV[0,0,4,4] ---
	def side(lx, ly, w, h):
		t = 0.38 + grain(lx, ly, 7, 1) / 140.0
		# bevel frame
		if lx < 1 or ly < 1:
			t = 0.72
		if lx > w - 2 or ly > h - 2:
			t = 0.22
		# inner panel
		if 2 <= lx <= 13 and 2 <= ly <= 13:
			t = 0.42 + grain(lx, ly, 4, 2) / 160.0
			if lx in (2, 13) or ly in (2, 13):
				t *= 0.7
		# rivets
		if (lx, ly) in ((3, 3), (12, 3), (3, 12), (12, 12)):
			return MH
		# tiny cyan LED
		if (lx, ly) == (8, 8):
			return CYAN
		return metal(t)

	paint_rect(px, 0, 0, 16, 16, side)

	# --- top 16×16 @ (16,0) UV[4,0,8,4] ---
	def top(lx, ly, w, h):
		t = 0.55 + grain(lx, ly, 5, 3) / 150.0
		c = metal(t)
		# recessed work surface
		if 2 <= lx <= 13 and 2 <= ly <= 13:
			c = lerp(DK, MM, 0.35)
		if 4 <= lx <= 11 and 4 <= ly <= 11:
			c = lerp(CYAN_DK, DK, 0.4)
		# Galacticube hollow cube (not AA astronaut)
		cube = {
			(6, 5), (7, 5), (8, 5), (9, 5),
			(6, 6), (9, 6),
			(6, 7), (9, 7),
			(6, 8), (7, 8), (8, 8), (9, 8),
			(7, 9), (8, 9),
		}
		if (lx, ly) in cube:
			c = CYAN_HI
		if lx in (0, 15) or ly in (0, 15):
			c = MH
		return c

	paint_rect(px, 16, 0, 32, 16, top)

	# --- bottom 16×16 @ (0,32) UV[0,8,4,12] ---
	def bottom(lx, ly, w, h):
		t = 0.18 + grain(lx, ly, 4, 4) / 130.0
		# cross reinforcement
		if abs(lx - 7.5) < 1.2 or abs(ly - 7.5) < 1.2:
			t = 0.35
		if lx in (0, 15) or ly in (0, 15):
			t = 0.45
		return metal(t)

	paint_rect(px, 0, 32, 16, 48, bottom)

	# --- angled bay face 8×16 @ (0,16) UV[0,4,2,8] ---
	def bay_face(lx, ly, w, h):
		t = 0.40 + grain(lx, ly, 5, 5) / 150.0
		c = metal(t)
		# horizontal vents
		if ly % 3 == 1 and 1 <= lx <= 6:
			c = DK
		if ly % 3 == 2 and 1 <= lx <= 6:
			c = lerp(CYAN_DK, DK, 0.5)
		# status bar
		if 13 <= ly <= 14 and 1 <= lx <= 6:
			c = CYAN if lx < 4 else ACCENT
		if lx in (0, 7) or ly in (0, 15):
			c = lerp(c, MH, 0.3)
		return c

	paint_rect(px, 0, 16, 8, 32, bay_face)

	# --- angled bay side ~7×16 @ (8,16) UV[2,4,3.75,8] ---
	def bay_side(lx, ly, w, h):
		t = 0.35 + grain(lx, ly, 5, 6) / 140.0
		if lx < 1:
			t = 0.6
		if lx > w - 2:
			t = 0.2
		return metal(t)

	paint_rect(px, 8, 16, 15, 32, bay_side)

	# --- angled bay top ~8×7 @ (15,16) UV[3.75,4,5.75,5.75] ---
	def bay_top(lx, ly, w, h):
		t = 0.50 + grain(lx, ly, 4, 7) / 150.0
		c = metal(t)
		if 2 <= lx <= 5 and 2 <= ly <= 4:
			c = CYAN_DK
		return c

	paint_rect(px, 15, 16, 23, 23, bay_top)

	# --- arm bone 2×11 @ (23,16) UV[5.75,4,6.25,6.75] ---
	def arm_bone(lx, ly, w, h):
		t = 0.45 + grain(lx, ly, 3, 8) / 120.0
		if lx == 0:
			t = 0.65
		return metal(t)

	paint_rect(px, 23, 16, 25, 27, arm_bone)

	# --- screen 12×8 @ (32,0) UV[8,0,11,2] ---
	def screen(lx, ly, w, h):
		if lx < 1 or ly < 1 or lx > w - 2 or ly > h - 2:
			return ML
		# display
		c = DK
		# scanlines / UI bars
		if ly in (2, 3) and 2 <= lx <= 9:
			c = MM
		if ly in (4, 5) and 2 <= lx <= 7:
			c = CYAN_DK
		if ly == 5 and 3 <= lx <= 6:
			c = CYAN
		# cube icon on screen
		if (lx, ly) in {(3, 2), (4, 2), (3, 3), (4, 3)}:
			c = CYAN_HI
		return c

	paint_rect(px, 32, 0, 44, 8, screen)
	# screen edge strips UV[11,0,11.5,2] and [11.5,0,14.5,2]
	paint_rect(px, 44, 0, 46, 8, lambda lx, ly, w, h: ML if lx < 1 else MD)
	paint_rect(px, 46, 0, 58, 8, lambda lx, ly, w, h: metal(0.3 + grain(lx, ly, 3, 9) / 160.0))
	# screen top/bottom UV[8,2,11,2.5]
	paint_rect(px, 32, 8, 44, 10, lambda lx, ly, w, h: MM)
	paint_rect(px, 44, 8, 56, 10, lambda lx, ly, w, h: MD)

	# --- joint / tool details (AA UV islands ~[8..13, 2.5..5.25]) ---
	# elbow metal 3×3 @ (32,10) UV[8,2.5,8.75,3.25]
	paint_rect(px, 32, 10, 35, 13, lambda lx, ly, w, h: metal(0.55 + grain(lx, ly, 2, 10) / 100.0))
	# screwdriver body UV[9,2.5,10,3.25] @ (36,10)
	paint_rect(px, 36, 10, 40, 13, lambda lx, ly, w, h: lerp(ACCENT, MH, 0.3) if ly == 1 else ACCENT)
	# tip UV[10.25,2.5,11.25,2.75] @ (41,10)
	paint_rect(px, 41, 10, 45, 11, lambda lx, ly, w, h: CYAN_HI)
	# back cap UV[11.5,2.5,12.25,3.25] @ (46,10)
	paint_rect(px, 46, 10, 49, 13, lambda lx, ly, w, h: metal(0.4))
	# joint dark UV[8,3.5,8.75,4.25] @ (32,14)
	paint_rect(px, 32, 14, 35, 17, lambda lx, ly, w, h: metal(0.25))
	# claw mid UV[9.25,3.5,10,4.25] @ (37,14)
	paint_rect(px, 37, 14, 40, 17, lambda lx, ly, w, h: metal(0.5))
	# lantern face UV[11.75,3.5,13,4.75] — sensor pad with cube @ (47,14)
	def sensor(lx, ly, w, h):
		c = DK
		if 1 <= lx <= 3 and 1 <= ly <= 3:
			c = CYAN
		if (lx, ly) == (2, 2):
			c = CYAN_HI
		return c

	paint_rect(px, 47, 14, 52, 19, sensor)
	# claw plate UV[7.75,4.5,9,5.25] @ (31,18)
	paint_rect(px, 31, 18, 36, 21, lambda lx, ly, w, h: metal(0.48))
	paint_rect(px, 30, 18, 31, 21, lambda lx, ly, w, h: metal(0.35))
	paint_rect(px, 31, 21, 36, 22, lambda lx, ly, w, h: metal(0.3))
	paint_rect(px, 31, 23, 36, 26, lambda lx, ly, w, h: metal(0.42))
	# tool glow strip UV[10.25,3.5,11.5,4.75] @ (41,14)
	paint_rect(px, 41, 14, 46, 19, lambda lx, ly, w, h: CYAN if (lx + ly) % 2 == 0 else CYAN_DK)
	paint_rect(px, 41, 19, 46, 20, lambda lx, ly, w, h: ACCENT)
	# joint alt UV[9.25,4.5,10,5.25] @ (37,18)
	paint_rect(px, 37, 18, 40, 21, lambda lx, ly, w, h: metal(0.6))
	# hazard micro accent on unused corner
	for i in range(4):
		for j in range(4):
			px[60 + i, 60 + j] = (*((HAZ if (i + j) % 2 == 0 else DK)), 255)

	TEX.parent.mkdir(parents=True, exist_ok=True)
	img.save(TEX)
	print("wrote", TEX.relative_to(ROOT))


def build_model() -> None:
	"""Use AA workbench geometry (quality bar) with Galacticube texture + credit."""
	data = json.loads(AA_MODEL.read_text(encoding="utf-8"))
	data["credit"] = (
		"Geometry layout: NASA-workbench archetype (Ad Astra–class proportions). "
		"Textures: original Galacticube gunmetal/cyan atlas — not Ad Astra art."
	)
	data["textures"] = {
		"0": "galacticube:block/ship_constructor",
		"particle": "galacticube:block/ship_constructor",
	}
	# Keep display transforms from AA — they frame the large model correctly in GUI
	MODEL.parent.mkdir(parents=True, exist_ok=True)
	MODEL.write_text(json.dumps(data, indent="\t", ensure_ascii=False) + "\n", encoding="utf-8")
	print("wrote", MODEL.relative_to(ROOT), f"({len(data['elements'])} elements)")


if __name__ == "__main__":
	paint_atlas()
	build_model()

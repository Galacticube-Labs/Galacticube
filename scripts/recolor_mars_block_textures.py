#!/usr/bin/env python3
"""
HARD RULE: planet dust/stone (and moon variants) = Mars pattern RECOLORED.
Never invent Perlin/noise/Ariel-ramp surfaces. Copy mars_dust / mars_stone pixels,
only swap the palette by luminance rank.
"""

from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
BLOCK = ROOT / "src/main/resources/assets/galacticube/textures/block"
GUI = ROOT / "src/main/resources/assets/galacticube/textures/gui"

MARS_DUST = BLOCK / "mars_dust.png"
MARS_STONE = BLOCK / "mars_stone.png"


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def luminance(c):
	return c[0] * 0.299 + c[1] * 0.587 + c[2] * 0.114


def recolor(src: Path, dst: Path, palette: list[tuple[int, int, int]]):
	"""Map source unique colors (dark→bright) onto palette (dark→bright)."""
	im = Image.open(src).convert("RGBA")
	px = im.load()
	w, h = im.size
	used = {}
	for y in range(h):
		for x in range(w):
			c = px[x, y][:3]
			used[c] = used.get(c, 0) + 1
	ordered = sorted(used.keys(), key=luminance)
	n = len(ordered)
	p = list(palette)
	if len(p) < n:
		# interpolate extra steps
		while len(p) < n:
			i = len(p)
			t = i / max(1, n - 1)
			a, b = palette[0], palette[-1]
			p.append(tuple(clamp(a[k] + (b[k] - a[k]) * t) for k in range(3)))
	elif len(p) > n:
		# sample palette evenly
		p = [palette[int(i * (len(palette) - 1) / max(1, n - 1))] for i in range(n)]
	mapping = {ordered[i]: p[i] for i in range(n)}
	out = Image.new("RGBA", (w, h), (0, 0, 0, 255))
	op = out.load()
	for y in range(h):
		for x in range(w):
			r, g, b, a = px[x, y]
			nr, ng, nb = mapping[(r, g, b)]
			op[x, y] = (nr, ng, nb, 255)
	dst.parent.mkdir(parents=True, exist_ok=True)
	out.save(dst)
	print(f"Wrote {dst.relative_to(ROOT)}  ({n} colors, Mars pattern)")


def main():
	# Dust palettes: 3 colors like mars_dust (dark, mid, light)
	# Stone palettes: 4 colors like mars_stone
	jobs = [
		# Umbriel — charcoal, still readable
		(MARS_DUST, BLOCK / "umbriel_dust.png", [(58, 56, 64), (78, 76, 86), (98, 96, 108)]),
		(MARS_STONE, BLOCK / "umbriel_stone.png", [(42, 40, 48), (58, 56, 66), (72, 70, 82), (90, 88, 100)]),
		(MARS_STONE, BLOCK / "umbriel_dark_ice.png", [(52, 50, 60), (68, 66, 78), (84, 82, 96), (100, 98, 112)]),
		(MARS_DUST, BLOCK / "umbriel_wunda_ice.png", [(168, 166, 178), (190, 188, 200), (212, 210, 222)]),
		# Titania — cool light gray (brighter than Oberon)
		(MARS_DUST, BLOCK / "titania_dust.png", [(148, 152, 162), (168, 172, 182), (188, 192, 202)]),
		(MARS_STONE, BLOCK / "titania_stone.png", [(100, 104, 116), (120, 124, 136), (140, 144, 156), (158, 162, 174)]),
		(MARS_STONE, BLOCK / "titania_ice.png", [(170, 180, 192), (190, 200, 212), (208, 216, 226), (222, 228, 236)]),
		(MARS_STONE, BLOCK / "titania_chasma_ice.png", [(78, 82, 96), (98, 102, 116), (118, 122, 136), (138, 142, 156)]),
		(MARS_DUST, BLOCK / "titania_uriel_ice.png", [(190, 196, 208), (210, 216, 226), (228, 232, 240)]),
		# Oberon — darker than Titania
		(MARS_DUST, BLOCK / "oberon_dust.png", [(88, 86, 98), (108, 106, 118), (128, 126, 138)]),
		(MARS_STONE, BLOCK / "oberon_stone.png", [(58, 56, 68), (74, 72, 84), (92, 90, 104), (110, 108, 122)]),
		(MARS_STONE, BLOCK / "oberon_ice.png", [(120, 124, 138), (140, 144, 158), (158, 162, 176), (176, 180, 192)]),
		(MARS_STONE, BLOCK / "oberon_dark_deposit.png", [(40, 38, 48), (54, 52, 62), (68, 66, 78), (84, 82, 94)]),
		(MARS_DUST, BLOCK / "oberon_rim_ice.png", [(150, 152, 164), (170, 172, 184), (190, 192, 204)]),
		# DeeDee dust/stone also Mars-based (surface content separate)
		(MARS_DUST, BLOCK / "deedee_dust.png", [(28, 24, 36), (42, 36, 52), (58, 48, 70)]),
		(MARS_STONE, BLOCK / "deedee_stone.png", [(18, 14, 26), (30, 24, 38), (44, 36, 54), (58, 48, 70)]),
		(MARS_STONE, BLOCK / "deedee_ice.png", [(48, 52, 72), (68, 74, 98), (88, 96, 122), (110, 120, 148)]),
		(MARS_STONE, BLOCK / "deedee_ridge.png", [(22, 18, 32), (36, 30, 48), (52, 44, 66), (70, 58, 86)]),
		(MARS_DUST, BLOCK / "deedee_crater_ice.png", [(70, 78, 102), (96, 106, 132), (124, 136, 162)]),
		# Ceres — icy gray-brown dwarf + bright Occator salts
		(MARS_DUST, BLOCK / "ceres_dust.png", [(118, 112, 104), (142, 134, 124), (166, 156, 144)]),
		(MARS_STONE, BLOCK / "ceres_stone.png", [(88, 84, 78), (108, 102, 94), (128, 120, 110), (148, 138, 126)]),
		(MARS_STONE, BLOCK / "ceres_ice.png", [(160, 178, 192), (182, 198, 210), (200, 214, 224), (218, 228, 236)]),
		(MARS_DUST, BLOCK / "ceres_salt.png", [(210, 208, 200), (228, 226, 218), (244, 242, 234)]),
		(MARS_STONE, BLOCK / "ceres_bricks.png", [(98, 94, 88), (118, 112, 104), (138, 130, 120), (156, 146, 134)]),
		(MARS_STONE, BLOCK / "ceres_salt_ore.png", [(108, 102, 94), (148, 144, 132), (198, 194, 180), (232, 228, 218)]),
		# Saturn rings — icy beige / cream ice-rock
		(MARS_DUST, BLOCK / "saturn_ring_dust.png", [(186, 176, 158), (208, 198, 178), (228, 218, 198)]),
		(MARS_STONE, BLOCK / "saturn_ring_stone.png", [(148, 138, 122), (168, 158, 140), (190, 178, 158), (210, 198, 176)]),
		# ── 2.1 Proxima Centauri (Mars pixel layout, new palettes) ──
		# Proxima b — dark red / brown crust, glowing crimson anomaly
		(MARS_DUST, BLOCK / "proxima_b_dust.png", [(52, 22, 22), (78, 34, 30), (104, 48, 40)]),
		(MARS_STONE, BLOCK / "proxima_b_stone.png", [(34, 16, 18), (52, 24, 26), (72, 34, 34), (92, 44, 42)]),
		(MARS_STONE, BLOCK / "proxima_b_bricks.png", [(46, 22, 24), (66, 32, 32), (86, 42, 42), (108, 54, 52)]),
		(MARS_STONE, BLOCK / "proxima_b_anomaly.png", [(120, 24, 60), (170, 40, 80), (220, 70, 110), (255, 140, 170)]),
		# Proxima d — scorched basalt + molten slag
		(MARS_DUST, BLOCK / "proxima_d_dust.png", [(34, 24, 22), (52, 34, 28), (72, 46, 34)]),
		(MARS_STONE, BLOCK / "proxima_d_stone.png", [(24, 18, 18), (38, 28, 26), (54, 40, 36), (70, 52, 46)]),
		(MARS_STONE, BLOCK / "proxima_d_bricks.png", [(40, 30, 28), (58, 44, 40), (78, 60, 52), (98, 76, 66)]),
		(MARS_STONE, BLOCK / "proxima_d_slag.png", [(90, 24, 8), (160, 50, 10), (230, 100, 20), (255, 180, 60)]),
		# Proxima c — cold blue-gray crust, ice, near-black dark ice
		(MARS_DUST, BLOCK / "proxima_c_dust.png", [(54, 64, 86), (72, 84, 108), (92, 106, 132)]),
		(MARS_STONE, BLOCK / "proxima_c_stone.png", [(36, 42, 60), (50, 58, 80), (66, 76, 100), (84, 96, 122)]),
		(MARS_STONE, BLOCK / "proxima_c_bricks.png", [(44, 52, 72), (60, 70, 94), (78, 90, 116), (98, 110, 138)]),
		(MARS_STONE, BLOCK / "proxima_c_ice.png", [(150, 176, 206), (172, 196, 224), (192, 214, 238), (214, 230, 248)]),
		(MARS_STONE, BLOCK / "proxima_c_dark_ice.png", [(24, 30, 52), (36, 46, 74), (50, 62, 98), (66, 80, 120)]),
		# Barnard's Star — quiet M dwarf rocky worlds
		(MARS_DUST, BLOCK / "barnard_b_dust.png", [(78, 36, 28), (108, 52, 38), (138, 72, 48)]),
		(MARS_STONE, BLOCK / "barnard_b_stone.png", [(48, 24, 22), (68, 36, 30), (90, 50, 40), (112, 66, 50)]),
		(MARS_DUST, BLOCK / "barnard_c_dust.png", [(92, 78, 62), (118, 100, 78), (148, 126, 96)]),
		(MARS_STONE, BLOCK / "barnard_c_stone.png", [(58, 50, 44), (78, 66, 54), (100, 84, 68), (124, 104, 82)]),
		(MARS_DUST, BLOCK / "barnard_d_dust.png", [(72, 84, 102), (92, 106, 126), (116, 130, 150)]),
		(MARS_STONE, BLOCK / "barnard_d_stone.png", [(42, 50, 64), (58, 68, 84), (76, 88, 106), (96, 110, 128)]),
		(MARS_STONE, BLOCK / "barnard_d_ice.png", [(150, 176, 206), (172, 196, 224), (192, 214, 238), (214, 230, 248)]),
	]
	for src, dst, pal in jobs:
		recolor(src, dst, pal)

	# GUI map icons are noise cubes (generate_planet_gui_textures.py) — never Mars-block paste.
	print("Done — block textures are Mars pixel layouts with new palettes.")


if __name__ == "__main__":
	main()

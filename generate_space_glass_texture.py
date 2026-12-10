#!/usr/bin/env python3
"""Generate proper textures for a *glass pane* (not a full block).

Key idea:
- `space_glass_pane.png` should be mostly subtle glass (no hard frame), because panes connect and
  any border would double/stack and look "blocky".
- The "frame"/edge belongs in `space_glass_pane_top.png`, which is used as the pane edge texture.
"""

from PIL import Image
import math


def clamp(v: int) -> int:
	return 0 if v < 0 else 255 if v > 255 else v


def mul_color(c, k: float):
	return (clamp(int(c[0] * k)), clamp(int(c[1] * k)), clamp(int(c[2] * k)), c[3])


def add_rgb(c, dr: int, dg: int, db: int):
	return (clamp(c[0] + dr), clamp(c[1] + dg), clamp(c[2] + db), c[3])


# ---------------------------
# Pane face texture (glass)
# ---------------------------

# Subtle blue-tinted glass with highlights; NO frame.
base = (88, 130, 205, 120)  # fairly transparent

img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))

for y in range(16):
	for x in range(16):
		# soft vignette-ish gradient for depth (center slightly brighter)
		dx = (x - 7.5) / 7.5
		dy = (y - 7.5) / 7.5
		r2 = dx * dx + dy * dy
		bright = 1.0 - 0.12 * r2  # mild

		# diagonal "glass streaks" (very subtle)
		streak = math.sin((x + y) * math.pi / 8.0) * 6.0
		streak2 = math.sin((x * 2 - y) * math.pi / 12.0) * 4.0

		c = (base[0], base[1], base[2], base[3])
		c = mul_color(c, bright)
		c = add_rgb(c, int(streak), int(streak), int(streak))
		c = add_rgb(c, int(streak2), int(streak2), int(streak2))

		# pseudo-noise (deterministic, cheap)
		n = ((x * 17 + y * 31) ^ (x * 7 + y * 13)) & 7
		c = add_rgb(c, n - 3, n - 3, n - 3)

		# specular highlight band (top-left to mid)
		if (x + y) in (4, 5, 6, 7):
			c = add_rgb(c, 18, 22, 28)
			c = (c[0], c[1], c[2], clamp(c[3] + 20))

		img.putpixel((x, y), c)

output_path = "src/main/resources/assets/galacticube/textures/block/space_glass_pane.png"
img.save(output_path)
print(f"[OK] Pane glass texture written: {output_path}")


# ---------------------------
# Pane edge texture (frame)
# ---------------------------

# Metallic blue-gray frame inspired by the mod's rocket textures.
edge_base = (38, 52, 78, 255)
edge_hi = (64, 84, 118, 255)
edge_mid = (50, 68, 100, 255)
edge_dark = (24, 34, 52, 255)

edge = Image.new("RGBA", (16, 16), edge_base)

for y in range(16):
	for x in range(16):
		# brushed metal feel: alternating scanlines + slight diagonal variation
		k = 1.0
		if y % 2 == 0:
			k += 0.08
		if (x - y) % 4 == 0:
			k += 0.04
		c = mul_color(edge_base, k)
		edge.putpixel((x, y), (c[0], c[1], c[2], 255))

# inner bevel lines
for x in range(16):
	edge.putpixel((x, 0), edge_dark)
	edge.putpixel((x, 15), edge_dark)
	edge.putpixel((x, 1), edge_mid)
	edge.putpixel((x, 14), edge_mid)
for y in range(16):
	edge.putpixel((0, y), edge_dark)
	edge.putpixel((15, y), edge_dark)
	edge.putpixel((1, y), edge_mid)
	edge.putpixel((14, y), edge_mid)

# corner bolts (tiny pixels)
for (x, y) in [(2, 2), (13, 2), (2, 13), (13, 13)]:
	edge.putpixel((x, y), edge_hi)
	edge.putpixel((x + (1 if x < 8 else -1), y), edge_mid)
	edge.putpixel((x, y + (1 if y < 8 else -1)), edge_mid)

output_path_edge = "src/main/resources/assets/galacticube/textures/block/space_glass_pane_top.png"
edge.save(output_path_edge)
print(f"[OK] Pane edge texture written: {output_path_edge}")

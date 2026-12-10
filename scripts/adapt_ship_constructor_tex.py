"""Recolor Ad Astra NASA workbench texture to Galacticube cyan/steel palette."""
from PIL import Image
import colorsys

src = r"d:\Galacticube\.tmp_adastra\nasa_workbench_ref\nasa_workbench.png"
dst = r"d:\Galacticube\src\main\resources\assets\galacticube\textures\block\ship_constructor.png"

im = Image.open(src).convert("RGBA")
px = im.load()
w, h = im.size

for y in range(h):
	for x in range(w):
		r, g, b, a = px[x, y]
		if a == 0:
			continue
		rn, gn, bn = r / 255.0, g / 255.0, b / 255.0
		h_, s, v = colorsys.rgb_to_hsv(rn, gn, bn)
		if s > 0.15 and (h_ < 0.12 or h_ > 0.92):
			h_ = 0.52 + (h_ % 0.12) * 0.05
			s = min(1.0, s * 1.05)
			v = min(1.0, v * 1.05)
		elif s > 0.12 and 0.08 < h_ < 0.20:
			h_ = 0.50
			s = min(1.0, s * 0.9)
		elif s < 0.2:
			rn2 = rn * 0.92
			gn2 = gn * 0.95
			bn2 = min(1.0, bn * 1.08 + 0.02)
			px[x, y] = (int(rn2 * 255), int(gn2 * 255), int(bn2 * 255), a)
			continue
		elif 0.25 < h_ < 0.45:
			h_ = 0.48
		rr, gg, bb = colorsys.hsv_to_rgb(h_, s, v)
		px[x, y] = (int(rr * 255), int(gg * 255), int(bb * 255), a)

im.save(dst)
print("saved", dst, im.size)

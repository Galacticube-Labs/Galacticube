#!/usr/bin/env python3
"""
Tiny offline renderer for Minecraft JSON block models so we can preview
geometry without launching the game. Flat-shaded painter's algorithm.

Usage: python scripts/render_block_model.py <model.json> <texture.png> <out.png> [yaw] [pitch]
"""

import json
import math
import sys
from PIL import Image, ImageDraw


def load(model_path):
	with open(model_path, encoding="utf-8") as f:
		return json.load(f)


def rot_point(p, axis, ang, origin):
	a = math.radians(ang)
	c, s = math.cos(a), math.sin(a)
	x, y, z = p[0] - origin[0], p[1] - origin[1], p[2] - origin[2]
	if axis == "x":
		y, z = y * c - z * s, y * s + z * c
	elif axis == "y":
		x, z = x * c + z * s, -x * s + z * c
	else:  # z
		x, y = x * c - y * s, x * s + y * c
	return [x + origin[0], y + origin[1], z + origin[2]]


def avg_color(tex, uv, ts):
	TW, TH = tex.size
	sx, sy = TW / 16.0, TH / 16.0
	x0, y0, x1, y1 = uv
	px0, py0 = int(min(x0, x1) * sx), int(min(y0, y1) * sy)
	px1, py1 = int(max(x0, x1) * sx), int(max(y0, y1) * sy)
	px1 = max(px1, px0 + 1); py1 = max(py1, py0 + 1)
	r = g = b = n = 0
	for yy in range(py0, min(py1, TH)):
		for xx in range(px0, min(px1, TW)):
			pr, pg, pb = tex.getpixel((xx, yy))[:3]
			r += pr; g += pg; b += pb; n += 1
	if n == 0:
		return (150, 150, 150)
	return (r // n, g // n, b // n)


# cube faces: name -> (4 corner indices, normal)
CORNERS = lambda f, t: [
	(f[0], f[1], f[2]), (t[0], f[1], f[2]), (t[0], t[1], f[2]), (f[0], t[1], f[2]),
	(f[0], f[1], t[2]), (t[0], f[1], t[2]), (t[0], t[1], t[2]), (f[0], t[1], t[2]),
]
FACES = {
	"north": ([1, 0, 3, 2], (0, 0, -1)),
	"south": ([4, 5, 6, 7], (0, 0, 1)),
	"west":  ([0, 4, 7, 3], (-1, 0, 0)),
	"east":  ([5, 1, 2, 6], (1, 0, 0)),
	"up":    ([3, 7, 6, 2], (0, 1, 0)),
	"down":  ([0, 1, 5, 4], (0, -1, 0)),
}


def render(model, tex, out, yaw=135, pitch=30, W=640, H=640):
	ts = model.get("texture_size", [16, 16])
	cy, cp = math.cos(math.radians(yaw)), math.cos(math.radians(pitch))
	sy, sp = math.sin(math.radians(yaw)), math.sin(math.radians(pitch))
	center = (8, 14, 8)
	light = (-0.4, 0.9, 0.35)
	ll = math.sqrt(sum(c * c for c in light))
	light = tuple(c / ll for c in light)

	def cam(p):
		x, y, z = p[0] - center[0], p[1] - center[1], p[2] - center[2]
		# yaw about Y
		x, z = x * cy + z * sy, -x * sy + z * cy
		# pitch about X
		y, z = y * cp - z * sp, y * sp + z * cp
		return (x, y, z)

	polys = []
	for el in model.get("elements", []):
		f, t = el["from"], el["to"]
		verts = CORNERS(f, t)
		rotd = el.get("rotation")
		if rotd:
			verts = [rot_point(v, rotd["axis"], rotd["angle"], rotd["origin"]) for v in verts]
		faces = el.get("faces", {})
		for fname, (idx, normal) in FACES.items():
			if fname not in faces:
				continue
			uv = faces[fname].get("uv", [0, 0, 16, 16])
			col = avg_color(tex, uv, ts)
			# rotate normal for shading
			nrm = normal
			if rotd:
				nn = rot_point(normal, rotd["axis"], rotd["angle"], (0, 0, 0))
				nrm = nn
			cn = cam(nrm)  # normal in cam space (approx; use world normal for light)
			ndl = max(0.0, sum(normal[i] * light[i] for i in range(3))) if not rotd else max(0.0, sum(nrm[i] * light[i] for i in range(3)))
			shade = 0.45 + 0.55 * ndl
			wv = [verts[i] for i in idx]
			cvs = [cam(v) for v in wv]
			depth = sum(c[2] for c in cvs) / 4.0
			sc = (col[0] * shade, col[1] * shade, col[2] * shade)
			polys.append((depth, cvs, tuple(int(max(0, min(255, v))) for v in sc)))

	polys.sort(key=lambda p: p[0])  # far (small z after our transform?) -> draw order
	# determine screen scale
	allx = [c[0] for _, cvs, _ in polys for c in cvs]
	ally = [c[1] for _, cvs, _ in polys for c in cvs]
	minx, maxx, miny, maxy = min(allx), max(allx), min(ally), max(ally)
	span = max(maxx - minx, maxy - miny) * 1.15
	scale = (W * 0.8) / span
	ox, oy = W / 2, H / 2
	cxm, cym = (minx + maxx) / 2, (miny + maxy) / 2

	img = Image.new("RGB", (W, H), (120, 150, 200))
	d = ImageDraw.Draw(img)
	# ground
	d.rectangle([0, int(H * 0.62), W, H], fill=(95, 150, 80))
	for depth, cvs, col in polys:
		pts = [(ox + (c[0] - cxm) * scale, oy - (c[1] - cym) * scale) for c in cvs]
		d.polygon(pts, fill=col, outline=(0, 0, 0))
	img.save(out)
	print("Wrote", out)


if __name__ == "__main__":
	mp, tp, op = sys.argv[1], sys.argv[2], sys.argv[3]
	yaw = float(sys.argv[4]) if len(sys.argv) > 4 else 135
	pitch = float(sys.argv[5]) if len(sys.argv) > 5 else 30
	render(load(mp), Image.open(tp).convert("RGB"), op, yaw, pitch)

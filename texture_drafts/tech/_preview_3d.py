"""Software 3D preview of ship_constructor block model from all sides.

Uses models/block/ship_constructor.json + draft atlas ship_constructor.png.
Writes _preview_3d.png (and refreshes when run after _build.py).

Run: python _preview_3d.py
"""
from __future__ import annotations

import json
import math
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

OUT = Path(__file__).resolve().parent
ROOT = OUT.parents[1]
MODEL = ROOT / "src/main/resources/assets/galacticube/models/block/ship_constructor.json"
ATLAS = OUT / "ship_constructor.png"
# fallback to shipped texture if draft missing
ATLAS_FALLBACK = ROOT / "src/main/resources/assets/galacticube/textures/block/ship_constructor.png"

FACE_NORMALS = {
	"north": (0.0, 0.0, -1.0),
	"south": (0.0, 0.0, 1.0),
	"west": (-1.0, 0.0, 0.0),
	"east": (1.0, 0.0, 0.0),
	"down": (0.0, -1.0, 0.0),
	"up": (0.0, 1.0, 0.0),
}


def _font(size: int):
	for p in ("C:/Windows/Fonts/segoeui.ttf", "C:/Windows/Fonts/arial.ttf"):
		try:
			return ImageFont.truetype(p, size)
		except OSError:
			pass
	return ImageFont.load_default()


def rot_point(p, origin, angle_deg: float, axis: str):
	ox, oy, oz = origin
	x, y, z = p[0] - ox, p[1] - oy, p[2] - oz
	a = math.radians(angle_deg)
	c, s = math.cos(a), math.sin(a)
	if axis == "x":
		y, z = y * c - z * s, y * s + z * c
	elif axis == "y":
		x, z = x * c + z * s, -x * s + z * c
	else:  # z
		x, y = x * c - y * s, x * s + y * c
	return (x + ox, y + oy, z + oz)


def rot_vec(v, angle_deg: float, axis: str):
	x, y, z = v
	a = math.radians(angle_deg)
	c, s = math.cos(a), math.sin(a)
	if axis == "x":
		return (x, y * c - z * s, y * s + z * c)
	if axis == "y":
		return (x * c + z * s, y, -x * s + z * c)
	return (x * c - y * s, x * s + y * c, z)


def add(a, b):
	return (a[0] + b[0], a[1] + b[1], a[2] + b[2])


def sub(a, b):
	return (a[0] - b[0], a[1] - b[1], a[2] - b[2])


def cross(a, b):
	return (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])


def dot(a, b):
	return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]


def norm(a):
	l = math.sqrt(max(1e-18, dot(a, a)))
	return (a[0] / l, a[1] / l, a[2] / l)


def face_corners(x0, y0, z0, x1, y1, z1, face: str):
	"""Local-space quad corners for a Minecraft block-model face (CCW from outside)."""
	# Ensure min/max
	if x0 > x1:
		x0, x1 = x1, x0
	if y0 > y1:
		y0, y1 = y1, y0
	if z0 > z1:
		z0, z1 = z1, z0
	# Expand zero-thickness axes so flat panels still have a face
	eps = 0.02
	if abs(x1 - x0) < 1e-6:
		x1 = x0 + eps
	if abs(y1 - y0) < 1e-6:
		y1 = y0 + eps
	if abs(z1 - z0) < 1e-6:
		z1 = z0 + eps

	if face == "north":  # -Z
		return [(x0, y1, z0), (x1, y1, z0), (x1, y0, z0), (x0, y0, z0)]
	if face == "south":  # +Z
		return [(x1, y1, z1), (x0, y1, z1), (x0, y0, z1), (x1, y0, z1)]
	if face == "west":  # -X
		return [(x0, y1, z1), (x0, y1, z0), (x0, y0, z0), (x0, y0, z1)]
	if face == "east":  # +X
		return [(x1, y1, z0), (x1, y1, z1), (x1, y0, z1), (x1, y0, z0)]
	if face == "up":  # +Y
		return [(x0, y1, z0), (x0, y1, z1), (x1, y1, z1), (x1, y1, z0)]
	# down -Y
	return [(x0, y0, z1), (x0, y0, z0), (x1, y0, z0), (x1, y0, z1)]


def apply_uv_rotation(uvs, rot: int):
	"""Rotate UV corners 0/90/180/270 (MC face UV rotation)."""
	r = (rot // 90) % 4
	out = list(uvs)
	for _ in range(r):
		out = [out[3], out[0], out[1], out[2]]
	return out


def build_quads(model: dict, tex_w: int, tex_h: int):
	"""Parse block model → list of (world_verts[4], uv_px[4], normal)."""
	# MC UV 0..16 maps across full texture
	sx = tex_w / 16.0
	sy = tex_h / 16.0
	quads = []
	for el in model["elements"]:
		fx, fy, fz = el["from"]
		tx, ty, tz = el["to"]
		rot = el.get("rotation") or {}
		angle = float(rot.get("angle", 0.0))
		axis = rot.get("axis", "y")
		origin = tuple(rot.get("origin", [8, 8, 8]))

		for face, fd in el.get("faces", {}).items():
			uv = fd["uv"]
			u0, v0, u1, v1 = float(uv[0]), float(uv[1]), float(uv[2]), float(uv[3])
			# pixel UVs for the 4 corners matching face_corners order
			# corners: 0=TL(u0,v0), 1=TR(u1,v0), 2=BR(u1,v1), 3=BL(u0,v1) in texture space
			# Minecraft: v grows downward; face corner 0 is typically NW/top depending on face.
			# Map: corner0 → (u0,v0), 1 → (u1,v0), 2 → (u1,v1), 3 → (u0,v1) then apply rotation.
			raw = [
				(u0 * sx, v0 * sy),
				(u1 * sx, v0 * sy),
				(u1 * sx, v1 * sy),
				(u0 * sx, v1 * sy),
			]
			uvs = apply_uv_rotation(raw, int(fd.get("rotation", 0)))

			corners = face_corners(fx, fy, fz, tx, ty, tz, face)
			nloc = FACE_NORMALS[face]
			if angle != 0.0:
				corners = [rot_point(c, origin, angle, axis) for c in corners]
				nloc = rot_vec(nloc, angle, axis)

			quads.append((corners, uvs, norm(nloc)))
	return quads


def render_view(
	quads,
	atlas: Image.Image,
	*,
	yaw_deg: float,
	pitch_deg: float,
	W: int = 360,
	H: int = 360,
	scale: float = 7.2,
	center=(8.0, 16.0, 8.0),
):
	img = Image.new("RGBA", (W, H), (18, 20, 28, 255))
	px = img.load()
	apx = atlas.load()
	tw, th = atlas.size
	zbuf = [[-1e9] * W for _ in range(H)]

	ry = math.radians(yaw_deg)
	rx = math.radians(pitch_deg)
	cy, sy = math.cos(ry), math.sin(ry)
	cx, sx = math.cos(rx), math.sin(rx)
	light = norm((0.55, 0.85, 0.35))

	def proj(pt):
		x, y, z = pt[0] - center[0], pt[1] - center[1], pt[2] - center[2]
		# yaw around Y, then pitch around X
		x1 = x * cy + z * sy
		z1 = -x * sy + z * cy
		y2 = y * cx - z1 * sx
		z2 = y * sx + z1 * cx
		return (W * 0.5 + x1 * scale, H * 0.58 - y2 * scale, z2)

	cam_dir = norm((sy * cx, -sx, cy * cx))  # approx view forward in world

	for wvs, uvs, n in quads:
		# back-face cull (approx)
		if dot(n, cam_dir) > 0.08:
			continue
		shade = 0.48 + 0.52 * max(0.0, abs(dot(n, light)))
		if n[1] > 0.55:
			shade = min(1.08, shade * 1.1)
		elif n[1] < -0.55:
			shade *= 0.55

		pvs = [proj(pt) for pt in wvs]
		for tri in ((0, 1, 2), (0, 2, 3)):
			a, b, c = pvs[tri[0]], pvs[tri[1]], pvs[tri[2]]
			ua, ub, uc = uvs[tri[0]], uvs[tri[1]], uvs[tri[2]]
			minx = max(0, int(math.floor(min(a[0], b[0], c[0]))))
			maxx = min(W - 1, int(math.ceil(max(a[0], b[0], c[0]))))
			miny = max(0, int(math.floor(min(a[1], b[1], c[1]))))
			maxy = min(H - 1, int(math.ceil(max(a[1], b[1], c[1]))))
			denom = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
			if abs(denom) < 1e-8:
				continue
			for py_ in range(miny, maxy + 1):
				for px_ in range(minx, maxx + 1):
					w1 = ((b[1] - c[1]) * (px_ - c[0]) + (c[0] - b[0]) * (py_ - c[1])) / denom
					w2 = ((c[1] - a[1]) * (px_ - c[0]) + (a[0] - c[0]) * (py_ - c[1])) / denom
					w3 = 1.0 - w1 - w2
					if w1 < -1e-4 or w2 < -1e-4 or w3 < -1e-4:
						continue
					zz = w1 * a[2] + w2 * b[2] + w3 * c[2]
					if zz <= zbuf[py_][px_]:
						continue
					tx = int(w1 * ua[0] + w2 * ub[0] + w3 * uc[0])
					ty = int(w1 * ua[1] + w2 * ub[1] + w3 * uc[1])
					tx = max(0, min(tw - 1, tx))
					ty = max(0, min(th - 1, ty))
					col = apx[tx, ty]
					if col[3] < 8:
						continue
					zbuf[py_][px_] = zz
					px[px_, py_] = (
						min(255, int(col[0] * shade)),
						min(255, int(col[1] * shade)),
						min(255, int(col[2] * shade)),
						255,
					)
	return img


def main():
	atlas_path = ATLAS if ATLAS.exists() else ATLAS_FALLBACK
	atlas = Image.open(atlas_path).convert("RGBA")
	model = json.loads(MODEL.read_text(encoding="utf-8"))
	quads = build_quads(model, atlas.size[0], atlas.size[1])

	# yaw: 0 looks toward -Z (north face of block) in our proj convention with sy
	# With proj: x1 = x*cy + z*sy — yaw 0 → looking along +Z from -Z? 
	# User wants all sides of the rocket workbench.
	views = [
		("ISO 3/4", -40, 28, 7.0),
		("FRONT (N)", 0, 18, 7.4),
		("RIGHT (E)", 90, 18, 7.4),
		("BACK (S)", 180, 18, 7.4),
		("LEFT (W)", -90, 18, 7.4),
		("TOP", 0, 88, 6.6),
	]

	cell_w, cell_h = 340, 360
	cols, rows = 3, 2
	gap = 16
	label_h = 28
	pad = 20
	title_h = 44
	W = pad * 2 + cols * cell_w + (cols - 1) * gap
	H = pad * 2 + title_h + rows * (cell_h + label_h) + (rows - 1) * gap
	sheet = Image.new("RGBA", (W, H), (12, 14, 20, 255))
	draw = ImageDraw.Draw(sheet)
	font = _font(18)
	font_sm = _font(14)
	draw.text((pad, 12), "ship_constructor — 3D draft atlas on live model", fill=(210, 220, 235), font=font)
	draw.text((pad, 34), f"atlas: {atlas_path.name}  ·  DRAFT preview", fill=(120, 130, 145), font=font_sm)

	for i, (label, yaw, pitch, scale) in enumerate(views):
		r, c = divmod(i, cols)
		view = render_view(quads, atlas, yaw_deg=yaw, pitch_deg=pitch, W=cell_w, H=cell_h, scale=scale)
		x = pad + c * (cell_w + gap)
		y = pad + title_h + r * (cell_h + label_h + gap)
		sheet.alpha_composite(view, (x, y))
		draw.text((x + 8, y + 8), label, fill=(230, 235, 245), font=font_sm)

	out3d = OUT / "_preview_3d.png"
	out = OUT / "_preview.png"
	sheet.save(out3d)
	sheet.save(out)
	print("wrote", out3d.name, "+", out.name, f"({len(quads)} quads)")
	return sheet


if __name__ == "__main__":
	main()

"""3D preview using ONLY in-game entity textures + model cuboids."""
from __future__ import annotations

from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
TEX_DIR = ROOT / "src/main/resources/assets/galacticube/textures/entity"
DRAFT = Path(__file__).resolve().parent

VERT = """
#version 330
uniform mat4 mvp;
in vec3 in_pos;
in vec2 in_uv;
in float in_shade;
out vec2 v_uv;
out float v_shade;
void main() {
    v_uv = in_uv;
    v_shade = in_shade;
    gl_Position = mvp * vec4(in_pos, 1.0);
}
"""

FRAG = """
#version 330
uniform sampler2D tex;
in vec2 v_uv;
in float v_shade;
out vec4 f_color;
void main() {
    vec4 c = texture(tex, v_uv);
    if (c.a < 0.02) discard;
    f_color = vec4(c.rgb * v_shade, c.a);
}
"""


def look_at(eye, target, up=np.array([0.0, 1.0, 0.0], np.float32)):
	eye = np.asarray(eye, np.float32)
	target = np.asarray(target, np.float32)
	f = target - eye
	f /= np.linalg.norm(f) + 1e-8
	s = np.cross(f, up)
	s /= np.linalg.norm(s) + 1e-8
	u = np.cross(s, f)
	m = np.eye(4, dtype=np.float32)
	m[0, :3] = s
	m[1, :3] = u
	m[2, :3] = -f
	t = np.eye(4, dtype=np.float32)
	t[:3, 3] = -eye
	return m @ t


def perspective(fov_deg, aspect, near, far):
	f = 1.0 / np.tan(np.radians(fov_deg) / 2.0)
	m = np.zeros((4, 4), np.float32)
	m[0, 0] = f / aspect
	m[1, 1] = f
	m[2, 2] = (far + near) / (near - far)
	m[2, 3] = (2 * far * near) / (near - far)
	m[3, 2] = -1.0
	return m


def T(x, y, z):
	m = np.eye(4, dtype=np.float32)
	m[0, 3], m[1, 3], m[2, 3] = x, y, z
	return m


def mul(*ms):
	o = np.eye(4, dtype=np.float32)
	for m in ms:
		o = o @ m
	return o


def flip_y():
	return np.diag([1.0, -1.0, 1.0, 1.0]).astype(np.float32)


def cuboid(ox, oy, oz, w, h, d, u, v, tw):
	"""Minecraft ModelPart cuboid UV (pixel space → 0..1, V flipped for GL)."""
	x0, x1 = float(ox), float(ox + w)
	y0, y1 = float(oy), float(oy + h)
	z0, z1 = float(oz), float(oz + d)
	u, v = float(u), float(v)
	w, h, d = float(w), float(h), float(d)
	tw = float(tw)

	def U(px, py):
		# Minecraft atlas: origin top-left. OpenGL sampler: origin bottom-left after upload without flip.
		# We upload with flip, so keep V as py/tw with top-left convention via flipped texture.
		return (px / tw, py / tw)

	# Face quads: 4 corners + 4 uvs (pixel). Order CCW outward after Y-flip render.
	# UV layout (vanilla):
	#   top    @ (u+d, v)           size w x d
	#   bottom @ (u+d+w, v)         size w x d
	#   right  @ (u, v+d)           size d x h   (+X)
	#   front  @ (u+d, v+d)         size w x h   (+Z)
	#   left   @ (u+d+w, v+d)       size d x h   (-X)
	#   back   @ (u+d+w+d, v+d)     size w x h   (-Z)
	faces = [
		# top +Y : corners BL BR TR TL in +Y view looking down → (x0,y1,z1)(x1,y1,z1)(x1,y1,z0)(x0,y1,z0)
		(
			[(x0, y1, z1), (x1, y1, z1), (x1, y1, z0), (x0, y1, z0)],
			[U(u + d, v + d), U(u + d + w, v + d), U(u + d + w, v), U(u + d, v)],
			1.12,
		),
		# bottom -Y
		(
			[(x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1)],
			[U(u + d + w, v), U(u + d + w + w, v), U(u + d + w + w, v + d), U(u + d + w, v + d)],
			0.75,
		),
		# +X right
		(
			[(x1, y0, z1), (x1, y0, z0), (x1, y1, z0), (x1, y1, z1)],
			[U(u + d, v + d + h), U(u, v + d + h), U(u, v + d), U(u + d, v + d)],
			0.92,
		),
		# -X left
		(
			[(x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0)],
			[U(u + d + w, v + d + h), U(u + d + w + d, v + d + h), U(u + d + w + d, v + d), U(u + d + w, v + d)],
			1.04,
		),
		# +Z front
		(
			[(x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)],
			[U(u + d, v + d + h), U(u + d + w, v + d + h), U(u + d + w, v + d), U(u + d, v + d)],
			1.0,
		),
		# -Z back
		(
			[(x1, y0, z0), (x0, y0, z0), (x0, y1, z0), (x1, y1, z0)],
			[U(u + d + w + d, v + d + h), U(u + d + w + d + w, v + d + h), U(u + d + w + d + w, v + d), U(u + d + w + d, v + d)],
			0.86,
		),
	]

	pos, uvs, sh = [], [], []
	for corners, uv4, shade in faces:
		for i in (0, 1, 2, 0, 2, 3):
			pos.append(corners[i])
			uvs.append(uv4[i])
			sh.append(shade)
	return np.asarray(pos, np.float32), np.asarray(uvs, np.float32), np.asarray(sh, np.float32)


def xform(mat, pos):
	out = np.empty_like(pos)
	for i, p in enumerate(pos):
		v = mat @ np.array([p[0], p[1], p[2], 1.0], np.float32)
		out[i] = v[:3]
	return out


def part(mat, ox, oy, oz, w, h, d, u, v):
	return dict(m=mat, ox=ox, oy=oy, oz=oz, w=w, h=h, d=d, u=u, v=v)


def lunar_parts():
	# Match Java LunarShadeModel + LivingEntityRenderer Y flip
	F = flip_y()

	def M(px, py, pz):
		return mul(F, T(px, py, pz))

	return [
		part(M(0, -1, 0), -4, -10, -4, 8, 10, 8, 0, 0),
		part(M(0, -1, 0), -3.5, -8, -4.7, 7, 4, 1, 32, 0),
		part(M(0, -1, 0), 2.5, -13, -1, 2, 4, 2, 48, 0),
		part(M(0, -1, 0), -4.5, -13, -1, 2, 4, 2, 56, 0),
		part(M(0, -1, 0), -4, 0, -2.5, 8, 12, 5, 0, 32),
		part(M(0, -1, 0), -2, 2.5, -3.3, 4, 4, 1, 26, 32),
		part(M(-5.5, 1, 0), -2.5, -1, -1.5, 3, 15, 3, 64, 0),
		part(M(-5.5, 1, 0), -2.9, 12, -2.2, 1, 4, 1, 76, 0),
		part(M(5.5, 1, 0), -0.5, -1, -1.5, 3, 15, 3, 64, 32),
		part(M(5.5, 1, 0), 1.9, 12, -2.2, 1, 4, 1, 76, 32),
		part(M(-2.2, 11, 0), -2, 0, -2, 4, 13, 4, 0, 64),
		part(M(2.2, 11, 0), -2, 0, -2, 4, 13, 4, 32, 64),
		part(M(-4, 0, 0), -5, -2, -3, 5, 3, 6, 64, 64),
		part(M(4, 0, 0), 0, -2, -3, 5, 3, 6, 96, 64),
		part(M(0, -1, 0), -5, 0, 2, 10, 17, 1, 0, 96),
		part(M(0, -1, 0), -4.5, 15, 2.6, 3, 5, 1, 24, 96),
		part(M(0, -1, 0), 1.5, 14, 2.6, 3, 6, 1, 32, 96),
		part(M(0, -8, 5), -8, -3, 0, 16, 2, 1, 64, 96),
		part(M(0, -8, 5), -8, -1, 0, 2, 8, 1, 64, 100),
		part(M(0, -8, 5), 6, -1, 0, 2, 8, 1, 72, 100),
	]


def stalker_parts():
	F = flip_y()

	def M(px, py, pz):
		return mul(F, T(px, py, pz))

	return [
		part(M(0, 15, 0), -5, -5, -8, 10, 7, 16, 0, 0),
		part(M(0, 15, 0), -3.5, -7.2, -6, 7, 3, 12, 0, 40),
		part(M(0, 15, 0), -6.8, -3, -2, 2, 4, 7, 52, 40),
		part(M(0, 15, 0), 4.8, -3, -2, 2, 4, 7, 72, 40),
		part(M(0, 13, -7), -4, -4, -9, 8, 6, 9, 0, 64),
		part(M(0, 13, -7), -2.5, -1.5, -13, 5, 3, 4, 40, 64),
		part(mul(M(0, 13, -7), T(0, 2, -1)), -2.5, 0, -8, 5, 2, 8, 64, 64),
		part(M(0, 13, -7), -1, -7.5, -6, 2, 4, 9, 0, 96),
		part(M(0, 13, -7), -0.5, -9, -4, 1, 2, 2, 24, 96),
		part(M(-4, 15, -5), -2, 0, -2, 4, 9, 4, 64, 0),
		part(M(-4, 15, -5), -2.5, 7, -3.2, 5, 2, 5, 80, 0),
		part(M(4, 15, -5), -2, 0, -2, 4, 9, 4, 96, 0),
		part(M(4, 15, -5), -2.5, 7, -3.2, 5, 2, 5, 112, 0),
		part(M(-4, 15, 5.5), -2, 0, -2, 4, 9, 4, 64, 24),
		part(M(-4, 15, 5.5), -2.5, 7, -2.5, 5, 2, 5, 80, 24),
		part(M(4, 15, 5.5), -2, 0, -2, 4, 9, 4, 96, 24),
		part(M(4, 15, 5.5), -2.5, 7, -2.5, 5, 2, 5, 112, 24),
		part(M(0, 13, 8), -3.5, -3.5, 0, 7, 7, 9, 40, 96),
		part(M(0, 13, 8), -2.5, -1.5, 8, 5, 5, 6, 80, 96),
	]


def mesh(parts, tw):
	P, U, S = [], [], []
	for p in parts:
		pos, uv, sh = cuboid(p["ox"], p["oy"], p["oz"], p["w"], p["h"], p["d"], p["u"], p["v"], tw)
		P.append(xform(p["m"], pos))
		U.append(uv)
		S.append(sh)
	return np.concatenate(P), np.concatenate(U), np.concatenate(S)


def autofit_camera(pos, yaw_deg=35.0, pitch_deg=18.0, dist_scale=2.35):
	mn = pos.min(axis=0)
	mx = pos.max(axis=0)
	center = (mn + mx) * 0.5
	radius = float(np.linalg.norm(mx - mn) * 0.5)
	yaw = np.radians(yaw_deg)
	pitch = np.radians(pitch_deg)
	dist = max(radius * dist_scale, 8.0)
	eye = center + np.array(
		[
			np.sin(yaw) * np.cos(pitch) * dist,
			np.sin(pitch) * dist,
			np.cos(yaw) * np.cos(pitch) * dist,
		],
		np.float32,
	)
	return eye, center, radius


def render(parts, tex_name: str, out_name: str, size=(1000, 1200), yaw=40.0, pitch=16.0, bg=(0.05, 0.05, 0.07, 1.0)):
	import moderngl

	path = TEX_DIR / tex_name
	assert path.is_file(), path
	img = Image.open(path).convert("RGBA")
	# Flip vertically so V=0 is bottom for GL while UV uses top-left pixel coords consistently:
	# easier: keep UV as (px/tw, 1 - py/tw) and don't flip image.
	tex_np = np.array(img)
	tw = img.size[0]
	pos, uv, shade = mesh(parts, tw)
	# convert V: Minecraft top-left → GL bottom-left
	uv = uv.copy()
	uv[:, 1] = 1.0 - uv[:, 1]

	eye, target, _ = autofit_camera(pos, yaw_deg=yaw, pitch_deg=pitch)

	ctx = moderngl.create_standalone_context()
	W, H = size
	fbo = ctx.framebuffer(
		color_attachments=[ctx.texture((W, H), 4)],
		depth_attachment=ctx.depth_renderbuffer((W, H)),
	)
	fbo.use()
	ctx.enable(moderngl.DEPTH_TEST | moderngl.CULL_FACE)
	ctx.cull_face = "back"
	ctx.clear(*bg)

	prog = ctx.program(vertex_shader=VERT, fragment_shader=FRAG)
	view = look_at(eye, target)
	proj = perspective(32.0, W / float(H), 0.05, 500.0)
	mvp = proj @ view
	prog["mvp"].write(mvp.T.tobytes())

	texture = ctx.texture(img.size, 4, tex_np.tobytes())
	texture.filter = (moderngl.NEAREST, moderngl.NEAREST)
	texture.repeat_x = False
	texture.repeat_y = False
	texture.use(0)
	prog["tex"] = 0

	vao = ctx.vertex_array(
		prog,
		[
			(ctx.buffer(pos.tobytes()), "3f", "in_pos"),
			(ctx.buffer(uv.tobytes()), "2f", "in_uv"),
			(ctx.buffer(shade.tobytes()), "1f", "in_shade"),
		],
	)
	vao.render(moderngl.TRIANGLES)
	data = fbo.read(components=4, alignment=1)
	out = Image.frombytes("RGBA", (W, H), data).transpose(Image.FLIP_TOP_BOTTOM)

	# stamp the actual in-game texture chip
	chip = img.resize((min(160, tw * 2), min(160, tw * 2)), Image.NEAREST)
	out.paste(chip, (24, 24), chip)
	d = ImageDraw.Draw(out)
	d.text((24, 24 + chip.size[1] + 8), f"in-game: {tex_name}", fill=(220, 220, 230, 255))

	DRAFT.mkdir(parents=True, exist_ok=True)
	out_path = DRAFT / out_name
	out.save(out_path)
	ctx.release()
	print("wrote", out_path)
	return out


def main():
	a = render(lunar_parts(), "lunar_shade.png", "lunar_shade_3d.png", size=(900, 1200), yaw=38, pitch=12, bg=(0.03, 0.04, 0.08, 1))
	render(lunar_parts(), "lunar_shade.png", "lunar_shade_3d_alt.png", size=(900, 1200), yaw=-42, pitch=10, bg=(0.03, 0.04, 0.08, 1))
	b = render(stalker_parts(), "dust_stalker.png", "dust_stalker_3d.png", size=(1100, 850), yaw=45, pitch=22, bg=(0.10, 0.05, 0.03, 1))
	render(stalker_parts(), "dust_stalker.png", "dust_stalker_3d_alt.png", size=(1100, 850), yaw=-48, pitch=18, bg=(0.10, 0.05, 0.03, 1))

	sheet = Image.new("RGBA", (2100, 1250), (14, 12, 18, 255))
	aa = a.resize((900, 1200), Image.NEAREST)
	bb = b.resize((1100, 850), Image.NEAREST)
	sheet.paste(aa, (40, 30), aa)
	sheet.paste(bb, (980, 200), bb)
	ImageDraw.Draw(sheet).text((40, 8), "In-game textures only  ·  lunar_shade.png  |  dust_stalker.png", fill=(230, 235, 245, 255))
	sheet.save(DRAFT / "_family_3d.png")
	print("wrote", DRAFT / "_family_3d.png")


if __name__ == "__main__":
	main()

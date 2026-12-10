"""
Restore planet/moon GUI icons as opaque 16x16 CUBES from a known-good jar.

Prefer: galacticube-fabric-2.0.5.jar (full squares).
Never write circular / droplet silhouettes.
"""
from __future__ import annotations

import io
import random
from pathlib import Path
from zipfile import ZipFile

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
GUI = ROOT / "src/main/resources/assets/galacticube/textures/gui"
DEFAULT_JAR = ROOT / "build/libs/galacticube-fabric-2.0.5.jar"
PREFIX = "assets/galacticube/textures/gui/"


def clamp(v: int, lo: int = 0, hi: int = 255) -> int:
	return max(lo, min(hi, int(v)))


def make_square(base: tuple[int, int, int], accent: tuple[int, int, int], seed: int) -> Image.Image:
	rnd = random.Random(seed)
	img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
	px = img.load()
	for y in range(16):
		for x in range(16):
			c = list(base)
			if rnd.random() < 0.15:
				c = list(accent)
			n = rnd.randint(-18, 18)
			c = [clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n)]
			if x + y > 20:
				c = [clamp(v * 0.72) for v in c]
			elif x + y < 8:
				c = [clamp(v * 1.12) for v in c]
			px[x, y] = (c[0], c[1], c[2], 255)
	return img


def main() -> None:
	jar = DEFAULT_JAR
	if not jar.exists():
		raise SystemExit(f"Missing jar: {jar}")

	restored = 0
	with ZipFile(jar) as z:
		for name in z.namelist():
			if not name.startswith(PREFIX) or not name.endswith(".png"):
				continue
			rel = name[len(PREFIX) :]
			if not (
				rel.startswith("planet_")
				or rel.startswith("moon_")
				or rel in ("phobos.png", "deimos.png")
			):
				continue
			(GUI / rel).write_bytes(z.read(name))
			restored += 1

	deedee = GUI / "planet_deedee.png"
	if not deedee.exists() or Image.open(deedee).convert("RGBA").getpixel((0, 0))[3] < 255:
		make_square((28, 22, 36), (90, 40, 120), 999).save(deedee)

	# verify no circles
	bad = []
	for p in list(GUI.glob("planet_*.png")) + list(GUI.glob("moon_*.png")) + [
		GUI / "phobos.png",
		GUI / "deimos.png",
	]:
		if not p.exists():
			continue
		im = Image.open(p).convert("RGBA")
		opaque = sum(1 for y in range(im.height) for x in range(im.width) if im.getpixel((x, y))[3] > 128)
		if opaque != im.width * im.height:
			bad.append((p.name, opaque))
	print(f"restored {restored} from {jar.name}")
	if bad:
		raise SystemExit(f"non-square icons: {bad}")
	print("all planet/moon GUI icons are full opaque squares")


if __name__ == "__main__":
	main()

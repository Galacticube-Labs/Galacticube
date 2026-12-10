"""Generate Ad Astra-inspired suit HUD textures (original art)."""
from PIL import Image, ImageDraw
import os

OUT = os.path.join(
	os.path.dirname(__file__),
	"..",
	"src",
	"main",
	"resources",
	"assets",
	"galacticube",
	"textures",
	"gui",
	"hud",
)
os.makedirs(OUT, exist_ok=True)


def dark_panel(w, h, radius=3):
	im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
	d = ImageDraw.Draw(im)
	d.rounded_rectangle(
		[0, 0, w - 1, h - 1],
		radius=radius,
		fill=(18, 22, 28, 230),
		outline=(70, 82, 96, 255),
		width=1,
	)
	d.rounded_rectangle(
		[3, 3, w - 4, h - 4],
		radius=2,
		fill=(8, 10, 14, 220),
		outline=(40, 48, 58, 255),
		width=1,
	)
	for cx, cy in [(2, 2), (w - 3, 2), (2, h - 3), (w - 3, h - 3)]:
		d.ellipse([cx - 1, cy - 1, cx + 1, cy + 1], fill=(120, 130, 140, 255))
	d.line([4, 4, w - 5, 4], fill=(90, 105, 120, 120))
	return im


# Oxygen tank empty 62x52
ox_e = dark_panel(62, 52, 4)
d = ImageDraw.Draw(ox_e)
for i in range(5):
	yy = 8 + i * 9
	d.line([5, yy, 9, yy], fill=(90, 110, 130, 180))
	d.line([52, yy, 56, yy], fill=(90, 110, 130, 180))
d.ellipse([46, 6, 54, 14], outline=(80, 160, 200, 160), width=1)
d.ellipse([49, 8, 53, 12], fill=(60, 140, 190, 100))
ox_e.save(os.path.join(OUT, "oxygen_tank_empty.png"))

# Oxygen tank full
ox_f = Image.new("RGBA", (62, 52), (0, 0, 0, 0))
d = ImageDraw.Draw(ox_f)
for y in range(4, 48):
	t = (y - 4) / 44.0
	r = int(20 + 30 * (1 - t))
	g = int(140 + 60 * (1 - t))
	b = int(200 + 40 * (1 - t))
	d.line([5, y, 56, y], fill=(r, g, b, 210))
for y in range(10, 46, 6):
	d.line([8, y, 20, y], fill=(180, 230, 255, 70))
d.line([5, 5, 56, 5], fill=(200, 240, 255, 160))
ox_f.save(os.path.join(OUT, "oxygen_tank.png"))

# Battery empty 49x27
bat_e = dark_panel(49, 27, 3)
d = ImageDraw.Draw(bat_e)
d.rectangle([46, 9, 48, 17], fill=(100, 110, 120, 255))
for x in [14, 25, 36]:
	d.line([x, 6, x, 20], fill=(50, 58, 68, 160))
d.polygon(
	[(8, 14), (12, 8), (11, 13), (15, 13), (10, 20), (11, 15)],
	outline=(180, 160, 60, 100),
)
bat_e.save(os.path.join(OUT, "battery_empty.png"))

# Battery full
bat_f = Image.new("RGBA", (49, 27), (0, 0, 0, 0))
d = ImageDraw.Draw(bat_f)
for x in range(4, 45):
	t = (x - 4) / 41.0
	r = int(220 - 40 * t)
	g = int(140 - 30 * t)
	b = int(20 + 10 * t)
	d.line([x, 5, x, 21], fill=(r, g, b, 220))
d.line([4, 5, 44, 5], fill=(255, 220, 120, 140))
d.rectangle([46, 9, 48, 17], fill=(255, 200, 80, 200))
bat_f.save(os.path.join(OUT, "battery.png"))

print("wrote", OUT)
for f in sorted(os.listdir(OUT)):
	im = Image.open(os.path.join(OUT, f))
	print(f, im.size)

from PIL import Image

im = Image.new("RGBA", (20, 40), (0, 0, 0, 0))


def draw_btn(y0: int, hover: bool) -> None:
	if hover:
		face = (110, 110, 110, 255)
		hi = (170, 170, 170, 255)
		lo = (55, 55, 55, 255)
		c = (148, 168, 235, 255)
	else:
		face = (90, 90, 90, 255)
		hi = (150, 150, 150, 255)
		lo = (40, 40, 40, 255)
		c = (114, 137, 218, 255)
	border = (0, 0, 0, 255)
	eye = (255, 255, 255, 255)

	for yy in range(20):
		for xx in range(20):
			im.putpixel((xx, y0 + yy), face)
	for i in range(20):
		im.putpixel((i, y0), border)
		im.putpixel((i, y0 + 19), border)
		im.putpixel((0, y0 + i), border)
		im.putpixel((19, y0 + i), border)
	for i in range(1, 19):
		im.putpixel((i, y0 + 1), hi)
		im.putpixel((1, y0 + i), hi)
		im.putpixel((i, y0 + 18), lo)
		im.putpixel((18, y0 + i), lo)

	body = [
		"........",
		"..####..",
		".######.",
		".##..##.",
		".######.",
		".##..##.",
		"..####..",
		".##..##.",
		".#....#.",
		"........",
	]
	ox, oy = 6, 5
	for j, row in enumerate(body):
		for i, ch in enumerate(row):
			if ch == "#":
				im.putpixel((ox + i, y0 + oy + j), c)
	im.putpixel((ox + 2, y0 + oy + 3), eye)
	im.putpixel((ox + 5, y0 + oy + 3), eye)


draw_btn(0, False)
draw_btn(20, True)

out = r"d:\Galacticube\src\main\resources\assets\galacticube\textures\gui\discord_button.png"
im.save(out)
print("wrote", out, im.size)

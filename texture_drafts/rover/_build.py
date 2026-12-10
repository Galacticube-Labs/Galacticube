"""Hand-authored 128² rover atlas. Structured panels, not noise."""
from PIL import Image

S = 128
img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
px = img.load()

def fill(x0, y0, x1, y1, c):
    for y in range(y0, y1):
        for x in range(x0, x1):
            if 0 <= x < S and 0 <= y < S:
                px[x, y] = c

def panel(x0, y0, w, h, base, hi, sh, line, step=8):
    fill(x0, y0, x0 + w, y0 + h, base)
    # top-left light, bottom-right cool shadow
    for y in range(h):
        for x in range(w):
            if x < 2 or y < 2:
                px[x0 + x, y0 + y] = hi
            elif x >= w - 2 or y >= h - 2:
                px[x0 + x, y0 + y] = sh
            elif (x % step == 0) or (y % step == 0):
                px[x0 + x, y0 + y] = line

# Silver chassis panels
panel(0, 0, 64, 48, (168, 172, 178, 255), (214, 210, 198, 255), (78, 86, 104, 255), (96, 102, 116, 255), 8)
# Dark frame
panel(0, 48, 32, 40, (62, 66, 76, 255), (110, 114, 124, 255), (32, 34, 42, 255), (40, 44, 54, 255), 6)
# Ochre seats
panel(32, 48, 32, 40, (176, 112, 64, 255), (214, 156, 96, 255), (96, 52, 32, 255), (120, 68, 40, 255), 6)
# Gold thermal blanket
panel(64, 0, 40, 40, (186, 146, 64, 255), (230, 196, 110, 255), (110, 72, 28, 255), (140, 96, 36, 255), 8)
# Console
panel(64, 48, 32, 32, (36, 40, 50, 255), (70, 78, 92, 255), (16, 18, 24, 255), (24, 28, 36, 255), 8)
# Cyan readout
fill(72, 56, 84, 64, (64, 176, 186, 255))
fill(73, 57, 83, 63, (140, 220, 224, 255))
# Rubber tire
panel(0, 96, 40, 32, (28, 30, 34, 255), (72, 74, 80, 255), (12, 12, 14, 255), (48, 50, 56, 255), 4)
# Hub metal
panel(40, 96, 24, 32, (150, 154, 162, 255), (210, 206, 196, 255), (70, 76, 90, 255), (90, 96, 108, 255), 4)
# White dish
panel(104, 0, 24, 24, (214, 216, 220, 255), (240, 238, 232, 255), (140, 146, 158, 255), (170, 174, 182, 255), 6)
# Orange stripe accent
fill(0, 88, 64, 94, (196, 92, 36, 255))
fill(0, 89, 64, 93, (230, 130, 52, 255))

img.save(r"d:\Galacticube\texture_drafts\rover\planetary_rover.png")
# 4x preview
img.resize((512, 512), Image.NEAREST).save(r"d:\Galacticube\texture_drafts\rover\_preview.png")
print("wrote rover atlas")

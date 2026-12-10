"""
Generate 16x16 pixel-art icons for the Galacticube main menu:
  - icon_language.png  (globe)
  - icon_accessibility.png (person figure)
"""
from PIL import Image, ImageDraw
import os

out_dir = os.path.join(os.path.dirname(__file__), '..',
                       'src', 'main', 'resources', 'assets', 'galacticube', 'textures', 'gui')
os.makedirs(out_dir, exist_ok=True)

# ─── Language icon: globe with meridians ───
img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(img)

# Main circle (globe outline)
d.ellipse([2, 2, 13, 13], outline=(100, 190, 255, 255), width=1)
# Fill inside with dark blue
d.ellipse([3, 3, 12, 12], fill=(15, 40, 80, 180))
# Horizontal lines (latitude)
d.line([(3, 5), (12, 5)], fill=(70, 160, 240, 180), width=1)
d.line([(2, 8), (13, 8)], fill=(70, 160, 240, 180), width=1)
d.line([(3, 11), (12, 11)], fill=(70, 160, 240, 180), width=1)
# Vertical center meridian
d.line([(8, 2), (8, 13)], fill=(70, 160, 240, 180), width=1)
# Curved meridian left
for y in range(3, 13):
    offset = int(2.5 * (1 - ((y - 8) / 5.0) ** 2) ** 0.5) if abs(y - 8) <= 5 else 0
    px = 8 - offset - 1
    if 2 <= px <= 13:
        img.putpixel((px, y), (70, 160, 240, 140))
# Curved meridian right
for y in range(3, 13):
    offset = int(2.5 * (1 - ((y - 8) / 5.0) ** 2) ** 0.5) if abs(y - 8) <= 5 else 0
    px = 8 + offset + 1
    if 2 <= px <= 13:
        img.putpixel((px, y), (70, 160, 240, 140))
# Re-draw outline on top for crispness
d.ellipse([2, 2, 13, 13], outline=(100, 190, 255, 255), width=1)
# Small highlight
img.putpixel((5, 4), (180, 220, 255, 200))
img.putpixel((6, 4), (160, 210, 255, 160))

img.save(os.path.join(out_dir, 'icon_language.png'))
print("Saved icon_language.png")

# ─── Accessibility icon: stylized person ───
img2 = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
d2 = ImageDraw.Draw(img2)

accent = (100, 190, 255, 255)
body = (100, 190, 255, 230)

# Head (circle)
d2.ellipse([6, 1, 9, 4], fill=accent)

# Body (vertical line from neck)
d2.line([(8, 5), (8, 10)], fill=body, width=1)
# Make body 2px wide
d2.line([(7, 5), (7, 10)], fill=body, width=1)

# Arms (horizontal, slightly angled outward)
d2.line([(3, 5), (7, 7)], fill=body, width=1)
d2.line([(12, 5), (8, 7)], fill=body, width=1)
# Arm ends (hands)
img2.putpixel((3, 5), accent)
img2.putpixel((12, 5), accent)

# Legs (V shape)
d2.line([(7, 10), (4, 14)], fill=body, width=1)
d2.line([(8, 10), (11, 14)], fill=body, width=1)
# Feet
img2.putpixel((4, 14), accent)
img2.putpixel((3, 14), accent)
img2.putpixel((11, 14), accent)
img2.putpixel((12, 14), accent)

# Subtle glow ring around the person
d2.ellipse([1, 0, 14, 15], outline=(100, 190, 255, 60), width=1)

img2.save(os.path.join(out_dir, 'icon_accessibility.png'))
print("Saved icon_accessibility.png")

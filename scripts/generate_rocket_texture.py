"""
Generate a pixel-art rocket texture (64x32, transparent PNG)
facing RIGHT (horizontal) for the Galacticube main menu.
"""
from PIL import Image, ImageDraw
import os

W, H = 64, 32
img = Image.new('RGBA', (W, H), (0, 0, 0, 0))
draw = ImageDraw.Draw(img)

# Rocket faces RIGHT. Body centered vertically.
cy = H // 2  # 16

# ── Nose cone (right side, pointy) ──
draw.polygon([(52, cy), (44, cy - 6), (44, cy + 6)], fill=(235, 60, 20))
draw.polygon([(50, cy), (44, cy - 4), (44, cy + 2)], fill=(255, 90, 40))  # highlight

# ── Body ──
draw.rectangle([20, cy - 6, 44, cy + 6], fill=(195, 205, 220))
# Body shadow (top)
draw.rectangle([20, cy - 6, 44, cy - 4], fill=(170, 180, 198))
# Body highlight (bottom-center)
draw.rectangle([20, cy + 4, 44, cy + 6], fill=(175, 185, 200))
# Body bright center strip
draw.rectangle([20, cy - 2, 44, cy + 2], fill=(210, 218, 232))

# ── Blue stripe ──
draw.rectangle([32, cy - 6, 36, cy + 6], fill=(0, 120, 200))

# ── Window ──
draw.rectangle([38, cy - 3, 42, cy + 3], fill=(40, 140, 240))
draw.rectangle([39, cy - 2, 41, cy + 1], fill=(100, 185, 255))  # highlight

# ── Top fin ──
draw.polygon([(22, cy - 6), (30, cy - 6), (24, cy - 12)], fill=(110, 115, 130))
draw.polygon([(23, cy - 6), (29, cy - 6), (25, cy - 11)], fill=(130, 135, 150))

# ── Bottom fin ──
draw.polygon([(22, cy + 6), (30, cy + 6), (24, cy + 12)], fill=(90, 95, 108))
draw.polygon([(23, cy + 6), (29, cy + 6), (25, cy + 11)], fill=(110, 115, 128))

# ── Engine nozzle (left side) ──
draw.rectangle([16, cy - 5, 20, cy + 5], fill=(70, 75, 90))
draw.rectangle([17, cy - 3, 20, cy + 3], fill=(85, 90, 105))

# ── Static exhaust flame (left of nozzle) ──
draw.polygon([(16, cy - 4), (16, cy + 4), (6, cy + 2), (4, cy), (6, cy - 2)], fill=(255, 160, 30, 200))
draw.polygon([(16, cy - 2), (16, cy + 2), (8, cy + 1), (6, cy), (8, cy - 1)], fill=(255, 230, 80, 220))
# Outer glow
draw.polygon([(17, cy - 6), (17, cy + 6), (2, cy + 3), (0, cy), (2, cy - 3)], fill=(255, 100, 10, 100))

# Save
out_dir = os.path.join(os.path.dirname(__file__), '..',
                        'src', 'main', 'resources', 'assets', 'galacticube', 'textures', 'gui')
os.makedirs(out_dir, exist_ok=True)
out_path = os.path.join(out_dir, 'rocket_menu.png')
img.save(out_path)
print(f"Saved rocket texture to {out_path} ({W}x{H})")

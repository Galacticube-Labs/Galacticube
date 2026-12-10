"""
Generate CORRECT boss entity textures matching actual model UV layouts.

Sand Golem model (64x64 texture):
  Head:  10x8x10 -> uv(0,0)   — top: (10,0)-(20,10), front: (10,10)-(20,18), etc.
  Body:  14x16x8 -> uv(0,18)  — front: (8,26)-(22,42), etc.
  RArm:  6x18x6  -> uv(44,0)  — front: (50,6)-(56,24), etc.
  LArm:  6x18x6  -> uv(44,24) — front: (50,30)-(56,48), etc.
  RLeg:  6x14x6  -> uv(0,42)  — front: (6,48)-(12,62), etc.
  LLeg:  6x14x6  -> uv(24,42) — front: (30,48)-(36,62), etc.

Infernium model (64x64 texture):
  Head:  10x10x10 -> uv(0,0)
  Body:  16x18x10 -> uv(0,20)
  RArm:  7x20x7  -> uv(44,0)
  LArm:  7x20x7  -> uv(44,27)
  RLeg:  7x14x7  -> uv(0,48)
  LLeg:  7x14x7  -> uv(28,48)
"""
import os, random
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(__file__), "..")
TEX_ENTITY = os.path.join(ROOT, "src", "main", "resources", "assets", "galacticube", "textures", "entity")
os.makedirs(TEX_ENTITY, exist_ok=True)

def noise_color(rnd, base, var=12):
    return tuple(max(0, min(255, c + rnd.randint(-var, var))) for c in base)

def fill_rect_noise(d, rnd, x1, y1, x2, y2, base, var=12):
    """Fill a rectangle with noisy color."""
    for y in range(y1, y2):
        for x in range(x1, x2):
            d.point((x, y), fill=noise_color(rnd, base, var))

def draw_box_uv(d, rnd, u, v, w, h, depth, color, var=12,
                eye_positions=None, eye_color=None, detail_fn=None):
    """
    Draw standard MC box UV layout at (u,v) for a box of size (w x h x depth).
    MC UV layout for a box WxHxD:
      Row 0 (y = v .. v+depth):       [depth x depth pad] [W x depth TOP] [W x depth BOTTOM] ...
      Row 1 (y = v+depth .. v+depth+h): [depth x h RIGHT] [W x h FRONT] [depth x h LEFT] [W x h BACK]

    Specifically:
      Top:    (u+depth, v) to (u+depth+w, v+depth)
      Bottom: (u+depth+w, v) to (u+depth+2*w, v+depth)  — actually (u+depth+w, v+depth) but Minecraft is weird
      Right:  (u, v+depth) to (u+depth, v+depth+h)
      Front:  (u+depth, v+depth) to (u+depth+w, v+depth+h)
      Left:   (u+depth+w, v+depth) to (u+depth+w+depth, v+depth+h)
      Back:   (u+depth+w+depth, v+depth) to (u+2*depth+2*w, v+depth+h)  — actually (u+depth*2+w, v+depth)
    """
    # Top face
    fill_rect_noise(d, rnd, u + depth, v, u + depth + w, v + depth, color, var)
    # Bottom face (slightly darker)
    dark = tuple(max(0, c - 20) for c in color)
    fill_rect_noise(d, rnd, u + depth + w, v, u + depth + w + w, v + depth, dark, var)
    # Right face
    fill_rect_noise(d, rnd, u, v + depth, u + depth, v + depth + h, color, var)
    # Front face
    fill_rect_noise(d, rnd, u + depth, v + depth, u + depth + w, v + depth + h, color, var)
    # Left face
    fill_rect_noise(d, rnd, u + depth + w, v + depth, u + depth + w + depth, v + depth + h, color, var)
    # Back face
    fill_rect_noise(d, rnd, u + depth + w + depth, v + depth, u + 2 * depth + 2 * w, v + depth + h, color, var)

    # Draw eyes on front face if specified
    if eye_positions and eye_color:
        front_x = u + depth
        front_y = v + depth
        for ex, ey in eye_positions:
            d.point((front_x + ex, front_y + ey), fill=eye_color)
            # Glow
            for dx2, dy2 in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
                px, py = front_x + ex + dx2, front_y + ey + dy2
                if u + depth <= px < u + depth + w and v + depth <= py < v + depth + h:
                    cur = d._image.getpixel((px, py))
                    if cur[3] > 0:
                        blend = tuple(min(255, (c1 + c2) // 2) for c1, c2 in zip(cur[:3], eye_color[:3])) + (255,)
                        d.point((px, py), fill=blend)

    if detail_fn:
        detail_fn(d, rnd, u, v, w, h, depth)


# ══════════════════════════════════════
# SAND GOLEM (64x64)
# ══════════════════════════════════════
def gen_sand_golem():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(7007)

    sand = (190, 155, 95)
    dark_sand = (140, 110, 65)
    light_sand = (220, 190, 130)
    eye = (255, 180, 40, 255)

    # Head: 10x8x10 at uv(0,0)
    draw_box_uv(d, rnd, 0, 0, 10, 8, 10, sand, 10,
                eye_positions=[(3, 3), (4, 3), (6, 3), (7, 3)],
                eye_color=eye)

    # Body: 14x16x8 at uv(0,18)
    def body_detail(d, rnd, u, v, w, h, depth):
        # Rune symbols on front
        front_x, front_y = u + depth, v + depth
        rune_color = (200, 160, 50, 200)
        # Simple rune pattern
        for ry in range(4, 12, 2):
            for rx in [3, 5, 7, 9, 11]:
                if rnd.random() < 0.35:
                    d.point((front_x + rx, front_y + ry), fill=rune_color)
    draw_box_uv(d, rnd, 0, 18, 14, 16, 8, dark_sand, 10, detail_fn=body_detail)

    # Right arm: 6x18x6 at uv(44,0)
    draw_box_uv(d, rnd, 44, 0, 6, 18, 6, sand, 10)
    # Left arm: 6x18x6 at uv(44,24)
    draw_box_uv(d, rnd, 44, 24, 6, 18, 6, sand, 10)

    # Right leg: 6x14x6 at uv(0,42)
    draw_box_uv(d, rnd, 0, 42, 6, 14, 6, dark_sand, 8)
    # Left leg: 6x14x6 at uv(24,42)
    draw_box_uv(d, rnd, 24, 42, 6, 14, 6, dark_sand, 8)

    # Add sand cracks/weathering
    for _ in range(40):
        px, py = rnd.randint(0, 63), rnd.randint(0, 63)
        cur = img.getpixel((px, py))
        if cur[3] > 0:
            cracked = tuple(max(0, c - rnd.randint(20, 40)) for c in cur[:3]) + (255,)
            d.point((px, py), fill=cracked)

    return img

# ══════════════════════════════════════
# INFERNIUM (64x64)
# ══════════════════════════════════════
def gen_infernium():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(9010)

    obsidian = (35, 20, 30)
    magma = (170, 55, 15)
    lava = (255, 140, 30)
    eye = (255, 200, 50, 255)

    # Head: 10x10x10 at uv(0,0)
    draw_box_uv(d, rnd, 0, 0, 10, 10, 10, obsidian, 10,
                eye_positions=[(3, 4), (4, 4), (6, 4), (7, 4)],
                eye_color=eye)

    # Body: 16x18x10 at uv(0,20)
    def body_lava(d, rnd, u, v, w, h, depth):
        # Lava cracks on front and sides
        front_x, front_y = u + depth, v + depth
        for _ in range(8):
            sx = rnd.randint(1, w - 2)
            sy = rnd.randint(2, h - 2)
            for i in range(rnd.randint(2, 5)):
                px = min(w - 1, max(0, sx + rnd.randint(-1, 1)))
                py = min(h - 1, max(0, sy + rnd.randint(0, 1)))
                d.point((front_x + px, front_y + py), fill=noise_color(rnd, lava, 25))
                sx, sy = px, py
    draw_box_uv(d, rnd, 0, 20, 16, 18, 10, obsidian, 10, detail_fn=body_lava)

    # Right arm: 7x20x7 at uv(44,0)
    draw_box_uv(d, rnd, 44, 0, 7, 20, 7, obsidian, 8)
    # Lava veins on arms
    for _ in range(3):
        px = rnd.randint(44, 63)
        py = rnd.randint(0, 26)
        cur = img.getpixel((px, py))
        if cur[3] > 0:
            d.point((px, py), fill=noise_color(rnd, magma, 15))

    # Left arm: 7x20x7 at uv(44,27)
    draw_box_uv(d, rnd, 44, 27, 7, 20, 7, obsidian, 8)

    # Right leg: 7x14x7 at uv(0,48)
    draw_box_uv(d, rnd, 0, 48, 7, 14, 7, obsidian, 8)
    # Left leg: 7x14x7 at uv(28,48)
    draw_box_uv(d, rnd, 28, 48, 7, 14, 7, obsidian, 8)

    # Random magma spots
    for _ in range(30):
        px, py = rnd.randint(0, 63), rnd.randint(0, 63)
        cur = img.getpixel((px, py))
        if cur[3] > 0 and rnd.random() < 0.4:
            d.point((px, py), fill=noise_color(rnd, magma, 20))

    return img

# ══════════════════════════════════════
# ASH WANDERER (64x64) — uses Zombie UV layout
# Zombie UV: head 8x8x8 at (0,0), body 8x12x4 at (16,16),
#   rarm 4x12x4 at (40,16), larm 4x12x4 at (32,48),
#   rleg 4x12x4 at (0,16), lleg 4x12x4 at (16,48)
# ══════════════════════════════════════
def gen_ash_wanderer():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(9020)

    ash = (85, 80, 75)
    dark_ash = (55, 52, 48)
    ember = (200, 90, 30, 255)

    # Head: 8x8x8 at (0,0)
    draw_box_uv(d, rnd, 0, 0, 8, 8, 8, ash, 8,
                eye_positions=[(2, 4), (5, 4)],
                eye_color=ember)

    # Body: 8x12x4 at (16,16)
    draw_box_uv(d, rnd, 16, 16, 8, 12, 4, dark_ash, 8)

    # Right arm: 4x12x4 at (40,16)
    draw_box_uv(d, rnd, 40, 16, 4, 12, 4, ash, 6)
    # Left arm: 4x12x4 at (32,48)
    draw_box_uv(d, rnd, 32, 48, 4, 12, 4, ash, 6)

    # Right leg: 4x12x4 at (0,16)
    draw_box_uv(d, rnd, 0, 16, 4, 12, 4, dark_ash, 6)
    # Left leg: 4x12x4 at (16,48)
    draw_box_uv(d, rnd, 16, 48, 4, 12, 4, dark_ash, 6)

    # Ember particles scattered
    for _ in range(15):
        px, py = rnd.randint(0, 63), rnd.randint(0, 63)
        cur = img.getpixel((px, py))
        if cur[3] > 0 and rnd.random() < 0.3:
            d.point((px, py), fill=noise_color(rnd, (180, 80, 25), 20))

    return img

# ══════════════════════════════════════
# MUMMY (64x64) — uses Zombie UV layout
# ══════════════════════════════════════
def gen_mummy():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    rnd = random.Random(8080)

    bandage = (195, 185, 160)
    dark_band = (150, 140, 115)
    skin = (80, 60, 45)
    eye = (180, 160, 50, 255)

    # Head: 8x8x8 at (0,0)
    draw_box_uv(d, rnd, 0, 0, 8, 8, 8, bandage, 8,
                eye_positions=[(2, 4), (5, 4)],
                eye_color=eye)
    # Bandage lines on front of head
    front_x, front_y = 8, 8
    for y in [9, 11, 13]:
        for x in range(front_x, front_x + 8):
            if rnd.random() < 0.6:
                d.point((x, y), fill=noise_color(rnd, dark_band, 8))

    # Body: 8x12x4 at (16,16)
    draw_box_uv(d, rnd, 16, 16, 8, 12, 4, bandage, 8)
    # Bandage criss-cross on body front
    for y in range(20, 32, 2):
        for x in range(20, 28):
            if rnd.random() < 0.4:
                d.point((x, y), fill=noise_color(rnd, dark_band, 6))
    # Dark skin showing through
    for _ in range(5):
        px = rnd.randint(20, 27)
        py = rnd.randint(20, 31)
        d.point((px, py), fill=noise_color(rnd, skin, 10))

    # Right arm: 4x12x4 at (40,16)
    draw_box_uv(d, rnd, 40, 16, 4, 12, 4, bandage, 6)
    # Left arm: 4x12x4 at (32,48)
    draw_box_uv(d, rnd, 32, 48, 4, 12, 4, bandage, 6)

    # Right leg: 4x12x4 at (0,16)
    draw_box_uv(d, rnd, 0, 16, 4, 12, 4, dark_band, 6)
    # Left leg: 4x12x4 at (16,48)
    draw_box_uv(d, rnd, 16, 48, 4, 12, 4, dark_band, 6)

    return img

# Save all
gen_sand_golem().save(os.path.join(TEX_ENTITY, "sand_golem.png"))
print("  [boss tex] sand_golem.png")
gen_infernium().save(os.path.join(TEX_ENTITY, "infernium.png"))
print("  [boss tex] infernium.png")
gen_ash_wanderer().save(os.path.join(TEX_ENTITY, "ash_wanderer.png"))
print("  [entity tex] ash_wanderer.png")
gen_mummy().save(os.path.join(TEX_ENTITY, "mummy.png"))
print("  [entity tex] mummy.png")
print("\nAll boss textures regenerated with correct UV mapping!")

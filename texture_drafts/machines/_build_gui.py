"""Polished 256x256 machine GUI atlases — vanilla-like clarity, dark Galacticube chrome."""
from pathlib import Path
from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parent
ASSETS = OUT.parents[1] / "src" / "main" / "resources" / "assets" / "galacticube" / "textures" / "gui"

# Softer chrome (less muddy than first draft)
OUTER = (72, 78, 92, 255)
OUTER_HI = (118, 126, 144, 255)
OUTER_LO = (36, 40, 50, 255)
INNER = (198, 198, 198, 255)       # light inventory area like vanilla
INNER_EDGE = (160, 160, 160, 255)
SLOT = (8, 8, 8, 255)
SLOT_IN = (55, 55, 55, 255)
TITLE = (64, 64, 64, 255)
AMBER = (240, 180, 50, 255)
AMBER_D = (140, 80, 16, 255)
CYAN = (70, 210, 230, 255)
CYAN_D = (20, 110, 130, 255)
GOLD = (255, 214, 90, 255)
FLAME = (255, 150, 30, 255)
FLAME_C = (255, 220, 120, 255)


def panel(draw):
    # Outer frame 176x166
    draw.rectangle([0, 0, 175, 165], fill=OUTER)
    draw.line([(0, 0), (175, 0)], fill=OUTER_HI)
    draw.line([(0, 0), (0, 165)], fill=OUTER_HI)
    draw.line([(0, 165), (175, 165)], fill=OUTER_LO)
    draw.line([(175, 0), (175, 165)], fill=OUTER_LO)
    # Light inner (player + machine zone)
    draw.rectangle([3, 3, 172, 162], fill=INNER)
    draw.rectangle([4, 4, 171, 161], outline=INNER_EDGE)


def slot(draw, x, y):
    # Classic 18x18 slot well
    draw.rectangle([x - 1, y - 1, x + 16, y + 16], fill=(255, 255, 255, 255))
    draw.rectangle([x, y, x + 15, y + 15], fill=SLOT)
    draw.rectangle([x + 1, y + 1, x + 14, y + 14], fill=SLOT_IN)


def player_inv(draw):
    for row in range(3):
        for col in range(9):
            slot(draw, 7 + col * 18, 83 + row * 18)
    for col in range(9):
        slot(draw, 7 + col * 18, 141)


def energy_bar_track(draw, x=151, y=16):
    draw.rectangle([x - 1, y - 1, x + 13, y + 53], fill=OUTER_LO)
    draw.rectangle([x, y, x + 12, y + 52], fill=SLOT)
    # atlas fill widget at u=176 (14x52)
    draw.rectangle([176, 0, 189, 51], fill=AMBER)
    # cyan fill alt at u=192
    draw.rectangle([192, 0, 205, 51], fill=CYAN)


def flame_widget(draw):
    # empty at 176,54 — filled flame sprite 14x14
    draw.rectangle([176, 54, 189, 67], fill=(0, 0, 0, 0))
    # filled flame pixels
    pts = [
        (182, 54), (181, 55), (183, 55),
        (180, 56), (182, 56), (184, 56),
        (179, 57), (181, 57), (183, 57), (185, 57),
        (178, 58), (180, 58), (182, 58), (184, 58), (186, 58),
        (179, 59), (181, 59), (183, 59), (185, 59),
        (180, 60), (182, 60), (184, 60),
        (181, 61), (183, 61),
        (182, 62),
    ]
    for x, y in pts:
        draw.point((x, y), fill=FLAME if y > 57 else FLAME_C)
    # core
    draw.point((182, 59), fill=FLAME_C)
    draw.point((182, 60), fill=(255, 255, 200, 255))


def base():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    panel(draw)
    player_inv(draw)
    return img, draw


def coal_generator():
    img, draw = base()
    slot(draw, 55, 52)
    # machine window
    draw.rectangle([79, 18, 131, 70], fill=OUTER)
    draw.rectangle([81, 20, 129, 68], fill=(40, 44, 54, 255))
    # engine block glyph
    draw.rectangle([96, 32, 114, 56], fill=AMBER_D)
    draw.rectangle([99, 35, 111, 50], fill=AMBER)
    draw.rectangle([102, 38, 108, 44], fill=GOLD)
    energy_bar_track(draw)
    flame_widget(draw)
    # remapped fill for amber on right of atlas used by screen at 176
    draw.rectangle([176, 0, 189, 51], fill=AMBER)
    img.save(ASSETS / "coal_generator.png")


def charger():
    img, draw = base()
    slot(draw, 79, 34)
    draw.ellipse([68, 23, 107, 62], outline=CYAN_D, width=2)
    draw.ellipse([70, 25, 105, 60], outline=CYAN, width=1)
    energy_bar_track(draw)
    draw.rectangle([176, 0, 189, 51], fill=CYAN)
    img.save(ASSETS / "charger.png")


def solar_panel():
    img, draw = base()
    draw.rectangle([47, 17, 121, 71], fill=OUTER)
    draw.rectangle([49, 19, 119, 69], fill=(16, 32, 58, 255))
    for gy in range(22, 66, 9):
        for gx in range(52, 116, 9):
            draw.rectangle([gx, gy, gx + 7, gy + 7], fill=(48, 96, 160, 255))
            draw.point((gx + 1, gy + 1), fill=(160, 200, 240, 255))
    draw.line([(54, 24), (112, 64)], fill=(180, 220, 255, 180), width=1)
    energy_bar_track(draw)
    draw.rectangle([176, 0, 189, 51], fill=GOLD)
    img.save(ASSETS / "solar_panel.png")


def oxygen_distributor():
    img, draw = base()
    slot(draw, 79, 34)
    # O2 droplet
    draw.ellipse([44, 28, 66, 56], fill=CYAN_D)
    draw.ellipse([48, 32, 62, 48], fill=CYAN)
    draw.point((54, 36), fill=(200, 250, 255, 255))
    energy_bar_track(draw)
    draw.rectangle([176, 0, 189, 51], fill=CYAN)
    img.save(ASSETS / "oxygen_distributor.png")


def oxygen_dome():
    img, draw = base()
    slot(draw, 79, 34)
    # dome glyph left of slot
    draw.ellipse([40, 24, 70, 58], outline=CYAN, width=2)
    draw.ellipse([46, 30, 64, 52], fill=(180, 240, 255, 90))
    draw.rectangle([48, 50, 62, 58], fill=OUTER)
    energy_bar_track(draw)
    draw.rectangle([176, 0, 189, 51], fill=CYAN)
    # active bubble icon at 190,0
    draw.ellipse([190, 0, 207, 17], outline=CYAN, width=2)
    draw.ellipse([194, 4, 203, 13], fill=CYAN)
    img.save(ASSETS / "oxygen_dome.png")
    img.save(OUT / "gui_oxygen_dome.png")


def main():
    ASSETS.mkdir(parents=True, exist_ok=True)
    coal_generator()
    charger()
    solar_panel()
    oxygen_distributor()
    oxygen_dome()
    # Update screens that used 188/12 bar — regenerate note: bar fill is now at u=176, 14x52
    print("polished GUIs written")


if __name__ == "__main__":
    main()

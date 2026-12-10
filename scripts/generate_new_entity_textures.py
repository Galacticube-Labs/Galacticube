#!/usr/bin/env python3
"""
Generate textures for new dungeon bosses and guards.
Uses proper Minecraft biped UV layout from generate_mob_textures.py
Run from project root: python scripts/generate_new_entity_textures.py
"""

import os
import sys

# Add parent directory to path to import from generate_mob_textures.py
sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from PIL import Image, ImageDraw
from generate_mob_textures import (
    CubeUV, HEAD, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG,
    paint_cube, fill, outline, shade, draw_glow_eyes
)

# Define new entities with their color schemes
NEW_BOSSES = {
    # Mars & Venus
    "dust_titan": {"base": (139, 90, 43), "secondary": (160, 82, 45), "glow": (205, 133, 63)},
    "acid_leviathan": {"base": (50, 205, 50), "secondary": (34, 139, 34), "glow": (0, 255, 127)},
    # More moons
    "ice_colossus": {"base": (176, 224, 230), "secondary": (135, 206, 250), "glow": (240, 248, 255)},
    "primordial_warden": {"base": (105, 105, 105), "secondary": (128, 128, 128), "glow": (169, 169, 169)},
    "atmospheric_leviathan": {"base": (221, 160, 221), "secondary": (216, 191, 216), "glow": (238, 130, 238)},
    "abyssal_horror": {"base": (25, 25, 112), "secondary": (0, 0, 128), "glow": (72, 61, 139)},
    # Dwarf planets & asteroid belt
    "asteroid_golem": {"base": (112, 128, 144), "secondary": (119, 136, 153), "glow": (192, 192, 192)},
    "meteorite_leviathan": {"base": (47, 79, 79), "secondary": (105, 105, 105), "glow": (220, 20, 60)},
    # Interstellar
    "stellar_devastator": {"base": (255, 215, 0), "secondary": (255, 165, 0), "glow": (255, 69, 0)},
    "abyssal_kraken": {"base": (0, 105, 148), "secondary": (0, 149, 182), "glow": (70, 130, 180)},
}

NEW_GUARDS = {
    # Mars & Venus
    "dust_drone": {"base": (160, 82, 45), "secondary": (139, 69, 19), "glow": (210, 105, 30)},
    "pressure_warden": {"base": (255, 140, 0), "secondary": (255, 165, 0), "glow": (218, 165, 32)},
    # More moons
    "snow_wraith": {"base": (240, 248, 255), "secondary": (230, 230, 250), "glow": (255, 250, 250)},
    "stone_sentinel": {"base": (128, 128, 128), "secondary": (169, 169, 169), "glow": (192, 192, 192)},
    "gas_spirit": {"base": (221, 160, 221), "secondary": (216, 191, 216), "glow": (255, 182, 193)},
    "void_warden": {"base": (25, 25, 112), "secondary": (0, 0, 139), "glow": (75, 0, 130)},
    # Dwarf planets & asteroid belt
    "rock_drone": {"base": (139, 137, 137), "secondary": (150, 150, 150), "glow": (169, 169, 169)},
    "space_pirate": {"base": (139, 0, 0), "secondary": (178, 34, 34), "glow": (220, 20, 60)},
    # Interstellar
    "alien_drone": {"base": (0, 255, 127), "secondary": (50, 205, 50), "glow": (144, 238, 144)},
    "water_spirit": {"base": (64, 164, 223), "secondary": (135, 206, 250), "glow": (176, 224, 230)},
}

def create_boss_texture(colors):
    """Create a boss texture with the given color scheme."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base = colors["base"]
    secondary = colors["secondary"]
    glow = colors["glow"]
    
    paint_cube(draw, HEAD, base)
    paint_cube(draw, BODY, secondary)
    paint_cube(draw, RIGHT_ARM, secondary)
    paint_cube(draw, LEFT_ARM, secondary)
    paint_cube(draw, RIGHT_LEG, base)
    paint_cube(draw, LEFT_LEG, base)
    
    # Glowing eyes
    draw_glow_eyes(draw, HEAD.front, glow)
    
    # Chest glow on body front
    bx, by, _, _ = BODY.front
    fill(draw, bx + 3, by + 3, 2, 2, glow)
    
    return img

def create_guard_texture(colors):
    """Create a guard texture with the given color scheme."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base = colors["base"]
    secondary = colors["secondary"]
    glow = colors["glow"]
    
    paint_cube(draw, HEAD, base)
    paint_cube(draw, BODY, secondary)
    paint_cube(draw, RIGHT_ARM, secondary)
    paint_cube(draw, LEFT_ARM, secondary)
    paint_cube(draw, RIGHT_LEG, base)
    paint_cube(draw, LEFT_LEG, base)
    
    # Simple eyes
    hx, hy, _, _ = HEAD.front
    fill(draw, hx + 2, hy + 3, 2, 2, glow)
    fill(draw, hx + 5, hy + 3, 2, 2, glow)
    
    return img

def save_texture(img, output_dir, filename):
    """Save texture to the specified directory."""
    os.makedirs(output_dir, exist_ok=True)
    filepath = os.path.join(output_dir, filename)
    img.save(filepath)

def main():
    print("Generating textures for new dungeon entities...")
    
    # Generate boss textures
    print("\n=== Generating Boss Textures ===")
    for name, colors in NEW_BOSSES.items():
        texture = create_boss_texture(colors)
        output_dir = "src/main/resources/assets/galacticube/textures/entity/dungeon/boss"
        save_texture(texture, output_dir, f"{name}.png")
        print(f"  Created boss: {name}.png")
    
    # Generate guard textures
    print("\n=== Generating Guard Textures ===")
    for name, colors in NEW_GUARDS.items():
        texture = create_guard_texture(colors)
        output_dir = "src/main/resources/assets/galacticube/textures/entity/dungeon/guard"
        save_texture(texture, output_dir, f"{name}.png")
        print(f"  Created guard: {name}.png")
    
    print("\n✓ All entity textures generated successfully!")

if __name__ == "__main__":
    main()

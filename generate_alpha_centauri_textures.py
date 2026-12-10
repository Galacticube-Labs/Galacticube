#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Generate textures for Alpha Centauri planet blocks
"""
import sys
import os
from PIL import Image, ImageDraw, ImageFilter
import random

# Ensure UTF-8 encoding for output
if sys.stdout.encoding != 'utf-8':
    sys.stdout.reconfigure(encoding='utf-8')

def generate_stone_texture(name, base_color, size=16):
    """Generate stone texture for a planet"""
    img = Image.new('RGB', (size, size), base_color)
    pixels = img.load()
    
    # Add noise and texture
    for y in range(size):
        for x in range(size):
            r, g, b = base_color
            # Add random variation
            noise = random.randint(-15, 15)
            r = max(0, min(255, r + noise))
            g = max(0, min(255, g + noise))
            b = max(0, min(255, b + noise))
            pixels[x, y] = (r, g, b)
    
    # Add some darker spots for depth
    for _ in range(5):
        x = random.randint(0, size - 1)
        y = random.randint(0, size - 1)
        r, g, b = pixels[x, y]
        pixels[x, y] = (max(0, r - 30), max(0, g - 30), max(0, b - 30))
    
    # Add some lighter spots
    for _ in range(3):
        x = random.randint(0, size - 1)
        y = random.randint(0, size - 1)
        r, g, b = pixels[x, y]
        pixels[x, y] = (min(255, r + 20), min(255, g + 20), min(255, b + 20))
    
    return img

def generate_dust_texture(name, base_color, size=16):
    """Generate dust texture for a planet"""
    img = Image.new('RGB', (size, size), base_color)
    pixels = img.load()
    
    # Add fine grain texture
    for y in range(size):
        for x in range(size):
            r, g, b = base_color
            # Add subtle variation
            noise = random.randint(-10, 10)
            r = max(0, min(255, r + noise))
            g = max(0, min(255, g + noise))
            b = max(0, min(255, b + noise))
            pixels[x, y] = (r, g, b)
    
    return img

def main():
    textures_dir = "src/main/resources/assets/galacticube/textures/block"
    os.makedirs(textures_dir, exist_ok=True)
    
    # Alpha Centauri A b - Blue-ish (habitable zone, ocean world)
    print("Generating Alpha Centauri A b textures...")
    stone_a_b = generate_stone_texture("alpha_centauri_a_b_stone", (100, 120, 150))  # Blue-gray
    dust_a_b = generate_dust_texture("alpha_centauri_a_b_dust", (80, 100, 130))  # Darker blue
    stone_a_b.save(os.path.join(textures_dir, "alpha_centauri_a_b_stone.png"))
    dust_a_b.save(os.path.join(textures_dir, "alpha_centauri_a_b_dust.png"))
    
    # Alpha Centauri A c - Orange/red (hot inner planet)
    print("Generating Alpha Centauri A c textures...")
    stone_a_c = generate_stone_texture("alpha_centauri_a_c_stone", (180, 100, 60))  # Orange-red
    dust_a_c = generate_dust_texture("alpha_centauri_a_c_dust", (200, 120, 80))  # Lighter orange
    stone_a_c.save(os.path.join(textures_dir, "alpha_centauri_a_c_stone.png"))
    dust_a_c.save(os.path.join(textures_dir, "alpha_centauri_a_c_dust.png"))
    
    # Alpha Centauri A d - Gray (cold outer planet)
    print("Generating Alpha Centauri A d textures...")
    stone_a_d = generate_stone_texture("alpha_centauri_a_d_stone", (120, 120, 120))  # Gray
    dust_a_d = generate_dust_texture("alpha_centauri_a_d_dust", (100, 100, 100))  # Darker gray
    stone_a_d.save(os.path.join(textures_dir, "alpha_centauri_a_d_stone.png"))
    dust_a_d.save(os.path.join(textures_dir, "alpha_centauri_a_d_dust.png"))
    
    # Alpha Centauri B b - Yellow-ish (habitable zone)
    print("Generating Alpha Centauri B b textures...")
    stone_b_b = generate_stone_texture("alpha_centauri_b_b_stone", (150, 140, 100))  # Yellow-gray
    dust_b_b = generate_dust_texture("alpha_centauri_b_b_dust", (130, 120, 90))  # Darker yellow
    stone_b_b.save(os.path.join(textures_dir, "alpha_centauri_b_b_stone.png"))
    dust_b_b.save(os.path.join(textures_dir, "alpha_centauri_b_b_dust.png"))
    
    # Alpha Centauri B c - Red (hot inner planet)
    print("Generating Alpha Centauri B c textures...")
    stone_b_c = generate_stone_texture("alpha_centauri_b_c_stone", (150, 60, 60))  # Red
    dust_b_c = generate_dust_texture("alpha_centauri_b_c_dust", (170, 80, 80))  # Lighter red
    stone_b_c.save(os.path.join(textures_dir, "alpha_centauri_b_c_stone.png"))
    dust_b_c.save(os.path.join(textures_dir, "alpha_centauri_b_c_dust.png"))
    
    print("All textures generated successfully!")

if __name__ == "__main__":
    random.seed(42)  # For reproducibility
    main()

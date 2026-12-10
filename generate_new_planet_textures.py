#!/usr/bin/env python3
"""
Генерация текстур для новых планет и спутников
"""
from PIL import Image
import random
import os

def generate_stone_texture(name, base_color, output_dir="src/main/resources/assets/galacticube/textures/block"):
    """Генерирует текстуру камня для планеты/спутника"""
    img = Image.new('RGB', (16, 16), base_color)
    pixels = img.load()
    
    # Добавляем шум и текстуру
    for y in range(16):
        for x in range(16):
            r, g, b = base_color
            # Добавляем случайные вариации
            noise = random.randint(-15, 15)
            r = max(0, min(255, r + noise))
            g = max(0, min(255, g + noise))
            b = max(0, min(255, b + noise))
            pixels[x, y] = (r, g, b)
    
    # Добавляем более темные пятна
    for _ in range(20):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        r, g, b = pixels[x, y]
        pixels[x, y] = (max(0, r - 30), max(0, g - 30), max(0, b - 30))
    
    os.makedirs(output_dir, exist_ok=True)
    img.save(f"{output_dir}/{name}_stone.png")
    print(f"Generated {name}_stone.png")

def generate_ice_texture(name, base_color, output_dir="src/main/resources/assets/galacticube/textures/block"):
    """Генерирует текстуру льда для планеты/спутника"""
    img = Image.new('RGB', (16, 16), base_color)
    pixels = img.load()
    
    # Лед более светлый и прозрачный
    for y in range(16):
        for x in range(16):
            r, g, b = base_color
            # Добавляем легкий шум
            noise = random.randint(-10, 10)
            r = max(0, min(255, r + noise))
            g = max(0, min(255, g + noise))
            b = max(0, min(255, b + noise))
            pixels[x, y] = (r, g, b)
    
    # Добавляем блики (светлые пятна)
    for _ in range(10):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        r, g, b = pixels[x, y]
        pixels[x, y] = (min(255, r + 40), min(255, g + 40), min(255, b + 40))
    
    os.makedirs(output_dir, exist_ok=True)
    img.save(f"{output_dir}/{name}_ice.png")
    print(f"Generated {name}_ice.png")

def generate_dust_texture(name, base_color, output_dir="src/main/resources/assets/galacticube/textures/block"):
    """Генерирует текстуру пыли для планеты/спутника"""
    img = Image.new('RGB', (16, 16), base_color)
    pixels = img.load()
    
    # Пыль более однородная
    for y in range(16):
        for x in range(16):
            r, g, b = base_color
            noise = random.randint(-8, 8)
            r = max(0, min(255, r + noise))
            g = max(0, min(255, g + noise))
            b = max(0, min(255, b + noise))
            pixels[x, y] = (r, g, b)
    
    os.makedirs(output_dir, exist_ok=True)
    img.save(f"{output_dir}/{name}_dust.png")
    print(f"Generated {name}_dust.png")

# Цвета для новых планет/спутников
planets = {
    "pluto": {
        "stone": (150, 180, 200),  # Светло-голубой
        "ice": (200, 220, 240),    # Светлый лед
        "nitrogen_ice": (100, 200, 255)  # Голубоватый азотный лед
    },
    "ceres": {
        "stone": (120, 120, 120),  # Серый
        "ice": (180, 200, 220)     # Светло-голубой лед
    },
    "ganymede": {
        "stone": (140, 160, 200),   # Голубоватый
        "ice": (180, 200, 230)     # Светлый лед
    },
    "callisto": {
        "stone": (100, 100, 120),  # Темно-серый
        "ice": (160, 180, 200)     # Голубоватый лед
    },
    "rhea": {
        "stone": (130, 150, 180),   # Голубовато-серый
        "ice": (170, 190, 220)     # Светлый лед
    },
    "oberon": {
        "stone": (40, 40, 50),      # Очень темный
        "ice": (150, 170, 200)     # Голубоватый лед
    },
    "titania": {
        "stone": (110, 110, 130),   # Серый
        "ice": (160, 180, 210)     # Голубоватый лед
    },
    "asteroid": {
        "stone": (80, 80, 90),      # Темно-серый
        "dust": (100, 100, 110)    # Серый
    }
}

# Генерируем текстуры
for planet_name, colors in planets.items():
    if "stone" in colors:
        generate_stone_texture(planet_name, colors["stone"])
    if "ice" in colors:
        generate_ice_texture(planet_name, colors["ice"])
    if "dust" in colors:
        generate_dust_texture(planet_name, colors["dust"])
    if "nitrogen_ice" in colors:
        generate_ice_texture("nitrogen", colors["nitrogen_ice"])

print("\nAll textures generated!")


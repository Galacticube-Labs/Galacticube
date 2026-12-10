#!/usr/bin/env python3
"""
Скрипт для генерации текстур блоков Меркурия
"""

from PIL import Image, ImageDraw
import os

def create_mercury_stone():
    """Создает текстуру камня Меркурия (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета камня Меркурия (темно-серый, кратеры)
    base_color = (100, 90, 85, 255)  # Темно-серый
    light_color = (120, 110, 105, 255)  # Светлее
    dark_color = (80, 70, 65, 255)  # Темнее (кратеры)
    detail_color = (110, 100, 95, 255)  # Детали
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(45)  # Для воспроизводимости
    
    # Кратеры и детали
    for _ in range(25):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        size = random.randint(1, 3)
        color = random.choice([light_color, dark_color, detail_color])
        draw.ellipse([x, y, x+size, y+size], fill=color)
    
    # Линии (трещины)
    for i in range(4):
        x1 = random.randint(0, 15)
        y1 = random.randint(0, 15)
        x2 = random.randint(0, 15)
        y2 = random.randint(0, 15)
        draw.line([x1, y1, x2, y2], fill=dark_color, width=1)
    
    return img

def create_mercury_dust():
    """Создает текстуру пыли Меркурия (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета пыли Меркурия (темно-серая)
    base_color = (70, 65, 60, 255)  # Темно-серая пыль
    light_color = (85, 80, 75, 255)  # Светлее
    dark_color = (55, 50, 45, 255)  # Темнее
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(46)
    
    # Текстура пыли (мелкие частицы)
    for _ in range(40):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        color = random.choice([light_color, dark_color])
        draw.ellipse([x, y, x+1, y+1], fill=color)
    
    return img

def main():
    """Главная функция"""
    base_dir = "src/main/resources/assets/galacticube"
    block_dir = os.path.join(base_dir, "textures/block")
    os.makedirs(block_dir, exist_ok=True)
    
    print("Генерация текстур блоков Меркурия...")
    
    # Камень Меркурия
    print("Создание текстуры камня Меркурия...")
    stone_texture = create_mercury_stone()
    stone_path = os.path.join(block_dir, "mercury_stone.png")
    stone_texture.save(stone_path)
    print(f"[OK] Текстура камня сохранена: {stone_path}")
    
    # Пыль Меркурия
    print("Создание текстуры пыли Меркурия...")
    dust_texture = create_mercury_dust()
    dust_path = os.path.join(block_dir, "mercury_dust.png")
    dust_texture.save(dust_path)
    print(f"[OK] Текстура пыли сохранена: {dust_path}")
    
    print("\n[OK] Все текстуры Меркурия успешно созданы!")

if __name__ == "__main__":
    main()


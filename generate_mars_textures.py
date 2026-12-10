#!/usr/bin/env python3
"""
Скрипт для генерации текстур блоков Марса
"""

from PIL import Image, ImageDraw
import os

def create_mars_stone():
    """Создает текстуру марсианского камня 16x16"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета марсианского камня (красно-оранжевые)
    base_color = (140, 60, 40, 255)  # Красновато-коричневый
    light_color = (180, 90, 60, 255)  # Светлее
    dark_color = (100, 40, 25, 255)   # Темнее
    detail_color = (160, 70, 50, 255)  # Детали
    
    # Основной фон
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    # Добавляем текстуру камня
    import random
    random.seed(42)
    
    # Каменные узоры
    for _ in range(30):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        size = random.randint(1, 2)
        color = random.choice([light_color, dark_color, detail_color])
        draw.ellipse([x, y, x+size, y+size], fill=color)
    
    # Линии и трещины
    for i in range(5):
        x1 = random.randint(0, 15)
        y1 = random.randint(0, 15)
        x2 = random.randint(0, 15)
        y2 = random.randint(0, 15)
        draw.line([x1, y1, x2, y2], fill=dark_color, width=1)
    
    return img

def create_mars_dust():
    """Создает текстуру марсианской пыли 16x16"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета марсианской пыли (оранжево-красные)
    base_color = (180, 100, 70, 255)  # Оранжево-красный
    light_color = (200, 120, 90, 255)  # Светлее
    dark_color = (150, 80, 55, 255)    # Темнее
    
    # Основной фон
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    # Текстура песка/пыли
    import random
    random.seed(43)
    
    # Мелкие частицы пыли
    for _ in range(50):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        color = random.choice([light_color, dark_color])
        draw.rectangle([x, y, x+1, y+1], fill=color)
    
    return img

def main():
    """Главная функция"""
    import sys
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    
    print("Генерация текстур блоков Марса...")
    
    base_dir = "src/main/resources/assets/galacticube/textures/block"
    os.makedirs(base_dir, exist_ok=True)
    
    print("Создание текстуры марсианского камня...")
    stone_img = create_mars_stone()
    stone_path = f"{base_dir}/mars_stone.png"
    stone_img.save(stone_path)
    print(f"   [OK] Сохранено: {stone_path}")
    
    print("Создание текстуры марсианской пыли...")
    dust_img = create_mars_dust()
    dust_path = f"{base_dir}/mars_dust.png"
    dust_img.save(dust_path)
    print(f"   [OK] Сохранено: {dust_path}")
    
    print("\n✓ Все текстуры блоков Марса успешно созданы!")

if __name__ == "__main__":
    main()


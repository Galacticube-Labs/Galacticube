#!/usr/bin/env python3
"""
Скрипт для генерации текстур лун Марса - Фобос и Деймос
"""

from PIL import Image, ImageDraw
import os

def create_phobos_texture():
    """Создает текстуру Фобоса (большая луна Марса) 32x32"""
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета Фобоса (темно-серый, неправильной формы)
    phobos_dark = (60, 50, 45, 255)  # Очень темный серо-коричневый
    phobos_medium = (80, 70, 65, 255)  # Средний
    phobos_light = (100, 90, 85, 255)  # Светлый
    phobos_craters = (40, 35, 30, 255)  # Кратеры
    
    center_x, center_y = 16, 16
    radius = 14
    
    # Фобос имеет неправильную форму (картофелевидную)
    # Рисуем эллипс с неровностями
    for y in range(32):
        for x in range(32):
            # Базовое расстояние от центра
            dx = x - center_x
            dy = y - center_y
            dist = (dx * dx + dy * dy) ** 0.5
            
            # Добавляем неровности для неправильной формы
            distortion = 1.0 + 0.15 * (dx * 0.3 + dy * 0.2) / radius
            
            if dist <= radius * distortion:
                # Основной цвет
                color = phobos_medium
                
                # Добавляем кратеры (темные пятна)
                if (dx * dx + dy * dy) % 25 < 3:
                    color = phobos_craters
                elif (dx * dx + dy * dy) % 18 < 2:
                    color = phobos_dark
                elif dist < radius * 0.7:
                    color = phobos_light
                
                draw.rectangle([x, y, x+1, y+1], fill=color)
    
    # Обводка
    for angle in range(0, 360, 3):
        rad = angle * 3.14159 / 180
        x = int(center_x + (radius + 1) * (1.0 + 0.15 * (center_x * 0.3 + center_y * 0.2) / radius) * (x - center_x) / radius * 0.5)
        y = int(center_y + (radius + 1) * (1.0 + 0.15 * (center_x * 0.3 + center_y * 0.2) / radius) * (y - center_y) / radius * 0.5)
        if 0 <= x < 32 and 0 <= y < 32:
            draw.rectangle([x, y, x+1, y+1], fill=(20, 20, 20, 255))
    
    return img

def create_deimos_texture():
    """Создает текстуру Деймоса (маленькая луна Марса) 32x32"""
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета Деймоса (светло-серый, более гладкий)
    deimos_dark = (90, 85, 80, 255)  # Темный серый
    deimos_medium = (110, 105, 100, 255)  # Средний
    deimos_light = (130, 125, 120, 255)  # Светлый
    deimos_craters = (70, 65, 60, 255)  # Кратеры
    
    center_x, center_y = 16, 16
    radius = 12  # Деймос меньше Фобоса
    
    # Деймос более круглый, но тоже с неровностями
    for y in range(32):
        for x in range(32):
            dx = x - center_x
            dy = y - center_y
            dist = (dx * dx + dy * dy) ** 0.5
            
            # Меньшие неровности
            distortion = 1.0 + 0.1 * (dx * 0.2 + dy * 0.15) / radius
            
            if dist <= radius * distortion:
                color = deimos_medium
                
                # Меньше кратеров, более гладкая поверхность
                if (dx * dx + dy * dy) % 30 < 2:
                    color = deimos_craters
                elif (dx * dx + dy * dy) % 22 < 1:
                    color = deimos_dark
                elif dist < radius * 0.75:
                    color = deimos_light
                
                draw.rectangle([x, y, x+1, y+1], fill=color)
    
    # Обводка
    for angle in range(0, 360, 3):
        rad = angle * 3.14159 / 180
        x = int(center_x + (radius + 1) * (1.0 + 0.1 * (center_x * 0.2 + center_y * 0.15) / radius) * (x - center_x) / radius * 0.5)
        y = int(center_y + (radius + 1) * (1.0 + 0.1 * (center_x * 0.2 + center_y * 0.15) / radius) * (y - center_y) / radius * 0.5)
        if 0 <= x < 32 and 0 <= y < 32:
            draw.rectangle([x, y, x+1, y+1], fill=(30, 30, 30, 255))
    
    return img

def main():
    """Главная функция"""
    import sys
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    
    print("Генерация текстур лун Марса...")
    
    base_dir = "src/main/resources/assets/galacticube/textures/gui"
    os.makedirs(base_dir, exist_ok=True)
    
    print("Создание текстуры Фобоса...")
    phobos_img = create_phobos_texture()
    phobos_path = f"{base_dir}/phobos.png"
    phobos_img.save(phobos_path)
    print(f"   [OK] Сохранено: {phobos_path}")
    
    print("Создание текстуры Деймоса...")
    deimos_img = create_deimos_texture()
    deimos_path = f"{base_dir}/deimos.png"
    deimos_img.save(deimos_path)
    print(f"   [OK] Сохранено: {deimos_path}")
    
    print("\n✓ Все текстуры лун Марса успешно созданы!")

if __name__ == "__main__":
    main()


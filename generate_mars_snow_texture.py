#!/usr/bin/env python3
"""
Скрипт для генерации текстуры марсианского снега
"""

from PIL import Image, ImageDraw
import os

def create_mars_snow_texture():
    """Создает текстуру марсианского снега 16x16"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Марсианский снег - оранжево-розовый оттенок (из-за пыли на Марсе)
    base_color = (220, 180, 160, 255)  # Оранжево-розовый
    light_color = (240, 200, 180, 255)  # Светлый
    dark_color = (200, 160, 140, 255)  # Тёмный
    
    # Рисуем базовый цвет с небольшими вариациями
    for y in range(16):
        for x in range(16):
            # Добавляем небольшие вариации для текстуры
            variation = (x + y) % 3
            if variation == 0:
                color = light_color
            elif variation == 1:
                color = base_color
            else:
                color = dark_color
            
            # Добавляем небольшие "снежинки" (белые точки)
            if (x * y) % 7 == 0:
                color = (255, 250, 245, 255)
            
            draw.rectangle([x, y, x+1, y+1], fill=color)
    
    return img

def main():
    """Главная функция"""
    import sys
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    
    print("Генерация текстуры марсианского снега...")
    
    base_dir = "src/main/resources/assets/galacticube/textures/block"
    os.makedirs(base_dir, exist_ok=True)
    
    print("Создание текстуры марсианского снега...")
    snow_img = create_mars_snow_texture()
    snow_path = f"{base_dir}/mars_snow.png"
    snow_img.save(snow_path)
    print(f"   [OK] Сохранено: {snow_path}")
    
    print("\n✓ Текстура марсианского снега успешно создана!")

if __name__ == "__main__":
    main()


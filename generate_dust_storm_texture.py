#!/usr/bin/env python3
"""
Скрипт для генерации улучшенной текстуры пыльной бури (для Марса)
"""

from PIL import Image, ImageDraw, ImageFilter
import os
import random

def create_dust_storm_texture():
    """Создает улучшенную текстуру пыльной бури 64x64 (похожую на дождь в Minecraft)"""
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Пыльная буря - коричнево-оранжевые частицы (марсианская пыль)
    base_r, base_g, base_b = 180, 140, 100  # Коричнево-оранжевый цвет пыли
    dark_r, dark_g, dark_b = 160, 120, 80   # Темные частицы
    light_r, light_g, light_b = 200, 160, 120  # Светлые частицы
    
    random.seed(42)
    
    # Создаем вертикальные полосы пыли (похожие на капли дождя)
    for x in range(0, 64, 4):  # Каждые 4 пикселя - новая полоса
        # Случайная ширина полосы (1-2 пикселя)
        width = random.randint(1, 2)
        if x + width > 64:
            width = 64 - x
        
        for y in range(64):
            # Вариации цвета для создания текстуры
            if random.random() < 0.3:  # 30% - темные частицы
                r, g, b = dark_r, dark_g, dark_b
                alpha = random.randint(120, 180)
            elif random.random() < 0.2:  # 20% - светлые частицы
                r, g, b = light_r, light_g, light_b
                alpha = random.randint(140, 200)
            else:  # 50% - базовый цвет
                r, g, b = base_r, base_g, base_b
                alpha = random.randint(100, 160)
            
            # Небольшие случайные вариации цвета
            r = max(0, min(255, r + random.randint(-15, 15)))
            g = max(0, min(255, g + random.randint(-15, 15)))
            b = max(0, min(255, b + random.randint(-15, 15)))
            
            # Рисуем вертикальную полосу
            for w in range(width):
                if x + w < 64:
                    # Градиент прозрачности (более прозрачные по краям)
                    edge_alpha = int(alpha * (1.0 - abs(w - width/2) / (width/2) * 0.3))
                    img.putpixel((x + w, y), (r, g, b, edge_alpha))
    
    # Добавляем небольшое размытие для более реалистичного вида
    img = img.filter(ImageFilter.GaussianBlur(radius=0.5))
    
    return img

def main():
    """Главная функция"""
    output_dir = "src/main/resources/assets/galacticube/textures/environment"
    os.makedirs(output_dir, exist_ok=True)
    
    print("Генерация улучшенной текстуры пыльной бури...")
    dust_texture = create_dust_storm_texture()
    dust_path = os.path.join(output_dir, "dust_storm.png")
    dust_texture.save(dust_path)
    print(f"[OK] Текстура пыльной бури сохранена: {dust_path}")

if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""
Скрипт для генерации улучшенной текстуры кислотного дождя (для Венеры)
"""

from PIL import Image, ImageDraw, ImageFilter
import os
import random

def create_acid_rain_texture():
    """Создает улучшенную текстуру кислотного дождя 64x64 (похожую на дождь в Minecraft)"""
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Кислотный дождь - желтовато-зеленые капли (венерианская кислота)
    base_r, base_g, base_b = 200, 220, 120  # Желтовато-зеленый цвет кислоты
    bright_r, bright_g, bright_b = 220, 240, 140  # Яркие капли
    dark_r, dark_g, dark_b = 180, 200, 100  # Темные капли
    
    random.seed(43)
    
    # Создаем вертикальные полосы кислотного дождя
    for x in range(0, 64, 3):  # Более частые полосы, чем у пыли
        # Случайная ширина полосы (1-2 пикселя)
        width = random.randint(1, 2)
        if x + width > 64:
            width = 64 - x
        
        for y in range(64):
            # Вариации цвета для создания текстуры кислотного дождя
            if random.random() < 0.25:  # 25% - яркие капли
                r, g, b = bright_r, bright_g, bright_b
                alpha = random.randint(180, 255)
            elif random.random() < 0.15:  # 15% - темные капли
                r, g, b = dark_r, dark_g, dark_b
                alpha = random.randint(140, 200)
            else:  # 60% - базовый цвет
                r, g, b = base_r, base_g, base_b
                alpha = random.randint(160, 230)
            
            # Небольшие случайные вариации цвета (кислота может иметь оттенки)
            r = max(0, min(255, r + random.randint(-20, 20)))
            g = max(0, min(255, g + random.randint(-20, 20)))
            b = max(0, min(255, b + random.randint(-20, 20)))
            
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
    
    print("Генерация улучшенной текстуры кислотного дождя...")
    acid_texture = create_acid_rain_texture()
    acid_path = os.path.join(output_dir, "acid_rain.png")
    acid_texture.save(acid_path)
    print(f"[OK] Текстура кислотного дождя сохранена: {acid_path}")

if __name__ == "__main__":
    main()

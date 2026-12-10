#!/usr/bin/env python3
"""
Скрипт для генерации логотипа Galacticube Labs
"""

from PIL import Image, ImageDraw, ImageFont
import os

def create_galacticube_logo():
    """Создает логотип Galacticube Labs 200x100"""
    width, height = 200, 100
    img = Image.new('RGBA', (width, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Тёмный космический фон с градиентом
    for y in range(height):
        # Градиент от тёмно-синего к чёрному
        ratio = y / height
        r = int(0 + (0 - 0) * ratio)
        g = int(0 + (0 - 0) * ratio)
        b = int(17 + (0 - 17) * ratio)
        draw.line([(0, y), (width, y)], fill=(r, g, b, 255))
    
    # Звёзды на фоне
    import random
    random.seed(4242)
    for _ in range(80):
        x = random.randint(0, width - 1)
        y = random.randint(0, height - 1)
        brightness = random.randint(150, 255)
        size = 1 if random.random() < 0.9 else 2
        color = (brightness, brightness, brightness, 255)
        draw.ellipse([x, y, x + size, y + size], fill=color)
    
    # Основной текст "Galacticube"
    try:
        # Попробуем использовать системный шрифт
        font_large = ImageFont.truetype("arial.ttf", 32)
        font_small = ImageFont.truetype("arial.ttf", 18)
    except:
        try:
            # Альтернативный шрифт для Linux/Mac
            font_large = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 32)
            font_small = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 18)
        except:
            # Fallback на стандартный шрифт
            font_large = ImageFont.load_default()
            font_small = ImageFont.load_default()
    
    # Текст "Galacticube" - белый с тенью
    text_main = "Galacticube"
    text_bbox = draw.textbbox((0, 0), text_main, font=font_large)
    text_width = text_bbox[2] - text_bbox[0]
    text_height = text_bbox[3] - text_bbox[1]
    text_x = (width - text_width) // 2
    text_y = height // 2 - text_height - 8
    
    # Тень текста
    shadow_offset = 2
    draw.text((text_x + shadow_offset, text_y + shadow_offset), text_main, 
              font=font_large, fill=(0, 0, 0, 200))
    
    # Основной текст - белый с голубоватым оттенком
    draw.text((text_x, text_y), text_main, font=font_large, fill=(255, 255, 255, 255))
    
    # Подтекст "Labs" - меньший размер, серый
    text_labs = "Labs"
    text_labs_bbox = draw.textbbox((0, 0), text_labs, font=font_small)
    text_labs_width = text_labs_bbox[2] - text_labs_bbox[0]
    text_labs_x = (width - text_labs_width) // 2
    text_labs_y = text_y + text_height + 4
    
    # Тень для "Labs"
    draw.text((text_labs_x + shadow_offset, text_labs_y + shadow_offset), text_labs, 
              font=font_small, fill=(0, 0, 0, 200))
    
    # Основной текст "Labs" - светло-серый
    draw.text((text_labs_x, text_labs_y), text_labs, font=font_small, fill=(200, 200, 200, 255))
    
    # Декоративные элементы - космические линии
    # Верхняя линия
    draw.line([(20, 15), (width - 20, 15)], fill=(100, 150, 255, 150), width=1)
    # Нижняя линия
    draw.line([(20, height - 15), (width - 20, height - 15)], fill=(100, 150, 255, 150), width=1)
    
    return img

def main():
    """Главная функция"""
    import sys
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    
    print("Генерация логотипа Galacticube Labs...")
    
    # Создаём директорию если её нет
    base_dir = "src/main/resources/assets/galacticube/textures/gui"
    os.makedirs(base_dir, exist_ok=True)
    
    print("Создание логотипа...")
    logo_img = create_galacticube_logo()
    logo_path = f"{base_dir}/galacticube_logo.png"
    logo_img.save(logo_path)
    print(f"   [OK] Сохранено: {logo_path}")
    print(f"   Размер: {logo_img.size[0]}x{logo_img.size[1]} пикселей")
    
    print("\n✓ Логотип Galacticube Labs успешно создан!")

if __name__ == "__main__":
    main()


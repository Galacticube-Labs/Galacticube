#!/usr/bin/env python3
"""
Скрипт для генерации текстур блоков K2V b (Суперземля)
Теплая планета с лесами, джунглями, пустынями - зеленовато-желтые цвета
"""

from PIL import Image, ImageDraw
import os

def create_k2v_b_stone():
    """Создает текстуру камня K2V b 16x16"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета камня Суперземли (зеленовато-терракотовые, теплые)
    # TERRACOTTA_GREEN - зеленоватый камень
    base_color = (100, 130, 90, 255)   # Зеленовато-коричневый
    light_color = (130, 160, 120, 255) # Светлее, более зеленый
    dark_color = (70, 100, 65, 255)    # Темнее, более коричневый
    detail_color = (115, 145, 105, 255) # Детали
    warm_accent = (140, 120, 85, 255)  # Теплый акцент (для разнообразия)
    
    # Основной фон
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    # Добавляем текстуру камня
    import random
    random.seed(52)  # Свой seed для K2V b
    
    # Каменные узоры
    for _ in range(30):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        size = random.randint(1, 2)
        color = random.choice([light_color, dark_color, detail_color, warm_accent])
        draw.ellipse([x, y, x+size, y+size], fill=color)
    
    # Линии и трещины
    for i in range(5):
        x1 = random.randint(0, 15)
        y1 = random.randint(0, 15)
        x2 = random.randint(0, 15)
        y2 = random.randint(0, 15)
        draw.line([x1, y1, x2, y2], fill=dark_color, width=1)
    
    # Добавляем мелкие вкрапления (минералы)
    for _ in range(8):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        draw.rectangle([x, y, x+1, y+1], fill=warm_accent)
    
    return img

def create_k2v_b_dust():
    """Создает текстуру песка/пыли K2V b 16x16"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета песка Суперземли (желтовато-терракотовые, теплые)
    # TERRACOTTA_YELLOW - желтоватый песок пустынь
    base_color = (200, 180, 120, 255)  # Теплый желтовато-бежевый
    light_color = (220, 200, 150, 255) # Светлее, почти кремовый
    dark_color = (170, 150, 95, 255)   # Темнее, более коричневый
    warm_grain = (190, 170, 110, 255)  # Зерна песка
    
    # Основной фон
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    # Текстура песка/пыли
    import random
    random.seed(53)  # Свой seed для K2V b dust
    
    # Мелкие частицы песка
    for _ in range(60):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        color = random.choice([light_color, dark_color, warm_grain])
        draw.rectangle([x, y, x+1, y+1], fill=color)
    
    # Немного более крупных зерен
    for _ in range(20):
        x = random.randint(0, 14)
        y = random.randint(0, 14)
        size = random.choice([1, 2])
        color = random.choice([dark_color, warm_grain])
        if size == 1:
            draw.rectangle([x, y, x+1, y+1], fill=color)
        else:
            draw.ellipse([x, y, x+2, y+2], fill=color)
    
    # Легкие волны песка (для пустынного вида)
    for i in range(3):
        y = random.randint(3, 13)
        for x in range(0, 16, 2):
            offset = random.randint(-1, 1)
            draw.rectangle([x, y+offset, x+2, y+offset+1], fill=dark_color)
    
    return img

def main():
    """Главная функция"""
    import sys
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    
    print("Генерация текстур блоков K2V b (Суперземля)...")
    
    base_dir = "src/main/resources/assets/galacticube/textures/block"
    os.makedirs(base_dir, exist_ok=True)
    
    print("Создание текстуры камня K2V b...")
    stone_img = create_k2v_b_stone()
    stone_path = f"{base_dir}/k2v_b_stone.png"
    stone_img.save(stone_path)
    print(f"   [OK] Сохранено: {stone_path}")
    
    print("Создание текстуры песка K2V b...")
    dust_img = create_k2v_b_dust()
    dust_path = f"{base_dir}/k2v_b_dust.png"
    dust_img.save(dust_path)
    print(f"   [OK] Сохранено: {dust_path}")
    
    print("\n✓ Все текстуры блоков K2V b (Суперземля) успешно созданы!")
    print("   Цвета: зеленовато-терракотовый камень, желтовато-бежевый песок")

if __name__ == "__main__":
    main()

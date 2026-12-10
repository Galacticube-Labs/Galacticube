#!/usr/bin/env python3
"""
Скрипт для генерации реалистичных текстур кирпичей для планет и спутников
"""

from PIL import Image, ImageDraw
import os
import random

def create_realistic_brick_texture(base_color, light_color, dark_color, mortar_color, seed):
    """Создает реалистичную текстуру кирпичей (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    random.seed(seed)
    
    # Фон (раствор между кирпичами)
    draw.rectangle([0, 0, 16, 16], fill=mortar_color)
    
    # Параметры кирпичей
    brick_width = 4
    brick_height = 2
    mortar_width = 1
    
    # Рисуем кирпичи рядами со смещением
    for row in range(0, 16, brick_height + mortar_width):
        # Смещение для каждого второго ряда
        offset = 0 if (row // (brick_height + mortar_width)) % 2 == 0 else (brick_width + mortar_width) // 2
        
        for col in range(-offset, 16, brick_width + mortar_width):
            x1 = max(0, col)
            y1 = row
            x2 = min(16, col + brick_width)
            y2 = min(16, row + brick_height)
            
            if x1 < x2 and y1 < y2:
                # Основной цвет кирпича с вариациями
                brick_variation = random.randint(-15, 15)
                r = max(0, min(255, base_color[0] + brick_variation))
                g = max(0, min(255, base_color[1] + brick_variation))
                b = max(0, min(255, base_color[2] + brick_variation))
                brick_color = (r, g, b, 255)
                
                # Рисуем кирпич
                draw.rectangle([x1, y1, x2, y2], fill=brick_color)
                
                # Текстура кирпича - небольшие неровности
                for _ in range(3):
                    px = random.randint(x1, x2 - 1)
                    py = random.randint(y1, y2 - 1)
                    if random.random() > 0.5:
                        # Светлое пятно
                        draw.rectangle([px, py, px + 1, py + 1], fill=light_color)
                    else:
                        # Темное пятно
                        draw.rectangle([px, py, px + 1, py + 1], fill=dark_color)
                
                # Тени и блики для объема
                # Верхняя и левая грани - светлые (блики)
                if y1 > 0:
                    draw.line([x1, y1, x2 - 1, y1], fill=light_color, width=1)
                if x1 > 0:
                    draw.line([x1, y1, x1, y2 - 1], fill=light_color, width=1)
                
                # Нижняя и правая грани - темные (тени)
                if y2 < 16:
                    draw.line([x1 + 1, y2 - 1, x2 - 1, y2 - 1], fill=dark_color, width=1)
                if x2 < 16:
                    draw.line([x2 - 1, y1 + 1, x2 - 1, y2 - 1], fill=dark_color, width=1)
                
                # Трещины и детали на кирпичах
                if random.random() > 0.7 and x2 > x1 + 1 and y2 > y1 + 1:
                    crack_x = random.randint(x1 + 1, x2 - 1)
                    crack_y = random.randint(y1 + 1, y2 - 1)
                    draw.rectangle([crack_x, crack_y, crack_x + 1, crack_y + 1], fill=dark_color)
    
    # Раствор между кирпичами - вертикальные линии
    for col in range(0, 16, brick_width + mortar_width):
        if col < 16:
            for y in range(0, 16):
                if random.random() > 0.8:  # Некоторые пиксели раствора темнее
                    draw.rectangle([col, y, col + mortar_width - 1, y + 1], fill=mortar_color)
    
    # Горизонтальные линии раствора
    for row in range(0, 16, brick_height + mortar_width):
        if row < 16:
            for x in range(0, 16):
                if random.random() > 0.8:
                    draw.rectangle([x, row, x + 1, row + mortar_width - 1], fill=mortar_color)
    
    return img

def main():
    """Главная функция"""
    base_dir = "src/main/resources/assets/galacticube"
    block_dir = os.path.join(base_dir, "textures/block")
    os.makedirs(block_dir, exist_ok=True)
    
    print("Генерация реалистичных текстур кирпичей...")
    
    # Планеты и спутники с их цветами
    # Формат: (name, base_color, light_color, dark_color, mortar_color, seed)
    bricks = [
        # Планеты
        ("mars", (180, 100, 80, 255), (200, 120, 100, 255), (140, 70, 50, 255), (120, 80, 70, 255), 70),
        ("venus", (200, 130, 70, 255), (220, 150, 90, 255), (170, 100, 50, 255), (150, 110, 80, 255), 71),
        ("mercury", (110, 100, 95, 255), (130, 120, 115, 255), (90, 80, 75, 255), (80, 70, 65, 255), 72),
        # Спутники
        ("io", (200, 150, 80, 255), (220, 170, 100, 255), (170, 120, 60, 255), (150, 120, 70, 255), 73),
        ("europa", (180, 200, 220, 255), (200, 220, 240, 255), (150, 170, 190, 255), (130, 150, 170, 255), 74),
        ("titan", (180, 120, 60, 255), (200, 140, 80, 255), (150, 100, 50, 255), (130, 90, 50, 255), 75),
        ("enceladus", (190, 210, 230, 255), (210, 230, 250, 255), (160, 180, 200, 255), (140, 160, 180, 255), 76),
        ("miranda", (110, 110, 120, 255), (130, 130, 140, 255), (90, 90, 100, 255), (80, 80, 90, 255), 77),
        ("ariel", (115, 115, 125, 255), (135, 135, 145, 255), (95, 95, 105, 255), (85, 85, 95, 255), 78),
        ("triton", (185, 205, 225, 255), (205, 225, 245, 255), (155, 175, 195, 255), (135, 155, 175, 255), 79),
        ("nereid", (105, 105, 115, 255), (125, 125, 135, 255), (85, 85, 95, 255), (75, 75, 85, 255), 80),
    ]
    
    for name, base, light, dark, mortar, seed in bricks:
        print(f"Создание реалистичной текстуры кирпичей {name}...")
        brick_texture = create_realistic_brick_texture(base, light, dark, mortar, seed)
        brick_path = os.path.join(block_dir, f"{name}_bricks.png")
        brick_texture.save(brick_path)
        print(f"  [OK] {name}_bricks.png")
    
    print("\n[OK] Все реалистичные текстуры кирпичей успешно созданы!")

if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""
Скрипт для генерации текстур Марсианского Железа и связанных предметов
"""

from PIL import Image, ImageDraw, ImageFilter
import os

def create_mars_iron_ore_overlay():
    """Создает текстуру марсианской железной руды для наложения (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета марсианской железной руды (красновато-оранжевые/медные пятна)
    ore_color1 = (200, 140, 100, 255)  # Светло-красно-оранжевый
    ore_color2 = (180, 100, 80, 255)   # Средне-красный
    ore_color3 = (160, 80, 60, 255)    # Темно-красный
    ore_color4 = (220, 160, 120, 255)  # Очень светло-оранжевый
    
    # Создаем случайный паттерн руды
    import random
    random.seed(43)  # Для воспроизводимости (другой seed чем у лунной руды)
    
    # Основные пятна руды
    ore_spots = [
        (2, 2, 4, 4), (8, 3, 10, 5), (12, 1, 14, 3),
        (1, 8, 3, 10), (6, 7, 8, 9), (11, 9, 13, 11),
        (4, 12, 6, 14), (9, 13, 11, 15), (13, 6, 15, 8)
    ]
    
    for spot in ore_spots:
        x1, y1, x2, y2 = spot
        color = random.choice([ore_color1, ore_color2, ore_color3, ore_color4])
        draw.ellipse([x1, y1, x2, y2], fill=color)
        # Добавляем детали
        draw.rectangle([x1+1, y1+1, x2-1, y2-1], fill=ore_color3)
    
    # Добавляем мелкие пятна
    for _ in range(15):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        size = random.randint(1, 2)
        color = random.choice([ore_color2, ore_color3])
        draw.ellipse([x, y, x+size, y+size], fill=color)
    
    return img

def create_mars_iron_ore(base_texture_path):
    """Создает текстуру руды Марсианского Железа"""
    if not os.path.exists(base_texture_path):
        print(f"ОШИБКА: Файл {base_texture_path} не найден!")
        return None
    
    base_img = Image.open(base_texture_path).convert('RGBA')
    ore_overlay = create_mars_iron_ore_overlay()
    
    if base_img.size != ore_overlay.size:
        ore_overlay = ore_overlay.resize(base_img.size, Image.NEAREST)
    
    result = base_img.copy()
    result = Image.alpha_composite(result, ore_overlay)
    
    return result

def create_mars_iron_ingot():
    """Создает текстуру слитка Марсианского Железа (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета марсианского железа (красновато-оранжевый/медный оттенок)
    metal_main = (200, 140, 100, 255)   # Красно-оранжевый
    metal_light = (220, 160, 120, 255)  # Светлый
    metal_dark = (180, 100, 80, 255)    # Темный
    metal_shadow = (160, 80, 60, 255)   # Тень
    
    # Основная форма слитка (овал)
    draw.ellipse([2, 4, 14, 12], fill=metal_main)
    
    # Светлые блики
    draw.ellipse([3, 5, 13, 11], fill=metal_light)
    draw.ellipse([4, 6, 10, 9], fill=(240, 180, 140, 255))
    
    # Темные тени
    draw.ellipse([2, 4, 14, 12], outline=metal_dark, width=1)
    draw.ellipse([8, 7, 14, 12], fill=metal_shadow)
    
    # Детали - линии на слитке
    for i in range(3):
        y = 6 + i * 2
        draw.line([3, y, 13, y], fill=metal_dark, width=1)
    
    return img

def create_mars_tool(name):
    """Создает текстуру инструмента из марсианского железа"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета марсианского железа (красновато-оранжевый/медный)
    metal_color = (200, 140, 100, 255)  # Основной цвет
    metal_light = (220, 160, 120, 255)  # Светлый
    metal_dark = (180, 100, 80, 255)    # Темный
    handle_color = (120, 100, 80, 255)  # Коричневый для рукоятки
    
    if name == "sword":
        # Клинок меча
        draw.polygon([(2, 13), (8, 2), (9, 2), (15, 13)], fill=metal_color)
        # Рукоятка
        draw.rectangle([7, 13, 9, 16], fill=handle_color)
        # Детали
        draw.line([7, 13, 9, 13], fill=metal_dark, width=1)
        draw.line([8, 2, 8, 13], fill=metal_light, width=1)
        
    elif name == "pickaxe":
        # Голова кирки (два зубца)
        # Левый зубец
        draw.polygon([(2, 4), (4, 2), (6, 4), (6, 6), (2, 6)], fill=metal_color)
        # Правый зубец
        draw.polygon([(10, 4), (12, 2), (14, 4), (14, 6), (10, 6)], fill=metal_color)
        # Соединительная часть
        draw.rectangle([6, 4, 10, 6], fill=metal_color)
        # Рукоятка
        draw.rectangle([7, 6, 9, 16], fill=handle_color)
        # Детали
        draw.line([4, 2, 4, 6], fill=metal_light, width=1)
        draw.line([12, 2, 12, 6], fill=metal_light, width=1)
        
    elif name == "axe":
        # Лезвие топора
        draw.polygon([(2, 4), (8, 2), (8, 6), (2, 6)], fill=metal_color)
        # Рукоятка
        draw.rectangle([7, 6, 9, 16], fill=handle_color)
        # Детали
        draw.line([2, 4, 8, 2], fill=metal_light, width=1)
        draw.line([2, 6, 8, 6], fill=metal_dark, width=1)
        
    elif name == "shovel":
        # Лопатка
        draw.polygon([(6, 2), (10, 2), (10, 6), (6, 6)], fill=metal_color)
        draw.polygon([(7, 2), (9, 2), (8, 4)], fill=metal_light)
        # Рукоятка
        draw.rectangle([7, 6, 9, 16], fill=handle_color)
        # Детали
        draw.line([6, 2, 10, 2], fill=metal_light, width=1)
        draw.line([6, 6, 10, 6], fill=metal_dark, width=1)
        
    elif name == "hoe":
        # Лезвие мотыги
        draw.polygon([(2, 4), (8, 4), (8, 6), (2, 6)], fill=metal_color)
        # Изгиб
        draw.rectangle([8, 4, 10, 6], fill=metal_color)
        # Рукоятка
        draw.rectangle([7, 6, 9, 16], fill=handle_color)
        # Детали
        draw.line([2, 4, 8, 4], fill=metal_light, width=1)
        draw.line([2, 6, 8, 6], fill=metal_dark, width=1)
    
    return img

def create_lunar_stick():
    """Создает текстуру лунной палки (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета лунной палки (серебристо-серый)
    stick_color = (180, 180, 190, 255)   # Серебристо-серый
    stick_light = (200, 200, 210, 255)   # Светлый
    stick_dark = (160, 160, 170, 255)    # Темный
    
    # Рисуем палку (вертикальная линия с небольшим изгибом)
    draw.rectangle([7, 2, 9, 14], fill=stick_color)
    # Текстура дерева (полосы)
    for i in range(6):
        y = 3 + i * 2
        draw.line([7, y, 9, y], fill=stick_dark, width=1)
    # Блики
    draw.line([8, 2, 8, 14], fill=stick_light, width=1)
    
    return img

def main():
    """Главная функция"""
    base_dir = "src/main/resources/assets/galacticube"
    
    # Создаем необходимые директории
    block_dir = os.path.join(base_dir, "textures/block")
    item_dir = os.path.join(base_dir, "textures/item")
    os.makedirs(block_dir, exist_ok=True)
    os.makedirs(item_dir, exist_ok=True)
    
    print("Генерация текстур Марсианского Железа...")
    
    # 1. Текстура руды
    mars_stone_path = os.path.join(block_dir, "mars_stone.png")
    if os.path.exists(mars_stone_path):
        print("Создание текстуры марсианской железной руды...")
        ore_texture = create_mars_iron_ore(mars_stone_path)
        if ore_texture:
            ore_path = os.path.join(block_dir, "mars_iron_ore.png")
            ore_texture.save(ore_path)
            print(f"[OK] Текстура руды сохранена: {ore_path}")
    else:
        print(f"ПРЕДУПРЕЖДЕНИЕ: {mars_stone_path} не найден, пропускаем генерацию руды")
    
    # 2. Текстура слитка
    print("Создание текстуры слитка марсианского железа...")
    ingot_texture = create_mars_iron_ingot()
    ingot_path = os.path.join(item_dir, "mars_iron_ingot.png")
    ingot_texture.save(ingot_path)
    print(f"[OK] Текстура слитка сохранена: {ingot_path}")
    
    # 3. Текстуры инструментов
    tools = ["sword", "pickaxe", "axe", "shovel", "hoe"]
    for tool in tools:
        print(f"Создание текстуры {tool}...")
        tool_texture = create_mars_tool(tool)
        tool_path = os.path.join(item_dir, f"mars_iron_{tool}.png")
        tool_texture.save(tool_path)
        print(f"[OK] Текстура {tool} сохранена: {tool_path}")
    
    # 4. Текстура лунной палки
    print("Создание текстуры лунной палки...")
    stick_texture = create_lunar_stick()
    stick_path = os.path.join(item_dir, "lunar_stick.png")
    stick_texture.save(stick_path)
    print(f"[OK] Текстура лунной палки сохранена: {stick_path}")
    
    print("\n[OK] Все текстуры успешно созданы!")

if __name__ == "__main__":
    main()


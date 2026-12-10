#!/usr/bin/env python3
"""
Скрипт для генерации текстур Лунного Железа и связанных предметов
Генерирует текстуры для руды, инструментов, брони и других предметов
"""

from PIL import Image, ImageDraw, ImageFilter
import os

def create_iron_ore_overlay():
    """Создает текстуру железной руды для наложения (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета железной руды (желтовато-коричневые пятна)
    ore_color1 = (180, 140, 100, 255)  # Светло-коричневый
    ore_color2 = (160, 120, 80, 255)   # Средне-коричневый
    ore_color3 = (140, 100, 60, 255)   # Темно-коричневый
    ore_color4 = (200, 160, 120, 255)  # Очень светло-коричневый
    
    # Создаем случайный паттерн руды
    import random
    random.seed(42)  # Для воспроизводимости
    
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

def create_lunar_iron_ore(base_texture_path):
    """Создает текстуру руды Лунного Железа, накладывая руду на базовую текстуру"""
    # Загружаем базовую текстуру (lunar_stone или moon_rock)
    if not os.path.exists(base_texture_path):
        print(f"ОШИБКА: Файл {base_texture_path} не найден!")
        return None
    
    base_img = Image.open(base_texture_path).convert('RGBA')
    
    # Создаем текстуру руды для наложения
    ore_overlay = create_iron_ore_overlay()
    
    # Масштабируем overlay до размера базовой текстуры
    if base_img.size != ore_overlay.size:
        ore_overlay = ore_overlay.resize(base_img.size, Image.NEAREST)
    
    # Накладываем руду на базовую текстуру с прозрачностью
    result = base_img.copy()
    result = Image.alpha_composite(result, ore_overlay)
    
    return result

def create_lunar_iron_ingot():
    """Создает текстуру слитка Лунного Железа (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета лунного железа (серебристо-синий оттенок)
    metal_main = (180, 190, 210, 255)  # Светло-серебристый с синевой
    metal_light = (200, 210, 230, 255)  # Очень светлый
    metal_dark = (140, 150, 170, 255)   # Темный
    metal_shadow = (100, 110, 130, 255) # Тень
    
    # Основная форма слитка (овал)
    draw.ellipse([2, 4, 14, 12], fill=metal_main)
    
    # Светлые блики
    draw.ellipse([3, 5, 13, 11], fill=metal_light)
    draw.ellipse([4, 6, 10, 9], fill=(220, 230, 250, 255))
    
    # Темные тени
    draw.ellipse([2, 4, 14, 12], outline=metal_dark, width=1)
    draw.ellipse([8, 7, 14, 12], fill=metal_shadow)
    
    # Детали - линии на слитке
    for i in range(3):
        y = 6 + i * 2
        draw.line([3, y, 13, y], fill=metal_dark, width=1)
    
    return img

def create_lunar_armor_piece(name):
    """Создает текстуру части лунной брони (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета лунной брони (серебристо-синий)
    armor_main = (160, 170, 190, 255)
    armor_light = (190, 200, 220, 255)
    armor_dark = (120, 130, 150, 255)
    armor_detail = (100, 120, 160, 255)  # Синие детали
    
    if name == "helmet":
        # Шлем - круглая форма
        draw.ellipse([3, 2, 13, 12], fill=armor_main)
        draw.ellipse([4, 3, 12, 11], fill=armor_light)
        # Визор
        draw.ellipse([5, 4, 11, 8], fill=armor_detail)
        draw.ellipse([6, 5, 10, 7], fill=(80, 100, 140, 200))
        # Детали
        draw.arc([3, 2, 13, 12], 0, 180, fill=armor_dark, width=2)
        
    elif name == "chestplate":
        # Кираса - форма нагрудника
        draw.polygon([(8, 1), (3, 4), (3, 12), (8, 15), (13, 12), (13, 4)], fill=armor_main)
        draw.polygon([(8, 2), (4, 5), (4, 11), (8, 14), (12, 11), (12, 5)], fill=armor_light)
        # Центральная деталь
        draw.ellipse([6, 6, 10, 10], fill=armor_detail)
        draw.ellipse([7, 7, 9, 9], fill=(80, 100, 140, 255))
        
    elif name == "leggings":
        # Поножи - две ноги
        # Левая нога
        draw.rectangle([2, 1, 7, 15], fill=armor_main)
        draw.rectangle([3, 2, 6, 14], fill=armor_light)
        # Правая нога
        draw.rectangle([9, 1, 14, 15], fill=armor_main)
        draw.rectangle([10, 2, 13, 14], fill=armor_light)
        # Детали
        draw.rectangle([2, 7, 7, 9], fill=armor_detail)
        draw.rectangle([9, 7, 14, 9], fill=armor_detail)
        
    elif name == "boots":
        # Ботинки - два ботинка
        # Левый ботинок
        draw.ellipse([1, 8, 7, 15], fill=armor_main)
        draw.ellipse([2, 9, 6, 14], fill=armor_light)
        draw.rectangle([1, 12, 7, 15], fill=armor_dark)
        # Правый ботинок
        draw.ellipse([9, 8, 15, 15], fill=armor_main)
        draw.ellipse([10, 9, 14, 14], fill=armor_light)
        draw.rectangle([9, 12, 15, 15], fill=armor_dark)
    
    return img

def create_lunar_tool(name):
    """Создает текстуру лунно-железного инструмента (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета инструмента
    metal_main = (170, 180, 200, 255)
    metal_light = (200, 210, 230, 255)
    metal_dark = (130, 140, 160, 255)
    wood = (100, 70, 40, 255)
    
    if name == "sword":
        # Меч - лезвие и рукоять
        # Лезвие
        draw.polygon([(8, 0), (6, 10), (10, 10)], fill=metal_main)
        draw.polygon([(8, 1), (7, 9), (9, 9)], fill=metal_light)
        # Рукоять
        draw.rectangle([7, 10, 9, 16], fill=wood)
        draw.rectangle([7, 10, 9, 12], fill=metal_dark)
        # Крестовина
        draw.rectangle([5, 9, 11, 11], fill=metal_dark)
        
    elif name == "pickaxe":
        # Кирка - два острия и рукоять
        # Левое острие
        draw.polygon([(4, 0), (2, 6), (6, 6)], fill=metal_main)
        draw.polygon([(4, 1), (3, 5), (5, 5)], fill=metal_light)
        # Правое острие
        draw.polygon([(12, 0), (10, 6), (14, 6)], fill=metal_main)
        draw.polygon([(12, 1), (11, 5), (13, 5)], fill=metal_light)
        # Центральная часть
        draw.rectangle([6, 2, 10, 8], fill=metal_main)
        draw.rectangle([7, 3, 9, 7], fill=metal_light)
        # Рукоять
        draw.rectangle([7, 8, 9, 16], fill=wood)
        
    elif name == "axe":
        # Топор - лезвие и рукоять
        # Лезвие
        draw.polygon([(2, 0), (0, 8), (6, 8)], fill=metal_main)
        draw.polygon([(2, 1), (1, 7), (5, 7)], fill=metal_light)
        # Обух
        draw.rectangle([6, 2, 10, 8], fill=metal_main)
        draw.rectangle([7, 3, 9, 7], fill=metal_light)
        # Рукоять
        draw.rectangle([7, 8, 9, 16], fill=wood)
        
    elif name == "shovel":
        # Лопата - лезвие и рукоять
        # Лезвие
        draw.polygon([(8, 0), (4, 8), (12, 8)], fill=metal_main)
        draw.polygon([(8, 1), (5, 7), (11, 7)], fill=metal_light)
        # Центральная часть
        draw.rectangle([7, 6, 9, 10], fill=metal_main)
        # Рукоять
        draw.rectangle([7, 10, 9, 16], fill=wood)
        
    elif name == "hoe":
        # Мотыга - изогнутое лезвие и рукоять
        # Лезвие (изогнутое)
        draw.ellipse([2, 0, 10, 6], fill=metal_main)
        draw.ellipse([3, 1, 9, 5], fill=metal_light)
        # Соединение
        draw.rectangle([6, 4, 8, 10], fill=metal_main)
        # Рукоять
        draw.rectangle([7, 10, 9, 16], fill=wood)
        
    elif name == "spear":
        # Копьё - длинное острие и рукоять
        # Острие
        draw.polygon([(8, 0), (6, 8), (10, 8)], fill=metal_main)
        draw.polygon([(8, 1), (7, 7), (9, 7)], fill=metal_light)
        # Древко
        draw.rectangle([7, 8, 9, 16], fill=wood)
        # Металлическое кольцо
        draw.rectangle([6, 8, 10, 10], fill=metal_dark)
    
    return img

def main():
    """Главная функция - создает все текстуры"""
    import sys
    import io
    # Устанавливаем UTF-8 для вывода
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    
    print("Генерация текстур Лунного Железа для Galacticube...")
    
    # Создаем директории если их нет
    base_dir = "src/main/resources/assets/galacticube/textures"
    os.makedirs(f"{base_dir}/block", exist_ok=True)
    os.makedirs(f"{base_dir}/item", exist_ok=True)
    
    # 1. Создаем текстуру руды Лунного Железа
    print("\n1. Создание текстуры руды Лунного Железа...")
    # Пробуем использовать lunar_stone, если нет - moon_rock
    stone_path = f"{base_dir}/block/lunar_stone.png"
    if not os.path.exists(stone_path):
        stone_path = f"{base_dir}/block/moon_rock.png"
    
    ore_img = create_lunar_iron_ore(stone_path)
    if ore_img:
        ore_path = f"{base_dir}/block/lunar_iron_ore.png"
        ore_img.save(ore_path)
        print(f"   [OK] Сохранено: {ore_path}")
    else:
        print(f"   [ОШИБКА] Не удалось создать текстуру руды")
    
    # 2. Создаем слиток
    print("\n2. Создание текстуры слитка Лунного Железа...")
    ingot_img = create_lunar_iron_ingot()
    ingot_path = f"{base_dir}/item/lunar_iron_ingot.png"
    ingot_img.save(ingot_path)
    print(f"   [OK] Сохранено: {ingot_path}")
    
    # 3. Создаем броню
    print("\n3. Создание текстур лунной брони...")
    armor_pieces = ["helmet", "chestplate", "leggings", "boots"]
    for piece in armor_pieces:
        armor_img = create_lunar_armor_piece(piece)
        armor_path = f"{base_dir}/item/lunar_{piece}.png"
        armor_img.save(armor_path)
        print(f"   [OK] Сохранено: {armor_path}")
    
    # 4. Создаем инструменты
    print("\n4. Создание текстур лунно-железных инструментов...")
    tools = ["sword", "pickaxe", "axe", "shovel", "hoe", "spear"]
    for tool in tools:
        tool_img = create_lunar_tool(tool)
        tool_path = f"{base_dir}/item/lunar_iron_{tool}.png"
        tool_img.save(tool_path)
        print(f"   [OK] Сохранено: {tool_path}")
    
    print("\n✓ Все текстуры Лунного Железа успешно созданы!")

if __name__ == "__main__":
    main()


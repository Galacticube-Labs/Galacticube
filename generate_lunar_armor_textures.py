#!/usr/bin/env python3
"""
Скрипт для генерации текстур Лунной Брони
Создает текстуры для моделей брони (layer_1 и layer_2)
"""

from PIL import Image, ImageDraw
import os

def create_lunar_armor_layer_1():
    """Создает первый слой лунной брони 64x32"""
    img = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета лунной брони (серебристо-синий)
    armor_main = (160, 170, 190, 255)  # Основной цвет
    armor_light = (190, 200, 220, 255)  # Светлый
    armor_dark = (120, 130, 150, 255)   # Темный
    armor_detail = (100, 120, 160, 255)  # Синие детали
    armor_highlight = (220, 230, 250, 255)  # Блики
    
    # ШЛЕМ (8x8, позиция: 0, 0)
    helmet_x, helmet_y = 0, 0
    # Основной цвет
    draw.rectangle([helmet_x, helmet_y, helmet_x+8, helmet_y+8], fill=armor_main)
    # Светлые участки
    draw.rectangle([helmet_x+1, helmet_y+1, helmet_x+7, helmet_y+7], fill=armor_light)
    # Визор (синий)
    draw.ellipse([helmet_x+1, helmet_y+2, helmet_x+7, helmet_y+6], fill=armor_detail)
    draw.ellipse([helmet_x+2, helmet_y+3, helmet_x+6, helmet_y+5], fill=(80, 100, 140, 200))
    # Металлические детали
    draw.rectangle([helmet_x, helmet_y, helmet_x+8, helmet_y+1], fill=armor_highlight)
    draw.rectangle([helmet_x, helmet_y+7, helmet_x+8, helmet_y+8], fill=armor_highlight)
    # Вентиляционные отверстия
    for i in range(3):
        x = helmet_x + 2 + i * 2
        draw.rectangle([x, helmet_y+6, x+1, helmet_y+7], fill=armor_dark)
    
    # НАГРУДНИК (8x12, позиция: 16, 8)
    chest_x, chest_y = 16, 8
    draw.rectangle([chest_x, chest_y, chest_x+8, chest_y+12], fill=armor_main)
    # Светлые участки
    draw.rectangle([chest_x+1, chest_y+1, chest_x+7, chest_y+11], fill=armor_light)
    # Центральный символ/логотип
    draw.ellipse([chest_x+2, chest_y+2, chest_x+6, chest_y+6], fill=armor_detail)
    draw.ellipse([chest_x+3, chest_y+3, chest_x+5, chest_y+5], fill=(80, 100, 140, 255))
    # Ремни и детали
    draw.rectangle([chest_x, chest_y+6, chest_x+8, chest_y+7], fill=armor_dark)
    draw.rectangle([chest_x+3, chest_y, chest_x+5, chest_y+12], fill=armor_dark)
    # Блики
    draw.rectangle([chest_x, chest_y, chest_x+8, chest_y+1], fill=armor_highlight)
    
    # Задняя часть нагрудника (32, 20)
    back_x, back_y = 32, 20
    draw.rectangle([back_x, back_y, back_x+8, back_y+12], fill=armor_main)
    draw.rectangle([back_x+1, back_y+1, back_x+7, back_y+11], fill=armor_light)
    # Рюкзак/баллон
    draw.ellipse([back_x+1, back_y+2, back_x+7, back_y+8], fill=armor_detail)
    draw.rectangle([back_x+2, back_y+3, back_x+6, back_y+7], fill=(80, 100, 140, 255))
    
    # ПОНОЖИ (8x12, позиция: 0, 8)
    legs_x, legs_y = 0, 8
    draw.rectangle([legs_x, legs_y, legs_x+8, legs_y+12], fill=armor_main)
    draw.rectangle([legs_x+1, legs_y+1, legs_x+7, legs_y+11], fill=armor_light)
    # Ремни на ногах
    draw.rectangle([legs_x, legs_y+4, legs_x+8, legs_y+5], fill=armor_dark)
    draw.rectangle([legs_x, legs_y+8, legs_x+8, legs_y+9], fill=armor_dark)
    # Блики
    draw.rectangle([legs_x, legs_y, legs_x+8, legs_y+1], fill=armor_highlight)
    
    # Задняя часть поножей (32, 20)
    back_legs_x, back_legs_y = 32, 20
    draw.rectangle([back_legs_x, back_legs_y, back_legs_x+8, back_legs_y+12], fill=armor_main)
    draw.rectangle([back_legs_x+1, back_legs_y+1, back_legs_x+7, back_legs_y+11], fill=armor_light)
    
    # БОТИНКИ (4x4, позиция: 4, 0)
    boot_r_x, boot_r_y = 4, 0
    draw.rectangle([boot_r_x, boot_r_y, boot_r_x+4, boot_r_y+4], fill=armor_main)
    draw.rectangle([boot_r_x+1, boot_r_y+1, boot_r_x+3, boot_r_y+3], fill=armor_light)
    # Подошва
    draw.rectangle([boot_r_x, boot_r_y+3, boot_r_x+4, boot_r_y+4], fill=armor_dark)
    # Детали
    draw.rectangle([boot_r_x+1, boot_r_y+1, boot_r_x+3, boot_r_y+2], fill=armor_detail)
    
    # Левый ботинок (12, 0)
    boot_l_x, boot_l_y = 12, 0
    draw.rectangle([boot_l_x, boot_l_y, boot_l_x+4, boot_l_y+4], fill=armor_main)
    draw.rectangle([boot_l_x+1, boot_l_y+1, boot_l_x+3, boot_l_y+3], fill=armor_light)
    draw.rectangle([boot_l_x, boot_l_y+3, boot_l_x+4, boot_l_y+4], fill=armor_dark)
    draw.rectangle([boot_l_x+1, boot_l_y+1, boot_l_x+3, boot_l_y+2], fill=armor_detail)
    
    return img

def create_lunar_armor_layer_2():
    """Создает второй слой лунной брони 64x32 (дополнительные детали)"""
    img = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета для деталей (полупрозрачные)
    armor_detail = (100, 120, 160, 200)
    armor_dark = (80, 90, 110, 180)
    armor_highlight = (220, 230, 250, 150)
    
    # Дополнительные детали на шлеме
    helmet_x, helmet_y = 0, 0
    # Антенна
    draw.rectangle([helmet_x+3, helmet_y-1, helmet_x+5, helmet_y], fill=armor_highlight)
    # Дополнительные вентиляционные отверстия
    for i in range(4):
        x = helmet_x + 1 + i * 1.5
        draw.rectangle([int(x), helmet_y+1, int(x)+1, helmet_y+2], fill=armor_dark)
    
    # Карманы на нагруднике
    chest_x, chest_y = 16, 8
    # Карманы
    draw.rectangle([chest_x+1, chest_y+7, chest_x+3, chest_y+9], fill=armor_dark)
    draw.rectangle([chest_x+5, chest_y+7, chest_x+7, chest_y+9], fill=armor_dark)
    # Инструменты/детали
    draw.rectangle([chest_x+0, chest_y+9, chest_x+2, chest_y+11], fill=armor_detail)
    draw.rectangle([chest_x+6, chest_y+9, chest_x+8, chest_y+11], fill=armor_detail)
    
    # Тени и объем на поножах
    legs_x, legs_y = 0, 8
    draw.rectangle([legs_x+0, legs_y+2, legs_x+1, legs_y+12], fill=armor_dark)
    draw.rectangle([legs_x+7, legs_y+2, legs_x+8, legs_y+12], fill=armor_dark)
    
    # Дополнительные детали на ботинках
    boot_r_x, boot_r_y = 4, 0
    draw.rectangle([boot_r_x+1, boot_r_y+1, boot_r_x+3, boot_r_y+2], fill=armor_detail)
    
    boot_l_x, boot_l_y = 12, 0
    draw.rectangle([boot_l_x+1, boot_l_y+1, boot_l_x+3, boot_l_y+2], fill=armor_detail)
    
    return img

def main():
    """Главная функция - создает текстуры брони"""
    import sys
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    
    print("Генерация текстур Лунной Брони...")
    
    base_dir = "src/main/resources/assets/galacticube/textures/models/armor"
    os.makedirs(base_dir, exist_ok=True)
    
    print("Создание первого слоя лунной брони...")
    layer1 = create_lunar_armor_layer_1()
    layer1_path = f"{base_dir}/lunar_iron_layer_1.png"
    layer1.save(layer1_path)
    print(f"   [OK] Сохранено: {layer1_path}")
    
    print("Создание второго слоя лунной брони...")
    layer2 = create_lunar_armor_layer_2()
    layer2_path = f"{base_dir}/lunar_iron_layer_2.png"
    layer2.save(layer2_path)
    print(f"   [OK] Сохранено: {layer2_path}")
    
    print("\n✓ Все текстуры Лунной Брони успешно созданы!")

if __name__ == "__main__":
    main()


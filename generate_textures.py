#!/usr/bin/env python3
"""
Скрипт для генерации текстур для Galacticube мода
Генерирует текстуры для лунного босса, лунного стража и скафандра
"""

from PIL import Image, ImageDraw, ImageFilter
import os

def create_lunar_boss_texture():
    """Создает текстуру лунного босса 64x64 (модель игрока)"""
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета
    dark_gray = (40, 40, 50, 255)
    medium_gray = (60, 60, 75, 255)
    light_gray = (80, 80, 100, 255)
    purple = (100, 50, 150, 255)
    bright_purple = (150, 100, 200, 255)
    dark_purple = (50, 25, 75, 255)
    metal = (120, 120, 140, 255)
    
    # ГОЛОВА (8x8, позиция: 8, 0)
    # Лицо
    head_x, head_y = 8, 0
    # Основной цвет головы
    draw.rectangle([head_x, head_y, head_x+8, head_y+8], fill=dark_gray)
    # Глаза (фиолетовые светящиеся)
    draw.rectangle([head_x+2, head_y+2, head_x+3, head_y+3], fill=bright_purple)
    draw.rectangle([head_x+5, head_y+2, head_x+6, head_y+3], fill=bright_purple)
    # Рот
    draw.rectangle([head_x+2, head_y+5, head_x+6, head_y+6], fill=dark_purple)
    # Металлические детали
    draw.rectangle([head_x, head_y, head_x+8, head_y+1], fill=metal)
    draw.rectangle([head_x, head_y+7, head_x+8, head_y+8], fill=metal)
    
    # ТЕЛО (8x12, позиция: 20, 8)
    body_x, body_y = 20, 8
    # Передняя часть
    draw.rectangle([body_x, body_y, body_x+8, body_y+12], fill=medium_gray)
    # Грудь с фиолетовым символом
    draw.ellipse([body_x+2, body_y+2, body_x+6, body_y+6], fill=purple)
    draw.rectangle([body_x+3, body_y+3, body_x+5, body_y+5], fill=bright_purple)
    # Металлические полосы
    draw.rectangle([body_x, body_y+8, body_x+8, body_y+9], fill=metal)
    draw.rectangle([body_x, body_y+10, body_x+8, body_y+11], fill=metal)
    
    # Задняя часть тела (32, 20)
    back_x, back_y = 32, 20
    draw.rectangle([back_x, back_y, back_x+8, back_y+12], fill=dark_gray)
    draw.rectangle([back_x+2, back_y+2, back_x+6, back_y+10], fill=purple)
    
    # ПРАВАЯ РУКА (4x12, позиция: 16, 8)
    arm_r_x, arm_r_y = 16, 8
    draw.rectangle([arm_r_x, arm_r_y, arm_r_x+4, arm_r_y+12], fill=medium_gray)
    draw.rectangle([arm_r_x, arm_r_y, arm_r_x+4, arm_r_y+2], fill=metal)
    draw.rectangle([arm_r_x, arm_r_y+10, arm_r_x+4, arm_r_y+12], fill=metal)
    
    # ЛЕВАЯ РУКА (4x12, позиция: 40, 8)
    arm_l_x, arm_l_y = 40, 8
    draw.rectangle([arm_l_x, arm_l_y, arm_l_x+4, arm_l_y+12], fill=medium_gray)
    draw.rectangle([arm_l_x, arm_l_y, arm_l_x+4, arm_l_y+2], fill=metal)
    draw.rectangle([arm_l_x, arm_l_y+10, arm_l_x+4, arm_l_y+12], fill=metal)
    
    # ПРАВАЯ НОГА (4x12, позиция: 4, 8)
    leg_r_x, leg_r_y = 4, 8
    draw.rectangle([leg_r_x, leg_r_y, leg_r_x+4, leg_r_y+12], fill=dark_gray)
    draw.rectangle([leg_r_x, leg_r_y, leg_r_x+4, leg_r_y+2], fill=metal)
    draw.rectangle([leg_r_x, leg_r_y+10, leg_r_x+4, leg_r_y+12], fill=metal)
    
    # ЛЕВАЯ НОГА (4x12, позиция: 20, 20)
    leg_l_x, leg_l_y = 20, 20
    draw.rectangle([leg_l_x, leg_l_y, leg_l_x+4, leg_l_y+12], fill=dark_gray)
    draw.rectangle([leg_l_x, leg_l_y, leg_l_x+4, leg_l_y+2], fill=metal)
    draw.rectangle([leg_l_x, leg_l_y+10, leg_l_x+4, leg_l_y+12], fill=metal)
    
    # Дополнительные детали - энергетические узоры
    for i in range(3):
        y = 8 + i * 4
        draw.rectangle([body_x+1, y, body_x+2, y+1], fill=bright_purple)
        draw.rectangle([body_x+6, y, body_x+7, y+1], fill=bright_purple)
    
    return img

def create_lunar_guardian_texture():
    """Создает текстуру лунного стража 64x32 (модель зомби)"""
    img = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета (похожие на босса, но проще)
    dark_gray = (50, 50, 60, 255)
    medium_gray = (70, 70, 85, 255)
    light_gray = (90, 90, 110, 255)
    purple = (80, 40, 120, 255)
    metal = (100, 100, 120, 255)
    
    # ГОЛОВА (8x8, позиция: 0, 0)
    head_x, head_y = 0, 0
    draw.rectangle([head_x, head_y, head_x+8, head_y+8], fill=dark_gray)
    # Глаза
    draw.rectangle([head_x+2, head_y+2, head_x+3, head_y+3], fill=purple)
    draw.rectangle([head_x+5, head_y+2, head_x+6, head_y+3], fill=purple)
    # Рот
    draw.rectangle([head_x+2, head_y+5, head_x+6, head_y+6], fill=(30, 30, 40, 255))
    
    # ТЕЛО (8x12, позиция: 16, 8)
    body_x, body_y = 16, 8
    draw.rectangle([body_x, body_y, body_x+8, body_y+12], fill=medium_gray)
    # Простой символ
    draw.rectangle([body_x+3, body_y+3, body_x+5, body_y+5], fill=purple)
    # Металлические детали
    draw.rectangle([body_x, body_y+8, body_x+8, body_y+9], fill=metal)
    
    # Задняя часть тела (32, 20)
    back_x, back_y = 32, 20
    draw.rectangle([back_x, back_y, back_x+8, back_y+12], fill=dark_gray)
    
    # ПРАВАЯ РУКА (4x12, позиция: 8, 8)
    arm_r_x, arm_r_y = 8, 8
    draw.rectangle([arm_r_x, arm_r_y, arm_r_x+4, arm_r_y+12], fill=medium_gray)
    
    # ЛЕВАЯ РУКА (4x12, позиция: 40, 8)
    arm_l_x, arm_l_y = 40, 8
    draw.rectangle([arm_l_x, arm_l_y, arm_l_x+4, arm_l_y+12], fill=medium_gray)
    
    # ПРАВАЯ НОГА (4x12, позиция: 0, 8)
    leg_r_x, leg_r_y = 0, 8
    draw.rectangle([leg_r_x, leg_r_y, leg_r_x+4, leg_r_y+12], fill=dark_gray)
    
    # ЛЕВАЯ НОГА (4x12, позиция: 16, 20)
    leg_l_x, leg_l_y = 16, 20
    draw.rectangle([leg_l_x, leg_l_y, leg_l_x+4, leg_l_y+12], fill=dark_gray)
    
    return img

def create_space_suit_layer_1():
    """Создает первый слой скафандра 64x32"""
    img = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета скафандра
    white = (240, 240, 245, 255)
    light_gray = (200, 200, 210, 255)
    dark_gray = (150, 150, 160, 255)
    gold = (255, 215, 0, 255)
    blue = (100, 150, 255, 200)  # Стекло шлема
    black = (30, 30, 40, 255)
    
    # ШЛЕМ (8x8, позиция: 0, 0)
    helmet_x, helmet_y = 0, 0
    # Основной цвет
    draw.rectangle([helmet_x, helmet_y, helmet_x+8, helmet_y+8], fill=white)
    # Стеклянное окно (синее)
    draw.ellipse([helmet_x+1, helmet_y+2, helmet_x+7, helmet_y+6], fill=blue)
    draw.rectangle([helmet_x+2, helmet_y+3, helmet_x+6, helmet_y+5], fill=(150, 200, 255, 180))
    # Металлические детали (золотые)
    draw.rectangle([helmet_x, helmet_y, helmet_x+8, helmet_y+1], fill=gold)
    draw.rectangle([helmet_x, helmet_y+7, helmet_x+8, helmet_y+8], fill=gold)
    draw.rectangle([helmet_x, helmet_y, helmet_x+1, helmet_y+8], fill=gold)
    draw.rectangle([helmet_x+7, helmet_y, helmet_x+8, helmet_y+8], fill=gold)
    # Вентиляционные отверстия
    for i in range(3):
        x = helmet_x + 2 + i * 2
        draw.rectangle([x, helmet_y+6, x+1, helmet_y+7], fill=black)
    
    # НАГРУДНИК (8x12, позиция: 16, 8)
    chest_x, chest_y = 16, 8
    draw.rectangle([chest_x, chest_y, chest_x+8, chest_y+12], fill=white)
    # Логотип/символ
    draw.ellipse([chest_x+2, chest_y+2, chest_x+6, chest_y+6], fill=blue)
    draw.rectangle([chest_x+3, chest_y+3, chest_x+5, chest_y+5], fill=gold)
    # Ремни
    draw.rectangle([chest_x, chest_y+6, chest_x+8, chest_y+7], fill=dark_gray)
    draw.rectangle([chest_x+3, chest_y, chest_y+12, chest_y+1], fill=dark_gray)
    draw.rectangle([chest_x+3, chest_y+11, chest_y+12, chest_y+12], fill=dark_gray)
    
    # Задняя часть нагрудника (32, 20)
    back_x, back_y = 32, 20
    draw.rectangle([back_x, back_y, back_x+8, back_y+12], fill=light_gray)
    # Рюкзак/баллон
    draw.ellipse([back_x+1, back_y+2, back_x+7, back_y+8], fill=white)
    draw.rectangle([back_x+2, back_y+3, back_x+6, back_y+7], fill=blue)
    
    # ПОНОЖИ (8x12, позиция: 0, 8)
    legs_x, legs_y = 0, 8
    draw.rectangle([legs_x, legs_y, legs_x+8, legs_y+12], fill=white)
    # Ремни на ногах
    draw.rectangle([legs_x, legs_y+4, legs_x+8, legs_y+5], fill=dark_gray)
    draw.rectangle([legs_x, legs_y+8, legs_x+8, legs_y+9], fill=dark_gray)
    
    # Задняя часть поножей (32, 20)
    back_legs_x, back_legs_y = 32, 20
    draw.rectangle([back_legs_x, back_legs_y, back_legs_x+8, back_legs_y+12], fill=light_gray)
    
    # БОТИНКИ (4x4, позиция: 4, 0)
    boot_r_x, boot_r_y = 4, 0
    draw.rectangle([boot_r_x, boot_r_y, boot_r_x+4, boot_r_y+4], fill=white)
    draw.rectangle([boot_r_x, boot_r_y+3, boot_r_x+4, boot_r_y+4], fill=dark_gray)
    # Подошва
    draw.rectangle([boot_r_x, boot_r_y+3, boot_r_x+4, boot_r_y+4], fill=black)
    
    # Левый ботинок (12, 0)
    boot_l_x, boot_l_y = 12, 0
    draw.rectangle([boot_l_x, boot_l_y, boot_l_x+4, boot_l_y+4], fill=white)
    draw.rectangle([boot_l_x, boot_l_y+3, boot_l_x+4, boot_l_y+4], fill=dark_gray)
    draw.rectangle([boot_l_x, boot_l_y+3, boot_l_x+4, boot_l_y+4], fill=black)
    
    return img

def create_space_suit_layer_2():
    """Создает второй слой скафандра 64x32 (дополнительные детали)"""
    img = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Цвета для деталей
    dark_gray = (100, 100, 110, 200)
    gold = (255, 215, 0, 180)
    blue = (80, 120, 200, 150)
    black = (20, 20, 30, 200)
    
    # Дополнительные детали на шлеме
    helmet_x, helmet_y = 0, 0
    # Антенна
    draw.rectangle([helmet_x+3, helmet_y-1, helmet_x+5, helmet_y], fill=gold)
    # Дополнительные вентиляционные отверстия
    for i in range(4):
        x = helmet_x + 1 + i * 1.5
        draw.rectangle([int(x), helmet_y+1, int(x)+1, helmet_y+2], fill=dark_gray)
    
    # Карманы на нагруднике
    chest_x, chest_y = 16, 8
    # Карманы
    draw.rectangle([chest_x+1, chest_y+7, chest_x+3, chest_y+9], fill=dark_gray)
    draw.rectangle([chest_x+5, chest_y+7, chest_x+7, chest_y+9], fill=dark_gray)
    # Инструменты/детали
    draw.rectangle([chest_x+0, chest_y+9, chest_x+2, chest_y+11], fill=gold)
    draw.rectangle([chest_x+6, chest_y+9, chest_x+8, chest_y+11], fill=gold)
    
    # Тени и объем на поножах
    legs_x, legs_y = 0, 8
    draw.rectangle([legs_x+0, legs_y+2, legs_x+1, legs_y+12], fill=dark_gray)
    draw.rectangle([legs_x+7, legs_y+2, legs_x+8, legs_y+12], fill=dark_gray)
    
    # Дополнительные детали на ботинках
    boot_r_x, boot_r_y = 4, 0
    draw.rectangle([boot_r_x+1, boot_r_y+1, boot_r_x+3, boot_r_y+2], fill=gold)
    
    boot_l_x, boot_l_y = 12, 0
    draw.rectangle([boot_l_x+1, boot_l_y+1, boot_l_x+3, boot_l_y+2], fill=gold)
    
    return img

def main():
    """Главная функция - создает все текстуры"""
    import sys
    import io
    # Устанавливаем UTF-8 для вывода
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    
    print("Генерация текстур для Galacticube...")
    
    # Создаем директории если их нет
    base_dir = "src/main/resources/assets/galacticube/textures"
    os.makedirs(f"{base_dir}/entity", exist_ok=True)
    os.makedirs(f"{base_dir}/models/armor", exist_ok=True)
    
    # Генерируем текстуры
    print("Создание текстуры лунного босса...")
    boss_img = create_lunar_boss_texture()
    boss_path = f"{base_dir}/entity/lunar_boss.png"
    boss_img.save(boss_path)
    print(f"[OK] Сохранено: {boss_path}")
    
    print("Создание текстуры лунного стража...")
    guardian_img = create_lunar_guardian_texture()
    guardian_path = f"{base_dir}/entity/lunar_guardian.png"
    guardian_img.save(guardian_path)
    print(f"[OK] Сохранено: {guardian_path}")
    
    print("Создание первого слоя скафандра...")
    suit_layer1 = create_space_suit_layer_1()
    layer1_path = f"{base_dir}/models/armor/space_layer_1.png"
    suit_layer1.save(layer1_path)
    print(f"[OK] Сохранено: {layer1_path}")
    
    print("Создание второго слоя скафандра...")
    suit_layer2 = create_space_suit_layer_2()
    layer2_path = f"{base_dir}/models/armor/space_layer_2.png"
    suit_layer2.save(layer2_path)
    print(f"[OK] Сохранено: {layer2_path}")
    
    print("\nВсе текстуры успешно созданы!")

if __name__ == "__main__":
    main()


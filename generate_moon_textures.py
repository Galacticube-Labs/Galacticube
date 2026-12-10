#!/usr/bin/env python3
"""
Скрипт для генерации текстур блоков спутников
"""

from PIL import Image, ImageDraw
import os

def create_io_stone():
    """Создает текстуру камня Ио (16x16) - желто-оранжевый, вулканический"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (200, 150, 80, 255)  # Желто-оранжевый
    light_color = (230, 180, 100, 255)
    dark_color = (160, 120, 60, 255)
    detail_color = (220, 160, 90, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(50)
    
    for _ in range(30):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        size = random.randint(1, 3)
        color = random.choice([light_color, dark_color, detail_color])
        draw.ellipse([x, y, x+size, y+size], fill=color)
    
    for i in range(4):
        x1 = random.randint(0, 15)
        y1 = random.randint(0, 15)
        x2 = random.randint(0, 15)
        y2 = random.randint(0, 15)
        draw.line([x1, y1, x2, y2], fill=dark_color, width=1)
    
    return img

def create_io_dust():
    """Создает текстуру пыли Ио (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (220, 170, 100, 255)
    light_color = (240, 200, 130, 255)
    dark_color = (180, 130, 70, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(51)
    
    for _ in range(50):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        color = random.choice([light_color, dark_color])
        draw.ellipse([x, y, x+1, y+1], fill=color)
    
    return img

def create_europa_stone():
    """Создает текстуру камня Европы (16x16) - светло-голубой, ледяной"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (180, 200, 220, 255)  # Светло-голубой
    light_color = (200, 220, 240, 255)
    dark_color = (140, 160, 180, 255)
    detail_color = (190, 210, 230, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(52)
    
    for _ in range(25):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        size = random.randint(1, 2)
        color = random.choice([light_color, dark_color, detail_color])
        draw.ellipse([x, y, x+size, y+size], fill=color)
    
    return img

def create_europa_dust():
    """Создает текстуру пыли Европы (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (160, 180, 200, 255)
    light_color = (180, 200, 220, 255)
    dark_color = (140, 160, 180, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(53)
    
    for _ in range(40):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        color = random.choice([light_color, dark_color])
        draw.ellipse([x, y, x+1, y+1], fill=color)
    
    return img

def create_titan_stone():
    """Создает текстуру камня Титана (16x16) - оранжевый"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (180, 120, 60, 255)  # Оранжевый
    light_color = (200, 140, 80, 255)
    dark_color = (150, 100, 50, 255)
    detail_color = (190, 130, 70, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(54)
    
    for _ in range(28):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        size = random.randint(1, 2)
        color = random.choice([light_color, dark_color, detail_color])
        draw.ellipse([x, y, x+size, y+size], fill=color)
    
    return img

def create_titan_dust():
    """Создает текстуру пыли Титана (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (200, 150, 100, 255)
    light_color = (220, 170, 120, 255)
    dark_color = (170, 120, 70, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(55)
    
    for _ in range(45):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        color = random.choice([light_color, dark_color])
        draw.ellipse([x, y, x+1, y+1], fill=color)
    
    return img

def create_enceladus_stone():
    """Создает текстуру камня Энцелада (16x16) - светло-голубой, ледяной"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (190, 210, 230, 255)  # Светло-голубой
    light_color = (210, 230, 250, 255)
    dark_color = (160, 180, 200, 255)
    detail_color = (200, 220, 240, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(56)
    
    for _ in range(24):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        size = random.randint(1, 2)
        color = random.choice([light_color, dark_color, detail_color])
        draw.ellipse([x, y, x+size, y+size], fill=color)
    
    return img

def create_enceladus_dust():
    """Создает текстуру пыли Энцелада (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (170, 190, 210, 255)
    light_color = (190, 210, 230, 255)
    dark_color = (150, 170, 190, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(57)
    
    for _ in range(42):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        color = random.choice([light_color, dark_color])
        draw.ellipse([x, y, x+1, y+1], fill=color)
    
    return img

def create_miranda_stone():
    """Создает текстуру камня Миранды (16x16) - серый"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (110, 110, 120, 255)  # Серый
    light_color = (130, 130, 140, 255)
    dark_color = (90, 90, 100, 255)
    detail_color = (120, 120, 130, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(58)
    
    for _ in range(26):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        size = random.randint(1, 3)
        color = random.choice([light_color, dark_color, detail_color])
        draw.ellipse([x, y, x+size, y+size], fill=color)
    
    return img

def create_miranda_dust():
    """Создает текстуру пыли Миранды (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (100, 100, 110, 255)
    light_color = (120, 120, 130, 255)
    dark_color = (80, 80, 90, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(59)
    
    for _ in range(38):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        color = random.choice([light_color, dark_color])
        draw.ellipse([x, y, x+1, y+1], fill=color)
    
    return img

def create_ariel_stone():
    """Создает текстуру камня Ариэля (16x16) - серый"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (115, 115, 125, 255)  # Серый
    light_color = (135, 135, 145, 255)
    dark_color = (95, 95, 105, 255)
    detail_color = (125, 125, 135, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(60)
    
    for _ in range(27):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        size = random.randint(1, 3)
        color = random.choice([light_color, dark_color, detail_color])
        draw.ellipse([x, y, x+size, y+size], fill=color)
    
    return img

def create_ariel_dust():
    """Создает текстуру пыли Ариэля (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (105, 105, 115, 255)
    light_color = (125, 125, 135, 255)
    dark_color = (85, 85, 95, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(61)
    
    for _ in range(39):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        color = random.choice([light_color, dark_color])
        draw.ellipse([x, y, x+1, y+1], fill=color)
    
    return img

def create_triton_stone():
    """Создает текстуру камня Тритона (16x16) - светло-голубой, ледяной"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (185, 205, 225, 255)  # Светло-голубой
    light_color = (205, 225, 245, 255)
    dark_color = (155, 175, 195, 255)
    detail_color = (195, 215, 235, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(62)
    
    for _ in range(25):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        size = random.randint(1, 2)
        color = random.choice([light_color, dark_color, detail_color])
        draw.ellipse([x, y, x+size, y+size], fill=color)
    
    return img

def create_triton_dust():
    """Создает текстуру пыли Тритона (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (165, 185, 205, 255)
    light_color = (185, 205, 225, 255)
    dark_color = (145, 165, 185, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(63)
    
    for _ in range(41):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        color = random.choice([light_color, dark_color])
        draw.ellipse([x, y, x+1, y+1], fill=color)
    
    return img

def create_nereid_stone():
    """Создает текстуру камня Нереиды (16x16) - серый"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (105, 105, 115, 255)  # Серый
    light_color = (125, 125, 135, 255)
    dark_color = (85, 85, 95, 255)
    detail_color = (115, 115, 125, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(64)
    
    for _ in range(26):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        size = random.randint(1, 3)
        color = random.choice([light_color, dark_color, detail_color])
        draw.ellipse([x, y, x+size, y+size], fill=color)
    
    return img

def create_nereid_dust():
    """Создает текстуру пыли Нереиды (16x16)"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    base_color = (95, 95, 105, 255)
    light_color = (115, 115, 125, 255)
    dark_color = (75, 75, 85, 255)
    
    draw.rectangle([0, 0, 16, 16], fill=base_color)
    
    import random
    random.seed(65)
    
    for _ in range(37):
        x = random.randint(0, 15)
        y = random.randint(0, 15)
        color = random.choice([light_color, dark_color])
        draw.ellipse([x, y, x+1, y+1], fill=color)
    
    return img

def main():
    """Главная функция"""
    base_dir = "src/main/resources/assets/galacticube"
    block_dir = os.path.join(base_dir, "textures/block")
    os.makedirs(block_dir, exist_ok=True)
    
    print("Генерация текстур блоков спутников...")
    
    moons = [
        ("io", create_io_stone, create_io_dust),
        ("europa", create_europa_stone, create_europa_dust),
        ("titan", create_titan_stone, create_titan_dust),
        ("enceladus", create_enceladus_stone, create_enceladus_dust),
        ("miranda", create_miranda_stone, create_miranda_dust),
        ("ariel", create_ariel_stone, create_ariel_dust),
        ("triton", create_triton_stone, create_triton_dust),
        ("nereid", create_nereid_stone, create_nereid_dust),
    ]
    
    for moon_id, stone_func, dust_func in moons:
        print(f"Создание текстур для {moon_id}...")
        
        stone_texture = stone_func()
        stone_path = os.path.join(block_dir, f"{moon_id}_stone.png")
        stone_texture.save(stone_path)
        print(f"  [OK] {moon_id}_stone.png")
        
        dust_texture = dust_func()
        dust_path = os.path.join(block_dir, f"{moon_id}_dust.png")
        dust_texture.save(dust_path)
        print(f"  [OK] {moon_id}_dust.png")
    
    print("\n[OK] Все текстуры спутников успешно созданы!")

if __name__ == "__main__":
    main()


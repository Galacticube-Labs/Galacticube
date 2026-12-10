#!/usr/bin/env python3
"""
Generate textures for global ores + ingots.
Outputs:
  - src/main/resources/assets/galacticube/textures/block/{titanium_ore,nickel_ore,uranium_ore}.png
  - src/main/resources/assets/galacticube/textures/item/{titanium_ingot,nickel_ingot,uranium_ingot}.png
"""

from PIL import Image
import os, random

ROOT_BLOCK = "src/main/resources/assets/galacticube/textures/block"
ROOT_ITEM = "src/main/resources/assets/galacticube/textures/item"

def clamp(v): return max(0, min(255, int(v)))

def noisy_stone(seed, base=(110,110,115)):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16,16), (0,0,0,255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            n = rnd.randint(-18, 18)
            r,g,b = base
            px[x,y] = (clamp(r+n), clamp(g+n), clamp(b+n), 255)
            if rnd.random() < 0.06:
                px[x,y] = (clamp(r+n-22), clamp(g+n-22), clamp(b+n-22), 255)
    return img

def add_ore_specks(img, seed, color, count=34):
    rnd = random.Random(seed)
    px = img.load()
    for _ in range(count):
        x = rnd.randint(0,15); y = rnd.randint(0,15)
        for dx,dy in [(0,0),(1,0),(-1,0),(0,1),(0,-1)]:
            if rnd.random() < 0.55:
                xx,yy = x+dx,y+dy
                if 0<=xx<16 and 0<=yy<16:
                    r,g,b,a = px[xx,yy]
                    cr,cg,cb = color
                    px[xx,yy] = (clamp((r*0.4)+(cr*0.6)), clamp((g*0.4)+(cg*0.6)), clamp((b*0.4)+(cb*0.6)), 255)
    return img

def save(path, img):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)
    print("Wrote", path)

def ingot(seed, base, shine):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16,16), (0,0,0,0))
    px = img.load()
    # simple ingot shape
    for y in range(4,12):
        for x in range(3,13):
            t = (x-3)/(10)
            r = clamp(base[0]*(0.75 + 0.35*(1-t)))
            g = clamp(base[1]*(0.75 + 0.35*(1-t)))
            b = clamp(base[2]*(0.75 + 0.35*(1-t)))
            px[x,y] = (r,g,b,255)
    # top highlight
    for y in range(5,7):
        for x in range(4,12):
            if rnd.random() < 0.85:
                px[x,y] = (shine[0],shine[1],shine[2],255)
    return img

def main():
    ores = {
        "titanium_ore": ((90,115,140), 10),
        "nickel_ore": ((190,175,130), 20),
        "uranium_ore": ((80,220,90), 30),
    }
    for name,(col,seed) in ores.items():
        img = noisy_stone(seed, base=(105,105,110))
        img = add_ore_specks(img, seed+999, col, count=38)
        save(os.path.join(ROOT_BLOCK, f"{name}.png"), img)

    ingots = {
        "titanium_ingot": ((120,160,210),(210,235,255), 101),
        "nickel_ingot": ((200,175,120),(255,235,190), 102),
        "uranium_ingot": ((110,220,120),(230,255,235), 103),
    }
    for name,(base,shine,seed) in ingots.items():
        img = ingot(seed, base, shine)
        save(os.path.join(ROOT_ITEM, f"{name}.png"), img)

if __name__ == "__main__":
    main()



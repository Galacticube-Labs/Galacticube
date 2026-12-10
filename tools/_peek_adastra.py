from collections import Counter
from pathlib import Path
from PIL import Image

base = Path(r"D:\Galacticube\.tmp_adastra\textures")
for p in [
    base / "item/space_helmet.png",
    base / "item/space_suit.png",
    base / "item/space_pants.png",
    base / "item/space_boots.png",
    base / "entity/armor/space_suit.png",
]:
    im = Image.open(p).convert("RGBA")
    print(p.name, im.size)
    colors = []
    for px in im.getdata():
        if px[3] > 200:
            colors.append((px[0] // 16 * 16, px[1] // 16 * 16, px[2] // 16 * 16))
    print("  top", Counter(colors).most_common(8))
    prev = im.resize((im.width * 8, im.height * 8), Image.NEAREST)
    out = Path(r"D:\Galacticube\.tmp_adastra") / f"preview_{p.stem}.png"
    prev.save(out)

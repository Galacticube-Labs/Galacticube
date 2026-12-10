"""Dedicated refined v3d_bevel drafts for Earth, Pluto, and DeeDee (3 options each)."""
from pathlib import Path
import random

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
GUI = Path(r"d:\Galacticube\src\main\resources\assets\galacticube\textures\gui")
SIZE = 16


def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def hue_shade(c, factor, cool=(0.85, 1.05, 0.90), warm=(245, 225, 195)):
	r, g, b = c
	if factor < 1.0:
		t = 1.0 - factor
		return (
			clamp(r * (1.0 - t * cool[0])),
			clamp(g * (1.0 - t * cool[1])),
			clamp(b * (1.0 - t * cool[2])),
		)
	t = factor - 1.0
	return (
		clamp(r + (warm[0] - r) * t * 0.50),
		clamp(g + (warm[1] - g) * t * 0.45),
		clamp(b + (warm[2] - b) * t * 0.38),
	)


def render(grid, pal, *, seed=1, amp=7, cool=(0.90, 0.95, 0.85), warm=(240, 245, 255), bevel_hi=1.16, bevel_lo=0.78):
	assert len(grid) == SIZE
	rnd = random.Random(seed)
	img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(grid):
		assert len(row) == SIZE, f"row {y}: {len(row)}"
		for x, ch in enumerate(row):
			base = pal[ch]
			n = rnd.randint(-amp, amp)
			c = (clamp(base[0] + n), clamp(base[1] + int(n * 0.9)), clamp(base[2] + int(n * 0.85)))
			s = (x + y) / 30.0
			c = hue_shade(c, 1.14 - 0.34 * s, cool=cool, warm=warm)
			if x == 0 or y == 0:
				c = hue_shade(c, bevel_hi, cool=cool, warm=warm)
			elif x == SIZE - 1 or y == SIZE - 1:
				c = hue_shade(c, bevel_lo, cool=cool, warm=warm)
			px[x, y] = (*c, 255)
	return img


# ===========================================================================
# EARTH (3 refined v3d_bevel options, NO ugly solid white polar bars)
# ===========================================================================
EARTH_PAL = {
	"D": (18, 52, 128),   # deep abyssal ocean
	"O": (26, 78, 166),   # ocean mid
	"S": (42, 118, 188),  # coastal shallows / turquoise
	"T": (56, 152, 186),  # bright reef shallow
	"F": (36, 112, 54),   # deep forest
	"L": (58, 148, 62),   # lush green land
	"G": (92, 172, 72),   # sunlit grass / highland
	"Y": (166, 156, 86),  # desert / Sahara ochre
	"C": (212, 228, 242), # soft cloud wisp
	"W": (236, 244, 252), # bright cloud core
}

EARTH_V1 = [
	"DDDOOSSLLFSOODDD",
	"DDOOSLLGGLLSOODD",
	"DOOSLFGGLFFSOOOD",
	"DOOSLLFLSOOOSSOD",
	"DDOSLLSOOOOSLLSO",
	"DDDOSSOOOSLGYYLS",
	"DDOOOOCCOOSLGGFS",
	"DOOOCCWCOOSLLFSO",
	"DOOOOOOOOSLLFSOO",
	"DDOSLLSOOOSSLSOO",
	"DOSLGGFSOOOOSODD",
	"DOSLFGLSOOOCCODD",
	"DDOSLLSOOOOCWODD",
	"DDDOSSOOOOOOODDD",
	"DDDDDOOOOSODDDDD",
	"DDDDDDDOODDDDDDD",
]

EARTH_V2 = [
	"DDOOOSLLGSOOODDD",
	"DOOSLGGLFSOCCODD",
	"DOSLGGFSOOCWWCOD",
	"DOOSLLSOOOOCCOOD",
	"DDOOSOOOSLLGYSOO",
	"DOOOCCOSLGYYGLSO",
	"DOOCWCOOSLGGFLSO",
	"DOOOCOOOSLLFFSOO",
	"DDOSLLSOOOSLFSOO",
	"DOSLGFSOOOOSSODD",
	"DOSLFLSOOCCOOODD",
	"DDOSLSOOCWWCOODD",
	"DDDOSSOOOCCOODDD",
	"DDDDDOOOOOOOODDD",
	"DDDDDDDOOODDDDDD",
	"DDDDDDDDDDDDDDDD",
]

EARTH_V3 = [
	"DDDOOTLLGTSOODDD",
	"DDOOTLGGGLTSOODD",
	"DOOTLFGGGLTSOODD",
	"DOOTLLFFTSOOTTSD",
	"DDOTLFTTOOTLGYTS",
	"DDDOTTOOTLGYYGLS",
	"DDOOOOOTLGGFFGLS",
	"DOOOOOOTLLFFLLTO",
	"DOOTLTOOTLLFFTOD",
	"DOTLGLTOOOTLFTOD",
	"DOTLFGLTOOOOTODD",
	"DDOTLFLTOOOCCODD",
	"DDDOTFTOOOOCWODD",
	"DDDDTTOOOOOOODDD",
	"DDDDDDOOOTODDDDD",
	"DDDDDDDOODDDDDDD",
]


# ===========================================================================
# PLUTO (3 refined v3d_bevel options)
# ===========================================================================
PLUTO_NH_PAL = {
	"0": (76, 44, 42),    # deep Cthulhu tholin
	"1": (108, 62, 54),   # reddish-brown macula
	"2": (144, 96, 78),   # warm dusty tholin
	"3": (172, 142, 118), # mid tan crust
	"4": (196, 174, 152), # pale dusty highland
	"5": (222, 210, 194), # cream nitrogen edge
	"6": (244, 238, 228), # Tombaugh bright heart ice
}

PLUTO_V1_NH = [
	"2333443334433222",
	"2234443345554322",
	"2123333456654332",
	"1122334566665432",
	"1012234566665433",
	"0011234566665433",
	"0001233566654322",
	"1000123456543221",
	"1100112345432211",
	"2110011234322111",
	"2211001122221122",
	"3221100112222222",
	"3322111122332221",
	"3332222233332211",
	"2333223333222110",
	"2222222222111000",
]

PLUTO_FROST_PAL = {
	"0": (62, 54, 72),    # dark slate-plum basin
	"1": (92, 82, 102),   # dusty tholin violet-slate
	"2": (126, 120, 136), # mid frost-rock
	"3": (158, 162, 176), # pale blue-grey plain
	"4": (188, 196, 208), # bright frosted crust
	"5": (214, 222, 232), # icy heart rim
	"6": (238, 244, 250), # bright nitrogen ice heart
}

PLUTO_V2_FROST = [
	"2334433344433222",
	"2234433455543322",
	"2123334566654332",
	"1122334566665432",
	"1012234566665433",
	"0011234566665433",
	"0001233566654322",
	"1000123456543221",
	"1100112345432211",
	"2110011234322111",
	"2211001122221122",
	"3221100112222222",
	"3322111122332221",
	"3332222233332211",
	"2333223333222110",
	"2222222222111000",
]

PLUTO_CRYO_PAL = {
	"0": (68, 86, 114),
	"1": (98, 120, 150),
	"2": (132, 156, 184),
	"3": (164, 188, 212),
	"4": (196, 216, 234),
	"5": (222, 236, 248),
	"6": (244, 250, 255),
}

PLUTO_V3_CRYO = [
	"3445543222344322",
	"4556543211234432",
	"4566532100123443",
	"3455421100123343",
	"2344321112234454",
	"2233222234455654",
	"1222233455666543",
	"1122345566554322",
	"2234455544332111",
	"2345544332210011",
	"2344332211100112",
	"1233221112211222",
	"1122222233322211",
	"1123334444332110",
	"0123445433221100",
	"0112333221110000",
]


# ===========================================================================
# DEEDEE (3 refined v3d_bevel options — mysterious distant Kuiper world)
# ===========================================================================
DEEDEE_V1_PAL = {
	"0": (26, 22, 36),    # deep obsidian-plum shadow
	"1": (42, 36, 56),    # dark Kuiper crust
	"2": (60, 52, 78),    # mid charcoal-plum
	"3": (82, 72, 104),   # lit slate-plum
	"4": (110, 98, 134),  # dusty frost rim
	"5": (150, 140, 178), # cold methane frost vein
	"6": (194, 188, 218), # crisp ice glint
}

DEEDEE_V1 = [
	"2332211233221110",
	"3432110123211121",
	"3321100112212342",
	"2211011221123553",
	"1112223321123432",
	"1123454321112211",
	"2234565321001110",
	"2333443210001111",
	"1222221110012221",
	"1111111221123432",
	"1001123432234542",
	"1000123542233321",
	"1101122321122211",
	"2111222211111100",
	"2221111110011000",
	"1111001000000000",
]

DEEDEE_V2_PAL = {
	"0": (24, 20, 44),    # abyssal indigo
	"1": (40, 34, 70),    # dark cosmic violet
	"2": (60, 50, 98),    # mid indigo-amethyst
	"3": (86, 74, 132),   # lit amethyst rock
	"4": (118, 108, 168), # frosty violet-blue
	"5": (156, 152, 206), # bright cryo-amethyst
	"6": (204, 208, 240), # icy glint
}

DEEDEE_V2 = [
	"2333221123322110",
	"3443211122211221",
	"3322100112223442",
	"2211001222345653",
	"2112223322344532",
	"1123443211223321",
	"1234554210012211",
	"2334432110001110",
	"2222211100112211",
	"1111222211233321",
	"1001234422345432",
	"1001235432344321",
	"1111223321222211",
	"2211122211111100",
	"2221111110001000",
	"1110001000000000",
]

DEEDEE_V3_PAL = {
	"0": (28, 32, 42),    # dark graphite
	"1": (44, 50, 62),    # charcoal-slate
	"2": (64, 72, 86),    # cold rock
	"3": (88, 98, 114),   # lit slate
	"4": (116, 132, 152), # cold frost ridge
	"5": (154, 180, 204), # icy-cyan rift
	"6": (202, 224, 240), # bright ice spark
}

DEEDEE_V3 = [
	"2332211233221110",
	"3432110123211121",
	"3321100112212342",
	"2211011221123553",
	"1112223321123432",
	"1123454321112211",
	"2234565321001110",
	"2333443210001111",
	"1222221110012221",
	"1111111221123432",
	"1001123432234542",
	"1000123542233321",
	"1101122321122211",
	"2111222211111100",
	"2221111110011000",
	"1111001000000000",
]


def save_pack(folder_name: str, current_file: str, options: dict[str, Image.Image]):
	folder = ROOT / folder_name
	folder.mkdir(parents=True, exist_ok=True)
	for name, im in options.items():
		assert im.size == (16, 16)
		for y in range(16):
			for x in range(16):
				assert im.getpixel((x, y))[3] == 255
		im.save(folder / f"{name}.png")

	tile, gap = 128, 14
	items = [("CURRENT", Image.open(GUI / current_file).convert("RGBA"))] + list(options.items())
	w = len(items) * (tile + gap) + gap
	h = gap + tile + 26 + 62 + gap
	sheet = Image.new("RGB", (w, h), (10, 12, 20))
	dr = ImageDraw.Draw(sheet)
	srnd = random.Random(hash(folder_name) & 0xFFFF)
	for _ in range(70):
		sx, sy = srnd.randint(0, w - 1), srnd.randint(0, h - 1)
		v = srnd.randint(50, 125)
		sheet.putpixel((sx, sy), (v, v, min(255, v + 18)))

	for i, (label, im) in enumerate(items):
		x = gap + i * (tile + gap)
		y = gap
		sheet.paste(im.resize((tile, tile), Image.NEAREST), (x, y))
		dr.rectangle([x - 1, y - 1, x + tile, y + tile], outline=(52, 62, 86))
		dr.text((x, y + tile + 4), label, fill=(235, 238, 246))

	# Small 30px map-scale icons directly underneath each tile
	y_sm = gap + tile + 32
	for i, (label, im) in enumerate(items):
		x = gap + i * (tile + gap) + (tile - 30) // 2
		sheet.paste(im.resize((30, 30), Image.NEAREST), (x, y_sm))
		dr.rectangle([x - 1, y_sm - 1, x + 30, y_sm + 30], outline=(70, 82, 110))

	sheet.save(folder / "_preview.png")
	return sheet


def main():
	earth_opts = {
		"earth_v1_continents": render(EARTH_V1, EARTH_PAL, seed=3101, amp=6, cool=(0.95, 0.88, 0.72), warm=(235, 248, 255)),
		"earth_v2_clouds": render(EARTH_V2, EARTH_PAL, seed=3102, amp=6, cool=(0.95, 0.88, 0.72), warm=(235, 248, 255)),
		"earth_v3_reefs": render(EARTH_V3, EARTH_PAL, seed=3103, amp=6, cool=(0.95, 0.88, 0.72), warm=(235, 248, 255)),
	}
	pluto_opts = {
		"pluto_v1_new_horizons": render(PLUTO_V1_NH, PLUTO_NH_PAL, seed=5101, amp=8, cool=(0.88, 1.02, 0.96), warm=(252, 244, 230)),
		"pluto_v2_frost_heart": render(PLUTO_V2_FROST, PLUTO_FROST_PAL, seed=5102, amp=8, cool=(0.96, 0.94, 0.84), warm=(242, 248, 255)),
		"pluto_v3_cryo_dwarf": render(PLUTO_V3_CRYO, PLUTO_CRYO_PAL, seed=5103, amp=8, cool=(1.02, 0.92, 0.76), warm=(242, 250, 255)),
	}
	deedee_opts = {
		"deedee_v1_obsidian_frost": render(DEEDEE_V1, DEEDEE_V1_PAL, seed=9101, amp=8, cool=(0.92, 0.96, 0.82), warm=(226, 218, 250), bevel_hi=1.28, bevel_lo=0.72),
		"deedee_v2_violet_kuiper": render(DEEDEE_V2, DEEDEE_V2_PAL, seed=9102, amp=8, cool=(0.95, 0.98, 0.78), warm=(226, 224, 255), bevel_hi=1.26, bevel_lo=0.72),
		"deedee_v3_slate_ice": render(DEEDEE_V3, DEEDEE_V3_PAL, seed=9103, amp=8, cool=(0.98, 0.92, 0.80), warm=(224, 240, 255), bevel_hi=1.26, bevel_lo=0.72),
	}

	s1 = save_pack("gui_earth_v2", "planet_earth.png", earth_opts)
	s2 = save_pack("gui_pluto_v2", "planet_pluto.png", pluto_opts)
	s3 = save_pack("gui_deedee_v2", "planet_deedee.png", deedee_opts)

	# Stack into one combined preview sheet for fast review
	out_dir = ROOT / "gui_special_three"
	out_dir.mkdir(parents=True, exist_ok=True)
	comb = Image.new("RGB", (max(s1.width, s2.width, s3.width), s1.height + s2.height + s3.height + 16), (8, 10, 16))
	comb.paste(s1, (0, 0))
	comb.paste(s2, (0, s1.height + 8))
	comb.paste(s3, (0, s1.height + s2.height + 16))
	comb.save(out_dir / "_preview.png")
	print("wrote Earth, Pluto, DeeDee refined packs ->", out_dir / "_preview.png")


if __name__ == "__main__":
	main()

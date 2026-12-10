"""Generate Galacticube house-style 16x16 hand-grid block textures for ALL remaining planets & moons.

Rules enforced:
- 16x16 opaque hand-authored pixel grids (ZERO random noise/fbm/blur/Ad Astra copies).
- Hue-shifted 7-shade palettes anchored to each block's canonical mod color.
- Distinct hand-authored rock/dust/ice/brick/chiseled/ore/special layouts across bodies.
- Already-approved Mars, Moon, Venus, Mercury and non-planet blocks are NEVER modified.
"""
from __future__ import annotations

from pathlib import Path
from PIL import Image, ImageDraw

SRC = Path(r"d:\Galacticube\src\main\resources\assets\galacticube\textures\block")
OUT = Path(__file__).resolve().parent

SKIP_PREFIXES = (
	"mars_", "martian_", "lunar_", "moon_", "venus_", "mercury_",
	"crude_", "oil_", "ship_", "worker_", "rocket_", "space_",
	"nickel_ore", "titanium_ore", "uranium_ore",
)

# ===========================================================================
# HAND-AUTHORED 16x16 PIXEL GRIDS (House Style: Mars / Moon canonical quality)
# ===========================================================================

STONE_GRIDS = [
	# 0: Interlocking sedimentary plates
	[
		"4554322345554322",
		"3443321234443323",
		"2332210123332212",
		"2112456543211234",
		"3223444432223445",
		"4333333222334434",
		"3221222112333222",
		"4554211234454311",
		"4443322345443223",
		"3332223443332234",
		"2211234432211233",
		"1223455432122322",
		"2345443322345543",
		"3444332212444332",
		"2332211223332212",
		"2211223343211223",
	],
	# 1: Fractured impact-breccia slabs
	[
		"3455543223445432",
		"2344432123443322",
		"2233221122322123",
		"1221234555432234",
		"3443245444323454",
		"4543233332223443",
		"3332122211233221",
		"2112344322344312",
		"2234554333455423",
		"3444433223443334",
		"2332211222322223",
		"1212345431122112",
		"2234554322344543",
		"3444332212444332",
		"2332211223332212",
		"2212344332112223",
	],
	# 2: Pitted volcanic basalt / craggy asteroid rock
	[
		"2345432123443223",
		"3444320123432234",
		"2332211222221012",
		"1212345543112221",
		"2344345432234543",
		"3443233221244432",
		"2221101122332210",
		"1123454321122322",
		"2344544332345432",
		"3443322221234321",
		"2211012210122212",
		"1223443223454323",
		"2345432123443212",
		"3443221012332112",
		"2211122223221011",
		"1122344321122222",
	],
	# 3: Dense stratified slate rock
	[
		"3445544322345432",
		"2334433212344322",
		"2223322101223221",
		"3455432112345543",
		"4554332223444432",
		"3332211234333221",
		"2211122345432112",
		"2344333444322234",
		"3455432332212345",
		"3443321221123444",
		"2221112233343322",
		"1223444345432211",
		"2345543234332112",
		"3444332122221123",
		"2332211223332222",
		"1221122334432111",
	],
	# 4: Chunky tectonic ridge rock
	[
		"4554321234554321",
		"3443222345443222",
		"2332112333322112",
		"1221234432211234",
		"2333455432123454",
		"3444443322234443",
		"2332222112333222",
		"1122345432211221",
		"2234554332122344",
		"3444433221234543",
		"2333221112344332",
		"1221122333332211",
		"2233455432221122",
		"3444443321123443",
		"2332222112234432",
		"2211233223332211",
	],
]

DUST_GRIDS = [
	# 0: Windblown regolith ripples
	[
		"3445433234454323",
		"2334322333443332",
		"3322334443223344",
		"4433455433344554",
		"3322334322334433",
		"2234432233223322",
		"3445433444332333",
		"3334322345543344",
		"2322333334322333",
		"3443444322234443",
		"4543333233445432",
		"3322233444334322",
		"2233445543223333",
		"3344434332334444",
		"3433222334443332",
		"2233334443322233",
	],
	# 1: Powdery crater regolith (smooth, zero isolated dark dots on bright dust/salt)
	[
		"4554344554334544",
		"3444433443344433",
		"4334445433334445",
		"5445565433445554",
		"4333444344543343",
		"3444333455433444",
		"4554334454444554",
		"4433443343344433",
		"3345543334433344",
		"4455433455433455",
		"4543334565444443",
		"3334444443334334",
		"4455433334443445",
		"5565433445544554",
		"4443344554434433",
		"3444554433443344",
	],
	# 2: Coarse granular ash / ejecta dust
	[
		"3454323443345432",
		"2343332334334323",
		"3323443223443234",
		"4434554334554344",
		"3323343223343233",
		"2332232332232322",
		"3443343443343433",
		"4543454454344543",
		"3332333333233332",
		"2233443223344322",
		"3444543334454333",
		"4543332245433223",
		"3322344333223444",
		"2333455423334543",
		"3443343334433322",
		"3332232333322233",
	],
	# 3: Silty sulfur / tholin layered dust
	[
		"4455433445543344",
		"3344322334432233",
		"2333223344332234",
		"3444334455443345",
		"4554433444332234",
		"3343322233222333",
		"2233223344333444",
		"3344334555444543",
		"4454433443333432",
		"3343322233222322",
		"2333223334433333",
		"3444334445544444",
		"4554323344433332",
		"3443222333222233",
		"2333333443323344",
		"3444444544334454",
	],
]

ICE_GRIDS = [
	# 0: Faceted glacial ice with crisp diagonal light glints
	[
		"4565443455654434",
		"3454334445543344",
		"4443345544334455",
		"5544566543345655",
		"4433455433445544",
		"3345543345543343",
		"4566544556544344",
		"4455433455433455",
		"3443344443344544",
		"4554565433455654",
		"5654454344556543",
		"4443344555445433",
		"3344566543344444",
		"4455554433445555",
		"4544333445554443",
		"3344455544333444",
	],
	# 1: Fractured packed cryo-ice (crystalline facets + hairline cracks, no polka dots)
	[
		"4565443345565434",
		"3455432334554334",
		"3443322234443233",
		"4554333445543344",
		"5665444556654445",
		"4554333445543334",
		"3443222344432233",
		"3332233433322334",
		"3443344544333445",
		"4554455655444555",
		"4565445665444455",
		"3454334554333344",
		"3343223443222344",
		"3443323332223334",
		"4554334443334445",
		"4555444554334454",
	],
	# 2: Soft frost / snow drift
	[
		"4556544345554434",
		"3445433444554443",
		"4433445554334455",
		"5544566544455655",
		"4433445433445544",
		"3345543344334433",
		"4556544555443444",
		"4445433456654455",
		"3433444445433444",
		"4554555433345554",
		"5654444344556543",
		"4433344555445433",
		"3344556654334444",
		"4455545443445555",
		"4544333445554443",
		"3344445554433344",
	],
]

# --- Masonry Bricks (4-course standard, 2-course dungeon, cracked, chiseled) ---

BRICKS_STANDARD = [
	"6665654156665641",
	"5444432145444321",
	"4343322034334220",
	"1001000010001000",
	"6541566655416665",
	"4321445443215443",
	"3220333432204332",
	"0010001000010001",
	"5666554166565541",
	"4434432154443321",
	"3343322043343220",
	"0100010000100010",
	"5541666565415665",
	"4321544443214443",
	"3220433332203342",
	"0001000010010000",
]

DUNGEON_BRICKS = [
	"6656655415665654",
	"5445443215445432",
	"4454343214544332",
	"4543432214434322",
	"4344332113443221",
	"3323322113332311",
	"2222121012221210",
	"1010010001001000",
	"6541665666541656",
	"4321544544321544",
	"4321445434321454",
	"3221434443221434",
	"3211343332211343",
	"2111323222111323",
	"1101222121101221",
	"0000101000100010",
]

DUNGEON_CRACKED = [
	"6656655415665654",
	"5440443215445432",
	"4455043214544332",
	"4540532214430322",
	"4305032113405221",
	"3323052113305311",
	"2222101012051210",
	"1010010001001000",
	"6541665666541656",
	"4321544544321504",
	"4321440534321405",
	"3221405443221054",
	"3211305302211343",
	"2111320520111323",
	"1101220121001221",
	"0000101000100010",
]

# Chiseled temple blocks with glowing rune cores (a,b,c,d = glow ramp)
CHISELED_GRIDS = [
	# 0: Orb / sanctum medallion
	[
		"6666666666666665",
		"5444544445444432",
		"5411111111111142",
		"5413444444443542",
		"541411aaaa114542",
		"54141abccba14542",
		"5414abcdccba4542",
		"5414abddcbba4542",
		"5414abccbbca4542",
		"5414abbbccba4542",
		"54141abccba14542",
		"541411aaaa114542",
		"5413444444444542",
		"5415555555555542",
		"5322322223222221",
		"2111111111111110",
	],
	# 1: Diamond / crystal rune
	[
		"6666666666666665",
		"5444544445444432",
		"5411111111111152",
		"5413444444443552",
		"5414551aa1554552",
		"541451abba154552",
		"54141abccba14552",
		"5411abcddcba1552",
		"5411abcddcba1552",
		"54141abccba14552",
		"541451abba154552",
		"5414551aa1554552",
		"5413444444444552",
		"5415555555555552",
		"5322322223222221",
		"2111111111111110",
	],
	# 2: Concentric square tech / lab / fortress sigil
	[
		"6666666666666665",
		"5444544445444432",
		"5411111111111152",
		"5413444444443552",
		"5414111111114552",
		"54141aaaaaa14552",
		"54141abccba14552",
		"54141acddca14552",
		"54141acddca14552",
		"54141abccba14552",
		"54141aaaaaa14552",
		"5414111111114552",
		"5413444444444552",
		"5415555555555552",
		"5322322223222221",
		"2111111111111110",
	],
]

# --- Special surface grids ---

# Organic wrapping tectonic cracks / lineae / fissures / magma veins
FISSURE_GRID = [
	"4554322345ab4322",
	"3443321234bc3323",
	"233221012ab32212",
	"21124554ab221234",
	"3223444ab3223445",
	"433333bc22234434",
	"32212ab112333222",
	"4554ab1234454311",
	"444ab22345443223",
	"33bcba2344333234",
	"2ab11ba443211233",
	"ab2345ba32122322",
	"bc45443ba2345543",
	"34443322ba444332",
	"233221122ba32212",
	"2211223343ba1223",
]

# Grooved / ridged terrain (Ganymede groove / ridge, DeeDee ridge)
GROOVE_GRID = [
	"5545554455545544",
	"4444344443444344",
	"3323332333233223",
	"1211221212112212",
	"4555445544455544",
	"4434444344344344",
	"3223322332232223",
	"1121122112112121",
	"5455544555445545",
	"4443443444344434",
	"3333323333233323",
	"2121222122212212",
	"4544554454455444",
	"3433433343343333",
	"2222212222122212",
	"1211221212112112",
]

# Faceted sparkling crystal block (Enceladus ice crystal block, Proxima b anomaly)
CRYSTAL_BLOCK_GRID = [
	"4565434565445654",
	"5654323454334543",
	"4543223443234432",
	"3432234554345432",
	"3322345665456543",
	"4433456665445433",
	"5544566554334322",
	"4433455443223322",
	"3322344332234433",
	"3433455433345544",
	"4544566544456654",
	"5654455433345543",
	"4543344322234432",
	"3432233222333322",
	"3322334333444333",
	"4433455444555443",
]

# Liquid lake surface (Titan golden methane lake)
LAKE_GRID = [
	"3445433445433443",
	"4556544556544554",
	"4445433445433444",
	"3334322334322333",
	"2233223344322332",
	"3344334555433443",
	"4455445665444554",
	"3444334554334443",
	"2333223333223332",
	"3344333443334433",
	"4455444554445544",
	"4565433455434565",
	"3454322344323454",
	"2333222333222333",
	"3344333443333443",
	"3445433445433443",
]

# --- Distinct Jappa 1.17-style ORE overlays ---

ORE_IRON_GRIDS = [
	[
		"................",
		"..dc............",
		".cbbc.......dc..",
		"..baac....cbbba.",
		"...kkaa....kka..",
		"................",
		"................",
		".......dcc......",
		"..dc..cbbba.....",
		".cbba..kaak.....",
		"..ka............",
		".............dc.",
		"....dcc.....cbba",
		"...cbbba.....ka.",
		"....kaak........",
		"................",
	],
	[
		"................",
		"....dcc.........",
		"...cbbba........",
		"....baac....dc..",
		".....kka...cbba.",
		"............ka..",
		"................",
		"..dcc...........",
		".cbbba....dcc...",
		"..kak....cbbba..",
		"..........baac..",
		"...........kka..",
		".....dc.........",
		"....cbba....dc..",
		".....ka....cbba.",
		"............ka..",
	],
]

ORE_NICKEL_GRIDS = [
	[
		"................",
		"........dc......",
		".......cbbc.....",
		".......cbba.....",
		"........ka......",
		"..dc............",
		".cbba...........",
		"..ka........dc..",
		"...........cbbc.",
		"...........bbaa.",
		".....dc.....kk..",
		"....cbbc........",
		"....bbaa.....dc.",
		".....kk.....cbba",
		"..dc.........ka.",
		"..ba............",
	],
	[
		"................",
		".....dc.........",
		"....cbbc........",
		"....bbaa....dc..",
		".....kk....cbbc.",
		"...........bbaa.",
		"............kk..",
		"..dc............",
		".cbbc...........",
		".bbaa....dc.....",
		"..kk....cbbc....",
		"........bbaa....",
		".........kk..dc.",
		"...dc.......cbba",
		"..cbba.......ka.",
		"...ka...........",
	],
]

ORE_TITANIUM_GRIDS = [
	[
		"................",
		"...d............",
		"..dcb...........",
		".dcba.......d...",
		"..ba.......dcb..",
		"...k.......cba..",
		"............k...",
		".......d........",
		"......dcb.......",
		"..d...cba.......",
		".dcb...ka.......",
		"..ba............",
		"............d...",
		".....d.....dcb..",
		"....dcb....cba..",
		"....ba......k...",
	],
	[
		"................",
		"........dc......",
		".......dcba.....",
		"..d.....ba......",
		".dcba....k......",
		"..ba............",
		"..k.........d...",
		"...........dcb..",
		"....dc.....cba..",
		"...dcba.....k...",
		"....ba..........",
		".....k..........",
		".d..........dc..",
		"dcb........dcba.",
		"cba....d....ka..",
		".k....cba.......",
	],
]

ORE_URANIUM_GRIDS = [
	[
		"................",
		"......dc........",
		".....cba........",
		"....dcb.........",
		"....cba.....d...",
		".....k.....dcb..",
		"...........cba..",
		"..d.........k...",
		".dcb............",
		"..cba.....dc....",
		"...k.....cba....",
		"........dcb.....",
		"........ca......",
		"...dc...........",
		"..cbba.....d....",
		"...ka.....ca....",
	],
	[
		"................",
		".....dc.........",
		"....ccba........",
		".....kba....d...",
		"..d........dcb..",
		".dcb.......cba..",
		".cba........k...",
		"..k.............",
		"........dc......",
		"..dc...cba......",
		".cbba..dcb......",
		"..ka....ca...d..",
		"............dcb.",
		".....dc.....ca..",
		"....cbba........",
		"................",
	],
]

ORE_CRYSTAL_SPARSE = [
	"................",
	"................",
	".........d......",
	"........dcb.....",
	"........cba.....",
	".........k......",
	"................",
	"..d.............",
	".dcb............",
	"..ba............",
	"................",
	"................",
	".......dc.......",
	"......dcba......",
	".......ka.......",
	"................",
]

ORE_CRYSTAL_RICH = [
	"..d.......dc....",
	".dcb.....dcba...",
	".cba......ba....",
	"..k........k....",
	"......d.........",
	".d...dcb....d...",
	"dcb..cba...dcb..",
	"cba...k....cba..",
	".k..........k...",
	"...dc......d....",
	"..dcba....dcb...",
	"...ba.....cba...",
	"....k......k....",
	".d.....dc.......",
	"dcb...dcba......",
	".ba....ka.......",
]

ORE_VEIN_SPECIAL = [
	"................",
	"....dc..........",
	"...cbba.........",
	"....bcaa....dc..",
	".....kka...cbba.",
	"............kba.",
	"................",
	".........dc.....",
	"..dc....cbba....",
	".cbba...bcaa....",
	"..kba....kka....",
	"................",
	".....dc......dc.",
	"....cbba....cbba",
	".....ka......ka.",
	"................",
]


# ===========================================================================
# PALETTE SYNTHESIS (Hue-shifted 7-step ramp anchored to canonical mod RGB)
# ===========================================================================

def clamp(v, lo=0, hi=255):
	return max(lo, min(hi, int(v)))


def sample_canonical_rgb(name: str) -> tuple[tuple[int, int, int], tuple[int, int, int], tuple[int, int, int]]:
	"""Read existing block texture to preserve its exact canonical mod color identity."""
	im = Image.open(SRC / f"{name}.png").convert("RGBA")
	px = [c[:3] for c in im.get_flattened_data() if c[3] > 128]
	lums = sorted(px, key=lambda c: 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2])
	return lums[len(lums) // 10], lums[len(lums) // 2], lums[(len(lums) * 9) // 10]


def make_hue_ramp(mid: tuple[int, int, int], spread: float = 1.0, cool_shadow: bool = True) -> dict[str, tuple[int, int, int]]:
	"""Build a 7-step ('0'..'6') hue-shifted palette around `mid`."""
	r, g, b = mid
	lum = 0.299 * r + 0.587 * g + 0.114 * b
	# Prevent near-white frost/salt/ice from clipping flat white — anchor mid slightly lower so drifts stay crisp
	if lum > 205:
		scale = 202.0 / lum
		r, g, b = clamp(r * scale), clamp(g * scale), clamp(b * scale)
		spread = max(spread, 0.72)
	is_warm = (r > b + 14)
	# Step multipliers from dark crevice '0' to sunlit ridge '6'
	steps = [
		(-0.46, 0),
		(-0.30, 1),
		(-0.15, 2),
		(0.00,  3),
		(0.13,  4),
		(0.25,  5),
		(0.36,  6),
	]
	pal = {}
	for delta, idx in steps:
		d = delta * spread
		if d < 0:
			f = max(0.22, 1.0 + d)
			if is_warm:
				# Warm shadows lean slightly cooler crimson/plum
				nr = clamp(r * (f + 0.03))
				ng = clamp(g * (f - 0.04))
				nb = clamp(b * (f + 0.05) + 4)
			else:
				# Cool/neutral shadows lean slate-blue
				nr = clamp(r * (f - 0.04))
				ng = clamp(g * (f - 0.01))
				nb = clamp(b * (f + 0.06) + 5)
		else:
			if is_warm:
				# Warm highlights lean sunlit ochre/peach
				nr = clamp(r + (250 - r) * d * 0.90)
				ng = clamp(g + (232 - g) * d * 0.85)
				nb = clamp(b + (196 - b) * d * 0.65)
			else:
				# Cool highlights lean crisp icy silver-white
				nr = clamp(r + (244 - r) * d * 0.82)
				ng = clamp(g + (248 - g) * d * 0.88)
				nb = clamp(b + (255 - b) * d * 0.92)
		pal[str(idx)] = (nr, ng, nb)
	return pal


def make_ore_ramp(base_mid: tuple[int, int, int], hi_color: tuple[int, int, int]) -> dict[str, tuple[int, int, int]]:
	"""Build 5-step ore ramp (k=rock pocket shadow, a=dark, b=mid, c=bright, d=specular)."""
	br, bg, bb = base_mid
	hr, hg, hb = hi_color
	return {
		"k": (clamp(br * 0.50), clamp(bg * 0.48), clamp(bb * 0.56 + 4)),
		"a": (clamp(hr * 0.54), clamp(hg * 0.52), clamp(hb * 0.54)),
		"b": (clamp(hr * 0.78), clamp(hg * 0.78), clamp(hb * 0.78)),
		"c": (clamp(hr), clamp(hg), clamp(hb)),
		"d": (clamp(hr + (255 - hr) * 0.52), clamp(hg + (255 - hg) * 0.52), clamp(hb + (255 - hb) * 0.48)),
	}


def make_glow_ramp(accent: tuple[int, int, int]) -> dict[str, tuple[int, int, int]]:
	"""Build 4-step glowing emblem/vein ramp (a, b, c, d)."""
	r, g, b = accent
	return {
		"a": (clamp(r * 0.55), clamp(g * 0.52), clamp(b * 0.58)),
		"b": (clamp(r * 0.80), clamp(g * 0.78), clamp(b * 0.82)),
		"c": (clamp(r), clamp(g), clamp(b)),
		"d": (clamp(r + (255 - r) * 0.58), clamp(g + (255 - g) * 0.58), clamp(b + (255 - b) * 0.50)),
	}


# Canonical ore colors (consistent across all worlds, matching Mars/Moon/Venus/Mercury)
STD_ORE_HI = {
	"iron": (218, 182, 150),
	"nickel": (182, 204, 168),
	"titanium": (176, 208, 238),
	"uranium": (134, 222, 78),
}

# Curated glow accents for chiseled temple/crypt/fort/lab/abyss/heart blocks
CHISELED_ACCENTS = {
	"ariel_bastion_chiseled": (212, 228, 255),
	"callisto_tomb_chiseled": (228, 192, 112),
	"deedee_abyss_chiseled": (186, 52, 78),
	"enceladus_lab_chiseled": (132, 224, 252),
	"europa_temple_chiseled": (98, 208, 255),
	"ganymede_fort_chiseled": (204, 112, 255),
	"io_forge_chiseled": (252, 208, 54),
	"miranda_abyss_chiseled": (162, 212, 248),
	"pluto_heart_chiseled": (158, 204, 242),
	"titan_citadel_chiseled": (94, 224, 98),
	"triton_crypt_chiseled": (122, 236, 242),
}

# Curated vein/ore/fissure accents for special blocks
SPECIAL_VEIN_ACCENTS = {
	"alpha_centauri_a_b_verdant_vein": (78, 224, 122),
	"alpha_centauri_a_c_solar_vein": (248, 214, 78),
	"alpha_centauri_a_d_frost_vein": (118, 200, 248),
	"alpha_centauri_b_b_oxide_vein": (232, 124, 58),
	"alpha_centauri_b_c_scorched_vein": (252, 138, 48),
	"cassini_regolith_ore": (196, 166, 84),
	"ceres_salt_ore": (238, 234, 224),
	"chevron_crystal_ore": (94, 226, 255),
	"plume_salt_ore": (232, 242, 252),
	"solar_crystal_ore": (244, 198, 66),
	"turquoise_ore": (68, 196, 184),
	"enceladus_ice_crystal_ore": (126, 232, 255),
	"enceladus_ice_crystal_ore_1": (126, 232, 255),
	"enceladus_ice_crystal_ore_2": (146, 242, 255),
	"enceladus_ice_crystal_ore_3": (126, 232, 255),
	"miranda_dense_titanium_ore": (176, 208, 238),
}


def paint(grid, pal, base=None):
	img = base.copy() if base else Image.new("RGBA", (16, 16), (0, 0, 0, 255))
	px = img.load()
	for y, row in enumerate(grid):
		assert len(row) == 16, f"row {y}: {len(row)}"
		for x, ch in enumerate(row):
			if ch in pal:
				px[x, y] = (*pal[ch], 255)
	return img


def body_key(name: str) -> str:
	parts = name.split("_")
	if name.startswith("alpha_centauri_"):
		return "_".join(parts[:4])
	if name.startswith(("kepler_", "k2_", "gj_", "toi_", "proxima_", "barnard_", "k2v_")):
		return "_".join(parts[:2])
	if name.startswith("saturn_ring_"):
		return "saturn_ring"
	return parts[0]


def stable_idx(key: str, n: int) -> int:
	h = sum((i + 1) * ord(ch) for i, ch in enumerate(key))
	return h % n


def build_all():
	OUT.mkdir(parents=True, exist_ok=True)
	targets = [p.stem for p in sorted(SRC.glob("*.png")) if not p.stem.startswith(SKIP_PREFIXES)]

	# Pass 1: Build base stone/surface images first so ores inherit exact body stone!
	rendered: dict[str, Image.Image] = {}
	stone_mid_by_body: dict[str, tuple[int, int, int]] = {}

	def render_stone_like(name: str, spread: float = 1.0, grid_idx: int | None = None):
		_, mid, _ = sample_canonical_rgb(name)
		bkey = body_key(name)
		idx = stable_idx(name, len(STONE_GRIDS)) if grid_idx is None else grid_idx
		im = paint(STONE_GRIDS[idx], make_hue_ramp(mid, spread=spread))
		rendered[name] = im
		if name.endswith("_stone"):
			stone_mid_by_body[bkey] = mid
		return im, mid

	# Render all *_stone first
	for n in targets:
		if n.endswith("_stone"):
			bkey = body_key(n)
			render_stone_like(n, spread=1.0, grid_idx=stable_idx(bkey, len(STONE_GRIDS)))

	# Pass 2: Render all other blocks
	for n in targets:
		if n in rendered:
			continue
		bkey = body_key(n)
		lo, mid, hi = sample_canonical_rgb(n)

		# 1. Standard 4 ores (iron, nickel, titanium, uranium)
		std_ore = None
		for ore_t in ("iron", "nickel", "titanium", "uranium"):
			if n.endswith(f"_{ore_t}_ore"):
				std_ore = ore_t
				break
		if std_ore:
			stone_name = f"{bkey}_stone"
			base_im = rendered.get(stone_name)
			base_mid = stone_mid_by_body.get(bkey, mid)
			if base_im is None:
				base_im = paint(STONE_GRIDS[stable_idx(bkey, len(STONE_GRIDS))], make_hue_ramp(mid))
			ore_grids = {
				"iron": ORE_IRON_GRIDS,
				"nickel": ORE_NICKEL_GRIDS,
				"titanium": ORE_TITANIUM_GRIDS,
				"uranium": ORE_URANIUM_GRIDS,
			}[std_ore]
			g = ore_grids[stable_idx(bkey + std_ore, len(ore_grids))]
			rendered[n] = paint(g, make_ore_ramp(base_mid, STD_ORE_HI[std_ore]), base=base_im)
			continue

		# 2. Special crystal / vein / salt ores
		if n in SPECIAL_VEIN_ACCENTS:
			stone_name = f"{bkey}_stone"
			base_im = rendered.get(stone_name)
			base_mid = stone_mid_by_body.get(bkey, mid)
			if base_im is None:
				base_im = paint(STONE_GRIDS[stable_idx(n, len(STONE_GRIDS))], make_hue_ramp(mid))
				base_mid = mid
			accent = SPECIAL_VEIN_ACCENTS[n]
			if n.endswith("_1"):
				g = ORE_CRYSTAL_SPARSE
			elif n.endswith(("_3", "dense_titanium_ore")):
				g = ORE_CRYSTAL_RICH
			elif "crystal" in n:
				g = ORE_TITANIUM_GRIDS[stable_idx(n, len(ORE_TITANIUM_GRIDS))]
			elif "vein" in n:
				g = ORE_VEIN_SPECIAL
			else:
				g = ORE_NICKEL_GRIDS[stable_idx(n, len(ORE_NICKEL_GRIDS))]
			rendered[n] = paint(g, make_ore_ramp(base_mid, accent), base=base_im)
			continue

		# 3. Chiseled dungeon blocks (glowing rune centerpiece)
		if n.endswith("_chiseled"):
			# Use the matching dungeon bricks mid color for frame if available
			frame_src = n.replace("_chiseled", "_bricks")
			if (SRC / f"{frame_src}.png").exists():
				_, fmid, _ = sample_canonical_rgb(frame_src)
			else:
				fmid = mid
			pal = {**make_hue_ramp(fmid, spread=1.05), **make_glow_ramp(CHISELED_ACCENTS.get(n, hi))}
			g = CHISELED_GRIDS[stable_idx(n, len(CHISELED_GRIDS))]
			rendered[n] = paint(g, pal)
			continue

		# 4. Cracked dungeon bricks
		if n.endswith("_cracked"):
			pal = make_hue_ramp(mid, spread=1.05)
			rendered[n] = paint(DUNGEON_CRACKED, pal)
			continue

		# 5. Bricks (standard vs dungeon large blocks)
		if n.endswith("_bricks"):
			is_dungeon = any(tag in n for tag in ("_bastion_", "_tomb_", "_abyss_", "_lab_", "_temple_", "_fort_", "_forge_", "_heart_", "_citadel_", "_crypt_"))
			pal = make_hue_ramp(mid, spread=1.05)
			rendered[n] = paint(DUNGEON_BRICKS if is_dungeon else BRICKS_STANDARD, pal)
			continue

		# 6. Dust / Regolith / Ejecta / Salt / Tholins / Sulfur
		if n.endswith(("_dust", "_regolith", "_ejecta", "_salt", "_tholins")) or n.startswith("io_sulfur_"):
			g = DUST_GRIDS[stable_idx(n, len(DUST_GRIDS))]
			rendered[n] = paint(g, make_hue_ramp(mid, spread=0.82))
			continue

		# 7. Ice / Frost / Packed ice / Bright ice / Dark ice / Plume / Geyser
		if any(k in n for k in ("_ice", "_frost", "methane_ice", "nitrogen_ice", "organic_ice", "enceladus_plume", "triton_geyser")):
			if "crystal_block" in n:
				rendered[n] = paint(CRYSTAL_BLOCK_GRID, make_hue_ramp(mid, spread=0.95))
			elif "frost" in n or "plume" in n or "geyser" in n:
				rendered[n] = paint(ICE_GRIDS[2], make_hue_ramp(mid, spread=0.72))
			elif "packed" in n or "dark_ice" in n or "chasma" in n or "uriel" in n or "wunda" in n:
				rendered[n] = paint(ICE_GRIDS[1], make_hue_ramp(mid, spread=0.90))
			else:
				rendered[n] = paint(ICE_GRIDS[0], make_hue_ramp(mid, spread=0.85))
			continue

		# 8. Special glowing/fissured/volcanic/tectonic/lake/crystal blocks
		if n == "proxima_b_anomaly":
			pal = {**make_hue_ramp((126, 30, 66), spread=1.05)}
			# Luminous rose-magenta highlight on '5','6'
			pal["5"] = (224, 88, 138)
			pal["6"] = (255, 166, 200)
			rendered[n] = paint(CRYSTAL_BLOCK_GRID, pal)
			continue

		if n == "proxima_d_slag":
			pal = {**make_hue_ramp((58, 30, 26), spread=1.0), **make_glow_ramp((248, 152, 46))}
			rendered[n] = paint(FISSURE_GRID, pal)
			continue

		if n == "io_lava_rock":
			pal = {**make_hue_ramp((72, 34, 28), spread=1.0), **make_glow_ramp((246, 128, 42))}
			rendered[n] = paint(FISSURE_GRID, pal)
			continue

		if n == "europa_lineae":
			# Pale icy blue crust split by rusty-ochre tectonic lineae fracture
			pal = {**make_hue_ramp((164, 184, 206), spread=0.85), **make_glow_ramp((156, 86, 62))}
			rendered[n] = paint(FISSURE_GRID, pal)
			continue

		if n == "enceladus_fissure":
			pal = {**make_hue_ramp((64, 88, 112), spread=0.95), **make_glow_ramp((132, 212, 244))}
			rendered[n] = paint(FISSURE_GRID, pal)
			continue

		if n == "methane_lake":
			rendered[n] = paint(LAKE_GRID, make_hue_ramp(mid, spread=0.75))
			continue

		if any(k in n for k in ("_groove", "_ridge", "_chaos")):
			rendered[n] = paint(GROOVE_GRID, make_hue_ramp(mid, spread=0.95))
			continue

		# 9. Remaining rock/crust/basalt/deposit/rim variants -> distinct stone layout
		render_stone_like(n, spread=1.0, grid_idx=stable_idx(n, len(STONE_GRIDS)))

	# Verify & save all rendered PNGs
	assert len(rendered) == len(targets), f"mismatch: {len(rendered)} vs {len(targets)}"
	for name, im in rendered.items():
		assert im.size == (16, 16)
		for y in range(16):
			for x in range(16):
				assert im.getpixel((x, y))[3] == 255
		im.save(OUT / f"{name}.png")

	# Build 3 visual inspection sheets (2x2 tiled at 3x = 96px each)
	def save_sheet(filename: str, keys: list[str], title: str):
		tile, gap, cols = 96, 8, 8
		rows = (len(keys) + cols - 1) // cols
		w = cols * (tile + gap) + gap
		h = 26 + rows * (tile + gap + 14) + gap
		sheet = Image.new("RGB", (w, h), (18, 18, 22))
		dr = ImageDraw.Draw(sheet)
		dr.text((gap, 6), title, fill=(225, 230, 240))
		for i, k in enumerate(keys):
			im = rendered[k]
			t = Image.new("RGBA", (32, 32))
			for ty in (0, 16):
				for tx in (0, 16):
					t.paste(im, (tx, ty))
			x = gap + (i % cols) * (tile + gap)
			y = 26 + gap + (i // cols) * (tile + gap + 14)
			sheet.paste(t.resize((tile, tile), Image.NEAREST), (x, y))
			short = k if len(k) <= 16 else k[:15] + "."
			dr.text((x, y + tile + 1), short, fill=(225, 225, 230))
		sheet.save(OUT / filename)

	# Pick representative slices + all special blocks for visual QA
	sample_moons = [k for k in sorted(rendered) if k.startswith(("io_", "europa_", "ganymede_", "callisto_", "titan_", "enceladus_")) and not k.endswith(("_nickel_ore", "_titanium_ore", "_uranium_ore"))]
	sample_outer = [k for k in sorted(rendered) if k.startswith(("pluto_", "deedee_", "triton_", "ceres_", "phobos_", "deimos_", "ariel_", "miranda_", "umbriel_", "titania_", "oberon_", "iapetus_", "rhea_", "nereid_", "methane_", "nitrogen_", "organic_")) and not k.endswith(("_nickel_ore", "_titanium_ore", "_uranium_ore"))]
	sample_exo = [k for k in sorted(rendered) if k.startswith(("alpha_centauri_", "proxima_", "kepler_", "k2_", "gj_", "toi_", "barnard_")) and not k.endswith(("_nickel_ore", "_titanium_ore", "_uranium_ore"))]

	save_sheet("_preview_inner_giant_moons.png", sample_moons[:48], f"Gas Giant Moons sample ({len(sample_moons)} shown max 48)")
	save_sheet("_preview_outer_worlds.png", sample_outer[:48], f"Outer Moons & Dwarfs sample ({len(sample_outer)} shown max 48)")
	save_sheet("_preview_exoplanets.png", sample_exo[:48], f"Exoplanet Blocks sample ({len(sample_exo)} shown max 48)")
	print(f"wrote {len(rendered)} planetary block textures to {OUT}")


if __name__ == "__main__":
	build_all()

"""
Galacticube Planetary Rover — Ad-Astra-grade original model + 256x256 pixel-art UV atlas.
Also generates:
  - texture_drafts/rover/planetary_rover.png (256x256 game atlas)
  - texture_drafts/rover/_3d_preview.png     (3-angle software 3D render with exact MC box-UV)
  - prints exact Java ModelPartData code for PlanetaryRoverModel.java (or writes it directly)

Coordinate system: standard Minecraft EntityModel (Y-down, ground = y 24, nose = -Z, rear = +Z).
"""
import math
from dataclasses import dataclass, field
from typing import Callable, List, Optional, Tuple
from PIL import Image, ImageDraw

ATLAS = 256

# ── Hue-shifted Galacticube palette (matches tier_1_rocket & landing_module) ──
# Cool slate shadows, warm silver-cream highlights — never flat monochrome grey.
TITAN_HI   = (232, 234, 236, 255)
TITAN_MID  = (196, 202, 210, 255)
TITAN_LOW  = (146, 154, 168, 255)
TITAN_SH   = (98, 106, 122, 255)
TITAN_LINE = (72, 80, 96, 255)

STEEL_HI   = (112, 120, 134, 255)
STEEL_MID  = (76, 82, 96, 255)
STEEL_LOW  = (52, 56, 68, 255)
STEEL_SH   = (34, 38, 48, 255)
STEEL_DARK = (24, 26, 34, 255)

ORG_HI     = (246, 152, 62, 255)
ORG_MID    = (218, 108, 36, 255)
ORG_LOW    = (164, 68, 24, 255)
ORG_SH     = (108, 40, 18, 255)

GOLD_HI    = (248, 214, 106, 255)
GOLD_MID   = (216, 168, 56, 255)
GOLD_LOW   = (162, 112, 32, 255)
GOLD_SH    = (108, 68, 22, 255)

TIRE_HI    = (68, 70, 78, 255)
TIRE_MID   = (44, 46, 54, 255)
TIRE_LOW   = (28, 30, 36, 255)
TIRE_SH    = (18, 20, 26, 255)

SEAT_HI    = (192, 128, 76, 255)
SEAT_MID   = (156, 94, 52, 255)
SEAT_LOW   = (116, 64, 36, 255)
SEAT_SH    = (74, 40, 26, 255)

CYAN_HI    = (168, 240, 248, 255)
CYAN_MID   = (76, 194, 214, 255)
CYAN_LOW   = (38, 118, 146, 255)
CYAN_SH    = (24, 68, 92, 255)

LAMP_CORE  = (252, 252, 236, 255)
LAMP_GLOW  = (210, 238, 250, 255)
LAMP_RIM   = (120, 164, 190, 255)

RED_HI     = (250, 96, 82, 255)
RED_MID    = (208, 44, 42, 255)
RED_LOW    = (128, 24, 28, 255)

HAZ_YEL    = (232, 186, 46, 255)
HAZ_YEL_SH = (182, 134, 28, 255)
HAZ_BLK    = (34, 36, 44, 255)


# ── Atlas shelf packer (guarantees zero overlap, zero out-of-bounds) ──
class AtlasPacker:
    def __init__(self, size=ATLAS):
        self.size = size
        self.x = 0
        self.y = 0
        self.row_h = 0
        self.img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
        self.px = self.img.load()
        self.used = []

    def alloc(self, w: int, h: int, d: int) -> Tuple[int, int]:
        bw = max(1, 2 * d + 2 * w)
        bh = max(1, d + h)
        if self.x + bw > self.size:
            self.x = 0
            self.y += self.row_h + 1
            self.row_h = 0
        if self.y + bh > self.size:
            raise RuntimeError(f"Atlas overflow at {bw}x{bh} (y={self.y})")
        u, v = self.x, self.y
        self.x += bw + 1
        self.row_h = max(self.row_h, bh)
        self.used.append((u, v, bw, bh))
        return u, v

    def box_faces(self, u: int, v: int, w: int, h: int, d: int):
        """Standard Minecraft Cuboid UV rects: (x0, y0, rw, rh)."""
        return {
            "top":    (u + d,         v,     w, d),
            "bottom": (u + d + w,     v,     w, d),
            "right":  (u,             v + d, d, h),
            "front":  (u + d,         v + d, w, h),
            "left":   (u + d + w,     v + d, d, h),
            "back":   (u + 2 * d + w, v + d, w, h),
        }

    def put(self, x: int, y: int, c):
        if 0 <= x < self.size and 0 <= y < self.size:
            self.px[x, y] = c

    def rect(self, x0, y0, rw, rh, c):
        for yy in range(y0, y0 + rh):
            for xx in range(x0, x0 + rw):
                self.put(xx, yy, c)

    def paint_panel(self, rect, hi, mid, low, sh, line, rivets=True, seam_step=8, stripe=None, house=False):
        x0, y0, rw, rh = rect
        if rw <= 0 or rh <= 0:
            return
        if house:
            # Galacticube house style: 1px TL warm bevel, BR cool shadow,
            # soft horizontal grain + staggered plate seams (no rivet spam / no noise).
            for j in range(rh):
                for i in range(rw):
                    if j == 0 or i == 0:
                        c = hi
                    elif j == rh - 1 or i == rw - 1:
                        c = sh
                    else:
                        # Soft horizontal grain band
                        band = (j // 2) % 3
                        c = mid if band == 0 else (low if band == 1 else mid)
                        # Staggered plate seams (interlocking strata)
                        plate_y = j // 4
                        seam_x = 4 if (plate_y % 2 == 0) else 6
                        if i % seam_x == 0 or j % 4 == 0:
                            c = line
                        # Tiny warm fleck (hand-authored, not salt)
                        if (i * 3 + j * 5) % 17 == 0:
                            c = hi
                        elif (i * 5 + j * 3) % 19 == 0:
                            c = sh
                    self.put(x0 + i, y0 + j, c)
            if stripe and rh >= 4:
                sy = y0 + rh // 2
                for i in range(1, rw - 1):
                    self.put(x0 + i, sy, stripe[0])
                    if sy + 1 < y0 + rh - 1:
                        self.put(x0 + i, sy + 1, stripe[1])
            return
        for j in range(rh):
            for i in range(rw):
                # Subtle top-to-bottom shading gradient + crisp 1px bevel
                if j == 0 or i == 0:
                    c = hi
                elif j == rh - 1 or i == rw - 1:
                    c = sh
                elif rw >= 6 and rh >= 6 and (i == 1 or j == 1):
                    c = mid
                elif j > (rh * 2) // 3:
                    c = low
                else:
                    c = mid
                # Panel seam lines
                if seam_step and rw >= seam_step + 2 and i > 1 and i < rw - 2 and i % seam_step == 0:
                    c = line
                if seam_step and rh >= seam_step + 2 and j > 1 and j < rh - 2 and j % seam_step == 0:
                    c = line
                self.put(x0 + i, y0 + j, c)
        # Corner rivets
        if rivets and rw >= 5 and rh >= 5:
            for rx in (1, rw - 2):
                for ry in (1, rh - 2):
                    self.put(x0 + rx, y0 + ry, line)
                    if rx + 1 < rw - 1 and ry + 1 < rh - 1:
                        self.put(x0 + rx + 1, y0 + ry, hi)
        # Optional horizontal accent stripe
        if stripe and rh >= 4:
            sy = y0 + rh // 2
            for i in range(1, rw - 1):
                self.put(x0 + i, sy, stripe[0])
                if sy + 1 < y0 + rh - 1:
                    self.put(x0 + i, sy + 1, stripe[1])

    def paint_hazard(self, rect):
        x0, y0, rw, rh = rect
        for j in range(rh):
            for i in range(rw):
                band = ((i + j) // 2) % 2
                if band == 0:
                    c = HAZ_YEL if j < rh - 1 else HAZ_YEL_SH
                else:
                    c = HAZ_BLK
                if j == 0:
                    c = STEEL_HI if band else HAZ_YEL
                self.put(x0 + i, y0 + j, c)

    def paint_gold_mli(self, rect):
        """Crinkled NASA gold MLI thermal blanket."""
        x0, y0, rw, rh = rect
        for j in range(rh):
            for i in range(rw):
                if i == 0 or j == 0:
                    c = GOLD_HI
                elif i == rw - 1 or j == rh - 1:
                    c = GOLD_SH
                else:
                    # Hand-authored crinkle diamond pattern (no random noise)
                    p = (i + j) % 4
                    q = (i - j) % 4
                    if p == 0 and q in (0, 1):
                        c = GOLD_HI
                    elif p == 2 or q == 2:
                        c = GOLD_LOW
                    elif p == 3 and q == 3:
                        c = GOLD_SH
                    else:
                        c = GOLD_MID
                self.put(x0 + i, y0 + j, c)

    def paint_tread(self, rect):
        """Heavy lunar/martian chevron rubber tread."""
        x0, y0, rw, rh = rect
        for j in range(rh):
            for i in range(rw):
                # Alternating tread lugs
                cx = abs(i - (rw - 1) / 2.0)
                phase = (j + int(cx)) % 3
                if phase == 0:
                    c = TIRE_HI if (i % 2 == 0) else TIRE_MID
                elif phase == 1:
                    c = TIRE_LOW
                else:
                    c = TIRE_SH
                if i == 0 or i == rw - 1:
                    c = TIRE_LOW if (j % 2 == 0) else TIRE_SH
                self.put(x0 + i, y0 + j, c)

    def paint_tread_house(self, rect):
        """House-style tire circumference: chunky block lugs, high contrast, Mars dust flecks."""
        # Punchy read at preview distance: warm ash lug tops vs near-black cool gaps
        T_HI = (148, 132, 128, 255)   # warm ash lug top
        T_MID = (86, 78, 92, 255)     # cool lug face
        T_LOW = (48, 44, 60, 255)
        T_SH = (26, 22, 36, 255)
        T_GAP = (10, 8, 18, 255)
        DUST = (168, 112, 72, 255)    # ochre Mars dust fleck
        x0, y0, rw, rh = rect
        for j in range(rh):
            for i in range(rw):
                if i == 0 or j == 0:
                    c = T_HI
                elif i == rw - 1 or j == rh - 1:
                    c = T_SH
                else:
                    # Block lug grid 2×2 raised / 1px groove (bigger than before)
                    cx = abs(i - (rw - 1) / 2.0)
                    # Vertical bands of lugs with chevron shift
                    shift = int(cx) % 3
                    cell_y = (j + shift) % 3
                    cell_x = i % 3
                    if cell_y == 2 or cell_x == 2:
                        c = T_GAP
                    elif cell_y == 0 and cell_x == 0:
                        c = T_HI
                    elif cell_y == 0:
                        c = T_MID
                    else:
                        c = T_LOW
                    # Shoulder wall
                    if i == 1 or i == rw - 2:
                        c = T_HI if cell_y == 0 else T_SH
                    # Sparse hand-placed dust (not salt/fbm)
                    if cell_y == 0 and cell_x == 0 and ((i * 5 + j * 3) % 11 == 0):
                        c = DUST
                self.put(x0 + i, y0 + j, c)

    def paint_sidewall_house(self, rect):
        """House-style tire sidewall: bright bead, ring bands, recessed well to rim."""
        T_HI = (132, 120, 118, 255)
        T_MID = (68, 62, 78, 255)
        T_LOW = (40, 36, 52, 255)
        T_SH = (18, 14, 28, 255)
        T_RING = (96, 88, 98, 255)
        DUST = (158, 104, 68, 255)
        x0, y0, rw, rh = rect
        cx = (rw - 1) / 2.0
        cy = (rh - 1) / 2.0
        r_max = max(0.5, min(rw, rh) / 2.0)
        for j in range(rh):
            for i in range(rw):
                dx = i - cx
                dy = j - cy
                dist = math.hypot(dx, dy)
                lit = (dx + dy) < 0
                if dist > r_max - 0.15:
                    c = T_SH
                elif dist > r_max - 1.35:
                    c = T_HI if lit else T_RING  # bright outer bead
                elif dist > r_max * 0.58:
                    ring = int(dist * 2.2) % 2
                    c = (T_RING if lit else T_MID) if ring == 0 else (T_MID if lit else T_LOW)
                    if lit and ((i + 2 * j) % 13 == 0):
                        c = DUST
                else:
                    c = T_LOW if lit else T_SH
                self.put(x0 + i, y0 + j, c)

    def paint_rim_side(self, rect):
        """Circular steel rim with spokes, lug bolts, and gold hub center."""
        x0, y0, rw, rh = rect
        cx = (rw - 1) / 2.0
        cy = (rh - 1) / 2.0
        r_max = min(rw, rh) / 2.0
        for j in range(rh):
            for i in range(rw):
                dx = i - cx
                dy = j - cy
                dist = math.hypot(dx, dy)
                if dist > r_max - 0.3:
                    c = TIRE_LOW
                elif dist > r_max - 1.5:
                    # Outer rim lip
                    c = TITAN_HI if (dx + dy < 0) else TITAN_SH
                elif dist > r_max * 0.45:
                    # Deep spoke well
                    ang = math.atan2(dy, dx)
                    spoke = abs(math.sin(ang * 3.0))
                    if spoke < 0.35:
                        c = TITAN_MID if (dx + dy < 0) else TITAN_LOW
                    else:
                        c = STEEL_SH
                elif dist > r_max * 0.22:
                    # Hub flange with bolts
                    c = GOLD_MID if (dx + dy < 0) else GOLD_LOW
                else:
                    c = ORG_HI
                self.put(x0 + i, y0 + j, c)

    def paint_rim_side_house(self, rect):
        """House-style rim face: bright lip, deep wells, 3 spokes, punchy ochre hub."""
        R_HI = (232, 220, 204, 255)
        R_MID = (178, 168, 160, 255)
        R_LOW = (122, 116, 134, 255)
        R_SH = (68, 64, 88, 255)
        R_WELL = (28, 26, 42, 255)
        H_HI = (248, 184, 104, 255)
        H_MID = (214, 138, 58, 255)
        H_LOW = (158, 86, 42, 255)
        H_SH = (102, 48, 34, 255)
        G_MID = (226, 180, 92, 255)
        G_LOW = (168, 118, 52, 255)
        T_EDGE = (22, 18, 30, 255)
        x0, y0, rw, rh = rect
        cx = (rw - 1) / 2.0
        cy = (rh - 1) / 2.0
        r_max = max(0.5, min(rw, rh) / 2.0)
        for j in range(rh):
            for i in range(rw):
                dx = i - cx
                dy = j - cy
                dist = math.hypot(dx, dy)
                lit = (dx + dy) < 0
                if dist > r_max - 0.3:
                    c = T_EDGE
                elif dist > r_max - 1.85:
                    # Thick bright plate lip (reads at distance)
                    c = R_HI if lit else R_SH
                elif dist > r_max * 0.46:
                    ang = math.atan2(dy, dx)
                    spoke = abs(math.sin(ang * 3.0))
                    if spoke < 0.42:
                        if lit:
                            c = R_HI if ((i + j) % 4 == 0) else R_MID
                        else:
                            c = R_LOW if ((i + j) % 4 == 0) else R_SH
                    else:
                        c = R_WELL
                elif dist > r_max * 0.24:
                    c = G_MID if lit else G_LOW
                    if abs(dx) < 0.9 or abs(dy) < 0.9:
                        c = H_MID if lit else H_SH
                else:
                    if dist < r_max * 0.09:
                        c = H_HI
                    else:
                        c = H_MID if lit else H_LOW
                self.put(x0 + i, y0 + j, c)

    def paint_seat(self, rect):
        x0, y0, rw, rh = rect
        for j in range(rh):
            for i in range(rw):
                if i == 0 or j == 0:
                    c = SEAT_HI
                elif i == rw - 1 or j == rh - 1:
                    c = SEAT_SH
                elif j % 3 == 0 and 1 < i < rw - 2:
                    c = SEAT_LOW  # stitched rib
                elif i == 1 or i == rw - 2:
                    c = STEEL_MID  # metal bolster edge
                else:
                    c = SEAT_MID
                self.put(x0 + i, y0 + j, c)

    def paint_dash_back(self, rect):
        """Driver-facing dashboard: cyan radar display, gauges, switches."""
        self.paint_panel(rect, STEEL_HI, STEEL_MID, STEEL_LOW, STEEL_SH, STEEL_DARK, rivets=False, seam_step=0)
        x0, y0, rw, rh = rect
        if rw >= 16 and rh >= 5:
            # Central telemetry screen
            sx0 = x0 + rw // 2 - 4
            sy0 = y0 + 1
            for j in range(min(4, rh - 2)):
                for i in range(8):
                    if j == 0 or i == 0:
                        c = CYAN_SH
                    elif i == 7 or j == min(4, rh - 2) - 1:
                        c = CYAN_LOW
                    elif (i == 2 and j == 1) or (i == 5 and j == 2):
                        c = CYAN_HI
                    else:
                        c = CYAN_MID
                    self.put(sx0 + i, sy0 + j, c)
            # Left driver gauges (green/orange LEDs)
            for k, col in enumerate((CYAN_HI, ORG_HI, RED_HI, CYAN_MID)):
                gx = x0 + 2 + k * 2
                if gx < sx0 - 1:
                    self.put(gx, y0 + 2, col)
                    if rh > 4:
                        self.put(gx, y0 + 4, STEEL_HI)
            # Right passenger switches
            for k, col in enumerate((ORG_HI, CYAN_HI, GOLD_HI)):
                gx = sx0 + 10 + k * 2
                if gx < x0 + rw - 1:
                    self.put(gx, y0 + 2, col)
                    if rh > 4:
                        self.put(gx, y0 + 4, STEEL_HI)

    def paint_grille(self, rect):
        """Front radiator vents + orange center badge."""
        self.paint_panel(rect, TITAN_HI, TITAN_MID, TITAN_LOW, TITAN_SH, TITAN_LINE, rivets=True, seam_step=0)
        x0, y0, rw, rh = rect
        # Recessed dark grille slots in center
        if rw >= 12 and rh >= 4:
            for j in range(1, rh - 1):
                for i in range(3, rw - 3):
                    if j % 2 == 1:
                        self.put(x0 + i, y0 + j, STEEL_DARK)
                    else:
                        self.put(x0 + i, y0 + j, STEEL_MID)
            # Center Galacticube orange emblem
            mx = x0 + rw // 2
            my = y0 + rh // 2
            for dx in (-1, 0, 1):
                self.put(mx + dx, my, ORG_HI if dx <= 0 else ORG_MID)

    def paint_lamp(self, rect, red=False):
        x0, y0, rw, rh = rect
        for j in range(rh):
            for i in range(rw):
                edge = (i == 0 or j == 0 or i == rw - 1 or j == rh - 1)
                if red:
                    c = STEEL_SH if edge else (RED_HI if j <= rh // 2 else RED_MID)
                else:
                    c = STEEL_MID if edge else (LAMP_CORE if (0 < i < rw - 1 and j <= rh // 2) else LAMP_GLOW)
                self.put(x0 + i, y0 + j, c)

    def paint_tank(self, rect, stripe_col=ORG_MID, stripe_hi=ORG_HI):
        self.paint_panel(rect, TITAN_HI, TITAN_MID, TITAN_LOW, TITAN_SH, TITAN_LINE, rivets=False, seam_step=0)
        x0, y0, rw, rh = rect
        # Metal straps + colored hazard band
        for j in range(rh):
            for i in range(rw):
                if rw >= 8 and i in (2, rw - 3):
                    self.put(x0 + i, y0 + j, STEEL_SH if j > rh // 2 else STEEL_HI)
                elif rw >= 8 and rw // 2 - 1 <= i <= rw // 2:
                    self.put(x0 + i, y0 + j, stripe_hi if j < rh // 2 else stripe_col)
                elif rh >= 8 and j in (2, rh - 3):
                    self.put(x0 + i, y0 + j, STEEL_SH if i > rw // 2 else STEEL_HI)
                elif rh >= 8 and rh // 2 - 1 <= j <= rh // 2:
                    self.put(x0 + i, y0 + j, stripe_hi if i < rw // 2 else stripe_col)

    def paint_glass(self, rect):
        x0, y0, rw, rh = rect
        for j in range(rh):
            for i in range(rw):
                if i == 0 or j == 0 or i == rw - 1 or j == rh - 1:
                    c = STEEL_MID
                elif (i + j) in (3, 4, 8):
                    c = CYAN_HI
                elif j < rh // 2:
                    c = CYAN_MID
                else:
                    c = CYAN_LOW
                self.put(x0 + i, y0 + j, c)

    def paint_dish(self, rect):
        x0, y0, rw, rh = rect
        cx, cy = (rw - 1) / 2.0, (rh - 1) / 2.0
        rmax = max(1.0, min(rw, rh) / 2.0)
        for j in range(rh):
            for i in range(rw):
                d = math.hypot(i - cx, j - cy)
                if d > rmax - 0.4:
                    c = TITAN_SH
                elif d > rmax * 0.65:
                    c = TITAN_HI if (i + j < cx + cy) else TITAN_MID
                elif d > rmax * 0.30:
                    c = TITAN_LOW
                else:
                    c = ORG_HI
                self.put(x0 + i, y0 + j, c)


@dataclass
class Cube:
    ox: float
    oy: float
    oz: float
    w: float
    h: float
    d: float
    u: int
    v: int
    dilation: float = 0.0


@dataclass
class Part:
    name: str
    parent: str
    px: float = 0.0
    py: float = 0.0
    pz: float = 0.0
    rx: float = 0.0
    ry: float = 0.0
    rz: float = 0.0
    cubes: List[Cube] = field(default_factory=list)


def build_model(house_style: bool = False):
    """house_style=True → Galacticube Mars/Moon house grids (hue-shifted, soft grain, no rivet spam)."""
    ap = AtlasPacker(ATLAS)
    parts: List[Part] = []
    H = house_style

    # House-style hue-shifted metals (cool slate-blue shadows / warm ash-ochre lights)
    if H:
        hi, mid, low, sh, line = (
            (222, 210, 196, 255), (178, 168, 158, 255), (132, 126, 138, 255),
            (88, 84, 108, 255), (64, 58, 78, 255),
        )
        sti_hi, sti_mid, sti_low, sti_sh, sti_dark = (
            (148, 142, 158, 255), (102, 98, 118, 255), (72, 70, 92, 255),
            (48, 46, 68, 255), (32, 30, 46, 255),
        )
        org_hi, org_mid, org_low, org_sh = (
            (230, 148, 86, 255), (196, 108, 58, 255), (148, 72, 44, 255), (98, 42, 36, 255),
        )
        gld_hi, gld_mid, gld_low, gld_sh = (
            (236, 198, 118, 255), (198, 154, 72, 255), (148, 104, 48, 255), (96, 64, 40, 255),
        )
        seat_hi, seat_mid, seat_low, seat_sh = (
            (210, 142, 96, 255), (172, 108, 68, 255), (128, 74, 50, 255), (84, 46, 40, 255),
        )
        cyan_hi, cyan_mid, cyan_low, cyan_sh = (
            (186, 220, 228, 255), (110, 168, 186, 255), (64, 112, 138, 255), (40, 72, 98, 255),
        )
    else:
        hi, mid, low, sh, line = TITAN_HI, TITAN_MID, TITAN_LOW, TITAN_SH, TITAN_LINE
        sti_hi, sti_mid, sti_low, sti_sh, sti_dark = STEEL_HI, STEEL_MID, STEEL_LOW, STEEL_SH, STEEL_DARK
        org_hi, org_mid, org_low, org_sh = ORG_HI, ORG_MID, ORG_LOW, ORG_SH
        gld_hi, gld_mid, gld_low, gld_sh = GOLD_HI, GOLD_MID, GOLD_LOW, GOLD_SH
        seat_hi, seat_mid, seat_low, seat_sh = SEAT_HI, SEAT_MID, SEAT_LOW, SEAT_SH
        cyan_hi, cyan_mid, cyan_low, cyan_sh = CYAN_HI, CYAN_MID, CYAN_LOW, CYAN_SH

    def make_uv(w, h, d, painter):
        iw, ih, id_ = max(1, int(round(w))), max(1, int(round(h))), max(1, int(round(d)))
        u, v = ap.alloc(iw, ih, id_)
        faces = ap.box_faces(u, v, iw, ih, id_)
        painter(faces)
        return u, v

    def paint_all(faces, fn):
        for r in faces.values():
            fn(r)

    # Reusable material painters
    def mat_titan(faces):
        paint_all(faces, lambda r: ap.paint_panel(r, hi, mid, low, sh, line, not H, 8, house=H))

    def mat_titan_stripe(faces):
        for k, r in faces.items():
            if k in ("left", "right", "front", "back"):
                ap.paint_panel(r, hi, mid, low, sh, line, not H, 8, (org_hi, org_mid), house=H)
            else:
                ap.paint_panel(r, hi, mid, low, sh, line, not H, 8, house=H)

    def mat_steel(faces):
        paint_all(faces, lambda r: ap.paint_panel(r, sti_hi, sti_mid, sti_low, sti_sh, sti_dark, False, 6, house=H))

    def mat_orange(faces):
        paint_all(faces, lambda r: ap.paint_panel(r, org_hi, org_mid, org_low, org_sh, org_sh, False, 6, house=H))

    def mat_gold(faces):
        if H:
            paint_all(faces, lambda r: ap.paint_panel(r, gld_hi, gld_mid, gld_low, gld_sh, gld_sh, False, 4, house=True))
        else:
            paint_all(faces, ap.paint_gold_mli)

    def mat_seat(faces):
        if H:
            paint_all(faces, lambda r: ap.paint_panel(r, seat_hi, seat_mid, seat_low, seat_sh, seat_sh, False, 3, house=True))
        else:
            paint_all(faces, ap.paint_seat)

    def mat_hazard_bumper(faces):
        for k, r in faces.items():
            if k in ("front", "back"):
                if H:
                    # Ochre / cool-crimson bands (house), not industrial yellow-black
                    x0, y0, rw, rh = r
                    for j in range(rh):
                        for i in range(rw):
                            band = ((i + j) // 2) % 2
                            c = (org_hi if j < rh - 1 else org_mid) if band == 0 else sti_dark
                            if j == 0:
                                c = gld_hi if band == 0 else org_hi
                            ap.put(x0 + i, y0 + j, c)
                else:
                    ap.paint_hazard(r)
            else:
                ap.paint_panel(r, sti_hi, sti_mid, sti_low, sti_sh, sti_dark, False, 0, house=H)

    def mat_hood_front(faces):
        for k, r in faces.items():
            if k == "front":
                if H:
                    ap.paint_panel(r, hi, mid, low, sh, line, False, 4, house=True)
                    x0, y0, rw, rh = r
                    if rw >= 10 and rh >= 4:
                        for j in range(1, rh - 1):
                            for i in range(3, rw - 3):
                                ap.put(x0 + i, y0 + j, sti_dark if j % 2 else sti_mid)
                        mx, my = x0 + rw // 2, y0 + rh // 2
                        for dx in (-1, 0, 1):
                            ap.put(mx + dx, my, org_hi if dx <= 0 else org_mid)
                else:
                    ap.paint_grille(r)
            elif k in ("left", "right"):
                ap.paint_panel(r, hi, mid, low, sh, line, not H, 6, (org_hi, org_mid), house=H)
            else:
                ap.paint_panel(r, hi, mid, low, sh, line, not H, 8, house=H)

    def mat_dash(faces):
        for k, r in faces.items():
            if k == "back":  # faces the driver (+Z)
                if H:
                    ap.paint_panel(r, sti_hi, sti_mid, sti_low, sti_sh, sti_dark, False, 0, house=True)
                    x0, y0, rw, rh = r
                    if rw >= 14 and rh >= 4:
                        sx0, sy0 = x0 + rw // 2 - 4, y0 + 1
                        for j in range(min(3, rh - 2)):
                            for i in range(8):
                                edge = j == 0 or i == 0 or i == 7
                                ap.put(sx0 + i, sy0 + j, cyan_sh if edge else (cyan_hi if (i + j) % 3 == 0 else cyan_mid))
                        for k2, col in enumerate((cyan_hi, org_hi, (208, 72, 64, 255), cyan_mid)):
                            gx = x0 + 2 + k2 * 2
                            if gx < sx0 - 1:
                                ap.put(gx, y0 + 2, col)
                else:
                    ap.paint_dash_back(r)
            else:
                ap.paint_panel(r, sti_hi, sti_mid, sti_low, sti_sh, sti_dark, False, 6, house=H)

    def mat_lamp_front(faces):
        for k, r in faces.items():
            if k == "front":
                if H:
                    x0, y0, rw, rh = r
                    for j in range(rh):
                        for i in range(rw):
                            edge = i == 0 or j == 0 or i == rw - 1 or j == rh - 1
                            c = sti_mid if edge else ((236, 230, 210, 255) if j <= rh // 2 else (186, 206, 214, 255))
                            ap.put(x0 + i, y0 + j, c)
                else:
                    ap.paint_lamp(r, red=False)
            else:
                ap.paint_panel(r, sti_hi, sti_mid, sti_low, sti_sh, sti_dark, False, 0, house=H)

    def mat_lamp_rear(faces):
        for k, r in faces.items():
            if k == "back":
                if H:
                    x0, y0, rw, rh = r
                    for j in range(rh):
                        for i in range(rw):
                            edge = i == 0 or j == 0 or i == rw - 1 or j == rh - 1
                            c = sti_sh if edge else ((230, 118, 96, 255) if j <= rh // 2 else (168, 62, 58, 255))
                            ap.put(x0 + i, y0 + j, c)
                else:
                    ap.paint_lamp(r, red=True)
            else:
                ap.paint_panel(r, sti_hi, sti_mid, sti_low, sti_sh, sti_dark, False, 0, house=H)

    def mat_tank_orange(faces):
        if H:
            paint_all(faces, lambda r: ap.paint_panel(r, org_hi, org_mid, org_low, org_sh, org_sh, False, 4, house=True))
        else:
            paint_all(faces, lambda r: ap.paint_tank(r, ORG_MID, ORG_HI))

    def mat_tank_cyan(faces):
        if H:
            paint_all(faces, lambda r: ap.paint_panel(r, cyan_hi, cyan_mid, cyan_low, cyan_sh, cyan_sh, False, 4, house=True))
        else:
            paint_all(faces, lambda r: ap.paint_tank(r, CYAN_MID, CYAN_HI))

    def mat_glass(faces):
        if H:
            paint_all(faces, lambda r: ap.paint_panel(r, cyan_hi, cyan_mid, cyan_low, cyan_sh, sti_mid, False, 0, house=True))
        else:
            paint_all(faces, ap.paint_glass)

    def mat_dish(faces):
        for k, r in faces.items():
            if k in ("top", "bottom"):
                if H:
                    ap.paint_panel(r, hi, mid, low, sh, line, False, 3, house=True)
                    x0, y0, rw, rh = r
                    cx, cy = (rw - 1) / 2.0, (rh - 1) / 2.0
                    for j in range(rh):
                        for i in range(rw):
                            if math.hypot(i - cx, j - cy) < min(rw, rh) * 0.18:
                                ap.put(x0 + i, y0 + j, org_hi)
                else:
                    ap.paint_dish(r)
            else:
                ap.paint_panel(r, hi, mid, low, sh, line, False, 0, house=H)

    def mat_tread(faces):
        if H:
            for k, r in faces.items():
                if k in ("left", "right"):
                    ap.paint_sidewall_house(r)
                else:
                    ap.paint_tread_house(r)
        else:
            paint_all(faces, ap.paint_tread)

    def mat_wheel_rim(faces):
        for k, r in faces.items():
            if k in ("left", "right"):
                if H:
                    ap.paint_rim_side_house(r)
                else:
                    ap.paint_rim_side(r)
            else:
                if H:
                    ap.paint_tread_house(r)
                else:
                    ap.paint_tread(r)

    def mat_cam(faces):
        for k, r in faces.items():
            if k == "front":
                ap.paint_panel(r, sti_hi, sti_mid, sti_low, sti_sh, sti_dark, False, 0, house=H)
                x0, y0, rw, rh = r
                # Two cyan camera lenses
                if rw >= 5 and rh >= 3:
                    ap.put(x0 + 1, y0 + 1, cyan_hi)
                    ap.put(x0 + rw - 2, y0 + 1, cyan_hi)
            else:
                ap.paint_panel(r, hi, mid, low, sh, line, False, 0, house=H)

    def add_part(name, parent, ox, oy, oz, w, h, d, mat, px=0, py=0, pz=0, rx=0, ry=0, rz=0, uv_override=None):
        if uv_override is None:
            u, v = make_uv(w, h, d, mat)
        else:
            u, v = uv_override
        parts.append(Part(name, parent, px, py, pz, rx, ry, rz, [Cube(ox, oy, oz, w, h, d, u, v)]))
        return u, v

    # Shared compact UVs for symmetric/repeated pieces (keeps atlas crisp and roomy!)
    uv_tube_v   = make_uv(2, 14, 2, mat_steel)
    uv_tube_z   = make_uv(2, 2, 16, mat_steel)
    uv_tube_x   = make_uv(26, 2, 2, mat_steel)
    uv_strut    = make_uv(2, 6, 2, mat_gold)
    uv_axle     = make_uv(38, 2, 3, mat_steel)
    uv_fend_top = make_uv(8, 2, 11, mat_titan_stripe)
    uv_fend_slp = make_uv(8, 2, 6, mat_orange)
    uv_lamp_f   = make_uv(4, 3, 2, mat_lamp_front)
    uv_lamp_r   = make_uv(4, 2, 2, mat_lamp_rear)
    # Seats proportional to cabin (world size comes from MODEL_SCALE, not oversized pads)
    uv_seat_pad = make_uv(12, 4, 12, mat_seat)
    uv_seat_bck = make_uv(12, 14, 3, mat_seat)
    uv_seat_hd  = make_uv(8, 4, 3, mat_seat)
    uv_seat_arm = make_uv(2, 3, 10, mat_steel)

    # Wheel shared UVs (all 4 wheels share one super-detailed tread + rim set!)
    uv_w_tread_v = make_uv(6, 14, 6, mat_tread)
    uv_w_tread_h = make_uv(6, 6, 14, mat_tread)
    uv_w_rim     = make_uv(6, 10, 10, mat_wheel_rim)
    uv_w_hub     = make_uv(7, 4, 4, mat_gold)

    # ── 1. Lower Chassis & Floor (ground = y 24, bottom of hull = y 20) ──────
    add_part("chassis_base", "root", -12, 17, -21, 24, 3, 42, mat_steel)
    add_part("floor_deck", "root", -13, 15.5, -14, 26, 2, 24, mat_titan)
    # Side rocker skirts with orange Galacticube stripe
    uv_skirt = make_uv(3, 5, 24, mat_titan_stripe)
    add_part("skirt_l", "root", -15, 14, -12, 3, 5, 24, mat_titan_stripe, uv_override=uv_skirt)
    add_part("skirt_r", "root", 12, 14, -12, 3, 5, 24, mat_titan_stripe, uv_override=uv_skirt)
    # Front angled skid plate
    add_part("skid_front", "root", -10, -1, -3, 20, 2, 6, mat_steel, px=0, py=19.2, pz=-22.5, rx=-0.38)

    # ── 2. Axles & Suspension Struts (physically connect wheels to chassis) ─
    add_part("axle_front", "root", -19, 16, -17.5, 38, 2, 3, mat_steel, uv_override=uv_axle)
    add_part("axle_rear",  "root", -19, 16,  13.5, 38, 2, 3, mat_steel, uv_override=uv_axle)
    # Angled shock struts (gold coilover look)
    add_part("strut_fl", "root", -1, -3, -1, 2, 6, 2, mat_gold, px=-14.5, py=14.5, pz=-16.0, rz=-0.65, uv_override=uv_strut)
    add_part("strut_fr", "root", -1, -3, -1, 2, 6, 2, mat_gold, px= 14.5, py=14.5, pz=-16.0, rz= 0.65, uv_override=uv_strut)
    add_part("strut_bl", "root", -1, -3, -1, 2, 6, 2, mat_gold, px=-14.5, py=14.5, pz= 15.0, rz=-0.65, uv_override=uv_strut)
    add_part("strut_br", "root", -1, -3, -1, 2, 6, 2, mat_gold, px= 14.5, py=14.5, pz= 15.0, rz= 0.65, uv_override=uv_strut)

    # ── 3. Front Nose / Hood / Bumper / Headlights ──────────────────────────
    add_part("hood_main", "root", -13, 12, -25, 26, 5, 11, mat_hood_front)
    add_part("hood_slope", "root", -11, -1.5, -5, 22, 3, 10, mat_titan, px=0, py=11.5, pz=-19.5, rx=0.20)
    add_part("bumper_front", "root", -15, 15.5, -27.5, 30, 3, 3, mat_hazard_bumper)
    # Bullbar push-guard (sleek dark steel ahead of bumper, clear of headlights)
    uv_bar_v = make_uv(2, 5, 2, mat_steel)
    uv_bar_h = make_uv(14, 2, 2, mat_steel)
    add_part("bull_l", "root", -7, 11.2, -28.0, 2, 5, 2, mat_steel, uv_override=uv_bar_v)
    add_part("bull_r", "root",  5, 11.2, -28.0, 2, 5, 2, mat_steel, uv_override=uv_bar_v)
    add_part("bull_t", "root", -7, 10.6, -28.0, 14, 2, 2, mat_steel, uv_override=uv_bar_h)
    # Twin headlights (flanking the bullbar, bright clean lenses)
    add_part("lamp_fl", "root", -12.5, 12.2, -26.4, 4, 3, 2, mat_lamp_front, uv_override=uv_lamp_f)
    add_part("lamp_fr", "root",   8.5, 12.2, -26.4, 4, 3, 2, mat_lamp_front, uv_override=uv_lamp_f)

    # ── 4. Wheel-arch Fenders (hugging each tire cleanly downward) ──────────
    for tag, fx, fz in (("fl", -19.5, -16.0), ("fr", 19.5, -16.0), ("bl", -19.5, 15.0), ("br", 19.5, 15.0)):
        add_part(f"fend_{tag}_t", "root", -4, -1, -5.0, 8, 2, 10, mat_titan_stripe, px=fx, py=8.4, pz=fz, uv_override=uv_fend_top)
        add_part(f"fend_{tag}_f", "root", -4, -1, -3.0, 8, 2,  6, mat_orange, px=fx, py=10.2, pz=fz - 6.8, rx= 0.62, uv_override=uv_fend_slp)
        add_part(f"fend_{tag}_b", "root", -4, -1, -3.0, 8, 2,  6, mat_orange, px=fx, py=10.2, pz=fz + 6.8, rx=-0.62, uv_override=uv_fend_slp)

    # ── 5. Cockpit: Dashboard, Windshield Visor, Steering Wheel, Twin Seats ─
    add_part("dashboard", "root", -13, 8.5, -15, 26, 7, 5, mat_dash)
    add_part("visor_glass", "root", -11, -3, -0.5, 22, 5, 1, mat_glass, px=0, py=7.5, pz=-12.2, rx=-0.44)
    # Center divider console between seats
    add_part("center_console", "root", -2, 11.5, -10, 4, 4, 18, mat_steel)

    # Animated steering wheel assembly (parented to root, rotates on Z when steering!)
    sw_part = Part("steering_wheel", "root", px=-7.5, py=10.5, pz=-9.5, rx=-0.45)
    u_sw_rim, v_sw_rim = make_uv(7, 2, 2, mat_steel)
    u_sw_col, v_sw_col = make_uv(2, 2, 5, mat_steel)
    sw_part.cubes.append(Cube(-1, -1, -4, 2, 2, 5, u_sw_col, v_sw_col))      # column
    sw_part.cubes.append(Cube(-3.5, -3.5, 0, 7, 1.5, 1.5, u_sw_rim, v_sw_rim))  # top rim
    sw_part.cubes.append(Cube(-3.5,  2.0, 0, 7, 1.5, 1.5, u_sw_rim, v_sw_rim))  # bot rim
    sw_part.cubes.append(Cube(-3.5, -2.0, 0, 1.5, 4.0, 1.5, u_sw_rim, v_sw_rim))  # left rim
    sw_part.cubes.append(Cube( 2.0, -2.0, 0, 1.5, 4.0, 1.5, u_sw_rim, v_sw_rim))  # right rim
    parts.append(sw_part)

    # Twin bucket seats — fit inside roll cage / skirts (scale via MODEL_SCALE in-game)
    for tag, sx in (("l", -7.5), ("r", 7.5)):
        add_part(f"seat_{tag}_pad", "root", -6.0, 12.0, -5.0, 12, 4, 12, mat_seat, px=sx, py=0, pz=2.0, uv_override=uv_seat_pad)
        add_part(f"seat_{tag}_bck", "root", -6.0, -14.0, -1.5, 12, 14, 3, mat_seat, px=sx, py=14.0, pz=7.5, rx=-0.14, uv_override=uv_seat_bck)
        add_part(f"seat_{tag}_hd",  "root", -4.0, -17.5, -1.5, 8, 4, 3, mat_seat, px=sx, py=14.0, pz=7.5, rx=-0.14, uv_override=uv_seat_hd)
        add_part(f"seat_{tag}_arm", "root", -1, 11.0, -4.5, 2, 3, 10, mat_steel, px=sx + (-6.5 if tag == "l" else 6.5), py=0, pz=2.0, uv_override=uv_seat_arm)

    # ── 6. Tubular Roll Cage + Roof Lightbar ────────────────────────────────
    # Front A-pillars: meet roof rail cleanly at (y=-3.2, z=-6.2) from dash (y=9.5, z=-12.2)
    add_part("cage_a_l", "root", -1, -14.1, -1, 2, 14.1, 2, mat_steel, px=-12.5, py=9.5, pz=-12.2, rx=-0.441, uv_override=uv_tube_v)
    add_part("cage_a_r", "root", -1, -14.1, -1, 2, 14.1, 2, mat_steel, px= 12.5, py=9.5, pz=-12.2, rx=-0.441, uv_override=uv_tube_v)
    # Rear B-pillars: meet roof rail cleanly at (y=-3.2, z=8.5) from rear deck (y=12.0, z=10.0)
    add_part("cage_b_l", "root", -1, -15.3, -1, 2, 15.3, 2, mat_steel, px=-12.5, py=12.0, pz=10.0, rx= 0.098, uv_override=uv_tube_v)
    add_part("cage_b_r", "root", -1, -15.3, -1, 2, 15.3, 2, mat_steel, px= 12.5, py=12.0, pz=10.0, rx= 0.098, uv_override=uv_tube_v)
    # Roof side rails
    add_part("cage_top_l", "root", -1, -1, -8, 2, 2, 16, mat_steel, px=-12.5, py=-3.2, pz=1.2, uv_override=uv_tube_z)
    add_part("cage_top_r", "root", -1, -1, -8, 2, 2, 16, mat_steel, px= 12.5, py=-3.2, pz=1.2, uv_override=uv_tube_z)
    # Roof crossbars
    add_part("cage_xf", "root", -13, -1, -1, 26, 2, 2, mat_steel, px=0, py=-3.2, pz=-6.2, uv_override=uv_tube_x)
    add_part("cage_xb", "root", -13, -1, -1, 26, 2, 2, mat_steel, px=0, py=-3.2, pz= 8.5, uv_override=uv_tube_x)
    # Roof floodlights (3 crisp LED pods on front crossbar!)
    add_part("roof_lamp_l", "root", -8, -5.2, -7.8, 4, 3, 2, mat_lamp_front, uv_override=uv_lamp_f)
    add_part("roof_lamp_m", "root", -2, -5.2, -7.8, 4, 3, 2, mat_lamp_front, uv_override=uv_lamp_f)
    add_part("roof_lamp_r", "root",  4, -5.2, -7.8, 4, 3, 2, mat_lamp_front, uv_override=uv_lamp_f)

    # ── 7. Rear Cargo Bay, Gold RTG Core, Twin Fuel/O2 Tanks, Radar, Lights ─
    add_part("rear_deck", "root", -13, 12, 10, 26, 5, 13, mat_titan_stripe)
    # Gold MLI thermal-wrapped power core
    add_part("gold_core", "root", -6, 6.5, 11, 12, 6, 9, mat_gold)
    # Twin pressurized tanks flanking the core (left = orange fuel, right = cyan oxygen)
    add_part("tank_fuel", "root", -12.5, 7.5, 11, 5, 5, 11, mat_tank_orange)
    add_part("tank_oxy",  "root",   7.5, 7.5, 11, 5, 5, 11, mat_tank_cyan)
    # Rear hazard bumper + ruby taillights
    add_part("bumper_rear", "root", -14, 15.5, 22.5, 28, 3, 3, mat_hazard_bumper)
    add_part("taillight_l", "root", -12, 12.5, 22.2, 4, 2, 2, mat_lamp_rear, uv_override=uv_lamp_r)
    add_part("taillight_r", "root",   8, 12.5, 22.2, 4, 2, 2, mat_lamp_rear, uv_override=uv_lamp_r)

    # High-gain parabolic radar dish (parented cleanly on rear-right corner)
    add_part("ant_mast", "root", -1, -15, -1, 2, 15, 2, mat_steel, px=11.0, py=12.0, pz=20.0, uv_override=uv_tube_v)
    dish = Part("radar_dish", "root", px=11.0, py=-3.0, pz=20.0, rx=-0.55, ry=0.35)
    u_dish, v_dish = make_uv(11, 2, 11, mat_dish)
    u_feed, v_feed = make_uv(2, 5, 2, mat_orange)
    dish.cubes.append(Cube(-5.5, -1.0, -5.5, 11, 2, 11, u_dish, v_dish))
    dish.cubes.append(Cube(-1.0, -5.5, -1.0,  2, 5,  2, u_feed, v_feed))  # feed horn
    parts.append(dish)

    # Front binocular navigation camera mast (left hood corner, clear of lamps)
    add_part("cam_mast", "root", -1, -7, -1, 2, 7, 2, mat_steel, px=-10.5, py=11.5, pz=-17.5, uv_override=uv_strut)
    add_part("cam_head", "root", -3, -2, -2, 6, 3, 4, mat_cam,   px=-10.5, py=4.0,  pz=-17.5)

    # ── 8. Four Detailed Octagon Mesh Wheels (no gaps, no Z-fighting) ───────
    # Front wheels: steer wrapper (yaw) -> spin child (pitch)
    # Rear wheels:  spin child directly under root
    def add_wheel_nodes(prefix: str, wx: float, wz: float, steerable: bool):
        if steerable:
            steer_name = f"w_{prefix}_steer"
            parts.append(Part(steer_name, "root", px=wx, py=17.0, pz=wz))
            parent = steer_name
            sx, sy, sz = 0.0, 0.0, 0.0
        else:
            parent = "root"
            sx, sy, sz = wx, 17.0, wz

        spin_name = f"w_{prefix}_spin"
        spin = Part(spin_name, parent, px=sx, py=sy, pz=sz)
        # Axis-aligned cross of 2 thick rubber blocks (forms 0/90 faces)
        spin.cubes.append(Cube(-3.0, -7.0, -3.0, 6.0, 14.0, 6.0, uv_w_tread_v[0], uv_w_tread_v[1]))
        spin.cubes.append(Cube(-2.95, -3.0, -7.0, 5.9, 6.0, 14.0, uv_w_tread_h[0], uv_w_tread_h[1]))
        # Steel rim + spokes (slightly wider so rim stands proud cleanly, zero Z-fight)
        spin.cubes.append(Cube(-3.15, -5.0, -5.0, 6.3, 10.0, 10.0, uv_w_rim[0], uv_w_rim[1]))
        # Gold center hub cap
        spin.cubes.append(Cube(-3.5, -2.0, -2.0, 7.0, 4.0, 4.0, uv_w_hub[0], uv_w_hub[1]))
        parts.append(spin)

        # Diagonal 45° tread child (completes a solid closed octagon wheel!)
        diag = Part(f"w_{prefix}_diag", spin_name, rx=math.pi / 4.0)
        diag.cubes.append(Cube(-2.90, -7.0, -3.0, 5.8, 14.0, 6.0, uv_w_tread_v[0], uv_w_tread_v[1]))
        diag.cubes.append(Cube(-2.85, -3.0, -7.0, 5.7, 6.0, 14.0, uv_w_tread_h[0], uv_w_tread_h[1]))
        parts.append(diag)

    add_wheel_nodes("fl", -19.5, -16.0, steerable=True)
    add_wheel_nodes("fr",  19.5, -16.0, steerable=True)
    add_wheel_nodes("bl", -19.5,  15.0, steerable=False)
    add_wheel_nodes("br",  19.5,  15.0, steerable=False)

    print(f"Atlas usage: {len(ap.used)} UV islands packed, max y={ap.y + ap.row_h}/{ATLAS}")
    return ap.img, parts


# ── Minimal software 3D renderer (verifies geometry + exact MC box-UV) ───────
def rot_mat(rx, ry, rz):
    cx, sx = math.cos(rx), math.sin(rx)
    cy, sy = math.cos(ry), math.sin(ry)
    cz, sz = math.cos(rz), math.sin(rz)
    # MC ModelPart order: Rz * Ry * Rx
    mx = [[1, 0, 0], [0, cx, -sx], [0, sx, cx]]
    my = [[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]
    mz = [[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]
    def mm(a, b):
        return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
    return mm(mz, mm(my, mx))

def mv(m, v):
    return (
        m[0][0] * v[0] + m[0][1] * v[1] + m[0][2] * v[2],
        m[1][0] * v[0] + m[1][1] * v[1] + m[1][2] * v[2],
        m[2][0] * v[0] + m[2][1] * v[1] + m[2][2] * v[2],
    )

def add3(a, b):
    return (a[0] + b[0], a[1] + b[1], a[2] + b[2])

def sub3(a, b):
    return (a[0] - b[0], a[1] - b[1], a[2] - b[2])

def cross3(a, b):
    return (a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0])

def dot3(a, b):
    return a[0]*b[0] + a[1]*b[1] + a[2]*b[2]

def norm3(a):
    l = math.sqrt(max(1e-12, dot3(a, a)))
    return (a[0]/l, a[1]/l, a[2]/l)


def render_preview(atlas: Image.Image, parts: List[Part], out_path: str):
    apx = atlas.load()
    part_map = {p.name: p for p in parts}

    def world_xform(part: Part):
        chain = []
        cur = part
        while cur is not None:
            chain.append(cur)
            cur = part_map.get(cur.parent)
        chain.reverse()
        def xform(pt):
            # apply local -> root
            x, y, z = pt
            for node in reversed(chain):
                m = rot_mat(node.rx, node.ry, node.rz)
                x, y, z = add3(mv(m, (x, y, z)), (node.px, node.py, node.pz))
            # Convert MC Y-down model space to standard world Y-up (ground y=0)
            return (x, 24.0 - y, -z)
        return xform

    # Build textured quads (4 world verts + 4 UV coords)
    quads = []
    for p in parts:
        xf = world_xform(p)
        for c in p.cubes:
            x0, y0, z0 = c.ox, c.oy, c.oz
            x1, y1, z1 = x0 + c.w, y0 + c.h, z0 + c.d
            iw, ih, id_ = max(1, int(round(c.w))), max(1, int(round(c.h))), max(1, int(round(c.d)))
            u, v = c.u, c.v
            # 6 faces in model space (Y-down: y0 is TOP, y1 is BOTTOM, z0 is FRONT, z1 is BACK)
            faces = [
                # (v0, v1, v2, v3), (u0, v0, rw, rh)
                ([(x0,y0,z0),(x1,y0,z0),(x1,y0,z1),(x0,y0,z1)], (u+id_, v, iw, id_)),          # top
                ([(x0,y1,z1),(x1,y1,z1),(x1,y1,z0),(x0,y1,z0)], (u+id_+iw, v, iw, id_)),       # bottom
                ([(x0,y0,z0),(x0,y0,z1),(x0,y1,z1),(x0,y1,z0)], (u, v+id_, id_, ih)),          # right (-X)
                ([(x1,y0,z0),(x0,y0,z0),(x0,y1,z0),(x1,y1,z0)], (u+id_, v+id_, iw, ih)),       # front (-Z)
                ([(x1,y0,z1),(x1,y0,z0),(x1,y1,z0),(x1,y1,z1)], (u+id_+iw, v+id_, id_, ih)),   # left (+X)
                ([(x0,y0,z1),(x1,y0,z1),(x1,y1,z1),(x0,y1,z1)], (u+2*id_+iw, v+id_, iw, ih)),  # back (+Z)
            ]
            for vs, (fu, fv, fw, fh) in faces:
                wvs = [xf(pt) for pt in vs]
                uvs = [(fu, fv), (fu + fw - 0.01, fv), (fu + fw - 0.01, fv + fh - 0.01), (fu, fv + fh - 0.01)]
                quads.append((wvs, uvs))

    def render_view(yaw_deg: float, pitch_deg: float, W=420, H=340, scale=6.2):
        img = Image.new("RGBA", (W, H), (22, 26, 36, 255))
        px = img.load()
        zbuf = [[-1e9] * W for _ in range(H)]
        ry = math.radians(yaw_deg)
        rx = math.radians(pitch_deg)
        cy, sy = math.cos(ry), math.sin(ry)
        cx, sx = math.cos(rx), math.sin(rx)
        light = norm3((0.45, 0.80, 0.40))

        def proj(pt):
            x, y, z = pt[0], pt[1] - 11.0, pt[2]
            x1 = x * cy - z * sy
            z1 = x * sy + z * cy
            y2 = y * cx - z1 * sx
            z2 = y * sx + z1 * cx
            return (W * 0.5 + x1 * scale, H * 0.56 - y2 * scale, z2)

        for wvs, uvs in quads:
            n = norm3(cross3(sub3(wvs[1], wvs[0]), sub3(wvs[2], wvs[0])))
            shade = 0.52 + 0.48 * max(0.0, abs(dot3(n, light)) * 0.5 + max(0.0, dot3(n, light)) * 0.5)
            # Subtle directional tint: brighter on top faces
            if n[1] > 0.6:
                shade = min(1.05, shade * 1.08)
            elif n[1] < -0.6:
                shade *= 0.62
            pvs = [proj(pt) for pt in wvs]
            for tri in ((0, 1, 2), (0, 2, 3)):
                a, b, c = pvs[tri[0]], pvs[tri[1]], pvs[tri[2]]
                ua, ub, uc = uvs[tri[0]], uvs[tri[1]], uvs[tri[2]]
                minx = max(0, int(math.floor(min(a[0], b[0], c[0]))))
                maxx = min(W - 1, int(math.ceil(max(a[0], b[0], c[0]))))
                miny = max(0, int(math.floor(min(a[1], b[1], c[1]))))
                maxy = min(H - 1, int(math.ceil(max(a[1], b[1], c[1]))))
                denom = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
                if abs(denom) < 1e-6:
                    continue
                for py_ in range(miny, maxy + 1):
                    for px_ in range(minx, maxx + 1):
                        w1 = ((b[1] - c[1]) * (px_ - c[0]) + (c[0] - b[0]) * (py_ - c[1])) / denom
                        w2 = ((c[1] - a[1]) * (px_ - c[0]) + (a[0] - c[0]) * (py_ - c[1])) / denom
                        w3 = 1.0 - w1 - w2
                        if w1 >= -1e-4 and w2 >= -1e-4 and w3 >= -1e-4:
                            zz = w1 * a[2] + w2 * b[2] + w3 * c[2]
                            if zz > zbuf[py_][px_]:
                                tx = int(max(0, min(ATLAS - 1, w1 * ua[0] + w2 * ub[0] + w3 * uc[0])))
                                ty = int(max(0, min(ATLAS - 1, w1 * ua[1] + w2 * ub[1] + w3 * uc[1])))
                                col = apx[tx, ty]
                                if col[3] < 10:
                                    continue
                                zbuf[py_][px_] = zz
                                px[px_, py_] = (
                                    min(255, int(col[0] * shade)),
                                    min(255, int(col[1] * shade)),
                                    min(255, int(col[2] * shade)),
                                    255,
                                )
        return img

    v1 = render_view(-38, 22)   # front 3/4
    v2 = render_view(142, 22)   # rear 3/4
    v3 = render_view(-90, 8)    # side profile
    sheet = Image.new("RGBA", (v1.width * 3, v1.height), (16, 18, 26, 255))
    sheet.paste(v1, (0, 0))
    sheet.paste(v2, (v1.width, 0))
    sheet.paste(v3, (v1.width * 2, 0))
    draw = ImageDraw.Draw(sheet)
    draw.text((12, 10), "FRONT 3/4", fill=(220, 226, 236, 255))
    draw.text((v1.width + 12, 10), "REAR 3/4", fill=(220, 226, 236, 255))
    draw.text((v1.width * 2 + 12, 10), "SIDE PROFILE", fill=(220, 226, 236, 255))
    sheet.save(out_path)


def emit_java(parts: List[Part], java_path: str):
    lines = [
        "package ru.galacticube.content.vehicle.client;",
        "",
        "import net.minecraft.client.model.Dilation;",
        "import net.minecraft.client.model.ModelData;",
        "import net.minecraft.client.model.ModelPart;",
        "import net.minecraft.client.model.ModelPartBuilder;",
        "import net.minecraft.client.model.ModelPartData;",
        "import net.minecraft.client.model.ModelTransform;",
        "import net.minecraft.client.model.TexturedModelData;",
        "import net.minecraft.client.render.VertexConsumer;",
        "import net.minecraft.client.render.entity.model.EntityModel;",
        "import net.minecraft.client.render.entity.model.EntityModelLayer;",
        "import net.minecraft.client.util.math.MatrixStack;",
        "import ru.galacticube.GalacticubeMod;",
        "import ru.galacticube.content.vehicle.PlanetaryRoverEntity;",
        "",
        "/**",
        " * Galacticube Planetary Rover — detailed 2-seat exploration buggy.",
        " * Standard Y-down Minecraft model coordinates (ground = y 24, nose = -Z).",
        " * Generated with exact non-overlapping box-UV atlas (256x256).",
        " */",
        "public class PlanetaryRoverModel extends EntityModel<PlanetaryRoverEntity> {",
        "\tpublic static final EntityModelLayer LAYER = new EntityModelLayer(GalacticubeMod.id(\"planetary_rover\"), \"main\");",
        "",
        "\tprivate final ModelPart root;",
        "\tprivate final ModelPart wFlSteer;",
        "\tprivate final ModelPart wFrSteer;",
        "\tprivate final ModelPart wFlSpin;",
        "\tprivate final ModelPart wFrSpin;",
        "\tprivate final ModelPart wBlSpin;",
        "\tprivate final ModelPart wBrSpin;",
        "\tprivate final ModelPart steeringWheel;",
        "\tprivate final ModelPart radarDish;",
        "",
        "\tpublic PlanetaryRoverModel(ModelPart root) {",
        "\t\tthis.root = root.getChild(\"root\");",
        "\t\tthis.wFlSteer = this.root.getChild(\"w_fl_steer\");",
        "\t\tthis.wFrSteer = this.root.getChild(\"w_fr_steer\");",
        "\t\tthis.wFlSpin = this.wFlSteer.getChild(\"w_fl_spin\");",
        "\t\tthis.wFrSpin = this.wFrSteer.getChild(\"w_fr_spin\");",
        "\t\tthis.wBlSpin = this.root.getChild(\"w_bl_spin\");",
        "\t\tthis.wBrSpin = this.root.getChild(\"w_br_spin\");",
        "\t\tthis.steeringWheel = this.root.getChild(\"steering_wheel\");",
        "\t\tthis.radarDish = this.root.getChild(\"radar_dish\");",
        "\t}",
        "",
        "\tpublic static TexturedModelData getTexturedModelData() {",
        "\t\tModelData data = new ModelData();",
        "\t\tModelPartData root = data.getRoot().addChild(\"root\", ModelPartBuilder.create(), ModelTransform.NONE);",
        "",
    ]

    # Track variable names for parents
    var_names = {"root": "root"}
    for p in parts:
        parent_var = var_names[p.parent]
        vname = "p_" + p.name
        var_names[p.name] = vname
        b = ["ModelPartBuilder.create()"]
        for c in p.cubes:
            b.append(
                f".uv({c.u}, {c.v}).cuboid({c.ox:.2f}f, {c.oy:.2f}f, {c.oz:.2f}f, "
                f"{c.w:.2f}f, {c.h:.2f}f, {c.d:.2f}f, new Dilation({c.dilation:.2f}f))"
            )
        if p.rx == 0 and p.ry == 0 and p.rz == 0:
            if p.px == 0 and p.py == 0 and p.pz == 0:
                tf = "ModelTransform.NONE"
            else:
                tf = f"ModelTransform.pivot({p.px:.2f}f, {p.py:.2f}f, {p.pz:.2f}f)"
        else:
            tf = f"ModelTransform.of({p.px:.2f}f, {p.py:.2f}f, {p.pz:.2f}f, {p.rx:.4f}f, {p.ry:.4f}f, {p.rz:.4f}f)"
        need_var = any(other.parent == p.name for other in parts)
        prefix = f"\t\tModelPartData {vname} = " if need_var else "\t\t"
        lines.append(f"{prefix}{parent_var}.addChild(\"{p.name}\", {''.join(b)}, {tf});")

    lines.extend([
        "",
        f"\t\treturn TexturedModelData.of(data, {ATLAS}, {ATLAS});",
        "\t}",
        "",
        "\t@Override",
        "\tpublic void setAngles(PlanetaryRoverEntity entity, float limbAngle, float limbDistance,",
        "\t\t\t\t\t\t  float animationProgress, float headYaw, float headPitch) {",
        "\t\tfloat spin = entity.getWheelAngle(animationProgress);",
        "\t\twFlSpin.pitch = spin;",
        "\t\twFrSpin.pitch = spin;",
        "\t\twBlSpin.pitch = spin;",
        "\t\twBrSpin.pitch = spin;",
        "\t\tfloat steer = entity.getSteerAngle(animationProgress);",
        "\t\twFlSteer.yaw = -steer;",
        "\t\twFrSteer.yaw = -steer;",
        "\t\tsteeringWheel.roll = -steer * 2.0f;",
        "\t\tradarDish.yaw = 0.35f + (float) Math.sin((entity.age + animationProgress) * 0.04f) * 0.55f;",
        "\t}",
        "",
        "\t@Override",
        "\tpublic void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,",
        "\t\t\t\t\t   float red, float green, float blue, float alpha) {",
        "\t\troot.render(matrices, vertices, light, overlay, red, green, blue, alpha);",
        "\t}",
        "}",
        "",
    ])
    with open(java_path, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(lines))
    print(f"Wrote Java model: {java_path} ({len(parts)} parts)")


if __name__ == "__main__":
    # Ad Astra reference preview (kept for comparison; not shipped in-game)
    adastra, parts = build_model(house_style=False)
    adastra.save(r"d:\Galacticube\texture_drafts\rover\planetary_rover_adastra.png")
    adastra.resize((512, 512), Image.NEAREST).save(r"d:\Galacticube\texture_drafts\rover\_atlas_preview.png")
    render_preview(adastra, parts, r"d:\Galacticube\texture_drafts\rover\_3d_preview.png")
    emit_java(parts, r"d:\Galacticube\src\client\java\ru\galacticube\content\vehicle\client\PlanetaryRoverModel.java")

    # Galacticube house style — shipped atlas
    house_atlas, house_parts = build_model(house_style=True)
    house_path = r"d:\Galacticube\texture_drafts\rover\planetary_rover_house.png"
    ship_path = r"d:\Galacticube\src\main\resources\assets\galacticube\textures\entity\vehicle\planetary_rover.png"
    house_atlas.save(house_path)
    house_atlas.save(r"d:\Galacticube\texture_drafts\rover\planetary_rover.png")
    house_atlas.save(ship_path)
    house_atlas.resize((512, 512), Image.NEAREST).save(r"d:\Galacticube\texture_drafts\rover\_atlas_preview_house.png")
    render_preview(house_atlas, house_parts, r"d:\Galacticube\texture_drafts\rover\_3d_preview_house.png")
    print("Done (shipped house-style atlas + Ad Astra reference preview).")

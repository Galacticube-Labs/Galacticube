package ru.galacticube.worldgen.structure;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCEntities;
import ru.galacticube.content.ProximaContent;
import ru.galacticube.worldgen.structure.dungeon.DungeonHelper;

/**
 * Building toolkit shared by all 2.1 sites (Proxima + Alpha Centauri outposts).
 * Every write is clipped to the current chunk box, coordinates are relative to the
 * levelled origin (y = 0 is the pad floor).
 */
public final class SiteKit {
	/** World palette. */
	public record Style(BlockState stone, BlockState dust, BlockState brick, BlockState accent, BlockState glow) {}

	public static final Style PROXIMA_B = new Style(
			ProximaContent.PROXIMA_B_STONE.getDefaultState(), ProximaContent.PROXIMA_B_DUST.getDefaultState(),
			ProximaContent.PROXIMA_B_BRICKS.getDefaultState(), ProximaContent.PROXIMA_B_ANOMALY.getDefaultState(),
			ProximaContent.PROXIMA_B_ANOMALY.getDefaultState());
	public static final Style PROXIMA_D = new Style(
			ProximaContent.PROXIMA_D_STONE.getDefaultState(), ProximaContent.PROXIMA_D_DUST.getDefaultState(),
			ProximaContent.PROXIMA_D_BRICKS.getDefaultState(), ProximaContent.PROXIMA_D_SLAG.getDefaultState(),
			ProximaContent.PROXIMA_D_SLAG.getDefaultState());
	public static final Style PROXIMA_C = new Style(
			ProximaContent.PROXIMA_C_STONE.getDefaultState(), ProximaContent.PROXIMA_C_DUST.getDefaultState(),
			ProximaContent.PROXIMA_C_BRICKS.getDefaultState(), ProximaContent.PROXIMA_C_DARK_ICE.getDefaultState(),
			Blocks.SEA_LANTERN.getDefaultState());

	public static Style centauri(String variant) {
		return switch (variant) {
			case "a_b" -> new Style(GCBlocks.ALPHA_CENTAURI_A_B_STONE.getDefaultState(), GCBlocks.ALPHA_CENTAURI_A_B_DUST.getDefaultState(),
					GCBlocks.ROCKET_DARK.getDefaultState(), ProximaContent.AC_A_B_VERDANT_VEIN.getDefaultState(), Blocks.SEA_LANTERN.getDefaultState());
			case "a_c" -> new Style(GCBlocks.ALPHA_CENTAURI_A_C_STONE.getDefaultState(), GCBlocks.ALPHA_CENTAURI_A_C_DUST.getDefaultState(),
					GCBlocks.ROCKET_DARK.getDefaultState(), ProximaContent.AC_A_C_SOLAR_VEIN.getDefaultState(), Blocks.GLOWSTONE.getDefaultState());
			case "a_d" -> new Style(GCBlocks.ALPHA_CENTAURI_A_D_STONE.getDefaultState(), GCBlocks.ALPHA_CENTAURI_A_D_DUST.getDefaultState(),
					GCBlocks.ROCKET_DARK.getDefaultState(), ProximaContent.AC_A_D_FROST_VEIN.getDefaultState(), Blocks.SEA_LANTERN.getDefaultState());
			case "b_b" -> new Style(GCBlocks.ALPHA_CENTAURI_B_B_STONE.getDefaultState(), GCBlocks.ALPHA_CENTAURI_B_B_DUST.getDefaultState(),
					GCBlocks.ROCKET_DARK.getDefaultState(), ProximaContent.AC_B_B_OXIDE_VEIN.getDefaultState(), Blocks.SEA_LANTERN.getDefaultState());
			default -> new Style(GCBlocks.ALPHA_CENTAURI_B_C_STONE.getDefaultState(), GCBlocks.ALPHA_CENTAURI_B_C_DUST.getDefaultState(),
					GCBlocks.ROCKET_DARK.getDefaultState(), ProximaContent.AC_B_C_SCORCHED_VEIN.getDefaultState(), Blocks.GLOWSTONE.getDefaultState());
		};
	}

	public static final BlockState AIR = Blocks.AIR.getDefaultState();
	public static final BlockState METAL = GCBlocks.ROCKET_METAL.getDefaultState();
	public static final BlockState PANEL = GCBlocks.ROCKET_PANEL.getDefaultState();
	public static final BlockState DARK = GCBlocks.ROCKET_DARK.getDefaultState();
	public static final BlockState RED = GCBlocks.ROCKET_RED.getDefaultState();
	public static final BlockState GLASS = GCBlocks.SPACE_GLASS.getDefaultState();
	public static final BlockState CONSOLE = GCBlocks.WORKER_CONSOLE.getDefaultState();
	public static final BlockState CRATE = GCBlocks.WORKER_CRATE.getDefaultState();

	public final StructureWorldAccess w;
	public final BlockBox bb;
	public final BlockPos o;
	public final Random r;
	public final Style s;

	public SiteKit(StructureWorldAccess w, BlockBox bb, BlockPos o, Random r, Style s) {
		this.w = w;
		this.bb = bb;
		this.o = o;
		this.r = r;
		this.s = s;
	}

	// ------------------------------------------------------------------ primitives

	public void set(int x, int y, int z, BlockState st) {
		DungeonHelper.set(w, bb, o, x, y, z, st);
	}

	public void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState st) {
		DungeonHelper.fillBox(w, bb, o, x1, y1, z1, x2, y2, z2, st);
	}

	public void clear(int x1, int y1, int z1, int x2, int y2, int z2) {
		DungeonHelper.clearBox(w, bb, o, x1, y1, z1, x2, y2, z2);
	}

	/** Deterministic 0..1 value for a relative coordinate (stable across chunk borders). */
	public float rnd(int x, int y, int z) {
		int h = (o.getX() + x) * 374761393 + (o.getY() + y) * 668265263 + (o.getZ() + z) * 1274126177;
		h = (h ^ (h >>> 13)) * 1442695041;
		h ^= h >>> 16;
		return (h & 0xFFFFFF) / 16777216f;
	}

	/** Metal with panel / dark variation. */
	public BlockState metal(int x, int y, int z) {
		float f = rnd(x, y, z);
		if (f < 0.2f) return PANEL;
		if (f < 0.36f) return DARK;
		return METAL;
	}

	/** Brick with a little stone variation. */
	public BlockState brick(int x, int y, int z) {
		return rnd(x, y, z) < 0.14f ? s.stone() : s.brick();
	}

	public void chest(int x, int y, int z, String loot) {
		DungeonHelper.placeChest(w, bb, o, r, x, y, z, GalacticubeMod.id("chests/" + loot));
	}

	public void worker(int x, int y, int z) {
		DungeonHelper.spawnEntity(w, bb, o, r, x, y, z, GCEntities.SPACE_WORKER);
	}

	public void entity(int x, int y, int z, EntityType<?> type) {
		DungeonHelper.spawnEntity(w, bb, o, r, x, y, z, type);
	}

	// ------------------------------------------------------------------ composites

	/**
	 * Levelled circular pad: clears {@code clearH} above, lays a mosaic floor at y=0,
	 * buries support below and feathers the edge with dust.
	 */
	public void pad(int radius, int clearH, boolean mosaic) {
		int ext = radius + 3;
		for (int x = -ext; x <= ext; x++) {
			for (int z = -ext; z <= ext; z++) {
				double d = Math.sqrt(x * x + z * z);
				if (d > ext) continue;
				BlockState floor;
				int clear;
				if (d <= radius) {
					clear = clearH;
					float f = rnd(x, 0, z);
					if (d > radius - 1.5) floor = s.brick();
					else if (!mosaic) floor = f < 0.5f ? s.dust() : s.stone();
					else if (((Math.abs(x) + Math.abs(z)) % 6) == 0) floor = s.brick();
					else floor = f < 0.55f ? s.dust() : (f < 0.85f ? s.stone() : s.brick());
				} else {
					clear = 3;
					floor = rnd(x, 0, z) < 0.5f ? s.dust() : s.stone();
				}
				set(x, 0, z, floor);
				clear(x, 1, z, x, clear, z);
				DungeonHelper.fillSupport(w, bb, o, x, 0, z, s.stone(), 40);
			}
		}
	}

	/** Solid floor slab (metal checker) inside a rectangle at {@code y}. */
	public void floor(int x1, int z1, int x2, int z2, int y) {
		for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
			for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
				set(x, y, z, ((x + z) & 1) == 0 ? DARK : METAL);
			}
		}
	}

	/** Hollow room: walls via {@code wallFn}, optional roof, interior cleared. */
	public void room(int x1, int y1, int z1, int x2, int y2, int z2, boolean roof, boolean metalWalls) {
		for (int y = y1; y <= y2; y++) {
			for (int x = x1; x <= x2; x++) {
				for (int z = z1; z <= z2; z++) {
					boolean edge = x == x1 || x == x2 || z == z1 || z == z2;
					boolean top = y == y2 && roof;
					if (top) set(x, y, z, metal(x, y, z));
					else if (edge) set(x, y, z, metalWalls ? metal(x, y, z) : brick(x, y, z));
					else set(x, y, z, AIR);
				}
			}
		}
	}

	/** Windows (space glass) on a wall row. */
	public void windowsX(int x1, int x2, int y, int z) {
		for (int x = x1; x <= x2; x++) set(x, y, z, GLASS);
	}

	public void windowsZ(int z1, int z2, int y, int x) {
		for (int z = z1; z <= z2; z++) set(x, y, z, GLASS);
	}

	/** Hemispherical dome shell with periodic windows. Interior is cleared. */
	public void dome(int cx, int cy, int cz, int radius, BlockState shell, BlockState window) {
		double inner = (radius - 0.95) * (radius - 0.95);
		double outer = (radius + 0.5) * (radius + 0.5);
		for (int x = -radius; x <= radius; x++) {
			for (int y = 0; y <= radius; y++) {
				for (int z = -radius; z <= radius; z++) {
					double d2 = x * x + y * y + z * z;
					if (d2 > outer) continue;
					if (d2 < inner) {
						if (y >= 1) set(cx + x, cy + y, cz + z, AIR);
					} else {
						boolean win = y >= 2 && y <= radius - 2 && ((x + z + y * 2) & 3) == 0;
						set(cx + x, cy + y, cz + z, win ? window : shell);
					}
				}
			}
		}
	}

	public void pillar(int x, int y, int z, int h, BlockState st) {
		fill(x, y, z, x, y + h - 1, z, st);
	}

	/** Antenna mast with cross-braces and a rod. */
	public void mast(int x, int z, int h) {
		for (int y = 1; y <= h; y++) {
			set(x, y, z, RED);
			if (y % 3 == 0 && y < h) {
				set(x - 1, y, z, metal(x - 1, y, z));
				set(x + 1, y, z, metal(x + 1, y, z));
				set(x, y, z - 1, metal(x, y, z - 1));
				set(x, y, z + 1, metal(x, y, z + 1));
			}
		}
		set(x, h + 1, z, Blocks.LIGHTNING_ROD.getDefaultState());
	}

	/** Raised solar array (posts + dark panels with glass top). */
	public void solar(int x1, int z1, int x2, int z2, int y) {
		for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
			for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
				if (((x - x1) % 3 == 0) && ((z - z1) % 3 == 0)) {
					for (int yy = 1; yy < y; yy++) set(x, yy, z, METAL);
				}
				set(x, y, z, DARK);
				set(x, y + 1, z, ((x + z) & 1) == 0 ? GLASS : PANEL);
			}
		}
	}

	/** Parabolic dish on top of a mast. */
	public void dish(int cx, int cy, int cz, int radius) {
		for (int x = -radius; x <= radius; x++) {
			for (int z = -radius; z <= radius; z++) {
				double d = Math.sqrt(x * x + z * z);
				if (d > radius + 0.3) continue;
				int lift = (int) Math.round(d * d / (radius * 1.8));
				set(cx + x, cy + lift, cz + z, d < 1 ? DARK : PANEL);
			}
		}
		fill(cx, cy + 1, cz, cx, cy + 3, cz, RED);
		set(cx, cy + 4, cz, s.glow());
	}

	/** Stepped ziggurat (solid), centred, {@code steps} layers of brick shrinking by 1 each side. */
	public void ziggurat(int cx, int cz, int half, int steps) {
		for (int i = 0; i < steps; i++) {
			int h = half - i * 2;
			if (h < 1) break;
			fill(cx - h, 1 + i, cz - h, cx + h, 1 + i, cz + h, brick(i, i, i));
		}
	}

	/** Jagged crystal / pillar spire made of {@code st} (cap = glow). */
	public void spire(int x, int z, int h, BlockState st, BlockState cap) {
		for (int y = 1; y <= h; y++) set(x, y, z, y == h ? cap : st);
		if (h >= 4) {
			set(x + 1, 1, z, st);
			set(x - 1, 1, z, st);
			set(x, 1, z + 1, st);
			set(x, 1, z - 1, st);
			set(x + 1, 2, z, st);
			set(x, 2, z - 1, st);
		}
	}
}

package ru.galacticube.worldgen.structure;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.util.math.Direction;
import ru.galacticube.content.ProximaContent;

import static ru.galacticube.worldgen.structure.SiteKit.*;

/**
 * Blueprints for every 2.1 site. One {@link SiteStructure} type dispatches here by site id.
 */
public final class SiteBuilders {
	private SiteBuilders() {}

	private static final BlockState ICE = ProximaContent.PROXIMA_C_ICE.getDefaultState();
	private static final BlockState BOOKS = Blocks.BOOKSHELF.getDefaultState();

	public static boolean isKnown(String site) {
		return switch (site) {
			case "proxima_research_station", "proxima_anomaly_ruin", "proxima_radiation_shelter",
					"proxima_scout_probe", "proxima_ice_outpost", "proxima_dark_archive",
					"centauri_outpost_a_b", "centauri_outpost_a_c", "centauri_outpost_a_d",
					"centauri_outpost_b_b", "centauri_outpost_b_c",
					"centauri_ruin_a_b", "centauri_ruin_a_c", "centauri_ruin_a_d",
					"centauri_ruin_b_b", "centauri_ruin_b_c" -> true;
			default -> false;
		};
	}

	private static String centauriVariant(String site) {
		// centauri_outpost_a_b / centauri_ruin_a_b → a_b
		String[] p = site.split("_");
		if (p.length >= 4) return p[p.length - 2] + "_" + p[p.length - 1];
		return "a_b";
	}

	public static Style styleFor(String site) {
		return switch (site) {
			case "proxima_research_station", "proxima_anomaly_ruin" -> PROXIMA_B;
			case "proxima_radiation_shelter", "proxima_scout_probe" -> PROXIMA_D;
			case "proxima_ice_outpost", "proxima_dark_archive" -> PROXIMA_C;
			default -> centauri(centauriVariant(site));
		};
	}

	/** Horizontal half-extent of the piece bounding box. */
	public static int radius(String site) {
		return switch (site) {
			case "proxima_research_station" -> 24;
			case "proxima_anomaly_ruin" -> 20;
			case "proxima_radiation_shelter" -> 20;
			case "proxima_scout_probe" -> 14;
			case "proxima_ice_outpost", "proxima_dark_archive" -> 22;
			case "centauri_ruin_a_b", "centauri_ruin_a_c", "centauri_ruin_a_d",
					"centauri_ruin_b_b", "centauri_ruin_b_c" -> 16;
			default -> 17;
		};
	}

	/** Height above the floor reserved by the piece bounding box. */
	public static int height(String site) {
		return switch (site) {
			case "proxima_research_station" -> 28;
			case "proxima_ice_outpost" -> 26;
			case "proxima_dark_archive", "proxima_anomaly_ruin" -> 20;
			case "centauri_ruin_a_b", "centauri_ruin_a_c", "centauri_ruin_a_d",
					"centauri_ruin_b_b", "centauri_ruin_b_c" -> 16;
			default -> 18;
		};
	}

	public static void build(String site, SiteKit k) {
		switch (site) {
			case "proxima_research_station" -> researchStation(k);
			case "proxima_anomaly_ruin" -> anomalyRuin(k);
			case "proxima_radiation_shelter" -> radiationShelter(k);
			case "proxima_scout_probe" -> scoutProbe(k);
			case "proxima_ice_outpost" -> iceOutpost(k);
			case "proxima_dark_archive" -> darkArchive(k);
			case "centauri_ruin_a_b", "centauri_ruin_a_c", "centauri_ruin_a_d",
					"centauri_ruin_b_b", "centauri_ruin_b_c" -> centauriRuin(k, centauriVariant(site));
			default -> centauriOutpost(k, centauriVariant(site));
		}
	}

	private static BlockState ladder(Direction facing) {
		return Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, facing);
	}

	// ====================================================================== Proxima b

	/** Domed research station with lab wing, dish, solar field, flare cellar and anomaly vault. */
	private static void researchStation(SiteKit k) {
		Style s = k.s;
		k.pad(21, 28, true);

		// ---- central dome (r=8)
		k.dome(0, 0, 0, 8, s.brick(), GLASS);
		for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
			if (x * x + z * z <= 56) k.set(x, 0, z, ((x + z) & 1) == 0 ? DARK : METAL);
		}
		k.clear(-1, 1, -9, 1, 3, -6);               // south door
		k.fill(-2, 1, -8, -2, 4, -8, METAL);
		k.fill(2, 1, -8, 2, 4, -8, METAL);
		k.fill(-1, 4, -8, 1, 4, -8, RED);
		k.clear(-9, 1, -1, -7, 3, 1);                // west corridor opening
		// holo-table + lights
		k.fill(-1, 1, -1, 1, 1, 1, DARK);
		k.set(0, 2, 0, s.glow());
		k.set(-4, 6, 0, Blocks.SEA_LANTERN.getDefaultState());
		k.set(4, 6, 0, Blocks.SEA_LANTERN.getDefaultState());
		k.set(0, 6, 4, Blocks.SEA_LANTERN.getDefaultState());
		k.set(0, 6, -4, Blocks.SEA_LANTERN.getDefaultState());
		k.set(-3, 1, 4, CONSOLE);
		k.set(3, 1, 4, CONSOLE);
		k.set(-2, 1, 4, Blocks.DAYLIGHT_DETECTOR.getDefaultState());
		k.set(0, 1, 6, CRATE);
		k.set(-5, 1, -3, CRATE);
		k.set(5, 1, -3, CRATE);
		k.chest(5, 1, 2, "proxima_research_station");
		k.chest(-5, 1, 2, "proxima_research_station");

		// ---- lab wing (west)
		k.room(-19, 1, -5, -11, 5, 4, true, false);
		k.windowsX(-17, -13, 3, -5);
		k.windowsX(-17, -13, 3, 4);
		for (int x = -10; x <= -8; x++) {                    // corridor shell
			k.fill(x, 1, -2, x, 3, -2, k.metal(x, 1, -2));
			k.fill(x, 1, 2, x, 3, 2, k.metal(x, 1, 2));
			k.fill(x, 4, -2, x, 4, 2, k.metal(x, 4, 0));
			k.clear(x, 1, -1, x, 3, 1);
		}
		k.clear(-11, 1, -1, -11, 3, 1);
		k.floor(-18, -4, -12, 3, 0);
		k.set(-17, 1, -4, CONSOLE);
		k.set(-15, 1, -4, CONSOLE);
		k.set(-18, 1, 3, Blocks.BLAST_FURNACE.getDefaultState());
		k.set(-13, 1, 3, CRATE);
		k.set(-14, 1, 3, CRATE);
		k.set(-16, 1, 2, s.accent());
		k.set(-12, 4, -4, Blocks.SEA_LANTERN.getDefaultState());
		k.set(-17, 4, 2, Blocks.SEA_LANTERN.getDefaultState());
		k.chest(-12, 1, -4, "proxima_research_station");
		k.chest(-17, 1, 2, "proxima_research_station");

		// ---- dish (east) + solar field (north)
		k.mast(16, 0, 10);
		k.dish(16, 11, 0, 4);
		k.solar(-10, 12, 10, 17, 2);

		// ---- flare cellar: roofed bunker with open front
		k.room(9, 1, -10, 16, 5, -4, true, false);
		k.clear(9, 1, -8, 9, 3, -6);
		k.set(15, 1, -9, CRATE);
		k.set(15, 1, -5, CRATE);
		k.set(12, 4, -7, Blocks.SEA_LANTERN.getDefaultState());
		k.chest(15, 1, -7, "proxima_research_station");

		// ---- anomaly vault (underground)
		k.fill(10, -9, 2, 16, -1, 8, s.stone());
		k.clear(11, -8, 3, 15, -5, 7);
		k.clear(13, -4, 3, 13, -1, 3);
		for (int y = -8; y <= 0; y++) k.set(13, y, 3, ladder(Direction.SOUTH));
		for (int y = -4; y <= -1; y++) k.set(13, y, 2, s.brick());
		k.set(11, -8, 3, s.accent());
		k.set(15, -8, 3, s.accent());
		k.set(11, -8, 7, s.accent());
		k.set(15, -8, 7, s.accent());
		k.chest(12, -8, 7, "proxima_anomaly_ruin");
		k.chest(14, -8, 7, "proxima_research_station");

		k.worker(-4, 1, 0);
		k.worker(-14, 1, 0);
	}

	/** Ring of broken pillars around an anomaly altar. */
	private static void anomalyRuin(SiteKit k) {
		Style s = k.s;
		k.pad(17, 20, false);
		for (int x = -15; x <= 15; x++) {
			for (int z = -15; z <= 15; z++) {
				double d = Math.sqrt(x * x + z * z);
				if (d > 14) continue;
				boolean spoke = (x == 0 || z == 0 || Math.abs(x) == Math.abs(z)) && d > 3 && d < 9;
				if (d < 3) k.set(x, 0, z, s.stone());
				else if (d >= 9 && d < 10) k.set(x, 0, z, s.accent());
				else if (spoke || d < 14) k.set(x, 0, z, spoke ? s.accent() : k.brick(x, 0, z));
			}
		}
		// pillar ring
		for (int i = 0; i < 12; i++) {
			double a = Math.toRadians(i * 30.0);
			int px = (int) Math.round(Math.cos(a) * 12);
			int pz = (int) Math.round(Math.sin(a) * 12);
			float f = k.rnd(px, 3, pz);
			int h = f < 0.35f ? 2 + (int) (f * 8) : 5 + (int) (f * 4);
			k.fill(px, 1, pz, px, h, pz, s.brick());
			k.fill(px - 1, 1, pz, px + 1, 1, pz, s.stone());
			k.fill(px, 1, pz - 1, px, 1, pz + 1, s.stone());
			if (h >= 5) k.set(px, h + 1, pz, s.accent());
			// broken wall arc to the next pillar
			double a2 = Math.toRadians((i + 1) * 30.0);
			for (int j = 1; j <= 3; j++) {
				double aa = a + (a2 - a) * j / 4.0;
				int wx = (int) Math.round(Math.cos(aa) * 12);
				int wz = (int) Math.round(Math.sin(aa) * 12);
				if (k.rnd(wx, 7, wz) < 0.5f) {
					int wh = 1 + (int) (k.rnd(wx, 8, wz) * 2.5f);
					k.fill(wx, 1, wz, wx, wh, wz, k.brick(wx, 1, wz));
				}
			}
		}
		// altar
		k.fill(-2, 1, -2, 2, 1, 2, s.brick());
		k.fill(-1, 2, -1, 1, 2, 1, s.stone());
		k.set(0, 3, 0, s.accent());
		for (int y = 4; y <= 9; y++) k.set(0, y, 0, y == 9 ? s.glow() : s.accent());
		k.set(2, 2, 0, s.accent());
		k.set(-2, 2, 0, s.accent());
		k.set(0, 2, 2, s.accent());
		k.set(0, 2, -2, s.accent());
		k.chest(3, 1, 3, "proxima_anomaly_ruin");
		k.chest(-3, 1, -3, "proxima_anomaly_ruin");
		// rubble + crystals
		for (int x = -16; x <= 16; x++) for (int z = -16; z <= 16; z++) {
			if (x * x + z * z < 280 && k.rnd(x, 11, z) < 0.035f) {
				k.set(x, 1, z, k.rnd(x, 12, z) < 0.5f ? s.brick() : s.stone());
			}
		}
		k.spire(15, 0, 6, s.accent(), s.glow());
		k.spire(-15, 1, 4, s.accent(), s.glow());
		k.spire(0, 15, 7, s.accent(), s.glow());
		k.spire(1, -15, 5, s.accent(), s.glow());
	}

	// ====================================================================== Proxima d

	/** Half-buried radiation bunker with generator hall, quarters and airlock. */
	private static void radiationShelter(SiteKit k) {
		Style s = k.s;
		k.pad(16, 18, true);
		// slag scorch marks
		for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) {
			if (x * x + z * z < 200 && k.rnd(x, 21, z) < 0.04f) k.set(x, 0, z, s.accent());
		}
		// berm
		for (int x = -13; x <= 13; x++) {
			for (int z = -9; z <= 9; z++) {
				boolean inside = Math.abs(x) <= 10 && Math.abs(z) <= 6;
				if (inside) continue;
				double d = Math.sqrt(Math.pow(Math.max(0, Math.abs(x) - 10), 2) + Math.pow(Math.max(0, Math.abs(z) - 6), 2));
				int h = (int) Math.round(3.4 - d);
				for (int y = 1; y <= h; y++) k.set(x, y, z, y == h ? s.dust() : s.stone());
			}
		}
		// hull
		k.room(-9, 1, -5, 9, 5, 5, true, true);
		k.fill(-9, 6, -5, 9, 6, 5, DARK);
		k.windowsX(-7, -5, 4, -5);
		k.windowsX(-7, -5, 4, 5);
		k.windowsX(1, 3, 4, -5);
		k.windowsX(1, 3, 4, 5);
		// partitions
		k.fill(-3, 1, -4, -3, 4, 4, METAL);
		k.clear(-3, 1, 0, -3, 2, 1);
		k.fill(4, 1, -4, 4, 4, 4, METAL);
		k.clear(4, 1, 0, 4, 2, 0);
		k.clear(9, 1, -1, 9, 2, 1);                  // outer door
		// generator hall
		k.set(-7, 1, -3, Blocks.BLAST_FURNACE.getDefaultState());
		k.set(-7, 1, 3, Blocks.BLAST_FURNACE.getDefaultState());
		k.set(-6, 1, 0, s.accent());
		k.set(-6, 2, 0, s.glow());
		k.set(-5, 1, 0, DARK);
		k.set(-8, 1, 0, CRATE);
		k.chest(-8, 1, 2, "proxima_radiation_shelter");
		k.set(-6, 4, -3, Blocks.SEA_LANTERN.getDefaultState());
		// quarters
		for (int x = -1; x <= 2; x++) {
			k.set(x, 1, -4, CRATE);
			k.set(x, 1, 4, CRATE);
		}
		k.set(0, 4, 0, Blocks.SEA_LANTERN.getDefaultState());
		k.set(1, 1, 0, CONSOLE);
		k.chest(2, 1, -3, "proxima_radiation_shelter");
		// airlock
		k.set(8, 1, 3, CRATE);
		k.set(8, 1, -3, CRATE);
		k.chest(7, 1, 3, "proxima_radiation_shelter");
		k.set(7, 4, 0, Blocks.SEA_LANTERN.getDefaultState());
		// roof radiators + vents
		k.fill(-6, 7, -3, 6, 7, 3, PANEL);
		for (int x = -6; x <= 6; x += 3) for (int z = -3; z <= 3; z += 3) k.set(x, 6, z, METAL);
		k.set(-9, 7, -5, s.accent());
		k.set(9, 7, 5, s.accent());
		// ramp through the berm
		k.clear(10, 1, -1, 14, 4, 1);
		for (int x = 10; x <= 14; x++) k.fill(x, 0, -1, x, 0, 1, k.brick(x, 0, 0));
		k.worker(0, 1, 2);
	}

	/** Crashed scout probe lying on a scorched impact ring. */
	private static void scoutProbe(SiteKit k) {
		Style s = k.s;
		k.pad(11, 16, false);
		for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) {
			double d = Math.sqrt(x * x + z * z);
			if (d >= 5 && d < 11 && k.rnd(x, 31, z) < 0.45f) k.set(x, 0, z, s.accent());
		}
		// tilted capsule (axis along x)
		for (int x = -6; x <= 8; x++) {
			int cy = 3 + (x + 6) / 4;
			int rad2 = x > 6 ? (x == 7 ? 3 : 1) : 4;
			for (int dy = -2; dy <= 2; dy++) {
				for (int dz = -2; dz <= 2; dz++) {
					int d2 = dy * dy + dz * dz;
					if (d2 > rad2) continue;
					boolean inner = d2 < rad2 - 1 && x <= 6;
					boolean window = d2 == rad2 && dy == 1 && dz == 0 && (x == -2 || x == 2);
					if (inner) k.set(x, cy + dy, dz, AIR);
					else k.set(x, cy + dy, dz, window ? GLASS : k.metal(x, cy + dy, dz));
				}
			}
			if (x == 3 || x == 6 || x == -5) k.fill(x, 1, 0, x, cy - 3, 0, METAL);
			if (x % 4 == 0) k.set(x, cy + 3, 0, RED);
		}
		k.set(0, 3, 0, CONSOLE);
		k.chest(1, 3, 0, "proxima_scout_probe");
		k.chest(-3, 2, 0, "proxima_scout_probe");
		// broken antenna on the ground
		for (int z = 4; z <= 11; z++) k.set(-2, 1, z, RED);
		k.set(-2, 1, 12, PANEL);
		k.set(-3, 1, 12, PANEL);
		// detached solar wing
		k.fill(-10, 1, -9, -5, 1, -7, PANEL);
		k.fill(-9, 2, -8, -6, 2, -8, GLASS);
		// debris
		for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
			if (k.rnd(x, 41, z) < 0.05f && x * x + z * z < 100) k.set(x, 1, z, k.metal(x, 1, z));
		}
		k.set(7, 1, 4, s.accent());
		k.set(8, 1, -4, s.accent());
	}

	// ====================================================================== Proxima c

	/** Ice-domed outpost with tunnel entrance, fuel tank, generator shed and ice spikes. */
	private static void iceOutpost(SiteKit k) {
		Style s = k.s;
		k.pad(19, 24, false);
		// ice dome
		k.dome(0, 0, 0, 9, ICE, GLASS);
		for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) {
			if (x * x + z * z <= 72) k.set(x, 0, z, k.brick(x, 0, z));
		}
		k.set(0, 8, 0, ICE);
		k.set(0, 7, 0, s.glow());
		for (int[] p : new int[][]{{5, 5}, {-5, 5}, {5, -5}, {-5, -5}}) k.set(p[0], 5, p[1], s.glow());
		// tunnel (south)
		for (int z = -10; z >= -15; z--) {
			k.fill(-3, 1, z, -3, 3, z, ICE);
			k.fill(3, 1, z, 3, 3, z, ICE);
			k.fill(-3, 4, z, 3, 4, z, ICE);
			k.clear(-2, 1, z, 2, 3, z);
		}
		k.clear(-2, 1, -10, 2, 3, -8);
		k.set(0, 3, -12, s.glow());
		// interior
		k.set(-2, 1, 0, Blocks.BLAST_FURNACE.getDefaultState());
		k.set(2, 1, 0, Blocks.BLAST_FURNACE.getDefaultState());
		k.set(-5, 1, 3, CONSOLE);
		k.set(5, 1, 3, CONSOLE);
		k.set(0, 1, 5, CRATE);
		k.set(1, 1, 5, CRATE);
		k.set(-6, 1, -2, CRATE);
		k.chest(-5, 1, 4, "proxima_ice_outpost");
		k.chest(5, 1, 4, "proxima_ice_outpost");
		// fuel tank (east)
		for (int y = 1; y <= 9; y++) {
			for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
				int d2 = x * x + z * z;
				if (d2 > 10 || (d2 < 5 && y != 9 && y != 1)) continue;
				boolean band = y == 2 || y == 6;
				k.set(13 + x, y, z, band ? RED : (y == 9 ? PANEL : METAL));
			}
		}
		for (int x = 10; x <= 11; x++) k.set(x, 2, 0, DARK);
		k.set(13, 10, 0, RED);
		// generator shed (west-south)
		k.room(-17, 1, -8, -11, 4, -3, true, true);
		k.clear(-11, 1, -6, -11, 2, -5);
		k.set(-16, 1, -7, Blocks.BLAST_FURNACE.getDefaultState());
		k.set(-13, 1, -7, CRATE);
		k.set(-15, 3, -5, Blocks.SEA_LANTERN.getDefaultState());
		k.chest(-12, 1, -7, "proxima_ice_outpost");
		// antenna
		k.mast(-14, 12, 12);
		k.set(-14, 13, 12, s.glow());
		// ice spikes
		for (int i = 0; i < 10; i++) {
			double a = Math.toRadians(i * 36.0 + 10);
			int px = (int) Math.round(Math.cos(a) * 17);
			int pz = (int) Math.round(Math.sin(a) * 17);
			k.spire(px, pz, 4 + (int) (k.rnd(px, 5, pz) * 5), s.accent(), ICE);
		}
		k.set(-10, 1, -12, CRATE);
		k.set(-11, 1, -12, CRATE);
		k.set(-10, 2, -12, CRATE);
		k.worker(0, 1, 2);
		k.worker(-14, 1, -5);
	}

	/** Ziggurat entrance leading to a sunken archive hall of dark-ice pillars and bookshelves. */
	private static void darkArchive(SiteKit k) {
		Style s = k.s;
		k.pad(18, 20, false);
		// hall (underground)
		k.fill(-10, -8, -10, 10, -1, 10, s.stone());
		k.clear(-9, -7, -9, 9, -2, 9);
		for (int x = -9; x <= 9; x++) for (int z = -9; z <= 9; z++) {
			k.set(x, -8, z, ((x + z) & 1) == 0 ? s.brick() : s.stone());
			k.set(x, -1, z, s.brick());
		}
		// ziggurat on the surface
		k.ziggurat(0, 0, 8, 4);
		k.clear(0, 1, 0, 0, 4, 0);
		for (int[] p : new int[][]{{2, 2}, {-2, 2}, {2, -2}, {-2, -2}}) k.set(p[0], 5, p[1], s.glow());
		k.set(0, 5, 1, s.accent());
		// access shaft (ladder at z=0, wall support at z=1)
		k.clear(0, -1, 0, 0, 0, 0);
		for (int y = -7; y <= 4; y++) {
			k.set(0, y, 0, ladder(Direction.NORTH));
			if (y <= 0) k.set(0, y, 1, s.brick());
		}
		for (int y = -7; y <= -2; y++) {
			k.set(-1, y, 1, s.brick());
			k.set(1, y, 1, s.brick());
		}
		// pillars + lights
		for (int[] p : new int[][]{{5, 5}, {-5, 5}, {5, -5}, {-5, -5}}) {
			k.fill(p[0], -7, p[1], p[0], -3, p[1], s.accent());
			k.set(p[0], -2, p[1], s.glow());
		}
		for (int[] p : new int[][]{{3, 3}, {-3, 3}, {3, -3}, {-3, -3}}) k.set(p[0], -2, p[1], s.glow());
		// bookshelves
		for (int x = -8; x <= 8; x++) {
			if (x % 4 == 0) continue;
			k.fill(x, -7, -9, x, -5, -9, BOOKS);
			k.fill(x, -7, 9, x, -5, 9, BOOKS);
		}
		for (int z = -6; z <= 6; z++) {
			if (z % 4 == 0) continue;
			k.fill(-9, -7, z, -9, -5, z, BOOKS);
			k.fill(9, -7, z, 9, -5, z, BOOKS);
		}
		k.set(0, -7, -5, CONSOLE);
		k.set(-1, -7, -5, CRATE);
		k.chest(-7, -7, 0, "proxima_dark_archive");
		k.chest(7, -7, 0, "proxima_dark_archive");
		k.chest(0, -7, 7, "proxima_dark_archive");
	}

	// ====================================================================== Alpha Centauri

	/** Small outpost: dome habitat, solar array, mast and a showcase of the world's unique resource. */
	private static void centauriOutpost(SiteKit k, String v) {
		Style s = k.s;
		k.pad(13, 18, false);
		k.dome(0, 0, 0, 5, METAL, GLASS);
		for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
			if (x * x + z * z <= 20) k.set(x, 0, z, ((x + z) & 1) == 0 ? DARK : METAL);
		}
		k.clear(-1, 1, -6, 1, 2, -4);
		k.fill(-2, 1, -5, -2, 3, -5, METAL);
		k.fill(2, 1, -5, 2, 3, -5, METAL);
		k.fill(-1, 3, -5, 1, 3, -5, RED);
		k.set(0, 4, 0, Blocks.SEA_LANTERN.getDefaultState());
		k.set(-2, 1, 2, CONSOLE);
		k.set(2, 1, 2, CRATE);
		k.set(0, 1, 3, CRATE);
		k.chest(2, 1, -2, "centauri_outpost_" + v);
		k.chest(-2, 1, -2, "centauri_outpost_" + v);
		// landing marks
		k.set(10, 0, 0, s.accent());
		k.set(-10, 0, 0, s.accent());
		k.set(0, 0, 10, s.accent());
		k.set(0, 0, -10, s.accent());
		k.solar(7, -2, 11, 2, 2);
		k.mast(-8, -6, 8);

		// resource formation (north-west)
		int[][] spots = {{-6, 7, 6}, {-9, 5, 4}, {-4, 10, 5}, {-8, 10, 7}, {-10, 8, 3}};
		switch (v) {
			case "a_b" -> {
				for (int[] p : spots) k.spire(p[0], p[1], p[2], s.accent(), s.glow());
			}
			case "a_c" -> {
				for (int[] p : spots) k.spire(p[0], p[1], p[2], s.accent(), Blocks.GLOWSTONE.getDefaultState());
				for (int x = -9; x <= -5; x++) k.set(x, 1, 13 - 2, GLASS);
			}
			case "a_d" -> {
				for (int[] p : spots) {
					k.spire(p[0], p[1], p[2], s.accent(), Blocks.BLUE_ICE.getDefaultState());
					k.set(p[0] + 2, 1, p[1], Blocks.PACKED_ICE.getDefaultState());
					k.set(p[0], 1, p[1] + 2, Blocks.PACKED_ICE.getDefaultState());
				}
			}
			case "b_b" -> {
				k.fill(-9, 1, 8, -9, 5, 8, s.accent());
				k.fill(-5, 1, 8, -5, 5, 8, s.accent());
				k.fill(-9, 6, 8, -5, 6, 8, s.accent());
				k.set(-7, 6, 8, s.glow());
				k.spire(-7, 11, 4, s.accent(), s.glow());
			}
			default -> {
				for (int[] p : spots) {
					k.fill(p[0], 1, p[1], p[0], p[2], p[1], Blocks.BLACKSTONE.getDefaultState());
					k.set(p[0], p[2] + 1, p[1], s.glow());
					k.set(p[0] + 1, 1, p[1], s.accent());
				}
			}
		}
		k.worker(0, 1, 0);
	}

	/**
	 * Collapsed survey camp / resource dig — denser second structure so α Cen worlds
	 * feel populated between the larger outposts.
	 */
	private static void centauriRuin(SiteKit k, String v) {
		Style s = k.s;
		k.pad(11, 14, false);
		// broken pad ring
		for (int x = -8; x <= 8; x++) {
			k.set(x, 0, -8, ((x & 1) == 0) ? DARK : METAL);
			k.set(x, 0, 8, ((x & 1) == 0) ? METAL : DARK);
		}
		for (int z = -7; z <= 7; z++) {
			k.set(-8, 0, z, DARK);
			k.set(8, 0, z, METAL);
		}
		// collapsed hut
		k.fill(-4, 1, -3, 4, 1, 3, s.dust());
		k.fill(-3, 1, -2, 3, 3, 2, AIR);
		k.fill(-4, 1, -3, -4, 3, 3, METAL);
		k.fill(4, 1, -3, 4, 2, 3, METAL);
		k.fill(-3, 3, -3, 3, 3, -3, PANEL);
		k.set(0, 2, -3, AIR); // breach
		k.set(-2, 1, 0, CONSOLE);
		k.set(2, 1, 1, CRATE);
		k.set(-1, 1, 2, CRATE);
		k.chest(1, 1, -1, "centauri_ruin_" + v);
		k.chest(-2, 1, 1, "centauri_ruin_" + v);
		// resource dig pits / pillars around camp
		int[][] digs = {{-7, 5}, {-5, 7}, {6, 4}, {5, -6}, {-6, -5}, {7, 0}};
		for (int[] p : digs) {
			k.set(p[0], 0, p[1], s.accent());
			k.set(p[0], 1, p[1], s.accent());
			if ((p[0] + p[1]) % 3 == 0) {
				k.set(p[0], 2, p[1], s.glow());
			}
		}
		// fallen mast
		k.fill(5, 1, -2, 5, 1, 4, METAL);
		k.set(5, 1, 5, RED);
		k.set(0, 4, 0, s.glow());
	}
}

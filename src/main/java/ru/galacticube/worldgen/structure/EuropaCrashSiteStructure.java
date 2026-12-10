package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCBlocks;

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/**
 * Europa Crash Site — elongated research lander wreck in an ice crater,
 * debris trail, torn solar wing, and an intact emergency pod with expedition logs.
 */
public class EuropaCrashSiteStructure extends Structure {
	public static final Codec<EuropaCrashSiteStructure> CODEC = createCodec(EuropaCrashSiteStructure::new);

	public EuropaCrashSiteStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos cp = context.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 40) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 40, 220), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.EUROPA_CRASH_SITE_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.EUROPA_CRASH_SITE_PIECE, 0,
					BlockBox.create(o.add(-22, -16, -22), o.add(22, 16, 22)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.EUROPA_CRASH_SITE_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX());
			n.putInt("OY", origin.getY());
			n.putInt("OZ", origin.getZ());
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			BlockPos o = snapToSurface(w, this.origin);
			var metal = GCBlocks.ROCKET_METAL.getDefaultState();
			var panel = GCBlocks.ROCKET_PANEL.getDefaultState();
			var dark = GCBlocks.ROCKET_DARK.getDefaultState();
			var red = GCBlocks.ROCKET_RED.getDefaultState();
			var frost = GCBlocks.EUROPA_FROST.getDefaultState();
			var ice = GCBlocks.EUROPA_ICE.getDefaultState();
			var packed = GCBlocks.EUROPA_PACKED_ICE.getDefaultState();
			var glass = GCBlocks.SPACE_GLASS.getDefaultState();
			var console = GCBlocks.WORKER_CONSOLE.getDefaultState();

			// Elliptical impact crater (long axis Z — crash path)
			for (int x = -9; x <= 9; x++) {
				for (int z = -12; z <= 12; z++) {
					double d = Math.sqrt((x * x) / 81.0 + (z * z) / 144.0);
					if (d > 1.0) continue;
					int dig = d < 0.35 ? 3 : (d < 0.65 ? 2 : (d < 0.85 ? 1 : 0));
					for (int y = 1; y >= -dig; y--) {
						set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
					}
					set(w, bb, o, x, -dig, z, dig >= 2 ? packed : frost);
					fillSupport(w, bb, o, x, -dig, z, ice, 12);
					if (d > 0.85 && d <= 1.0) {
						set(w, bb, o, x, 1, z, frost);
					}
				}
			}

			// Main fuselage — stepped "tilt" along +Z (nose buried, tail raised)
			for (int i = 0; i <= 10; i++) {
				int y0 = -1 + i / 4; // rises toward the tail
				int z0 = -6 + i;
				int halfW = i < 2 || i > 8 ? 1 : 2;
				fillBox(w, bb, o, -halfW, y0, z0, halfW, y0, z0, metal);
				fillBox(w, bb, o, -halfW, y0 + 1, z0, halfW, y0 + 2, z0, panel);
				if (i >= 2 && i <= 7) {
					clearBox(w, bb, o, -halfW + 1, y0 + 1, z0, halfW - 1, y0 + 2, z0);
				}
			}
			// Torn starboard side
			clearBox(w, bb, o, 2, 0, -2, 2, 2, 3);
			set(w, bb, o, 2, 1, -1, red);
			set(w, bb, o, 2, 2, 1, red);
			// Cockpit nose glass (cracked / missing)
			set(w, bb, o, 0, 0, -7, glass);
			set(w, bb, o, 0, 1, -7, Blocks.AIR.getDefaultState());
			set(w, bb, o, -1, 1, -5, console);
			set(w, bb, o, 1, 1, -4, Blocks.REDSTONE_BLOCK.getDefaultState());

			// Broken solar wing (detached, lying on ice)
			fillBox(w, bb, o, 5, 0, -1, 11, 0, 1, dark);
			for (int x = 5; x <= 11; x++) {
				if (r.nextFloat() < 0.35f) set(w, bb, o, x, 0, -1, Blocks.AIR.getDefaultState());
				if (r.nextFloat() < 0.25f) set(w, bb, o, x, 1, 0, Blocks.IRON_BARS.getDefaultState());
			}
			set(w, bb, o, 8, 0, 2, panel);
			set(w, bb, o, 9, 0, 3, red);

			// Port wing stub still attached
			fillBox(w, bb, o, -5, 1, 0, -3, 1, 2, dark);
			set(w, bb, o, -5, 1, 1, Blocks.AIR.getDefaultState());
			set(w, bb, o, -4, 2, 1, Blocks.IRON_BARS.getDefaultState());

			// Engine bell at raised tail (damaged)
			fillBox(w, bb, o, -2, 2, 5, 2, 3, 7, metal);
			clearBox(w, bb, o, -1, 2, 6, 1, 3, 7);
			set(w, bb, o, 0, 2, 7, red);
			set(w, bb, o, -1, 3, 7, Blocks.IRON_BARS.getDefaultState());
			set(w, bb, o, 1, 3, 7, Blocks.IRON_BARS.getDefaultState());

			// Debris trail along crash vector (+Z then scatter)
			int[][] debris = {
					{-6, 0, -10}, {-8, 0, -8}, {6, 0, -9}, {8, 0, -5},
					{-10, 0, -2}, {10, 0, 0}, {-7, 0, 4}, {7, 0, 6},
					{-4, 0, 10}, {5, 0, 11}, {9, 0, 8}, {-9, 0, 9},
					{3, 1, -8}, {-3, 1, 8}, {12, 0, 3}, {-11, 0, 5}
			};
			for (int[] d : debris) {
				var st = r.nextFloat() < 0.25f ? red : (r.nextFloat() < 0.45f ? panel : metal);
				set(w, bb, o, d[0], d[1], d[2], st);
				fillSupport(w, bb, o, d[0], d[1], d[2], packed, 6);
				if (r.nextFloat() < 0.3f) {
					set(w, bb, o, d[0], d[1] + 1, d[2], Blocks.IRON_BARS.getDefaultState());
				}
			}

			// Emergency pod — rounded capsule west of wreck, mostly intact
			fillBox(w, bb, o, -14, -1, 2, -9, -1, 7, metal);
			for (int x = -14; x <= -9; x++) {
				for (int z = 2; z <= 7; z++) fillSupport(w, bb, o, x, -1, z, ice, 8);
			}
			fillBox(w, bb, o, -14, 0, 2, -9, 0, 7, panel);
			fillBox(w, bb, o, -13, 1, 3, -10, 3, 6, panel);
			clearBox(w, bb, o, -12, 1, 4, -11, 2, 5);
			// Hatch
			set(w, bb, o, -10, 1, 3, Blocks.AIR.getDefaultState());
			set(w, bb, o, -10, 2, 3, Blocks.AIR.getDefaultState());
			// Viewports + antenna
			set(w, bb, o, -14, 2, 4, glass);
			set(w, bb, o, -14, 2, 5, glass);
			set(w, bb, o, -11, 4, 4, metal);
			set(w, bb, o, -11, 5, 4, Blocks.LIGHTNING_ROD.getDefaultState());
			fillBox(w, bb, o, -13, 4, 3, -10, 4, 6, metal);
			// Interior: logs / science
			set(w, bb, o, -12, 1, 5, console);
			set(w, bb, o, -11, 1, 5, Blocks.BOOKSHELF.getDefaultState());
			set(w, bb, o, -12, 1, 4, Blocks.BOOKSHELF.getDefaultState());
			set(w, bb, o, -11, 2, 5, Blocks.LANTERN.getDefaultState());

			var wreckLoot = GalacticubeMod.id("chests/europa_crash_site");
			var podLoot = GalacticubeMod.id("chests/europa_crash_pod");
			placeChest(w, bb, o, r, 0, 1, -3, wreckLoot);
			placeChest(w, bb, o, r, -1, 1, 2, wreckLoot);
			placeChest(w, bb, o, r, 4, 0, 5, wreckLoot);
			placeChest(w, bb, o, r, -12, 1, 4, podLoot);
			placeChest(w, bb, o, r, -11, 1, 4, podLoot);
		}
	}
}

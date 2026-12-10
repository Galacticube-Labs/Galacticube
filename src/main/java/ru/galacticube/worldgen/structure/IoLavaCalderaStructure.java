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
 * Lava Caldera — large volcanic depression with lava floor, sulfur rim,
 * basalt cliffs, and a small research ledge with loot.
 */
public class IoLavaCalderaStructure extends Structure {
	public static final Codec<IoLavaCalderaStructure> CODEC = createCodec(IoLavaCalderaStructure::new);

	public IoLavaCalderaStructure(Config config) {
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
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 40, 200), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.IO_LAVA_CALDERA_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.IO_LAVA_CALDERA_PIECE, 0,
					BlockBox.create(o.add(-22, -16, -22), o.add(22, 18, 22)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.IO_LAVA_CALDERA_PIECE, n);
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
			var basalt = GCBlocks.IO_BASALT.getDefaultState();
			var lavaRock = GCBlocks.IO_LAVA_ROCK.getDefaultState();
			var sulfurO = GCBlocks.IO_SULFUR_ORANGE.getDefaultState();
			var sulfurY = GCBlocks.IO_SULFUR_YELLOW.getDefaultState();
			var sulfurD = GCBlocks.IO_SULFUR_DARK.getDefaultState();
			var forge = GCBlocks.IO_FORGE_BRICKS.getDefaultState();
			var chisel = GCBlocks.IO_FORGE_CHISELED.getDefaultState();

			int R = 16;
			for (int x = -R; x <= R; x++) {
				for (int z = -R; z <= R; z++) {
					double d = Math.sqrt(x * x + z * z * 0.92);
					if (d > R) continue;
					double t = 1.0 - d / R;
					int dig = MathHelper.floor(t * t * 8);
					for (int y = 2; y >= -dig; y--) {
						set(w, bb, o, x, y, z, Blocks.AIR.getDefaultState());
					}
					int floor = -dig;
					if (d < R * 0.48) {
						set(w, bb, o, x, floor, z, Blocks.LAVA.getDefaultState());
						set(w, bb, o, x, floor - 1, z, basalt);
						fillSupport(w, bb, o, x, floor - 1, z, basalt, 10);
					} else if (d < R * 0.72) {
						set(w, bb, o, x, floor, z, lavaRock);
						if (r.nextFloat() < 0.2f) set(w, bb, o, x, floor + 1, z, sulfurD);
						fillSupport(w, bb, o, x, floor, z, basalt, 10);
					} else {
						set(w, bb, o, x, floor, z, basalt);
						int rim = d > R * 0.9 ? 3 : 2;
						for (int i = 1; i <= rim; i++) {
							set(w, bb, o, x, floor + i, z, i == rim ? sulfurO : lavaRock);
						}
						fillSupport(w, bb, o, x, floor, z, basalt, 12);
					}
				}
			}

			// Inner basalt terraces
			for (int x = -10; x <= 10; x++) {
				for (int z = -10; z <= 10; z++) {
					double d = Math.sqrt(x * x + z * z);
					if (d > 9.5 && d < 10.5) {
						set(w, bb, o, x, -3, z, basalt);
						set(w, bb, o, x, -2, z, forge);
					}
				}
			}

			// Observation ledge + stairs on south rim
			fillBox(w, bb, o, -4, 0, 14, 4, 0, 18, basalt);
			fillBox(w, bb, o, -4, 1, 14, 4, 1, 18, sulfurY);
			for (int x = -4; x <= 4; x++) {
				for (int z = 14; z <= 18; z++) fillSupport(w, bb, o, x, 0, z, basalt, 8);
			}
			fillBox(w, bb, o, -3, 2, 15, 3, 4, 17, forge);
			clearBox(w, bb, o, -2, 2, 15, 2, 3, 16);
			set(w, bb, o, 0, 2, 15, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 3, 15, Blocks.AIR.getDefaultState());
			set(w, bb, o, -2, 2, 16, chisel);
			set(w, bb, o, 2, 2, 16, GCBlocks.WORKER_CONSOLE.getDefaultState());
			set(w, bb, o, 0, 5, 16, Blocks.LANTERN.getDefaultState());
			// Sulfur "fumarole" columns on rim
			int[][] vents = {{-12, 10}, {12, 10}, {-14, -4}, {14, -6}, {0, -15}};
			for (int[] v : vents) {
				int h = 2 + r.nextInt(3);
				for (int y = 1; y <= h; y++) {
					set(w, bb, o, v[0], y, v[1], y == h ? sulfurO : lavaRock);
				}
			}

			var loot = GalacticubeMod.id("chests/io_lava_caldera");
			placeChest(w, bb, o, r, -1, 2, 16, loot);
			placeChest(w, bb, o, r, 1, 2, 16, loot);
			placeChest(w, bb, o, r, -3, 1, 17, loot);
		}
	}
}

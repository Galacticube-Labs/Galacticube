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
 * Sulfur Fields — mottled sulfur basin with twisted volcanic rock formations
 * and a buried instrument cache.
 */
public class IoSulfurFieldsStructure extends Structure {
	public static final Codec<IoSulfurFieldsStructure> CODEC = createCodec(IoSulfurFieldsStructure::new);

	public IoSulfurFieldsStructure(Config config) {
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
		return GCStructures.IO_SULFUR_FIELDS_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.IO_SULFUR_FIELDS_PIECE, 0,
					BlockBox.create(o.add(-18, -10, -18), o.add(18, 14, 18)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.IO_SULFUR_FIELDS_PIECE, n);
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
			var yellow = GCBlocks.IO_SULFUR_YELLOW.getDefaultState();
			var orange = GCBlocks.IO_SULFUR_ORANGE.getDefaultState();
			var dark = GCBlocks.IO_SULFUR_DARK.getDefaultState();
			var basalt = GCBlocks.IO_BASALT.getDefaultState();
			var lavaRock = GCBlocks.IO_LAVA_ROCK.getDefaultState();
			var panel = GCBlocks.ROCKET_PANEL.getDefaultState();
			var metal = GCBlocks.ROCKET_METAL.getDefaultState();

			// Sulfur basin floor
			for (int x = -14; x <= 14; x++) {
				for (int z = -14; z <= 14; z++) {
					double d = Math.sqrt(x * x * 0.85 + z * z);
					if (d > 14) continue;
					var surf = (Math.floorMod(x * 3 + z * 5, 7) < 2) ? orange
							: (Math.floorMod(x - z, 5) == 0 ? dark : yellow);
					set(w, bb, o, x, -1, z, lavaRock);
					set(w, bb, o, x, 0, z, surf);
					fillSupport(w, bb, o, x, -1, z, basalt, 8);
					if (d > 11) {
						set(w, bb, o, x, 1, z, r.nextBoolean() ? orange : dark);
					}
				}
			}

			// Twisted rock "hoodoo" formations
			int[][] spires = {
					{-8, -6, 5}, {-5, 4, 7}, {3, -9, 4}, {7, 2, 8}, {9, -4, 6},
					{-10, 8, 4}, {0, 0, 3}, {5, 8, 5}, {-3, -11, 6}, {11, 6, 4}
			};
			for (int[] s : spires) {
				int hx = s[0], hz = s[1], h = s[2];
				for (int y = 1; y <= h; y++) {
					int lean = y / 3;
					set(w, bb, o, hx + lean, y, hz, y == h ? orange : (r.nextFloat() < 0.4f ? lavaRock : basalt));
					if (y > 2 && r.nextFloat() < 0.35f) {
						set(w, bb, o, hx + lean + (r.nextBoolean() ? 1 : -1), y, hz, dark);
					}
				}
			}

			// Ring of sulfur mounds
			for (int a = 0; a < 8; a++) {
				double ang = a * Math.PI / 4.0;
				int mx = (int) Math.round(Math.cos(ang) * 11);
				int mz = (int) Math.round(Math.sin(ang) * 11);
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						set(w, bb, o, mx + dx, 1, mz + dz, orange);
						if (dx == 0 && dz == 0) set(w, bb, o, mx, 2, mz, yellow);
					}
				}
			}

			// Buried probe shelter in the center
			fillBox(w, bb, o, -2, 0, -2, 2, 0, 2, metal);
			fillBox(w, bb, o, -2, 1, -2, 2, 3, 2, panel);
			clearBox(w, bb, o, -1, 1, -1, 1, 2, 1);
			set(w, bb, o, 0, 1, -2, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 2, -2, Blocks.AIR.getDefaultState());
			set(w, bb, o, -1, 1, 1, GCBlocks.WORKER_CONSOLE.getDefaultState());
			set(w, bb, o, 1, 1, 1, Blocks.REDSTONE_LAMP.getDefaultState());
			fillBox(w, bb, o, -2, 4, -2, 2, 4, 2, metal);
			set(w, bb, o, 0, 5, 0, Blocks.LIGHTNING_ROD.getDefaultState());
			// Sulfur crusted over the roof
			for (int x = -2; x <= 2; x++) {
				for (int z = -2; z <= 2; z++) {
					if (r.nextFloat() < 0.6f) set(w, bb, o, x, 5, z, yellow);
				}
			}

			var loot = GalacticubeMod.id("chests/io_sulfur_fields");
			placeChest(w, bb, o, r, -1, 1, 0, loot);
			placeChest(w, bb, o, r, 1, 1, 0, loot);
			placeChest(w, bb, o, r, 0, 1, 1, loot);
		}
	}
}

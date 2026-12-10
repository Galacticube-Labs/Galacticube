package ru.galacticube.worldgen.structure.dungeon;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCEntities;
import ru.galacticube.worldgen.structure.GCStructures;

import java.util.Optional;
import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/** Серная Кузница Ио — вулканическая кузница с лавовыми реками и серным кольцом. */
public class IoForgeStructure extends Structure {
	public static final Codec<IoForgeStructure> CODEC = createCodec(IoForgeStructure::new);
	public IoForgeStructure(Config c) { super(c); }

	@Override public Optional<StructurePosition> getStructurePosition(Context ctx) {
		ChunkPos cp = ctx.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		int y = ctx.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, ctx.world(), ctx.noiseConfig());
		if (y < 40) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y - 1, 40, 200), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(ctx.structureTemplateManager(), pos))));
	}
	@Override public StructureType<?> getType() { return GCStructures.IO_FORGE_TYPE; }

	public static class Piece extends StructurePiece {
		private final BlockPos origin;
		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.IO_FORGE_PIECE, 0, BlockBox.create(o.add(-22, -12, -22), o.add(22, 20, 22)));
			origin = o;
		}
		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.IO_FORGE_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}
		@Override protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX()); n.putInt("OY", origin.getY()); n.putInt("OZ", origin.getZ());
		}

		private BlockState wall(Random r) {
			float f = r.nextFloat();
			if (f < 0.2f) return GCBlocks.IO_FORGE_CRACKED.getDefaultState();
			if (f < 0.35f) return GCBlocks.IO_BASALT.getDefaultState();
			return GCBlocks.IO_FORGE_BRICKS.getDefaultState();
		}

		@Override public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
									   Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			BlockPos o = snapToSurface(w, this.origin);
			int half = 16;
			var sulfurY = GCBlocks.IO_SULFUR_YELLOW.getDefaultState();
			var sulfurO = GCBlocks.IO_SULFUR_ORANGE.getDefaultState();
			var sulfurD = GCBlocks.IO_SULFUR_DARK.getDefaultState();
			var basalt = GCBlocks.IO_BASALT.getDefaultState();
			var lavaRock = GCBlocks.IO_LAVA_ROCK.getDefaultState();

			// Sulfur apron around the forge
			for (int x = -half - 3; x <= half + 3; x++) {
				for (int z = -half - 3; z <= half + 3; z++) {
					double d = Math.sqrt(x * x + z * z);
					if (d > half + 3 || d < half - 1) continue;
					set(w, bb, o, x, 0, z, r.nextFloat() < 0.4f ? sulfurO : sulfurY);
					fillSupport(w, bb, o, x, 0, z, basalt, 8);
				}
			}

			// Floor
			for (int x = -half; x <= half; x++) {
				for (int z = -half; z <= half; z++) {
					double dist = Math.sqrt(x * x + z * z);
					if (dist > half) continue;
					set(w, bb, o, x, 0, z, dist < 4 ? lavaRock : basalt);
					fillSupport(w, bb, o, x, 0, z, basalt, 10);
				}
			}

			// Crater walls
			for (int x = -half; x <= half; x++) {
				for (int z = -half; z <= half; z++) {
					double dist = Math.sqrt(x * x + z * z);
					if (dist >= half - 2 && dist <= half) {
						for (int y = 1; y <= 11; y++) {
							if (!shouldDamage(r, x, y, z, 0.06f)) set(w, bb, o, x, y, z, wall(r));
						}
						set(w, bb, o, x, 12, z, sulfurO);
					}
				}
			}

			// Interior clear
			for (int x = -half + 3; x <= half - 3; x++) {
				for (int z = -half + 3; z <= half - 3; z++) {
					double dist = Math.sqrt(x * x + z * z);
					if (dist < half - 2) clearBox(w, bb, o, x, 1, z, x, 10, z);
				}
			}

			// Lava channels
			fillBox(w, bb, o, -half + 4, 0, -1, half - 4, 0, 1, Blocks.LAVA.getDefaultState());
			fillBox(w, bb, o, -1, 0, -half + 4, 1, 0, half - 4, Blocks.LAVA.getDefaultState());
			// Channel banks
			for (int i = -half + 4; i <= half - 4; i++) {
				if (Math.abs(i) <= 1) continue;
				set(w, bb, o, i, 1, -2, sulfurD);
				set(w, bb, o, i, 1, 2, sulfurD);
				set(w, bb, o, -2, 1, i, sulfurD);
				set(w, bb, o, 2, 1, i, sulfurD);
			}

			// Central forge
			fillBox(w, bb, o, -3, 1, -3, 3, 1, 3, GCBlocks.IO_FORGE_CHISELED.getDefaultState());
			set(w, bb, o, 0, 2, 0, Blocks.LAVA.getDefaultState());
			set(w, bb, o, 0, 3, 0, Blocks.IRON_BARS.getDefaultState());
			set(w, bb, o, -2, 2, -2, Blocks.BLAST_FURNACE.getDefaultState());
			set(w, bb, o, 2, 2, -2, Blocks.BLAST_FURNACE.getDefaultState());
			set(w, bb, o, 0, 2, -2, Blocks.ANVIL.getDefaultState());

			// Pillars
			int[][] pillars = {{-10, -10}, {10, -10}, {-10, 10}, {10, 10}};
			for (int[] p : pillars) {
				for (int y = 1; y <= 8; y++) set(w, bb, o, p[0], y, p[1], GCBlocks.IO_FORGE_BRICKS.getDefaultState());
				set(w, bb, o, p[0], 9, p[1], sulfurY);
			}

			// Boss platform north
			fillBox(w, bb, o, -6, 0, 9, 6, 2, 15, GCBlocks.IO_FORGE_BRICKS.getDefaultState());
			clearBox(w, bb, o, -5, 3, 10, 5, 9, 14);
			for (int y = 3; y <= 8; y++) {
				for (int x = -6; x <= 6; x++) {
					set(w, bb, o, x, y, 9, wall(r));
					set(w, bb, o, x, y, 15, wall(r));
				}
				for (int z = 9; z <= 15; z++) {
					set(w, bb, o, -6, y, z, wall(r));
					set(w, bb, o, 6, y, z, wall(r));
				}
			}
			fillBox(w, bb, o, -6, 9, 9, 6, 9, 15, GCBlocks.IO_FORGE_BRICKS.getDefaultState());
			fillBox(w, bb, o, -2, 3, 12, 2, 3, 12, GCBlocks.IO_FORGE_CHISELED.getDefaultState());
			clearBox(w, bb, o, -1, 3, 9, 1, 5, 9); // doorway

			spawnEntity(w, bb, o, r, 0, 4, 12, GCEntities.SULFUR_COLOSSUS);
			int[][] guards = {{-8, 1, -8}, {8, 1, -8}, {-8, 1, 8}, {8, 1, 8}, {-4, 1, 5}, {4, 1, 5}, {0, 1, -6}};
			for (int[] g : guards) if (r.nextFloat() < 0.75f) spawnEntity(w, bb, o, r, g[0], g[1], g[2], GCEntities.SULFUR_SLIME);

			Identifier loot = GalacticubeMod.id("chests/io_forge");
			Identifier bossLoot = GalacticubeMod.id("chests/io_forge_boss");
			placeChest(w, bb, o, r, -10, 1, -10, loot);
			placeChest(w, bb, o, r, 10, 1, -10, loot);
			placeChest(w, bb, o, r, -8, 1, 8, loot);
			placeChest(w, bb, o, r, -4, 3, 14, bossLoot);
			placeChest(w, bb, o, r, 4, 3, 14, bossLoot);

			// Spawners last — solid pads away from lava channels so BE/NBT sticks
			set(w, bb, o, -8, 0, -4, GCBlocks.IO_FORGE_BRICKS.getDefaultState());
			set(w, bb, o, 8, 0, -4, GCBlocks.IO_FORGE_BRICKS.getDefaultState());
			set(w, bb, o, 0, 2, 11, GCBlocks.IO_FORGE_CHISELED.getDefaultState());
			placeSpawner(w, bb, o, -8, 1, -4, GCEntities.SULFUR_SLIME);
			placeSpawner(w, bb, o, 8, 1, -4, GCEntities.SULFUR_SLIME);
			placeSpawner(w, bb, o, 0, 3, 11, GCEntities.SULFUR_SLIME);
		}
	}
}

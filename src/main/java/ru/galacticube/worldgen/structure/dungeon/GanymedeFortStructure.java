package ru.galacticube.worldgen.structure.dungeon;

import com.mojang.serialization.Codec;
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

/** Магнитная Крепость Ганимеда — крепость с магнитной энергией на тёмном рельефе. */
public class GanymedeFortStructure extends Structure {
	public static final Codec<GanymedeFortStructure> CODEC = createCodec(GanymedeFortStructure::new);
	public GanymedeFortStructure(Config c) { super(c); }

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
	@Override public StructureType<?> getType() { return GCStructures.GANYMEDE_FORT_TYPE; }

	public static class Piece extends StructurePiece {
		private final BlockPos origin;
		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.GANYMEDE_FORT_PIECE, 0, BlockBox.create(o.add(-22, -12, -22), o.add(22, 22, 22)));
			origin = o;
		}
		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.GANYMEDE_FORT_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}
		@Override protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX()); n.putInt("OY", origin.getY()); n.putInt("OZ", origin.getZ());
		}

		@Override public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
									   Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			BlockPos o = snapToSurface(w, this.origin);
			int half = 18;
			var dark = GCBlocks.GANYMEDE_DARK.getDefaultState();
			var bricks = GCBlocks.GANYMEDE_FORT_BRICKS.getDefaultState();
			var cracked = GCBlocks.GANYMEDE_FORT_CRACKED.getDefaultState();
			var chisel = GCBlocks.GANYMEDE_FORT_CHISELED.getDefaultState();

			for (int x = -half - 2; x <= half + 2; x++) {
				for (int z = -half - 2; z <= half + 2; z++) {
					int ax = Math.abs(x), az = Math.abs(z);
					if (ax + az > half + 4) continue;
					set(w, bb, o, x, 0, z, dark);
					fillSupport(w, bb, o, x, 0, z, GCBlocks.GANYMEDE_STONE.getDefaultState(), 10);
				}
			}

			for (int x = -half; x <= half; x++) {
				for (int z = -half; z <= half; z++) {
					int ax = Math.abs(x), az = Math.abs(z);
					boolean onWall = (ax + az >= half && ax + az <= half + 2) || ax == half || az == half;
					if (!onWall) continue;
					for (int y = 1; y <= 14; y++) {
						if (!shouldDamage(r, x, y, z, 0.04f))
							set(w, bb, o, x, y, z, r.nextFloat() < 0.2f ? cracked : bricks);
					}
				}
			}
			fillBox(w, bb, o, -half, 14, -half, half, 14, half, bricks);

			for (int x = -half + 1; x <= half - 1; x++) {
				for (int z = -half + 1; z <= half - 1; z++) {
					int ax = Math.abs(x), az = Math.abs(z);
					if (ax + az < half) clearBox(w, bb, o, x, 1, z, x, 13, z);
				}
			}

			int[][] pillars = {{-12, -12}, {-12, 12}, {12, -12}, {12, 12}, {-8, 0}, {8, 0}, {0, -8}, {0, 8}};
			for (int[] p : pillars) {
				for (int y = 1; y <= 13; y++) set(w, bb, o, p[0], y, p[1], Blocks.IRON_BLOCK.getDefaultState());
				set(w, bb, o, p[0], 7, p[1], Blocks.REDSTONE_LAMP.getDefaultState());
				set(w, bb, o, p[0], 13, p[1], chisel);
			}
			clearBox(w, bb, o, -2, 1, -half, 2, 5, -half);

			fillBox(w, bb, o, -5, 1, -5, 5, 2, 5, chisel);
			clearBox(w, bb, o, -4, 3, -4, 4, 6, 4);

			spawnEntity(w, bb, o, r, 0, 3, 0, GCEntities.MAGNETAR);
			int[][] guards = {{-10, 1, -10}, {10, 1, -10}, {-10, 1, 10}, {10, 1, 10}, {-6, 1, 10}, {6, 1, 10}, {-6, 1, -10}, {6, 1, -10}};
			for (int[] g : guards) if (r.nextFloat() < 0.7f) spawnEntity(w, bb, o, r, g[0], g[1], g[2], GCEntities.MAGNETIC_GOLEM);

			Identifier loot = GalacticubeMod.id("chests/ganymede_fort");
			Identifier bossLoot = GalacticubeMod.id("chests/ganymede_fort_boss");
			placeChest(w, bb, o, r, -14, 1, 0, loot);
			placeChest(w, bb, o, r, 14, 1, 0, loot);
			placeChest(w, bb, o, r, -3, 3, 3, bossLoot);
			placeChest(w, bb, o, r, 3, 3, 3, bossLoot);

			placeSpawner(w, bb, o, -12, 1, 0, GCEntities.MAGNETIC_GOLEM);
			placeSpawner(w, bb, o, 12, 1, 0, GCEntities.MAGNETIC_GOLEM);
			placeSpawner(w, bb, o, 0, 1, -12, GCEntities.MAGNETIC_GOLEM);
		}
	}
}

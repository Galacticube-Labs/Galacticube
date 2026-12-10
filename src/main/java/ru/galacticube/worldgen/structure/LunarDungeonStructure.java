package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.*;
import net.minecraft.util.Identifier;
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
import ru.galacticube.content.GCEntities;

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/**
 * Храм Селены — кратер на поверхности, лестница прямо в неф, капеллы и арена босса.
 * Все проходы стыкуются без «прокопа».
 */
public class LunarDungeonStructure extends Structure {
	public static final Codec<LunarDungeonStructure> CODEC = createCodec(LunarDungeonStructure::new);

	public LunarDungeonStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos chunkPos = context.chunkPos();
		int x = chunkPos.getStartX() + 8;
		int z = chunkPos.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		y = MathHelper.clamp(y, 48, 200);
		BlockPos pos = new BlockPos(x, y, z);
		return Optional.of(new StructurePosition(pos, collector ->
				collector.addPiece(new LunarDungeonPiece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.LUNAR_DUNGEON_TYPE;
	}

	public static class LunarDungeonPiece extends StructurePiece {
		private final BlockPos origin;

		public LunarDungeonPiece(StructureTemplateManager manager, BlockPos origin) {
			super(GCStructurePieces.LUNAR_DUNGEON_PIECE, 0,
					BlockBox.create(origin.add(-20, -18, -20), origin.add(20, 12, 48)));
			this.origin = origin;
		}

		public LunarDungeonPiece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.LUNAR_DUNGEON_PIECE, nbt);
			this.origin = new BlockPos(nbt.getInt("OX"), nbt.getInt("OY"), nbt.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext context, NbtCompound nbt) {
			nbt.putInt("OX", origin.getX());
			nbt.putInt("OY", origin.getY());
			nbt.putInt("OZ", origin.getZ());
		}

		private BlockState wall(Random r) {
			float f = r.nextFloat();
			if (f < 0.12f) return GCBlocks.LUNAR_BRICKS_CRACKED.getDefaultState();
			if (f < 0.22f) return GCBlocks.LUNAR_BRICKS_MOSSY.getDefaultState();
			if (f < 0.28f) return GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState();
			return GCBlocks.LUNAR_BRICKS.getDefaultState();
		}

		private BlockState floorTile(Random r, int x, int z) {
			if (((Math.abs(x) + Math.abs(z)) % 4) == 0) {
				return GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState();
			}
			return r.nextFloat() < 0.15f
					? GCBlocks.LUNAR_BRICKS_CRACKED.getDefaultState()
					: GCBlocks.LUNAR_BRICKS.getDefaultState();
		}

		private void ring(StructureWorldAccess w, BlockBox bb, int y, int rMin, int rMax, BlockState st) {
			for (int x = -rMax; x <= rMax; x++) {
				for (int z = -rMax; z <= rMax; z++) {
					double d = Math.sqrt(x * x + z * z);
					if (d >= rMin && d <= rMax + 0.5) {
						set(w, bb, origin, x, y, z, st);
					}
				}
			}
		}

		private void disc(StructureWorldAccess w, BlockBox bb, int y, int radius, BlockState st) {
			for (int x = -radius; x <= radius; x++) {
				for (int z = -radius; z <= radius; z++) {
					if (x * x + z * z <= radius * radius) {
						set(w, bb, origin, x, y, z, st);
					}
				}
			}
		}

		private void pillar(StructureWorldAccess w, BlockBox bb, Random r, int x, int z, int y0, int y1) {
			for (int y = y0; y <= y1; y++) {
				BlockState st = (y == y1 || y == y0)
						? GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState()
						: wall(r);
				set(w, bb, origin, x, y, z, st);
			}
			set(w, bb, origin, x, y1 + 1, z, Blocks.END_ROD.getDefaultState());
		}

		/** Room shell from bricks (not raw lunar stone). */
		private void brickShell(StructureWorldAccess w, BlockBox bb, Random r,
								int x1, int y1, int z1, int x2, int y2, int z2) {
			fillBox(w, bb, origin, x1, y1, z1, x2, y2, z2, GCBlocks.LUNAR_BRICKS.getDefaultState());
			clearBox(w, bb, origin, x1 + 1, y1 + 1, z1 + 1, x2 - 1, y2 - 1, z2 - 1);
			// Floor + ceiling accents
			for (int x = x1 + 1; x <= x2 - 1; x++) {
				for (int z = z1 + 1; z <= z2 - 1; z++) {
					set(w, bb, origin, x, y1, z, floorTile(r, x, z));
					set(w, bb, origin, x, y2, z, GCBlocks.LUNAR_BRICKS.getDefaultState());
				}
			}
			for (int y = y1; y <= y2; y++) {
				for (int x = x1; x <= x2; x++) {
					set(w, bb, origin, x, y, z1, wall(r));
					set(w, bb, origin, x, y, z2, wall(r));
				}
				for (int z = z1; z <= z2; z++) {
					set(w, bb, origin, x1, y, z, wall(r));
					set(w, bb, origin, x2, y, z, wall(r));
				}
			}
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor,
							 ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox,
							 ChunkPos chunkPos, BlockPos pivot) {

			Identifier loot = GalacticubeMod.id("chests/lunar_sanctum");
			Identifier bossLoot = GalacticubeMod.id("chests/lunar_sanctum_boss");

			// Layout constants — stair ends exactly at nave south door
			final int floorY = -12;
			final int naveHalfW = 8;
			final int naveHalfL = 6;
			final int naveZ0 = 22;          // nave center Z
			final int naveSouth = naveZ0 - naveHalfL; // 16
			final int naveNorth = naveZ0 + naveHalfL; // 28
			final int ceilY = floorY + 8;   // -4
			final int stairSteps = -floorY; // 12 steps: y=0..-12, z from 4 to 16

			// ═══════════════════════════════════════
			// SURFACE plaza
			// ═══════════════════════════════════════
			int rim = 14;
			for (int x = -rim - 1; x <= rim + 1; x++) {
				for (int z = -rim - 1; z <= rim + 1; z++) {
					double d = Math.sqrt(x * x + z * z);
					if (d <= rim + 1.5) {
						set(world, chunkBox, origin, x, -1, z, GCBlocks.LUNAR_BRICKS.getDefaultState());
						set(world, chunkBox, origin, x, 0, z, floorTile(random, x, z));
						for (int y = 1; y <= 8; y++) {
							set(world, chunkBox, origin, x, y, z, Blocks.AIR.getDefaultState());
						}
					}
				}
			}

			ring(world, chunkBox, 1, rim - 1, rim, GCBlocks.LUNAR_BRICKS.getDefaultState());
			ring(world, chunkBox, 2, rim, rim, GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState());
			for (int a = 0; a < 12; a++) {
				double ang = a * (Math.PI * 2.0 / 12.0);
				int px = (int) Math.round(Math.cos(ang) * rim);
				int pz = (int) Math.round(Math.sin(ang) * rim);
				set(world, chunkBox, origin, px, 3, pz, GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState());
			}

			for (int a = 0; a < 8; a++) {
				double ang = a * (Math.PI * 2.0 / 8.0) + Math.PI / 8.0;
				int px = (int) Math.round(Math.cos(ang) * 8);
				int pz = (int) Math.round(Math.sin(ang) * 8);
				pillar(world, chunkBox, random, px, pz, 1, 6);
			}

			// Altar slightly south so it doesn't cover stair mouth (stair at +Z)
			disc(world, chunkBox, 1, 2, GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState());
			set(world, chunkBox, origin, 0, 2, 0, GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState());
			set(world, chunkBox, origin, 0, 3, 0, Blocks.END_ROD.getDefaultState());

			clearBox(world, chunkBox, origin, -2, 1, -rim, 2, 5, -rim + 1);
			for (int z = -rim - 3; z <= -rim; z++) {
				for (int x = -2; x <= 2; x++) {
					set(world, chunkBox, origin, x, 0, z, GCBlocks.LUNAR_BRICKS.getDefaultState());
				}
			}

			// ═══════════════════════════════════════
			// STAIR — from surface (z=4,y=0) down to nave south door (z=16,y=-12)
			// ═══════════════════════════════════════
			int stairZ0 = naveSouth - stairSteps; // 16 - 12 = 4
			for (int step = 0; step <= stairSteps; step++) {
				int y = -step;
				int z = stairZ0 + step;
				// tread
				fillBox(world, chunkBox, origin, -2, y, z, 2, y, z, GCBlocks.LUNAR_BRICKS.getDefaultState());
				// clear walk space (and any leftover terrain)
				clearBox(world, chunkBox, origin, -2, y + 1, z, 2, y + 4, z);
				// side walls
				for (int wy = y; wy <= y + 4; wy++) {
					set(world, chunkBox, origin, -3, wy, z, wall(random));
					set(world, chunkBox, origin, 3, wy, z, wall(random));
				}
				// roof
				fillBox(world, chunkBox, origin, -3, y + 5, z, 3, y + 5, z, GCBlocks.LUNAR_BRICKS.getDefaultState());
				if (step % 3 == 0) {
					set(world, chunkBox, origin, -3, y + 3, z, Blocks.END_ROD.getDefaultState());
					set(world, chunkBox, origin, 3, y + 3, z, Blocks.END_ROD.getDefaultState());
				}
			}
			// Mouth marker on plaza
			clearBox(world, chunkBox, origin, -2, 1, stairZ0, 2, 4, stairZ0);
			set(world, chunkBox, origin, -3, 1, stairZ0, GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState());
			set(world, chunkBox, origin, 3, 1, stairZ0, GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState());

			// ═══════════════════════════════════════
			// NAVE
			// ═══════════════════════════════════════
			brickShell(world, chunkBox, random,
					-naveHalfW, floorY - 1, naveSouth,
					naveHalfW, ceilY, naveNorth);

			// Re-open stair into nave (after walls were placed)
			clearBox(world, chunkBox, origin, -2, floorY + 1, naveSouth, 2, floorY + 4, naveSouth);
			fillBox(world, chunkBox, origin, -2, floorY, naveSouth, 2, floorY, naveSouth,
					GCBlocks.LUNAR_BRICKS.getDefaultState());

			int[] pillarZs = {naveZ0 - 3, naveZ0 + 3};
			for (int pz : pillarZs) {
				pillar(world, chunkBox, random, -5, pz, floorY + 1, ceilY - 1);
				pillar(world, chunkBox, random, 5, pz, floorY + 1, ceilY - 1);
			}

			placeChest(world, chunkBox, origin, random, -6, floorY + 1, naveZ0 - 3, loot);
			placeChest(world, chunkBox, origin, random, 6, floorY + 1, naveZ0 - 3, loot);

			// ═══════════════════════════════════════
			// CHAPELS — flush with nave side walls (shared wall, no dig gap)
			// ═══════════════════════════════════════
			int chapelHw = 4;
			int chapelHl = 4;
			int chapelCeil = floorY + 6;
			// West: outer -naveHalfW-2*chapelHw .. shared wall -naveHalfW
			int westX1 = -naveHalfW - 2 * chapelHw;
			int westX2 = -naveHalfW;
			brickShell(world, chunkBox, random,
					westX1, floorY - 1, naveZ0 - chapelHl,
					westX2, chapelCeil, naveZ0 + chapelHl);
			// East
			int eastX1 = naveHalfW;
			int eastX2 = naveHalfW + 2 * chapelHw;
			brickShell(world, chunkBox, random,
					eastX1, floorY - 1, naveZ0 - chapelHl,
					eastX2, chapelCeil, naveZ0 + chapelHl);

			// Doors through shared walls
			clearBox(world, chunkBox, origin, westX2, floorY + 1, naveZ0 - 2, westX2, floorY + 4, naveZ0 + 2);
			clearBox(world, chunkBox, origin, eastX1, floorY + 1, naveZ0 - 2, eastX1, floorY + 4, naveZ0 + 2);

			int westCx = (westX1 + westX2) / 2;
			int eastCx = (eastX1 + eastX2) / 2;
			set(world, chunkBox, origin, westCx, floorY + 1, naveZ0, GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState());
			set(world, chunkBox, origin, eastCx, floorY + 1, naveZ0, GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState());
			placeChest(world, chunkBox, origin, random, westCx, floorY + 1, naveZ0 - 2, loot);
			placeChest(world, chunkBox, origin, random, eastCx, floorY + 1, naveZ0 + 2, loot);

			// ═══════════════════════════════════════
			// BOSS ARENA — north of nave, corridor attached
			// ═══════════════════════════════════════
			int arenaR = 9;
			int arenaZ = naveNorth + arenaR + 1; // door flush: arena south = naveNorth
			int arenaFloor = floorY;
			int arenaCeil = floorY + 9;

			for (int x = -arenaR - 1; x <= arenaR + 1; x++) {
				for (int dz = -arenaR - 1; dz <= arenaR + 1; dz++) {
					double d = Math.sqrt(x * x + dz * dz);
					if (d > arenaR + 1.1) continue;
					int wz = arenaZ + dz;
					boolean shell = d >= arenaR - 0.15;
					set(world, chunkBox, origin, x, arenaFloor - 1, wz, GCBlocks.LUNAR_BRICKS.getDefaultState());
					for (int y = arenaFloor; y <= arenaCeil; y++) {
						if (shell) {
							set(world, chunkBox, origin, x, y, wz, wall(random));
						} else {
							set(world, chunkBox, origin, x, y, wz, Blocks.AIR.getDefaultState());
						}
					}
					if (!shell) {
						set(world, chunkBox, origin, x, arenaFloor, wz, floorTile(random, x, dz));
						set(world, chunkBox, origin, x, arenaCeil, wz,
								((Math.abs(x) + Math.abs(dz)) % 3 == 0)
										? GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState()
										: GCBlocks.LUNAR_BRICKS.getDefaultState());
					}
				}
			}

			discAt(world, chunkBox, arenaZ, arenaFloor + 1, 3, GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState());
			set(world, chunkBox, origin, 0, arenaFloor + 2, arenaZ, GCBlocks.LUNAR_SANCTUM_CHISELED.getDefaultState());

			// Corridor nave → arena (after both shells exist)
			int corrZ1 = naveNorth;
			int corrZ2 = arenaZ - arenaR;
			fillBox(world, chunkBox, origin, -3, floorY - 1, corrZ1, 3, floorY + 5, corrZ2,
					GCBlocks.LUNAR_BRICKS.getDefaultState());
			clearBox(world, chunkBox, origin, -2, floorY + 1, corrZ1, 2, floorY + 4, corrZ2);
			fillBox(world, chunkBox, origin, -2, floorY, corrZ1, 2, floorY, corrZ2,
					GCBlocks.LUNAR_BRICKS.getDefaultState());
			// Open doors both ends
			clearBox(world, chunkBox, origin, -2, floorY + 1, naveNorth, 2, floorY + 4, naveNorth);
			clearBox(world, chunkBox, origin, -2, floorY + 1, arenaZ - arenaR, 2, floorY + 4, arenaZ - arenaR);

			placeChest(world, chunkBox, origin, random, -4, arenaFloor + 1, arenaZ + 5, bossLoot);
			placeChest(world, chunkBox, origin, random, 4, arenaFloor + 1, arenaZ + 5, bossLoot);
			placeChest(world, chunkBox, origin, random, 0, arenaFloor + 1, arenaZ - 5, loot);
			placeChest(world, chunkBox, origin, random, -4, 1, -8, loot);
			placeChest(world, chunkBox, origin, random, 4, 1, -8, loot);

			// Mobs — deferred spawn (safe) + backup spawners away from bright rods
			spawnEntity(world, chunkBox, origin, random, 0, arenaFloor + 2, arenaZ, GCEntities.LUNAR_BOSS);
			spawnEntity(world, chunkBox, origin, random, -5, floorY + 1, naveZ0, GCEntities.LUNAR_GUARDIAN);
			spawnEntity(world, chunkBox, origin, random, 5, floorY + 1, naveZ0, GCEntities.LUNAR_GUARDIAN);
			spawnEntity(world, chunkBox, origin, random, westCx, floorY + 1, naveZ0 + 2, GCEntities.LUNAR_GUARDIAN);
			spawnEntity(world, chunkBox, origin, random, eastCx, floorY + 1, naveZ0 - 2, GCEntities.LUNAR_GUARDIAN);
			spawnEntity(world, chunkBox, origin, random, -4, arenaFloor + 1, arenaZ - 4, GCEntities.LUNAR_GUARDIAN);
			spawnEntity(world, chunkBox, origin, random, 4, arenaFloor + 1, arenaZ + 4, GCEntities.LUNAR_GUARDIAN);

			placeSpawner(world, chunkBox, origin, -3, floorY + 1, naveZ0 + 2, GCEntities.LUNAR_GUARDIAN);
			placeSpawner(world, chunkBox, origin, 3, floorY + 1, naveZ0 + 2, GCEntities.LUNAR_GUARDIAN);
		}

		private void discAt(StructureWorldAccess w, BlockBox bb, int centerZ, int y, int radius, BlockState st) {
			for (int x = -radius; x <= radius; x++) {
				for (int z = -radius; z <= radius; z++) {
					if (x * x + z * z <= radius * radius) {
						set(w, bb, origin, x, y, centerZ + z, st);
					}
				}
			}
		}
	}
}

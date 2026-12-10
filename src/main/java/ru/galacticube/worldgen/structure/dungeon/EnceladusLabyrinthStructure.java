package ru.galacticube.worldgen.structure.dungeon;

import com.mojang.serialization.Codec;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import net.minecraft.util.math.random.Random;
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

/** Гейзерный Лабиринт Энцелада — ледяной лабиринт с гейзерами. */
public class EnceladusLabyrinthStructure extends Structure {
	public static final Codec<EnceladusLabyrinthStructure> CODEC = createCodec(EnceladusLabyrinthStructure::new);
	public EnceladusLabyrinthStructure(Config c) { super(c); }

	@Override public Optional<StructurePosition> getStructurePosition(Context ctx) {
		ChunkPos cp = ctx.chunkPos(); Random r = ctx.random();
		BlockPos pos = new BlockPos(cp.getStartX() + r.nextInt(16), 22 + r.nextInt(6), cp.getStartZ() + r.nextInt(16));
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(ctx.structureTemplateManager(), pos, r))));
	}
	@Override public StructureType<?> getType() { return GCStructures.ENCELADUS_LAB_TYPE; }

	public static class Piece extends StructurePiece {
		private final BlockPos origin;
		public Piece(StructureTemplateManager m, BlockPos o, Random r) {
			super(GCStructurePieces.ENCELADUS_LAB_PIECE, 0, BlockBox.create(o.add(-20, -4, -20), o.add(20, 14, 20)));
			origin = o;
		}
		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.ENCELADUS_LAB_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}
		@Override protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX()); n.putInt("OY", origin.getY()); n.putInt("OZ", origin.getZ());
		}

		@Override public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
									   Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			int half = 18;
			// Floor
			fillBox(w, bb, origin, -half, 0, -half, half, 0, half, Blocks.PACKED_ICE.getDefaultState());
			// Outer walls
			for (int i = -half; i <= half; i++)
				for (int y = 1; y <= 8; y++) {
					set(w, bb, origin, i, y, -half, GCBlocks.ENCELADUS_LAB_BRICKS.getDefaultState());
					set(w, bb, origin, i, y, half, GCBlocks.ENCELADUS_LAB_BRICKS.getDefaultState());
					set(w, bb, origin, -half, y, i, GCBlocks.ENCELADUS_LAB_BRICKS.getDefaultState());
					set(w, bb, origin, half, y, i, GCBlocks.ENCELADUS_LAB_BRICKS.getDefaultState());
				}
			fillBox(w, bb, origin, -half, 8, -half, half, 8, half, GCBlocks.ENCELADUS_LAB_BRICKS.getDefaultState());
			clearBox(w, bb, origin, -half + 1, 1, -half + 1, half - 1, 7, half - 1);
			// Maze walls (grid-based)
			// 6x6 grid of rooms, walls between them with random openings
			int roomSize = 6;
			for (int gx = -2; gx <= 2; gx++)
				for (int gz = -2; gz <= 2; gz++) {
					int cx = gx * roomSize, cz = gz * roomSize;
					// East wall of this cell
					if (gx < 2) {
						boolean hasOpening = r.nextFloat() < 0.5f;
						for (int z = cz - roomSize / 2; z <= cz + roomSize / 2; z++)
							for (int y = 1; y <= 5; y++) {
								if (hasOpening && Math.abs(z - cz) <= 1 && y <= 3) continue;
								set(w, bb, origin, cx + roomSize / 2, y, z, GCBlocks.ENCELADUS_LAB_CRACKED.getDefaultState());
							}
					}
					// North wall
					if (gz < 2) {
						boolean hasOpening = r.nextFloat() < 0.5f;
						for (int x = cx - roomSize / 2; x <= cx + roomSize / 2; x++)
							for (int y = 1; y <= 5; y++) {
								if (hasOpening && Math.abs(x - cx) <= 1 && y <= 3) continue;
								set(w, bb, origin, x, y, cz + roomSize / 2, GCBlocks.ENCELADUS_LAB_CRACKED.getDefaultState());
							}
					}
				}
			// Geyser vents (water columns at random rooms)
			for (int i = 0; i < 6; i++) {
				int gx = r.nextInt(5) - 2, gz = r.nextInt(5) - 2;
				int cx = gx * roomSize, cz = gz * roomSize;
				set(w, bb, origin, cx, 0, cz, Blocks.WATER.getDefaultState());
				set(w, bb, origin, cx, 1, cz, Blocks.WATER.getDefaultState());
				set(w, bb, origin, cx, 2, cz, Blocks.WATER.getDefaultState());
			}
			// Entrance
			clearBox(w, bb, origin, -1, 1, -half, 1, 4, -half);
			// Boss room (center)
			clearBox(w, bb, origin, -4, 1, -4, 4, 7, 4);
			fillBox(w, bb, origin, -4, 0, -4, 4, 0, 4, GCBlocks.ENCELADUS_LAB_CHISELED.getDefaultState());
			// Boss
			spawnEntity(w, bb, origin, r, 0, 1, 0, GCEntities.GEYSER_ELEMENTAL);
			// Guards scattered in maze
			for (int i = 0; i < 10; i++) {
				int gx = r.nextInt(5) - 2, gz = r.nextInt(5) - 2;
				spawnEntity(w, bb, origin, r, gx * roomSize, 1, gz * roomSize, GCEntities.ICE_PARASITE);
			}
			// Spawners
			placeSpawner(w, bb, origin, -12, 1, -12, GCEntities.ICE_PARASITE);
			placeSpawner(w, bb, origin, 12, 1, 12, GCEntities.ICE_PARASITE);
			placeSpawner(w, bb, origin, -12, 1, 12, GCEntities.ICE_PARASITE);
			// Chests (in dead ends)
			Identifier loot = GalacticubeMod.id("chests/enceladus_lab");
			Identifier bossLoot = GalacticubeMod.id("chests/enceladus_lab_boss");
			placeChest(w, bb, origin, r, -12, 1, 12, loot);
			placeChest(w, bb, origin, r, 12, 1, -12, loot);
			placeChest(w, bb, origin, r, -2, 1, 2, bossLoot);
			placeChest(w, bb, origin, r, 2, 1, 2, bossLoot);
		}
	}
}

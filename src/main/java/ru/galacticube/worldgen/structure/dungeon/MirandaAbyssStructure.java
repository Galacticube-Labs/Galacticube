package ru.galacticube.worldgen.structure.dungeon;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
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

/**
 * Разломная Бездна Миранды — вертикальный данж в гигантском разломе скалы.
 * Miranda's Fracture Abyss — a vertical dungeon built into a cliff fracture.
 */
public class MirandaAbyssStructure extends Structure {
	public static final Codec<MirandaAbyssStructure> CODEC = createCodec(MirandaAbyssStructure::new);
	public MirandaAbyssStructure(Config c) { super(c); }

	@Override
	public Optional<StructurePosition> getStructurePosition(Context ctx) {
		ChunkPos cp = ctx.chunkPos();
		Random r = ctx.random();
		int x = cp.getStartX() + r.nextInt(16), z = cp.getStartZ() + r.nextInt(16);
		BlockPos pos = new BlockPos(x, 25 + r.nextInt(10), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(ctx.structureTemplateManager(), pos, r))));
	}

	@Override public StructureType<?> getType() { return GCStructures.MIRANDA_ABYSS_TYPE; }

	public static class Piece extends StructurePiece {
		private final BlockPos origin;
		public Piece(StructureTemplateManager m, BlockPos o, Random r) {
			super(GCStructurePieces.MIRANDA_ABYSS_PIECE, 0, BlockBox.create(o.add(-16, -20, -16), o.add(16, 20, 16)));
			this.origin = o;
		}
		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.MIRANDA_ABYSS_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}
		@Override protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX()); n.putInt("OY", origin.getY()); n.putInt("OZ", origin.getZ());
		}

		private BlockState wall(Random r) {
			return r.nextFloat() < 0.25f ? GCBlocks.MIRANDA_ABYSS_CRACKED.getDefaultState() : GCBlocks.MIRANDA_ABYSS_BRICKS.getDefaultState();
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			// Vertical shaft structure — 3 levels going down
			int hw = 10; // half-width

			// ═══ Top Level (y=0..8) — entry platform ═══
			fillBox(w, bb, origin, -hw, 0, -hw, hw, 0, hw, GCBlocks.MIRANDA_STONE.getDefaultState());
			for (int i = -hw; i <= hw; i++) {
				for (int y = 1; y <= 8; y++) {
					if (!shouldDamage(r, i, y, -hw, 0.08f)) set(w, bb, origin, i, y, -hw, wall(r));
					if (!shouldDamage(r, i, y, hw, 0.08f)) set(w, bb, origin, i, y, hw, wall(r));
					if (!shouldDamage(r, -hw, y, i, 0.08f)) set(w, bb, origin, -hw, y, i, wall(r));
					if (!shouldDamage(r, hw, y, i, 0.08f)) set(w, bb, origin, hw, y, i, wall(r));
				}
			}
			fillBox(w, bb, origin, -hw, 8, -hw, hw, 8, hw, wall(r));
			clearBox(w, bb, origin, -hw + 1, 1, -hw + 1, hw - 1, 7, hw - 1);

			// Entrance (south wall, broken)
			for (int y = 1; y <= 6; y++) {
				int w2 = y <= 3 ? 3 : (y <= 5 ? 2 : 1);
				clearBox(w, bb, origin, -w2, y, -hw, w2, y, -hw);
			}

			// Central shaft (hole down)
			clearBox(w, bb, origin, -3, 0, -3, 3, 0, 3);

			// Pillars on top level
			for (int[] p : new int[][]{{-6, -6}, {-6, 6}, {6, -6}, {6, 6}}) {
				for (int y = 1; y <= 7; y++) set(w, bb, origin, p[0], y, p[1], GCBlocks.MIRANDA_ABYSS_CHISELED.getDefaultState());
			}

			// Chests on top level
			Identifier loot = GalacticubeMod.id("chests/miranda_abyss");
			placeChest(w, bb, origin, r, -8, 1, -8, loot);
			placeChest(w, bb, origin, r, 8, 1, -8, loot);

			// ═══ Middle Level (y=-8..0) — shaft and corridors ═══
			// Shaft walls
			for (int y = -8; y < 0; y++) {
				for (int i = -4; i <= 4; i++) {
					set(w, bb, origin, -4, y, i, wall(r));
					set(w, bb, origin, 4, y, i, wall(r));
					set(w, bb, origin, i, y, -4, wall(r));
					set(w, bb, origin, i, y, 4, wall(r));
				}
			}
			clearBox(w, bb, origin, -3, -8, -3, 3, -1, 3);

			// Side rooms at middle level
			// West room
			fillBox(w, bb, origin, -hw, -8, -6, -5, -8, 6, GCBlocks.MIRANDA_STONE.getDefaultState());
			clearBox(w, bb, origin, -hw + 1, -7, -5, -5, -2, 5);
			clearBox(w, bb, origin, -4, -7, -2, -4, -4, 2); // doorway
			placeSpawner(w, bb, origin, -8, -7, 0, GCEntities.SHARD_WRAITH);

			// East room
			fillBox(w, bb, origin, 5, -8, -6, hw, -8, 6, GCBlocks.MIRANDA_STONE.getDefaultState());
			clearBox(w, bb, origin, 5, -7, -5, hw - 1, -2, 5);
			clearBox(w, bb, origin, 4, -7, -2, 4, -4, 2); // doorway
			placeSpawner(w, bb, origin, 8, -7, 0, GCEntities.SHARD_WRAITH);
			placeChest(w, bb, origin, r, 7, -7, 4, loot);

			// ═══ Bottom Level (y=-18..-8) — boss room ═══
			fillBox(w, bb, origin, -14, -18, -14, 14, -18, 14, GCBlocks.MIRANDA_ABYSS_CHISELED.getDefaultState());
			// Walls
			for (int i = -14; i <= 14; i++) {
				for (int y = -17; y <= -10; y++) {
					set(w, bb, origin, i, y, -14, wall(r));
					set(w, bb, origin, i, y, 14, wall(r));
					set(w, bb, origin, -14, y, i, wall(r));
					set(w, bb, origin, 14, y, i, wall(r));
				}
			}
			fillBox(w, bb, origin, -14, -10, -14, 14, -10, 14, wall(r));
			clearBox(w, bb, origin, -13, -17, -13, 13, -11, 13);
			// Shaft opening
			clearBox(w, bb, origin, -3, -10, -3, 3, -9, 3);

			// Boss altar
			fillBox(w, bb, origin, -2, -17, 8, 2, -17, 12, GCBlocks.MIRANDA_ABYSS_BRICKS.getDefaultState());
			fillBox(w, bb, origin, -1, -16, 9, 1, -16, 11, GCBlocks.MIRANDA_ABYSS_CHISELED.getDefaultState());

			// Spawn boss
			spawnEntity(w, bb, origin, r, 0, -16, 10, GCEntities.TECTONIC_TITAN);

			// Guards
			int[][] guards = {{-8, -17, -8}, {8, -17, -8}, {-8, -17, 8}, {8, -17, 8}, {0, -17, -6}, {-5, -17, 6}, {5, -17, 6}};
			for (int[] g : guards) if (r.nextFloat() < 0.7f) spawnEntity(w, bb, origin, r, g[0], g[1], g[2], GCEntities.SHARD_WRAITH);

			// Spawners in boss room
			placeSpawner(w, bb, origin, -10, -17, 0, GCEntities.SHARD_WRAITH);
			placeSpawner(w, bb, origin, 10, -17, 0, GCEntities.SHARD_WRAITH);

			// Boss loot
			Identifier bossLoot = GalacticubeMod.id("chests/miranda_abyss_boss");
			placeChest(w, bb, origin, r, -4, -17, 12, bossLoot);
			placeChest(w, bb, origin, r, 4, -17, 12, bossLoot);

			// Light sources (chiseled blocks glow)
			int[][] lights = {{-10, -17, -10}, {10, -17, -10}, {-10, -17, 10}, {10, -17, 10}, {0, -17, 0}};
			for (int[] l : lights) set(w, bb, origin, l[0], l[1], l[2], GCBlocks.MIRANDA_ABYSS_CHISELED.getDefaultState());
		}
	}
}

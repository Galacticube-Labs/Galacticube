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
 * DeeDee Abyss of Oblivion — multi-level expedition dungeon:
 * surface fracture shaft → frozen archive galleries → void observatory → boss core.
 */
public class DeedeeAbyssStructure extends Structure {
	public static final Codec<DeedeeAbyssStructure> CODEC = createCodec(DeedeeAbyssStructure::new);
	public DeedeeAbyssStructure(Config c) { super(c); }

	@Override
	public Optional<StructurePosition> getStructurePosition(Context ctx) {
		ChunkPos cp = ctx.chunkPos();
		Random r = ctx.random();
		int x = cp.getStartX() + r.nextInt(16), z = cp.getStartZ() + r.nextInt(16);
		BlockPos pos = new BlockPos(x, 28 + r.nextInt(10), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(ctx.structureTemplateManager(), pos, r))));
	}

	@Override public StructureType<?> getType() { return GCStructures.DEEDEE_ABYSS_TYPE; }

	public static class Piece extends StructurePiece {
		private final BlockPos origin;
		public Piece(StructureTemplateManager m, BlockPos o, Random r) {
			super(GCStructurePieces.DEEDEE_ABYSS_PIECE, 0, BlockBox.create(o.add(-24, -28, -24), o.add(24, 22, 24)));
			this.origin = o;
		}
		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.DEEDEE_ABYSS_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}
		@Override protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX()); n.putInt("OY", origin.getY()); n.putInt("OZ", origin.getZ());
		}

		private BlockState wall(Random r) {
			return r.nextFloat() < 0.28f ? GCBlocks.DEEDEE_ABYSS_CRACKED.getDefaultState() : GCBlocks.DEEDEE_ABYSS_BRICKS.getDefaultState();
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			Identifier loot = GalacticubeMod.id("chests/deedee_abyss");
			Identifier bossLoot = GalacticubeMod.id("chests/deedee_abyss_boss");
			BlockState ice = GCBlocks.DEEDEE_ICE.getDefaultState();
			BlockState ridge = GCBlocks.DEEDEE_RIDGE.getDefaultState();
			BlockState chisel = GCBlocks.DEEDEE_ABYSS_CHISELED.getDefaultState();
			BlockState stone = GCBlocks.DEEDEE_STONE.getDefaultState();

			// ═══ Level 0 (y=0..10) — Fracture entry hall ═══
			int hw = 14;
			fillBox(w, bb, origin, -hw, 0, -hw, hw, 0, hw, stone);
			for (int i = -hw; i <= hw; i++) {
				for (int y = 1; y <= 10; y++) {
					if (!shouldDamage(r, i, y, -hw, 0.04f)) set(w, bb, origin, i, y, -hw, wall(r));
					if (!shouldDamage(r, i, y, hw, 0.04f)) set(w, bb, origin, i, y, hw, wall(r));
					if (!shouldDamage(r, -hw, y, i, 0.04f)) set(w, bb, origin, -hw, y, i, wall(r));
					if (!shouldDamage(r, hw, y, i, 0.04f)) set(w, bb, origin, hw, y, i, wall(r));
				}
			}
			fillBox(w, bb, origin, -hw, 10, -hw, hw, 10, hw, wall(r));
			clearBox(w, bb, origin, -hw + 1, 1, -hw + 1, hw - 1, 9, hw - 1);

			// Narrow surface crack entrance (south)
			for (int y = 1; y <= 8; y++) {
				int w2 = y <= 3 ? 2 : (y <= 6 ? 1 : 0);
				clearBox(w, bb, origin, -w2, y, -hw, w2, y, -hw);
			}

			// Ice-rimmed central shaft down
			clearBox(w, bb, origin, -3, 0, -3, 3, 0, 3);
			for (int i = -4; i <= 4; i++) {
				set(w, bb, origin, i, 0, -4, ice);
				set(w, bb, origin, i, 0, 4, ice);
				set(w, bb, origin, -4, 0, i, ice);
				set(w, bb, origin, 4, 0, i, ice);
			}
			int[][] pillars = {{-10, -10}, {-10, 10}, {10, -10}, {10, 10}, {0, -8}, {0, 8}};
			for (int[] p : pillars) {
				for (int y = 1; y <= 9; y++) set(w, bb, origin, p[0], y, p[1], wall(r));
				set(w, bb, origin, p[0], 1, p[1], chisel);
			}
			placeChest(w, bb, origin, r, -11, 1, -11, loot);
			placeChest(w, bb, origin, r, 11, 1, -11, loot);
			set(w, bb, origin, -8, 1, 0, ridge);
			set(w, bb, origin, 8, 1, 0, ice);

			// ═══ Shaft (y=-10..0) ═══
			for (int y = -10; y < 0; y++) {
				for (int i = -4; i <= 4; i++) {
					set(w, bb, origin, -4, y, i, wall(r));
					set(w, bb, origin, 4, y, i, wall(r));
					set(w, bb, origin, i, y, -4, wall(r));
					set(w, bb, origin, i, y, 4, wall(r));
				}
				if (y % 3 == 0) {
					set(w, bb, origin, -3, y, 0, chisel);
					set(w, bb, origin, 3, y, 0, chisel);
				}
			}
			clearBox(w, bb, origin, -3, -10, -3, 3, -1, 3);

			// ═══ Level -1 (y=-10..-2) — Frozen archive galleries ═══
			// West gallery
			fillBox(w, bb, origin, -hw - 2, -10, -8, -5, -10, 8, stone);
			clearBox(w, bb, origin, -hw - 1, -9, -7, -5, -3, 7);
			clearBox(w, bb, origin, -4, -8, -2, -4, -4, 2);
			for (int z = -6; z <= 6; z += 3) {
				set(w, bb, origin, -hw, -9, z, ice);
				set(w, bb, origin, -hw + 1, -8, z, GCBlocks.WORKER_CRATE.getDefaultState());
			}
			placeSpawner(w, bb, origin, -10, -9, 0, GCEntities.VOID_PARASITE);
			placeChest(w, bb, origin, r, -11, -9, -5, loot);
			placeChest(w, bb, origin, r, -11, -9, 5, loot);

			// East gallery
			fillBox(w, bb, origin, 5, -10, -8, hw + 2, -10, 8, stone);
			clearBox(w, bb, origin, 5, -9, -7, hw + 1, -3, 7);
			clearBox(w, bb, origin, 4, -8, -2, 4, -4, 2);
			for (int z = -5; z <= 5; z += 5) {
				fillBox(w, bb, origin, 8, -9, z, 10, -7, z, ice);
			}
			placeSpawner(w, bb, origin, 10, -9, 0, GCEntities.VOID_PARASITE);
			placeChest(w, bb, origin, r, 11, -9, 4, loot);

			// North ice vault
			fillBox(w, bb, origin, -6, -10, 5, 6, -10, hw + 1, stone);
			clearBox(w, bb, origin, -5, -9, 5, 5, -3, hw);
			clearBox(w, bb, origin, -2, -8, 4, 2, -4, 4);
			fillBox(w, bb, origin, -3, -9, 8, 3, -9, 10, GCBlocks.DEEDEE_CRATER_ICE.getDefaultState());
			set(w, bb, origin, 0, -8, 9, chisel);
			placeChest(w, bb, origin, r, 0, -9, hw - 1, loot);

			// ═══ Level -2 (y=-20..-10) — Void observatory ═══
			int ow = 16;
			fillBox(w, bb, origin, -ow, -20, -ow, ow, -20, ow, chisel);
			for (int i = -ow; i <= ow; i++) {
				for (int y = -19; y <= -12; y++) {
					set(w, bb, origin, i, y, -ow, wall(r));
					set(w, bb, origin, i, y, ow, wall(r));
					set(w, bb, origin, -ow, y, i, wall(r));
					set(w, bb, origin, ow, y, i, wall(r));
				}
			}
			fillBox(w, bb, origin, -ow, -12, -ow, ow, -12, ow, wall(r));
			clearBox(w, bb, origin, -ow + 1, -19, -ow + 1, ow - 1, -13, ow - 1);
			clearBox(w, bb, origin, -3, -12, -3, 3, -11, 3); // shaft opening

			// Observatory ring + dim lights
			for (int ang = 0; ang < 8; ang++) {
				double a = ang * Math.PI / 4.0;
				int px = (int) Math.round(Math.cos(a) * 10);
				int pz = (int) Math.round(Math.sin(a) * 10);
				for (int y = -19; y <= -14; y++) set(w, bb, origin, px, y, pz, wall(r));
				set(w, bb, origin, px, -19, pz, chisel);
			}
			// Inner maze remnants
			fillBox(w, bb, origin, -8, -19, -2, -4, -15, -2, wall(r));
			fillBox(w, bb, origin, 4, -19, 2, 8, -15, 2, wall(r));
			fillBox(w, bb, origin, -2, -19, 6, -2, -15, 10, wall(r));
			fillBox(w, bb, origin, 2, -19, -10, 2, -15, -6, wall(r));
			clearBox(w, bb, origin, -2, -18, -2, 2, -15, -2);
			clearBox(w, bb, origin, -2, -18, 2, 2, -15, 2);

			placeSpawner(w, bb, origin, -12, -19, -12, GCEntities.VOID_PARASITE);
			placeSpawner(w, bb, origin, 12, -19, -12, GCEntities.VOID_PARASITE);
			placeSpawner(w, bb, origin, -12, -19, 12, GCEntities.VOID_PARASITE);
			placeSpawner(w, bb, origin, 12, -19, 12, GCEntities.VOID_PARASITE);
			placeChest(w, bb, origin, r, -14, -19, 0, loot);
			placeChest(w, bb, origin, r, 14, -19, 0, loot);
			placeChest(w, bb, origin, r, 0, -19, -14, loot);

			int[][] guards = {
				{-8, -19, -8}, {8, -19, -8}, {-8, -19, 8}, {8, -19, 8},
				{0, -19, 6}, {-6, -19, 0}, {6, -19, 0}, {0, -19, -6}
			};
			for (int[] g : guards) if (r.nextFloat() < 0.75f) {
				spawnEntity(w, bb, origin, r, g[0], g[1], g[2], GCEntities.VOID_PARASITE);
			}

			// ═══ Boss chamber (north of observatory) ═══
			int bz1 = 10, bz2 = ow - 1;
			fillBox(w, bb, origin, -10, -20, bz1, 10, -20, bz2, chisel);
			fillBox(w, bb, origin, -4, -19, bz2 - 5, 4, -17, bz2 - 1, GCBlocks.DEEDEE_ABYSS_BRICKS.getDefaultState());
			clearBox(w, bb, origin, -3, -19, bz2 - 4, 3, -18, bz2 - 2);
			set(w, bb, origin, 0, -19, bz2 - 3, chisel);
			set(w, bb, origin, -2, -19, bz2 - 2, ice);
			set(w, bb, origin, 2, -19, bz2 - 2, ice);

			spawnEntity(w, bb, origin, r, 0, -18, bz2 - 3, GCEntities.ETERNAL_GLOOM);
			placeSpawner(w, bb, origin, 0, -19, bz1 + 2, GCEntities.VOID_PARASITE);
			placeChest(w, bb, origin, r, -6, -19, bz2 - 1, bossLoot);
			placeChest(w, bb, origin, r, 6, -19, bz2 - 1, bossLoot);
			placeChest(w, bb, origin, r, 0, -19, bz2, bossLoot);
		}
	}
}

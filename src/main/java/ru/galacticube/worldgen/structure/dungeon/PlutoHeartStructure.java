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
 * Сердце Плутона — скрытый данж под ледяной равниной.
 * Heart of Pluto — hidden dungeon beneath the ice plain.
 */
public class PlutoHeartStructure extends Structure {
	public static final Codec<PlutoHeartStructure> CODEC = createCodec(PlutoHeartStructure::new);
	public PlutoHeartStructure(Config c) { super(c); }

	@Override
	public Optional<StructurePosition> getStructurePosition(Context ctx) {
		ChunkPos cp = ctx.chunkPos();
		Random r = ctx.random();
		int x = cp.getStartX() + r.nextInt(16), z = cp.getStartZ() + r.nextInt(16);
		BlockPos pos = new BlockPos(x, 20 + r.nextInt(10), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(ctx.structureTemplateManager(), pos, r))));
	}

	@Override public StructureType<?> getType() { return GCStructures.PLUTO_HEART_TYPE; }

	public static class Piece extends StructurePiece {
		private final BlockPos origin;
		public Piece(StructureTemplateManager m, BlockPos o, Random r) {
			super(GCStructurePieces.PLUTO_HEART_PIECE, 0, BlockBox.create(o.add(-20, -4, -20), o.add(20, 18, 20)));
			this.origin = o;
		}
		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.PLUTO_HEART_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}
		@Override protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX()); n.putInt("OY", origin.getY()); n.putInt("OZ", origin.getZ());
		}

		private BlockState wall(Random r) {
			return r.nextFloat() < 0.2f ? GCBlocks.PLUTO_HEART_CRACKED.getDefaultState() : GCBlocks.PLUTO_HEART_BRICKS.getDefaultState();
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			int hw = 18;
			// Heart-shaped floor (approximation: two overlapping circles + V shape)
			for (int x = -hw; x <= hw; x++) {
				for (int z = -hw; z <= hw; z++) {
					double nx = x / (double) hw, nz = z / (double) hw;
					// Simple heart equation check: (x^2 + z^2 - 1)^3 - x^2*z^3 <= 0
					// Simplified: use circular floor
					if (x * x + z * z <= hw * hw) {
						set(w, bb, origin, x, 0, z, GCBlocks.PLUTO_ICE.getDefaultState());
					}
				}
			}

			// Rectangular main hall
			int mhw = 14;
			fillBox(w, bb, origin, -mhw, 0, -mhw, mhw, 0, mhw, GCBlocks.PLUTO_HEART_BRICKS.getDefaultState());
			// Walls
			for (int i = -mhw; i <= mhw; i++) {
				for (int y = 1; y <= 12; y++) {
					if (!shouldDamage(r, i, y, -mhw, 0.04f)) set(w, bb, origin, i, y, -mhw, wall(r));
					if (!shouldDamage(r, i, y, mhw, 0.04f)) set(w, bb, origin, i, y, mhw, wall(r));
					if (!shouldDamage(r, -mhw, y, i, 0.04f)) set(w, bb, origin, -mhw, y, i, wall(r));
					if (!shouldDamage(r, mhw, y, i, 0.04f)) set(w, bb, origin, mhw, y, i, wall(r));
				}
			}
			fillBox(w, bb, origin, -mhw, 12, -mhw, mhw, 12, mhw, wall(r));
			clearBox(w, bb, origin, -mhw + 1, 1, -mhw + 1, mhw - 1, 11, mhw - 1);

			// Entrance (south)
			clearBox(w, bb, origin, -2, 1, -mhw, 2, 5, -mhw);

			// Heart core in center (glowing)
			fillBox(w, bb, origin, -2, 1, -2, 2, 3, 2, GCBlocks.PLUTO_HEART_CHISELED.getDefaultState());
			clearBox(w, bb, origin, -1, 1, -1, 1, 2, 1);
			set(w, bb, origin, 0, 1, 0, Blocks.GLOWSTONE.getDefaultState());
			set(w, bb, origin, 0, 2, 0, Blocks.SEA_LANTERN.getDefaultState());

			// Pillars
			int[][] pillars = {{-8, -8}, {8, -8}, {-8, 8}, {8, 8}, {-4, 0}, {4, 0}, {0, -6}, {0, 6}};
			for (int[] p : pillars) {
				for (int y = 1; y <= 11; y++) set(w, bb, origin, p[0], y, p[1], GCBlocks.PLUTO_HEART_CHISELED.getDefaultState());
			}

			// Side treasure alcoves
			Identifier loot = GalacticubeMod.id("chests/pluto_heart");
			for (int side : new int[]{-1, 1}) {
				int ax = side * 12;
				placeChest(w, bb, origin, r, ax, 1, -6, loot);
				placeChest(w, bb, origin, r, ax, 1, 6, loot);
			}

			// Boss room (north section, elevated)
			int bz = 8;
			fillBox(w, bb, origin, -10, 1, bz, 10, 1, mhw - 1, GCBlocks.PLUTO_HEART_BRICKS.getDefaultState());
			// Boss altar (elevated)
			fillBox(w, bb, origin, -3, 2, mhw - 4, 3, 2, mhw - 2, GCBlocks.PLUTO_HEART_CHISELED.getDefaultState());

			// Spawn boss on altar
			spawnEntity(w, bb, origin, r, 0, 3, mhw - 3, GCEntities.HEART_KEEPER);

			// Guards
			int[][] guards = {{-6, 1, -10}, {6, 1, -10}, {-8, 1, 4}, {8, 1, 4}, {-4, 1, 10}, {4, 1, 10}, {0, 1, -3}, {-10, 1, 0}, {10, 1, 0}};
			for (int[] g : guards) if (r.nextFloat() < 0.65f) spawnEntity(w, bb, origin, r, g[0], g[1], g[2], GCEntities.SHADOW_DRIFTER);

			// Spawners
			placeSpawner(w, bb, origin, -10, 1, -6, GCEntities.SHADOW_DRIFTER);
			placeSpawner(w, bb, origin, 10, 1, -6, GCEntities.SHADOW_DRIFTER);
			placeSpawner(w, bb, origin, 0, 2, bz + 2, GCEntities.SHADOW_DRIFTER);

			// Boss chests
			Identifier bossLoot = GalacticubeMod.id("chests/pluto_heart_boss");
			placeChest(w, bb, origin, r, -8, 2, mhw - 2, bossLoot);
			placeChest(w, bb, origin, r, 8, 2, mhw - 2, bossLoot);
		}
	}
}

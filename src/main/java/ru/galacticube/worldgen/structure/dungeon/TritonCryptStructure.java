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
 * Азотный Склеп Тритона — замёрзший склеп с гейзерами.
 * Triton's Nitrogen Crypt — frozen nitrogen crypt with geysers.
 */
public class TritonCryptStructure extends Structure {
	public static final Codec<TritonCryptStructure> CODEC = createCodec(TritonCryptStructure::new);
	public TritonCryptStructure(Config c) { super(c); }

	@Override
	public Optional<StructurePosition> getStructurePosition(Context ctx) {
		ChunkPos cp = ctx.chunkPos();
		Random r = ctx.random();
		int x = cp.getStartX() + r.nextInt(16), z = cp.getStartZ() + r.nextInt(16);
		BlockPos pos = new BlockPos(x, 28 + r.nextInt(8), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(ctx.structureTemplateManager(), pos, r))));
	}

	@Override public StructureType<?> getType() { return GCStructures.TRITON_CRYPT_TYPE; }

	public static class Piece extends StructurePiece {
		private final BlockPos origin;
		public Piece(StructureTemplateManager m, BlockPos o, Random r) {
			super(GCStructurePieces.TRITON_CRYPT_PIECE, 0, BlockBox.create(o.add(-18, -4, -22), o.add(18, 16, 18)));
			this.origin = o;
		}
		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.TRITON_CRYPT_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}
		@Override protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX()); n.putInt("OY", origin.getY()); n.putInt("OZ", origin.getZ());
		}

		private BlockState wall(Random r) {
			return r.nextFloat() < 0.22f ? GCBlocks.TRITON_CRYPT_CRACKED.getDefaultState() : GCBlocks.TRITON_CRYPT_BRICKS.getDefaultState();
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			int hw = 16;
			// Floor (nitrogen ice patches)
			for (int x = -hw; x <= hw; x++) {
				for (int z = -hw; z <= hw; z++) {
					BlockState floor = r.nextFloat() < 0.3f ? GCBlocks.NITROGEN_ICE.getDefaultState() : GCBlocks.TRITON_STONE.getDefaultState();
					set(w, bb, origin, x, 0, z, floor);
				}
			}
			// Walls
			for (int i = -hw; i <= hw; i++) {
				for (int y = 1; y <= 10; y++) {
					if (!shouldDamage(r, i, y, -hw, 0.06f)) set(w, bb, origin, i, y, -hw, wall(r));
					if (!shouldDamage(r, i, y, hw, 0.06f)) set(w, bb, origin, i, y, hw, wall(r));
					if (!shouldDamage(r, -hw, y, i, 0.06f)) set(w, bb, origin, -hw, y, i, wall(r));
					if (!shouldDamage(r, hw, y, i, 0.06f)) set(w, bb, origin, hw, y, i, wall(r));
				}
			}
			fillBox(w, bb, origin, -hw, 10, -hw, hw, 10, hw, wall(r));
			clearBox(w, bb, origin, -hw + 1, 1, -hw + 1, hw - 1, 9, hw - 1);

			// Entrance (south, with geyser crack)
			clearBox(w, bb, origin, -2, 1, -hw, 2, 5, -hw);
			// Geyser vents (columns of packed ice and water source)
			int[][] geysers = {{-8, -8}, {8, -8}, {-8, 8}, {8, 8}, {0, 4}};
			for (int[] g : geysers) {
				for (int y = 1; y <= 3; y++) set(w, bb, origin, g[0], y, g[1], Blocks.PACKED_ICE.getDefaultState());
				set(w, bb, origin, g[0], 4, g[1], Blocks.BLUE_ICE.getDefaultState());
			}

			// Central frozen chamber
			fillBox(w, bb, origin, -4, 0, -4, 4, 0, 4, GCBlocks.TRITON_CRYPT_CHISELED.getDefaultState());

			// Frozen pillars
			int[][] pillars = {{-10, -10}, {-10, 0}, {-10, 10}, {10, -10}, {10, 0}, {10, 10}};
			for (int[] p : pillars) {
				for (int y = 1; y <= 9; y++) set(w, bb, origin, p[0], y, p[1], Blocks.BLUE_ICE.getDefaultState());
			}

			// Boss room (north)
			int bz1 = 8, bz2 = hw - 1;
			fillBox(w, bb, origin, -10, 0, bz1, 10, 0, bz2, GCBlocks.TRITON_CRYPT_CHISELED.getDefaultState());
			clearBox(w, bb, origin, -9, 1, bz1 + 1, 9, 9, bz2 - 1);

			// Boss altar (ice throne)
			fillBox(w, bb, origin, -2, 1, bz2 - 3, 2, 2, bz2 - 1, Blocks.PACKED_ICE.getDefaultState());
			set(w, bb, origin, 0, 3, bz2 - 2, GCBlocks.TRITON_CRYPT_CHISELED.getDefaultState());

			// Spawn boss
			spawnEntity(w, bb, origin, r, 0, 3, bz2 - 2, GCEntities.CRYOGEN);

			// Guards
			int[][] guards = {{-6, 1, -8}, {6, 1, -8}, {-4, 1, 3}, {4, 1, 3}, {-6, 1, 10}, {6, 1, 10}, {0, 1, -4}};
			for (int[] g : guards) if (r.nextFloat() < 0.7f) spawnEntity(w, bb, origin, r, g[0], g[1], g[2], GCEntities.NITROGEN_PHANTOM);

			// Spawners
			placeSpawner(w, bb, origin, -12, 1, 0, GCEntities.NITROGEN_PHANTOM);
			placeSpawner(w, bb, origin, 12, 1, 0, GCEntities.NITROGEN_PHANTOM);
			placeSpawner(w, bb, origin, 0, 1, bz1 + 2, GCEntities.NITROGEN_PHANTOM);

			// Chests
			Identifier loot = GalacticubeMod.id("chests/triton_crypt");
			Identifier bossLoot = GalacticubeMod.id("chests/triton_crypt_boss");
			placeChest(w, bb, origin, r, -12, 1, -12, loot);
			placeChest(w, bb, origin, r, 12, 1, -12, loot);
			placeChest(w, bb, origin, r, -6, 1, bz2 - 1, bossLoot);
			placeChest(w, bb, origin, r, 6, 1, bz2 - 1, bossLoot);
		}
	}
}

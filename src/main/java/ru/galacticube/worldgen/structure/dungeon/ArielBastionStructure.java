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
 * Сияющий Бастион Ариэля — светящаяся ледяная крепость.
 * Ariel's Radiant Bastion — a glowing ice fortress.
 */
public class ArielBastionStructure extends Structure {
	public static final Codec<ArielBastionStructure> CODEC = createCodec(ArielBastionStructure::new);
	public ArielBastionStructure(Config c) { super(c); }

	@Override
	public Optional<StructurePosition> getStructurePosition(Context ctx) {
		ChunkPos cp = ctx.chunkPos();
		Random r = ctx.random();
		int x = cp.getStartX() + r.nextInt(16), z = cp.getStartZ() + r.nextInt(16);
		BlockPos pos = new BlockPos(x, 30 + r.nextInt(8), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(ctx.structureTemplateManager(), pos, r))));
	}

	@Override public StructureType<?> getType() { return GCStructures.ARIEL_BASTION_TYPE; }

	public static class Piece extends StructurePiece {
		private final BlockPos origin;
		public Piece(StructureTemplateManager m, BlockPos o, Random r) {
			super(GCStructurePieces.ARIEL_BASTION_PIECE, 0, BlockBox.create(o.add(-18, -2, -18), o.add(18, 16, 18)));
			this.origin = o;
		}
		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.ARIEL_BASTION_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}
		@Override protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX()); n.putInt("OY", origin.getY()); n.putInt("OZ", origin.getZ());
		}

		private BlockState wall(Random r) {
			return r.nextFloat() < 0.2f ? GCBlocks.ARIEL_BASTION_CRACKED.getDefaultState() : GCBlocks.ARIEL_BASTION_BRICKS.getDefaultState();
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			int hw = 16;
			// Floor
			fillBox(w, bb, origin, -hw, 0, -hw, hw, 0, hw, GCBlocks.ARIEL_BASTION_BRICKS.getDefaultState());
			// Walls with ice/light
			for (int i = -hw; i <= hw; i++) {
				for (int y = 1; y <= 12; y++) {
					if (!shouldDamage(r, i, y, -hw, 0.04f)) set(w, bb, origin, i, y, -hw, wall(r));
					if (!shouldDamage(r, i, y, hw, 0.04f)) set(w, bb, origin, i, y, hw, wall(r));
					if (!shouldDamage(r, -hw, y, i, 0.04f)) set(w, bb, origin, -hw, y, i, wall(r));
					if (!shouldDamage(r, hw, y, i, 0.04f)) set(w, bb, origin, hw, y, i, wall(r));
				}
			}
			// Ceiling
			fillBox(w, bb, origin, -hw, 12, -hw, hw, 12, hw, wall(r));
			// Interior
			clearBox(w, bb, origin, -hw + 1, 1, -hw + 1, hw - 1, 11, hw - 1);

			// Radiant pillars (light emitting)
			int[][] pillars = {{-10, -10}, {-10, 10}, {10, -10}, {10, 10}, {-5, -5}, {5, -5}, {-5, 5}, {5, 5}, {0, 0}};
			for (int[] p : pillars) {
				for (int y = 1; y <= 11; y++) set(w, bb, origin, p[0], y, p[1], GCBlocks.ARIEL_BASTION_CHISELED.getDefaultState());
			}

			// Entrance (south, slightly broken)
			clearBox(w, bb, origin, -2, 1, -hw, 2, 5, -hw);
			// Debris at entrance
			for (int x = -3; x <= 3; x++) {
				if (r.nextFloat() < 0.4f) set(w, bb, origin, x, 1, -hw + 1, GCBlocks.ARIEL_BASTION_CRACKED.getDefaultState());
			}

			// Ice patches on floor
			for (int x = -hw + 2; x < hw; x += 4) {
				for (int z = -hw + 2; z < hw; z += 4) {
					if (r.nextFloat() < 0.3f) set(w, bb, origin, x, 0, z, Blocks.BLUE_ICE.getDefaultState());
				}
			}

			// West treasure room
			fillBox(w, bb, origin, -hw + 1, 0, -6, -10, 0, 6, GCBlocks.ARIEL_BASTION_CHISELED.getDefaultState());
			Identifier loot = GalacticubeMod.id("chests/ariel_bastion");
			placeChest(w, bb, origin, r, -14, 1, -4, loot);
			placeChest(w, bb, origin, r, -14, 1, 4, loot);

			// East treasure room
			fillBox(w, bb, origin, 10, 0, -6, hw - 1, 0, 6, GCBlocks.ARIEL_BASTION_CHISELED.getDefaultState());
			placeChest(w, bb, origin, r, 14, 1, -4, loot);
			placeChest(w, bb, origin, r, 14, 1, 4, loot);

			// Boss room (north section)
			int bz = 8;
			fillBox(w, bb, origin, -8, 0, bz, 8, 0, hw - 1, GCBlocks.ARIEL_BASTION_CHISELED.getDefaultState());
			// Boss altar
			fillBox(w, bb, origin, -2, 1, hw - 3, 2, 1, hw - 1, GCBlocks.ARIEL_BASTION_BRICKS.getDefaultState());
			set(w, bb, origin, 0, 2, hw - 2, GCBlocks.ARIEL_BASTION_CHISELED.getDefaultState());

			// Spawn boss
			spawnEntity(w, bb, origin, r, 0, 2, hw - 2, GCEntities.LUMINESCENT);

			// Guards
			int[][] guards = {{-6, 1, -10}, {6, 1, -10}, {-8, 1, 4}, {8, 1, 4}, {0, 1, 10}, {-4, 1, 12}, {4, 1, 12}};
			for (int[] g : guards) if (r.nextFloat() < 0.7f) spawnEntity(w, bb, origin, r, g[0], g[1], g[2], GCEntities.FROST_SENTINEL);

			// Spawners
			placeSpawner(w, bb, origin, -8, 1, 0, GCEntities.FROST_SENTINEL);
			placeSpawner(w, bb, origin, 8, 1, 0, GCEntities.FROST_SENTINEL);
			placeSpawner(w, bb, origin, 0, 1, bz + 2, GCEntities.FROST_SENTINEL);

			// Boss chests
			Identifier bossLoot = GalacticubeMod.id("chests/ariel_bastion_boss");
			placeChest(w, bb, origin, r, -6, 1, hw - 2, bossLoot);
			placeChest(w, bb, origin, r, 6, 1, hw - 2, bossLoot);
		}
	}
}

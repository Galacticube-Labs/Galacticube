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

/** Кратерная Гробница Каллисто — древняя гробница в тёмной коре. */
public class CallistoTombStructure extends Structure {
	public static final Codec<CallistoTombStructure> CODEC = createCodec(CallistoTombStructure::new);
	public CallistoTombStructure(Config c) { super(c); }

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
	@Override public StructureType<?> getType() { return GCStructures.CALLISTO_TOMB_TYPE; }

	public static class Piece extends StructurePiece {
		private final BlockPos origin;
		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.CALLISTO_TOMB_PIECE, 0, BlockBox.create(o.add(-18, -10, -26), o.add(18, 16, 26)));
			origin = o;
		}
		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.CALLISTO_TOMB_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}
		@Override protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX()); n.putInt("OY", origin.getY()); n.putInt("OZ", origin.getZ());
		}

		@Override public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
									   Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			BlockPos o = snapToSurface(w, this.origin);
			int wx = 14, wz = 20;
			var bricks = GCBlocks.CALLISTO_TOMB_BRICKS.getDefaultState();
			var cracked = GCBlocks.CALLISTO_TOMB_CRACKED.getDefaultState();
			var chisel = GCBlocks.CALLISTO_TOMB_CHISELED.getDefaultState();
			var crust = GCBlocks.CALLISTO_DARK_CRUST.getDefaultState();

			for (int x = -wx - 2; x <= wx + 2; x++) {
				for (int z = -wz - 2; z <= wz + 2; z++) {
					set(w, bb, o, x, 0, z, crust);
					fillSupport(w, bb, o, x, 0, z, GCBlocks.CALLISTO_STONE.getDefaultState(), 10);
				}
			}
			fillBox(w, bb, o, -wx, 0, -wz, wx, 0, wz, GCBlocks.CALLISTO_STONE.getDefaultState());

			for (int z = -wz; z <= wz; z++)
				for (int y = 1; y <= 8; y++) {
					if (!shouldDamage(r, -wx, y, z, 0.07f)) set(w, bb, o, -wx, y, z, r.nextFloat() < 0.2f ? cracked : bricks);
					if (!shouldDamage(r, wx, y, z, 0.07f)) set(w, bb, o, wx, y, z, r.nextFloat() < 0.2f ? cracked : bricks);
				}
			for (int x = -wx; x <= wx; x++)
				for (int y = 1; y <= 8; y++) {
					if (!shouldDamage(r, x, y, -wz, 0.07f)) set(w, bb, o, x, y, -wz, r.nextFloat() < 0.2f ? cracked : bricks);
					if (!shouldDamage(r, x, y, wz, 0.07f)) set(w, bb, o, x, y, wz, r.nextFloat() < 0.2f ? cracked : bricks);
				}
			fillBox(w, bb, o, -wx, 8, -wz, wx, 8, wz, cracked);
			clearBox(w, bb, o, -wx + 1, 1, -wz + 1, wx - 1, 7, wz - 1);

			int[] cols = {-8, 8};
			for (int px : cols)
				for (int z = -14; z <= 14; z += 7) {
					for (int y = 1; y <= 7; y++) set(w, bb, o, px, y, z, bricks);
					set(w, bb, o, px, 4, z, chisel);
				}
			clearBox(w, bb, o, -2, 1, -wz, 2, 5, -wz);

			fillBox(w, bb, o, -8, 1, 14, 8, 1, wz - 1, chisel);
			fillBox(w, bb, o, -2, 2, 16, 2, 2, 16, bricks);
			clearBox(w, bb, o, -6, 2, 15, 6, 6, wz - 2);
			clearBox(w, bb, o, -2, 2, 14, 2, 5, 14);

			spawnEntity(w, bb, o, r, 0, 3, 17, GCEntities.ANCIENT_KEEPER);
			int[][] guards = {{-6, 1, -12}, {6, 1, -12}, {-6, 1, 0}, {6, 1, 0}, {-4, 2, 17}, {4, 2, 17}};
			for (int[] g : guards) if (r.nextFloat() < 0.7f) spawnEntity(w, bb, o, r, g[0], g[1], g[2], GCEntities.BONE_GUARD);

			Identifier loot = GalacticubeMod.id("chests/callisto_tomb");
			Identifier bossLoot = GalacticubeMod.id("chests/callisto_tomb_boss");
			placeChest(w, bb, o, r, -10, 1, -14, loot);
			placeChest(w, bb, o, r, 10, 1, -14, loot);
			placeChest(w, bb, o, r, -5, 2, wz - 3, bossLoot);
			placeChest(w, bb, o, r, 5, 2, wz - 3, bossLoot);

			placeSpawner(w, bb, o, -8, 1, -8, GCEntities.BONE_GUARD);
			placeSpawner(w, bb, o, 8, 1, -8, GCEntities.BONE_GUARD);
			placeSpawner(w, bb, o, 0, 1, 12, GCEntities.BONE_GUARD);
		}
	}
}

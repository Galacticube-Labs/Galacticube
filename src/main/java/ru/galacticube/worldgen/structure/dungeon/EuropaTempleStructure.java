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

/** Ледяной Храм Европы — замёрзший храм во льду. */
public class EuropaTempleStructure extends Structure {
	public static final Codec<EuropaTempleStructure> CODEC = createCodec(EuropaTempleStructure::new);
	public EuropaTempleStructure(Config c) { super(c); }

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
	@Override public StructureType<?> getType() { return GCStructures.EUROPA_TEMPLE_TYPE; }

	public static class Piece extends StructurePiece {
		private final BlockPos origin;
		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.EUROPA_TEMPLE_PIECE, 0, BlockBox.create(o.add(-22, -12, -28), o.add(22, 22, 28)));
			origin = o;
		}
		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.EUROPA_TEMPLE_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}
		@Override protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX()); n.putInt("OY", origin.getY()); n.putInt("OZ", origin.getZ());
		}

		@Override public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
									   Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			BlockPos o = snapToSurface(w, this.origin);
			int wx = 16, wz = 20;
			var bricks = GCBlocks.EUROPA_TEMPLE_BRICKS.getDefaultState();
			var cracked = GCBlocks.EUROPA_TEMPLE_CRACKED.getDefaultState();
			var chisel = GCBlocks.EUROPA_TEMPLE_CHISELED.getDefaultState();
			var packed = GCBlocks.EUROPA_PACKED_ICE.getDefaultState();
			var frost = GCBlocks.EUROPA_FROST.getDefaultState();

			// Ice plaza approach
			for (int x = -8; x <= 8; x++) {
				for (int z = -wz - 6; z < -wz; z++) {
					set(w, bb, o, x, 0, z, frost);
					fillSupport(w, bb, o, x, 0, z, packed, 8);
				}
			}

			fillBox(w, bb, o, -wx, 0, -wz, wx, 0, wz, packed);
			for (int x = -wx; x <= wx; x++) {
				for (int z = -wz; z <= wz; z++) fillSupport(w, bb, o, x, 0, z, packed, 10);
			}

			for (int x = -wx; x <= wx; x++) {
				for (int y = 1; y <= 11; y++) {
					var st = r.nextFloat() < 0.15f ? cracked : bricks;
					if (!shouldDamage(r, x, y, -wz, 0.05f)) set(w, bb, o, x, y, -wz, st);
					if (!shouldDamage(r, x, y, wz, 0.05f)) set(w, bb, o, x, y, wz, st);
				}
			}
			for (int z = -wz; z <= wz; z++) {
				for (int y = 1; y <= 11; y++) {
					var st = r.nextFloat() < 0.15f ? cracked : bricks;
					if (!shouldDamage(r, -wx, y, z, 0.05f)) set(w, bb, o, -wx, y, z, st);
					if (!shouldDamage(r, wx, y, z, 0.05f)) set(w, bb, o, wx, y, z, st);
				}
			}
			fillBox(w, bb, o, -wx, 11, -wz, wx, 11, wz, GCBlocks.EUROPA_ICE.getDefaultState());
			clearBox(w, bb, o, -wx + 1, 1, -wz + 1, wx - 1, 10, wz - 1);

			int[][] pillars = {{-10, -14}, {-10, -6}, {-10, 2}, {-10, 10}, {-10, 16},
					{10, -14}, {10, -6}, {10, 2}, {10, 10}, {10, 16}};
			for (int[] p : pillars) {
				for (int y = 1; y <= 10; y++) set(w, bb, o, p[0], y, p[1], GCBlocks.EUROPA_ICE.getDefaultState());
				set(w, bb, o, p[0], 5, p[1], chisel);
				set(w, bb, o, p[0], 11, p[1], Blocks.LANTERN.getDefaultState());
			}

			fillBox(w, bb, o, -5, 0, -5, 5, 0, 5, GCBlocks.EUROPA_ICE.getDefaultState());
			fillBox(w, bb, o, -3, 1, -3, 3, 1, 3, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 1, 0, chisel);

			clearBox(w, bb, o, -2, 1, -wz, 2, 5, -wz);
			set(w, bb, o, -3, 3, -wz, chisel);
			set(w, bb, o, 3, 3, -wz, chisel);

			// Boss sanctum
			fillBox(w, bb, o, -7, 1, 12, 7, 1, wz - 1, chisel);
			fillBox(w, bb, o, -2, 2, 15, 2, 2, 15, GCBlocks.EUROPA_ICE.getDefaultState());
			fillBox(w, bb, o, -7, 2, 12, 7, 8, wz - 1, bricks);
			clearBox(w, bb, o, -6, 2, 13, 6, 7, wz - 2);
			clearBox(w, bb, o, -2, 2, 12, 2, 5, 12);

			spawnEntity(w, bb, o, r, 0, 3, 16, GCEntities.CRYOMANCER);
			int[][] guards = {{-6, 1, -14}, {6, 1, -14}, {-6, 1, -4}, {6, 1, -4}, {-6, 1, 6}, {6, 1, 6}, {-4, 2, 16}, {4, 2, 16}};
			for (int[] g : guards) if (r.nextFloat() < 0.7f) spawnEntity(w, bb, o, r, g[0], g[1], g[2], GCEntities.ICE_PHANTOM);
			placeSpawner(w, bb, o, -10, 1, -10, GCEntities.ICE_PHANTOM);
			placeSpawner(w, bb, o, 10, 1, -10, GCEntities.ICE_PHANTOM);
			placeSpawner(w, bb, o, 0, 1, 8, GCEntities.ICE_PHANTOM);

			Identifier loot = GalacticubeMod.id("chests/europa_temple");
			Identifier bossLoot = GalacticubeMod.id("chests/europa_temple_boss");
			placeChest(w, bb, o, r, -12, 1, -16, loot);
			placeChest(w, bb, o, r, 12, 1, -16, loot);
			placeChest(w, bb, o, r, -8, 1, 0, loot);
			placeChest(w, bb, o, r, 8, 1, 0, loot);
			placeChest(w, bb, o, r, -5, 2, wz - 3, bossLoot);
			placeChest(w, bb, o, r, 5, 2, wz - 3, bossLoot);
		}
	}
}

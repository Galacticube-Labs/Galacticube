package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureTemplateManager;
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

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/**
 * DeeDee Void Spire — natural ridge/ice geological formation with a small archive niche.
 */
public class DeedeeVoidSpireStructure extends Structure {
	public static final Codec<DeedeeVoidSpireStructure> CODEC = createCodec(DeedeeVoidSpireStructure::new);

	public DeedeeVoidSpireStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos cp = context.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 18) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 18, 240), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.DEEDEE_VOID_SPIRE_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.DEEDEE_VOID_SPIRE_PIECE, 0,
					BlockBox.create(o.add(-8, -6, -8), o.add(8, 18, 8)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.DEEDEE_VOID_SPIRE_PIECE, n);
			origin = new BlockPos(n.getInt("OX"), n.getInt("OY"), n.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext c, NbtCompound n) {
			n.putInt("OX", origin.getX());
			n.putInt("OY", origin.getY());
			n.putInt("OZ", origin.getZ());
		}

		@Override
		public void generate(StructureWorldAccess w, StructureAccessor sa, ChunkGenerator cg,
							 Random r, BlockBox bb, ChunkPos cp, BlockPos pv) {
			BlockPos o = snapToSurface(w, this.origin);
			BlockState ridge = GCBlocks.DEEDEE_RIDGE.getDefaultState();
			BlockState stone = GCBlocks.DEEDEE_STONE.getDefaultState();
			BlockState ice = GCBlocks.DEEDEE_ICE.getDefaultState();
			BlockState craterIce = GCBlocks.DEEDEE_CRATER_ICE.getDefaultState();
			BlockState chisel = GCBlocks.DEEDEE_ABYSS_CHISELED.getDefaultState();

			// Spire base mound
			for (int x = -5; x <= 5; x++) {
				for (int z = -5; z <= 5; z++) {
					double d = Math.sqrt(x * x + z * z);
					if (d > 5.2) continue;
					int h = (int) Math.max(1, 3 - d * 0.55);
					for (int y = 0; y <= h; y++) {
						BlockState b = y == h ? (d < 2 ? ice : ridge) : stone;
						set(w, bb, o, x, y, z, b);
					}
					fillSupport(w, bb, o, x, 0, z, stone, 12);
				}
			}

			// Rising spire
			int height = 10 + r.nextInt(4);
			for (int y = 1; y <= height; y++) {
				int rad = Math.max(0, 2 - y / 4);
				for (int x = -rad; x <= rad; x++) {
					for (int z = -rad; z <= rad; z++) {
						if (x * x + z * z > rad * rad + 0.2) continue;
						BlockState b = (y > height - 3) ? ice : (y % 3 == 0 ? craterIce : ridge);
						set(w, bb, o, x, y + 2, z, b);
					}
				}
			}
			set(w, bb, o, 0, height + 3, 0, chisel);

			// Side ice veins
			for (int i = 0; i < 5; i++) {
				int vx = r.nextInt(7) - 3;
				int vz = r.nextInt(7) - 3;
				if (vx == 0 && vz == 0) continue;
				set(w, bb, o, vx, 1 + r.nextInt(3), vz, ice);
				set(w, bb, o, vx, 2 + r.nextInt(2), vz, craterIce);
			}

			// Archive niche in the base
			clearBox(w, bb, o, -1, 1, -4, 1, 3, -2);
			set(w, bb, o, 0, 1, -4, Blocks.AIR.getDefaultState());
			set(w, bb, o, 0, 2, -4, Blocks.AIR.getDefaultState());
			set(w, bb, o, -1, 1, -3, chisel);
			set(w, bb, o, 1, 1, -3, GCBlocks.WORKER_CRATE.getDefaultState());
			set(w, bb, o, 0, 3, -3, Blocks.SEA_LANTERN.getDefaultState());

			Identifier loot = GalacticubeMod.id("chests/deedee_void_spire");
			placeChest(w, bb, o, r, 0, 1, -3, loot);
		}
	}
}

package ru.galacticube.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureTemplateManager;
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
import ru.galacticube.worldgen.feature.TitaniaSurfaceReplaceFeature;

import java.util.Optional;

import static ru.galacticube.worldgen.structure.dungeon.DungeonHelper.*;

/**
 * Messina Chasmata canyon scan tripod — terrain survey mission POI.
 */
public class TitaniaCanyonScanStructure extends Structure {
	public static final Codec<TitaniaCanyonScanStructure> CODEC = createCodec(TitaniaCanyonScanStructure::new);

	public TitaniaCanyonScanStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos cp = context.chunkPos();
		int x = cp.getStartX() + 8;
		int z = cp.getStartZ() + 8;
		if (!TitaniaSurfaceReplaceFeature.isNearMessina(x, z, 24)) {
			return Optional.empty();
		}
		int y = context.chunkGenerator().getHeightOnGround(
				x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
		if (y < 25) return Optional.empty();
		BlockPos pos = new BlockPos(x, MathHelper.clamp(y, 25, 240), z);
		return Optional.of(new StructurePosition(pos, c -> c.addPiece(new Piece(context.structureTemplateManager(), pos))));
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.TITANIA_CANYON_SCAN_TYPE;
	}

	public static class Piece extends StructurePiece {
		private final BlockPos origin;

		public Piece(StructureTemplateManager m, BlockPos o) {
			super(GCStructurePieces.TITANIA_CANYON_SCAN_PIECE, 0,
					BlockBox.create(o.add(-4, -2, -4), o.add(4, 8, 4)));
			this.origin = o;
		}

		public Piece(StructureTemplateManager m, NbtCompound n) {
			super(GCStructurePieces.TITANIA_CANYON_SCAN_PIECE, n);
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
			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState pad = GCBlocks.TITANIA_CHASMA_ICE.getDefaultState();

			fillBox(w, bb, o, -3, -1, -3, 3, -1, 3, pad);
			set(w, bb, o, 0, 0, 0, metal);
			set(w, bb, o, 0, 1, 0, metal);
			set(w, bb, o, 0, 2, 0, Blocks.LIGHTNING_ROD.getDefaultState());
			set(w, bb, o, -3, 0, 0, metal);
			set(w, bb, o, 3, 0, 0, metal);
			set(w, bb, o, 0, 0, -3, metal);
			set(w, bb, o, 0, 0, 3, metal);
			set(w, bb, o, -2, 0, -2, Blocks.IRON_BARS.getDefaultState());
			set(w, bb, o, 2, 0, 2, Blocks.IRON_BARS.getDefaultState());
			placeChest(w, bb, o, r, 1, 0, 1, GalacticubeMod.id("chests/titania_canyon_scan"));
		}
	}
}

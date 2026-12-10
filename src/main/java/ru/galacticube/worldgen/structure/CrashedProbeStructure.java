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
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;
import ru.galacticube.content.GCBlocks;

import java.util.Optional;

/**
 * Small surface "crashed probe" debris structure.
 */
public class CrashedProbeStructure extends Structure {
	public static final Codec<CrashedProbeStructure> CODEC = createCodec(CrashedProbeStructure::new);

	public CrashedProbeStructure(Config config) {
		super(config);
	}

	@Override
	public Optional<StructurePosition> getStructurePosition(Context context) {
		ChunkPos chunkPos = context.chunkPos();
		Random random = context.random();
		int x = chunkPos.getStartX() + random.nextInt(16);
		int z = chunkPos.getStartZ() + random.nextInt(16);
		BlockPos pos = new BlockPos(x, 0, z);
		return Optional.of(new StructurePosition(pos, (collector) -> collector.addPiece(new CrashedProbePiece(pos))));
	}

	public static class CrashedProbePiece extends StructurePiece {
		private final BlockPos originXZ;

		public CrashedProbePiece(BlockPos originXZ) {
			super(GCStructurePieces.CRASHED_PROBE_PIECE, 0, BlockBox.create(
					new BlockPos(originXZ.getX() - 8, 0, originXZ.getZ() - 8),
					new BlockPos(originXZ.getX() + 8, 255, originXZ.getZ() + 8)
			));
			this.originXZ = originXZ;
		}

		public CrashedProbePiece(StructureTemplateManager manager, NbtCompound nbt) {
			super(GCStructurePieces.CRASHED_PROBE_PIECE, nbt);
			this.originXZ = new BlockPos(nbt.getInt("OX"), 0, nbt.getInt("OZ"));
		}

		@Override
		protected void writeNbt(StructureContext context, NbtCompound nbt) {
			nbt.putInt("OX", originXZ.getX());
			nbt.putInt("OZ", originXZ.getZ());
		}

		@Override
		public void generate(StructureWorldAccess world, StructureAccessor structureAccessor, ChunkGenerator chunkGenerator, Random random, BlockBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
			int baseY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, originXZ.getX(), originXZ.getZ());
			BlockPos base = new BlockPos(originXZ.getX(), baseY, originXZ.getZ());

			BlockState metal = GCBlocks.ROCKET_METAL.getDefaultState();
			BlockState panel = GCBlocks.ROCKET_PANEL.getDefaultState();

			BlockPos.Mutable m = new BlockPos.Mutable();

			// Debris streak
			for (int i = -3; i <= 3; i++) {
				m.set(base.getX() + i, base.getY(), base.getZ() + i);
				if (chunkBox.contains(m)) world.setBlockState(m, metal, 2);
				m.set(base.getX() + i, base.getY() + 1, base.getZ() + i);
				if (chunkBox.contains(m) && random.nextFloat() < 0.65f) world.setBlockState(m, panel, 2);
			}

			// Small core block
			m.set(base.getX(), base.getY() + 1, base.getZ());
			if (chunkBox.contains(m)) world.setBlockState(m, GCBlocks.WORKER_CONSOLE.getDefaultState(), 2);

			// Smoke marker (campfire to give particles)
			m.set(base.getX() + 1, base.getY(), base.getZ());
			if (chunkBox.contains(m)) world.setBlockState(m, Blocks.SOUL_CAMPFIRE.getDefaultState(), 2);
		}
	}

	@Override
	public StructureType<?> getType() {
		return GCStructures.CRASHED_PROBE_TYPE;
	}
}



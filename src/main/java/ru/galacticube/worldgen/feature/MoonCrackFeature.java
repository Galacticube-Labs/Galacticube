package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/**
 * Carves short fissures on the Moon surface.
 * Writes stay inside the origin chunk so worldgen never touches a far chunk.
 */
public class MoonCrackFeature extends Feature<DefaultFeatureConfig> {
	public MoonCrackFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		ChunkPos originChunk = new ChunkPos(origin);

		// Keep short: long cracks (20–69) crossed multiple chunks and spammed far-chunk errors.
		int length = 6 + context.getRandom().nextInt(7); // 6..12
		int halfWidth = context.getRandom().nextBoolean() ? 0 : 1;
		int depth = 6 + context.getRandom().nextInt(8); // 6..13

		Direction dir = context.getRandom().nextBoolean() ? Direction.EAST : Direction.NORTH;
		int dxStep = dir == Direction.EAST ? 1 : 0;
		int dzStep = dir == Direction.NORTH ? 1 : 0;

		BlockPos.Mutable m = new BlockPos.Mutable();
		boolean carved = false;

		for (int i = 0; i < length; i++) {
			int x = origin.getX() + i * dxStep;
			int z = origin.getZ() + i * dzStep;
			if (!sameChunk(originChunk, x, z)) break;

			int topY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
			BlockState top = world.getBlockState(new BlockPos(x, topY - 1, z));
			if (!(top.isOf(GCBlocks.LUNAR_DUST) || top.isOf(GCBlocks.LUNAR_STONE))) continue;

			for (int wx = -halfWidth; wx <= halfWidth; wx++) {
				for (int wz = -halfWidth; wz <= halfWidth; wz++) {
					int x2 = x + (dir == Direction.EAST ? 0 : wx);
					int z2 = z + (dir == Direction.NORTH ? 0 : wz);
					if (!sameChunk(originChunk, x2, z2)) continue;

					int y2 = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x2, z2);
					int localDepth = depth - (Math.abs(wx) + Math.abs(wz)) * 3;
					localDepth = MathHelper.clamp(localDepth, 3, depth);

					for (int d = 0; d < localDepth; d++) {
						m.set(x2, y2 - d, z2);
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						carved = true;
					}
				}
			}
		}
		return carved;
	}

	private static boolean sameChunk(ChunkPos origin, int x, int z) {
		return (x >> 4) == origin.x && (z >> 4) == origin.z;
	}
}




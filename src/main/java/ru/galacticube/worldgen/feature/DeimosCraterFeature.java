package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/** Shallow small/medium craters on Deimos — no deep pits everywhere. */
public class DeimosCraterFeature extends Feature<DefaultFeatureConfig> {
	public DeimosCraterFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		int radius = 3 + context.getRandom().nextInt(5);
		int maxDepth = Math.max(1, radius / 3);
		int rimMax = Math.max(1, radius / 6);
		ChunkPos originChunk = new ChunkPos(origin);

		BlockState floor = GCBlocks.DEIMOS_STONE.getDefaultState();
		BlockState dust = GCBlocks.DEIMOS_DUST.getDefaultState();
		BlockState rim = GCBlocks.DEIMOS_REGOLITH.getDefaultState();

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > radius) continue;
				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				if ((x >> 4) != originChunk.x || (z >> 4) != originChunk.z) continue;

				int yTop = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				BlockState top = world.getBlockState(new BlockPos(x, yTop - 1, z));
				if (!(top.isOf(GCBlocks.DEIMOS_REGOLITH) || top.isOf(GCBlocks.DEIMOS_STONE)
						|| top.isOf(GCBlocks.DEIMOS_DUST))) {
					continue;
				}

				double t = 1.0 - (dist / radius);
				int depth = MathHelper.floor(t * t * maxDepth);
				int floorY = yTop - depth;
				BlockPos.Mutable m = new BlockPos.Mutable();

				for (int y = yTop; y > floorY; y--) {
					m.set(x, y, z);
					world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
				}

				m.set(x, floorY, z);
				world.setBlockState(m, floor, 2);
				m.set(x, floorY + 1, z);
				world.setBlockState(m, dust, 2);

				if (dist >= radius * 0.85) {
					int rimH = MathHelper.clamp(rimMax, 0, 2);
					for (int i = 0; i < rimH; i++) {
						m.set(x, yTop + i, z);
						world.setBlockState(m, rim, 2);
					}
				}
			}
		}
		return true;
	}
}

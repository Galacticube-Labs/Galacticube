package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/**
 * Volcanic caldera: carved bowl with lava lake and basalt rim.
 */
public class VenusCalderaFeature extends Feature<DefaultFeatureConfig> {
	public VenusCalderaFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		Random random = context.getRandom();

		int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, origin.getX(), origin.getZ());
		var top = world.getBlockState(new BlockPos(origin.getX(), surfaceY - 1, origin.getZ()));
		if (!(top.isOf(GCBlocks.VENUS_DUST) || top.isOf(GCBlocks.VENUS_STONE)
				|| top.isOf(GCBlocks.VENUS_CITADEL_BASALT))) {
			return false;
		}

		int radius = 6 + random.nextInt(7); // 6..12
		int maxDepth = Math.max(4, radius / 2);
		int lavaDepth = 1 + random.nextInt(3);
		ChunkPos originChunk = new ChunkPos(origin);
		BlockPos.Mutable m = new BlockPos.Mutable();

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > radius) continue;

				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				if ((x >> 4) != originChunk.x || (z >> 4) != originChunk.z) continue;
				int yTop = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				double t = 1.0 - (dist / radius);
				int depth = MathHelper.floor(t * t * maxDepth);
				int floorY = yTop - depth;

				for (int y = yTop + 2; y > floorY; y--) {
					m.set(x, y, z);
					world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
				}

				// Lava pool in the inner bowl
				if (dist <= radius * 0.55) {
					for (int i = 0; i < lavaDepth; i++) {
						m.set(x, floorY - i, z);
						world.setBlockState(m, Blocks.LAVA.getDefaultState(), 2);
					}
					m.set(x, floorY - lavaDepth, z);
					world.setBlockState(m, GCBlocks.VENUS_CITADEL_BASALT.getDefaultState(), 2);
				} else {
					m.set(x, floorY, z);
					world.setBlockState(m, GCBlocks.VENUS_CITADEL_BASALT.getDefaultState(), 2);
					if (dist >= radius * 0.78) {
						int rim = 1 + (dist >= radius * 0.92 ? 1 : 0);
						for (int i = 1; i <= rim; i++) {
							m.set(x, floorY + i, z);
							world.setBlockState(m, GCBlocks.VENUS_STONE.getDefaultState(), 2);
						}
						m.set(x, floorY + rim + 1, z);
						world.setBlockState(m, GCBlocks.VENUS_DUST.getDefaultState(), 2);
					}
				}
			}
		}
		return true;
	}
}

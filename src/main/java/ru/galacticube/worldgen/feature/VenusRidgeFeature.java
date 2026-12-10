package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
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
 * Jagged highland ridges / tesserae on Venus.
 */
public class VenusRidgeFeature extends Feature<DefaultFeatureConfig> {
	public VenusRidgeFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		Random random = context.getRandom();

		int centerY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, origin.getX(), origin.getZ());
		var top = world.getBlockState(new BlockPos(origin.getX(), centerY - 1, origin.getZ()));
		if (!(top.isOf(GCBlocks.VENUS_DUST) || top.isOf(GCBlocks.VENUS_STONE)
				|| top.isOf(GCBlocks.VENUS_CITADEL_BASALT))) {
			return false;
		}

		int radius = 6 + random.nextInt(7); // 6..12
		int lift = 3 + random.nextInt(7);   // 3..9
		boolean basaltCap = random.nextBoolean();
		ChunkPos originChunk = new ChunkPos(origin);
		BlockPos.Mutable m = new BlockPos.Mutable();

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > radius) continue;

				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				if ((x >> 4) != originChunk.x || (z >> 4) != originChunk.z) continue;
				int topY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);

				int edge = MathHelper.floor((1.0 - dist / radius) * lift);
				edge = MathHelper.clamp(edge, 0, lift);
				if (edge == 0) continue;

				// jaggedness
				if (random.nextInt(5) == 0) {
					edge = Math.max(1, edge - 1 - random.nextInt(2));
				}

				for (int h = 0; h < edge; h++) {
					m.set(x, topY + h, z);
					world.setBlockState(m, GCBlocks.VENUS_STONE.getDefaultState(), 2);
				}
				m.set(x, topY + edge, z);
				if (basaltCap && dist < radius * 0.45) {
					world.setBlockState(m, GCBlocks.VENUS_CITADEL_BASALT.getDefaultState(), 2);
				} else {
					world.setBlockState(m, GCBlocks.VENUS_DUST.getDefaultState(), 2);
				}
			}
		}
		return true;
	}
}

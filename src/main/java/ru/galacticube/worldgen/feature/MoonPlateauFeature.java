package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/**
 * Creates small elevated plateaus on the Moon surface.
 */
public class MoonPlateauFeature extends Feature<DefaultFeatureConfig> {
	public MoonPlateauFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();

		int radius = 5 + context.getRandom().nextInt(6); // 5..10
		int lift = 2 + context.getRandom().nextInt(5);   // 2..6
		ChunkPos originChunk = new ChunkPos(origin);

		int centerY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, origin.getX(), origin.getZ());
		BlockState top = world.getBlockState(new BlockPos(origin.getX(), centerY - 1, origin.getZ()));
		if (!(top.isOf(GCBlocks.LUNAR_DUST) || top.isOf(GCBlocks.LUNAR_STONE))) return false;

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

				// Build up
				for (int h = 0; h < edge; h++) {
					m.set(x, topY + h, z);
					world.setBlockState(m, GCBlocks.LUNAR_STONE.getDefaultState(), 2);
				}
				// Dust cap
				m.set(x, topY + edge, z);
				world.setBlockState(m, GCBlocks.LUNAR_DUST.getDefaultState(), 2);
			}
		}
		return true;
	}
}




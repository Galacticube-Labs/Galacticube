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

/** Impact craters and (rarely) large basins on Mercury. */
public class MercuryCraterFeature extends Feature<DefaultFeatureConfig> {
	public MercuryCraterFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		boolean basin = context.getRandom().nextInt(8) == 0;
		int radius = basin ? (14 + context.getRandom().nextInt(10)) : (5 + context.getRandom().nextInt(7));
		int maxDepth = basin ? Math.max(6, radius / 2) : Math.max(2, radius / 3);
		int rimMax = Math.max(1, radius / 5);
		ChunkPos originChunk = new ChunkPos(origin);

		int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, origin.getX(), origin.getZ());
		boolean polar = MercurySurfaceReplaceFeature.isPolarBand(origin.getX(), origin.getZ());

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > radius) continue;
				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				if ((x >> 4) != originChunk.x || (z >> 4) != originChunk.z) continue;

				int yTop = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				BlockState top = world.getBlockState(new BlockPos(x, yTop - 1, z));
				if (!(top.isOf(GCBlocks.MERCURY_DUST) || top.isOf(GCBlocks.MERCURY_STONE) || top.isOf(GCBlocks.MERCURY_ICE))) {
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
				world.setBlockState(m, GCBlocks.MERCURY_STONE.getDefaultState(), 2);
				// Permanently shadowed deep floors → polar ice
				boolean deepShadow = depth >= maxDepth - 1 && dist <= radius * 0.45;
				if ((polar && deepShadow) || (basin && deepShadow && polar)) {
					m.set(x, floorY + 1, z);
					world.setBlockState(m, GCBlocks.MERCURY_ICE.getDefaultState(), 2);
				} else {
					m.set(x, floorY + 1, z);
					world.setBlockState(m, GCBlocks.MERCURY_DUST.getDefaultState(), 2);
				}

				if (dist >= radius * 0.82) {
					int rim = MathHelper.floor((dist - radius * 0.82) / (radius * 0.18) * rimMax);
					rim = MathHelper.clamp(rimMax - rim, 0, rimMax);
					for (int i = 0; i < rim; i++) {
						m.set(x, yTop + i, z);
						world.setBlockState(m, GCBlocks.MERCURY_DUST.getDefaultState(), 2);
					}
				}
			}
		}
		return true;
	}
}

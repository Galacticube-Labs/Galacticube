package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import net.minecraft.world.Heightmap;
import net.minecraft.block.Blocks;
import ru.galacticube.content.GCBlocks;

public class MoonCraterFeature extends Feature<DefaultFeatureConfig> {
	public MoonCraterFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();

		// Find surface at origin
		int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, origin.getX(), origin.getZ());
		BlockPos surfacePos = new BlockPos(origin.getX(), surfaceY, origin.getZ());

		int radius = 4 + context.getRandom().nextInt(5); // 4..8
		int maxDepth = Math.max(2, radius / 3);
		int rimMax = Math.max(1, radius / 6);
		ChunkPos originChunk = new ChunkPos(origin);

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > radius) continue;

				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				if ((x >> 4) != originChunk.x || (z >> 4) != originChunk.z) continue;
				int yTop = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);

				// Only operate on our moon surface (avoid random overworld if biome leaks)
				BlockState topState = world.getBlockState(new BlockPos(x, yTop - 1, z));
				if (!(topState.isOf(GCBlocks.LUNAR_DUST) || topState.isOf(GCBlocks.LUNAR_STONE))) continue;

				double t = 1.0 - (dist / radius);
				// Bowl curve: stronger near center
				int depth = MathHelper.floor(t * t * maxDepth);

				int floorY = yTop - depth;
				BlockPos.Mutable m = new BlockPos.Mutable();

				// Carve down to floor
				for (int y = yTop; y > floorY; y--) {
					m.set(x, y, z);
					world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
				}

				// Ensure crater floor has stone + dust skin
				m.set(x, floorY, z);
				world.setBlockState(m, GCBlocks.LUNAR_STONE.getDefaultState(), 2);
				m.set(x, floorY + 1, z);
				world.setBlockState(m, GCBlocks.LUNAR_DUST.getDefaultState(), 2);

				// Rim (small raise near edge)
				if (dist >= radius * 0.85) {
					int rim = MathHelper.floor((dist - radius * 0.85) / (radius * 0.15) * rimMax);
					rim = MathHelper.clamp(rimMax - rim, 0, rimMax);
					for (int i = 0; i < rim; i++) {
						m.set(x, yTop + i, z);
						world.setBlockState(m, GCBlocks.LUNAR_DUST.getDefaultState(), 2);
					}
				}

				// Rare moon_rock in crater floor
				if (dist <= radius * 0.5 && context.getRandom().nextInt(45) == 0) {
					m.set(x, floorY, z);
					world.setBlockState(m, GCBlocks.MOON_ROCK.getDefaultState(), 2);
				}
			}
		}
		return true;
	}
}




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
 * Io volcanic relief inside volcanic-center cells: caldera bowls, lava lakes,
 * sulfur rims, and tall rocky pillars. Fresh lava is rare.
 */
public class IoVolcanicReliefFeature extends Feature<DefaultFeatureConfig> {
	public IoVolcanicReliefFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		Random random = context.getRandom();

		if (!IoSurfaceReplaceFeature.isVolcanicCenter(origin.getX(), origin.getZ())) {
			// Still place sparse pillars on sulfur plains
			if (random.nextInt(5) == 0) {
				return placePillar(world, origin, random);
			}
			return false;
		}

		int mode = random.nextInt(3);
		if (mode == 0) return carveCaldera(world, origin, random, true);
		if (mode == 1) return carveCaldera(world, origin, random, false);
		return placePillar(world, origin, random);
	}

	private static boolean carveCaldera(StructureWorldAccess world, BlockPos origin, Random random, boolean freshLava) {
		int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, origin.getX(), origin.getZ());
		var top = world.getBlockState(new BlockPos(origin.getX(), surfaceY - 1, origin.getZ()));
		if (!isIoSurface(top)) return false;

		int radius = 5 + random.nextInt(6);
		int maxDepth = Math.max(3, radius / 2);
		int lavaDepth = freshLava ? 1 + random.nextInt(2) : 0;
		ChunkPos chunk = new ChunkPos(origin);
		BlockPos.Mutable m = new BlockPos.Mutable();

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > radius) continue;
				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				if ((x >> 4) != chunk.x || (z >> 4) != chunk.z) continue;

				int yTop = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				double t = 1.0 - (dist / radius);
				int depth = MathHelper.floor(t * t * maxDepth);
				int floorY = yTop - depth;

				for (int y = yTop + 2; y > floorY; y--) {
					m.set(x, y, z);
					world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
				}

				if (dist <= radius * 0.5) {
					if (freshLava && lavaDepth > 0) {
						for (int i = 0; i < lavaDepth; i++) {
							m.set(x, floorY - i, z);
							world.setBlockState(m, Blocks.LAVA.getDefaultState(), 2);
						}
						m.set(x, floorY - lavaDepth, z);
						world.setBlockState(m, GCBlocks.IO_BASALT.getDefaultState(), 2);
					} else {
						m.set(x, floorY, z);
						world.setBlockState(m, GCBlocks.IO_LAVA_ROCK.getDefaultState(), 2);
						if (random.nextFloat() < 0.15f) {
							m.set(x, floorY + 1, z);
							world.setBlockState(m, GCBlocks.IO_SULFUR_DARK.getDefaultState(), 2);
						}
					}
				} else if (dist >= radius * 0.72) {
					m.set(x, floorY, z);
					world.setBlockState(m, GCBlocks.IO_BASALT.getDefaultState(), 2);
					int rim = dist >= radius * 0.9 ? 2 : 1;
					for (int i = 1; i <= rim; i++) {
						m.set(x, floorY + i, z);
						world.setBlockState(m, i == rim
								? GCBlocks.IO_SULFUR_ORANGE.getDefaultState()
								: GCBlocks.IO_LAVA_ROCK.getDefaultState(), 2);
					}
				} else {
					m.set(x, floorY, z);
					world.setBlockState(m, GCBlocks.IO_SULFUR_DARK.getDefaultState(), 2);
				}
			}
		}
		return true;
	}

	private static boolean placePillar(StructureWorldAccess world, BlockPos origin, Random random) {
		int x = origin.getX();
		int z = origin.getZ();
		int baseY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z) - 1;
		if (baseY < 40) return false;
		var base = world.getBlockState(new BlockPos(x, baseY, z));
		if (!isIoSurface(base)) return false;

		int height = 4 + random.nextInt(7);
		int radius = 1 + (height > 7 ? 1 : 0);
		BlockPos.Mutable m = new BlockPos.Mutable();
		for (int dy = 0; dy <= height; dy++) {
			int r = Math.max(0, radius - dy / 4);
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					if (dx * dx + dz * dz > r * r + 1) continue;
					m.set(x + dx, baseY + dy, z + dz);
					var st = dy > height - 2
							? GCBlocks.IO_SULFUR_ORANGE.getDefaultState()
							: (random.nextFloat() < 0.35f
							? GCBlocks.IO_LAVA_ROCK.getDefaultState()
							: GCBlocks.IO_BASALT.getDefaultState());
					world.setBlockState(m, st, 2);
				}
			}
		}
		return true;
	}

	private static boolean isIoSurface(net.minecraft.block.BlockState s) {
		return s.isOf(GCBlocks.IO_SULFUR_YELLOW) || s.isOf(GCBlocks.IO_SULFUR_ORANGE)
				|| s.isOf(GCBlocks.IO_SULFUR_DARK) || s.isOf(GCBlocks.IO_DUST)
				|| s.isOf(GCBlocks.IO_STONE) || s.isOf(GCBlocks.IO_BASALT)
				|| s.isOf(GCBlocks.IO_LAVA_ROCK);
	}
}

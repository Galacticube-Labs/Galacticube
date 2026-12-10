package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/**
 * Post-processes amplified Venus terrain:
 * - venus_dust / venus_stone crust
 * - keep lava seas; turn leftover water into lava
 * - basalt / citadel basalt rings along lava shores
 */
public class VenusSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public VenusSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		Random random = context.getRandom();

		BlockPos.Mutable m = new BlockPos.Mutable();

		int startX = origin.getX() & ~15;
		int startZ = origin.getZ() & ~15;
		int bottomY = world.getBottomY();

		BlockState dust = GCBlocks.VENUS_DUST.getDefaultState();
		BlockState stone = GCBlocks.VENUS_STONE.getDefaultState();
		BlockState basalt = GCBlocks.VENUS_CITADEL_BASALT.getDefaultState();
		BlockState lava = Blocks.LAVA.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;

				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;

				int minY = Math.max(bottomY + 1, surfaceY - 48);
				boolean nearLava = false;

				// Fluids + deep replace
				for (int y = surfaceY + 4; y >= minY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isOf(Blocks.BEDROCK)) continue;

					if (s.isOf(Blocks.WATER) || s.isOf(Blocks.LAVA)) {
						world.setBlockState(m, lava, 2);
						nearLava = true;
						continue;
					}
					if (s.isAir() || SurfaceReplaceUtil.isModBlock(s)) continue;

					if (y >= surfaceY - 2) {
						// top crust decided after shore pass
					} else {
						world.setBlockState(m, stone, 2);
					}
				}

				// Shore detection: any lava within 1 block horizontally at/near surface
				if (!nearLava) {
					outer:
					for (int ox = -1; ox <= 1; ox++) {
						for (int oz = -1; oz <= 1; oz++) {
							if (ox == 0 && oz == 0) continue;
							int ny = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x + ox, z + oz);
							for (int dy = -2; dy <= 1; dy++) {
								BlockState n = world.getBlockState(m.set(x + ox, ny + dy, z + oz));
								if (n.isOf(Blocks.LAVA) || n.isOf(Blocks.WATER)) {
									nearLava = true;
									break outer;
								}
							}
						}
					}
				}

				// Surface skin
				for (int y = surfaceY; y >= surfaceY - 3 && y >= minY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isAir() || s.isOf(Blocks.BEDROCK) || s.isOf(Blocks.LAVA)) continue;
					if (SurfaceReplaceUtil.isModBlock(s) && !s.isOf(GCBlocks.VENUS_STONE)
							&& !s.isOf(GCBlocks.VENUS_DUST) && !s.isOf(GCBlocks.VENUS_CITADEL_BASALT)) {
						continue;
					}
					if (nearLava && y >= surfaceY - 1) {
						world.setBlockState(m, basalt, 2);
					} else if (y == surfaceY || y == surfaceY - 1) {
						world.setBlockState(m, dust, 2);
					} else {
						world.setBlockState(m, stone, 2);
					}
				}

				// Occasional scorched basalt patches inland
				if (!nearLava && random.nextInt(28) == 0) {
					m.set(x, surfaceY, z);
					if (!world.getBlockState(m).isOf(Blocks.LAVA)) {
						world.setBlockState(m, basalt, 2);
						m.set(x, surfaceY - 1, z);
						if (!world.getBlockState(m).isAir()) {
							world.setBlockState(m, stone, 2);
						}
					}
				}
			}
		}
		return true;
	}
}

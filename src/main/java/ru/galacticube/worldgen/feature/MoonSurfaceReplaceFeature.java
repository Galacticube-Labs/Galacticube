package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/**
 * Post-processes vanilla noise terrain into a Moon surface:
 * - replaces top 3 blocks with lunar_dust
 * - replaces a deeper band with lunar_stone
 * - removes water/lava (vacuum)
 */
public class MoonSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public MoonSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();

		BlockPos.Mutable m = new BlockPos.Mutable();

		// Process entire chunk to remove all water/lava and replace with moon blocks
		int startX = origin.getX() & ~15;
		int startZ = origin.getZ() & ~15;
		int bottomY = world.getBottomY();
		int topY = world.getTopY();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;

				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;

				// Process entire column from surface down to bottom
				for (int y = surfaceY; y >= bottomY + 1; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					
					// Remove all fluids (water/lava) - vacuum on moon
					if (isFluid(s)) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						continue;
					}
					
					if (s.isAir()) continue;
					if (s.isOf(Blocks.BEDROCK)) continue;

					// Skip blocks that belong to galacticube mod (structures, already placed)
					if (SurfaceReplaceUtil.isModBlock(s)) continue;

					// Replace blocks with moon blocks
					// Top 3 blocks => dust, everything else => lunar stone
					if (y >= surfaceY - 3) {
						world.setBlockState(m, GCBlocks.LUNAR_DUST.getDefaultState(), 2);
					} else {
						world.setBlockState(m, GCBlocks.LUNAR_STONE.getDefaultState(), 2);
					}
				}
			}
		}
		return true;
	}

	private static boolean isFluid(BlockState s) {
		Block b = s.getBlock();
		return b == Blocks.WATER || b == Blocks.LAVA;
	}
}



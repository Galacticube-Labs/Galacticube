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

/** Iapetus: bright ice vs dark regolith hemispheres (by world X). */
public class IapetusSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public IapetusSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState bright = GCBlocks.IAPETUS_BRIGHT_ICE.getDefaultState();
		BlockState dark = GCBlocks.IAPETUS_DARK_REGOLITH.getDefaultState();
		BlockState stone = GCBlocks.IAPETUS_STONE.getDefaultState();
		BlockState ore = GCBlocks.CASSINI_REGOLITH_ORE.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;

				boolean darkSide = isDarkHemisphere(x);

				for (int y = surfaceY; y > bottomY; y--) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (s.isOf(Blocks.BEDROCK)) continue;
					if (!s.getFluidState().isEmpty()) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						continue;
					}
					if (s.isAir()) continue;
					if (SurfaceReplaceUtil.isModBlock(s)) continue;

					int depth = surfaceY - y;
					if (depth <= 3) {
						world.setBlockState(m, darkSide ? dark : bright, 2);
					} else {
						world.setBlockState(m, stone, 2);
					}
				}

				if (darkSide && random.nextFloat() < 0.035f) {
					m.set(x, surfaceY - 2 - random.nextInt(5), z);
					if (world.getBlockState(m).isOf(GCBlocks.IAPETUS_STONE)
							|| world.getBlockState(m).isOf(GCBlocks.IAPETUS_DARK_REGOLITH)) {
						world.setBlockState(m, ore, 2);
					}
				}
			}
		}
		return true;
	}

	/** Leading hemisphere dark for x in even 2048-band. */
	public static boolean isDarkHemisphere(int x) {
		return Math.floorMod(x, 2048) < 1024;
	}
}

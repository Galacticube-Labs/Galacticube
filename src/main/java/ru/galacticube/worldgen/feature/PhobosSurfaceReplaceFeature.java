package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/** Phobos: rocky regolith, uneven patches, irregular potato-like surface feel. */
public class PhobosSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public PhobosSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState regolith = GCBlocks.PHOBOS_REGOLITH.getDefaultState();
		BlockState stone = GCBlocks.PHOBOS_STONE.getDefaultState();
		BlockState craterRock = GCBlocks.PHOBOS_CRATER_ROCK.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;

				// Low-frequency undulation so the surface is not a flat same-texture sheet
				float undulation = MathHelper.sin(x * 0.07f) * MathHelper.cos(z * 0.09f);
				boolean rockyPatch = undulation > 0.35f || ((x * 31 + z * 17) & 7) == 0;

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
					if (depth <= 2) {
						world.setBlockState(m, rockyPatch && depth == 0 ? craterRock : regolith, 2);
					} else if (depth <= 5 && rockyPatch && random.nextFloat() < 0.4f) {
						world.setBlockState(m, craterRock, 2);
					} else {
						world.setBlockState(m, stone, 2);
					}
				}
			}
		}
		return true;
	}
}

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

/** Deimos: darker, smoother dusty surface — distinct from Phobos. */
public class DeimosSurfaceReplaceFeature extends Feature<DefaultFeatureConfig> {
	public DeimosSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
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

		BlockState regolith = GCBlocks.DEIMOS_REGOLITH.getDefaultState();
		BlockState dust = GCBlocks.DEIMOS_DUST.getDefaultState();
		BlockState stone = GCBlocks.DEIMOS_STONE.getDefaultState();

		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				if (surfaceY <= bottomY + 5) continue;

				float soft = MathHelper.sin(x * 0.04f + z * 0.05f);
				boolean dustyTop = soft > -0.15f || random.nextFloat() < 0.55f;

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
					if (depth == 0) {
						world.setBlockState(m, dustyTop ? dust : regolith, 2);
					} else if (depth <= 4) {
						world.setBlockState(m, regolith, 2);
					} else {
						world.setBlockState(m, stone, 2);
					}
				}
			}
		}
		return true;
	}
}

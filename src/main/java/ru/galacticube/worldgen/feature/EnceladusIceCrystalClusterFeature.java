package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/**
 * Places small clusters of {@code enceladus_ice_crystal_block} on the surface of Enceladus.
 * Kept simple and deterministic per feature placement call.
 */
public class EnceladusIceCrystalClusterFeature extends Feature<DefaultFeatureConfig> {
	public EnceladusIceCrystalClusterFeature(Codec<DefaultFeatureConfig> codec) {
		super(codec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		Random rnd = context.getRandom();
		BlockPos origin = context.getOrigin();

		int x = origin.getX();
		int z = origin.getZ();
		int y = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);

		// y from heightmap = first air; crystals sit on the solid below
		BlockPos below = new BlockPos(x, y - 1, z);
		BlockPos base = new BlockPos(x, y, z);

		BlockState belowState = world.getBlockState(below);
		if (!(belowState.isOf(GCBlocks.ENCELADUS_STONE)
				|| belowState.isOf(GCBlocks.ENCELADUS_DUST)
				|| belowState.isOf(GCBlocks.ENCELADUS_ICE)
				|| belowState.isOf(GCBlocks.ENCELADUS_FROST)
				|| belowState.isOf(GCBlocks.ENCELADUS_PACKED_ICE))) {
			return false;
		}
		if (!world.getBlockState(base).isAir()) {
			return false;
		}

		BlockState crystal = GCBlocks.ENCELADUS_ICE_CRYSTAL_BLOCK.getDefaultState();
		boolean placed = false;

		// Main pillar (1..3 blocks tall)
		int height = 1 + rnd.nextInt(3);
		for (int i = 0; i < height; i++) {
			BlockPos p = base.up(i);
			if (world.getBlockState(p).isAir()) {
				world.setBlockState(p, crystal, 2);
				placed = true;
			}
		}

		// Side shards (0..3)
		int shards = rnd.nextInt(4);
		for (int i = 0; i < shards; i++) {
			int dx = rnd.nextInt(3) - 1;
			int dz = rnd.nextInt(3) - 1;
			int dy = rnd.nextInt(2); // 0..1
			if (dx == 0 && dz == 0) continue;

			BlockPos p = base.add(dx, dy, dz);
			if (world.getBlockState(p).isAir() && world.getBlockState(p.down()).isSolidBlock(world, p.down())) {
				world.setBlockState(p, crystal, 2);
				placed = true;
			}
		}

		return placed;
	}
}


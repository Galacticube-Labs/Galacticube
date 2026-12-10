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
 * Rare nitrogen geyser vents with dark deposit rings; frost samples drop from the vent block.
 */
public class TritonGeyserFeature extends Feature<DefaultFeatureConfig> {
	public TritonGeyserFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		Random random = context.getRandom();

		if (random.nextFloat() > 0.35f) return false;

		int x = origin.getX();
		int z = origin.getZ();
		int airY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
		int groundY = findSolidSurface(world, x, z, airY);
		if (groundY < 40) return false;

		BlockState ground = world.getBlockState(new BlockPos(x, groundY, z));
		if (!isTritonSurface(ground)) return false;

		BlockState geyser = GCBlocks.TRITON_GEYSER.getDefaultState();
		BlockState dark = GCBlocks.TRITON_DARK_DEPOSIT.getDefaultState();
		BlockState frost = GCBlocks.TRITON_FROST.getDefaultState();
		BlockPos.Mutable m = new BlockPos.Mutable();

		int radius = 2 + random.nextInt(2);
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				if (dx * dx + dz * dz > radius * radius) continue;
				m.set(x + dx, groundY, z + dz);
				if (isTritonSurface(world.getBlockState(m))) {
					world.setBlockState(m, dark, 2);
				}
			}
		}

		m.set(x, groundY + 1, z);
		world.setBlockState(m, geyser, 2);
		m.set(x, groundY + 2, z);
		if (world.getBlockState(m).isAir()) {
			world.setBlockState(m, frost, 2);
		}

		// Rare frost sample drop item entity is awkward in worldgen — leave a sample block cache as frost + chest-free
		// Drop as item via breaking frost near geyser; also stash item in a small cache pile
		if (random.nextFloat() < 0.55f) {
			m.set(x + 1, groundY + 1, z);
			if (world.getBlockState(m).isAir()) {
				world.setBlockState(m, frost, 2);
			}
		}
		return true;
	}

	private static int findSolidSurface(StructureWorldAccess world, int x, int z, int airY) {
		BlockPos.Mutable m = new BlockPos.Mutable();
		int bottom = world.getBottomY() + 5;
		for (int y = airY - 1; y >= bottom; y--) {
			m.set(x, y, z);
			BlockState s = world.getBlockState(m);
			if (s.isAir() || !s.getFluidState().isEmpty()) continue;
			if (s.isOf(GCBlocks.TRITON_GEYSER)) continue;
			return y;
		}
		return -1;
	}

	private static boolean isTritonSurface(BlockState s) {
		return s.isOf(GCBlocks.TRITON_STONE)
				|| s.isOf(GCBlocks.TRITON_DUST)
				|| s.isOf(GCBlocks.TRITON_ICE)
				|| s.isOf(GCBlocks.TRITON_FROST)
				|| s.isOf(GCBlocks.TRITON_DARK_DEPOSIT);
	}
}

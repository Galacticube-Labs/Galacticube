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
 * Ice cone + short plume vent. Must run after {@link EnceladusSurfaceReplaceFeature}
 * so the cone sits on the real ice shell (not the pre-replace heightmap).
 */
public class EnceladusCryovolcanoFeature extends Feature<DefaultFeatureConfig> {
	public EnceladusCryovolcanoFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		Random random = context.getRandom();

		int x = origin.getX();
		int z = origin.getZ();
		if (!EnceladusSurfaceReplaceFeature.isSouthPole(z) && random.nextFloat() > 0.08f) {
			return false;
		}

		// WORLD_SURFACE_WG = first air above top solid — ground is y - 1
		int airY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
		int groundY = findSolidSurface(world, x, z, airY);
		if (groundY < 40) return false;

		BlockState ground = world.getBlockState(new BlockPos(x, groundY, z));
		if (!isEnceladusSurface(ground)) return false;

		BlockState ice = GCBlocks.ENCELADUS_ICE.getDefaultState();
		BlockState packed = GCBlocks.ENCELADUS_PACKED_ICE.getDefaultState();
		BlockState plume = GCBlocks.ENCELADUS_PLUME.getDefaultState();
		BlockState salt = GCBlocks.PLUME_SALT_ORE.getDefaultState();
		BlockPos.Mutable m = new BlockPos.Mutable();

		int radius = 3 + random.nextInt(3);
		int height = 4 + random.nextInt(4);

		// Solid cone anchored on groundY (no floating gap)
		for (int dy = 0; dy < height; dy++) {
			int r = Math.max(1, radius - dy / 2);
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					if (dx * dx + dz * dz > r * r) continue;
					m.set(x + dx, groundY + 1 + dy, z + dz);
					world.setBlockState(m, dy < height / 2 ? packed : ice, 2);
				}
			}
		}

		// Hollow vent through the tip only; short plume above the cone (not a floating spike)
		int ventTop = groundY + height;
		for (int dy = height / 2; dy <= height; dy++) {
			m.set(x, groundY + 1 + dy, z);
			world.setBlockState(m, plume, 2);
		}
		int plumeH = 2 + random.nextInt(3);
		for (int dy = 1; dy <= plumeH; dy++) {
			m.set(x, ventTop + dy, z);
			world.setBlockState(m, plume, 2);
		}
		if (random.nextFloat() < 0.55f) {
			m.set(x + 1, groundY + 1, z);
			world.setBlockState(m, salt, 2);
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
			if (s.isOf(GCBlocks.ENCELADUS_PLUME)) continue;
			return y;
		}
		return -1;
	}

	private static boolean isEnceladusSurface(BlockState s) {
		return s.isOf(GCBlocks.ENCELADUS_ICE)
				|| s.isOf(GCBlocks.ENCELADUS_PACKED_ICE)
				|| s.isOf(GCBlocks.ENCELADUS_FROST)
				|| s.isOf(GCBlocks.ENCELADUS_FISSURE)
				|| s.isOf(GCBlocks.ENCELADUS_DUST)
				|| s.isOf(GCBlocks.ENCELADUS_STONE)
				|| s.isOf(GCBlocks.ORGANIC_ICE);
	}
}

package ru.galacticube.galacticson.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

import java.util.function.Supplier;

/** Floating rocks for Son/Alpha-Son asteroid belts. */
public class GalacticsonAsteroidFeature extends Feature<DefaultFeatureConfig> {
	private final Supplier<Block> stone;
	private final Supplier<Block> dust;

	public GalacticsonAsteroidFeature(Codec<DefaultFeatureConfig> codec, Supplier<Block> stone, Supplier<Block> dust) {
		super(codec);
		this.stone = stone;
		this.dust = dust;
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		Random rnd = context.getRandom();
		BlockPos origin = context.getOrigin();
		BlockState stoneS = stone.get().getDefaultState();
		BlockState dustS = dust.get().getDefaultState();
		BlockPos.Mutable m = new BlockPos.Mutable();
		int asteroids = 1 + rnd.nextInt(3);
		for (int i = 0; i < asteroids; i++) {
			int cx = origin.getX() + rnd.nextInt(16);
			int cy = MathHelper.clamp(origin.getY() + rnd.nextInt(17) - 8, 24, 220);
			int cz = origin.getZ() + rnd.nextInt(16);
			int rx = 3 + rnd.nextInt(5);
			int ry = 2 + rnd.nextInt(4);
			int rz = 3 + rnd.nextInt(5);
			for (int dx = -rx; dx <= rx; dx++) {
				for (int dy = -ry; dy <= ry; dy++) {
					for (int dz = -rz; dz <= rz; dz++) {
						double nx = dx / (double) Math.max(1, rx);
						double ny = dy / (double) Math.max(1, ry);
						double nz = dz / (double) Math.max(1, rz);
						if (nx * nx + ny * ny + nz * nz > 1.0) continue;
						m.set(cx + dx, cy + dy, cz + dz);
						if (!world.isChunkLoaded(m) || !world.getBlockState(m).isAir()) continue;
						boolean crust = nx * nx + ny * ny + nz * nz > 0.7;
						world.setBlockState(m, crust ? dustS : stoneS, 2);
					}
				}
			}
		}
		return true;
	}
}

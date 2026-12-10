package ru.galacticube.content.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/**
 * Active nitrogen geyser vent on Triton — client particles of ice/dust upward.
 */
public class TritonGeyserBlock extends Block {
	public TritonGeyserBlock(Settings settings) {
		super(settings);
	}

	@Override
	public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
		if (random.nextInt(2) != 0) return;
		double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
		double y = pos.getY() + 1.05;
		double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.35;
		world.addParticle(ParticleTypes.CLOUD, x, y, z, 0.0, 0.12 + random.nextDouble() * 0.08, 0.0);
		world.addParticle(ParticleTypes.SNOWFLAKE, x, y, z, 0.0, 0.18 + random.nextDouble() * 0.1, 0.0);
		if (random.nextInt(3) == 0) {
			world.addParticle(ParticleTypes.WHITE_ASH, x, y + 0.2, z, 0.0, 0.05, 0.0);
		}
	}
}

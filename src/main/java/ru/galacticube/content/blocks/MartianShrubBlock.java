package ru.galacticube.content.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import ru.galacticube.content.GCBlocks;

/**
 * Low Martian scrub — decorative cross plant that grows on Mars surface blocks.
 * Outline height ~0.625 blocks (within 0.4–0.8).
 */
public class MartianShrubBlock extends PlantBlock {
	private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 10.0, 14.0);

	public MartianShrubBlock(Settings settings) {
		super(settings);
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

	@Override
	protected boolean canPlantOnTop(BlockState floor, BlockView world, BlockPos pos) {
		return floor.isOf(GCBlocks.MARS_DUST)
				|| floor.isOf(GCBlocks.MARS_STONE)
				|| floor.isOf(GCBlocks.MARS_SNOW);
	}
}

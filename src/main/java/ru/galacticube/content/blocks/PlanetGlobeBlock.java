package ru.galacticube.content.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import org.jetbrains.annotations.Nullable;

/** Desk globe — spherical BER + metal stand (planet face from galactic-map icons). */
public class PlanetGlobeBlock extends BlockWithEntity {
	/** Base + side post (+X) + arm + cube volume. */
	private static final VoxelShape SHAPE = VoxelShapes.union(
			Block.createCuboidShape(3, 0, 3, 13, 1.5, 13),
			Block.createCuboidShape(11.5, 1.5, 6.5, 14, 10, 9.5),
			Block.createCuboidShape(5, 8.5, 6.5, 12.5, 11, 9.5),
			Block.createCuboidShape(4, 6, 4, 12, 14.5, 12)
	);

	private final Identifier planetTexture;

	public PlanetGlobeBlock(Settings settings, Identifier planetTexture) {
		super(settings);
		this.planetTexture = planetTexture;
	}

	public Identifier getPlanetTexture() {
		return planetTexture;
	}

	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new PlanetGlobeBlockEntity(pos, state);
	}

	@Override
	public BlockRenderType getRenderType(BlockState state) {
		// Stand + sphere drawn by BER; JSON only supplies particle.
		return BlockRenderType.ENTITYBLOCK_ANIMATED;
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}
}

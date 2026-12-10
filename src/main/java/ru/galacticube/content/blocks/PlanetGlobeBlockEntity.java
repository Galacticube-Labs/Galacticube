package ru.galacticube.content.blocks;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.content.GCBlockEntities;

public class PlanetGlobeBlockEntity extends BlockEntity {
	public PlanetGlobeBlockEntity(BlockPos pos, BlockState state) {
		super(GCBlockEntities.PLANET_GLOBE, pos, state);
	}
}

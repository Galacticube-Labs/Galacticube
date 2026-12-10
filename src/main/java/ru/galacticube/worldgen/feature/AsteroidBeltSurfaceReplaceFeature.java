package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import ru.galacticube.content.GCBlocks;

public class AsteroidBeltSurfaceReplaceFeature extends MoonSurfaceReplaceFeatureBase {
	public AsteroidBeltSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	protected BlockState getDustBlock() {
		return GCBlocks.ASTEROID_DUST.getDefaultState();
	}

	@Override
	protected BlockState getStoneBlock() {
		return GCBlocks.ASTEROID_STONE.getDefaultState();
	}
}


package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import ru.galacticube.content.GCBlocks;

public class RheaSurfaceReplaceFeature extends MoonSurfaceReplaceFeatureBase {
	public RheaSurfaceReplaceFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	protected BlockState getDustBlock() {
		return GCBlocks.RHEA_ICE.getDefaultState();
	}

	@Override
	protected BlockState getStoneBlock() {
		return GCBlocks.RHEA_STONE.getDefaultState();
	}
}


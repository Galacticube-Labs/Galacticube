package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import ru.galacticube.content.GCBlocks;

/** Floating ice-rock chunks in Saturn's rings (void field like the asteroid belt). */
public class SaturnRingsFieldFeature extends AsteroidFieldFeature {
	public SaturnRingsFieldFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	protected BlockState stoneState() {
		return GCBlocks.SATURN_RING_STONE.getDefaultState();
	}

	@Override
	protected BlockState dustState() {
		return GCBlocks.SATURN_RING_DUST.getDefaultState();
	}
}

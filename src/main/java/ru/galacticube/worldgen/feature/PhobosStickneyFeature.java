package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/**
 * Stickney crater — large landmark near spawn (not a random small pit).
 * Center fixed at world (96, 48) so it is visible after landing at (0, y, 0).
 */
public class PhobosStickneyFeature extends Feature<DefaultFeatureConfig> {
	public static final int CENTER_X = 96;
	public static final int CENTER_Z = 48;
	public static final int RADIUS = 28;

	public PhobosStickneyFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		ChunkPos chunk = new ChunkPos(context.getOrigin());
		int minX = CENTER_X - RADIUS;
		int maxX = CENTER_X + RADIUS;
		int minZ = CENTER_Z - RADIUS;
		int maxZ = CENTER_Z + RADIUS;
		int cMinX = chunk.getStartX();
		int cMaxX = chunk.getEndX();
		int cMinZ = chunk.getStartZ();
		int cMaxZ = chunk.getEndZ();
		if (cMaxX < minX || cMinX > maxX || cMaxZ < minZ || cMinZ > maxZ) {
			return false;
		}

		BlockPos center = new BlockPos(CENTER_X, 0, CENTER_Z);
		PhobosCraterFeature.carveCrater(world, center, RADIUS, 14, 5, true);
		return true;
	}
}

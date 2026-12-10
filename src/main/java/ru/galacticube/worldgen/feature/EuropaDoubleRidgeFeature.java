package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/**
 * Europa double ridges along lineae — twin ice walls with a trough between them.
 * Always sits on solid surface ice (no floating frost/ice columns).
 */
public class EuropaDoubleRidgeFeature extends Feature<DefaultFeatureConfig> {
	public EuropaDoubleRidgeFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		Random random = context.getRandom();
		ChunkPos chunk = new ChunkPos(origin);

		int ox = origin.getX();
		int oz = origin.getZ();
		if (!EuropaSurfaceReplaceFeature.isLinea(ox, oz)) return false;
		if (EuropaSurfaceReplaceFeature.isChaosTerrain(ox, oz)) return false;

		boolean alongZ = Math.floorMod(oz + ox / 5, 56) < 3
				|| Math.floorMod(oz + ox / 5, 56) > 53;
		int length = 5 + random.nextInt(6);
		int height = 2 + random.nextInt(2); // 2–3, shorter = fewer float bugs
		int halfGap = 1;

		BlockState ridge = GCBlocks.EUROPA_PACKED_ICE.getDefaultState();
		BlockState crest = GCBlocks.EUROPA_FROST.getDefaultState();
		BlockState trough = GCBlocks.EUROPA_LINEAE.getDefaultState();
		BlockPos.Mutable m = new BlockPos.Mutable();
		boolean placed = false;

		for (int i = 0; i < length; i++) {
			int x = alongZ ? ox : ox + i;
			int z = alongZ ? oz + i : oz;
			if (!sameChunk(chunk, x, z)) break;

			int solidY = solidTopY(world, x, z);
			if (solidY < 40) continue;

			// Trough replaces surface only (never a floating block in air)
			m.set(x, solidY, z);
			world.setBlockState(m, trough, 2);

			for (int side = -1; side <= 1; side += 2) {
				int rx = alongZ ? x + side * (halfGap + 1) : x;
				int rz = alongZ ? z : z + side * (halfGap + 1);
				if (!sameChunk(chunk, rx, rz)) continue;
				int baseY = solidTopY(world, rx, rz);
				if (baseY < 40) continue;
				if (!isEuropaSurface(world.getBlockState(new BlockPos(rx, baseY, rz)))) continue;

				for (int dy = 1; dy <= height; dy++) {
					m.set(rx, baseY + dy, rz);
					// Only stack on solid (previous ridge block or surface)
					BlockState below = world.getBlockState(m.down());
					if (below.isAir()) break;
					world.setBlockState(m, dy == height ? crest : ridge, 2);
					placed = true;
				}
			}
		}
		// Clean floating frost/ice this feature (or neighbors) may have left
		EuropaSurfaceReplaceFeature.removeFloatingIce(
				world, origin.getX() & ~15, origin.getZ() & ~15, world.getBottomY());
		return placed;
	}

	private static int solidTopY(StructureWorldAccess world, int x, int z) {
		int top = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z) - 1;
		BlockPos.Mutable m = new BlockPos.Mutable(x, top, z);
		for (int i = 0; i < 8 && m.getY() > world.getBottomY() + 4; i++) {
			BlockState s = world.getBlockState(m);
			if (!s.isAir() && !s.getCollisionShape(world, m).isEmpty()) return m.getY();
			m.setY(m.getY() - 1);
		}
		return top;
	}

	private static boolean isEuropaSurface(BlockState s) {
		return s.isOf(GCBlocks.EUROPA_FROST) || s.isOf(GCBlocks.EUROPA_ICE)
				|| s.isOf(GCBlocks.EUROPA_PACKED_ICE) || s.isOf(GCBlocks.EUROPA_LINEAE)
				|| s.isOf(GCBlocks.EUROPA_CHAOS) || s.isOf(GCBlocks.EUROPA_DUST)
				|| s.isOf(GCBlocks.EUROPA_STONE);
	}

	private static boolean sameChunk(ChunkPos origin, int x, int z) {
		return (x >> 4) == origin.x && (z >> 4) == origin.z;
	}
}

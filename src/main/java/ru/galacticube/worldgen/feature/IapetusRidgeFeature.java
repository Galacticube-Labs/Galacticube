package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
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
 * Equatorial mountain ridge wrapping Iapetus.
 * Each column sits on solid ground — never stacks from the air heightmap cell.
 */
public class IapetusRidgeFeature extends Feature<DefaultFeatureConfig> {
	public IapetusRidgeFeature(Codec<DefaultFeatureConfig> configCodec) {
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
		// Equator band by Z
		int band = Math.floorMod(oz, 1024);
		if (band > 48 && band < 976) return false;

		int solid0 = solidTopY(world, ox, oz);
		if (solid0 < 40) return false;
		if (!isIapetusSurface(world.getBlockState(new BlockPos(ox, solid0, oz)))) return false;

		BlockState ridge = GCBlocks.IAPETUS_RIDGE_ROCK.getDefaultState();
		BlockState stone = GCBlocks.IAPETUS_STONE.getDefaultState();
		BlockPos.Mutable m = new BlockPos.Mutable();

		int h = 6 + random.nextInt(8); // 6–13
		int w = 2 + random.nextInt(2);
		boolean placed = false;

		// Columns first, then stack up — so a missing support stops that column only
		for (int dx = -w; dx <= w; dx++) {
			for (int dz = -w; dz <= w; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > w + 0.5) continue;
				int x = ox + dx;
				int z = oz + dz;
				if ((x >> 4) != chunk.x || (z >> 4) != chunk.z) continue;

				int base = solidTopY(world, x, z);
				if (base < 40) continue;
				BlockState ground = world.getBlockState(new BlockPos(x, base, z));
				if (!isIapetusSurface(ground)
						&& !ground.isOf(GCBlocks.IAPETUS_RIDGE_ROCK)
						&& !ground.isOf(GCBlocks.IAPETUS_STONE)) {
					continue;
				}

				// Taper height toward edges
				int localH = Math.max(2, h - (int) (dist * 2));
				for (int dy = 0; dy < localH; dy++) {
					m.set(x, base + dy, z);
					if (dy > 0) {
						BlockState below = world.getBlockState(m.down());
						if (below.isAir() || below.getCollisionShape(world, m.down()).isEmpty()) break;
					}
					world.setBlockState(m, dy < localH - 2 ? ridge : stone, 2);
					placed = true;
				}
			}
		}

		if (placed) {
			int sx = ox & ~15;
			int sz = oz & ~15;
			int bottom = world.getBottomY();
			removeFloating(world, sx, sz, bottom);
			removeFloating(world, sx, sz, bottom);
		}
		return placed;
	}

	static void removeFloating(StructureWorldAccess world, int startX, int startZ, int bottomY) {
		BlockPos.Mutable m = new BlockPos.Mutable();
		int minY = bottomY + 4;
		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int top = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z) + 2;
				for (int y = minY; y <= top; y++) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (!isLoose(s)) continue;
					if (world.getBlockState(m.down()).isAir()) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					}
				}
			}
		}
	}

	private static boolean isLoose(BlockState s) {
		return s.isOf(GCBlocks.IAPETUS_RIDGE_ROCK) || s.isOf(GCBlocks.IAPETUS_STONE)
				|| s.isOf(GCBlocks.IAPETUS_BRIGHT_ICE) || s.isOf(GCBlocks.IAPETUS_DARK_REGOLITH);
	}

	private static boolean isIapetusSurface(BlockState s) {
		return s.isOf(GCBlocks.IAPETUS_BRIGHT_ICE) || s.isOf(GCBlocks.IAPETUS_DARK_REGOLITH)
				|| s.isOf(GCBlocks.IAPETUS_STONE) || s.isOf(GCBlocks.IAPETUS_RIDGE_ROCK);
	}

	private static int solidTopY(StructureWorldAccess world, int x, int z) {
		int top = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z) - 1;
		BlockPos.Mutable m = new BlockPos.Mutable(x, top, z);
		for (int i = 0; i < 16 && m.getY() > world.getBottomY() + 4; i++) {
			BlockState s = world.getBlockState(m);
			if (!s.isAir() && !s.getCollisionShape(world, m).isEmpty()) return m.getY();
			m.setY(m.getY() - 1);
		}
		return top;
	}
}

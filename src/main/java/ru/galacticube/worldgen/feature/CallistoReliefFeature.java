package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;

/**
 * Callisto relief: fresh craters with bright ejecta, degraded old craters,
 * and multi-ring impact basins (Valhalla-style).
 */
public class CallistoReliefFeature extends Feature<DefaultFeatureConfig> {
	public CallistoReliefFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		Random random = context.getRandom();

		int ox = origin.getX();
		int oz = origin.getZ();
		boolean changed = false;

		if (CallistoSurfaceReplaceFeature.isMultiRingBasin(ox, oz)) {
			changed |= carveMultiRingBasin(world, origin, random);
		} else {
			int roll = random.nextInt(10);
			if (roll < 3) changed |= carveFreshCrater(world, origin, random);
			else if (roll < 6) changed |= carveOldCrater(world, origin, random);
		}

		if (changed) {
			int sx = ox & ~15;
			int sz = oz & ~15;
			int bottom = world.getBottomY();
			// Two passes so stacked floaters (rim + ejecta) cascade down
			removeFloating(world, sx, sz, bottom);
			removeFloating(world, sx, sz, bottom);
		}
		return changed;
	}

	private static boolean carveFreshCrater(StructureWorldAccess world, BlockPos origin, Random random) {
		int solid0 = solidTopY(world, origin.getX(), origin.getZ());
		var top = world.getBlockState(new BlockPos(origin.getX(), solid0, origin.getZ()));
		if (!isCallistoSurface(top)) return false;

		int radius = 3 + random.nextInt(5);
		int maxDepth = Math.max(2, radius / 2);
		ChunkPos chunk = new ChunkPos(origin);
		BlockPos.Mutable m = new BlockPos.Mutable();
		BlockState crust = GCBlocks.CALLISTO_DARK_CRUST.getDefaultState();
		BlockState ejecta = GCBlocks.CALLISTO_EJECTA.getDefaultState();
		BlockState rim = GCBlocks.CALLISTO_RIM.getDefaultState();
		BlockState ice = GCBlocks.CALLISTO_ICE.getDefaultState();

		for (int dx = -radius - 3; dx <= radius + 3; dx++) {
			for (int dz = -radius - 3; dz <= radius + 3; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				if ((x >> 4) != chunk.x || (z >> 4) != chunk.z) continue;

				int solid = solidTopY(world, x, z);
				if (solid < 40) continue;

				if (dist <= radius) {
					double t = 1.0 - dist / radius;
					int depth = MathHelper.floor(t * t * maxDepth);
					int floorY = solid - depth;
					// Dig only solid crust — never leave a floating shell
					for (int y = solid; y > floorY; y--) {
						m.set(x, y, z);
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					}
					m.set(x, floorY, z);
					world.setBlockState(m, dist < radius * 0.3 ? ice : crust, 2);
					if (dist >= radius * 0.75) {
						placeOnSolid(world, m, x, floorY + 1, z, rim);
					}
				} else if (dist <= radius + 3) {
					// Bright ejecta blanket — replace surface only, never float
					m.set(x, solid, z);
					if (isCallistoSurface(world.getBlockState(m))) {
						m.set(x, solid - 1, z);
						if (isSolidSupport(world, m)) {
							m.set(x, solid, z);
							world.setBlockState(m, ejecta, 2);
						}
					}
				}
			}
		}
		return true;
	}

	private static boolean carveOldCrater(StructureWorldAccess world, BlockPos origin, Random random) {
		int solid0 = solidTopY(world, origin.getX(), origin.getZ());
		var top = world.getBlockState(new BlockPos(origin.getX(), solid0, origin.getZ()));
		if (!isCallistoSurface(top)) return false;

		int radius = 4 + random.nextInt(6);
		int maxDepth = Math.max(1, radius / 3); // shallower — eroded
		ChunkPos chunk = new ChunkPos(origin);
		BlockPos.Mutable m = new BlockPos.Mutable();
		BlockState crust = GCBlocks.CALLISTO_DARK_CRUST.getDefaultState();
		BlockState rim = GCBlocks.CALLISTO_RIM.getDefaultState();

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz * 0.85); // slightly irregular
				if (dist > radius) continue;
				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				if ((x >> 4) != chunk.x || (z >> 4) != chunk.z) continue;

				int solid = solidTopY(world, x, z);
				if (solid < 40) continue;
				double t = 1.0 - dist / radius;
				int depth = MathHelper.floor(t * t * maxDepth);
				// Broken rim — skip some rim cells
				if (dist > radius * 0.7 && random.nextFloat() < 0.35f) continue;

				int floorY = solid - depth;
				for (int y = solid; y > floorY; y--) {
					m.set(x, y, z);
					world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
				}
				m.set(x, floorY, z);
				world.setBlockState(m, crust, 2);
				if (dist >= radius * 0.8 && random.nextFloat() < 0.5f) {
					placeOnSolid(world, m, x, floorY + 1, z, rim);
				}

				// Nested mini-crater chance
				if (dist < 2 && random.nextFloat() < 0.4f) {
					m.set(x, floorY, z);
					world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					m.set(x, floorY - 1, z);
					world.setBlockState(m, crust, 2);
				}
			}
		}
		return true;
	}

	/**
	 * Multi-ring basin: concentric rings carved within the current chunk only.
	 * Full basin spans ~90 blocks; each chunk paints its slice.
	 */
	private static boolean carveMultiRingBasin(StructureWorldAccess world, BlockPos origin, Random random) {
		int[] c = CallistoSurfaceReplaceFeature.basinCenter(origin.getX(), origin.getZ());
		int cx = c[0];
		int cz = c[1];
		ChunkPos chunk = new ChunkPos(origin);
		BlockPos.Mutable m = new BlockPos.Mutable();
		BlockState crust = GCBlocks.CALLISTO_DARK_CRUST.getDefaultState();
		BlockState rim = GCBlocks.CALLISTO_RIM.getDefaultState();
		BlockState ejecta = GCBlocks.CALLISTO_EJECTA.getDefaultState();
		BlockState ice = GCBlocks.CALLISTO_ICE.getDefaultState();

		int[] rings = {18, 32, 48, 68}; // concentric ring radii
		boolean any = false;

		int minX = chunk.getStartX();
		int maxX = chunk.getEndX();
		int minZ = chunk.getStartZ();
		int maxZ = chunk.getEndZ();

		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				double dist = Math.sqrt((x - cx) * (x - cx) + (z - cz) * (z - cz));
				if (dist > 90) continue;

				int solid = solidTopY(world, x, z);
				if (solid < 40) continue;

				// Central floor depression
				if (dist < 14) {
					int dig = 2 + (int) ((1.0 - dist / 14.0) * 3);
					for (int d = 0; d < dig; d++) {
						m.set(x, solid - d, z);
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					}
					m.set(x, solid - dig, z);
					world.setBlockState(m, dist < 6 ? ice : crust, 2);
					any = true;
					continue;
				}

				// Ring ridges — max 1 block tall, always on solid support
				boolean onRing = false;
				for (int ring : rings) {
					if (Math.abs(dist - ring) < 1.6) {
						onRing = true;
						m.set(x, solid - 1, z);
						boolean supported = isSolidSupport(world, m);
						m.set(x, solid, z);
						if (supported || isCallistoSurface(world.getBlockState(m))) {
							world.setBlockState(m, rim, 2);
							if (random.nextFloat() < 0.45f) {
								placeOnSolid(world, m, x, solid + 1, z, random.nextFloat() < 0.4f ? ejecta : rim);
							}
						}
						any = true;
						break;
					}
				}
				if (onRing) continue;

				// Inter-ring floors slightly lowered
				for (int i = 0; i < rings.length; i++) {
					int inner = i == 0 ? 14 : rings[i - 1];
					int outer = rings[i];
					if (dist > inner + 1.6 && dist < outer - 1.6) {
						m.set(x, solid, z);
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
						m.set(x, solid - 1, z);
						world.setBlockState(m, crust, 2);
						any = true;
						break;
					}
				}
			}
		}
		return any;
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

	private static void placeOnSolid(StructureWorldAccess world, BlockPos.Mutable m, int x, int y, int z, BlockState state) {
		m.set(x, y, z);
		if (!world.getBlockState(m).isAir() && !isLoose(world.getBlockState(m))) return;
		m.set(x, y - 1, z);
		if (!isSolidSupport(world, m)) return;
		m.set(x, y, z);
		world.setBlockState(m, state, 2);
	}

	private static boolean isSolidSupport(StructureWorldAccess world, BlockPos pos) {
		BlockState s = world.getBlockState(pos);
		return !s.isAir() && !s.getCollisionShape(world, pos).isEmpty();
	}

	private static boolean isLoose(BlockState s) {
		return s.isOf(GCBlocks.CALLISTO_EJECTA) || s.isOf(GCBlocks.CALLISTO_FROST)
				|| s.isOf(GCBlocks.CALLISTO_ICE) || s.isOf(GCBlocks.CALLISTO_RIM)
				|| s.isOf(GCBlocks.CALLISTO_DARK_CRUST);
	}

	private static boolean isCallistoSurface(BlockState s) {
		return s.isOf(GCBlocks.CALLISTO_DARK_CRUST) || s.isOf(GCBlocks.CALLISTO_STONE)
				|| s.isOf(GCBlocks.CALLISTO_ICE) || s.isOf(GCBlocks.CALLISTO_EJECTA)
				|| s.isOf(GCBlocks.CALLISTO_RIM) || s.isOf(GCBlocks.CALLISTO_FROST);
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

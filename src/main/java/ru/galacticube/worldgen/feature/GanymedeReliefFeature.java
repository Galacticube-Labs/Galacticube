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
 * Ganymede relief: parallel groove troughs, twin ice ridges, and ancient craters
 * on dark terrain.
 */
public class GanymedeReliefFeature extends Feature<DefaultFeatureConfig> {
	public GanymedeReliefFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		BlockPos origin = context.getOrigin();
		Random random = context.getRandom();

		int ox = origin.getX();
		int oz = origin.getZ();

		if (GanymedeSurfaceReplaceFeature.isDarkTerrain(ox, oz)) {
			if (random.nextInt(3) == 0) return carveCrater(world, origin, random);
			return false;
		}

		boolean changed = false;
		if (GanymedeSurfaceReplaceFeature.isGrooveBand(ox, oz)) {
			changed |= digGroove(world, origin, random);
			changed |= placeRidgePair(world, origin, random);
		} else if (random.nextInt(8) == 0) {
			changed |= placeCrossingRidge(world, origin, random);
		} else {
			return false;
		}
		removeFloatingIce(world, ox & ~15, oz & ~15, world.getBottomY());
		return changed;
	}

	private static boolean digGroove(StructureWorldAccess world, BlockPos origin, Random random) {
		ChunkPos chunk = new ChunkPos(origin);
		boolean alongZ = Math.floorMod(origin.getZ() + origin.getX() / 6, 40) < 4
				|| Math.floorMod(origin.getZ() + origin.getX() / 6, 40) > 36;
		int length = 6 + random.nextInt(8);
		BlockState groove = GCBlocks.GANYMEDE_GROOVE.getDefaultState();
		BlockPos.Mutable m = new BlockPos.Mutable();
		boolean any = false;

		for (int i = 0; i < length; i++) {
			int x = alongZ ? origin.getX() : origin.getX() + i;
			int z = alongZ ? origin.getZ() + i : origin.getZ();
			if ((x >> 4) != chunk.x || (z >> 4) != chunk.z) break;
			if (!GanymedeSurfaceReplaceFeature.isGrooveBand(x, z)) continue;

			// Solid ground only — never dig from floating ridge/frost tips
			int baseY = solidTopY(world, x, z);
			if (baseY < 40) continue;
			m.set(x, baseY, z);
			if (!isBrightSurface(world.getBlockState(m))) continue;
			if (world.getBlockState(m.down()).isAir()) continue;

			int dig = GanymedeSurfaceReplaceFeature.isGrooveTrough(x, z) ? 2 : 1;
			for (int d = 0; d < dig; d++) {
				m.set(x, baseY - d, z);
				BlockState cur = world.getBlockState(m);
				if (cur.isAir() || cur.isOf(Blocks.BEDROCK)) break;
				world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
			}
			int floorY = baseY - dig;
			m.set(x, floorY, z);
			if (world.getBlockState(m).isAir() || world.getBlockState(m.down()).isAir()) {
				// Ensure a solid floor under the trough
				m.set(x, floorY, z);
				world.setBlockState(m, groove, 2);
				if (world.getBlockState(m.down()).isAir()) {
					m.set(x, floorY - 1, z);
					world.setBlockState(m, GCBlocks.GANYMEDE_ICE.getDefaultState(), 2);
				}
			} else {
				world.setBlockState(m, groove, 2);
			}
			any = true;
		}
		return any;
	}

	private static boolean placeRidgePair(StructureWorldAccess world, BlockPos origin, Random random) {
		ChunkPos chunk = new ChunkPos(origin);
		boolean alongZ = Math.floorMod(origin.getZ() + origin.getX() / 6, 40) < 4
				|| Math.floorMod(origin.getZ() + origin.getX() / 6, 40) > 36;
		int length = 5 + random.nextInt(6);
		int height = 2 + random.nextInt(2);
		BlockState ridge = GCBlocks.GANYMEDE_RIDGE.getDefaultState();
		BlockState frost = GCBlocks.GANYMEDE_FROST.getDefaultState();
		BlockPos.Mutable m = new BlockPos.Mutable();
		boolean any = false;

		for (int i = 0; i < length; i++) {
			int x = alongZ ? origin.getX() : origin.getX() + i;
			int z = alongZ ? origin.getZ() + i : origin.getZ();
			if ((x >> 4) != chunk.x || (z >> 4) != chunk.z) break;

			for (int side = -1; side <= 1; side += 2) {
				int rx = alongZ ? x + side * 2 : x;
				int rz = alongZ ? z : z + side * 2;
				if ((rx >> 4) != chunk.x || (rz >> 4) != chunk.z) continue;
				if (GanymedeSurfaceReplaceFeature.isDarkTerrain(rx, rz)) continue;

				int baseY = solidTopY(world, rx, rz);
				if (baseY < 40) continue;
				m.set(rx, baseY, rz);
				if (!isBrightSurface(world.getBlockState(m))) continue;
				if (world.getBlockState(m.down()).isAir()) continue;
				// Don't stack ridges on already-raised ridge/frost tips
				if (world.getBlockState(m).isOf(GCBlocks.GANYMEDE_RIDGE)
						|| world.getBlockState(m).isOf(GCBlocks.GANYMEDE_FROST)) continue;

				for (int dy = 1; dy <= height; dy++) {
					m.set(rx, baseY + dy, rz);
					if (world.getBlockState(m.down()).isAir()) break;
					world.setBlockState(m, dy == height ? frost : ridge, 2);
					any = true;
				}
			}
		}
		return any;
	}

	private static boolean placeCrossingRidge(StructureWorldAccess world, BlockPos origin, Random random) {
		// Short ridge spur where the two groove families cross
		int x = origin.getX();
		int z = origin.getZ();
		int bandA = Math.floorMod(z + x / 6, 40);
		int bandB = Math.floorMod(x - z / 5, 52);
		boolean nearA = bandA < 5 || bandA > 35;
		boolean nearB = bandB < 4 || bandB > 48;
		if (!(nearA && nearB)) return false;
		return placeRidgePair(world, origin, random);
	}

	private static boolean carveCrater(StructureWorldAccess world, BlockPos origin, Random random) {
		int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, origin.getX(), origin.getZ());
		var top = world.getBlockState(new BlockPos(origin.getX(), surfaceY - 1, origin.getZ()));
		if (!(top.isOf(GCBlocks.GANYMEDE_DARK) || top.isOf(GCBlocks.GANYMEDE_STONE)
				|| top.isOf(GCBlocks.GANYMEDE_ICE))) {
			return false;
		}

		int radius = 4 + random.nextInt(6);
		int maxDepth = Math.max(2, radius / 2);
		ChunkPos chunk = new ChunkPos(origin);
		BlockPos.Mutable m = new BlockPos.Mutable();
		BlockState dark = GCBlocks.GANYMEDE_DARK.getDefaultState();
		BlockState ice = GCBlocks.GANYMEDE_ICE.getDefaultState();

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > radius) continue;
				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				if ((x >> 4) != chunk.x || (z >> 4) != chunk.z) continue;

				int yTop = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				double t = 1.0 - dist / radius;
				int depth = MathHelper.floor(t * t * maxDepth);
				int floorY = yTop - depth;

				for (int y = yTop + 1; y > floorY; y--) {
					m.set(x, y, z);
					world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
				}
				m.set(x, floorY, z);
				world.setBlockState(m, dist < radius * 0.35 ? ice : dark, 2);
				if (dist >= radius * 0.78) {
					m.set(x, floorY + 1, z);
					world.setBlockState(m, dark, 2);
				}
			}
		}
		return true;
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

	private static boolean isBrightSurface(BlockState s) {
		return s.isOf(GCBlocks.GANYMEDE_BRIGHT_ICE) || s.isOf(GCBlocks.GANYMEDE_ICE)
				|| s.isOf(GCBlocks.GANYMEDE_FROST) || s.isOf(GCBlocks.GANYMEDE_GROOVE)
				|| s.isOf(GCBlocks.GANYMEDE_RIDGE) || s.isOf(GCBlocks.GANYMEDE_STONE);
	}

	/** Bottom-up cleanup so stacked floaters cascade. */
	static void removeFloatingIce(StructureWorldAccess world, int startX, int startZ, int bottomY) {
		BlockPos.Mutable m = new BlockPos.Mutable();
		int minY = bottomY + 4;
		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = startX + dx;
				int z = startZ + dz;
				int top = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z);
				for (int y = minY; y <= top; y++) {
					m.set(x, y, z);
					BlockState s = world.getBlockState(m);
					if (!isLooseIce(s)) continue;
					if (world.getBlockState(m.down()).isAir()) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 2);
					}
				}
			}
		}
	}

	private static boolean isLooseIce(BlockState s) {
		return s.isOf(GCBlocks.GANYMEDE_GROOVE)
				|| s.isOf(GCBlocks.GANYMEDE_RIDGE)
				|| s.isOf(GCBlocks.GANYMEDE_FROST)
				|| s.isOf(GCBlocks.GANYMEDE_BRIGHT_ICE)
				|| s.isOf(GCBlocks.GANYMEDE_ICE);
	}
}

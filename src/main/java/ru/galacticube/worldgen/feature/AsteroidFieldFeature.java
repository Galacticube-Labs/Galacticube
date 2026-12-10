package ru.galacticube.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.PlanetOreVariants;

/**
 * Sparse floating asteroids in void space — separate rocks, not one fused mass.
 * All blocks stay inside the origin chunk to avoid "setBlock in a far chunk".
 */
public class AsteroidFieldFeature extends Feature<DefaultFeatureConfig> {
	public AsteroidFieldFeature(Codec<DefaultFeatureConfig> configCodec) {
		super(configCodec);
	}

	@Override
	public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		StructureWorldAccess world = context.getWorld();
		Random rnd = context.getRandom();
		BlockPos origin = context.getOrigin();

		// Keep some empty pockets, but belt should feel populated
		if (rnd.nextFloat() > 0.88f) return false;

		ChunkPos chunk = new ChunkPos(origin);
		int minX = chunk.getStartX();
		int maxX = chunk.getEndX();
		int minZ = chunk.getStartZ();
		int maxZ = chunk.getEndZ();

		// Several separate rocks per placement (placement count is high)
		int asteroids = 1 + rnd.nextInt(3); // 1–3
		if (rnd.nextFloat() < 0.25f) asteroids++; // occasionally 2–4

		BlockState stone = stoneState();
		BlockState dust = dustState();
		BlockState iron = oreOr(PlanetOreVariants.asteroid("iron"), GCBlocks.LUNAR_IRON_ORE);
		BlockState titanium = oreOr(PlanetOreVariants.asteroid("titanium"), GCBlocks.TITANIUM_ORE);
		BlockState nickel = oreOr(PlanetOreVariants.asteroid("nickel"), GCBlocks.NICKEL_ORE);
		BlockState uranium = oreOr(PlanetOreVariants.asteroid("uranium"), GCBlocks.URANIUM_ORE);

		BlockPos.Mutable m = new BlockPos.Mutable();
		int[] lastCx = {Integer.MIN_VALUE};
		int[] lastCy = {Integer.MIN_VALUE};
		int[] lastCz = {Integer.MIN_VALUE};

		boolean any = false;
		for (int i = 0; i < asteroids; i++) {
			float roll = rnd.nextFloat();
			int rx, ry, rz;
			if (roll < 0.55f) {
				rx = 1 + rnd.nextInt(2); // 1–2
				ry = 1 + rnd.nextInt(2);
				rz = 1 + rnd.nextInt(2);
			} else if (roll < 0.90f) {
				rx = 2 + rnd.nextInt(2); // 2–3
				ry = 2 + rnd.nextInt(2);
				rz = 2 + rnd.nextInt(2);
			} else {
				rx = 3 + rnd.nextInt(2); // 3–4 rare
				ry = 2 + rnd.nextInt(2);
				rz = 3 + rnd.nextInt(2);
			}

			int margin = Math.max(rx, rz) + 1;
			int spanX = 16 - margin * 2;
			int spanZ = 16 - margin * 2;
			if (spanX < 1 || spanZ < 1) continue;

			int cx, cy, cz;
			int tries = 0;
			do {
				cx = minX + margin + rnd.nextInt(spanX);
				cy = MathHelper.clamp(32 + rnd.nextInt(180), 32, 220);
				cz = minZ + margin + rnd.nextInt(spanZ);
				tries++;
			} while (tries < 12 && lastCx[0] != Integer.MIN_VALUE
					&& dist2(cx, cy, cz, lastCx[0], lastCy[0], lastCz[0]) < 9 * 9);

			lastCx[0] = cx;
			lastCy[0] = cy;
			lastCz[0] = cz;

			boolean rich = rnd.nextFloat() < 0.45f;

			for (int dx = -rx; dx <= rx; dx++) {
				for (int dy = -ry; dy <= ry; dy++) {
					for (int dz = -rz; dz <= rz; dz++) {
						int px = cx + dx;
						int pz = cz + dz;
						if (px < minX || px > maxX || pz < minZ || pz > maxZ) continue;

						double nx = dx / (double) Math.max(1, rx);
						double ny = dy / (double) Math.max(1, ry);
						double nz = dz / (double) Math.max(1, rz);
						double d = nx * nx + ny * ny + nz * nz;
						double noise = (rnd.nextDouble() - 0.5) * 0.22;
						if (d + noise > 1.0) continue;

						m.set(px, cy + dy, pz);
						if (!world.getBlockState(m).isAir()) continue;

						boolean crust = d + noise > 0.68;
						BlockState place;
						if (crust) {
							place = rnd.nextFloat() < 0.7f ? dust : stone;
						} else if (rich && d < 0.40 && rnd.nextFloat() < 0.18f) {
							float oreRoll = rnd.nextFloat();
							if (oreRoll < 0.40f) place = iron;
							else if (oreRoll < 0.65f) place = nickel;
							else if (oreRoll < 0.85f) place = titanium;
							else place = uranium;
						} else {
							place = stone;
						}
						world.setBlockState(m, place, 2);
						any = true;
					}
				}
			}

			// Tiny debris only — stay inside chunk, no bridges between rocks
			if (rx >= 3 && rnd.nextFloat() < 0.4f) {
				for (int j = 0; j < 2 + rnd.nextInt(3); j++) {
					int px = MathHelper.clamp(cx + rnd.nextInt(rx * 2 + 3) - rx - 1, minX, maxX);
					int py = cy + rnd.nextInt(ry * 2 + 3) - ry - 1;
					int pz = MathHelper.clamp(cz + rnd.nextInt(rz * 2 + 3) - rz - 1, minZ, maxZ);
					if (dist2(px, py, pz, cx, cy, cz) < (rx + 1) * (rx + 1)) continue;
					m.set(px, py, pz);
					if (world.getBlockState(m).isAir()) {
						world.setBlockState(m, rnd.nextBoolean() ? stone : dust, 2);
						any = true;
					}
				}
			}
		}

		return any;
	}

	protected BlockState stoneState() {
		return GCBlocks.ASTEROID_STONE.getDefaultState();
	}

	protected BlockState dustState() {
		return GCBlocks.ASTEROID_DUST.getDefaultState();
	}

	private static int dist2(int x1, int y1, int z1, int x2, int y2, int z2) {
		int dx = x1 - x2, dy = y1 - y2, dz = z1 - z2;
		return dx * dx + dy * dy + dz * dz;
	}

	private static BlockState oreOr(Block variant, Block fallback) {
		return (variant != null ? variant : fallback).getDefaultState();
	}
}

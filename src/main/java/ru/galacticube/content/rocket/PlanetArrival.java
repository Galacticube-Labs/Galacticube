package ru.galacticube.content.rocket;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.ChunkStatus;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.api.Galacticube;
import ru.galacticube.api.event.PlanetArriveCallback;
import ru.galacticube.api.registry.model.Destination;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.rocket.entity.LandingModuleEntity;
import ru.galacticube.content.rocket.entity.ParachuteCargoEntity;
import ru.galacticube.content.rocket.entity.ParachuteEntity;

import java.util.Comparator;

/**
 * Arrival after destination select.
 * <ul>
 *   <li>Earth — player parachute + cargo chest (with rocket) parachuting beside</li>
 *   <li>Other worlds — {@link LandingModuleEntity} ride + rocket placed on ground</li>
 * </ul>
 * Chunks around the landing site are force-loaded <em>before</em> teleport so the player
 * does not hang in empty air while terrain generates.
 */
public final class PlanetArrival {
	/** Keep landing chunks warm for the full descent (~14s) + buffer. */
	private static final ChunkTicketType<ChunkPos> LANDING_TICKET = ChunkTicketType.create(
			"galacticube:landing",
			Comparator.comparingLong(ChunkPos::toLong),
			20 * 25
	);

	/** Soft ticket radius — keeps generating during the ~14s descent. */
	private static final int PRELOAD_RADIUS = 3;
	/** Sync-generate only the pad neighborhood so teleport is not blocked for seconds. */
	private static final int SYNC_RADIUS = 1;

	private PlanetArrival() {}

	public static void arrive(
			ServerPlayerEntity player,
			ServerWorld originWorld,
			BlockPos originRocketPos,
			BlockState rocketState,
			int rocketLevel,
			ServerWorld targetWorld,
			String shortDestination
	) {
		boolean earth = "earth".equals(shortDestination)
				|| targetWorld.getRegistryKey().equals(net.minecraft.world.World.OVERWORLD);

		Destination registered = null;
		try {
			var api = Galacticube.api();
			if (api != null) {
				registered = api.destinations().byWorld(targetWorld.getRegistryKey()).orElse(null);
			}
		} catch (Throwable ignored) {}

		int landX;
		int landZ;
		if (registered != null && registered.hasFixedLandingXZ()) {
			landX = registered.landingX();
			landZ = registered.landingZ();
		} else {
			int[] xz = landingOffset(player.getUuid());
			landX = xz[0];
			landZ = xz[1];
		}

		removeRocketAt(originWorld, originRocketPos);
		clearPlayerMotion(player);

		// Wide soft ticket first (async over following ticks), sync only the pad.
		softLoadLanding(targetWorld, landX, landZ, PRELOAD_RADIUS);
		forceLoadLanding(targetWorld, landX, landZ, SYNC_RADIUS);

		boolean asteroidBelt = targetWorld.getRegistryKey().equals(GCDimensions.ASTEROID_BELT_WORLD)
				|| targetWorld.getRegistryKey().equals(GCDimensions.SATURN_RINGS_WORLD)
				|| "asteroid_belt".equals(shortDestination)
				|| "saturn_rings".equals(shortDestination);
		boolean earthOrbit = targetWorld.getRegistryKey().equals(GCDimensions.EARTH_ORBIT_WORLD)
				|| "earth_orbit".equals(shortDestination);

		int groundY;
		if (earthOrbit) {
			int[] pad = ru.galacticube.content.station.OrbitalStationManager.landingSpot(
					targetWorld, player.getUuid());
			landX = pad[0];
			groundY = pad[1];
			landZ = pad[2];
			softLoadLanding(targetWorld, landX, landZ, PRELOAD_RADIUS);
			forceLoadLanding(targetWorld, landX, landZ, SYNC_RADIUS);
		} else if (registered != null && registered.landingY() != null) {
			groundY = registered.landingY();
		} else if (asteroidBelt) {
			int[] hit = findAsteroidLanding(targetWorld, landX, landZ);
			if (hit != null) {
				landX = hit[0];
				groundY = hit[1];
				landZ = hit[2];
				softLoadLanding(targetWorld, landX, landZ, 2);
				forceLoadLanding(targetWorld, landX, landZ, SYNC_RADIUS);
			} else {
				groundY = MathHelper.clamp(96, targetWorld.getBottomY() + 8, targetWorld.getTopY() - 32);
				placeAsteroidPad(targetWorld, landX, groundY - 1, landZ);
			}
		} else {
			groundY = sampleSurfaceY(targetWorld, landX, landZ, registered);
			ensureLandingPad(targetWorld, landX, groundY, landZ);
			groundY = sampleSurfaceY(targetWorld, landX, landZ, registered);
		}
		groundY = MathHelper.clamp(groundY, targetWorld.getBottomY() + 4, targetWorld.getTopY() - 16);

		clearPlayerMotion(player);
		player.sendMessage(Text.translatable("message.galacticube.arrival.orbit"), false);

		if (earth) {
			arriveEarthParachute(player, targetWorld, landX, groundY, landZ, rocketState);
		} else {
			float yaw = player.getYaw();
			float pitch = player.getPitch();
			double orbitY = MathHelper.clamp(groundY + 72.0, groundY + 48, targetWorld.getTopY() - 4);
			player.teleport(targetWorld, landX + 0.5, orbitY, landZ + 0.5, yaw, pitch);
			LandingModuleEntity.startFor(player, targetWorld, rocketState, landX, groundY, landZ);
		}

		PlanetArriveCallback.EVENT.invoker().onArrive(
				player, originWorld, targetWorld, registered, shortDestination);

		GalacticubeMod.LOGGER.info("PlanetArrival: {} -> {} @ {},{},{} earth={}",
				player.getName().getString(), shortDestination, landX, groundY, landZ, earth);
	}

	/** Ticket only — worldgen continues during descent without blocking the travel packet. */
	public static void softLoadLanding(ServerWorld world, int x, int z, int chunkRadius) {
		int cx = x >> 4;
		int cz = z >> 4;
		ChunkPos center = new ChunkPos(cx, cz);
		world.getChunkManager().addTicket(LANDING_TICKET, center, chunkRadius + 1, center);
	}

	/** Sync FULL chunks + ticket for a small pad neighborhood. */
	public static void forceLoadLanding(ServerWorld world, int x, int z, int chunkRadius) {
		softLoadLanding(world, x, z, chunkRadius);
		int cx = x >> 4;
		int cz = z >> 4;
		for (int dx = -chunkRadius; dx <= chunkRadius; dx++) {
			for (int dz = -chunkRadius; dz <= chunkRadius; dz++) {
				world.getChunkManager().getChunk(cx + dx, cz + dz, ChunkStatus.FULL, true);
			}
		}
	}

	private static int sampleSurfaceY(ServerWorld world, int landX, int landZ, Destination registered) {
		int surfaceY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, landX, landZ);
		boolean needsSupport = surfaceY <= world.getBottomY() + 1
				|| world.getBlockState(new BlockPos(landX, surfaceY - 1, landZ)).isAir();
		boolean ocean = isOceanWorld(world)
				|| (registered != null && registered.environment() != null && registered.environment().oceanWorld());
		if (ocean || needsSupport) {
			return Math.max(80, world.getSeaLevel() + 4);
		}
		return surfaceY;
	}

	/** Small solid pad so the lander always has ground even if the heightmap was soft/wrong. */
	private static void ensureLandingPad(ServerWorld world, int x, int groundY, int z) {
		BlockPos.Mutable m = new BlockPos.Mutable();
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				m.set(x + dx, groundY - 1, z + dz);
				BlockState under = world.getBlockState(m);
				if (under.isAir() || !under.getFluidState().isEmpty() || !under.isSolidBlock(world, m)) {
					world.setBlockState(m, Blocks.STONE.getDefaultState(), 3);
				}
				// Clear air column for the capsule
				for (int dy = 0; dy <= 4; dy++) {
					m.set(x + dx, groundY + dy, z + dz);
					BlockState s = world.getBlockState(m);
					if (!s.isAir() && s.getHardness(world, m) >= 0 && s.getHardness(world, m) < 50) {
						world.setBlockState(m, Blocks.AIR.getDefaultState(), 3);
					}
				}
			}
		}
	}

	/** ~±256 blocks on an 8-block grid — unique enough per UUID, still near spawn. */
	static int[] landingOffset(java.util.UUID playerId) {
		int h = playerId != null ? playerId.hashCode() : 0;
		int landX = ((h % 64) - 32) * 8;
		int landZ = (((h >>> 6) % 64) - 32) * 8;
		return new int[]{landX, landZ};
	}

	private static boolean isOceanWorld(ServerWorld world) {
		var key = world.getRegistryKey();
		return key.equals(GCDimensions.KEPLER_22B_WORLD)
				|| key.equals(GCDimensions.KEPLER_138B_WORLD)
				|| key.equals(GCDimensions.KEPLER_138C_WORLD)
				|| key.equals(GCDimensions.KEPLER_138D_WORLD)
				|| key.equals(GCDimensions.K2_18B_WORLD)
				|| key.equals(GCDimensions.K2_18C_WORLD)
				|| key.equals(GCDimensions.GJ_1214B_WORLD)
				|| key.equals(GCDimensions.TOI_1452B_WORLD);
	}

	private static int[] findAsteroidLanding(ServerWorld world, int preferX, int preferZ) {
		for (int r = 0; r <= 96; r += 4) {
			for (int dx = -r; dx <= r; dx += 4) {
				for (int dz = -r; dz <= r; dz += 4) {
					if (r > 0 && Math.abs(dx) != r && Math.abs(dz) != r) continue;
					int x = preferX + dx;
					int z = preferZ + dz;
					world.getChunkManager().getChunk(x >> 4, z >> 4, ChunkStatus.FULL, true);
					for (int y = 220; y >= 24; y--) {
						BlockPos p = new BlockPos(x, y, z);
						BlockState state = world.getBlockState(p);
						if (!isFloatingRock(state)) {
							continue;
						}
						int top = y;
						while (top < world.getTopY() - 2) {
							BlockState above = world.getBlockState(new BlockPos(x, top + 1, z));
							if (above.isAir()) break;
							if (!isFloatingRock(above)) break;
							top++;
						}
						if (world.getBlockState(new BlockPos(x, top + 1, z)).isAir()) {
							return new int[]{x, top + 1, z};
						}
					}
				}
			}
		}
		return null;
	}

	private static boolean isFloatingRock(BlockState state) {
		return state.isOf(GCBlocks.ASTEROID_STONE) || state.isOf(GCBlocks.ASTEROID_DUST)
				|| state.isOf(GCBlocks.SATURN_RING_STONE) || state.isOf(GCBlocks.SATURN_RING_DUST)
				|| state.isOf(GCBlocks.LUNAR_IRON_ORE)
				|| state.isOf(GCBlocks.TITANIUM_ORE)
				|| state.isOf(GCBlocks.NICKEL_ORE);
	}

	private static void placeAsteroidPad(ServerWorld world, int x, int y, int z) {
		boolean saturnRings = world.getRegistryKey().equals(GCDimensions.SATURN_RINGS_WORLD);
		BlockState stone = (saturnRings ? GCBlocks.SATURN_RING_STONE : GCBlocks.ASTEROID_STONE).getDefaultState();
		BlockState dust = (saturnRings ? GCBlocks.SATURN_RING_DUST : GCBlocks.ASTEROID_DUST).getDefaultState();
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				for (int dy = -2; dy <= 0; dy++) {
					double d = (dx * dx + dy * dy + dz * dz) / 12.0;
					if (d > 1.0) continue;
					BlockPos p = new BlockPos(x + dx, y + dy, z + dz);
					if (!world.getBlockState(p).isAir()) continue;
					world.setBlockState(p, dy == 0 ? dust : stone, 3);
				}
			}
		}
	}

	private static void arriveEarthParachute(
			ServerPlayerEntity player,
			ServerWorld world,
			int x, int groundY, int z,
			BlockState rocketState
	) {
		int dropY = MathHelper.clamp(groundY + 56, groundY + 32, world.getTopY() - 4);
		float yaw = player.getYaw();
		float pitch = player.getPitch();
		player.teleport(world, x + 0.5, dropY, z + 0.5, yaw, pitch);
		player.fallDistance = 0;

		ParachuteEntity chute = ParachuteEntity.deployFor(player, world);
		ItemStack rocketItem = new ItemStack(rocketState.getBlock().asItem());
		ParachuteCargoEntity.spawnBeside(world, chute, player.getUuid(), rocketItem, 3.0, 2.0);

		player.sendMessage(Text.translatable("message.galacticube.arrival.parachute"), false);
		player.sendMessage(Text.translatable("message.galacticube.arrival.parachute_chest"), false);
	}

	private static void removeRocketAt(ServerWorld world, BlockPos pos) {
		if (world.getBlockEntity(pos) instanceof LunarRocketBlockEntity) {
			LunarRocketBlock.removeHitboxEntity(world, pos);
			world.setBlockState(pos, Blocks.AIR.getDefaultState(), 35);
			return;
		}
		for (int dx = -2; dx <= 2; dx++) {
			for (int dy = -2; dy <= 2; dy++) {
				for (int dz = -2; dz <= 2; dz++) {
					BlockPos p = pos.add(dx, dy, dz);
					if (world.getBlockEntity(p) instanceof LunarRocketBlockEntity) {
						LunarRocketBlock.removeHitboxEntity(world, p);
						world.setBlockState(p, Blocks.AIR.getDefaultState(), 35);
						return;
					}
				}
			}
		}
	}

	public static void clearPlayerMotion(ServerPlayerEntity player) {
		player.setNoGravity(false);
		player.setPose(net.minecraft.entity.EntityPose.STANDING);
		player.setVelocity(0, 0, 0);
		player.fallDistance = 0;
		var ab = player.getAbilities();
		if (ab.flying) {
			ab.flying = false;
			player.sendAbilitiesUpdate();
		}
	}

	public static void lockSeatedPilot(ServerPlayerEntity player) {
		player.setPose(net.minecraft.entity.EntityPose.SITTING);
		player.setNoGravity(true);
		player.setVelocity(0, 0, 0);
		player.fallDistance = 0;
		var ab = player.getAbilities();
		if (ab.flying) {
			ab.flying = false;
			player.sendAbilitiesUpdate();
		}
	}

	public static boolean isDescending(java.util.UUID playerId) {
		return false;
	}
}

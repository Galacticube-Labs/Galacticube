package ru.galacticube.content.rocket;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import org.jetbrains.annotations.Nullable;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCBlockEntities;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCDimensions;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.particle.ParticleTypes;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class LunarRocketBlockEntity extends BlockEntity {
	private static final int LAUNCH_DELAY_TICKS = 20 * 4; // 4 seconds countdown
	/** Keep in sync with {@code RocketAscentSky.FLIGHT_TICKS} on the client. */
	private static final int LAUNCH_FLIGHT_TICKS = 20 * 18; // ~18s ascent — sky fades to space before map
	/** Empty pad after bail-out: short particle trail, then rocket is gone (no sky/map for the player). */
	private static final int ABANDON_FLIGHT_TICKS = 20 * 3;
	private static final double SPACE_HEIGHT = 900.0; // Higher climb before galactic map
	/** Max stored rocket-fuel units (1 canister = 1 unit = 1 launch). */
	public static final int MAX_FUEL = 4;

	private int launchTicksRemaining = 0;
	private int flightTicksRemaining = 0;
	private @Nullable UUID launchingPlayer;
	private boolean playerSeated = false;
	/** True when countdown/flight continues after the pilot bailed — no client ascent overlay. */
	private boolean abandonedLaunch = false;
	private boolean waitingForDestination = false; // True when in space waiting for destination choice
	private double spaceHeight = 0.0; // Height reached in space
	private int rocketLevel = 1; // Уровень ракеты: 1 - только Луна, 2 - внутренние планеты, 3 - Солнечная система (спутники/пояс), 4 - межзвёздные направления
	private int fuel = 0;

	/** Center of the 2×2 footprint for the current facing (seat / flight XZ). */
	private Vec3d seatCenterXZ() {
		Direction facing = LunarRocketBlock.facingOf(getCachedState());
		Vec3d c = LunarRocketBlock.footprintCenter(facing);
		return new Vec3d(pos.getX() + c.x, 0.0, pos.getZ() + c.z);
	}

	/**
	 * Keep the seated pilot at a world position without changing look.
	 * With {@link PositionFlag#X_ROT}/{@link PositionFlag#Y_ROT}, Yarn treats yaw/pitch as absolute
	 * targets for the packet delta ({@code packetRot = arg - serverRot}). Passing 0,0 sends
	 * {@code -serverYaw} and snaps the client toward 0° — that was the camera jitter.
	 * Pass current look so rotation deltas are 0.
	 */
	private static void seatPlayerAt(ServerPlayerEntity player, double x, double y, double z) {
		PlanetArrival.lockSeatedPilot(player);
		float yaw = player.getYaw();
		float pitch = player.getPitch();
		Set<PositionFlag> keepLook = EnumSet.of(PositionFlag.X_ROT, PositionFlag.Y_ROT);
		player.networkHandler.requestTeleport(x, y, z, yaw, pitch, keepLook);
	}

	/** Soft seat hold without a PositionLook packet (between flight teleports). */
	private static void holdSeatPose(ServerPlayerEntity player) {
		PlanetArrival.lockSeatedPilot(player);
	}

	/**
	 * If the pilot somehow leaves the pad (glitch / jetpack / teleport) during countdown,
	 * abandon the seat instead of fighting them forever — otherwise they stay launchingPlayer
	 * and get pulled into ascent as a flying rocket.
	 */
	private static final double MAX_SEAT_HOLD_DIST_SQ = 6.0 * 6.0;

	public LunarRocketBlockEntity(BlockPos pos, BlockState state) {
		super(GCBlockEntities.LUNAR_ROCKET, pos, state);
		// Определяем уровень ракеты по блоку
		if (state.isOf(GCBlocks.LUNAR_ROCKET_LEVEL_2)) {
			rocketLevel = 2;
		} else if (state.isOf(GCBlocks.LUNAR_ROCKET_LEVEL_3)) {
			rocketLevel = 3;
		} else if (state.isOf(GCBlocks.LUNAR_ROCKET_LEVEL_4)) {
			rocketLevel = 4;
		} else {
			rocketLevel = 1; // По умолчанию уровень 1
		}
	}
	
	public int getRocketLevel() {
		return rocketLevel;
	}

	/**
	 * Forge frustum culling uses this AABB (Yarn name for Forge {@code getRenderBoundingBox}).
	 * The pad block is 1×1×1 but the entity model is a 2×2 footprint ~8 blocks tall — without an
	 * expanded box the rocket vanishes when the camera looks above the seat hitbox.
	 * On Fabric this method is unused (culling uses {@code rendersOutsideBoundingBox} on the BER).
	 */
	public Box getRenderBoundingBox() {
		BlockPos p = getPos();
		return new Box(
				p.getX() - 1.25, p.getY() - 0.25, p.getZ() - 1.25,
				p.getX() + 3.25, p.getY() + 9.0, p.getZ() + 3.25);
	}

	public int getFuel() {
		return fuel;
	}

	/** @return how many fuel units were actually added */
	public int addFuel(int amount) {
		if (amount <= 0) return 0;
		int before = fuel;
		fuel = Math.min(MAX_FUEL, fuel + amount);
		if (fuel != before) markDirty();
		return fuel - before;
	}

	public boolean consumeFuelForLaunch() {
		if (fuel <= 0) return false;
		fuel--;
		markDirty();
		return true;
	}

	public boolean isFueledOrFuelNotRequired() {
		if (world == null) return false;
		if (!world.getGameRules().getBoolean(ru.galacticube.content.GCGameRules.REQUIRE_ROCKET_FUEL)) {
			return true;
		}
		return fuel > 0;
	}
	
	/**
	 * Проверяет, может ли ракета лететь на указанное место назначения
	 */
	public boolean canReachDestination(String destination) {
		String shortDest = shortDestinationName(destination);

		// Addon / API destinations take priority
		var api = ru.galacticube.api.Galacticube.api();
		if (api != null) {
			var registered = api.destinations().find(destination);
			if (registered.isPresent()) {
				return rocketLevel >= registered.get().minRocketLevel();
			}
		}

		// Земля доступна всегда (возврат домой)
		if ("earth".equals(shortDest)) {
			return true;
		}
		
		// Уровень 1: только Луна
		if (rocketLevel == 1) {
			return "moon".equals(shortDest);
		}
		
		// Уровень 2: Меркурий, Венера, Марс, Луна, орбита Земли
		if (rocketLevel == 2) {
			return "moon".equals(shortDest) ||
			       "earth_orbit".equals(shortDest) ||
			       "mercury".equals(shortDest) ||
			       "venus".equals(shortDest) ||
			       "mars".equals(shortDest) ||
			       "phobos".equals(shortDest) ||
			       "deimos".equals(shortDest);
		}
		
		// Уровень 3: вся Солнечная система (планеты/спутники/пояс), но без межзвёздных систем
		if (rocketLevel == 3) {
			return !isInterstellarDestination(shortDest);
		}
		
		// Уровень 4+: всё, включая Альфа Центавра и экзопланеты
		return true;
	}

	private static String shortDestinationName(String destination) {
		if (destination == null) return "";
		return destination.contains(":")
				? destination.substring(destination.indexOf(':') + 1)
				: destination;
	}
	
	private static boolean isInterstellarDestination(String destination) {
		String d = shortDestinationName(destination);
		return d.contains("alpha_centauri") ||
		       d.contains("proxima") ||
		       d.contains("kepler") ||
		       d.contains("k2_18") ||
		       d.contains("gj_1214") ||
		       d.contains("toi_1452") ||
		       d.contains("barnard") ||
		       d.contains("valpha") ||
		       d.equals("astra");
	}

	public void seatPlayer(ServerPlayerEntity player) {
		if (world == null || world.isClient) return;
		if (!(world instanceof ServerWorld serverWorld)) return;
		
		// If another player is already seated, don't allow
		if (launchingPlayer != null && !launchingPlayer.equals(player.getUuid())) {
			player.sendMessage(Text.translatable("message.galacticube.rocket_occupied"), false);
			return;
		}
		
		// If launch is in progress, don't allow seating
		if (launchTicksRemaining > 0 || flightTicksRemaining > 0 || waitingForDestination) {
			player.sendMessage(Text.translatable("message.galacticube.rocket_launching"), false);
			return;
		}
		
		// Set player as seated
		launchingPlayer = player.getUuid();
		playerSeated = true;
		abandonedLaunch = false;
		markDirty();
		
		// Teleport player to rocket center (sitting position) - inside the rocket
		Vec3d seat = seatCenterXZ();
		double seatX = seat.x;
		double seatY = pos.getY() + 1.0;
		double seatZ = seat.z;
		
		player.teleport(serverWorld, seatX, seatY, seatZ, player.getYaw(), player.getPitch());
		PlanetArrival.lockSeatedPilot(player);
		RocketSeatTracker.seat(player.getUuid(), pos);
		LunarRocketLaunchNetworking.sendSeatSync(player, true, pos);
		
		player.sendMessage(Text.translatable("message.galacticube.rocket_seated"), false);
	}
	
	public void unseatPlayer(ServerPlayerEntity player) {
		if (world == null || world.isClient) return;
		if (launchingPlayer == null || !launchingPlayer.equals(player.getUuid())) return;
		
		// Allow unseating during countdown - rocket will continue without player
		// But don't allow during flight or waiting for destination
		if (flightTicksRemaining > 0 || waitingForDestination) {
			player.sendMessage(Text.translatable("message.galacticube.rocket_cannot_exit_flight"), false);
			return;
		}
		
		PlanetArrival.clearPlayerMotion(player);
		RocketSeatTracker.unseat(player.getUuid());
		LunarRocketLaunchNetworking.sendSeatSync(player, false, null);
		// Kill any ascent/sky overlay so the player is fully grounded again
		LunarRocketLaunchNetworking.sendFlightSync(player, BlockPos.ORIGIN, 0);
		
		// Teleport player slightly outside the rocket (in front of facing)
		if (world instanceof ServerWorld serverWorld) {
			Direction facing = LunarRocketBlock.facingOf(getCachedState());
			Vec3d seat = seatCenterXZ();
			double exitX = seat.x + facing.getOffsetX() * 1.5;
			double exitY = pos.getY() + 0.5;
			double exitZ = seat.z + facing.getOffsetZ() * 1.5;
			player.teleport(serverWorld, exitX, exitY, exitZ, player.getYaw(), player.getPitch());
		}
		
		launchingPlayer = null;
		playerSeated = false;
		if (launchTicksRemaining > 0) {
			// Countdown keeps running — rocket leaves forever; player must NOT get flight sync
			abandonedLaunch = true;
			player.sendMessage(Text.translatable("message.galacticube.rocket_abandoned"), false);
		} else {
			player.sendMessage(Text.translatable("message.galacticube.rocket_exited"), false);
		}
		markDirty();
	}

	public boolean tryStartLaunch(ServerPlayerEntity player) {
		if (world == null || world.isClient) {
			GalacticubeMod.LOGGER.warn("tryStartLaunch: world is null or client");
			player.sendMessage(Text.translatable("message.galacticube.rocket_launch_failed"), true);
			return false;
		}
		if (launchTicksRemaining > 0 || flightTicksRemaining > 0 || waitingForDestination) {
			GalacticubeMod.LOGGER.warn("tryStartLaunch: rocket already launching/launched. launchTicks={}, flightTicks={}, waiting={}", 
				launchTicksRemaining, flightTicksRemaining, waitingForDestination);
			player.sendMessage(Text.translatable("message.galacticube.rocket_launching"), true);
			return false;
		}
		if (launchingPlayer == null || !launchingPlayer.equals(player.getUuid())) {
			GalacticubeMod.LOGGER.warn("tryStartLaunch: player mismatch. launchingPlayer={}, player={}", 
				launchingPlayer, player.getUuid());
			player.sendMessage(Text.translatable("message.galacticube.rocket_not_seated"), true);
			return false;
		}
		if (!playerSeated) {
			GalacticubeMod.LOGGER.warn("tryStartLaunch: player not seated. playerSeated={}", playerSeated);
			player.sendMessage(Text.translatable("message.galacticube.rocket_not_seated"), true);
			return false;
		}
		if (!isFueledOrFuelNotRequired()) {
			player.sendMessage(Text.translatable("message.galacticube.rocket_needs_fuel"), true);
			return false;
		}
		// Consume one fuel unit when the gamerule requires fuel
		if (world.getGameRules().getBoolean(ru.galacticube.content.GCGameRules.REQUIRE_ROCKET_FUEL)) {
			if (!consumeFuelForLaunch()) {
				player.sendMessage(Text.translatable("message.galacticube.rocket_needs_fuel"), true);
				return false;
			}
		}

		GalacticubeMod.LOGGER.info("tryStartLaunch: Starting launch for player {}", player.getName().getString());
		launchTicksRemaining = LAUNCH_DELAY_TICKS;
		markDirty();

		world.playSound(null, pos, ru.galacticube.content.GCSounds.ROCKET_IDLE, SoundCategory.BLOCKS, 0.55f, 0.95f);
		return true;
	}
	
	public int getCountdown() {
		if (launchTicksRemaining > 0) {
			return (launchTicksRemaining / 20) + 1; // 4, 3, 2, 1
		}
		return 0;
	}
	
	// Client-side method - will be overridden by client class
	public int getCountdownClient() {
		return getCountdown();
	}
	
	public boolean isPlayerSeated(UUID playerUuid) {
		return launchingPlayer != null && launchingPlayer.equals(playerUuid) && playerSeated;
	}

	public @Nullable UUID getLaunchingPlayerId() {
		return launchingPlayer;
	}

	public boolean isWaitingForDestination() {
		return waitingForDestination;
	}

	/**
	 * Disconnect / crash recovery: free the pad so it is not stuck occupied forever in multiplayer.
	 */
	public void forceReleasePilot() {
		if (world != null && !world.isClient && launchingPlayer != null) {
			RocketSeatTracker.unseat(launchingPlayer);
			if (world instanceof ServerWorld sw) {
				ServerPlayerEntity p = sw.getServer().getPlayerManager().getPlayer(launchingPlayer);
				if (p != null) {
					PlanetArrival.clearPlayerMotion(p);
					LunarRocketLaunchNetworking.sendSeatSync(p, false, null);
					LunarRocketLaunchNetworking.sendFlightSync(p, BlockPos.ORIGIN, 0);
					LunarRocketLaunchNetworking.sendCountdown(p, pos, 0);
				}
			}
		}
		launchingPlayer = null;
		playerSeated = false;
		abandonedLaunch = false;
		waitingForDestination = false;
		flightTicksRemaining = 0;
		launchTicksRemaining = 0;
		markDirty();
	}

	/** Find and release any rocket this player still owns (disconnect mid-flight / mid-map). */
	public static void releaseAllOwnedBy(ServerPlayerEntity player) {
		if (player.getServer() == null) return;
		UUID id = player.getUuid();
		BlockPos hint = RocketSeatTracker.getRocketPos(id);
		for (ServerWorld world : player.getServer().getWorlds()) {
			if (hint != null) {
				BlockEntity be = world.getBlockEntity(hint);
				if (be instanceof LunarRocketBlockEntity rocket && id.equals(rocket.launchingPlayer)) {
					rocket.forceReleasePilot();
					return;
				}
			}
		}
		// Hint miss (tracker cleared early): scan loaded BEs near player is too heavy;
		// tickServer already drops null pilots when reaching space.
	}
	
	private void syncCountdownToClient(ServerPlayerEntity player, int countdown) {
		// Send countdown to client via packet
		LunarRocketLaunchNetworking.sendCountdown(player, pos, countdown);
	}

	public static void tickServer(World world, BlockPos pos, BlockState state, LunarRocketBlockEntity be) {
		if (!(world instanceof ServerWorld serverWorld)) return;

		// Ensure "single" hitbox entity exists for interactions.
		// Also clean up legacy multipart rocket_hitbox blocks from older worlds/versions.
		LunarRocketBlock.ensureHitboxEntity(serverWorld, pos);
		Direction facing = LunarRocketBlock.facingOf(state);
		int sx = LunarRocketBlock.footprintSignX(facing);
		int sz = LunarRocketBlock.footprintSignZ(facing);
		for (int ix = 0; ix <= 1; ix++) {
			for (int iz = 0; iz <= 1; iz++) {
				for (int dy = 0; dy <= 5; dy++) {
					int dx = ix * sx;
					int dz = iz * sz;
					if (dx == 0 && dz == 0 && dy == 0) continue;
					BlockPos p = pos.add(dx, dy, dz);
					if (serverWorld.getBlockState(p).isOf(GCBlocks.ROCKET_HITBOX)) {
						serverWorld.setBlockState(p, Blocks.AIR.getDefaultState(), 35);
					}
				}
			}
		}
		
		// Keep seated player in position (before countdown only, not during flight or in space)
		// During flight and in space, player position is handled separately
		if (be.playerSeated && be.launchingPlayer != null && be.flightTicksRemaining == 0 && !be.waitingForDestination && be.launchTicksRemaining == 0) {
			ServerPlayerEntity player = serverWorld.getServer().getPlayerManager().getPlayer(be.launchingPlayer);
			if (player != null) {
				// Server-side Shift exit — client pose is unreliable while sneaking
				if (player.isSneaking()) {
					be.unseatPlayer(player);
				} else {
					Vec3d seat = be.seatCenterXZ();
					double seatX = seat.x;
					double seatY = pos.getY() + 1.0;
					double seatZ = seat.z;

					double dist = player.squaredDistanceTo(seatX, seatY, seatZ);
					if (dist > MAX_SEAT_HOLD_DIST_SQ) {
						be.unseatPlayer(player);
					} else if (dist > 0.1) {
						seatPlayerAt(player, seatX, seatY, seatZ);
					} else {
						PlanetArrival.lockSeatedPilot(player);
					}
				}
			} else {
				RocketSeatTracker.unseat(be.launchingPlayer);
				be.launchingPlayer = null;
				be.playerSeated = false;
				be.markDirty();
			}
		}
		
		// Handle countdown
		if (be.launchTicksRemaining > 0) {
			be.launchTicksRemaining--;
			be.markDirty();
			
			// Keep player in position if they're still seated (Shift / far bail → abandon countdown)
			if (be.launchingPlayer != null) {
				ServerPlayerEntity player = serverWorld.getServer().getPlayerManager().getPlayer(be.launchingPlayer);
				if (player != null) {
					if (player.isSneaking()) {
						be.unseatPlayer(player);
					} else {
						Vec3d seat = be.seatCenterXZ();
						double seatX = seat.x;
						double seatY = pos.getY() + 1.0;
						double seatZ = seat.z;

						double dist = player.squaredDistanceTo(seatX, seatY, seatZ);
						if (dist > MAX_SEAT_HOLD_DIST_SQ) {
							be.unseatPlayer(player);
						} else if (dist > 0.1) {
							seatPlayerAt(player, seatX, seatY, seatZ);
						} else {
							PlanetArrival.lockSeatedPilot(player);
						}
					}
				}
			}
			
			// Show countdown number every second and sync to client
			if (be.launchTicksRemaining % 20 == 0 && be.launchTicksRemaining > 0) {
				int countdown = be.getCountdown();
				if (be.launchingPlayer != null) {
					ServerPlayerEntity player = serverWorld.getServer().getPlayerManager().getPlayer(be.launchingPlayer);
					if (player != null) {
						player.sendMessage(Text.literal(String.valueOf(countdown)), true);
						// Sync countdown to client via packet
						be.syncCountdownToClient(player, countdown);
					}
				}
			}
			
			if (be.launchTicksRemaining == 0) {
				be.startFlight(serverWorld);
			}
			return;
		}
		
		// Handle waiting for destination (in space)
		if (be.waitingForDestination) {
			// Keep player in space until destination is chosen
			if (be.launchingPlayer != null) {
				ServerPlayerEntity player = serverWorld.getServer().getPlayerManager().getPlayer(be.launchingPlayer);
				if (player != null) {
					// Keep player at space height
					Vec3d seat = be.seatCenterXZ();
					double seatX = seat.x;
					double seatZ = seat.z;
					
					double dist = player.squaredDistanceTo(seatX, be.spaceHeight, seatZ);
					if (dist > 0.1) {
						seatPlayerAt(player, seatX, be.spaceHeight, seatZ);
					} else {
						PlanetArrival.lockSeatedPilot(player);
					}
					
					// Pilot-only — never broadcast or observers get the ascent camera overlay
					if (serverWorld.getTime() % 20L == 0L) {
						LunarRocketLaunchNetworking.sendFlightSync(player, pos, -1);
					}
				} else {
					// Player disconnected while waiting - reset rocket state to avoid "stuck" rockets
					RocketSeatTracker.unseat(be.launchingPlayer);
					LunarRocketLaunchNetworking.clearFlightOverlayInWorld(serverWorld);
					be.waitingForDestination = false;
					be.flightTicksRemaining = 0;
					be.launchTicksRemaining = 0;
					be.launchingPlayer = null;
					be.playerSeated = false;
					be.markDirty();
				}
			}
			return;
		}
		
		// Handle flight up
		if (be.flightTicksRemaining > 0) {
			be.flightTicksRemaining--;
			be.markDirty();

			int totalFlight = be.abandonedLaunch ? ABANDON_FLIGHT_TICKS : LAUNCH_FLIGHT_TICKS;
			double flightProgress = 1.0 - ((double) be.flightTicksRemaining / (double) Math.max(1, totalFlight));
			double height = pos.getY() + 1.0 + (flightProgress * SPACE_HEIGHT);
			Vec3d seat = be.seatCenterXZ();
			double seatX = seat.x;
			double seatZ = seat.z;
			
			// Move / sync ONLY the seated pilot — never the player who bailed out
			if (!be.abandonedLaunch && be.launchingPlayer != null) {
				ServerPlayerEntity player = serverWorld.getServer().getPlayerManager().getPlayer(be.launchingPlayer);
				if (player != null) {
					// Teleport only when height drifts — avoid PlayerPositionLook every tick (mouse jitter)
					double dy = Math.abs(player.getY() - height);
					double dxz = Math.abs(player.getX() - seatX) + Math.abs(player.getZ() - seatZ);
					if (dy > 0.05 || dxz > 0.05) {
						seatPlayerAt(player, seatX, height, seatZ);
					} else {
						holdSeatPose(player);
					}
					
					if (be.flightTicksRemaining % 5 == 0 || be.flightTicksRemaining <= 2) {
						LunarRocketLaunchNetworking.sendFlightSync(player, pos, be.flightTicksRemaining);
					}
					
					be.syncCountdownToClient(player, 0);
					
					double playerX = player.getX();
					double playerY = player.getY();
					double playerZ = player.getZ();
					for (int i = 0; i < 15; i++) {
						var rnd = ThreadLocalRandom.current();
						double px = playerX + (rnd.nextDouble() - 0.5) * 2.0;
						double py = playerY - 2.0 + rnd.nextDouble() * 0.5;
						double pz = playerZ + (rnd.nextDouble() - 0.5) * 2.0;
						serverWorld.spawnParticles(net.minecraft.particle.ParticleTypes.FLAME, px, py, pz, 1, 0, -0.1, 0, 0.05);
						serverWorld.spawnParticles(net.minecraft.particle.ParticleTypes.SMOKE, px, py, pz, 1, 0, -0.05, 0, 0.03);
					}
				}
			}
			
			// Exhaust trail at pad / rising path (visible to everyone; no camera hijack)
			double trailScale = be.abandonedLaunch ? 120.0 : SPACE_HEIGHT;
			for (int i = 0; i < 20; i++) {
				var rnd = ThreadLocalRandom.current();
				double x = pos.getX() + 0.5 + (rnd.nextDouble() - 0.5) * 2.0;
				double flightY = pos.getY() + flightProgress * trailScale;
				double z = pos.getZ() + 0.5 + (rnd.nextDouble() - 0.5) * 2.0;
				serverWorld.spawnParticles(net.minecraft.particle.ParticleTypes.FLAME, x, flightY, z, 1, 0, 0, 0, 0.1);
				serverWorld.spawnParticles(net.minecraft.particle.ParticleTypes.SMOKE, x, flightY, z, 1, 0, 0, 0, 0.05);
			}
			
			if (be.flightTicksRemaining == 0) {
				be.reachSpace(serverWorld);
			}
			return;
		}
	}
	
	private void startFlight(ServerWorld world) {
		ServerPlayerEntity pilot = null;
		if (launchingPlayer != null && world.getServer() != null) {
			pilot = world.getServer().getPlayerManager().getPlayer(launchingPlayer);
		}
		// Pilot gone or too far from the pad → empty rocket leaves without turning them into a rocket
		Vec3d seat = seatCenterXZ();
		boolean pilotOk = pilot != null && playerSeated && !abandonedLaunch
				&& pilot.squaredDistanceTo(seat.x, pos.getY() + 1.0, seat.z) <= MAX_SEAT_HOLD_DIST_SQ;

		if (!pilotOk) {
			if (pilot != null && playerSeated) {
				// Soft bail: clear seat/overlay without yanking them into ascent
				PlanetArrival.clearPlayerMotion(pilot);
				RocketSeatTracker.unseat(pilot.getUuid());
				LunarRocketLaunchNetworking.sendSeatSync(pilot, false, null);
				LunarRocketLaunchNetworking.sendFlightSync(pilot, BlockPos.ORIGIN, 0);
			}
			abandonedLaunch = true;
			launchingPlayer = null;
			playerSeated = false;
			flightTicksRemaining = ABANDON_FLIGHT_TICKS;
			markDirty();
			// No FLIGHT_SYNC — that packet drives the client ascent sky / "flying rocket" overlay
		} else {
			flightTicksRemaining = LAUNCH_FLIGHT_TICKS;
			markDirty();
			LunarRocketLaunchNetworking.sendFlightSync(pilot, pos, flightTicksRemaining);
		}
		
		world.playSound(null, pos, ru.galacticube.content.GCSounds.ROCKET_LAUNCH, SoundCategory.BLOCKS, 1.0f, 1.0f);
		
		for (int i = 0; i < 30; i++) {
			var rnd = ThreadLocalRandom.current();
			double x = pos.getX() + 0.5 + (rnd.nextDouble() - 0.5) * 2.0;
			double y = pos.getY() + 0.1;
			double z = pos.getZ() + 0.5 + (rnd.nextDouble() - 0.5) * 2.0;
			world.spawnParticles(ParticleTypes.EXPLOSION, x, y, z, 1, 0, 0, 0, 0.1);
			world.spawnParticles(ParticleTypes.FLAME, x, y, z, 2, 0, 0.1, 0, 0.05);
		}
	}

	private void reachSpace(ServerWorld world) {
		MinecraftServer server = world.getServer();
		
		// Pilot bail-out or disconnect during ascent — rocket leaves forever
		if (launchingPlayer == null) {
			destroyAbandonedRocket(world);
			return;
		}

		ServerPlayerEntity player = server.getPlayerManager().getPlayer(launchingPlayer);
		if (player == null) {
			destroyAbandonedRocket(world);
			return;
		}
		
		// Save current height (space height)
		spaceHeight = player.getY();
		waitingForDestination = true;
		markDirty();
		
		// Open destination selection screen
		LunarRocketLaunchNetworking.openDestinationScreen(player, pos);
	}

	/** Empty launch finished: remove pad rocket so it never comes back. */
	private void destroyAbandonedRocket(ServerWorld world) {
		BlockPos base = pos.toImmutable();
		flightTicksRemaining = 0;
		waitingForDestination = false;
		launchTicksRemaining = 0;
		playerSeated = false;
		launchingPlayer = null;
		abandonedLaunch = false;
		// Clear overlay for anyone who somehow still has it (do not start a new ascent)
		LunarRocketLaunchNetworking.clearFlightOverlayInWorld(world);
		LunarRocketBlock.removeHitboxEntity(world, base);
		world.getServer().execute(() -> {
			if (!world.isChunkLoaded(base)) return;
			LunarRocketBlock.removeHitboxEntity(world, base);
			if (world.getBlockState(base).getBlock() instanceof LunarRocketBlock) {
				world.setBlockState(base, Blocks.AIR.getDefaultState(), 3);
			}
		});
	}
	
	public void teleportPlayer(ServerPlayerEntity player, String destination) {
		MinecraftServer server = player.getServer();
		if (server == null || world == null) {
			GalacticubeMod.LOGGER.warn("teleportPlayer: server or world is null");
			return;
		}

		// Multiplayer safety: only the seated pilot who reached space may choose a destination
		if (!waitingForDestination) {
			GalacticubeMod.LOGGER.warn("teleportPlayer: rocket not waiting for destination (player={})",
					player.getName().getString());
			return;
		}
		if (launchingPlayer == null || !launchingPlayer.equals(player.getUuid())) {
			GalacticubeMod.LOGGER.warn("teleportPlayer: player {} is not the launching pilot",
					player.getName().getString());
			player.sendMessage(Text.translatable("message.galacticube.rocket_not_seated"), false);
			return;
		}
		
		// Extract short name from full identifier (e.g., "galacticube:mars" -> "mars")
		String shortDestination = destination;
		if (shortDestination.contains(":")) {
			shortDestination = shortDestination.substring(shortDestination.indexOf(':') + 1);
		}
		
		GalacticubeMod.LOGGER.info("teleportPlayer called: player={}, destination={} (short: {}), waitingForDestination={}", 
			player.getName().getString(), destination, shortDestination, waitingForDestination);
		
		// Check if rocket can reach destination (accept full or short id)
		if (!canReachDestination(destination)) {
			player.sendMessage(Text.translatable("message.galacticube.rocket_insufficient_level"), false);
			GalacticubeMod.LOGGER.warn("Rocket level {} cannot reach destination {}", rocketLevel, shortDestination);
			return;
		}
		
		// Determine target dimension
		net.minecraft.registry.RegistryKey<net.minecraft.world.World> targetDimension = null;
		BlockPos targetPos = new BlockPos(0, 100, 0);

		// Addon destinations (registered via GalacticubeApi.destinations())
		var api = ru.galacticube.api.Galacticube.api();
		if (api != null) {
			var registered = api.destinations().find(destination);
			if (registered.isPresent()) {
				targetDimension = registered.get().worldKey();
			}
		}

		if (targetDimension == null) switch (shortDestination) {
			case "earth":
				targetDimension = net.minecraft.world.World.OVERWORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "moon":
				targetDimension = GCDimensions.MOON_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "mercury":
				targetDimension = GCDimensions.MERCURY_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "venus":
				targetDimension = GCDimensions.VENUS_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "mars":
				targetDimension = GCDimensions.MARS_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "io":
				targetDimension = GCDimensions.IO_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "europa":
				targetDimension = GCDimensions.EUROPA_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "titan":
				targetDimension = GCDimensions.TITAN_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "enceladus":
				targetDimension = GCDimensions.ENCELADUS_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "miranda":
				targetDimension = GCDimensions.MIRANDA_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "ariel":
				targetDimension = GCDimensions.ARIEL_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "umbriel":
				targetDimension = GCDimensions.UMBRIEL_WORLD;
				// Land near Wunda crater landmark
				targetPos = new BlockPos(0, 100, 48);
				break;
			case "triton":
				targetDimension = GCDimensions.TRITON_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "nereid":
				targetDimension = GCDimensions.NEREID_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "pluto":
				targetDimension = GCDimensions.PLUTO_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "deedee":
				targetDimension = GCDimensions.DEEDEE_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "ceres":
				targetDimension = GCDimensions.CERES_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "ganymede":
				targetDimension = GCDimensions.GANYMEDE_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "callisto":
				targetDimension = GCDimensions.CALLISTO_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "rhea":
				targetDimension = GCDimensions.RHEA_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "iapetus":
				targetDimension = GCDimensions.IAPETUS_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "phobos":
				targetDimension = GCDimensions.PHOBOS_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "deimos":
				targetDimension = GCDimensions.DEIMOS_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "oberon":
				targetDimension = GCDimensions.OBERON_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "titania":
				targetDimension = GCDimensions.TITANIA_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "asteroid_belt":
				targetDimension = GCDimensions.ASTEROID_BELT_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "saturn_rings":
				targetDimension = GCDimensions.SATURN_RINGS_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "alpha_centauri_a_b":
				targetDimension = GCDimensions.ALPHA_CENTAURI_A_B_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "alpha_centauri_a_c":
				targetDimension = GCDimensions.ALPHA_CENTAURI_A_C_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "alpha_centauri_a_d":
				targetDimension = GCDimensions.ALPHA_CENTAURI_A_D_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "alpha_centauri_b_b":
				targetDimension = GCDimensions.ALPHA_CENTAURI_B_B_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "alpha_centauri_b_c":
				targetDimension = GCDimensions.ALPHA_CENTAURI_B_C_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "proxima_b":
				targetDimension = GCDimensions.PROXIMA_B_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "proxima_d":
				targetDimension = GCDimensions.PROXIMA_D_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "proxima_c":
				targetDimension = GCDimensions.PROXIMA_C_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "kepler_22b":
				targetDimension = GCDimensions.KEPLER_22B_WORLD;
				targetPos = new BlockPos(0, 80, 0);
				break;
			case "kepler_138b":
				targetDimension = GCDimensions.KEPLER_138B_WORLD;
				targetPos = new BlockPos(0, 80, 0);
				break;
			case "kepler_138c":
				targetDimension = GCDimensions.KEPLER_138C_WORLD;
				targetPos = new BlockPos(0, 80, 0);
				break;
			case "kepler_138d":
				targetDimension = GCDimensions.KEPLER_138D_WORLD;
				targetPos = new BlockPos(0, 80, 0);
				break;
			case "k2_18b":
				targetDimension = GCDimensions.K2_18B_WORLD;
				targetPos = new BlockPos(0, 80, 0);
				break;
			case "k2_18c":
				targetDimension = GCDimensions.K2_18C_WORLD;
				targetPos = new BlockPos(0, 80, 0);
				break;
			case "gj_1214b":
				targetDimension = GCDimensions.GJ_1214B_WORLD;
				targetPos = new BlockPos(0, 80, 0);
				break;
			case "toi_1452b":
				targetDimension = GCDimensions.TOI_1452B_WORLD;
				targetPos = new BlockPos(0, 80, 0);
				break;
			case "barnard_b":
				targetDimension = GCDimensions.BARNARD_B_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "barnard_c":
				targetDimension = GCDimensions.BARNARD_C_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "barnard_d":
				targetDimension = GCDimensions.BARNARD_D_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "k2v_b":
				targetDimension = GCDimensions.K2V_B_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "k2v_c":
				targetDimension = GCDimensions.K2V_C_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			case "k2v_d_e":
				targetDimension = GCDimensions.K2V_D_E_WORLD;
				targetPos = new BlockPos(0, 100, 0);
				break;
			default:
				GalacticubeMod.LOGGER.warn("Unknown destination: {} (short: {})", destination, shortDestination);
				return;
		}

		GalacticubeMod.LOGGER.info("Teleport request: player={} destination={} -> dimension={}",
				player.getName().getString(),
				destination,
				targetDimension.getValue());
		
		ServerWorld targetWorld = server.getWorld(targetDimension);
		if (targetWorld == null) {
			// World doesn't exist yet - Minecraft should create it automatically on first access
			// But if it's null, the dimension may not be properly registered
			GalacticubeMod.LOGGER.error("Target world {} not found! This usually means:", targetDimension);
			GalacticubeMod.LOGGER.error("  1. Dimension JSON files are missing or invalid");
			GalacticubeMod.LOGGER.error("  2. Dimension type is not registered");
			GalacticubeMod.LOGGER.error("  3. World generator failed to initialize");
			GalacticubeMod.LOGGER.error("  Check: data/galacticube/dimension/{}.json", targetDimension.getValue().getPath());
			GalacticubeMod.LOGGER.error("  Check: data/galacticube/dimension_type/{}.json", targetDimension.getValue().getPath());
			
			// List all available worlds for debugging
			GalacticubeMod.LOGGER.error("Available worlds:");
			for (ServerWorld world : server.getWorlds()) {
				GalacticubeMod.LOGGER.error("  - {}", world.getRegistryKey().getValue());
			}
			
			player.sendMessage(Text.translatable("message.galacticube.rocket_dimension_error", targetDimension.getValue()), false);
			return;
		}

		// Snapshot rocket before we clear seat state / remove the block
		BlockState rocketState = getCachedState();
		BlockPos originPos = pos.toImmutable();
		ServerWorld originWorld = (ServerWorld) world;
		int level = rocketLevel;

		PlanetArrival.clearPlayerMotion(player);
		RocketSeatTracker.unseat(player.getUuid());
		LunarRocketLaunchNetworking.sendSeatSync(player, false, null);

		waitingForDestination = false;
		flightTicksRemaining = 0;
		launchTicksRemaining = 0;
		launchingPlayer = null;
		playerSeated = false;
		markDirty();

		LunarRocketLaunchNetworking.sendFlightSync(player, originPos, 0);
		syncCountdownToClient(player, 0);

		PlanetArrival.arrive(player, originWorld, originPos, rocketState, level, targetWorld, shortDestination);
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		nbt.putInt("LaunchTicksRemaining", launchTicksRemaining);
		nbt.putInt("FlightTicksRemaining", flightTicksRemaining);
		nbt.putBoolean("PlayerSeated", playerSeated);
		nbt.putBoolean("WaitingForDestination", waitingForDestination);
		nbt.putBoolean("AbandonedLaunch", abandonedLaunch);
		nbt.putDouble("SpaceHeight", spaceHeight);
		nbt.putInt("RocketLevel", rocketLevel);
		nbt.putInt("Fuel", fuel);
		if (launchingPlayer != null) {
			nbt.putUuid("LaunchingPlayer", launchingPlayer);
		}
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		launchTicksRemaining = nbt.getInt("LaunchTicksRemaining");
		flightTicksRemaining = nbt.getInt("FlightTicksRemaining");
		playerSeated = nbt.getBoolean("PlayerSeated");
		waitingForDestination = nbt.getBoolean("WaitingForDestination");
		abandonedLaunch = nbt.getBoolean("AbandonedLaunch");
		spaceHeight = nbt.contains("SpaceHeight") ? nbt.getDouble("SpaceHeight") : 0.0;
		rocketLevel = nbt.contains("RocketLevel") ? nbt.getInt("RocketLevel") : 1;
		fuel = nbt.contains("Fuel") ? MathHelper.clamp(nbt.getInt("Fuel"), 0, MAX_FUEL) : 0;
		launchingPlayer = nbt.containsUuid("LaunchingPlayer") ? nbt.getUuid("LaunchingPlayer") : null;
	}
}

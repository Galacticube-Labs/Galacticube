package ru.galacticube.gameplay;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import ru.galacticube.api.Galacticube;
import ru.galacticube.api.event.PlanetTickCallback;
import ru.galacticube.api.registry.model.Destination;
import ru.galacticube.api.registry.model.PlanetEnvironment;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.gameplay.suit.SpaceSuitComponent;
import ru.galacticube.gameplay.weather.MarsDustStormManager;
import ru.galacticube.gameplay.weather.MercurySolarStormManager;
import ru.galacticube.gameplay.weather.PlanetWeatherGuard;
import ru.galacticube.gameplay.weather.ProximaFlareManager;
import ru.galacticube.gameplay.weather.VenusAcidRainManager;
import ru.galacticube.worldgen.feature.MercurySurfaceReplaceFeature;
import ru.galacticube.worldgen.feature.MirandaSurfaceReplaceFeature;

import java.util.Optional;

public final class MoonGameplay {
	private MoonGameplay() {}

	private static int tickCounter = 0;
	private static final java.util.Map<java.util.UUID, Boolean> PREV_ON_GROUND = new java.util.HashMap<>();

	private static Optional<Destination> destinationFor(RegistryKey<World> worldKey) {
		try {
			var api = Galacticube.api();
			if (api == null) return Optional.empty();
			return api.destinations().byWorld(worldKey);
		} catch (Throwable ignored) {
			return Optional.empty();
		}
	}

	public static void onServerTick(MinecraftServer server) {
		tickCounter++;

		// Planetary g for items, mobs, projectiles, vehicles, players — every loaded entity
		PlanetGravity.tickServer(server);

		// Kill vanilla rain/snow on Moon & vacuum worlds (Iris uses rainStrength otherwise)
		PlanetWeatherGuard.tick(server);

		// Only tick weather for worlds that are already loaded — never call
		// server.getWorld(...) here (that forces permanent load of every planet).
		for (var loaded : server.getWorlds()) {
			var key = loaded.getRegistryKey();
			if (key.equals(GCDimensions.MARS_WORLD)) {
				MarsDustStormManager.tick(loaded, tickCounter);
			} else if (key.equals(GCDimensions.MERCURY_WORLD)) {
				MercurySolarStormManager.tick(loaded, tickCounter);
			} else if (key.equals(GCDimensions.PROXIMA_B_WORLD) || key.equals(GCDimensions.PROXIMA_D_WORLD)) {
				ProximaFlareManager.tick(loaded, tickCounter);
			} else if (key.equals(GCDimensions.VENUS_WORLD)) {
				VenusAcidRainManager.tick(loaded, tickCounter);
			}
		}

		for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
			IapetusRidgeSurvey.tickPlayer(player);
			// Jetpack must run in every dimension (overworld included).
			SpaceSuitComponent.tickFlightSuit(player, tickCounter);

			var worldKey = player.getWorld().getRegistryKey();
			Optional<Destination> destOpt = destinationFor(worldKey);
			Double gravityFactor = PlanetGravity.factorFor(worldKey);
			boolean breathable = destOpt.map(Destination::breathable).orElse(false);
			boolean onMars = worldKey.equals(GCDimensions.MARS_WORLD);
			boolean onVenus = worldKey.equals(GCDimensions.VENUS_WORLD);
			boolean onMercury = worldKey.equals(GCDimensions.MERCURY_WORLD);
			boolean onPluto = worldKey.equals(GCDimensions.PLUTO_WORLD);
			boolean onTriton = worldKey.equals(GCDimensions.TRITON_WORLD);
			boolean onNereid = worldKey.equals(GCDimensions.NEREID_WORLD);
			boolean onMiranda = worldKey.equals(GCDimensions.MIRANDA_WORLD);

			// Vacuum: registered !breathable destination, or legacy hardcode planet (gravity table)
			boolean vacuumPlanet;
			if (destOpt.isPresent()) {
				vacuumPlanet = !breathable;
			} else {
				vacuumPlanet = gravityFactor != null;
			}

			boolean overworldLike = !vacuumPlanet && gravityFactor == null && destOpt.isEmpty();
			if (overworldLike) {
				SpaceSuitComponent.tickOverworldRecharge(player, tickCounter);
				continue;
			}

			boolean inRocketSeat = ru.galacticube.content.rocket.RocketSeatTracker.isSeated(player.getUuid())
					|| player.getVehicle() instanceof ru.galacticube.content.rocket.entity.LandingModuleEntity
					|| player.getVehicle() instanceof ru.galacticube.content.rocket.entity.ParachuteEntity
					|| player.getVehicle() instanceof ru.galacticube.content.vehicle.PlanetaryRoverEntity;

			boolean shouldHaveGravity = gravityFactor != null
					&& !inRocketSeat
					&& !player.isFallFlying()
					&& (player.getAbilities() == null || !player.getAbilities().flying);

			if (shouldHaveGravity && player.hasNoGravity()) {
				player.setNoGravity(false);
			}

			if (gravityFactor != null && !inRocketSeat) {
				boolean onGround = player.isOnGround();
				boolean wasOnGround = PREV_ON_GROUND.getOrDefault(player.getUuid(), onGround);
				if (wasOnGround && !onGround && player.getVelocity().y > 0.1) {
					PlanetGravity.onLeftGround(player);
				}
				PREV_ON_GROUND.put(player.getUuid(), onGround);
				// Gravity pull itself is PlanetGravity.tickServer (all entities)
				// Miranda: canyon falls are long but not lethal from impact
				if (onMiranda) {
					player.fallDistance = 0.0f;
				}
			}

			if (destOpt.isPresent()) {
				PlanetTickCallback.EVENT.invoker().onPlanetTick(player, destOpt.get(), tickCounter);
			}

			if (!vacuumPlanet) {
				SpaceSuitComponent.tickOverworldRecharge(player, tickCounter);
				continue;
			}

			if (onMars) {
				SpaceSuitComponent.tickMars(player, tickCounter);
				applyMarsDustStormEffects(player);
			} else if (onMiranda) {
				SpaceSuitComponent.tickPlanet(player, tickCounter);
				applyMirandaAbsoluteZero(player);
			} else if (onPluto || onTriton) {
				SpaceSuitComponent.tickPlanet(player, tickCounter);
				SpaceSuitComponent.tickExtremeCold(player, tickCounter, 2.0f);
			} else if (onNereid) {
				SpaceSuitComponent.tickPlanet(player, tickCounter);
				SpaceSuitComponent.tickExtremeCold(player, tickCounter, 1.5f);
			} else if (worldKey.equals(GCDimensions.PROXIMA_B_WORLD)) {
				// Temperate but flare-swept; cold nights, flares handled by ProximaFlareManager
				SpaceSuitComponent.tickPlanet(player, tickCounter, true, 1.0f);
			} else if (worldKey.equals(GCDimensions.PROXIMA_D_WORLD)) {
				SpaceSuitComponent.tickPlanet(player, tickCounter);
				SpaceSuitComponent.tickExtremeHeat(player, tickCounter, 2.5f);
			} else if (worldKey.equals(GCDimensions.PROXIMA_C_WORLD)) {
				SpaceSuitComponent.tickPlanet(player, tickCounter);
				SpaceSuitComponent.tickExtremeCold(player, tickCounter, 2.5f);
			} else if (onMercury) {
				SpaceSuitComponent.tickPlanet(player, tickCounter);
				applyMercuryTemperature(player);
				applyMercurySolarPanels(player);
			} else if (onVenus) {
				SpaceSuitComponent.tickPlanet(player, tickCounter);
				applyVenusWeather(player);
			} else if (destOpt.isPresent()) {
				applyAddonEnvironment(player, destOpt.get().environment());
			} else {
				SpaceSuitComponent.tickPlanet(player, tickCounter);
			}
		}
	}

	private static void applyAddonEnvironment(ServerPlayerEntity player, PlanetEnvironment env) {
		if (env == null) env = PlanetEnvironment.NONE;
		if (env.mildNightCold()) {
			SpaceSuitComponent.tickPlanet(player, tickCounter, true, 1.0f);
		} else {
			SpaceSuitComponent.tickPlanet(player, tickCounter);
		}
		if (env.extremeCold()) {
			SpaceSuitComponent.tickExtremeCold(player, tickCounter, 2.0f);
		}
		if (env.extremeHeat()) {
			SpaceSuitComponent.tickExtremeHeat(player, tickCounter, 2.0f);
		}
		if (env.acid()) {
			SpaceSuitComponent.tickAcidExposure(player, tickCounter, 1.5f);
		}
	}

	private static void applyMarsDustStormEffects(ServerPlayerEntity player) {
		if (!(player.getWorld() instanceof net.minecraft.server.world.ServerWorld serverWorld)) return;
		float intensity = MarsDustStormManager.get(serverWorld).getIntensity();
		if (intensity <= 0.01f) return;
		if (!serverWorld.isSkyVisible(player.getBlockPos())) return;

		float windAng = (serverWorld.getTimeOfDay() / 24000f) * ((float) Math.PI * 2f);
		double strength = 0.08 * intensity;
		double dx = Math.cos(windAng) * strength;
		double dz = Math.sin(windAng) * strength;
		if (tickCounter % 10 == 0) {
			dx *= 3.5;
			dz *= 3.5;
			player.addVelocity(0.0, 0.08 * intensity, 0.0);
		}
		player.addVelocity(dx, 0.0, dz);
		player.velocityModified = true;
		player.velocityDirty = true;
		player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, intensity > 0.6f ? 1 : 0, true, false, false));
	}

	private static void applyVenusWeather(ServerPlayerEntity player) {
		if (!(player.getWorld() instanceof net.minecraft.server.world.ServerWorld serverWorld)) return;
		float intensity = VenusAcidRainManager.get(serverWorld).getIntensity();
		if (intensity <= 0.01f) return;
		if (!serverWorld.isSkyVisible(player.getBlockPos())) return;
		SpaceSuitComponent.tickAcidExposure(player, tickCounter, 1.5f + intensity);
	}

	private static void applyMercurySolarPanels(ServerPlayerEntity player) {
		if (tickCounter % 20 != 0) return;
		if (!(player.getWorld() instanceof net.minecraft.server.world.ServerWorld world)) return;
		var battery = SpaceSuitComponent.findBattery(player);
		if (battery.isEmpty()) return;
		boolean storm = MercurySolarStormManager.isActive(world);
		boolean lit = world.isSkyVisible(player.getBlockPos())
				&& world.getLightLevel(net.minecraft.world.LightType.SKY, player.getBlockPos()) >= 10;
		if (storm) return;
		if (lit) {
			ru.galacticube.content.items.BatteryItem.setEnergy(battery,
					ru.galacticube.content.items.BatteryItem.getEnergy(battery) + 3);
		}
	}

	private static void applyMirandaAbsoluteZero(ServerPlayerEntity player) {
		var pos = player.getBlockPos();
		boolean deepCanyon = MirandaSurfaceReplaceFeature.isAbsoluteZeroZone(pos.getX(), pos.getY(), pos.getZ());
		int sky = player.getWorld().getLightLevel(net.minecraft.world.LightType.SKY, pos);
		if (deepCanyon || (MirandaSurfaceReplaceFeature.isCanyon(pos.getX(), pos.getZ()) && sky <= 5)) {
			SpaceSuitComponent.tickAbsoluteZero(player, tickCounter, 2.5f);
		}
	}

	private static void applyMercuryTemperature(ServerPlayerEntity player) {
		net.minecraft.server.world.ServerWorld serverWorld = (net.minecraft.server.world.ServerWorld) player.getWorld();
		var pos = player.getBlockPos();
		boolean skyVisible = serverWorld.isSkyVisible(pos);
		int skyLight = serverWorld.getLightLevel(net.minecraft.world.LightType.SKY, pos);
		long timeOfDay = serverWorld.getTimeOfDay() % 24000;
		boolean daytime = timeOfDay < 12000;
		boolean onIce = serverWorld.getBlockState(pos.down()).isOf(GCBlocks.MERCURY_ICE)
				|| serverWorld.getBlockState(pos).isOf(GCBlocks.MERCURY_ICE);
		boolean polar = MercurySurfaceReplaceFeature.isPolarBand(pos.getX(), pos.getZ());

		boolean hot = daytime && skyVisible && skyLight >= 12 && !onIce && !polar;
		if (hot) {
			SpaceSuitComponent.tickExtremeHeat(player, tickCounter, 2.0f);
		} else {
			SpaceSuitComponent.tickExtremeCold(player, tickCounter, 1.5f);
		}
	}
}

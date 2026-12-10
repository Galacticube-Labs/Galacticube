package ru.galacticube.gameplay;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.rocket.RocketSeatTracker;
import ru.galacticube.content.vehicle.PlanetaryRoverEntity;

/**
 * Shared planetary gravity (server + client).
 * Vanilla pull differs by entity type (~0.08 living, ~0.04 items, …);
 * we counteract / reinforce so {@code factor} feels right (1.0 = Earth).
 * Floor {@link #MIN_PLAYABLE} so tiny moons stay playable (not levitation).
 * <p>
 * Never sets {@code velocityModified} — that rubber-bands air-strafe.
 */
public final class PlanetGravity {
	private static final double BASE_LIVING = 0.08;
	private static final double BASE_ITEM = 0.04;
	private static final double BASE_ORB = 0.03;
	private static final double BASE_PROJECTILE = 0.05;
	private static final double BASE_DEFAULT = 0.04;
	/** Soft floor — below this hang-time becomes potion-of-levitation. */
	private static final double MIN_PLAYABLE = 0.08;

	private PlanetGravity() {}

	/**
	 * Gravity relative to Earth. {@code null} = Overworld (vanilla 1.0).
	 * Ratios are gameplay-tuned (real tiny-moon g is near zero and unplayable).
	 */
	public static Double factorFor(RegistryKey<World> key) {
		if (key == null) return null;

		// Addon / API destinations take priority
		try {
			var api = ru.galacticube.api.Galacticube.api();
			if (api != null) {
				var dest = api.destinations().byWorld(key);
				if (dest.isPresent() && dest.get().gravityFactor() != null) {
					return dest.get().gravityFactor();
				}
			}
		} catch (Throwable ignored) {}

		// —— Inner Solar System ——
		if (key.equals(GCDimensions.MERCURY_WORLD)) return 0.38;
		if (key.equals(GCDimensions.VENUS_WORLD)) return 0.90;
		if (key.equals(GCDimensions.MOON_WORLD)) return 0.165;
		if (key.equals(GCDimensions.MARS_WORLD)) return 0.38;
		if (key.equals(GCDimensions.PHOBOS_WORLD)) return 0.12;
		// Playable micro-g (not real 0.08 m/s² — that floats forever)
		if (key.equals(GCDimensions.DEIMOS_WORLD)) return 0.10;

		// —— Asteroids / dwarfs ——
		if (key.equals(GCDimensions.EARTH_ORBIT_WORLD)) return 0.08;
		if (key.equals(GCDimensions.ASTEROID_BELT_WORLD)) return 0.14;
		if (key.equals(GCDimensions.CERES_WORLD)) return 0.09;
		if (key.equals(GCDimensions.PLUTO_WORLD)) return 0.08;
		if (key.equals(GCDimensions.DEEDEE_WORLD)) return 0.07;

		// —— Jupiter moons ——
		if (key.equals(GCDimensions.IO_WORLD)) return 0.183;
		if (key.equals(GCDimensions.EUROPA_WORLD)) return 0.134;
		if (key.equals(GCDimensions.GANYMEDE_WORLD)) return 0.146;
		if (key.equals(GCDimensions.CALLISTO_WORLD)) return 0.126;

		// —— Saturn moons / rings ——
		if (key.equals(GCDimensions.SATURN_RINGS_WORLD)) return 0.12;
		if (key.equals(GCDimensions.TITAN_WORLD)) return 0.14;
		if (key.equals(GCDimensions.ENCELADUS_WORLD)) return 0.07;
		if (key.equals(GCDimensions.RHEA_WORLD)) return 0.08;
		if (key.equals(GCDimensions.IAPETUS_WORLD)) return 0.075;

		// —— Uranus moons ——
		// Lowest playable — long falls / jetpack canyons, but you still sink
		if (key.equals(GCDimensions.MIRANDA_WORLD)) return 0.09;
		// Real Ariel ≈ 0.27 m/s² (~0.027 g); MIN_PLAYABLE clamps for hang-time
		if (key.equals(GCDimensions.ARIEL_WORLD)) return 0.027;
		// Real Umbriel ≈ 0.2 m/s² (~0.02 g); MIN_PLAYABLE clamps for hang-time
		if (key.equals(GCDimensions.UMBRIEL_WORLD)) return 0.02;
		if (key.equals(GCDimensions.TITANIA_WORLD)) return 0.09;
		if (key.equals(GCDimensions.OBERON_WORLD)) return 0.085;

		// —— Neptune moons ——
		if (key.equals(GCDimensions.TRITON_WORLD)) return 0.10;
		if (key.equals(GCDimensions.NEREID_WORLD)) return 0.07;

		// —— Alpha Centauri ——
		if (key.equals(GCDimensions.ALPHA_CENTAURI_A_B_WORLD)) return 1.15;
		if (key.equals(GCDimensions.ALPHA_CENTAURI_A_C_WORLD)) return 0.72;
		if (key.equals(GCDimensions.ALPHA_CENTAURI_A_D_WORLD)) return 0.45;
		if (key.equals(GCDimensions.ALPHA_CENTAURI_B_B_WORLD)) return 1.35;
		if (key.equals(GCDimensions.ALPHA_CENTAURI_B_C_WORLD)) return 0.88;

		// —— Proxima Centauri ——
		if (key.equals(GCDimensions.PROXIMA_B_WORLD)) return 1.10;
		if (key.equals(GCDimensions.PROXIMA_D_WORLD)) return 0.45;
		if (key.equals(GCDimensions.PROXIMA_C_WORLD)) return 1.30;

		// —— Exoplanets ——
		if (key.equals(GCDimensions.KEPLER_22B_WORLD)) return 1.55;
		if (key.equals(GCDimensions.KEPLER_138B_WORLD)) return 0.55;
		if (key.equals(GCDimensions.KEPLER_138C_WORLD)) return 0.85;
		if (key.equals(GCDimensions.KEPLER_138D_WORLD)) return 0.65;
		if (key.equals(GCDimensions.K2_18B_WORLD)) return 1.20;
		if (key.equals(GCDimensions.K2_18C_WORLD)) return 0.95;
		if (key.equals(GCDimensions.GJ_1214B_WORLD)) return 1.40;
		if (key.equals(GCDimensions.TOI_1452B_WORLD)) return 0.80;
		// —— Barnard's Star ——
		if (key.equals(GCDimensions.BARNARD_B_WORLD)) return 0.95;
		if (key.equals(GCDimensions.BARNARD_C_WORLD)) return 0.70;
		if (key.equals(GCDimensions.BARNARD_D_WORLD)) return 0.40;
		if (key.equals(GCDimensions.K2V_B_WORLD)) return 1.10;
		if (key.equals(GCDimensions.K2V_C_WORLD)) return 0.50;
		if (key.equals(GCDimensions.K2V_D_E_WORLD)) return 0.28;

		return null;
	}

	/** Apply planetary gravity to every loaded entity in worlds that have a factor. */
	public static void tickServer(MinecraftServer server) {
		for (ServerWorld world : server.getWorlds()) {
			Double factor = factorFor(world.getRegistryKey());
			if (factor == null) continue;
			tickEntities(world.iterateEntities(), factor);
		}
	}

	/** Y-correction for an entity iterable (server {@code iterateEntities} / client {@code getEntities}). */
	public static void tickEntities(Iterable<Entity> entities, double gravityFactor) {
		if (entities == null) return;
		for (Entity entity : entities) {
			apply(entity, gravityFactor);
		}
	}

	/** Y-only gravity correction while airborne (any entity). */
	public static void apply(Entity entity, double gravityFactor) {
		if (entity == null || entity.isRemoved()) return;
		if (entity.isOnGround()) return;
		if (shouldSkip(entity)) return;

		double base = vanillaPull(entity);
		double factor = Math.max(MIN_PLAYABLE, gravityFactor);
		double yAdjust = -(factor - 1.0) * base;
		if (Math.abs(yAdjust) < 1.0e-6) return;
		entity.addVelocity(0.0, yAdjust, 0.0);
	}

	/** Back-compat for living-only call sites. */
	public static void apply(LivingEntity entity, double gravityFactor) {
		apply((Entity) entity, gravityFactor);
	}

	/** Mild takeoff impulse — low-g only. No network sync. */
	public static void onLeftGround(LivingEntity entity) {
		if (entity == null || entity.getWorld() == null) return;
		Double raw = factorFor(entity.getWorld().getRegistryKey());
		if (raw == null || raw >= 0.95) return;
		if (entity.getVelocity().y <= 0.05) return;

		double f = Math.max(MIN_PLAYABLE, raw);
		double boost = Math.min(0.55, Math.sqrt(1.0 / f) - 1.0);
		if (boost <= 0) return;
		entity.addVelocity(0.0, 0.42 * boost * 0.22, 0.0);
	}

	private static boolean shouldSkip(Entity entity) {
		if (entity.hasNoGravity()) return true;
		if (entity.hasVehicle()) return true;
		if (entity instanceof BoatEntity || entity instanceof AbstractMinecartEntity) return true;
		// Rover applies its own fall accel; double-applying Y caused hitching.
		if (entity instanceof PlanetaryRoverEntity) return true;

		if (entity instanceof PlayerEntity player) {
			if (player.isSpectator()) return true;
			if (player.getAbilities() != null && player.getAbilities().flying) return true;
			if (RocketSeatTracker.isSeated(player.getUuid())) return true;
		}

		if (entity instanceof LivingEntity living) {
			if (living.isFallFlying()) return true;
			if (living.isSubmergedInWater() || living.isTouchingWater()) return true;
		}

		if (entity.isTouchingWater()) return true;
		return false;
	}

	/** Vanilla per-tick downward pull this entity already applied (approx). */
	private static double vanillaPull(Entity entity) {
		if (entity instanceof LivingEntity) return BASE_LIVING;
		if (entity instanceof ItemEntity) return BASE_ITEM;
		if (entity instanceof ExperienceOrbEntity) return BASE_ORB;
		if (entity instanceof FallingBlockEntity || entity instanceof TntEntity) return BASE_ITEM;
		if (entity instanceof PlanetaryRoverEntity) return BASE_ITEM;
		if (entity instanceof ProjectileEntity) return BASE_PROJECTILE;
		return BASE_DEFAULT;
	}
}

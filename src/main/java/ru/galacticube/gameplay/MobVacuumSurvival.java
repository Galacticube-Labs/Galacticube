package ru.galacticube.gameplay;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.oxygen.OxygenAtmosphere;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Vanilla / foreign mobs suffocate on vacuum worlds (Moon, Mars, …).
 * Native planetary hostiles survive on their home world only.
 * Sealed oxygen rooms / domes protect everyone.
 */
public final class MobVacuumSurvival {
	private MobVacuumSurvival() {}

	private static final float VACUUM_DAMAGE = 2.0f;

	/** Entity id → home worlds where it can breathe vacuum. */
	private static final Map<Identifier, Set<RegistryKey<World>>> NATIVE_WORLDS = new HashMap<>();

	/** Always vacuum-safe (suits / constructs). */
	private static final Set<Identifier> ALWAYS_SAFE = new HashSet<>();

	static {
		nativeHome("crater_wight", GCDimensions.MOON_WORLD);
		nativeHome("lunar_hopper", GCDimensions.MOON_WORLD);
		nativeHome("selenite_beetle", GCDimensions.MOON_WORLD);
		nativeHome("lunar_grazer", GCDimensions.MOON_WORLD);
		nativeHome("lunar_guardian", GCDimensions.MOON_WORLD);
		nativeHome("lunar_boss", GCDimensions.MOON_WORLD);

		nativeHome("dust_stalker", GCDimensions.MARS_WORLD);
		nativeHome("dust_hare", GCDimensions.MARS_WORLD);
		nativeHome("ochre_skink", GCDimensions.MARS_WORLD);
		nativeHome("mars_grazer", GCDimensions.MARS_WORLD);
		nativeHome("sand_golem", GCDimensions.MARS_WORLD);
		nativeHome("mummy", GCDimensions.MARS_WORLD);

		ALWAYS_SAFE.add(GalacticubeMod.id("space_worker"));
	}

	@SafeVarargs
	private static void nativeHome(String path, RegistryKey<World>... worlds) {
		Set<RegistryKey<World>> set = new HashSet<>();
		Collections.addAll(set, worlds);
		NATIVE_WORLDS.put(GalacticubeMod.id(path), Set.copyOf(set));
	}

	/** Addon / future mobs: mark home vacuum worlds. */
	@SafeVarargs
	public static void registerNative(Identifier entityId, RegistryKey<World>... worlds) {
		if (entityId == null || worlds == null || worlds.length == 0) return;
		Set<RegistryKey<World>> set = new HashSet<>(NATIVE_WORLDS.getOrDefault(entityId, Set.of()));
		Collections.addAll(set, worlds);
		NATIVE_WORLDS.put(entityId, Set.copyOf(set));
	}

	public static void registerAlwaysSafe(Identifier entityId) {
		if (entityId != null) ALWAYS_SAFE.add(entityId);
	}

	public static void tickServer(MinecraftServer server, int tickCounter) {
		// Match player vacuum tick cadence (~1/sec)
		if (tickCounter % 20 != 0) return;

		for (ServerWorld world : server.getWorlds()) {
			RegistryKey<World> key = world.getRegistryKey();
			if (!PlanetAtmosphere.isVacuumWorld(key)) continue;

			for (Entity entity : world.iterateEntities()) {
				if (!(entity instanceof LivingEntity living)) continue;
				if (!living.isAlive()) continue;
				if (living instanceof PlayerEntity) continue; // SpaceSuitComponent
				if (living instanceof ArmorStandEntity) continue;
				if (isVacuumSafe(living, key)) continue;
				if (OxygenAtmosphere.isOxygenated(world, living.getBlockPos())) continue;

				// Charged animal EVA suit: drain oxygen instead of dying
				if (AnimalSuits.hasSuit(living)) {
					if (AnimalSuits.tickOxygenOrExpire(living)) {
						continue;
					}
					// Suit just expired — fall through to damage this tick
				}

				living.damage(living.getDamageSources().magic(), VACUUM_DAMAGE);
			}
		}
	}

	public static boolean isVacuumSafe(LivingEntity living, RegistryKey<World> worldKey) {
		Identifier id = Registries.ENTITY_TYPE.getId(living.getType());
		if (id == null) return false;
		if (ALWAYS_SAFE.contains(id)) return true;
		Set<RegistryKey<World>> homes = NATIVE_WORLDS.get(id);
		return homes != null && homes.contains(worldKey);
	}
}

package ru.galacticube.api.registry.model;

import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Travel target registered by core or addons (rocket map → dimension).
 *
 * @param id              same id as the {@link GalaxyObject} when possible
 * @param worldKey        dimension to teleport into
 * @param minRocketLevel  1–4 (4 = interstellar)
 * @param breathable      if true, no vacuum suit drain (Earth-like oxygen)
 * @param gravityFactor   Earth-relative gravity; {@code null} = vanilla 1.0 if breathable,
 *                        otherwise fall through to built-in {@code PlanetGravity} table
 * @param landingX        optional fixed landing X ({@code null} = UUID-based offset)
 * @param landingY        optional fixed landing Y ({@code null} = heightmap / sea level)
 * @param landingZ        optional fixed landing Z
 * @param environment     extra hazards (cold / heat / acid / ocean landing)
 */
public record Destination(
		Identifier id,
		RegistryKey<World> worldKey,
		int minRocketLevel,
		boolean breathable,
		@Nullable Double gravityFactor,
		@Nullable Integer landingX,
		@Nullable Integer landingY,
		@Nullable Integer landingZ,
		PlanetEnvironment environment
) {
	public Destination {
		if (id == null || worldKey == null) {
			throw new IllegalArgumentException("Destination id and worldKey are required");
		}
		minRocketLevel = Math.max(1, Math.min(4, minRocketLevel));
		if (environment == null) environment = PlanetEnvironment.NONE;
	}

	/** Compact travel target (no custom gravity / landing / hazards). */
	public Destination(Identifier id, RegistryKey<World> worldKey, int minRocketLevel, boolean breathable) {
		this(id, worldKey, minRocketLevel, breathable, null, null, null, null, PlanetEnvironment.NONE);
	}

	public static Destination of(Identifier id, RegistryKey<World> worldKey, int minRocketLevel, boolean breathable) {
		return new Destination(id, worldKey, minRocketLevel, breathable);
	}

	public Destination withGravity(double factor) {
		return new Destination(id, worldKey, minRocketLevel, breathable, factor,
				landingX, landingY, landingZ, environment);
	}

	public Destination withLanding(int x, int y, int z) {
		return new Destination(id, worldKey, minRocketLevel, breathable, gravityFactor,
				x, y, z, environment);
	}

	public Destination withLandingXZ(int x, int z) {
		return new Destination(id, worldKey, minRocketLevel, breathable, gravityFactor,
				x, landingY, z, environment);
	}

	public Destination withEnvironment(PlanetEnvironment env) {
		return new Destination(id, worldKey, minRocketLevel, breathable, gravityFactor,
				landingX, landingY, landingZ, env != null ? env : PlanetEnvironment.NONE);
	}

	public String shortName() {
		return id.getPath();
	}

	public boolean matches(String raw) {
		if (raw == null || raw.isEmpty()) return false;
		if (id.toString().equals(raw)) return true;
		String shortDest = raw.contains(":") ? raw.substring(raw.indexOf(':') + 1) : raw;
		return shortName().equals(shortDest);
	}

	public boolean hasFixedLandingXZ() {
		return landingX != null && landingZ != null;
	}

	@Nullable
	public BlockPos fixedLandingPos() {
		if (landingX == null || landingY == null || landingZ == null) return null;
		return new BlockPos(landingX, landingY, landingZ);
	}
}

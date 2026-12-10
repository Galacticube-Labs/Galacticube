package ru.galacticube.worldgen.feature;

import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;

/**
 * Shared utility for surface-replace features.
 * <p>
 * Prevents structure blocks from being overwritten by terrain replacement
 * during world generation.  Structures are placed before features in the
 * chunk generation pipeline, so without this check the surface-replace
 * features would blindly turn structure blocks into planet terrain.
 */
public final class SurfaceReplaceUtil {
	private SurfaceReplaceUtil() {}

	/**
	 * Returns {@code true} if the given block state belongs to the
	 * {@code galacticube} mod namespace.  Such blocks are either placed by a
	 * structure or by a previous surface-replace pass and should <b>not</b> be
	 * overwritten again.
	 */
	public static boolean isModBlock(BlockState state) {
		return "galacticube".equals(Registries.BLOCK.getId(state.getBlock()).getNamespace());
	}
}

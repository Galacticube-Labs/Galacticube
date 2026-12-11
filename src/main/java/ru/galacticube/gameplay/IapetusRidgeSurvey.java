package ru.galacticube.gameplay;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.GCItems;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Crossing Iapetus bright ice ↔ dark regolith (or via ridge rock) grants the
 * ridge survey advancement and a one-time survey log.
 */
public final class IapetusRidgeSurvey {
	private IapetusRidgeSurvey() {}

	private static final Map<UUID, Hemisphere> PREV = new HashMap<>();

	private enum Hemisphere { BRIGHT, DARK, OTHER }

	public static void tickPlayer(ServerPlayerEntity player) {
		if (!player.getWorld().getRegistryKey().equals(GCDimensions.IAPETUS_WORLD)) {
			PREV.remove(player.getUuid());
			return;
		}
		BlockPos under = player.getBlockPos().down();
		BlockState state = player.getWorld().getBlockState(under);
		Hemisphere now = classify(state.getBlock());
		Hemisphere prev = PREV.put(player.getUuid(), now);
		if (prev == null || prev == Hemisphere.OTHER || now == Hemisphere.OTHER) return;
		if (prev == now) return;

		// Crossed the light/dark boundary
		var adv = player.getServer().getAdvancementLoader()
				.get(GalacticubeMod.id("exploration/iapetus_ridge_survey"));
		if (adv != null) {
			player.getAdvancementTracker().grantCriterion(adv, "crossed_terminus");
		}
		if (!player.getInventory().contains(new ItemStack(GCItems.IAPETUS_RIDGE_SURVEY_LOG))) {
			player.getInventory().offerOrDrop(new ItemStack(GCItems.IAPETUS_RIDGE_SURVEY_LOG));
		}
	}

	private static Hemisphere classify(Block block) {
		if (block == GCBlocks.IAPETUS_BRIGHT_ICE) return Hemisphere.BRIGHT;
		if (block == GCBlocks.IAPETUS_DARK_REGOLITH) return Hemisphere.DARK;
		if (block == GCBlocks.IAPETUS_RIDGE_ROCK) return Hemisphere.OTHER; // buffer; wait for true cross
		return Hemisphere.OTHER;
	}
}

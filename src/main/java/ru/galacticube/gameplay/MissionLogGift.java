package ru.galacticube.gameplay;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import ru.galacticube.content.GCItems;

/** Give the mission log once, on first join. */
public final class MissionLogGift {
	private MissionLogGift() {}

	public static final String TAG = "gc_mission_log";

	public static void giveIfNeeded(ServerPlayerEntity player) {
		if (player.getCommandTags().contains(TAG)) return;
		player.addCommandTag(TAG);
		ItemStack book = new ItemStack(GCItems.MISSION_LOG);
		if (!player.getInventory().insertStack(book)) {
			player.dropItem(book, false);
		}
	}
}

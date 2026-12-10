package ru.galacticube.content.rocket.client;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.content.rocket.LunarRocketBlockEntity;

public class LunarRocketBlockEntityClient {
	private static int cachedCountdown = 0;
	private static BlockPos cachedPos = null;
	
	public static void setCountdown(BlockPos pos, int countdown) {
		cachedPos = pos;
		cachedCountdown = countdown;
	}
	
	public static int getCountdown(BlockPos pos) {
		if (cachedPos != null && cachedPos.equals(pos)) {
			return cachedCountdown;
		}
		return 0;
	}
}


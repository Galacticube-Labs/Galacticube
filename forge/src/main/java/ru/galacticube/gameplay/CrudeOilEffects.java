package ru.galacticube.gameplay;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import ru.galacticube.content.GCFluidTags;

public final class CrudeOilEffects {
	private CrudeOilEffects() {}

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
			if (event.phase != TickEvent.Phase.END) return;
			MinecraftServer server = event.getServer();
			if (server == null) return;
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				tick(player);
			}
		});
	}

	private static void tick(ServerPlayerEntity player) {
		if (player.isSpectator() || player.isCreative()) return;
		if (!isInOil(player)) return;

		player.addStatusEffect(new StatusEffectInstance(
				StatusEffects.NAUSEA, 120, 0, true, false, true));
	}

	private static boolean isInOil(ServerPlayerEntity player) {
		if (player.isSubmergedIn(GCFluidTags.CRUDE_OIL)) return true;
		BlockPos feet = player.getBlockPos();
		if (player.getWorld().getFluidState(feet).isIn(GCFluidTags.CRUDE_OIL)) return true;
		BlockPos eyes = BlockPos.ofFloored(player.getEyePos());
		return player.getWorld().getFluidState(eyes).isIn(GCFluidTags.CRUDE_OIL);
	}
}

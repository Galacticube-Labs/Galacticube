package ru.galacticube.gameplay;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.content.GCFluidTags;

/**
 * Crude oil immersion: nausea while standing/swimming in oil.
 * Swimming itself comes from the {@code minecraft:water} fluid tag.
 */
public final class CrudeOilEffects {
	private CrudeOilEffects() {}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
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

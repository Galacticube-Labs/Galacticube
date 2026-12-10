package ru.galacticube.content.rocket;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.content.GCScreenHandlers;

public class LunarRocketScreenHandler extends ScreenHandler {
	private final BlockPos rocketPos;

	public LunarRocketScreenHandler(int syncId, PlayerInventory inventory, PacketByteBuf buf) {
		this(syncId, inventory, buf.readBlockPos());
	}

	public LunarRocketScreenHandler(int syncId, PlayerInventory inventory, BlockPos rocketPos) {
		super(GCScreenHandlers.LUNAR_ROCKET, syncId);
		this.rocketPos = rocketPos;
	}

	public BlockPos getRocketPos() {
		return rocketPos;
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return true;
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int slot) {
		return ItemStack.EMPTY;
	}
}



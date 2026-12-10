package ru.galacticube.content.rocket;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.content.GCScreenHandlers;

public class DestinationScreenHandler extends ScreenHandler {
	private final BlockPos rocketPos;
	private final int rocketLevel;

	public DestinationScreenHandler(int syncId, PlayerInventory inventory, PacketByteBuf buf) {
		this(syncId, inventory, buf.readBlockPos(), buf.readInt());
	}

	public DestinationScreenHandler(int syncId, PlayerInventory inventory, BlockPos rocketPos, int rocketLevel) {
		super(GCScreenHandlers.DESTINATION_SELECT, syncId);
		this.rocketPos = rocketPos;
		this.rocketLevel = rocketLevel;
	}
	
	public int getRocketLevel() {
		return rocketLevel;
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


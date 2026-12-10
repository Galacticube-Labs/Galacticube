package ru.galacticube.content.energy;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.content.GCScreenHandlers;

/** Read-only energy status UI for the solar panel (no machine inventory slots). */
public class SolarPanelScreenHandler extends ScreenHandler {
	private final PropertyDelegate properties;
	private final BlockPos pos;

	public SolarPanelScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
		this(syncId, playerInventory, buf.readBlockPos(), new ArrayPropertyDelegate(2));
	}

	public SolarPanelScreenHandler(int syncId, PlayerInventory playerInventory, BlockPos pos, PropertyDelegate properties) {
		super(GCScreenHandlers.SOLAR_PANEL, syncId);
		this.pos = pos;
		this.properties = properties;

		for (int row = 0; row < 3; ++row) {
			for (int col = 0; col < 9; ++col) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
			}
		}
		for (int col = 0; col < 9; ++col) {
			this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
		}
		this.addProperties(properties);
	}

	public int getEnergy() {
		return properties.get(0);
	}

	public int getCapacity() {
		return Math.max(1, properties.get(1));
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int index) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasStack()) {
			ItemStack stack = slot.getStack();
			result = stack.copy();
			if (index < 27) {
				if (!this.insertItem(stack, 27, 36, false)) return ItemStack.EMPTY;
			} else {
				if (!this.insertItem(stack, 0, 27, false)) return ItemStack.EMPTY;
			}
			if (stack.isEmpty()) slot.setStack(ItemStack.EMPTY);
			else slot.markDirty();
		}
		return result;
	}
}

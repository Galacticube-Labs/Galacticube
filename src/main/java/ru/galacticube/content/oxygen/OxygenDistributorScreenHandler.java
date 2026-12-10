package ru.galacticube.content.oxygen;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.content.GCScreenHandlers;
import ru.galacticube.content.items.OxygenTankItem;

public class OxygenDistributorScreenHandler extends ScreenHandler {
	private final Inventory inventory;
	private final PropertyDelegate properties;

	public OxygenDistributorScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
		this(syncId, playerInventory, getBe(playerInventory, buf.readBlockPos()), new ArrayPropertyDelegate(4));
	}

	public OxygenDistributorScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory, PropertyDelegate properties) {
		super(GCScreenHandlers.OXYGEN_DISTRIBUTOR, syncId);
		checkSize(inventory, 1);
		this.inventory = inventory;
		this.properties = properties;
		inventory.onOpen(playerInventory.player);

		this.addSlot(new Slot(inventory, OxygenDistributorBlockEntity.SLOT_TANK, 80, 35) {
			@Override
			public boolean canInsert(ItemStack stack) {
				return OxygenTankItem.isOxygenTank(stack);
			}
		});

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

	private static Inventory getBe(PlayerInventory inv, BlockPos pos) {
		var be = inv.player.getWorld().getBlockEntity(pos);
		if (be instanceof OxygenDistributorBlockEntity dist) return dist;
		return new SimpleInventory(1);
	}

	public int getEnergy() {
		return properties.get(0);
	}

	public int getCapacity() {
		return Math.max(1, properties.get(1));
	}

	public boolean isSealed() {
		return properties.get(2) != 0;
	}

	public int getVolume() {
		return properties.get(3);
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return inventory.canPlayerUse(player);
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int index) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasStack()) {
			ItemStack stack = slot.getStack();
			result = stack.copy();
			if (index < 1) {
				if (!this.insertItem(stack, 1, 37, true)) return ItemStack.EMPTY;
			} else if (OxygenTankItem.isOxygenTank(stack)) {
				if (!this.insertItem(stack, 0, 1, false)) return ItemStack.EMPTY;
			} else {
				if (!this.insertItem(stack, 1, 37, false)) return ItemStack.EMPTY;
			}
			if (stack.isEmpty()) slot.setStack(ItemStack.EMPTY);
			else slot.markDirty();
		}
		return result;
	}
}

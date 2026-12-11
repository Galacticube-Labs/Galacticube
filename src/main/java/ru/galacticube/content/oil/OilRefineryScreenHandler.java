package ru.galacticube.content.oil;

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
import ru.galacticube.content.GCItems;
import ru.galacticube.content.GCScreenHandlers;

public class OilRefineryScreenHandler extends ScreenHandler {
	private final Inventory inventory;
	private final PropertyDelegate properties;

	public OilRefineryScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
		this(syncId, playerInventory, getBe(playerInventory, buf.readBlockPos()), new ArrayPropertyDelegate(2));
	}

	public OilRefineryScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory, PropertyDelegate properties) {
		super(GCScreenHandlers.OIL_REFINERY, syncId);
		checkSize(inventory, 3);
		this.inventory = inventory;
		this.properties = properties;
		inventory.onOpen(playerInventory.player);

		// Layout matches textures/gui/oil_refinery.png: oil left → fuel / empty bucket right
		this.addSlot(new Slot(inventory, OilRefineryBlockEntity.SLOT_INPUT, 44, 35) {
			@Override
			public boolean canInsert(ItemStack stack) {
				if (inventory instanceof OilRefineryBlockEntity be) {
					return be.isValidInput(stack);
				}
				return stack.isOf(GCItems.CRUDE_OIL_BUCKET) || stack.isOf(GCItems.METHANE_BUCKET);
			}
		});
		this.addSlot(new Slot(inventory, OilRefineryBlockEntity.SLOT_FUEL_OUT, 116, 21) {
			@Override
			public boolean canInsert(ItemStack stack) {
				return false;
			}
		});
		this.addSlot(new Slot(inventory, OilRefineryBlockEntity.SLOT_BUCKET_OUT, 116, 49) {
			@Override
			public boolean canInsert(ItemStack stack) {
				return false;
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
		if (be instanceof OilRefineryBlockEntity refinery) return refinery;
		return new SimpleInventory(3);
	}

	public int getProcessTime() {
		return properties.get(0);
	}

	public int getProcessTotal() {
		return Math.max(1, properties.get(1));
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
			if (index < 3) {
				if (!this.insertItem(stack, 3, 39, true)) return ItemStack.EMPTY;
			} else if (stack.isOf(GCItems.CRUDE_OIL_BUCKET) || stack.isOf(GCItems.METHANE_BUCKET)) {
				if (!this.insertItem(stack, 0, 1, false)) return ItemStack.EMPTY;
			} else {
				if (!this.insertItem(stack, 3, 39, false)) return ItemStack.EMPTY;
			}
			if (stack.isEmpty()) slot.setStack(ItemStack.EMPTY);
			else slot.markDirty();
		}
		return result;
	}
}

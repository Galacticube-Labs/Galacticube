package ru.galacticube.content.ship;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.math.BlockPos;
import ru.galacticube.content.GCScreenHandlers;

public class ShipConstructorScreenHandler extends ScreenHandler {
	private final ShipConstructorBlockEntity blockEntity;
	private final SimpleInventory resultInv = new SimpleInventory(1);

	/** Ad Astra NASA Workbench slot positions. */
	private static final int[][] INPUT_POS = {
			{56, 20},
			{47, 38}, {65, 38},
			{47, 56}, {65, 56},
			{47, 74}, {65, 74},
			{29, 92}, {47, 92}, {65, 92}, {83, 92},
			{29, 110}, {56, 110}, {83, 110},
	};
	private static final int OUT_X = 129;
	private static final int OUT_Y = 56;
	private static final int INV_Y = 142;

	public ShipConstructorScreenHandler(int syncId, PlayerInventory playerInventory, ShipConstructorBlockEntity be) {
		super(GCScreenHandlers.SHIP_CONSTRUCTOR, syncId);
		this.blockEntity = be;
		checkSize(be, ShipConstructorRecipes.INPUT_SLOTS);

		for (int i = 0; i < ShipConstructorRecipes.INPUT_SLOTS; i++) {
			final int index = i;
			this.addSlot(new Slot(be, index, INPUT_POS[index][0], INPUT_POS[index][1]) {
				@Override
				public void markDirty() {
					super.markDirty();
					updateResult();
				}
			});
		}
		this.addSlot(new ResultSlot(resultInv, 0, OUT_X, OUT_Y));

		for (int row = 0; row < 3; ++row) {
			for (int col = 0; col < 9; ++col) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
			}
		}
		for (int col = 0; col < 9; ++col) {
			this.addSlot(new Slot(playerInventory, col, 8 + col * 18, INV_Y + 58));
		}

		updateResult();
	}

	public ShipConstructorScreenHandler(int syncId, PlayerInventory playerInventory, net.minecraft.network.PacketByteBuf buf) {
		this(syncId, playerInventory, getBlockEntity(playerInventory, buf.readBlockPos()));
	}

	private static ShipConstructorBlockEntity getBlockEntity(PlayerInventory inv, BlockPos pos) {
		var be = inv.player.getWorld().getBlockEntity(pos);
		if (be instanceof ShipConstructorBlockEntity sc) return sc;
		throw new IllegalStateException("ShipConstructorBlockEntity not found at " + pos);
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return blockEntity.canPlayerUse(player);
	}

	private ItemStack[] snapshotInputs() {
		ItemStack[] inputs = new ItemStack[ShipConstructorRecipes.INPUT_SLOTS];
		for (int i = 0; i < ShipConstructorRecipes.INPUT_SLOTS; i++) {
			inputs[i] = blockEntity.getStack(i);
		}
		return inputs;
	}

	private void updateResult() {
		resultInv.setStack(0, ShipConstructorRecipes.findResult(snapshotInputs()));
	}

	public ItemStack getPreviewResult() {
		return resultInv.getStack(0).copy();
	}

	/** Index of matching recipe, or -1 if inputs don't match any rocket. */
	public int getMatchingRecipeIndex() {
		return ShipConstructorRecipes.findMatchingIndex(snapshotInputs());
	}

	private void craftOnce() {
		if (ShipConstructorRecipes.findResult(snapshotInputs()).isEmpty()) return;
		for (int i = 0; i < ShipConstructorRecipes.INPUT_SLOTS; i++) {
			ItemStack s = blockEntity.getStack(i);
			if (!s.isEmpty()) {
				s.decrement(1);
				if (s.isEmpty()) blockEntity.setStack(i, ItemStack.EMPTY);
			}
		}
		blockEntity.markDirty();
		updateResult();
	}

	private class ResultSlot extends Slot {
		ResultSlot(Inventory inventory, int index, int x, int y) {
			super(inventory, index, x, y);
		}

		@Override
		public boolean canInsert(ItemStack stack) {
			return false;
		}

		@Override
		public boolean canTakeItems(PlayerEntity playerEntity) {
			return !getStack().isEmpty();
		}

		@Override
		public void onTakeItem(PlayerEntity player, ItemStack stack) {
			craftOnce();
			super.onTakeItem(player, stack);
		}
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int slot) {
		ItemStack newStack = ItemStack.EMPTY;
		Slot slotObj = this.slots.get(slot);
		if (slotObj == null || !slotObj.hasStack()) return ItemStack.EMPTY;

		ItemStack original = slotObj.getStack();
		newStack = original.copy();

		int inputEnd = ShipConstructorRecipes.INPUT_SLOTS;
		int resultSlot = inputEnd;
		int playerStart = inputEnd + 1;

		if (slot == resultSlot) {
			if (!this.insertItem(original, playerStart, this.slots.size(), true)) return ItemStack.EMPTY;
			slotObj.onQuickTransfer(original, newStack);
		} else if (slot < inputEnd) {
			if (!this.insertItem(original, playerStart, this.slots.size(), true)) return ItemStack.EMPTY;
		} else {
			if (!this.insertItem(original, 0, inputEnd, false)) return ItemStack.EMPTY;
		}

		if (original.isEmpty()) slotObj.setStack(ItemStack.EMPTY);
		else slotObj.markDirty();

		slotObj.onTakeItem(player, newStack);
		return newStack;
	}

	@Override
	public boolean canInsertIntoSlot(ItemStack stack, Slot slot) {
		return slot.id != ShipConstructorRecipes.INPUT_SLOTS && super.canInsertIntoSlot(stack, slot);
	}
}

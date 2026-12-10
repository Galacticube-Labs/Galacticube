package ru.galacticube.content.rocket;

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

/**
 * Fueling UI for a lunar rocket: insert {@link GCItems#ROCKET_FUEL} into the tank slot.
 */
public class RocketFuelScreenHandler extends ScreenHandler {
	private final LunarRocketBlockEntity rocket;
	private final Inventory fuelSlot;
	private final PropertyDelegate properties;

	public RocketFuelScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
		this(syncId, playerInventory, getRocket(playerInventory, buf.readBlockPos()), new ArrayPropertyDelegate(2));
	}

	public RocketFuelScreenHandler(int syncId, PlayerInventory playerInventory, LunarRocketBlockEntity rocket, PropertyDelegate properties) {
		super(GCScreenHandlers.ROCKET_FUEL, syncId);
		this.rocket = rocket;
		this.properties = properties;
		this.fuelSlot = new SimpleInventory(1) {
			@Override
			public boolean isValid(int slot, ItemStack stack) {
				return stack.isOf(GCItems.ROCKET_FUEL);
			}

			@Override
			public void markDirty() {
				super.markDirty();
				tryInsertFuel();
			}
		};

		// Matches textures/gui/rocket_fuel.png center slot
		this.addSlot(new Slot(fuelSlot, 0, 80, 35) {
			@Override
			public boolean canInsert(ItemStack stack) {
				return stack.isOf(GCItems.ROCKET_FUEL);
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
		syncFuelProps();
	}

	private static LunarRocketBlockEntity getRocket(PlayerInventory inv, BlockPos pos) {
		var be = inv.player.getWorld().getBlockEntity(pos);
		if (be instanceof LunarRocketBlockEntity rocket) return rocket;
		throw new IllegalStateException("LunarRocketBlockEntity not found at " + pos);
	}

	private void tryInsertFuel() {
		if (rocket.getWorld() == null || rocket.getWorld().isClient) return;
		ItemStack stack = fuelSlot.getStack(0);
		if (!stack.isOf(GCItems.ROCKET_FUEL)) return;
		int added = rocket.addFuel(stack.getCount());
		if (added > 0) {
			stack.decrement(added);
			if (stack.isEmpty()) fuelSlot.setStack(0, ItemStack.EMPTY);
			syncFuelProps();
		}
	}

	private void syncFuelProps() {
		properties.set(0, rocket.getFuel());
		properties.set(1, LunarRocketBlockEntity.MAX_FUEL);
	}

	public int getFuel() {
		return properties.get(0);
	}

	public int getMaxFuel() {
		return Math.max(1, properties.get(1));
	}

	public BlockPos getRocketPos() {
		return rocket.getPos();
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return rocket.getWorld() != null
				&& player.squaredDistanceTo(rocket.getPos().getX() + 0.5, rocket.getPos().getY() + 0.5, rocket.getPos().getZ() + 0.5) <= 64.0;
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int index) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasStack()) {
			ItemStack stack = slot.getStack();
			result = stack.copy();
			if (index == 0) {
				if (!this.insertItem(stack, 1, 37, true)) return ItemStack.EMPTY;
			} else if (stack.isOf(GCItems.ROCKET_FUEL)) {
				if (!this.insertItem(stack, 0, 1, false)) return ItemStack.EMPTY;
			} else {
				return ItemStack.EMPTY;
			}
			if (stack.isEmpty()) slot.setStack(ItemStack.EMPTY);
			else slot.markDirty();
		}
		return result;
	}

	@Override
	public void sendContentUpdates() {
		syncFuelProps();
		super.sendContentUpdates();
	}
}

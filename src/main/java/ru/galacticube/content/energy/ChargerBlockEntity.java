package ru.galacticube.content.energy;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import ru.galacticube.content.GCBlockEntities;
import ru.galacticube.content.items.BatteryItem;

/**
 * Receives GE from the network and pumps it into a battery item in its slot.
 */
public class ChargerBlockEntity extends EnergyMachineBlockEntity implements Inventory, ExtendedScreenHandlerFactory {
	public static final int CAPACITY = 40000;
	public static final int CHARGE_RATE = 120;
	public static final int SLOT_BATTERY = 0;

	private final DefaultedList<ItemStack> items = DefaultedList.ofSize(1, ItemStack.EMPTY);

	private final PropertyDelegate properties = new PropertyDelegate() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 0 -> energy;
				case 1 -> capacity;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			if (index == 0) energy = value;
		}

		@Override
		public int size() {
			return 2;
		}
	};

	public ChargerBlockEntity(BlockPos pos, BlockState state) {
		super(GCBlockEntities.CHARGER, pos, state, CAPACITY);
	}

	@Override
	public boolean canReceive() {
		return true;
	}

	@Override
	public boolean canExtract() {
		return false;
	}

	public PropertyDelegate getProperties() {
		return properties;
	}

	public static void tick(World world, BlockPos pos, BlockState state, ChargerBlockEntity be) {
		if (world.isClient) return;
		ItemStack stack = be.items.get(SLOT_BATTERY);
		if (be.energy > 0 && BatteryItem.isBattery(stack)) {
			int stored = BatteryItem.getEnergy(stack);
			int max = BatteryItem.getMaxEnergy(stack);
			int room = max - stored;
			if (room > 0) {
				int moved = Math.min(Math.min(CHARGE_RATE, be.energy), room);
				if (moved > 0) {
					BatteryItem.setEnergy(stack, stored + moved);
					be.energy -= moved;
					be.markDirty();
				}
			}
		}
	}

	// --- ScreenHandlerFactory ---
	@Override
	public Text getDisplayName() {
		return Text.translatable("block.galacticube.charger");
	}

	@Override
	public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
		buf.writeBlockPos(pos);
	}

	@Override
	public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
		return new ChargerScreenHandler(syncId, inv, this, properties);
	}

	// --- Inventory ---
	@Override
	public int size() {
		return items.size();
	}

	@Override
	public boolean isEmpty() {
		return items.get(0).isEmpty();
	}

	@Override
	public ItemStack getStack(int slot) {
		return items.get(slot);
	}

	@Override
	public ItemStack removeStack(int slot, int amount) {
		ItemStack r = Inventories.splitStack(items, slot, amount);
		if (!r.isEmpty()) markDirty();
		return r;
	}

	@Override
	public ItemStack removeStack(int slot) {
		return Inventories.removeStack(items, slot);
	}

	@Override
	public void setStack(int slot, ItemStack stack) {
		items.set(slot, stack);
		if (stack.getCount() > stack.getMaxCount()) stack.setCount(stack.getMaxCount());
		markDirty();
	}

	@Override
	public boolean canPlayerUse(PlayerEntity player) {
		return player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
	}

	@Override
	public void clear() {
		items.clear();
	}

	@Override
	public boolean isValid(int slot, ItemStack stack) {
		return BatteryItem.isBattery(stack);
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		Inventories.writeNbt(nbt, items);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		Inventories.readNbt(nbt, items);
	}
}

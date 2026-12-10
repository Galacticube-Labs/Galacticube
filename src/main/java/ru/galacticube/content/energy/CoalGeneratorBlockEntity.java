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

/**
 * Burns furnace fuel to produce GE while there is room in the buffer, then pushes
 * energy out through the cable network.
 */
public class CoalGeneratorBlockEntity extends EnergyMachineBlockEntity implements Inventory, ExtendedScreenHandlerFactory {
	public static final int CAPACITY = 24000;
	public static final int ENERGY_PER_TICK = 20;
	public static final int SLOT_FUEL = 0;

	private final DefaultedList<ItemStack> items = DefaultedList.ofSize(1, ItemStack.EMPTY);
	private int burnTime;
	private int burnTotal;

	private final PropertyDelegate properties = new PropertyDelegate() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 0 -> energy;
				case 1 -> capacity;
				case 2 -> burnTime;
				case 3 -> burnTotal;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			switch (index) {
				case 0 -> energy = value;
				case 2 -> burnTime = value;
				case 3 -> burnTotal = value;
			}
		}

		@Override
		public int size() {
			return 4;
		}
	};

	public CoalGeneratorBlockEntity(BlockPos pos, BlockState state) {
		super(GCBlockEntities.COAL_GENERATOR, pos, state, CAPACITY);
	}

	@Override
	public boolean canExtract() {
		return true;
	}

	@Override
	public boolean canReceive() {
		return false;
	}

	public PropertyDelegate getProperties() {
		return properties;
	}

	public boolean isBurning() {
		return burnTime > 0;
	}

	public static void tick(World world, BlockPos pos, BlockState state, CoalGeneratorBlockEntity be) {
		if (world.isClient) return;
		boolean dirty = false;
		boolean hasRoom = be.energy < be.capacity;

		if (be.burnTime > 0) {
			be.burnTime--;
			if (hasRoom) {
				be.energy = Math.min(be.capacity, be.energy + ENERGY_PER_TICK);
			}
			dirty = true;
		}

		// Light a new fuel item only when there is room to store the energy.
		if (be.burnTime == 0 && hasRoom) {
			ItemStack fuel = be.items.get(SLOT_FUEL);
			int fuelTicks = net.minecraft.block.entity.AbstractFurnaceBlockEntity.createFuelTimeMap()
					.getOrDefault(fuel.getItem(), 0);
			if (fuelTicks > 0) {
				be.burnTotal = fuelTicks;
				be.burnTime = fuelTicks;
				fuel.decrement(1);
				be.items.set(SLOT_FUEL, fuel.isEmpty() ? ItemStack.EMPTY : fuel);
				dirty = true;
			}
		}

		EnergyNet.distribute(world, pos, be);

		if (dirty) be.markDirty();
	}

	// --- ScreenHandlerFactory ---
	@Override
	public Text getDisplayName() {
		return Text.translatable("block.galacticube.coal_generator");
	}

	@Override
	public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
		buf.writeBlockPos(pos);
	}

	@Override
	public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
		return new CoalGeneratorScreenHandler(syncId, inv, this, properties);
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
		return net.minecraft.block.entity.AbstractFurnaceBlockEntity.canUseAsFuel(stack);
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		Inventories.writeNbt(nbt, items);
		nbt.putInt("BurnTime", burnTime);
		nbt.putInt("BurnTotal", burnTotal);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		Inventories.readNbt(nbt, items);
		burnTime = nbt.getInt("BurnTime");
		burnTotal = nbt.getInt("BurnTotal");
	}
}

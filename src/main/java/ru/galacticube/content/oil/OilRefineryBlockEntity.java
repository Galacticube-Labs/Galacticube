package ru.galacticube.content.oil;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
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
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCItems;

/**
 * Crude oil / Titan methane bucket → rocket fuel (+ empty bucket).
 * Slots: 0 = fluid bucket input, 1 = rocket fuel output, 2 = empty bucket output.
 * {@link GCBlocks#TITAN_METHANE_REFINERY} accepts methane; {@link GCBlocks#OIL_REFINERY} accepts crude oil.
 */
public class OilRefineryBlockEntity extends BlockEntity implements Inventory, ExtendedScreenHandlerFactory {
	public static final int PROCESS_TIME = 200; // 10s
	public static final int SLOT_INPUT = 0;
	public static final int SLOT_FUEL_OUT = 1;
	public static final int SLOT_BUCKET_OUT = 2;

	private final DefaultedList<ItemStack> items = DefaultedList.ofSize(3, ItemStack.EMPTY);
	private int processTime;
	private int processTotal = PROCESS_TIME;

	private final PropertyDelegate properties = new PropertyDelegate() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 0 -> processTime;
				case 1 -> processTotal;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			switch (index) {
				case 0 -> processTime = value;
				case 1 -> processTotal = value;
			}
		}

		@Override
		public int size() {
			return 2;
		}
	};

	public OilRefineryBlockEntity(BlockPos pos, BlockState state) {
		super(GCBlockEntities.OIL_REFINERY, pos, state);
	}

	public PropertyDelegate getProperties() {
		return properties;
	}

	public boolean isMethaneMachine() {
		return getCachedState().isOf(GCBlocks.TITAN_METHANE_REFINERY);
	}

	public boolean isValidInput(ItemStack stack) {
		return isMethaneMachine() ? stack.isOf(GCItems.METHANE_BUCKET) : stack.isOf(GCItems.CRUDE_OIL_BUCKET);
	}

	public static void tick(World world, BlockPos pos, BlockState state, OilRefineryBlockEntity be) {
		if (world.isClient) return;
		ItemStack input = be.items.get(SLOT_INPUT);
		boolean canProcess = be.isValidInput(input)
				&& canInsert(be.items.get(SLOT_FUEL_OUT), new ItemStack(GCItems.ROCKET_FUEL))
				&& canInsert(be.items.get(SLOT_BUCKET_OUT), new ItemStack(Items.BUCKET));

		if (canProcess) {
			be.processTime++;
			if (be.processTime >= be.processTotal) {
				be.processTime = 0;
				input.decrement(1);
				be.items.set(SLOT_INPUT, input.isEmpty() ? ItemStack.EMPTY : input);
				insert(be.items, SLOT_FUEL_OUT, new ItemStack(GCItems.ROCKET_FUEL));
				insert(be.items, SLOT_BUCKET_OUT, new ItemStack(Items.BUCKET));
				be.markDirty();
			}
		} else if (be.processTime > 0) {
			be.processTime = Math.max(0, be.processTime - 2);
		}
	}

	private static boolean canInsert(ItemStack existing, ItemStack toAdd) {
		if (existing.isEmpty()) return true;
		return ItemStack.canCombine(existing, toAdd)
				&& existing.getCount() + toAdd.getCount() <= existing.getMaxCount();
	}

	private static void insert(DefaultedList<ItemStack> items, int slot, ItemStack add) {
		ItemStack cur = items.get(slot);
		if (cur.isEmpty()) {
			items.set(slot, add);
		} else {
			cur.increment(add.getCount());
		}
	}

	@Override
	public Text getDisplayName() {
		return Text.translatable(isMethaneMachine()
				? "block.galacticube.titan_methane_refinery"
				: "block.galacticube.oil_refinery");
	}

	@Override
	public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
		buf.writeBlockPos(pos);
	}

	@Override
	public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
		return new OilRefineryScreenHandler(syncId, playerInventory, this, properties);
	}

	@Override
	public int size() {
		return items.size();
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack s : items) if (!s.isEmpty()) return false;
		return true;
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
		if (slot == SLOT_INPUT) return isValidInput(stack);
		return false;
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		Inventories.writeNbt(nbt, items);
		nbt.putInt("ProcessTime", processTime);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		Inventories.readNbt(nbt, items);
		processTime = nbt.getInt("ProcessTime");
	}
}

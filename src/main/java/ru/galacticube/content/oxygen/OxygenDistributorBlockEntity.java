package ru.galacticube.content.oxygen;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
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
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import ru.galacticube.content.GCBlockEntities;
import ru.galacticube.content.energy.EnergyMachineBlockEntity;
import ru.galacticube.content.items.OxygenTankItem;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Consumes GE + oxygen tank contents to pressurize a sealed room (BFS flood-fill).
 * Open-to-sky rooms fail — oxygen leaks to vacuum. Max volume {@link #MAX_VOLUME}.
 */
public class OxygenDistributorBlockEntity extends EnergyMachineBlockEntity implements Inventory, ExtendedScreenHandlerFactory {
	public static final int CAPACITY = 20000;
	public static final int ENERGY_PER_TICK = 8;
	public static final int MAX_VOLUME = 2500;
	public static final int SLOT_TANK = 0;
	/** Flood refresh interval (ticks). */
	public static final int REFRESH_INTERVAL = 40;
	/** Drain 1 oxygen-second from the tank every this many ticks while sealed. */
	public static final int OXYGEN_DRAIN_INTERVAL = 40;

	private final DefaultedList<ItemStack> items = DefaultedList.ofSize(1, ItemStack.EMPTY);
	private UUID distributorId = UUID.randomUUID();
	private boolean sealed;
	private int volume;
	private int tickAge;

	private final PropertyDelegate properties = new PropertyDelegate() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 0 -> energy;
				case 1 -> capacity;
				case 2 -> sealed ? 1 : 0;
				case 3 -> volume;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			switch (index) {
				case 0 -> energy = value;
				case 2 -> sealed = value != 0;
				case 3 -> volume = value;
			}
		}

		@Override
		public int size() {
			return 4;
		}
	};

	public OxygenDistributorBlockEntity(BlockPos pos, BlockState state) {
		super(GCBlockEntities.OXYGEN_DISTRIBUTOR, pos, state, CAPACITY);
	}

	public PropertyDelegate getProperties() {
		return properties;
	}

	@Override
	public boolean canReceive() {
		return true;
	}

	@Override
	public boolean canExtract() {
		return false;
	}

	public boolean isSealed() {
		return sealed;
	}

	public int getVolume() {
		return volume;
	}

	public static void tick(World world, BlockPos pos, BlockState state, OxygenDistributorBlockEntity be) {
		if (world.isClient) return;
		be.tickAge++;

		boolean hasPower = be.energy >= ENERGY_PER_TICK;
		boolean hasOxygen = false;
		ItemStack tank = be.items.get(SLOT_TANK);
		if (OxygenTankItem.isOxygenTank(tank) && OxygenTankItem.getOxygen(tank) > 0) {
			hasOxygen = true;
		}

		if (!hasPower || !hasOxygen) {
			if (be.sealed || be.volume > 0) {
				OxygenAtmosphere.release(world, be.distributorId);
				be.sealed = false;
				be.volume = 0;
				be.markDirty();
			}
			return;
		}

		be.energy -= ENERGY_PER_TICK;

		if (be.tickAge % REFRESH_INTERVAL == 0) {
			FloodResult result = flood(world, pos);
			OxygenAtmosphere.release(world, be.distributorId);
			if (result.ok) {
				OxygenAtmosphere.claim(world, be.distributorId, result.air);
				be.sealed = true;
				be.volume = result.air.size();
			} else {
				be.sealed = false;
				be.volume = 0;
			}
			be.markDirty();
		}

		if (be.sealed && be.tickAge % OXYGEN_DRAIN_INTERVAL == 0) {
			OxygenTankItem.tryConsumeOxygen(tank, 1);
			be.markDirty();
		}
	}

	private record FloodResult(boolean ok, Set<Long> air) {}

	/**
	 * Flood air adjacent to the distributor. Fails if the cavity opens to the sky
	 * or exceeds {@link #MAX_VOLUME} (leaks / too large to pressurize).
	 */
	private static FloodResult flood(World world, BlockPos origin) {
		Set<Long> visited = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();

		for (Direction dir : Direction.values()) {
			BlockPos start = origin.offset(dir);
			if (isAirLike(world, start)) {
				queue.add(start);
				visited.add(start.asLong());
			}
		}
		if (queue.isEmpty()) {
			return new FloodResult(false, Set.of());
		}

		while (!queue.isEmpty()) {
			if (visited.size() > MAX_VOLUME) {
				return new FloodResult(false, Set.of());
			}
			BlockPos cur = queue.poll();
			// Open sky = leak into vacuum
			if (world.isSkyVisible(cur)) {
				return new FloodResult(false, Set.of());
			}
			for (Direction dir : Direction.values()) {
				BlockPos np = cur.offset(dir);
				long packed = np.asLong();
				if (visited.contains(packed)) continue;
				if (!isAirLike(world, np)) continue;
				visited.add(packed);
				queue.add(np);
			}
		}
		return new FloodResult(true, visited);
	}

	private static boolean isAirLike(World world, BlockPos pos) {
		BlockState state = world.getBlockState(pos);
		if (state.isAir()) return true;
		if (state.isOf(Blocks.CAVE_AIR) || state.isOf(Blocks.VOID_AIR)) return true;
		// Non-solid replaceable (torches, carpets, etc.) count as breathable volume
		return !state.isSolidBlock(world, pos) && state.getFluidState().isEmpty();
	}

	@Override
	public void markRemoved() {
		if (world != null && !world.isClient) {
			OxygenAtmosphere.release(world, distributorId);
		}
		super.markRemoved();
	}

	// --- Inventory (tank slot; no GUI yet — right-click insert via hopper/drop later; use block interaction) ---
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
		return OxygenTankItem.isOxygenTank(stack);
	}

	public Text statusMessage() {
		if (sealed) {
			return Text.translatable("message.galacticube.oxygen_distributor.sealed", volume);
		}
		return Text.translatable("message.galacticube.oxygen_distributor.unsealed");
	}

	@Override
	public Text getDisplayName() {
		return Text.translatable("block.galacticube.oxygen_distributor");
	}

	@Override
	public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
		buf.writeBlockPos(pos);
	}

	@Override
	public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
		return new OxygenDistributorScreenHandler(syncId, inv, this, properties);
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		Inventories.writeNbt(nbt, items);
		nbt.putUuid("DistributorId", distributorId);
		nbt.putBoolean("Sealed", sealed);
		nbt.putInt("Volume", volume);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		Inventories.readNbt(nbt, items);
		if (nbt.containsUuid("DistributorId")) {
			distributorId = nbt.getUuid("DistributorId");
		}
		sealed = nbt.getBoolean("Sealed");
		volume = nbt.getInt("Volume");
	}
}

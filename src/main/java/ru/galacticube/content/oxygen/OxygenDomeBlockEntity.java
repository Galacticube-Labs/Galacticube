package ru.galacticube.content.oxygen;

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
import ru.galacticube.content.energy.EnergyMachineBlockEntity;
import ru.galacticube.content.items.OxygenTankItem;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Small open-air oxygen bubble (sphere). No walls/roof required — unlike
 * {@link OxygenDistributorBlockEntity} sealed rooms.
 */
public class OxygenDomeBlockEntity extends EnergyMachineBlockEntity implements Inventory, ExtendedScreenHandlerFactory {
	public static final int CAPACITY = 16000;
	public static final int ENERGY_PER_TICK = 10;
	public static final int RADIUS = 4;
	public static final int SLOT_TANK = 0;
	public static final int REFRESH_INTERVAL = 40;
	public static final int OXYGEN_DRAIN_INTERVAL = 30;

	private final DefaultedList<ItemStack> items = DefaultedList.ofSize(1, ItemStack.EMPTY);
	private UUID domeId = UUID.randomUUID();
	private boolean active;
	private int volume;
	private int tickAge;

	private final PropertyDelegate properties = new PropertyDelegate() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 0 -> energy;
				case 1 -> capacity;
				case 2 -> active ? 1 : 0;
				case 3 -> volume;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			switch (index) {
				case 0 -> energy = value;
				case 2 -> active = value != 0;
				case 3 -> volume = value;
			}
		}

		@Override
		public int size() {
			return 4;
		}
	};

	public OxygenDomeBlockEntity(BlockPos pos, BlockState state) {
		super(GCBlockEntities.OXYGEN_DOME, pos, state, CAPACITY);
	}

	public PropertyDelegate getProperties() {
		return properties;
	}

	public boolean isActive() {
		return active;
	}

	public int getVolume() {
		return volume;
	}

	@Override
	public boolean canReceive() {
		return true;
	}

	@Override
	public boolean canExtract() {
		return false;
	}

	public static void tick(World world, BlockPos pos, BlockState state, OxygenDomeBlockEntity be) {
		if (world.isClient) return;
		be.tickAge++;

		ItemStack tank = be.items.get(SLOT_TANK);
		boolean hasOxygen = OxygenTankItem.isOxygenTank(tank) && OxygenTankItem.getOxygen(tank) > 0;
		boolean hasPower = be.energy >= ENERGY_PER_TICK;

		if (!hasPower || !hasOxygen) {
			if (be.active || be.volume > 0) {
				OxygenAtmosphere.release(world, be.domeId);
				be.active = false;
				be.volume = 0;
				be.markDirty();
			}
			syncActive(world, pos, state, false);
			return;
		}

		be.energy -= ENERGY_PER_TICK;

		if (be.tickAge % REFRESH_INTERVAL == 0) {
			Set<Long> air = sphere(pos, RADIUS);
			OxygenAtmosphere.release(world, be.domeId);
			OxygenAtmosphere.claim(world, be.domeId, air);
			be.active = true;
			be.volume = air.size();
			be.markDirty();
		}

		if (be.active && be.tickAge % OXYGEN_DRAIN_INTERVAL == 0) {
			OxygenTankItem.tryConsumeOxygen(tank, 1);
			be.markDirty();
		}
		syncActive(world, pos, state, be.active);
	}

	private static void syncActive(World world, BlockPos pos, BlockState state, boolean active) {
		if (state.get(OxygenDomeBlock.ACTIVE) != active) {
			world.setBlockState(pos, state.with(OxygenDomeBlock.ACTIVE, active), 3);
		}
	}

	/** Open sphere of air cells around the dome (no seal check). */
	private static Set<Long> sphere(BlockPos origin, int radius) {
		Set<Long> set = new HashSet<>();
		int r2 = radius * radius;
		for (int dy = -radius; dy <= radius; dy++) {
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (dx * dx + dy * dy + dz * dz <= r2) {
						set.add(origin.add(dx, dy, dz).asLong());
					}
				}
			}
		}
		return set;
	}

	@Override
	public void markRemoved() {
		if (world != null && !world.isClient) {
			OxygenAtmosphere.release(world, domeId);
		}
		super.markRemoved();
	}

	@Override
	public Text getDisplayName() {
		return Text.translatable("block.galacticube.oxygen_dome");
	}

	@Override
	public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
		buf.writeBlockPos(pos);
	}

	@Override
	public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
		return new OxygenDomeScreenHandler(syncId, inv, this, properties);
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
		return OxygenTankItem.isOxygenTank(stack);
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		Inventories.writeNbt(nbt, items);
		nbt.putUuid("DomeId", domeId);
		nbt.putBoolean("Active", active);
		nbt.putInt("Volume", volume);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		Inventories.readNbt(nbt, items);
		if (nbt.containsUuid("DomeId")) domeId = nbt.getUuid("DomeId");
		active = nbt.getBoolean("Active");
		volume = nbt.getInt("Volume");
	}
}

package ru.galacticube.content.energy;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

/**
 * Base block entity holding a GE buffer with NBT persistence.
 */
public abstract class EnergyMachineBlockEntity extends BlockEntity implements EnergyHolder {
	protected int energy;
	protected final int capacity;

	protected EnergyMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacity) {
		super(type, pos, state);
		this.capacity = Math.max(1, capacity);
	}

	@Override
	public int getStoredEnergy() {
		return energy;
	}

	@Override
	public int getEnergyCapacity() {
		return capacity;
	}

	@Override
	public int insertEnergy(int max) {
		if (max <= 0 || !canReceive()) return 0;
		int accepted = Math.min(max, capacity - energy);
		if (accepted <= 0) return 0;
		energy += accepted;
		markDirty();
		return accepted;
	}

	@Override
	public int extractEnergy(int max) {
		if (max <= 0 || !canExtract()) return 0;
		int taken = Math.min(max, energy);
		if (taken <= 0) return 0;
		energy -= taken;
		markDirty();
		return taken;
	}

	@Override
	public int refundEnergy(int amount) {
		if (amount <= 0) return 0;
		int room = capacity - energy;
		if (room <= 0) return 0;
		int accepted = Math.min(amount, room);
		energy += accepted;
		markDirty();
		return accepted;
	}

	protected void setEnergy(int value) {
		energy = MathHelper.clamp(value, 0, capacity);
	}

	@Override
	protected void writeNbt(NbtCompound nbt) {
		super.writeNbt(nbt);
		nbt.putInt("Energy", energy);
	}

	@Override
	public void readNbt(NbtCompound nbt) {
		super.readNbt(nbt);
		energy = MathHelper.clamp(nbt.getInt("Energy"), 0, capacity);
	}
}

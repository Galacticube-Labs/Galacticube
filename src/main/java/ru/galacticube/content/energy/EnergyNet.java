package ru.galacticube.content.energy;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import ru.galacticube.content.GCBlocks;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Minimal push-based energy distribution. On a source's server tick it floods out through
 * {@code energy_cable} blocks (and direct face contact), collects every receiving
 * {@link EnergyHolder}, and shares the source's available energy fairly among them.
 */
public final class EnergyNet {
	private EnergyNet() {}

	/** Max cable blocks walked per push (prevents runaway loops on huge grids). */
	private static final int MAX_CABLES = 512;

	public static void distribute(World world, BlockPos sourcePos, EnergyHolder source) {
		if (world.isClient || source == null || !source.canExtract()) return;
		int available = source.getStoredEnergy();
		if (available <= 0) return;

		Map<BlockPos, EnergyHolder> receivers = collectReceivers(world, sourcePos, source);
		if (receivers.isEmpty()) return;

		List<EnergyHolder> list = new ArrayList<>(receivers.values());
		int budget = source.extractEnergy(available);
		if (budget <= 0) return;

		int moved = 0;
		int share = Math.max(1, budget / list.size());
		// Pass 1: fair share
		for (EnergyHolder r : list) {
			if (moved >= budget) break;
			int give = Math.min(share, budget - moved);
			moved += r.insertEnergy(give);
		}
		// Pass 2: dump any remainder into whoever still has room
		for (EnergyHolder r : list) {
			if (moved >= budget) break;
			moved += r.insertEnergy(budget - moved);
		}
		// Return whatever couldn't be placed (generators reject insertEnergy)
		if (moved < budget) {
			source.refundEnergy(budget - moved);
		}
	}

	private static Map<BlockPos, EnergyHolder> collectReceivers(World world, BlockPos sourcePos, EnergyHolder source) {
		Map<BlockPos, EnergyHolder> receivers = new LinkedHashMap<>();
		Set<BlockPos> visitedCables = new HashSet<>();
		ArrayDeque<BlockPos> frontier = new ArrayDeque<>();

		// Seed from the source's six faces.
		scanNeighbors(world, sourcePos, source, receivers, visitedCables, frontier);

		int walked = 0;
		while (!frontier.isEmpty() && walked < MAX_CABLES) {
			BlockPos cable = frontier.poll();
			walked++;
			scanNeighbors(world, cable, source, receivers, visitedCables, frontier);
		}
		return receivers;
	}

	private static void scanNeighbors(World world, BlockPos from, EnergyHolder source,
									  Map<BlockPos, EnergyHolder> receivers,
									  Set<BlockPos> visitedCables, ArrayDeque<BlockPos> frontier) {
		for (Direction dir : Direction.values()) {
			BlockPos np = from.offset(dir);
			BlockState ns = world.getBlockState(np);
			if (ns.isOf(GCBlocks.ENERGY_CABLE)) {
				if (visitedCables.add(np)) {
					frontier.add(np);
				}
				continue;
			}
			if (receivers.containsKey(np)) continue;
			BlockEntity be = world.getBlockEntity(np);
			if (be instanceof EnergyHolder h && h != source && h.canReceive()
					&& h.getStoredEnergy() < h.getEnergyCapacity()) {
				receivers.put(np, h);
			}
		}
	}
}

package ru.galacticube.content.station;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.GCItems;
import ru.galacticube.content.items.OxygenTankItem;
import ru.galacticube.content.oxygen.OxygenDistributorBlockEntity;

import java.util.UUID;

/**
 * Builds / expands player orbital stations in {@code earth_orbit}.
 * Stations are created manually (map card / Station Core) — never auto-built on arrival.
 */
public final class OrbitalStationManager {
	/** Deck height of every starter station. */
	public static final int STATION_Y = 128;
	private static final int SPACING = 256;

	private OrbitalStationManager() {}

	/** World XZ of the player's station origin (center of the deck). */
	public static BlockPos stationOrigin(UUID playerId) {
		int h = playerId != null ? playerId.hashCode() : 0;
		int gx = (h % 64) - 32;
		int gz = ((h >>> 6) % 64) - 32;
		return new BlockPos(gx * SPACING, STATION_Y, gz * SPACING);
	}

	/** True only when the full starter habitat exists (core + life support). */
	public static boolean hasPlayerStation(ServerWorld world, UUID playerId) {
		BlockPos origin = stationOrigin(playerId);
		if (!(world.getBlockState(origin.up(1)).getBlock() instanceof StationCoreBlock)) {
			return false;
		}
		// Life-support bay (NW interior) is unique to the starter build
		return world.getBlockState(origin.add(-2, 2, -2)).isOf(GCBlocks.OXYGEN_DISTRIBUTOR);
	}

	/**
	 * Landing coords for arrival. Uses the real station if built; otherwise a tiny
	 * scaffold pad (no habitat) so the player is not left in the void.
	 */
	public static int[] landingSpot(ServerWorld world, UUID playerId) {
		BlockPos origin = stationOrigin(playerId);
		if (!hasPlayerStation(world, playerId)) {
			placeEmergencyPad(world, origin);
			return new int[]{origin.getX(), origin.getY() + 1, origin.getZ() + 2};
		}
		// Inside sealed hub, south of the core console
		return new int[]{origin.getX(), origin.getY() + 1, origin.getZ() + 1};
	}

	/** Consume one Station Core and deploy the starter habitat at the player's pad. */
	public static boolean tryCreateStation(ServerPlayerEntity player) {
		if (player.getServer() == null) return false;
		ServerWorld orbit = player.getServer().getWorld(GCDimensions.EARTH_ORBIT_WORLD);
		if (orbit == null) {
			player.sendMessage(Text.translatable("message.galacticube.station.create_failed"), true);
			return false;
		}
		if (hasPlayerStation(orbit, player.getUuid())) {
			player.sendMessage(Text.translatable("message.galacticube.station.already_exists"), true);
			return false;
		}
		if (!consumeStationCore(player)) {
			player.sendMessage(Text.translatable("message.galacticube.station.need_core"), true);
			return false;
		}
		BlockPos origin = stationOrigin(player.getUuid());
		forceChunk(orbit, origin);
		buildStarterModule(orbit, origin);
		player.sendMessage(Text.translatable("message.galacticube.station.created"), false);
		return true;
	}

	/**
	 * Deploy starter module around an already-placed Station Core in Earth Orbit
	 * (manual in-world placement).
	 */
	public static boolean deployAroundPlacedCore(ServerWorld world, BlockPos corePos, ServerPlayerEntity player) {
		if (!world.getRegistryKey().equals(GCDimensions.EARTH_ORBIT_WORLD)) return false;
		BlockPos origin = stationOrigin(player.getUuid());
		if (hasPlayerStation(world, player.getUuid())) {
			player.sendMessage(Text.translatable("message.galacticube.station.already_exists"), true);
			if (!corePos.equals(origin.up(1)) && world.getBlockState(corePos).isOf(GCBlocks.STATION_CORE)) {
				world.setBlockState(corePos, Blocks.AIR.getDefaultState(), 3);
			}
			return false;
		}
		forceChunk(world, origin);
		if (!corePos.equals(origin.up(1)) && world.getBlockState(corePos).isOf(GCBlocks.STATION_CORE)) {
			world.setBlockState(corePos, Blocks.AIR.getDefaultState(), 3);
		}
		buildStarterModule(world, origin);
		player.sendMessage(Text.translatable("message.galacticube.station.created"), false);
		return true;
	}

	private static boolean isStationCoreStack(ItemStack stack) {
		if (stack == null || stack.isEmpty()) return false;
		var item = stack.getItem();
		if (item == GCBlocks.STATION_CORE.asItem()) return true;
		if (item instanceof net.minecraft.item.BlockItem blockItem
				&& blockItem.getBlock() == GCBlocks.STATION_CORE) {
			return true;
		}
		var id = net.minecraft.registry.Registries.ITEM.getId(item);
		return GalacticubeMod.id("station_core").equals(id);
	}

	private static boolean consumeStationCore(ServerPlayerEntity player) {
		// Creative / spectator never spend the core
		if (player.isCreative() || player.isSpectator()
				|| player.interactionManager.getGameMode().isCreative()) {
			return true;
		}
		var inv = player.getInventory();
		// Hotbar + main + offhand (+ armor slots — harmless to scan)
		for (int i = 0; i < inv.size(); i++) {
			ItemStack stack = inv.getStack(i);
			if (isStationCoreStack(stack)) {
				stack.decrement(1);
				inv.markDirty();
				player.currentScreenHandler.sendContentUpdates();
				return true;
			}
		}
		// Cursor stack while a screen is open (map / inventory)
		ItemStack cursor = player.currentScreenHandler.getCursorStack();
		if (isStationCoreStack(cursor)) {
			cursor.decrement(1);
			player.currentScreenHandler.setCursorStack(cursor.isEmpty() ? ItemStack.EMPTY : cursor);
			player.currentScreenHandler.sendContentUpdates();
			return true;
		}
		return false;
	}

	private static void forceChunk(ServerWorld world, BlockPos origin) {
		int cx = origin.getX() >> 4;
		int cz = origin.getZ() >> 4;
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				world.getChunk(cx + dx, cz + dz);
			}
		}
	}

	/** Bare 3×3 deck so arrival without a station is survivable. */
	private static void placeEmergencyPad(ServerWorld world, BlockPos origin) {
		BlockState floor = GCBlocks.ROCKET_METAL.getDefaultState();
		BlockPos.Mutable m = new BlockPos.Mutable();
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				m.set(origin.getX() + dx, origin.getY(), origin.getZ() + dz);
				if (world.getBlockState(m).isAir()) {
					world.setBlockState(m, floor, 3);
				}
			}
		}
	}

	/**
	 * Professional starter orbital station:
	 * sealed observation hub, airlock vestibule, solar wings, antenna mast,
	 * cable power grid, primed oxygen distributor (full tank + GE).
	 */
	public static void buildStarterModule(ServerWorld world, BlockPos origin) {
		BlockState floor = GCBlocks.ROCKET_METAL.getDefaultState();
		BlockState wall = GCBlocks.ROCKET_PANEL.getDefaultState();
		BlockState dark = GCBlocks.ROCKET_DARK.getDefaultState();
		BlockState accent = GCBlocks.ROCKET_RED.getDefaultState();
		BlockState glass = GCBlocks.SPACE_GLASS.getDefaultState();
		BlockState cable = GCBlocks.ENERGY_CABLE.getDefaultState();
		BlockState solar = GCBlocks.SOLAR_PANEL.getDefaultState();
		BlockState air = Blocks.AIR.getDefaultState();
		BlockState light = Blocks.SEA_LANTERN.getDefaultState();
		BlockState door = Blocks.IRON_DOOR.getDefaultState();

		BlockPos.Mutable m = new BlockPos.Mutable();
		int ox = origin.getX();
		int oy = origin.getY();
		int oz = origin.getZ();

		// ── Outer service deck 13×13 ──
		for (int dx = -6; dx <= 6; dx++) {
			for (int dz = -6; dz <= 6; dz++) {
				m.set(ox + dx, oy, oz + dz);
				boolean rim = Math.abs(dx) == 6 || Math.abs(dz) == 6;
				boolean stripe = (Math.abs(dx) == 4 || Math.abs(dz) == 4) && Math.abs(dx) <= 5 && Math.abs(dz) <= 5;
				if (rim) {
					world.setBlockState(m, dark, 3);
				} else if (stripe && (dx + dz) % 2 == 0) {
					world.setBlockState(m, accent, 3);
				} else {
					world.setBlockState(m, floor, 3);
				}
			}
		}

		// Corner docking pylons
		for (int[] c : new int[][]{{-6, -6}, {-6, 6}, {6, -6}, {6, 6}}) {
			for (int dy = 1; dy <= 2; dy++) {
				m.set(ox + c[0], oy + dy, oz + c[1]);
				world.setBlockState(m, dark, 3);
			}
			m.set(ox + c[0], oy + 3, oz + c[1]);
			world.setBlockState(m, accent, 3);
		}

		// ── Sealed central hub (7×7 shell, interior 5×5, height 5) ──
		int y0 = oy + 1; // floor of habitat (= core Y)
		int y1 = oy + 5; // roof
		for (int dy = y0; dy <= y1; dy++) {
			for (int dx = -3; dx <= 3; dx++) {
				for (int dz = -3; dz <= 3; dz++) {
					boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3 || dy == y0 || dy == y1;
					m.set(ox + dx, dy, oz + dz);
					if (!edge) {
						world.setBlockState(m, air, 3);
						continue;
					}
					// Airlock doorway south (will be sealed with iron door)
					if (dz == 3 && dx == 0 && (dy == y0 + 1 || dy == y0 + 2)) {
						world.setBlockState(m, air, 3);
						continue;
					}
					// Observation windows
					boolean windowBand = dy == y0 + 2 || dy == y0 + 3;
					boolean sideWin = windowBand && Math.abs(dx) == 3 && Math.abs(dz) <= 1;
					boolean northWin = windowBand && dz == -3 && Math.abs(dx) <= 1;
					boolean southWin = windowBand && dz == 3 && Math.abs(dx) == 2;
					if (dy == y1) {
						// Opaque roof required — glass would leak sky light and break oxygen seal
						boolean ridge = Math.abs(dx) == 0 || Math.abs(dz) == 0;
						world.setBlockState(m, ridge ? accent : dark, 3);
					} else if (dy == y0) {
						world.setBlockState(m, floor, 3);
					} else if (sideWin || northWin || southWin) {
						world.setBlockState(m, glass, 3);
					} else {
						world.setBlockState(m, wall, 3);
					}
				}
			}
		}

		// Interior ceiling lights
		m.set(ox - 1, y1 - 1, oz - 1);
		world.setBlockState(m, light, 3);
		m.set(ox + 1, y1 - 1, oz - 1);
		world.setBlockState(m, light, 3);
		m.set(ox - 1, y1 - 1, oz + 1);
		world.setBlockState(m, light, 3);
		m.set(ox + 1, y1 - 1, oz + 1);
		world.setBlockState(m, light, 3);

		// Station core console (center floor)
		m.set(ox, y0, oz);
		world.setBlockState(m, GCBlocks.STATION_CORE.getDefaultState(), 3);

		// ── South airlock vestibule (sealed buffer before vacuum) ──
		for (int dz = 4; dz <= 6; dz++) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = y0; dy <= y0 + 3; dy++) {
					boolean edge = Math.abs(dx) == 1 || dz == 6 || dy == y0 || dy == y0 + 3;
					m.set(ox + dx, dy, oz + dz);
					if (!edge) {
						world.setBlockState(m, air, 3);
					} else if (dy == y0) {
						world.setBlockState(m, floor, 3);
					} else if (dy == y0 + 3) {
						world.setBlockState(m, dark, 3);
					} else if (dz == 6 && dx == 0 && dy == y0 + 1) {
						// Outer hatch — solid for now (player can break/replace with door later)
						world.setBlockState(m, wall, 3);
					} else if (dz == 6 && dx == 0 && dy == y0 + 2) {
						world.setBlockState(m, wall, 3);
					} else {
						world.setBlockState(m, wall, 3);
					}
				}
			}
		}
		// Closed iron doors between hub and airlock (keeps hub sealed for oxygen)
		BlockState doorLower = door
				.with(DoorBlock.HALF, DoubleBlockHalf.LOWER)
				.with(DoorBlock.FACING, Direction.SOUTH)
				.with(DoorBlock.HINGE, DoorHinge.LEFT)
				.with(DoorBlock.OPEN, false)
				.with(DoorBlock.POWERED, false);
		BlockState doorUpper = door
				.with(DoorBlock.HALF, DoubleBlockHalf.UPPER)
				.with(DoorBlock.FACING, Direction.SOUTH)
				.with(DoorBlock.HINGE, DoorHinge.LEFT)
				.with(DoorBlock.OPEN, false)
				.with(DoorBlock.POWERED, false);
		m.set(ox, y0 + 1, oz + 3);
		world.setBlockState(m, doorLower, 3);
		m.set(ox, y0 + 2, oz + 3);
		world.setBlockState(m, doorUpper, 3);

		// ── North antenna mast ──
		for (int dy = 1; dy <= 7; dy++) {
			m.set(ox, oy + dy, oz - 5);
			world.setBlockState(m, dy == 7 ? accent : dark, 3);
		}
		m.set(ox - 1, oy + 6, oz - 5);
		world.setBlockState(m, wall, 3);
		m.set(ox + 1, oy + 6, oz - 5);
		world.setBlockState(m, wall, 3);
		m.set(ox, oy + 6, oz - 6);
		world.setBlockState(m, glass, 3);

		// ── Solar wings (east / west) on pylons ──
		for (int side : new int[]{-1, 1}) {
			int wx = ox + side * 5;
			// Pylon
			for (int dy = 1; dy <= 2; dy++) {
				m.set(wx, oy + dy, oz);
				world.setBlockState(m, dark, 3);
			}
			// Panel row along Z
			for (int dz = -2; dz <= 2; dz++) {
				m.set(wx, oy + 3, oz + dz);
				world.setBlockState(m, solar, 3);
			}
			// Cable from wing to hub wall
			for (int step = 1; step <= 2; step++) {
				m.set(ox + side * (3 + step), oy + 1, oz);
				world.setBlockState(m, cable, 3);
			}
		}

		// Interior cable trunk (player can extend to the solar wings later)
		m.set(ox - 2, y0 + 1, oz);
		world.setBlockState(m, cable, 3);
		m.set(ox + 2, y0 + 1, oz);
		world.setBlockState(m, cable, 3);

		// ── Life support bay (north-west corner, fully inside the seal) ──
		BlockPos oxyPos = new BlockPos(ox - 2, y0 + 1, oz - 2);
		world.setBlockState(oxyPos, GCBlocks.OXYGEN_DISTRIBUTOR.getDefaultState(), 3);
		primeOxygenDistributor(world, oxyPos);

		// Backup generator keeps GE flowing so oxygen stays online after the buffer drains
		BlockPos genPos = new BlockPos(ox + 2, y0 + 1, oz - 2);
		world.setBlockState(genPos, GCBlocks.COAL_GENERATOR.getDefaultState(), 3);
		primeCoalGenerator(world, genPos);

		// Cable trunk between generator ↔ distributor (continuous run)
		for (int dx = -1; dx <= 1; dx++) {
			m.set(ox + dx, y0 + 1, oz - 2);
			world.setBlockState(m, cable, 3);
		}
	}

	/** Full tank + charged GE so the room pressurizes immediately. */
	private static void primeOxygenDistributor(ServerWorld world, BlockPos pos) {
		BlockEntity be = world.getBlockEntity(pos);
		if (!(be instanceof OxygenDistributorBlockEntity dist)) return;
		ItemStack tank = new ItemStack(GCItems.OXYGEN_TANK);
		OxygenTankItem.setOxygen(tank, OxygenTankItem.getMaxOxygen(tank));
		dist.setStack(OxygenDistributorBlockEntity.SLOT_TANK, tank);
		dist.insertEnergy(OxygenDistributorBlockEntity.CAPACITY);
		dist.markDirty();
	}

	private static void primeCoalGenerator(ServerWorld world, BlockPos pos) {
		BlockEntity be = world.getBlockEntity(pos);
		if (!(be instanceof ru.galacticube.content.energy.CoalGeneratorBlockEntity gen)) return;
		gen.setStack(0, new ItemStack(net.minecraft.item.Items.COAL, 64));
		gen.markDirty();
	}

	/**
	 * Place an extra sealed module adjacent to {@code against} facing {@code facing}.
	 * Used by the station module kit item.
	 */
	public static boolean placeExpansionModule(ServerWorld world, BlockPos against, Direction facing) {
		BlockPos origin = against.offset(facing, 5);
		BlockState floor = GCBlocks.ROCKET_METAL.getDefaultState();
		BlockState wall = GCBlocks.ROCKET_PANEL.getDefaultState();
		BlockState glass = GCBlocks.SPACE_GLASS.getDefaultState();
		BlockState air = Blocks.AIR.getDefaultState();
		BlockPos.Mutable m = new BlockPos.Mutable();

		int baseY = against.getY();
		for (int dy = 0; dy <= 4; dy++) {
			BlockPos deck = against.down(dy);
			if (world.getBlockState(deck).isOf(GCBlocks.ROCKET_METAL)
					|| world.getBlockState(deck).isOf(GCBlocks.STATION_CORE)) {
				baseY = deck.getY();
				break;
			}
		}

		m.set(origin.getX(), baseY + 1, origin.getZ());
		if (!world.getBlockState(m).isAir() && world.getBlockState(m).isSolidBlock(world, m)) {
			return false;
		}

		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				m.set(origin.getX() + dx, baseY, origin.getZ() + dz);
				world.setBlockState(m, floor, 3);
			}
		}
		for (int dy = 1; dy <= 3; dy++) {
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2 || dy == 3;
					m.set(origin.getX() + dx, baseY + dy, origin.getZ() + dz);
					if (!edge) {
						world.setBlockState(m, air, 3);
						continue;
					}
					boolean window = dy == 2 && (Math.abs(dx) == 2 || Math.abs(dz) == 2);
					world.setBlockState(m, window ? glass : wall, 3);
				}
			}
		}
		Direction back = facing.getOpposite();
		for (int dy = 1; dy <= 2; dy++) {
			m.set(origin.getX() + back.getOffsetX() * 2, baseY + dy, origin.getZ() + back.getOffsetZ() * 2);
			world.setBlockState(m, air, 3);
			for (int i = 0; i < 3; i++) {
				BlockPos p = against.offset(facing, i).up(dy);
				if (world.getBlockState(p).isOf(GCBlocks.ROCKET_PANEL) || world.getBlockState(p).isOf(GCBlocks.SPACE_GLASS)) {
					world.setBlockState(p, air, 3);
				}
			}
		}
		return true;
	}
}

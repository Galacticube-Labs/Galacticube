package ru.galacticube.content.energy;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import ru.galacticube.content.GCBlockEntities;
import ru.galacticube.content.GCDimensions;

/**
 * Generates GE from skylight during the day. Output scales with how much sky the panel can
 * see and with the host star's intensity (bright on Mercury, dim on Pluto / exoplanets).
 */
public class SolarPanelBlockEntity extends EnergyMachineBlockEntity implements ExtendedScreenHandlerFactory {
	public static final int CAPACITY = 10000;
	public static final int BASE_OUTPUT = 12;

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

	public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
		super(GCBlockEntities.SOLAR_PANEL, pos, state, CAPACITY);
	}

	@Override
	public boolean canExtract() {
		return true;
	}

	@Override
	public boolean canReceive() {
		return false;
	}

	public static void tick(World world, BlockPos pos, BlockState state, SolarPanelBlockEntity be) {
		if (world.isClient) return;

		BlockPos above = pos.up();
		boolean dayAndClear = world.isDay() && world.isSkyVisible(above);
		if (dayAndClear && be.energy < be.capacity) {
			int sky = world.getLightLevel(LightType.SKY, above); // 0..15
			float factor = sky / 15.0f;
			int output = Math.round(BASE_OUTPUT * starIntensity(world) * factor);
			if (output > 0) {
				be.energy = Math.min(be.capacity, be.energy + output);
				be.markDirty();
			}
		}

		EnergyNet.distribute(world, pos, be);
	}

	/** Relative solar flux at the planet (Sol = 1.0). */
	private static float starIntensity(World world) {
		var key = world.getRegistryKey();
		if (key.equals(GCDimensions.MERCURY_WORLD)) return 2.6f;
		if (key.equals(GCDimensions.MOON_WORLD)) return 1.0f;
		if (key.equals(GCDimensions.EARTH_ORBIT_WORLD)) return 1.15f;
		if (key.equals(GCDimensions.MARS_WORLD)) return 0.43f;
		if (key.equals(GCDimensions.VENUS_WORLD)) return 1.9f;
		if (key.equals(GCDimensions.PLUTO_WORLD)) return 0.06f;
		if (key.equals(GCDimensions.TITAN_WORLD)) return 0.10f;
		return 0.7f; // generic exoplanet / overworld fallback
	}

	@Override
	public Text getDisplayName() {
		return Text.translatable("block.galacticube.solar_panel");
	}

	@Override
	public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
		buf.writeBlockPos(pos);
	}

	@Override
	public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
		return new SolarPanelScreenHandler(syncId, inv, pos, properties);
	}
}

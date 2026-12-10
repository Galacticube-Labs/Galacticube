package ru.galacticube.forge;

import net.minecraft.util.Identifier;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import ru.galacticube.GalacticubeMod;

import java.util.function.Consumer;

/**
 * Forge {@link FluidType} definitions for Galacticube's custom fluids (methane, crude oil),
 * including client tint and still/flowing sprites (replaces Fabric's {@code FluidRenderHandlerRegistry}).
 */
public final class ForgeFluidTypes {
	private ForgeFluidTypes() {}

	public static final FluidType METHANE = new FluidType(FluidType.Properties.create()
			.density(600)
			.viscosity(800)) {
		@Override
		public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
			consumer.accept(new IClientFluidTypeExtensions() {
				private static final Identifier STILL = new Identifier("minecraft", "block/water_still");
				private static final Identifier FLOW = new Identifier("minecraft", "block/water_flow");

				@Override
				public Identifier getStillTexture() {
					return STILL;
				}

				@Override
				public Identifier getFlowingTexture() {
					return FLOW;
				}

				@Override
				public int getTintColor() {
					return 0xFFE6C832;
				}
			});
		}
	};

	public static final FluidType CRUDE_OIL = new FluidType(FluidType.Properties.create()
			.density(1200)
			.viscosity(3500)) {
		@Override
		public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
			consumer.accept(new IClientFluidTypeExtensions() {
				private static final Identifier STILL = GalacticubeMod.id("block/crude_oil_still");
				private static final Identifier FLOW = GalacticubeMod.id("block/crude_oil_flow");

				@Override
				public Identifier getStillTexture() {
					return STILL;
				}

				@Override
				public Identifier getFlowingTexture() {
					return FLOW;
				}

				@Override
				public int getTintColor() {
					return 0xFFFFFFFF;
				}
			});
		}
	};

	public static void register(RegisterEvent event) {
		if (event.getRegistryKey().equals(ForgeRegistries.Keys.FLUID_TYPES)) {
			event.register(ForgeRegistries.Keys.FLUID_TYPES, GalacticubeMod.id("methane"), () -> METHANE);
			event.register(ForgeRegistries.Keys.FLUID_TYPES, GalacticubeMod.id("crude_oil"), () -> CRUDE_OIL);
		}
	}
}

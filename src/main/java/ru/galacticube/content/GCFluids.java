package ru.galacticube.content;

import net.minecraft.fluid.FlowableFluid;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.fluid.CrudeOilFluid;
import ru.galacticube.content.fluid.MethaneFluid;

public final class GCFluids {
	private GCFluids() {}

	public static final FlowableFluid STILL_METHANE = new MethaneFluid.Still();
	public static final FlowableFluid FLOWING_METHANE = new MethaneFluid.Flowing();

	public static final FlowableFluid STILL_CRUDE_OIL = new CrudeOilFluid.Still();
	public static final FlowableFluid FLOWING_CRUDE_OIL = new CrudeOilFluid.Flowing();

	public static void register() {
		Registry.register(Registries.FLUID, GalacticubeMod.id("methane"), STILL_METHANE);
		Registry.register(Registries.FLUID, GalacticubeMod.id("flowing_methane"), FLOWING_METHANE);
		Registry.register(Registries.FLUID, GalacticubeMod.id("crude_oil"), STILL_CRUDE_OIL);
		Registry.register(Registries.FLUID, GalacticubeMod.id("flowing_crude_oil"), FLOWING_CRUDE_OIL);
	}
}

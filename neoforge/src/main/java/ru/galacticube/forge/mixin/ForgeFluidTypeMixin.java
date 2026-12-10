package ru.galacticube.forge.mixin;

import net.minecraft.fluid.Fluid;
import net.minecraftforge.common.extensions.IForgeFluid;
import net.minecraftforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import ru.galacticube.content.fluid.CrudeOilFluid;
import ru.galacticube.content.fluid.MethaneFluid;
import ru.galacticube.forge.ForgeFluidTypes;

@Mixin(value = {MethaneFluid.class, CrudeOilFluid.class}, remap = false)
public abstract class ForgeFluidTypeMixin extends Fluid implements IForgeFluid {
	@Override
	public FluidType getFluidType() {
		Object self = this;
		if (self instanceof MethaneFluid) {
			return ForgeFluidTypes.METHANE;
		}
		if (self instanceof CrudeOilFluid) {
			return ForgeFluidTypes.CRUDE_OIL;
		}
		return super.getFluidType();
	}
}

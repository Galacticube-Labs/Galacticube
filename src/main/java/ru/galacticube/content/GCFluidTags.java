package ru.galacticube.content;

import net.minecraft.fluid.Fluid;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import ru.galacticube.GalacticubeMod;

public final class GCFluidTags {
	public static final TagKey<Fluid> CRUDE_OIL = TagKey.of(RegistryKeys.FLUID, GalacticubeMod.id("crude_oil"));

	private GCFluidTags() {}
}

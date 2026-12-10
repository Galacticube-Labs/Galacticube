package ru.galacticube.content;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;

public final class GCSounds {
	private GCSounds() {}

	public static final SoundEvent ROCKET_IDLE = register("rocket_idle");
	public static final SoundEvent ROCKET_LAUNCH = register("rocket_launch");
	public static final SoundEvent MOON_AMBIENCE = register("moon_ambience");
	public static final SoundEvent RADIO_STATIC = register("radio_static");

	public static final SoundEvent ROVER_ENGINE = register("rover_engine");
	public static final SoundEvent ROVER_PLACE = register("rover_place");
	public static final SoundEvent ROVER_MOUNT = register("rover_mount");
	public static final SoundEvent ROVER_DRIVE = register("rover_drive");

	/** Custom Martian regolith — dry oxidised fines, not sand/gravel clones. */
	public static final SoundEvent MARS_DUST_BREAK = register("block.mars_dust.break");
	public static final SoundEvent MARS_DUST_STEP = register("block.mars_dust.step");
	public static final SoundEvent MARS_DUST_PLACE = register("block.mars_dust.place");
	public static final SoundEvent MARS_DUST_HIT = register("block.mars_dust.hit");
	public static final SoundEvent MARS_DUST_FALL = register("block.mars_dust.fall");

	public static final BlockSoundGroup MARS_DUST = new BlockSoundGroup(
			0.95f,
			1.05f,
			MARS_DUST_BREAK,
			MARS_DUST_STEP,
			MARS_DUST_PLACE,
			MARS_DUST_HIT,
			MARS_DUST_FALL
	);

	private static SoundEvent register(String path) {
		Identifier id = GalacticubeMod.id(path);
		return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
	}

	public static void register() {
		// class load registers events
	}
}

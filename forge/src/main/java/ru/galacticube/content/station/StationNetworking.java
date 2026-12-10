package ru.galacticube.content.station;

import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.forge.ForgeNetwork;

public final class StationNetworking {
	public static final Identifier CREATE_STATION = GalacticubeMod.id("create_orbital_station");

	private StationNetworking() {}

	public static void registerC2S() {
		ForgeNetwork.registerC2S(CREATE_STATION, (player, buf) -> OrbitalStationManager.tryCreateStation(player));
	}
}

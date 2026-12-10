package ru.galacticube.content.station;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;

/** C2S: deploy orbital station from the galactic map card (consumes Station Core). */
public final class StationNetworking {
	public static final Identifier CREATE_STATION = GalacticubeMod.id("create_orbital_station");

	private StationNetworking() {}

	public static void registerC2S() {
		ServerPlayNetworking.registerGlobalReceiver(CREATE_STATION, (server, player, handler, buf, responseSender) -> {
			server.execute(() -> OrbitalStationManager.tryCreateStation(player));
		});
	}
}

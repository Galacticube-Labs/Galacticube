package ru.galacticube.gameplay;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.PersistentStateManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerOxygenEnergy {
	private static final int MAX_OXYGEN = 100;
	private static final int MAX_ENERGY = 100;
	
	private static final int OXYGEN_DEPLETION_RATE = 1; // per second on Moon without spacesuit
	private static final int ENERGY_DEPLETION_RATE = 1; // per second on Moon
	
	private static final Map<UUID, PlayerData> PLAYER_DATA = new HashMap<>();
	
	private static class PlayerData {
		int oxygen = MAX_OXYGEN;
		int energy = MAX_ENERGY;
		
		NbtCompound toNbt() {
			NbtCompound nbt = new NbtCompound();
			nbt.putInt("oxygen", oxygen);
			nbt.putInt("energy", energy);
			return nbt;
		}
		
		void fromNbt(NbtCompound nbt) {
			oxygen = nbt.getInt("oxygen");
			energy = nbt.getInt("energy");
			if (oxygen == 0 && energy == 0) {
				oxygen = MAX_OXYGEN;
				energy = MAX_ENERGY;
			}
		}
	}
	
	public static int getOxygen(PlayerEntity player) {
		PlayerData data = PLAYER_DATA.get(player.getUuid());
		if (data == null) {
			data = new PlayerData();
			PLAYER_DATA.put(player.getUuid(), data);
		}
		return data.oxygen;
	}
	
	public static void setOxygen(PlayerEntity player, int oxygen) {
		PlayerData data = PLAYER_DATA.get(player.getUuid());
		if (data == null) {
			data = new PlayerData();
			PLAYER_DATA.put(player.getUuid(), data);
		}
		data.oxygen = Math.max(0, Math.min(MAX_OXYGEN, oxygen));
	}
	
	public static int getEnergy(PlayerEntity player) {
		PlayerData data = PLAYER_DATA.get(player.getUuid());
		if (data == null) {
			data = new PlayerData();
			PLAYER_DATA.put(player.getUuid(), data);
		}
		return data.energy;
	}
	
	public static void setEnergy(PlayerEntity player, int energy) {
		PlayerData data = PLAYER_DATA.get(player.getUuid());
		if (data == null) {
			data = new PlayerData();
			PLAYER_DATA.put(player.getUuid(), data);
		}
		data.energy = Math.max(0, Math.min(MAX_ENERGY, energy));
	}
	
	public static void initialize(PlayerEntity player) {
		PlayerData data = PLAYER_DATA.get(player.getUuid());
		if (data == null) {
			data = new PlayerData();
			PLAYER_DATA.put(player.getUuid(), data);
		}
	}
	
	public static void depleteOxygen(ServerPlayerEntity player, int amount) {
		int current = getOxygen(player);
		setOxygen(player, current - amount);
	}
	
	public static void depleteEnergy(ServerPlayerEntity player, int amount) {
		int current = getEnergy(player);
		setEnergy(player, current - amount);
	}
	
	public static void restoreOxygen(ServerPlayerEntity player, int amount) {
		int current = getOxygen(player);
		setOxygen(player, current + amount);
	}
	
	public static void restoreEnergy(ServerPlayerEntity player, int amount) {
		int current = getEnergy(player);
		setEnergy(player, current + amount);
	}
	
	public static int getMaxOxygen() {
		return MAX_OXYGEN;
	}
	
	public static int getMaxEnergy() {
		return MAX_ENERGY;
	}
	
	public static int getOxygenDepletionRate() {
		return OXYGEN_DEPLETION_RATE;
	}
	
	public static int getEnergyDepletionRate() {
		return ENERGY_DEPLETION_RATE;
	}
	
	public static void removePlayer(UUID uuid) {
		PLAYER_DATA.remove(uuid);
	}
}


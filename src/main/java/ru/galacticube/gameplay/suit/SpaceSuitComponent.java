package ru.galacticube.gameplay.suit;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import ru.galacticube.content.GCItems;
import ru.galacticube.content.items.BatteryItem;
import ru.galacticube.content.items.OxygenTankItem;

/**
 * Planetary survival: sealed EVA suit (full set) + battery + oxygen tank.
 * Specialized suits are mandatory for heat / acid / extreme cold.
 */
public final class SpaceSuitComponent {
	private SpaceSuitComponent() {}

	public static final int OXYGEN_CONSUME_PER_SEC = 1;
	public static final int ENERGY_CONSUME_PER_SEC = 1;
	public static final int CRYO_HEAT_ENERGY_PER_SEC = 1;
	/** Absolute Zero (Miranda canyon depths) — cryo heater drains twice as fast. */
	public static final int ABSOLUTE_ZERO_CRYO_ENERGY_PER_SEC = 2;
	public static final int FLIGHT_ENERGY_PER_TICK = 1;
	public static final int OXYGEN_RECHARGE_PER_SEC = 2;
	public static final int ENERGY_RECHARGE_PER_SEC = 4;

	public static void tickPlanet(ServerPlayerEntity player, int tickCounter,
	                               boolean hasNightCold, float nightColdDamage) {
		if (!(player.getWorld() instanceof ServerWorld world)) return;
		boolean sheltered = isSheltered(world, player.getBlockPos());
		SuitType suit = SuitType.wornFullSet(player);

		if (!sheltered) {
			if (suit == null || !suit.protectsVacuum()) {
				if (tickCounter % 20 == 0) {
					player.sendMessage(Text.translatable("message.galacticube.suit.need_full_suit"), true);
					player.damage(player.getDamageSources().magic(), 2.0f);
				}
			} else {
				consumeLifeSupportOrSuffocate(player, tickCounter);
				if (suit.protectsExtremeCold() && hasNightCold) {
					// Cryo heater draw
					if (tickCounter % 20 == 0) {
						var battery = findBattery(player);
						if (!battery.isEmpty()) {
							BatteryItem.tryConsumeEnergy(battery, CRYO_HEAT_ENERGY_PER_SEC);
						}
					}
				}
			}
		}

		// Night cold: pressurized room OR a simple roof blocks the chill
		if (hasNightCold && !sheltered && !isRoofed(world, player.getBlockPos()) && nightColdDamage > 0) {
			long dayTime = world.getTimeOfDay() % 24000L;
			boolean isNight = dayTime >= 12000L;
			if (isNight && tickCounter % 40 == 0) {
				if (suit == null || !suit.protectsMildCold()) {
					player.sendMessage(Text.translatable("message.galacticube.suit.cold_no_helmet"), true);
					player.addStatusEffect(new StatusEffectInstance(
							StatusEffects.SLOWNESS, 80, 0, true, false, false));
					player.damage(player.getDamageSources().magic(), nightColdDamage);
				}
			}
		}

	}

	public static void tickPlanet(ServerPlayerEntity player, int tickCounter) {
		tickPlanet(player, tickCounter, false, 0f);
	}

	/** Jetpack — call every server tick for every player (any dimension). */
	public static void tickFlightSuit(ServerPlayerEntity player, int tickCounter) {
		tickFlight(player, tickCounter, SuitType.wornFullSet(player));
	}

	public static void tickMars(ServerPlayerEntity player, int tickCounter) {
		tickPlanet(player, tickCounter, true, 1.0f);
	}

	/** Extreme cold hazard only (call after {@link #tickPlanet}). Requires cryogenic suit. */
	public static void tickExtremeCold(ServerPlayerEntity player, int tickCounter, float damage) {
		if (!(player.getWorld() instanceof ServerWorld world)) return;
		BlockPos pos = player.getBlockPos();
		if (isSheltered(world, pos) || isRoofed(world, pos)) return;
		if (tickCounter % 40 != 0) return;
		SuitType suit = SuitType.wornFullSet(player);
		if (suit == null || !suit.protectsExtremeCold()) {
			player.sendMessage(Text.translatable("message.galacticube.suit.need_cryo"), true);
			player.addStatusEffect(new StatusEffectInstance(
					StatusEffects.SLOWNESS, 80, 1, true, false, false));
			player.damage(player.getDamageSources().magic(), damage);
		}
	}

	/**
	 * Miranda canyon Absolute Zero: cryo suit required; battery heater drains 2×.
	 * Ignores roof shelter — canyon shade itself is the hazard.
	 */
	public static void tickAbsoluteZero(ServerPlayerEntity player, int tickCounter, float damage) {
		if (!(player.getWorld() instanceof ServerWorld)) return;
		SuitType suit = SuitType.wornFullSet(player);
		if (tickCounter % 20 == 0) {
			if (suit != null && suit.protectsExtremeCold()) {
				var battery = findBattery(player);
				if (!battery.isEmpty()) {
					BatteryItem.tryConsumeEnergy(battery, ABSOLUTE_ZERO_CRYO_ENERGY_PER_SEC);
					if (BatteryItem.getEnergy(battery) <= 0 && tickCounter % 40 == 0) {
						player.sendMessage(Text.translatable("message.galacticube.suit.absolute_zero_battery"), true);
					}
				}
			}
		}
		if (tickCounter % 40 != 0) return;
		if (suit == null || !suit.protectsExtremeCold()) {
			player.sendMessage(Text.translatable("message.galacticube.suit.absolute_zero"), true);
			player.addStatusEffect(new StatusEffectInstance(
					StatusEffects.SLOWNESS, 100, 2, true, false, false));
			player.damage(player.getDamageSources().magic(), damage);
		}
	}

	/** Hot body (Mercury day): requires thermal suit. */
	public static void tickExtremeHeat(ServerPlayerEntity player, int tickCounter, float damage) {
		if (!(player.getWorld() instanceof ServerWorld world)) return;
		BlockPos pos = player.getBlockPos();
		if (isSheltered(world, pos) || isRoofed(world, pos)) return;
		if (tickCounter % 40 != 0) return;
		SuitType suit = SuitType.wornFullSet(player);
		if (suit == null || !suit.protectsHeat()) {
			player.sendMessage(Text.translatable("message.galacticube.suit.need_thermal"), true);
			player.damage(player.getDamageSources().onFire(), damage);
		}
	}

	/** Acid environment (Venus rain): requires acid suit. */
	public static void tickAcidExposure(ServerPlayerEntity player, int tickCounter, float damage) {
		if (!(player.getWorld() instanceof ServerWorld world)) return;
		BlockPos pos = player.getBlockPos();
		if (isSheltered(world, pos) || isRoofed(world, pos)) return;
		if (tickCounter % 40 != 0) return;
		SuitType suit = SuitType.wornFullSet(player);
		if (suit == null || !suit.protectsAcid()) {
			player.sendMessage(Text.translatable("message.galacticube.suit.need_acid"), true);
			player.damage(player.getDamageSources().magic(), damage);
		}
	}

	public static void tickOverworldRecharge(ServerPlayerEntity player, int tickCounter) {
		if (tickCounter % 20 != 0) return;
		var inv = player.getInventory();
		var battery = findBattery(player);
		if (!battery.isEmpty()) {
			BatteryItem.setEnergy(battery, BatteryItem.getEnergy(battery) + ENERGY_RECHARGE_PER_SEC);
		}
		var tank = findFirst(inv, GCItems.OXYGEN_TANK);
		if (!tank.isEmpty()) {
			OxygenTankItem.setOxygen(tank, OxygenTankItem.getOxygen(tank) + OXYGEN_RECHARGE_PER_SEC);
		}
	}

	/**
	 * Flight suit jetpack: sneak or look up (pitch &lt; −15°) to thrust.
	 * Works on the ground (takeoff) and in any dimension. Must set
	 * {@code velocityModified} or the client movement packet cancels thrust.
	 */
	private static void tickFlight(ServerPlayerEntity player, int tickCounter, SuitType suit) {
		if (suit == null || !suit.canFly()) return;
		if (player.getAbilities().flying || player.hasVehicle()) return;
		if (player.isTouchingWater() || player.isClimbing() || player.isFallFlying()) return;
		// Never jetpack while piloting a pad rocket — otherwise you can drift off the seat,
		// stay marked as launchingPlayer, then get yanked into ascent and "become" the rocket.
		if (ru.galacticube.content.rocket.RocketSeatTracker.isSeated(player.getUuid())) return;

		boolean lookUp = player.getPitch() < -15.0f;
		boolean sneakThrust = player.isSneaking();
		if (!lookUp && !sneakThrust) return;

		boolean creative = player.isCreative() || player.isSpectator();
		if (!creative) {
			var battery = findBattery(player);
			if (battery.isEmpty() || BatteryItem.getEnergy(battery) <= 0) {
				if (tickCounter % 40 == 0) {
					player.sendMessage(Text.translatable("message.galacticube.suit.flight_no_power"), true);
				}
				return;
			}
			if (!BatteryItem.tryConsumeEnergy(battery, FLIGHT_ENERGY_PER_TICK)) return;
		}

		Vec3d look = player.getRotationVector();
		Vec3d v = player.getVelocity();
		// Stronger takeoff impulse from the ground; sustain hover / climb in air.
		double up = player.isOnGround() ? 0.42 : (sneakThrust && !lookUp ? 0.09 : 0.12);
		double forward = player.isOnGround() ? 0.02 : 0.055;
		double newY = player.isOnGround() ? Math.max(v.y, up) : Math.min(0.72, v.y * 0.88 + up);
		player.setVelocity(
				v.x * 0.96 + look.x * forward,
				newY,
				v.z * 0.96 + look.z * forward);
		player.velocityModified = true;
		player.velocityDirty = true;
		player.fallDistance = 0;
	}

	private static void consumeLifeSupportOrSuffocate(ServerPlayerEntity player, int tickCounter) {
		if (tickCounter % 20 != 0) return;
		// Creative / spectator: no drain, no spam, no damage (client HUD also hides).
		if (player.isCreative() || player.isSpectator()) return;

		var inv = player.getInventory();
		var battery = findBattery(player);
		var tank = findFirst(inv, GCItems.OXYGEN_TANK);

		boolean hasBattery = !battery.isEmpty();
		boolean hasTank = !tank.isEmpty();
		boolean ok = hasBattery && hasTank
				&& BatteryItem.getEnergy(battery) > 0
				&& OxygenTankItem.getOxygen(tank) > 0;

		if (!ok) {
			if (tickCounter % 40 == 0) {
				// Action-bar spam removed — OxygenEnergyHud draws the critical banner client-side.
				player.damage(player.getDamageSources().magic(), 2.0f);
			}
			return;
		}

		if (!BatteryItem.tryConsumeEnergy(battery, ENERGY_CONSUME_PER_SEC)) {
			if (tickCounter % 40 == 0) {
				player.damage(player.getDamageSources().magic(), 2.0f);
			}
			return;
		}
		OxygenTankItem.tryConsumeOxygen(tank, OXYGEN_CONSUME_PER_SEC);

		if (BatteryItem.getEnergy(battery) <= 0) {
			player.addStatusEffect(new StatusEffectInstance(
					StatusEffects.MINING_FATIGUE, 40, 1, true, false, false));
		}
	}

	public static net.minecraft.item.ItemStack findBattery(ServerPlayerEntity player) {
		return BatteryItem.findBest(player.getInventory());
	}

	/** Client / shared inventory lookup (battery + battery pack). */
	public static net.minecraft.item.ItemStack findBattery(net.minecraft.entity.player.PlayerEntity player) {
		return BatteryItem.findBest(player.getInventory());
	}

	private static net.minecraft.item.ItemStack findFirst(
			net.minecraft.entity.player.PlayerInventory inv, net.minecraft.item.Item item) {
		for (int i = 0; i < inv.size(); i++) {
			var st = inv.getStack(i);
			if (!st.isEmpty() && st.isOf(item)) return st;
		}
		return net.minecraft.item.ItemStack.EMPTY;
	}

	/**
	 * Vacuum shelter = pressurized sealed room from an {@code OxygenDistributor}.
	 * A roof alone no longer counts — build walls + a distributor with tank + power.
	 * Heat / cold / acid still treat a roof as partial cover (see {@link #isRoofed}).
	 */
	private static boolean isSheltered(ServerWorld world, BlockPos pos) {
		return ru.galacticube.content.oxygen.OxygenAtmosphere.isOxygenated(world, pos);
	}

	/** Roof / cave shade (no sky). Used for heat / acid / mild cold when not pressurized. */
	private static boolean isRoofed(ServerWorld world, BlockPos pos) {
		return !world.isSkyVisible(pos);
	}
}

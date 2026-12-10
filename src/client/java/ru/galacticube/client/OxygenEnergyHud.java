package ru.galacticube.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCItems;
import ru.galacticube.content.items.BatteryItem;
import ru.galacticube.content.items.OxygenTankItem;

/**
 * Suit resource HUD — Ad Astra style gauges + Galacticube critical banner
 * (replaces the old plain action-bar "OXYGEN EMPTY" spam).
 */
public class OxygenEnergyHud {
	private static final Identifier OXYGEN_EMPTY = GalacticubeMod.id("textures/gui/hud/oxygen_tank_empty.png");
	private static final Identifier OXYGEN_FULL = GalacticubeMod.id("textures/gui/hud/oxygen_tank.png");
	private static final Identifier BATTERY_EMPTY = GalacticubeMod.id("textures/gui/hud/battery_empty.png");
	private static final Identifier BATTERY_FULL = GalacticubeMod.id("textures/gui/hud/battery.png");

	private static final int OXYGEN_W = 62;
	private static final int OXYGEN_H = 52;
	private static final int BATTERY_W = 49;
	private static final int BATTERY_H = 27;

	private static final int OXYGEN_X = 6;
	private static final int OXYGEN_Y = 24;
	private static final int BATTERY_X = 12;
	private static final int BATTERY_Y = 96;

	public static void render(DrawContext context, float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) return;
		if (client.player.isCreative() || client.player.isSpectator()) return;
		if (client.options.hudHidden) return;
		if (!"galacticube".equals(client.world.getRegistryKey().getValue().getNamespace())
				&& !"galacticube_galacticson".equals(client.world.getRegistryKey().getValue().getNamespace())
				&& !"galacticube_valpha".equals(client.world.getRegistryKey().getValue().getNamespace())) {
			return;
		}

		var inv = client.player.getInventory();
		ItemStack tank = findFirst(inv, GCItems.OXYGEN_TANK);
		ItemStack battery = BatteryItem.findBest(inv);

		int oxygen = tank.isEmpty() ? 0 : OxygenTankItem.getOxygen(tank);
		int maxOxygen = tank.isEmpty() ? OxygenTankItem.DEFAULT_MAX_OXYGEN_SECONDS : OxygenTankItem.getMaxOxygen(tank);
		int energy = battery.isEmpty() ? 0 : BatteryItem.getEnergy(battery);
		int maxEnergy = battery.isEmpty() ? BatteryItem.DEFAULT_MAX_ENERGY : BatteryItem.getMaxEnergy(battery);

		double oRatio = maxOxygen <= 0 ? 0 : MathHelper.clamp((double) oxygen / (double) maxOxygen, 0, 1);
		double eRatio = maxEnergy <= 0 ? 0 : MathHelper.clamp((double) energy / (double) maxEnergy, 0, 1);

		renderOxygenTank(context, client, OXYGEN_X, OXYGEN_Y, oRatio);
		renderBattery(context, client, BATTERY_X, BATTERY_Y, eRatio);

		var font = client.textRenderer;
		int warnY = BATTERY_Y + BATTERY_H + 16;
		long t = client.world.getTime();
		boolean blink = (t / 10) % 2 == 0;

		if (!tank.isEmpty() && oRatio > 0 && oRatio <= 0.2 && blink) {
			context.drawTextWithShadow(font, Text.translatable("hud.galacticube.low_oxygen"), OXYGEN_X, warnY, 0x55FFFF);
			warnY += 10;
		}
		if (!battery.isEmpty() && eRatio > 0 && eRatio <= 0.1 && blink) {
			context.drawTextWithShadow(font, Text.translatable("hud.galacticube.power_critical"), OXYGEN_X, warnY, 0xFF5555);
		}

		renderCriticalBanner(context, client, tank, battery, oRatio, eRatio, t + tickDelta);
	}

	private static void renderCriticalBanner(DrawContext context, MinecraftClient client,
											 ItemStack tank, ItemStack battery,
											 double oRatio, double eRatio, float time) {
		Text title;
		Text subtitle;
		int accent;
		int glow;

		boolean noBattery = battery.isEmpty();
		boolean batteryDead = !noBattery && eRatio <= 0;
		boolean noTank = tank.isEmpty();
		boolean oxygenDead = !noTank && oRatio <= 0;

		if (noBattery) {
			title = Text.translatable("hud.galacticube.alert.no_battery.title");
			subtitle = Text.translatable("hud.galacticube.alert.no_battery.sub");
			accent = 0xFFB84A;
			glow = 0x66FF8A20;
		} else if (batteryDead) {
			title = Text.translatable("hud.galacticube.alert.battery_empty.title");
			subtitle = Text.translatable("hud.galacticube.alert.battery_empty.sub");
			accent = 0xFF6B5A;
			glow = 0x66FF3A3A;
		} else if (noTank) {
			title = Text.translatable("hud.galacticube.alert.no_oxygen_tank.title");
			subtitle = Text.translatable("hud.galacticube.alert.no_oxygen_tank.sub");
			accent = 0x5AD4FF;
			glow = 0x6620A8FF;
		} else if (oxygenDead) {
			title = Text.translatable("hud.galacticube.alert.oxygen_empty.title");
			subtitle = Text.translatable("hud.galacticube.alert.oxygen_empty.sub");
			accent = 0x5AD4FF;
			glow = 0x6620A8FF;
		} else {
			return;
		}

		var font = client.textRenderer;
		// Compact toast under the left gauges — never covers hearts / hotbar.
		int titleW = font.getWidth(title);
		int panelW = MathHelper.clamp(titleW + 18, 96, 160);
		int panelH = 16;
		int x = OXYGEN_X;
		int y = BATTERY_Y + BATTERY_H + 28;

		float pulse = 0.65f + 0.35f * MathHelper.sin(time * 0.22f);
		int aBody = 0xB00A1018;
		int aEdge = 0xFF000000 | (accent & 0x00FFFFFF);
		int aPulse = ((int) (0x40 + 0x50 * pulse) << 24) | (accent & 0x00FFFFFF);

		context.fill(x, y, x + panelW, y + panelH, aBody);
		context.fill(x, y, x + panelW, y + 1, aEdge);
		context.fill(x, y, x + 2, y + panelH, aPulse);
		context.drawTextWithShadow(font, title, x + 8, y + 4, 0xFFF4F7FA);
		// Subtitle only as small tip under the chip (no giant banner).
		context.drawTextWithShadow(font, subtitle, x, y + panelH + 3, 0xFF8A96A6);
	}

	private static void renderOxygenTank(DrawContext context, MinecraftClient client, int x, int y, double ratio) {
		context.drawTexture(OXYGEN_EMPTY, x, y, 0, 0, OXYGEN_W, OXYGEN_H, OXYGEN_W, OXYGEN_H);
		int barHeight = (int) Math.round(ratio * OXYGEN_H);
		if (barHeight > 0) {
			int v = OXYGEN_H - barHeight;
			context.drawTexture(OXYGEN_FULL, x, y + v, 0, v, OXYGEN_W, barHeight, OXYGEN_W, OXYGEN_H);
		}

		String text = String.format("%.1f%%", ratio * 100.0);
		int color = ratio <= 0 ? 0xDC143C : (ratio <= 0.2 ? 0xFFAA00 : 0xFFFFFF);
		int tw = client.textRenderer.getWidth(text);
		context.drawTextWithShadow(client.textRenderer, text, x + (OXYGEN_W - tw) / 2, y + OXYGEN_H + 3, color);
	}

	private static void renderBattery(DrawContext context, MinecraftClient client, int x, int y, double ratio) {
		context.drawTexture(BATTERY_EMPTY, x, y, 0, 0, BATTERY_W, BATTERY_H, BATTERY_W, BATTERY_H);
		int barWidth = (int) Math.round(ratio * BATTERY_W);
		if (barWidth > 0) {
			context.drawTexture(BATTERY_FULL, x, y, 0, 0, barWidth, BATTERY_H, BATTERY_W, BATTERY_H);
		}

		String text = String.format("%.1f%%", ratio * 100.0);
		int color = ratio <= 0 ? 0xDC143C : (ratio <= 0.1 ? 0xFF5555 : 0x55FFFF);
		int tw = client.textRenderer.getWidth(text);
		context.drawTextWithShadow(client.textRenderer, text, x + (BATTERY_W - tw) / 2, y + BATTERY_H + 3, color);
	}

	private static ItemStack findFirst(net.minecraft.entity.player.PlayerInventory inv, net.minecraft.item.Item item) {
		for (int i = 0; i < inv.size(); i++) {
			ItemStack st = inv.getStack(i);
			if (!st.isEmpty() && st.isOf(item)) return st;
		}
		return ItemStack.EMPTY;
	}
}

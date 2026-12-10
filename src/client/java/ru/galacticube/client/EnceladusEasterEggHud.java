package ru.galacticube.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import ru.galacticube.content.GCDimensions;

/**
 * HUD пасхалка для Энцелада: показывает надпись о температуре после длительного пребывания
 */
public class EnceladusEasterEggHud {
	// Время в тиках, после которого показывать пасхалку (5 минут = 6000 тиков)
	private static final int TRIGGER_TIME_TICKS = 6000; // 5 минут
	// Таймер пребывания на Энцеладе
	private static int timeOnEnceladus = 0;
	// Текущий цвет фона (для мигания)
	private static int currentColorIndex = 0;

	/**
	 * Обновляет таймер пребывания на Энцеладе (вызывается каждый тик)
	 */
	public static void tick() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) {
			timeOnEnceladus = 0;
			return;
		}

		// Проверяем, находится ли игрок на Энцеладе
		if (client.world.getRegistryKey().equals(GCDimensions.ENCELADUS_WORLD)) {
			timeOnEnceladus++;
			// Обновляем индекс цвета для мигания каждые 10 тиков (0.5 секунды) для более заметного эффекта
			if (timeOnEnceladus % 10 == 0) {
				currentColorIndex = (currentColorIndex + 1) % 3; // 0=красный, 1=синий, 2=зелёный
			}
		} else {
			// Игрок не на Энцеладе - сбрасываем таймер
			timeOnEnceladus = 0;
			currentColorIndex = 0;
		}
	}

	/**
	 * Рендерит пасхалку внизу экрана (если игрок долго на Энцеладе)
	 */
	public static void render(DrawContext context, float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) {
			return;
		}

		// Проверяем, находится ли игрок на Энцеладе
		if (!client.world.getRegistryKey().equals(GCDimensions.ENCELADUS_WORLD)) {
			return;
		}

		// Показываем только если прошло достаточно времени
		if (timeOnEnceladus < TRIGGER_TIME_TICKS) {
			return;
		}

		// Получаем размеры экрана
		int screenWidth = context.getScaledWindowWidth();
		int screenHeight = context.getScaledWindowHeight();

		// Получаем текст надписи
		Text messageText = Text.translatable("hud.galacticube.enceladus_easter_egg");

		// Получаем ширину текста
		int textWidth = client.textRenderer.getWidth(messageText);
		int textHeight = client.textRenderer.fontHeight;

		// Позиция: внизу экрана, по центру, над инвентарем
		int padding = 8; // Отступ от краев
		int hotbarHeight = 22; // Высота горячей панели
		int spacing = 10; // Отступ от горячей панели
		int y = screenHeight - hotbarHeight - spacing - textHeight - padding * 2;
		int x = (screenWidth - textWidth) / 2 - padding;

		// Определяем цвет фона для мигания (красный, синий, зелёный)
		int backgroundColor;
		switch (currentColorIndex) {
			case 0: // Красный
				backgroundColor = 0xAAFF0000; // Красный с прозрачностью
				break;
			case 1: // Синий
				backgroundColor = 0xAA0000FF; // Синий с прозрачностью
				break;
			case 2: // Зелёный
				backgroundColor = 0xAA00FF00; // Зелёный с прозрачностью
				break;
			default:
				backgroundColor = 0xAAFF0000;
		}

		// Рисуем фон под надписью (мигающий)
		context.fill(x, y, x + textWidth + padding * 2, y + textHeight + padding * 2, backgroundColor);

		// Рисуем рамку для лучшей видимости (черная рамка)
		int borderWidth = 2;
		int boxWidth = textWidth + padding * 2;
		int boxHeight = textHeight + padding * 2;
		// Верх и низ
		context.fill(x, y, x + boxWidth, y + borderWidth, 0xFF000000);
		context.fill(x, y + boxHeight - borderWidth, x + boxWidth, y + boxHeight, 0xFF000000);
		// Лево и право
		context.fill(x, y, x + borderWidth, y + boxHeight, 0xFF000000);
		context.fill(x + boxWidth - borderWidth, y, x + boxWidth, y + boxHeight, 0xFF000000);

		// Рисуем текст над фоном (белый для контраста) - после рамки, чтобы текст был поверх
		context.drawText(client.textRenderer, messageText, x + padding, y + padding, 0xFFFFFF, true);
	}
}

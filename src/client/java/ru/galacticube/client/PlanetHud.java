package ru.galacticube.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.util.Identifier;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.rocket.client.FlyingRocketRenderer;

/**
 * HUD для отображения планеты внизу экрана во время полета ракеты
 */
public class PlanetHud {
	
	/**
	 * Определяет планету по оригинальной позиции ракеты (откуда стартовали)
	 */
	private static String getCurrentPlanet() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null) {
			return null;
		}
		
		// Получаем оригинальную позицию ракеты
		net.minecraft.util.math.BlockPos originalPos = FlyingRocketRenderer.getOriginalPos();
		if (originalPos == null) {
			return null;
		}
		
		// Определяем планету по миру, где находится оригинальная позиция ракеты
		// Во время полета игрок может быть в другом мире, поэтому используем мир клиента
		// который был во время старта (сохраняется в originalPos)
		// Но на самом деле мы можем использовать текущий мир, так как ракета запускается из того же мира
		// Попробуем найти мир по оригинальной позиции через доступные миры клиента
		
		// Используем текущий мир клиента, так как оригинальная позиция в том же мире
		var worldKey = client.world.getRegistryKey();
		if (worldKey.equals(GCDimensions.MOON_WORLD)) {
			return "moon";
		} else if (worldKey.equals(GCDimensions.MARS_WORLD)) {
			return "mars";
		} else if (worldKey.equals(GCDimensions.VENUS_WORLD)) {
			return "venus";
		} else if (worldKey.equals(GCDimensions.MERCURY_WORLD)) {
			return "mercury";
		} else if (worldKey.equals(GCDimensions.IO_WORLD)) {
			return "io";
		} else if (worldKey.equals(GCDimensions.EUROPA_WORLD)) {
			return "europa";
		} else if (worldKey.equals(GCDimensions.TITAN_WORLD)) {
			return "titan";
		} else if (worldKey.equals(GCDimensions.ENCELADUS_WORLD)) {
			return "enceladus";
		} else if (worldKey.equals(GCDimensions.MIRANDA_WORLD)) {
			return "miranda";
		} else if (worldKey.equals(GCDimensions.ARIEL_WORLD)) {
			return "ariel";
		} else if (worldKey.equals(GCDimensions.TRITON_WORLD)) {
			return "triton";
		} else if (worldKey.equals(GCDimensions.NEREID_WORLD)) {
			return "nereid";
		} else {
			// Overworld или любой другой мир - считаем Землей
			return "earth";
		}
	}
	
	/**
	 * Рендерит планету внизу экрана, когда ракета в полете и карта не видна
	 */
	public static void render(DrawContext context, float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) {
			return;
		}
		
		// Показывать только если ракета в полете (в космосе)
		if (!FlyingRocketRenderer.isFlying()) {
			return;
		}
		
		// Проверяем, что игрок достаточно высоко (карта не видна)
		Camera camera = client.gameRenderer.getCamera();
		double playerY = camera.getPos().y;
		
		// Если игрок выше 200 блоков, показываем планету
		if (playerY < 200) {
			return;
		}
		
		// Определяем планету
		String planet = getCurrentPlanet();
		if (planet == null) {
			return;
		}
		
		// Получаем размеры экрана
		int screenWidth = client.getWindow().getScaledWidth();
		int screenHeight = client.getWindow().getScaledHeight();
		
		// Позиция строго внизу экрана (по центру, под инвентарем)
		// Горячая панель инвентаря занимает примерно 22 пикселя внизу
		// Размещаем планету прямо внизу, чуть выше горячей панели
		int iconSize = 80; // Увеличиваем размер для лучшей видимости
		int hotbarHeight = 22; // Высота горячей панели
		int spacing = 10; // Отступ от горячей панели
		int x = (screenWidth - iconSize) / 2; // По центру
		int y = screenHeight - iconSize - hotbarHeight - spacing; // Строго внизу, над горячей панелью
		
		// Пытаемся загрузить текстуру планеты
		Identifier planetTexture = GalacticubeMod.id("textures/gui/planet_" + planet + ".png");
		
		try {
			// Рисуем текстуру планеты
			int dim = planetTexture.getPath().endsWith("planet_mars.png") ? 32 : 16;
			context.drawTexture(planetTexture, x, y, iconSize, iconSize, 0f, 0f, dim, dim, dim, dim);
		} catch (Exception e) {
			// Если текстура не найдена, рисуем программную иконку
			drawProgrammaticPlanet(context, planet, x, y, iconSize);
		}
	}
	
	/**
	 * Рисует программную иконку планеты (если текстура не найдена)
	 */
	private static void drawProgrammaticPlanet(DrawContext context, String planet, int x, int y, int size) {
		int halfSize = size / 2;
		int centerX = x + halfSize;
		int centerY = y + halfSize;
		
		switch (planet) {
			case "earth":
				// Земля - синий и зеленый
				for (int dy = -halfSize; dy < halfSize; dy++) {
					for (int dx = -halfSize; dx < halfSize; dx++) {
						int color = 0xFF4A90E2; // Blue ocean
						if ((dx + dy) % 4 == 0 || (dx - dy) % 5 == 0) {
							color = 0xFF5B9E5B; // Green land
						}
						context.fill(centerX + dx, centerY + dy, centerX + dx + 1, centerY + dy + 1, color);
					}
				}
				break;
			case "moon":
				// Луна - серый
				for (int dy = -halfSize; dy < halfSize; dy++) {
					for (int dx = -halfSize; dx < halfSize; dx++) {
						int color = 0xFFC0C0C0; // Светло-серый
						if ((dx * dx + dy * dy) % 8 < 2) {
							color = 0xFF808080; // Темно-серый (кратеры)
						}
						context.fill(centerX + dx, centerY + dy, centerX + dx + 1, centerY + dy + 1, color);
					}
				}
				break;
			case "mars":
				// Марс - красный
				for (int dy = -halfSize; dy < halfSize; dy++) {
					for (int dx = -halfSize; dx < halfSize; dx++) {
						int color = 0xFFCD5C5C; // Красный Марс
						if ((dx + dy) % 3 == 0 || (dx - dy) % 4 == 0) {
							color = 0xFF8B4513; // Коричневые области
						}
						context.fill(centerX + dx, centerY + dy, centerX + dx + 1, centerY + dy + 1, color);
					}
				}
				break;
			case "venus":
				// Венера - оранжевый
				for (int dy = -halfSize; dy < halfSize; dy++) {
					for (int dx = -halfSize; dx < halfSize; dx++) {
						int color = 0xFFFFA500; // Оранжевый Венера
						if ((dx + dy) % 3 == 0 || (dx - dy) % 4 == 0) {
							color = 0xFFFFD700; // Золотистые области
						}
						context.fill(centerX + dx, centerY + dy, centerX + dx + 1, centerY + dy + 1, color);
					}
				}
				break;
		}
		
		// Рамка
		context.drawBorder(x, y, size, size, 0xFF000000);
	}
}


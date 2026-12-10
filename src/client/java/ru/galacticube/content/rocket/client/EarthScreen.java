package ru.galacticube.content.rocket.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.content.rocket.LunarRocketLaunchNetworking;

import java.util.ArrayList;
import java.util.List;

/**
 * Экран для отображения Земли и её спутника (Луны)
 */
public class EarthScreen extends Screen {
	private final List<MoonInfo> moons;
	private float rotationAngle = 0.0f;
	private final Screen parent;
	private final BlockPos rocketPos;
	
	// Информация о спутниках
	private static class MoonInfo {
		final String id;
		final String translationKey;
		final Identifier iconTexture;
		final float orbitRadius; // Радиус орбиты в пикселях
		final float orbitSpeed; // Скорость вращения (радианы в секунду)
		float currentAngle; // Текущий угол на орбите
		
		MoonInfo(String id, String translationKey, String iconPath, float orbitRadius, float orbitSpeed) {
			this.id = id;
			this.translationKey = translationKey;
			this.iconTexture = iconPath != null ? GalacticubeMod.id(iconPath) : null;
			this.orbitRadius = orbitRadius;
			this.orbitSpeed = orbitSpeed;
			this.currentAngle = 0.0f;
		}
	}
	
	public EarthScreen(Screen parent, BlockPos rocketPos) {
		super(Text.translatable("gui.galacticube.destination.earth"));
		this.parent = parent;
		this.rocketPos = rocketPos;
		this.moons = new ArrayList<>();
		// Добавляем Луну
		moons.add(new MoonInfo("moon", "gui.galacticube.destination.moon", "textures/gui/planet_moon.png", 100.0f, 0.02f));
	}
	
	@Override
	protected void init() {
		super.init();
		
		// Кнопка "Назад"
		int screenWidth = this.client.getWindow().getScaledWidth();
		int screenHeight = this.client.getWindow().getScaledHeight();
		this.addDrawableChild(ButtonWidget.builder(
			Text.translatable("gui.galacticube.back"),
			button -> this.client.setScreen(this.parent)
		).dimensions(screenWidth / 2 - 100, screenHeight - 40, 200, 20).build());
	}
	
	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		// Обновляем углы спутников
		rotationAngle += delta * 0.01f; // Общее вращение
		for (MoonInfo moon : moons) {
			moon.currentAngle += moon.orbitSpeed * delta;
			if (moon.currentAngle > 2.0f * (float) Math.PI) {
				moon.currentAngle -= 2.0f * (float) Math.PI;
			}
		}
		
		// Рисуем фон (космос)
		this.renderBackground(context);
		
		int screenWidth = this.client.getWindow().getScaledWidth();
		int screenHeight = this.client.getWindow().getScaledHeight();
		int centerX = screenWidth / 2;
		int centerY = screenHeight / 2;
		
		// Рисуем Землю в центре
		int earthSize = 120;
		drawEarth(context, centerX, centerY, earthSize);
		
		// Рисуем орбиту Луны (полупрозрачный круг)
		for (MoonInfo moon : moons) {
			int orbitRadius = (int) moon.orbitRadius;
			drawOrbit(context, centerX, centerY, orbitRadius);
		}
		
		// Рисуем Луну на орбите
		for (MoonInfo moon : moons) {
			float angle = moon.currentAngle;
			int moonX = centerX + (int) (Math.cos(angle) * moon.orbitRadius);
			int moonY = centerY + (int) (Math.sin(angle) * moon.orbitRadius);
			int moonSize = 32;
			
			drawMoon(context, moonX, moonY, moonSize, moon);
			
			// Проверяем, наведена ли мышь на спутник
			if (mouseX >= moonX - moonSize / 2 && mouseX <= moonX + moonSize / 2 &&
			    mouseY >= moonY - moonSize / 2 && mouseY <= moonY + moonSize / 2) {
				// Показываем подсказку
				context.drawTooltip(this.textRenderer,
					java.util.List.of(Text.translatable(moon.translationKey)),
					mouseX, mouseY);
			}
		}
		
		// Рисуем название планеты
		Text title = Text.translatable("gui.galacticube.destination.earth");
		int titleWidth = this.textRenderer.getWidth(title);
		context.drawText(this.textRenderer, title, centerX - titleWidth / 2, 40, 0xFFFFFF, false);
		
		// Рисуем подсказку
		Text hint = Text.translatable("gui.galacticube.earth.hint");
		int hintWidth = this.textRenderer.getWidth(hint);
		context.drawText(this.textRenderer, hint, centerX - hintWidth / 2, screenHeight - 60, 0xAAAAAA, false);
		
		// Проверяем, наведена ли мышь на Землю (клик по центру = полет на Землю)
		int earthHalfSize = earthSize / 2;
		if (mouseX >= centerX - earthHalfSize && mouseX <= centerX + earthHalfSize &&
		    mouseY >= centerY - earthHalfSize && mouseY <= centerY + earthHalfSize) {
			// Показываем подсказку для Земли
			context.drawTooltip(this.textRenderer,
				java.util.List.of(Text.translatable("gui.galacticube.destination.earth")),
				mouseX, mouseY);
		}
		
		super.render(context, mouseX, mouseY, delta);
	}
	
	private void drawEarth(DrawContext context, int centerX, int centerY, int size) {
		int halfSize = size / 2;
		
		// Пытаемся загрузить текстуру Земли
		Identifier earthTexture = GalacticubeMod.id("textures/gui/planet_earth.png");
		try {
			context.drawTexture(earthTexture, centerX - halfSize, centerY - halfSize, size, size, 0f, 0f, 16, 16, 16, 16);
		} catch (Exception e) {
			// Текстура не найдена, используем программную
			// Земля - синий с зелеными континентами
			for (int y = -halfSize; y < halfSize; y++) {
				for (int x = -halfSize; x < halfSize; x++) {
					if (x * x + y * y <= halfSize * halfSize) {
						int color = 0xFF4A90E2; // Синий океан
						// Добавляем зеленые области (континенты)
						if ((x + y) % 4 == 0 || (x - y) % 5 == 0) {
							color = 0xFF5B9E5B; // Зеленая земля
						}
						context.fill(centerX + x, centerY + y, centerX + x + 1, centerY + y + 1, color);
					}
				}
			}
		}
	}
	
	private void drawOrbit(DrawContext context, int centerX, int centerY, int radius) {
		// Рисуем полупрозрачную орбиту
		for (int angle = 0; angle < 360; angle += 2) {
			double rad = Math.toRadians(angle);
			int x = centerX + (int) (Math.cos(rad) * radius);
			int y = centerY + (int) (Math.sin(rad) * radius);
			context.fill(x, y, x + 1, y + 1, 0x40FFFFFF); // Полупрозрачный белый
		}
	}
	
	private void drawMoon(DrawContext context, int centerX, int centerY, int size, MoonInfo moon) {
		int halfSize = size / 2;
		
		// Пытаемся загрузить текстуру спутника
		boolean textureDrawn = false;
		if (moon.iconTexture != null) {
			try {
				context.drawTexture(moon.iconTexture, centerX - halfSize, centerY - halfSize, size, size, 0f, 0f, 16, 16, 16, 16);
				textureDrawn = true;
			} catch (Exception e) {
				// Текстура не найдена, используем программную
			}
		}
		
		if (!textureDrawn) {
			// Программная иконка Луны
			for (int y = -halfSize; y < halfSize; y++) {
				for (int x = -halfSize; x < halfSize; x++) {
					if (x * x + y * y <= halfSize * halfSize) {
						int color = 0xFFC0C0C0; // Светло-серый
						// Добавляем темные области (кратеры)
						if ((x * x + y * y) % 8 < 2) {
							color = 0xFF808080; // Темно-серый
						}
						context.fill(centerX + x, centerY + y, centerX + x + 1, centerY + y + 1, color);
					}
				}
			}
		}
	}
	
	@Override
	public void renderBackground(DrawContext context) {
		// Рисуем космический фон
		int screenWidth = this.client.getWindow().getScaledWidth();
		int screenHeight = this.client.getWindow().getScaledHeight();
		
		// Градиент от темно-синего к черному
		for (int y = 0; y < screenHeight; y++) {
			float ratio = (float) y / screenHeight;
			int color = interpolateColor(0xFF000011, 0xFF000000, ratio);
			context.fill(0, y, screenWidth, y + 1, color);
		}
		
		// Звезды
		for (int i = 0; i < 100; i++) {
			int x = (int) (Math.sin(i * 0.1) * screenWidth / 2 + screenWidth / 2);
			int y = (int) (Math.cos(i * 0.15) * screenHeight / 2 + screenHeight / 2);
			context.fill(x, y, x + 1, y + 1, 0xFFFFFFFF);
		}
	}
	
	private int interpolateColor(int startColor, int endColor, float ratio) {
		int r1 = (startColor >> 16) & 0xFF;
		int g1 = (startColor >> 8) & 0xFF;
		int b1 = startColor & 0xFF;
		int r2 = (endColor >> 16) & 0xFF;
		int g2 = (endColor >> 8) & 0xFF;
		int b2 = endColor & 0xFF;
		
		int r = (int) (r1 + (r2 - r1) * ratio);
		int g = (int) (g1 + (g2 - g1) * ratio);
		int b = (int) (b1 + (b2 - b1) * ratio);
		
		return (r << 16) | (g << 8) | b | 0xFF000000;
	}
	
	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int screenWidth = this.client.getWindow().getScaledWidth();
		int screenHeight = this.client.getWindow().getScaledHeight();
		int centerX = screenWidth / 2;
		int centerY = screenHeight / 2;
		int earthSize = 120;
		int earthHalfSize = earthSize / 2;
		
		// Проверяем клик по Земле (центр) - полет на Землю
		if (mouseX >= centerX - earthHalfSize && mouseX <= centerX + earthHalfSize &&
		    mouseY >= centerY - earthHalfSize && mouseY <= centerY + earthHalfSize) {
			// Клик по Земле - отправляем пакет для полета на Землю
			net.minecraft.network.PacketByteBuf buf = PacketByteBufs.create();
			buf.writeBlockPos(rocketPos);
			buf.writeString("earth");
			ClientPlayNetworking.send(LunarRocketLaunchNetworking.SELECT_DESTINATION, buf);
			ru.galacticube.content.rocket.client.RocketTravelClient.beginTravelUi();
			return true;
		}
		
		// Проверяем клик по Луне
		for (MoonInfo moon : moons) {
			float angle = moon.currentAngle;
			int moonX = centerX + (int) (Math.cos(angle) * moon.orbitRadius);
			int moonY = centerY + (int) (Math.sin(angle) * moon.orbitRadius);
			int moonSize = 32;
			int moonHalfSize = moonSize / 2;
			
			if (mouseX >= moonX - moonHalfSize && mouseX <= moonX + moonHalfSize &&
			    mouseY >= moonY - moonHalfSize && mouseY <= moonY + moonHalfSize) {
				// Клик на Луну - отправляем пакет для полета на Луну
				net.minecraft.network.PacketByteBuf buf = PacketByteBufs.create();
				buf.writeBlockPos(rocketPos);
				buf.writeString(moon.id);
				ClientPlayNetworking.send(LunarRocketLaunchNetworking.SELECT_DESTINATION, buf);
				ru.galacticube.content.rocket.client.RocketTravelClient.beginTravelUi();
				return true;
			}
		}
		
		return super.mouseClicked(mouseX, mouseY, button);
	}
}




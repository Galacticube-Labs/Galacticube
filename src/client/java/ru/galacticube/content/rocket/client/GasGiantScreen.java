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
import ru.galacticube.client.render.GasGiantRings;
import ru.galacticube.content.rocket.LunarRocketLaunchNetworking;

import java.util.ArrayList;
import java.util.List;

/**
 * Экран для отображения газового гиганта и его спутников
 */
public class GasGiantScreen extends Screen {
	private final String giantId;
	private final String giantName;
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
	
	// Определение спутников для каждого гиганта
	private static List<MoonInfo> getMoonsForGiant(String giantId) {
		List<MoonInfo> moons = new ArrayList<>();
		
		switch (giantId) {
			case "jupiter":
				// Юпитер: Ио, Европа, Ганимед, Каллисто
				moons.add(new MoonInfo("io", "gui.galacticube.moon.io", "textures/gui/moon_io.png", 60.0f, 0.025f));
				moons.add(new MoonInfo("europa", "gui.galacticube.moon.europa", "textures/gui/moon_europa.png", 90.0f, 0.020f));
				moons.add(new MoonInfo("ganymede", "gui.galacticube.moon.ganymede", "textures/gui/moon_ganymede.png", 120.0f, 0.015f));
				moons.add(new MoonInfo("callisto", "gui.galacticube.moon.callisto", "textures/gui/moon_callisto.png", 150.0f, 0.012f));
				break;
			case "saturn":
				// Сатурн: кольца + спутники
				moons.add(new MoonInfo("saturn_rings", "gui.galacticube.destination.saturn_rings", "textures/gui/saturn_rings.png", 42.0f, 0.024f));
				moons.add(new MoonInfo("titan", "gui.galacticube.moon.titan", "textures/gui/moon_titan.png", 70.0f, 0.020f));
				moons.add(new MoonInfo("enceladus", "gui.galacticube.moon.enceladus", "textures/gui/moon_enceladus.png", 100.0f, 0.016f));
				moons.add(new MoonInfo("rhea", "gui.galacticube.moon.rhea", "textures/gui/moon_rhea.png", 130.0f, 0.013f));
				moons.add(new MoonInfo("iapetus", "gui.galacticube.moon.iapetus", "textures/gui/moon_iapetus.png", 160.0f, 0.011f));
				break;
			case "uranus":
				// Уран: Миранда, Ариэль, Оберон, Титания
				moons.add(new MoonInfo("miranda", "gui.galacticube.moon.miranda", "textures/gui/moon_miranda.png", 60.0f, 0.020f));
				moons.add(new MoonInfo("ariel", "gui.galacticube.moon.ariel", "textures/gui/moon_ariel.png", 90.0f, 0.017f));
				moons.add(new MoonInfo("umbriel", "gui.galacticube.moon.umbriel", "textures/gui/moon_umbriel.png", 105.0f, 0.0155f));
				moons.add(new MoonInfo("titania", "gui.galacticube.moon.titania", "textures/gui/moon_titania.png", 130.0f, 0.014f));
				moons.add(new MoonInfo("oberon", "gui.galacticube.moon.oberon", "textures/gui/moon_oberon.png", 150.0f, 0.012f));
				break;
			case "neptune":
				// Нептун: Тритон и Нереида
				moons.add(new MoonInfo("triton", "gui.galacticube.moon.triton", "textures/gui/moon_triton.png", 80.0f, 0.017f));
				moons.add(new MoonInfo("nereid", "gui.galacticube.moon.nereid", "textures/gui/moon_nereid.png", 120.0f, 0.012f));
				break;
		}
		
		return moons;
	}
	
	public GasGiantScreen(String giantId, String giantName, Screen parent, BlockPos rocketPos) {
		super(Text.translatable("gui.galacticube.gas_giant.title"));
		this.giantId = giantId;
		this.giantName = giantName;
		this.moons = getMoonsForGiant(giantId);
		this.parent = parent;
		this.rocketPos = rocketPos;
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
		
		// Рисуем газовый гигант в центре
		int giantSize = 120;
		drawGiantPlanet(context, centerX, centerY, giantSize, giantId);
		
		// Рисуем орбиты спутников (полупрозрачные круги)
		for (MoonInfo moon : moons) {
			int orbitRadius = (int) moon.orbitRadius;
			drawOrbit(context, centerX, centerY, orbitRadius);
		}
		
		// Рисуем спутники на их орбитах
		for (MoonInfo moon : moons) {
			float angle = moon.currentAngle;
			int moonX = centerX + (int) (Math.cos(angle) * moon.orbitRadius);
			int moonY = centerY + (int) (Math.sin(angle) * moon.orbitRadius);
			int moonSize = 24;
			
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
		Text title = Text.translatable(giantName);
		int titleWidth = this.textRenderer.getWidth(title);
		context.drawText(this.textRenderer, title, centerX - titleWidth / 2, 40, 0xFFFFFF, false);
		
		// Рисуем подсказку
		Text hint = Text.translatable("gui.galacticube.gas_giant.hint");
		int hintWidth = this.textRenderer.getWidth(hint);
		context.drawText(this.textRenderer, hint, centerX - hintWidth / 2, screenHeight - 60, 0xAAAAAA, false);
		
		super.render(context, mouseX, mouseY, delta);
	}
	
	private void drawGiantPlanet(DrawContext context, int centerX, int centerY, int size, String giantId) {
		GasGiantRings.drawBehind(context, giantId, centerX, centerY, size);

		Identifier tex = GalacticubeMod.id("textures/gui/planet_" + giantId + ".png");
		boolean textureDrawn = false;
		try {
			var resource = this.client.getResourceManager().getResource(tex);
			if (resource.isPresent()) {
				int half = size / 2;
				context.drawTexture(tex, centerX - half, centerY - half, size, size, 0f, 0f, 16, 16, 16, 16);
				textureDrawn = true;
			}
		} catch (Exception ignored) {}

		if (!textureDrawn) {
			switch (giantId) {
				case "jupiter" -> drawJupiter(context, centerX, centerY, size);
				case "saturn" -> drawSaturnBody(context, centerX, centerY, size);
				case "uranus" -> drawUranus(context, centerX, centerY, size);
				case "neptune" -> drawNeptune(context, centerX, centerY, size);
				default -> {}
			}
		}

		GasGiantRings.drawFront(context, giantId, centerX, centerY, size);
	}
	
	private void drawJupiter(DrawContext context, int centerX, int centerY, int size) {
		int halfSize = size / 2;
		for (int y = -halfSize; y < halfSize; y++) {
			for (int x = -halfSize; x < halfSize; x++) {
				if (x * x + y * y <= halfSize * halfSize) {
					int color = 0xFFD4A574;
					if (y % 8 == 0) color = 0xFFB8860B;
					context.fill(centerX + x, centerY + y, centerX + x + 1, centerY + y + 1, color);
				}
			}
		}
	}
	
	private void drawSaturnBody(DrawContext context, int centerX, int centerY, int size) {
		int halfSize = size / 2;
		for (int y = -halfSize; y < halfSize; y++) {
			for (int x = -halfSize; x < halfSize; x++) {
				if (x * x + y * y <= halfSize * halfSize) {
					int color = 0xFFFFE4B5;
					if (y % 4 == 0) color = 0xFFFFD700;
					context.fill(centerX + x, centerY + y, centerX + x + 1, centerY + y + 1, color);
				}
			}
		}
	}
	
	private void drawUranus(DrawContext context, int centerX, int centerY, int size) {
		int halfSize = size / 2;
		for (int y = -halfSize; y < halfSize; y++) {
			for (int x = -halfSize; x < halfSize; x++) {
				if (x * x + y * y <= halfSize * halfSize) {
					int color = 0xFF4FD0E7;
					if ((x + y) % 6 == 0) color = 0xFF40E0D0;
					context.fill(centerX + x, centerY + y, centerX + x + 1, centerY + y + 1, color);
				}
			}
		}
	}
	
	private void drawNeptune(DrawContext context, int centerX, int centerY, int size) {
		int halfSize = size / 2;
		for (int y = -halfSize; y < halfSize; y++) {
			for (int x = -halfSize; x < halfSize; x++) {
				if (x * x + y * y <= halfSize * halfSize) {
					int color = 0xFF4169E1;
					if ((x + y) % 5 == 0) color = 0xFF0000CD;
					context.fill(centerX + x, centerY + y, centerX + x + 1, centerY + y + 1, color);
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
		
		// Если текстура не была нарисована, используем программную иконку
		if (!textureDrawn) {
			// Простая серая иконка спутника
			for (int y = -halfSize; y < halfSize; y++) {
				for (int x = -halfSize; x < halfSize; x++) {
					if (x * x + y * y <= halfSize * halfSize) {
						int color = 0xFF808080; // Серый
						context.fill(centerX + x, centerY + y, centerX + x + 1, centerY + y + 1, color);
					}
				}
			}
		}
	}
	
	@Override
	public void renderBackground(DrawContext context) {
		int screenWidth = this.client.getWindow().getScaledWidth();
		int screenHeight = this.client.getWindow().getScaledHeight();
		
		// Космический фон (темный градиент)
		int startColor = 0xFF000010;
		int endColor = 0xFF000000;
		
		for (int y = 0; y < screenHeight; y++) {
			float ratio = (float) y / (float) screenHeight;
			int color = interpolateColor(startColor, endColor, ratio);
			context.fill(0, y, screenWidth, y + 1, color);
		}
		
		// Звезды
		java.util.Random starRandom = new java.util.Random(42L);
		for (int i = 0; i < 200; i++) {
			int starX = starRandom.nextInt(screenWidth);
			int starY = starRandom.nextInt(screenHeight);
			int brightness = starRandom.nextInt(100) + 150;
			int starColor = (brightness << 16) | (brightness << 8) | brightness | 0xFF000000;
			context.fill(starX, starY, starX + 1, starY + 1, starColor);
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
		
		return 0xFF000000 | (r << 16) | (g << 8) | b;
	}
	
	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		// Проверяем клик по спутникам
		int screenWidth = this.client.getWindow().getScaledWidth();
		int screenHeight = this.client.getWindow().getScaledHeight();
		int centerX = screenWidth / 2;
		int centerY = screenHeight / 2;
		
		for (MoonInfo moon : moons) {
			float angle = moon.currentAngle;
			int moonX = centerX + (int) (Math.cos(angle) * moon.orbitRadius);
			int moonY = centerY + (int) (Math.sin(angle) * moon.orbitRadius);
			int moonSize = 24;
			
			if (mouseX >= moonX - moonSize / 2 && mouseX <= moonX + moonSize / 2 &&
			    mouseY >= moonY - moonSize / 2 && mouseY <= moonY + moonSize / 2) {
				// Клик по спутнику - отправляем пакет для полета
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


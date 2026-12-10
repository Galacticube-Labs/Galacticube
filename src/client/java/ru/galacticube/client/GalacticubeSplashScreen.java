package ru.galacticube.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.Random;

/**
 * Custom splash/loading screen for Galacticube 2.
 * Left side: animated loading progress with status.
 * Right side: random tip card about the mod or Minecraft.
 */
public class GalacticubeSplashScreen extends Screen {
	private float progress = 0.0f;
	private String statusText = "";
	private int tickCount = 0;

	// ── Random tips ──
	private static final String[][] TIPS = {
		// { title, description }
		{"Космический скафандр", "Наденьте космический скафандр, чтобы\nвыжить на планетах без атмосферы.\nОн защитит вас от радиации и холода."},
		{"Лунная ракета", "Постройте лунную ракету для\nпутешествий между планетами.\nНе забудьте заправить её топливом!"},
		{"Титановая руда", "Титановая руда встречается на\nЛуне и астероидах. Из неё можно\nсоздать прочнейшую броню."},
		{"Галактическая карта", "Откройте галактическую карту\nв ракете, чтобы выбрать пункт\nназначения для полёта."},
		{"Кислород", "На большинстве планет нет\nкислорода. Следите за запасом\nвоздуха в скафандре!"},
		{"36+ планет", "В Galacticube более 36 планет\nи спутников для исследования.\nКаждый мир уникален!"},
		{"Никелевая броня", "Никелевая броня легче титановой,\nно обладает особой устойчивостью\nк космическому холоду."},
		{"Урановая энергия", "Уран — мощный источник энергии.\nНо будьте осторожны: радиация\nопасна без защитного костюма!"},
		{"Астероидный пояс", "Между Марсом и Юпитером\nнаходится пояс астероидов,\nбогатый редкими ресурсами."},
		{"Спутники Юпитера", "Европа, Ио, Ганимед и Каллисто —\nкаждый спутник Юпитера имеет\nсвои уникальные биомы."},
		{"Кольца Сатурна", "Вы можете посетить спутники\nСатурна и увидеть его кольца\nиз космоса — зрелище!"},
		{"Нижний мир в космосе", "Портал в Нижний мир работает\nна любой планете. Исследуйте\nкосмические варианты биомов!"},
		{"Совет по Minecraft", "Shift + клик позволяет быстро\nперемещать предметы между\nинвентарём и контейнерами."},
		{"Совет по Minecraft", "Факелы можно ставить на стены\nи использовать как ориентиры\nв глубоких пещерах."},
		{"Совет по Minecraft", "Вода гасит лаву и создаёт\nобсидиан — незаменимый блок\nдля порталов и защиты."},
		{"Космическая станция", "В будущих обновлениях появится\nвозможность строить орбитальные\nстанции вокруг планет!"},
		{"Гравитация", "На каждой планете своя гравитация.\nНа Луне вы будете прыгать\nзначительно выше!"},
		{"Марс", "Марс — первая цель многих\nкосмонавтов. Здесь есть железо\nи редкие марсианские породы."},
	};

	private int tipIndex = 0;

	public GalacticubeSplashScreen() {
		super(Text.empty());
		tipIndex = new Random().nextInt(TIPS.length);
	}

	@Override
	public void tick() {
		super.tick();
		tickCount++;
		updateProgress();
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		int w = this.width;
		int h = this.height;

		// 1) Space background
		SpaceBackgroundRenderer.render(ctx, w, h);

		int midX = w / 2;

		// ══════════════════════════════════════════
		//  LEFT SIDE — Loading info
		// ══════════════════════════════════════════
		int leftCx = midX / 2;  // center of left half
		int loadY = h / 2 - 50;

		// Title
		ctx.drawCenteredTextWithShadow(this.textRenderer,
				Text.literal("G A L A C T I C U B E"),
				leftCx, loadY, 0xFF00AAFF);

		// Animated progress ring
		loadY += 24;
		int ringRadius = 24;
		int dotCount = 16;
		float animPhase = tickCount * 0.15f;
		for (int i = 0; i < dotCount; i++) {
			double angle = Math.PI * 2.0 * i / dotCount - animPhase;
			int dx = leftCx + (int)(Math.cos(angle) * ringRadius);
			int dy = loadY + ringRadius + (int)(Math.sin(angle) * ringRadius);

			float dotProgress = (float) i / dotCount;
			int alpha;
			if (dotProgress <= progress) {
				alpha = 255;
			} else {
				float glow = (float)(Math.sin(animPhase + i * 0.4) * 0.3 + 0.3);
				alpha = Math.max(30, (int)(glow * 120));
			}

			int color = (alpha << 24) | 0x2C75FF;
			ctx.fill(dx - 1, dy - 1, dx + 2, dy + 2, color);
		}

		// Percentage in center of ring
		int pct = (int)(progress * 100);
		ctx.drawCenteredTextWithShadow(this.textRenderer,
				Text.literal(pct + "%"),
				leftCx, loadY + ringRadius - 4, 0xFFFFFFFF);

		// Progress bar below ring
		loadY += ringRadius * 2 + 14;
		int barW = Math.min(180, midX - 40);
		int barH = 3;
		int barX = leftCx - barW / 2;
		// Track
		ctx.fill(barX, loadY, barX + barW, loadY + barH, 0x30FFFFFF);
		// Fill
		int fillW = (int)(barW * progress);
		if (fillW > 0) {
			ctx.fill(barX, loadY, barX + fillW, loadY + barH, 0xFF00AAFF);
			// Glow at tip
			ctx.fill(barX + fillW - 1, loadY - 1, barX + fillW + 1, loadY + barH + 1, 0x6600AAFF);
		}

		// Status text
		loadY += 12;
		if (!statusText.isEmpty()) {
			ctx.drawCenteredTextWithShadow(this.textRenderer,
					Text.literal(statusText),
					leftCx, loadY, 0xFF888888);
		}

		// ══════════════════════════════════════════
		//  DIVIDER — thin vertical line
		// ══════════════════════════════════════════
		int divX = midX;
		ctx.fill(divX, h / 2 - 60, divX + 1, h / 2 + 60, 0x2200AAFF);

		// ══════════════════════════════════════════
		//  RIGHT SIDE — Tip card
		// ══════════════════════════════════════════
		int rightCx = midX + (w - midX) / 2;  // center of right half

		int cardW = Math.min(220, (w - midX) - 40);
		int cardH = 100;
		int cardX = rightCx - cardW / 2;
		int cardY = h / 2 - cardH / 2;

		// Card background
		ctx.fill(cardX, cardY, cardX + cardW, cardY + cardH, 0x28000000);
		// Card border
		drawRect(ctx, cardX, cardY, cardW, cardH, 0x3300AAFF);

		// Accent top bar
		ctx.fill(cardX, cardY, cardX + cardW, cardY + 2, 0x6600AAFF);

		// "💡 СОВЕТ" header label
		String headerLabel = "\u2605 СОВЕТ";
		ctx.drawText(this.textRenderer, headerLabel,
				cardX + 8, cardY + 8, 0xFF00AAFF, true);

		// Tip title
		String tipTitle = TIPS[tipIndex][0];
		ctx.drawText(this.textRenderer, tipTitle,
				cardX + 8, cardY + 22, 0xFFE0E0E0, true);

		// Thin separator under title
		ctx.fill(cardX + 8, cardY + 33, cardX + cardW - 8, cardY + 34, 0x1AFFFFFF);

		// Tip description (multi-line)
		String tipDesc = TIPS[tipIndex][1];
		String[] lines = tipDesc.split("\n");
		int lineY = cardY + 40;
		for (String line : lines) {
			ctx.drawText(this.textRenderer, line, cardX + 8, lineY, 0xFFAAAAAA, false);
			lineY += 11;
		}

		// ══════════════════════════════════════════
		//  FOOTER
		// ══════════════════════════════════════════
		// Version bottom-left
		ctx.drawText(this.textRenderer, "v2.1.3.1", 8, h - 16, 0x44FFFFFF, false);

		// Credits bottom-right
		String footer = "Powered By Glukhov Mikhail";
		int fw = this.textRenderer.getWidth(footer);
		ctx.drawText(this.textRenderer, footer, w - fw - 8, h - 16, 0x44FFFFFF, false);
	}

	/** Draw a 1px rectangle outline */
	private static void drawRect(DrawContext ctx, int x, int y, int w, int h, int color) {
		ctx.fill(x, y, x + w, y + 1, color);           // top
		ctx.fill(x, y + h - 1, x + w, y + h, color);   // bottom
		ctx.fill(x, y, x + 1, y + h, color);            // left
		ctx.fill(x + w - 1, y, x + w, y + h, color);   // right
	}

	private void updateProgress() {
		if (tickCount < 15) {
			progress = 0.0f;
			statusText = "Инициализация систем...";
		} else if (tickCount < 35) {
			progress = lerp(progress, 0.25f);
			statusText = "Загрузка блоков...";
		} else if (tickCount < 55) {
			progress = lerp(progress, 0.50f);
			statusText = "Загрузка предметов...";
		} else if (tickCount < 75) {
			progress = lerp(progress, 0.70f);
			statusText = "Загрузка сущностей...";
		} else if (tickCount < 95) {
			progress = lerp(progress, 0.85f);
			statusText = "Загрузка измерений...";
		} else if (tickCount < 115) {
			progress = lerp(progress, 0.95f);
			statusText = "Проверка ресурсов...";
		} else {
			progress = lerp(progress, 1.0f);
			statusText = "Готово!";
			if (tickCount > 130 && this.client != null) {
				this.client.setScreen(new CustomTitleScreen());
			}
		}
	}

	private static float lerp(float current, float target) {
		return current + (target - current) * 0.12f;
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}

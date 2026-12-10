package ru.galacticube.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.realms.gui.screen.RealmsMainScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import ru.galacticube.GalacticubeMod;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Random;

/**
 * Galacticube main menu — shared space backdrop ({@link SpaceBackgroundRenderer})
 * + vanilla-style button layout / logo / splash.
 */
public class CustomTitleScreen extends Screen {
	private static final Identifier LOGO_TEXTURE = new Identifier("textures/gui/title/minecraft.png");
	private static final Identifier EDITION_TEXTURE = new Identifier("textures/gui/title/edition.png");
	private static final Identifier SPLASHES_ID = GalacticubeMod.id("texts/splashes.txt");

	private static final String VERSION_LABEL = "Galacticube v2.1.3.1";
	private static final int BTN_W = 200;
	private static final int BTN_H = 20;
	private static final int BTN_GAP = 24;
	private static final int HALF_W = 98;
	private static final int HALF_GAP = 4;
	private static final int LOGO_W = 256;
	private static final int LOGO_H = 44;
	/** Full edition sprite size (vanilla edition.png is 128×16; text spans full 128px width). */
	private static final int EDITION_W = 128;
	private static final int EDITION_H = 16;
	private static final int LOGO_STACK_GAP = 16;

	private static final String[] FALLBACK_SPLASHES = {
			"Also try the Moon!",
			"Don't forget your O2 tank!",
			"Cubes in space!",
			"Galacticube!",
			"No spheres allowed!",
			"House style or bust!"
	};

	private boolean wideLayout;
	private int menuX;
	private int menuY;
	private int logoY;
	private int logoX;
	private String splashText;
	private ButtonWidget accessibilityButton;
	private ButtonWidget languageButton;

	public CustomTitleScreen() {
		super(Text.translatable("menu.galacticube.title"));
	}

	@Override
	protected void init() {
		super.init();
		pickSplash();
		this.wideLayout = this.width >= 480;

		this.logoX = wideLayout ? 40 : (this.width - LOGO_W) / 2;
		this.menuX = this.logoX + (LOGO_W - BTN_W) / 2;
		int buttonsH = BTN_GAP * 3 + BTN_H;
		// Logo + JAVA EDITION below it (no overlap) + gap + buttons
		int stackH = LOGO_H + 2 + EDITION_H + LOGO_STACK_GAP + buttonsH;
		this.logoY = Math.max(12, (this.height - stackH) / 2);
		this.menuY = this.logoY + LOGO_H + 2 + EDITION_H + LOGO_STACK_GAP;

		int x = this.menuX;
		int y = this.menuY;

		this.addDrawableChild(ButtonWidget.builder(
				Text.translatable("menu.singleplayer"),
				b -> this.client.setScreen(new net.minecraft.client.gui.screen.world.SelectWorldScreen(this)))
				.dimensions(x, y, BTN_W, BTN_H)
				.build());

		this.addDrawableChild(ButtonWidget.builder(
				Text.translatable("menu.multiplayer"),
				b -> this.client.setScreen(new net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen(this)))
				.dimensions(x, y + BTN_GAP, BTN_W, BTN_H)
				.build());

		this.addDrawableChild(ButtonWidget.builder(
				Text.translatable("menu.online"),
				b -> this.client.setScreen(new RealmsMainScreen(this)))
				.dimensions(x, y + BTN_GAP * 2, BTN_W, BTN_H)
				.build());

		int rowY = y + BTN_GAP * 3;

		this.addDrawableChild(ButtonWidget.builder(
				Text.translatable("menu.options"),
				b -> this.client.setScreen(new net.minecraft.client.gui.screen.option.OptionsScreen(this, this.client.options)))
				.dimensions(x, rowY, HALF_W, BTN_H)
				.build());

		this.addDrawableChild(ButtonWidget.builder(
				Text.translatable("menu.quit"),
				b -> this.client.scheduleStop())
				.dimensions(x + HALF_W + HALF_GAP, rowY, HALF_W, BTN_H)
				.build());

		this.accessibilityButton = this.addDrawableChild(new TexturedButtonWidget(
				0, 0, 20, 20,
				0, 0, 20,
				ButtonWidget.ACCESSIBILITY_TEXTURE, 32, 64,
				b -> this.client.setScreen(new net.minecraft.client.gui.screen.option.AccessibilityOptionsScreen(
						this, this.client.options)),
				Text.translatable("narrator.button.accessibility")));

		this.languageButton = this.addDrawableChild(new TexturedButtonWidget(
				0, 0, 20, 20,
				0, 106, 20,
				ButtonWidget.WIDGETS_TEXTURE, 256, 256,
				b -> this.client.setScreen(new net.minecraft.client.gui.screen.option.LanguageOptionsScreen(
						this, this.client.options, this.client.getLanguageManager())),
				Text.translatable("narrator.button.language")));

		pinCornerIcons();
	}

	private void pinCornerIcons() {
		int margin = 4;
		int size = 20;
		int gap = 4;
		int x = this.width - margin - size;
		int langY = this.height - margin - size;
		int accessY = langY - size - gap;
		if (this.accessibilityButton != null) {
			this.accessibilityButton.setPosition(x, accessY);
		}
		if (this.languageButton != null) {
			this.languageButton.setPosition(x, langY);
		}
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		int w = this.width;
		int h = this.height;

		// Bright title scene (secondary menus dim this backdrop separately)
		SpaceBackgroundRenderer.render(ctx, w, h, false);
		renderLogo(ctx);

		pinCornerIcons();
		super.render(ctx, mouseX, mouseY, delta);

		int vw = this.textRenderer.getWidth(VERSION_LABEL);
		ctx.drawTextWithShadow(this.textRenderer, VERSION_LABEL, w - vw - 8, 8, 0xFFE8F0FF);

		Text planetTip = SpaceBackgroundRenderer.getHoveredPlanetName(mouseX, mouseY);
		if (planetTip != null) {
			ctx.drawTooltip(this.textRenderer, planetTip, mouseX, mouseY);
		}
	}

	private void renderLogo(DrawContext ctx) {
		ctx.getMatrices().push();
		float scale = LOGO_W / 256.0f;
		ctx.getMatrices().translate(this.logoX, this.logoY, 0);
		ctx.getMatrices().scale(scale, scale, 1.0f);
		try {
			ctx.drawTexture(LOGO_TEXTURE, 0, 0, 0.0F, 0.0F, 256, 44, 256, 64);
		} catch (Exception ignored) {}
		ctx.getMatrices().pop();

		// Fully below the Minecraft logo so JAVA EDITION is never clipped by it
		int editionX = this.logoX + (LOGO_W - EDITION_W) / 2;
		int editionY = this.logoY + LOGO_H + 2;
		try {
			ctx.drawTexture(EDITION_TEXTURE, editionX, editionY, 0.0F, 0.0F, EDITION_W, EDITION_H, 128, 16);
		} catch (Exception ignored) {}

		renderSplash(ctx);
	}

	private void renderSplash(DrawContext ctx) {
		if (this.splashText == null || this.splashText.isEmpty() || this.textRenderer == null) {
			return;
		}
		int splashX = this.logoX + LOGO_W - 40;
		int splashY = this.logoY + 28;

		ctx.getMatrices().push();
		ctx.getMatrices().translate(splashX, splashY, 0);
		ctx.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-20.0F));
		float pulse = 1.8F - MathHelper.abs(
				MathHelper.sin((float) (System.currentTimeMillis() % 1000L) / 1000.0F * MathHelper.TAU) * 0.1F);
		float scale = pulse * 100.0F / (float) (this.textRenderer.getWidth(this.splashText) + 32);
		ctx.getMatrices().scale(scale, scale, scale);
		ctx.drawCenteredTextWithShadow(this.textRenderer, this.splashText, 0, -8, 0xFFFF00);
		ctx.getMatrices().pop();
	}

	private void pickSplash() {
		List<String> lines = loadSplashes();
		if (lines.isEmpty()) {
			for (String s : FALLBACK_SPLASHES) {
				lines.add(s);
			}
		}

		Calendar cal = Calendar.getInstance();
		cal.setTime(new Date());
		if (cal.get(Calendar.MONTH) == Calendar.DECEMBER && cal.get(Calendar.DAY_OF_MONTH) == 24) {
			this.splashText = "Merry X-mas!";
			return;
		}
		if (cal.get(Calendar.MONTH) == Calendar.JANUARY && cal.get(Calendar.DAY_OF_MONTH) == 1) {
			this.splashText = "Happy new year!";
			return;
		}
		if (cal.get(Calendar.MONTH) == Calendar.OCTOBER && cal.get(Calendar.DAY_OF_MONTH) == 31) {
			this.splashText = "OOoooOOOoooo! Spooky!";
			return;
		}

		this.splashText = lines.get(new Random().nextInt(lines.size()));
	}

	private List<String> loadSplashes() {
		List<String> out = new ArrayList<>();
		try {
			var resource = this.client.getResourceManager().getResource(SPLASHES_ID);
			if (resource.isPresent()) {
				try (InputStream in = resource.get().getInputStream();
					 BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
					String line;
					while ((line = reader.readLine()) != null) {
						line = line.trim();
						if (!line.isEmpty() && !line.startsWith("#")) {
							out.add(line);
						}
					}
				}
			}
		} catch (Exception ignored) {}
		return out;
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	/** ESC must not close the title — otherwise vanilla TitleScreen flashes for a tick. */
	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}

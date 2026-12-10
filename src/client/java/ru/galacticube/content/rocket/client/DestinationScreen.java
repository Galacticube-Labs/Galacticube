package ru.galacticube.content.rocket.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;
import ru.galacticube.GalacticubeMod;
import ru.galacticube.api.Galacticube;
import ru.galacticube.api.registry.model.Destination;
import ru.galacticube.api.registry.model.GalaxyObjectType;
import ru.galacticube.api.registry.model.PlanetEnvironment;
import ru.galacticube.client.render.GasGiantRings;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.rocket.DestinationScreenHandler;
import ru.galacticube.content.rocket.LunarRocketLaunchNetworking;
import ru.galacticube.gameplay.PlanetGravity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

/**
 * Galactic map / destination selection screen.
 * Space-terminal side panel with working search, planet telemetry card + Launch button,
 * scissored map viewport with adaptive smooth orbits, route vector, starfield parallax,
 * orbital pause & HUD controls.
 */
public class DestinationScreen extends HandledScreen<DestinationScreenHandler> {
	private Body hoveredBody;
	private MoonEntry hoveredMoon;
	private String hoveredStarKey;
	private String hoveredHudTooltipKey;

	private double animTick = 0.0;
	private double uiTick = 0.0;
	private boolean orbitsPaused = false;
	private boolean showLabels = true;

	private float mapScale = 1.0f;
	private int centerX;
	private int centerY;
	private int baseOrbitStep;

	private static final Random BELT_RANDOM = new Random(1337L);
	private boolean showingSystems = false;
	private final List<ClickRegion> clickRegions = new ArrayList<>();

	private static final int SIDE_PANEL_W = 186;
	private static final int SIDE_PANEL_PAD = 8;
	private static final int LIST_ITEM_H = 19;
	private static final int LIST_GAP = 1;
	private static final int SEARCH_Y = SIDE_PANEL_PAD + 42;
	private static final int SEARCH_H = 15;

	private double panelScroll = 0.0;
	private int panelScrollMax = 0;
	private TextFieldWidget searchBox;
	private String searchQuery = "";

	// Map camera / mission target for floating launch card
	private String focusedBodyId = null;
	/** Moon (or planet) currently shown on the floating mission card; may differ from focus. */
	private String missionTargetId = null;
	private Identifier missionTargetIcon = null;
	private String missionTargetKey = null;
	private boolean missionTargetIsGas = false;
	private boolean missionTargetAccessible = true;
	private double camX = 0.0, camY = 0.0, camZoom = 1.0;
	private double targetCamX = 0.0, targetCamY = 0.0, targetZoom = 1.0;
	private boolean draggingMap = false;
	private boolean manualPan = false;
	private double dragStartX, dragStartY;
	private double dragStartTargetCamX, dragStartTargetCamY;

	private static String lastRouteId = null;

	// Background stars: [x, y, brightness, size, tint, phase, layer]
	private static final Random BG_STAR_RND = new Random(4242L);
	private final List<int[]> bgStars = new ArrayList<>();
	private static final Identifier SOL_TEX = GalacticubeMod.id("textures/environment/sun_white.png");
	private final Map<Identifier, Boolean> resourceExistsCache = new HashMap<>();

	// ── Accent colors ──
	private static final int ACCENT       = 0xFF00AAFF;
	private static final int ACCENT_DIM   = 0x6600AAFF;
	private static final int ACCENT_GLOW  = 0x3300AAFF;
	private static final int TEXT_BRIGHT  = 0xFFE8EEF5;
	private static final int TEXT_DIM     = 0xFF8A95A5;
	private static final int COLOR_HERE   = 0xFF00FF99;
	private static final int COLOR_ROUTE  = 0xFFBB77FF;
	private static final int COLOR_LOCKED = 0xFFFF5566;
	private static final int COLOR_LAUNCH = 0xFF14783C;
	private static final int COLOR_LAUNCH_HOV = 0xFF1C9E4F;

	// ══════════════════════════════════════════════════════════════════════
	//  Data structures
	// ══════════════════════════════════════════════════════════════════════
	private enum BodyType { PLANET, GAS_GIANT, BELT }

	private static class Body {
		final String id;
		final String translationKey;
		final Identifier iconTexture;
		final boolean accessible;
		final BodyType type;
		final int orbitIndex;
		final float size;
		final String parentId;
		final String hostSystemId;

		Body(String id, String translationKey, Identifier iconTexture, boolean accessible,
			 BodyType type, int orbitIndex, float size, String parentId, String hostSystemId) {
			this.id = id;
			this.translationKey = translationKey;
			this.iconTexture = iconTexture;
			this.accessible = accessible;
			this.type = type;
			this.orbitIndex = orbitIndex;
			this.size = size;
			this.parentId = parentId;
			this.hostSystemId = hostSystemId;
		}
	}

	private static final List<Body> BODIES = new ArrayList<>();
	private static final Map<String, Body> BODY_BY_ID = new HashMap<>();
	private static final String ID_SYSTEM_SOL = "galacticube:sol";
	private String activeSystemId = ID_SYSTEM_SOL;

	private static void addBody(Body body) {
		BODIES.add(body);
		BODY_BY_ID.put(body.id, body);
	}

	private static class MoonEntry {
		final String id;
		final String translationKey;
		final Identifier icon;
		final boolean selectable;

		MoonEntry(String id, String translationKey, String iconPath, boolean selectable) {
			this.id = id;
			this.translationKey = translationKey;
			this.icon = resolveGuiIcon(iconPath);
			this.selectable = selectable;
		}
	}

	private static class ClickRegion {
		final int x, y, w, h;
		final Runnable onClick;

		ClickRegion(int x, int y, int w, int h, Runnable onClick) {
			this.x = x; this.y = y; this.w = w; this.h = h; this.onClick = onClick;
		}

		boolean contains(double mx, double my) {
			return mx >= x && mx <= x + w && my >= y && my <= y + h;
		}

		void onClick() { onClick.run(); }
	}

	// ══════════════════════════════════════════════════════════════════════
	//  Constructor / Init
	// ══════════════════════════════════════════════════════════════════════
	public DestinationScreen(DestinationScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.backgroundWidth = 0;
		this.backgroundHeight = 0;
	}

	public BlockPos getRocketPos() { return this.handler.getRocketPos(); }
	public int getRocketLevel()    { return this.handler.getRocketLevel(); }

	@Override
	protected void init() {
		super.init();
		resourceExistsCache.clear();
		if (this.client != null) {
			this.client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(
					ru.galacticube.content.GCSounds.RADIO_STATIC, 0.95f));
		}

		// Auto-select the star system the player is currently in
		String detectedSystem = detectCurrentSystemId();
		if (detectedSystem != null) {
			activeSystemId = isAlphaCentauriCluster(detectedSystem)
					? "galacticube:alpha_centauri_a"
					: detectedSystem;
		}

		rebuildBodiesForActiveSystem();

		int screenWidth = this.client.getWindow().getScaledWidth();
		int screenHeight = this.client.getWindow().getScaledHeight();
		this.centerX = (screenWidth + SIDE_PANEL_W) / 2;
		this.centerY = screenHeight / 2 + 8;
		recomputeOrbitScale(screenWidth, screenHeight);

		// Background stars with color tint, twinkle phase, and parallax layer
		bgStars.clear();
		BG_STAR_RND.setSeed(4242L);
		for (int i = 0; i < 240; i++) {
			int x = BG_STAR_RND.nextInt(Math.max(1, screenWidth));
			int y = BG_STAR_RND.nextInt(Math.max(1, screenHeight));
			int b = 110 + BG_STAR_RND.nextInt(145);
			int s = 1 + (BG_STAR_RND.nextDouble() < 0.11 ? 1 : 0);
			int tint = BG_STAR_RND.nextInt(5); // 0,4=white 1=blue 2=yellow 3=orange
			int phase = BG_STAR_RND.nextInt(628);
			int layer = BG_STAR_RND.nextDouble() < 0.35 ? 2 : 1;
			bgStars.add(new int[]{x, y, b, s, tint, phase, layer});
		}

		// Search box positioned below System Selector
		int sbx = SIDE_PANEL_PAD;
		int sbw = SIDE_PANEL_W - SIDE_PANEL_PAD * 2;
		searchBox = new TextFieldWidget(this.textRenderer, sbx, SEARCH_Y, sbw, SEARCH_H,
				Text.translatable("gui.galacticube.search"));
		searchBox.setMaxLength(48);
		searchBox.setPlaceholder(Text.translatable("gui.galacticube.search.placeholder"));
		searchBox.setText(searchQuery);
		searchBox.setChangedListener(v -> {
			searchQuery = v == null ? "" : v.trim().toLowerCase(Locale.ROOT);
			panelScroll = 0.0;
		});
		this.addDrawableChild(searchBox);
	}

	private String detectCurrentSystemId() {
		String cur = getCurrentBodyId();
		if (cur == null) return null;
		try {
			var reg = Galacticube.api().galaxy();
			for (var obj : reg.getObjects()) {
				if (sameBodyId(obj.id().toString(), cur)) {
					return obj.systemId().toString();
				}
			}
		} catch (Throwable ignored) {}
		return null;
	}

	// ══════════════════════════════════════════════════════════════════════
	//  Registry / Destination logic
	// ══════════════════════════════════════════════════════════════════════
	private void recomputeOrbitScale(int screenWidth, int screenHeight) {
		int maxOrbit = 1;
		int fitOrbit = 1;
		for (Body b : BODIES) {
			if (b.type != BodyType.BELT && b.parentId == null) {
				maxOrbit = Math.max(maxOrbit, b.orbitIndex);
				// Avoid letting distant Kuiper outliers (e.g. DeeDee at 92) crush the inner system
				if (b.orbitIndex <= 28) {
					fitOrbit = Math.max(fitOrbit, b.orbitIndex);
				}
			}
		}
		if (fitOrbit == 1 && maxOrbit > 1) fitOrbit = maxOrbit;

		int mapW = Math.max(1, screenWidth - SIDE_PANEL_W);
		int mapH = Math.max(1, screenHeight);
		float mapRadius = Math.min(mapW, mapH) * 0.44f;
		this.baseOrbitStep = Math.max(34, Math.min(52, Math.round(Math.min(mapW, mapH) / 14f)));
		this.mapScale = 1.0f;

		float needed;
		if (isAlphaCentauriCluster(activeSystemId)) {
			float localStep = this.baseOrbitStep * 0.78f;
			float binarySep = Math.max(localStep * 8f, 168f);
			float proximaY = Math.max(localStep * 5.5f, 118f);
			float halfW = binarySep * 0.5f + fitOrbit * localStep + 28f;
			float halfH = Math.max(fitOrbit * localStep, proximaY + fitOrbit * localStep) + 28f;
			needed = Math.max(halfW, halfH);
		} else {
			needed = fitOrbit * (float) this.baseOrbitStep;
		}
		double zoom = needed > 1f ? Math.min(1.0, mapRadius / needed) : 1.0;
		this.targetZoom = clamp(zoom, 0.25, 1.5);
		this.camZoom = this.targetZoom;
		this.manualPan = false;
		if (isAlphaCentauriCluster(activeSystemId)) {
			float z = mapScale * (float) zoom;
			float localStep = this.baseOrbitStep * 0.78f * z;
			float binarySep = Math.max(localStep * 8f, 168f * z);
			this.targetCamX = this.camX = binarySep * 0.5;
			this.targetCamY = this.camY = Math.max(localStep * 5.5f, 118f * z) * 0.35;
		} else {
			this.targetCamX = this.camX = 0.0;
			this.targetCamY = this.camY = 0.0;
		}
	}

	private void rebuildBodiesForActiveSystem() {
		BODIES.clear();
		BODY_BY_ID.clear();
		try {
			var reg = Galacticube.api().galaxy();
			if (isAlphaCentauriCluster(activeSystemId)) {
				activeSystemId = "galacticube:alpha_centauri_a";
			}
			var sysId = Identifier.tryParse(activeSystemId);
			if (sysId == null) return;
			if (isAlphaCentauriCluster(activeSystemId)) {
				addBodiesFromSystem(reg, GalacticubeMod.id("alpha_centauri_a"), GalacticubeMod.id("alpha_centauri_a").toString());
				addBodiesFromSystem(reg, GalacticubeMod.id("alpha_centauri_b"), GalacticubeMod.id("alpha_centauri_b").toString());
				addBodiesFromSystem(reg, GalacticubeMod.id("proxima"), GalacticubeMod.id("proxima").toString());
			} else {
				addBodiesFromSystem(reg, sysId, null);
			}
			BODIES.sort(Comparator.comparingInt(a -> a.orbitIndex));
		} catch (Throwable ignored) {}
		if (this.client != null) {
			recomputeOrbitScale(
					this.client.getWindow().getScaledWidth(),
					this.client.getWindow().getScaledHeight());
		}
	}

	private static boolean isAlphaCentauriCluster(String systemId) {
		return "galacticube:alpha_centauri_a".equals(systemId)
				|| "galacticube:alpha_centauri_b".equals(systemId)
				|| "galacticube:proxima".equals(systemId);
	}

	private void addBodiesFromSystem(ru.galacticube.api.registry.GalaxyRegistry reg, Identifier sysId, String hostSystemId) {
		for (var obj : reg.getObjects(sysId)) {
			if (obj.type() == GalaxyObjectType.MOON) continue;
			BodyType t = switch (obj.type()) {
				case GAS_GIANT -> BodyType.GAS_GIANT;
				case ASTEROID_FIELD -> BodyType.BELT;
				default -> BodyType.PLANET;
			};
			Identifier icon = resolveGuiIcon(obj.iconPath());
			String parentId = obj.parentId() != null ? obj.parentId().toString() : null;
			addBody(new Body(obj.id().toString(), obj.translationKey(), icon, obj.selectable(),
					t, obj.orbitIndex(), obj.size(), parentId, hostSystemId));
		}
	}

	private ClusterLayout clusterLayout() {
		float z = mapScale * (float) camZoom;
		float localStep = Math.max(12f, baseOrbitStep * 0.78f * z);
		float binarySep = Math.max(localStep * 8f, 168f * z);
		float proximaY = Math.max(localStep * 5.5f, 118f * z);
		return new ClusterLayout(localStep, binarySep, proximaY);
	}

	private record ClusterLayout(float localStep, float binarySep, float proximaY) {
		double hostX(String hostSystemId) {
			if ("galacticube:alpha_centauri_b".equals(hostSystemId)) return binarySep;
			if ("galacticube:proxima".equals(hostSystemId)) return binarySep * 0.5;
			return 0;
		}
		double hostY(String hostSystemId) {
			if ("galacticube:proxima".equals(hostSystemId)) return proximaY;
			return 0;
		}
	}

	private double[] bodyWorldPos(Body b, ClusterLayout layout, float beltInner, float beltOuter, boolean cluster) {
		if ("ceres".equals(b.id) || "galacticube:ceres".equals(b.id)) {
			double angle = animTick * 0.0022 + 1.7;
			double rr = beltInner + (beltOuter - beltInner) * 0.55;
			return new double[] { Math.cos(angle) * rr, Math.sin(angle) * rr };
		}
		double hx = 0, hy = 0;
		float step = baseOrbitStep * mapScale * (float) camZoom;
		if (cluster && layout != null && b.hostSystemId != null) {
			hx = layout.hostX(b.hostSystemId);
			hy = layout.hostY(b.hostSystemId);
			step = layout.localStep;
		} else if (cluster && layout != null) {
			hx = layout.binarySep * 0.5;
			step = layout.localStep;
		}
		double orbitR = b.orbitIndex * step;
		double speed = 0.002 + 0.0006 * (1.0 / Math.max(1, b.orbitIndex));
		double angle = animTick * speed + (b.id.hashCode() % 1000) * 0.01;
		return new double[] { Math.cos(angle) * orbitR + hx, Math.sin(angle) * orbitR + hy };
	}

	private static String shortId(String raw) {
		if (raw == null) return "";
		int idx = raw.indexOf(':');
		return idx >= 0 ? raw.substring(idx + 1) : raw;
	}

	private static boolean sameBodyId(String a, String b) {
		if (a == null || b == null) return false;
		return a.equals(b) || shortId(a).equals(shortId(b));
	}

	private static String romanTier(int level) {
		return switch (level) {
			case 1 -> "I";
			case 2 -> "II";
			case 3 -> "III";
			case 4 -> "IV";
			default -> String.valueOf(level);
		};
	}

	private Optional<Destination> findDestination(String id) {
		if (id == null) return Optional.empty();
		try {
			var api = Galacticube.api();
			if (api != null) return api.destinations().find(id);
		} catch (Throwable ignored) {}
		return Optional.empty();
	}

	private int requiredRocketLevel(String destination) {
		Optional<Destination> reg = findDestination(destination);
		if (reg.isPresent()) return reg.get().minRocketLevel();

		String s = shortId(destination);
		if ("earth".equals(s) || "moon".equals(s)) return 1;
		if ("mercury".equals(s) || "venus".equals(s) || "mars".equals(s)
				|| "phobos".equals(s) || "deimos".equals(s) || "earth_orbit".equals(s)) return 2;
		if (s.contains("alpha_centauri") || s.contains("proxima") || s.contains("kepler")
				|| s.contains("k2_18") || s.contains("gj_1214") || s.contains("toi_1452")
				|| s.contains("barnard") || s.contains("k2v") || s.equals("astra")
				|| (destination != null && destination.contains("valpha"))) {
			return 4;
		}
		return 3;
	}

	private boolean canReachDestination(String destination, int rocketLevel) {
		return rocketLevel >= requiredRocketLevel(destination);
	}

	private void selectDestination(String destination) {
		Body planet = BODY_BY_ID.get(destination);
		int rocketLevel = getRocketLevel();
		if (!canReachDestination(destination, rocketLevel)) return;
		if (planet != null && planet.type == BodyType.GAS_GIANT) {
			focusOnBody(destination);
			return;
		}
		if (planet != null && !planet.accessible) {
			if (this.client.player != null)
				this.client.player.sendMessage(Text.translatable("message.galacticube.unknown_signal"), false);
			return;
		}
		BlockPos pos = this.handler.getRocketPos();
		net.minecraft.network.PacketByteBuf buf = PacketByteBufs.create();
		buf.writeBlockPos(pos);
		buf.writeString(destination);
		ClientPlayNetworking.send(LunarRocketLaunchNetworking.SELECT_DESTINATION, buf);
		lastRouteId = destination;
		RocketTravelClient.beginTravelUi();
	}

	private List<MoonEntry> getMoonsForFocused(String bodyId) {
		List<MoonEntry> moons = new ArrayList<>();
		try {
			var reg = Galacticube.api().galaxy();
			Identifier parentId = bodyId.contains(":")
					? Identifier.tryParse(bodyId)
					: GalacticubeMod.id(bodyId);
			if (parentId != null) {
				for (var moon : reg.getMoons(parentId)) {
					String moonId = moon.id().toString();
					String shortMoonId = shortId(moonId);
					moons.add(new MoonEntry(shortMoonId, moon.translationKey(), moon.iconPath(), moon.selectable()));
				}
			}
		} catch (Exception ignored) {}

		if (moons.isEmpty()) {
			String sid = shortId(bodyId);
			if ("earth".equals(sid)) {
				moons.add(new MoonEntry("moon", "gui.galacticube.destination.moon", "textures/gui/planet_moon.png", true));
				moons.add(new MoonEntry("earth_orbit", "gui.galacticube.destination.earth_orbit", "textures/gui/orbital_station.png", true));
			} else if ("mars".equals(sid)) {
				moons.add(new MoonEntry("phobos", "gui.galacticube.destination.phobos", "textures/gui/phobos.png", true));
				moons.add(new MoonEntry("deimos", "gui.galacticube.destination.deimos", "textures/gui/deimos.png", true));
			} else if ("jupiter".equals(sid)) {
				moons.add(new MoonEntry("io", "gui.galacticube.destination.io", "textures/gui/moon_io.png", true));
				moons.add(new MoonEntry("europa", "gui.galacticube.destination.europa", "textures/gui/moon_europa.png", true));
				moons.add(new MoonEntry("ganymede", "gui.galacticube.destination.ganymede", "textures/gui/moon_ganymede.png", true));
				moons.add(new MoonEntry("callisto", "gui.galacticube.destination.callisto", "textures/gui/moon_callisto.png", true));
			} else if ("saturn".equals(sid)) {
				moons.add(new MoonEntry("saturn_rings", "gui.galacticube.destination.saturn_rings", "textures/gui/saturn_rings.png", true));
				moons.add(new MoonEntry("titan", "gui.galacticube.destination.titan", "textures/gui/moon_titan.png", true));
				moons.add(new MoonEntry("enceladus", "gui.galacticube.destination.enceladus", "textures/gui/moon_enceladus.png", true));
				moons.add(new MoonEntry("rhea", "gui.galacticube.destination.rhea", "textures/gui/moon_rhea.png", true));
				moons.add(new MoonEntry("iapetus", "gui.galacticube.destination.iapetus", "textures/gui/moon_iapetus.png", true));
			} else if ("uranus".equals(sid)) {
				moons.add(new MoonEntry("miranda", "gui.galacticube.destination.miranda", "textures/gui/moon_miranda.png", true));
				moons.add(new MoonEntry("ariel", "gui.galacticube.destination.ariel", "textures/gui/moon_ariel.png", true));
				moons.add(new MoonEntry("umbriel", "gui.galacticube.destination.umbriel", "textures/gui/moon_umbriel.png", true));
				moons.add(new MoonEntry("titania", "gui.galacticube.destination.titania", "textures/gui/moon_titania.png", true));
				moons.add(new MoonEntry("oberon", "gui.galacticube.destination.oberon", "textures/gui/moon_oberon.png", true));
			} else if ("neptune".equals(sid)) {
				moons.add(new MoonEntry("triton", "gui.galacticube.destination.triton", "textures/gui/moon_triton.png", true));
				moons.add(new MoonEntry("nereid", "gui.galacticube.destination.nereid", "textures/gui/moon_nereid.png", true));
			}
		}
		return moons;
	}

	private void focusOnBody(String id) {
		this.focusedBodyId = id;
		this.manualPan = false;
		this.panelScroll = 0.0;
		Body b = BODY_BY_ID.get(id);
		if (b != null) {
			setMissionTarget(b.id, b.iconTexture, b.translationKey,
					b.type == BodyType.GAS_GIANT, b.accessible);
			if (b.type == BodyType.GAS_GIANT) targetZoom = 1.65;
			else if (b.type == BodyType.BELT) targetZoom = 1.25;
			else targetZoom = 1.85;
		} else {
			clearMissionTarget();
		}
	}

	private void setMissionTarget(String id, Identifier icon, String translationKey,
								  boolean gasGiant, boolean accessible) {
		this.missionTargetId = id;
		this.missionTargetIcon = icon;
		this.missionTargetKey = translationKey;
		this.missionTargetIsGas = gasGiant;
		this.missionTargetAccessible = accessible;
	}

	private void setMissionTargetMoon(MoonEntry moon) {
		setMissionTarget(moon.id, moon.icon, moon.translationKey, false, moon.selectable);
	}

	private void clearMissionTarget() {
		this.missionTargetId = null;
		this.missionTargetIcon = null;
		this.missionTargetKey = null;
		this.missionTargetIsGas = false;
		this.missionTargetAccessible = true;
	}

	private void resetCameraView() {
		this.focusedBodyId = null;
		clearMissionTarget();
		this.manualPan = false;
		this.panelScroll = 0.0;
		if (this.client != null) {
			recomputeOrbitScale(
					this.client.getWindow().getScaledWidth(),
					this.client.getWindow().getScaledHeight());
		} else {
			targetZoom = 1.0;
			targetCamX = 0.0;
			targetCamY = 0.0;
		}
	}

	private String getTranslationKey(String id) {
		if (id == null) return "gui.galacticube.destination.unknown";
		Body b = BODY_BY_ID.get(id);
		if (b != null) return b.translationKey;
		try {
			var reg = Galacticube.api().galaxy();
			for (var obj : reg.getObjects()) {
				if (sameBodyId(obj.id().toString(), id)) return obj.translationKey();
			}
		} catch (Throwable ignored) {}
		String s = shortId(id);
		if (!s.isEmpty()) return "gui.galacticube.destination." + s;
		return "gui.galacticube.destination.unknown";
	}

	private String getCurrentBodyId() {
		MinecraftClient c = MinecraftClient.getInstance();
		if (c.world == null) return null;
		var key = c.world.getRegistryKey();
		if (key.equals(net.minecraft.world.World.OVERWORLD)) return "galacticube:earth";
		try {
			var api = Galacticube.api();
			if (api != null) {
				var dest = api.destinations().byWorld(key);
				if (dest.isPresent()) return dest.get().id().toString();
			}
		} catch (Throwable ignored) {}

		if (key.equals(GCDimensions.MOON_WORLD)) return "galacticube:moon";
		if (key.equals(GCDimensions.EARTH_ORBIT_WORLD)) return "galacticube:earth_orbit";
		if (key.equals(GCDimensions.MARS_WORLD)) return "galacticube:mars";
		if (key.equals(GCDimensions.PHOBOS_WORLD)) return "galacticube:phobos";
		if (key.equals(GCDimensions.DEIMOS_WORLD)) return "galacticube:deimos";
		if (key.equals(GCDimensions.VENUS_WORLD)) return "galacticube:venus";
		if (key.equals(GCDimensions.MERCURY_WORLD)) return "galacticube:mercury";
		if (key.equals(GCDimensions.PLUTO_WORLD)) return "galacticube:pluto";
		if (key.equals(GCDimensions.CERES_WORLD)) return "galacticube:ceres";
		if (key.equals(GCDimensions.ASTEROID_BELT_WORLD)) return "galacticube:asteroid_belt";
		return null;
	}

	private static double clamp(double v, double lo, double hi) {
		return Math.max(lo, Math.min(hi, v));
	}

	// ══════════════════════════════════════════════════════════════════════
	//  Input events
	// ══════════════════════════════════════════════════════════════════════
	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (searchBox != null && searchBox.isFocused()) {
			if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
				searchBox.setFocused(false);
				return true;
			}
			return searchBox.keyPressed(keyCode, scanCode, modifiers) || true;
		}
		if (keyCode == GLFW.GLFW_KEY_SPACE) {
			orbitsPaused = !orbitsPaused;
			return true;
		}
		if (keyCode == GLFW.GLFW_KEY_R) {
			resetCameraView();
			return true;
		}
		if (keyCode == GLFW.GLFW_KEY_L) {
			showLabels = !showLabels;
			return true;
		}
		if (keyCode == GLFW.GLFW_KEY_EQUAL || keyCode == GLFW.GLFW_KEY_KP_ADD) {
			targetZoom = clamp(targetZoom * 1.18, 0.18, 3.5);
			return true;
		}
		if (keyCode == GLFW.GLFW_KEY_MINUS || keyCode == GLFW.GLFW_KEY_KP_SUBTRACT) {
			targetZoom = clamp(targetZoom * 0.84, 0.18, 3.5);
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public boolean charTyped(char chr, int modifiers) {
		if (searchBox != null && searchBox.isFocused()) {
			return searchBox.charTyped(chr, modifiers);
		}
		return super.charTyped(chr, modifiers);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (searchBox != null && searchBox.mouseClicked(mouseX, mouseY, button)) {
			searchBox.setFocused(true);
			return true;
		} else if (searchBox != null) {
			searchBox.setFocused(false);
		}

		// Iterate in reverse so top-most HUD controls win over underlying regions
		for (int i = clickRegions.size() - 1; i >= 0; i--) {
			ClickRegion r = clickRegions.get(i);
			if (r.contains(mouseX, mouseY)) {
				r.onClick();
				return true;
			}
		}

		if (mouseX > SIDE_PANEL_W) {
			if (hoveredMoon != null) {
				// Select moon for the floating mission card (Launch button flies)
				setMissionTargetMoon(hoveredMoon);
				return true;
			}
			if (hoveredBody != null) {
				if (hoveredBody.id.equals(focusedBodyId)
						&& hoveredBody.type != BodyType.GAS_GIANT
						&& sameBodyId(missionTargetId, hoveredBody.id)) {
					// Second click on already-selected planet → launch via card UX
					if (canReachDestination(hoveredBody.id, getRocketLevel()) && hoveredBody.accessible) {
						selectDestination(hoveredBody.id);
					}
				} else {
					focusOnBody(hoveredBody.id);
				}
				return true;
			}
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
		if ((button == 0 || button == 2) && mouseX > SIDE_PANEL_W) {
			if (!draggingMap) {
				draggingMap = true;
				manualPan = true;
				dragStartX = mouseX;
				dragStartY = mouseY;
				dragStartTargetCamX = targetCamX;
				dragStartTargetCamY = targetCamY;
			}
			targetCamX = dragStartTargetCamX - (mouseX - dragStartX);
			targetCamY = dragStartTargetCamY - (mouseY - dragStartY);
			return true;
		}
		return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if (button == 0 || button == 2) draggingMap = false;
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
		if (mouseX <= SIDE_PANEL_W) {
			panelScroll = clamp(panelScroll - amount * 16.0, 0.0, panelScrollMax);
			return true;
		}
		double factor = amount > 0 ? 1.15 : 0.86;
		targetZoom = clamp(targetZoom * factor, 0.18, 3.5);
		return true;
	}

	@Override
	public boolean shouldCloseOnEsc() { return false; }

	// ══════════════════════════════════════════════════════════════════════
	//  RENDERING — Background
	// ══════════════════════════════════════════════════════════════════════
	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		// Full-screen background is drawn in renderBackground()
	}

	@Override
	public void renderBackground(DrawContext ctx) {
		int sw = this.client.getWindow().getScaledWidth();
		int sh = this.client.getWindow().getScaledHeight();

		// Deep space gradient bands
		ctx.fill(0, 0, sw, sh, 0xFF03050C);
		ctx.fill(SIDE_PANEL_W, 0, sw, sh / 3, 0x10081A38);
		ctx.fill(SIDE_PANEL_W, sh * 2 / 3, sw, sh, 0x0C140826);

		// Subtle radar grid on map area
		int gridStep = 48;
		int ox = (int) ((-camX * 0.15) % gridStep);
		int oy = (int) ((-camY * 0.15) % gridStep);
		for (int gx = SIDE_PANEL_W + (ox < 0 ? ox + gridStep : ox); gx < sw; gx += gridStep) {
			ctx.fill(gx, 0, gx + 1, sh, 0x0700AAFF);
		}
		for (int gy = (oy < 0 ? oy + gridStep : oy); gy < sh; gy += gridStep) {
			ctx.fill(SIDE_PANEL_W, gy, sw, gy + 1, 0x0700AAFF);
		}

		// Twinkling parallax stars
		for (int[] s : bgStars) {
			double parallax = s[6] == 2 ? 0.06 : 0.025;
			int sx = Math.floorMod((int) (s[0] - camX * parallax), Math.max(1, sw));
			int sy = Math.floorMod((int) (s[1] - camY * parallax), Math.max(1, sh));
			double twinkle = 0.78 + 0.22 * Math.sin(uiTick * 0.05 + s[5] * 0.01);
			int b = Math.min(255, Math.max(40, (int) (s[2] * twinkle)));
			int r, g, bl;
			switch (s[4]) {
				case 1 -> { r = (int) (b * 0.68); g = (int) (b * 0.85); bl = b; }
				case 2 -> { r = b; g = b; bl = (int) (b * 0.58); }
				case 3 -> { r = b; g = (int) (b * 0.66); bl = (int) (b * 0.36); }
				default -> { r = g = bl = b; }
			}
			ctx.fill(sx, sy, sx + s[3], sy + s[3], 0xFF000000 | (r << 16) | (g << 8) | bl);
		}
	}

	// ══════════════════════════════════════════════════════════════════════
	//  RENDERING — Main render
	// ══════════════════════════════════════════════════════════════════════
	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		this.uiTick += delta;
		if (!orbitsPaused) {
			this.animTick += delta;
		}
		this.renderBackground(ctx);

		int sw = this.client.getWindow().getScaledWidth();
		int sh = this.client.getWindow().getScaledHeight();

		hoveredBody = null;
		hoveredMoon = null;
		hoveredStarKey = null;
		hoveredHudTooltipKey = null;
		clickRegions.clear();

		// ── System map (strictly scissored to map viewport) ──
		int mapMouseX = mouseX > SIDE_PANEL_W ? mouseX : -9999;
		int mapMouseY = mouseX > SIDE_PANEL_W ? mouseY : -9999;
		int oldCenterX = centerX;
		centerX = (sw + SIDE_PANEL_W) / 2;
		ctx.enableScissor(SIDE_PANEL_W, 0, sw, sh);
		renderSystemMap(ctx, mapMouseX, mapMouseY, delta);
		ctx.disableScissor();
		centerX = oldCenterX;

		// ── Side panel (drawn over map edge cleanly) ──
		renderSidePanel(ctx, mouseX, mouseY);
		if (searchBox != null) {
			searchBox.render(ctx, mouseX, mouseY, delta);
		}

		// ── Floating mission / station card on the map (not inside the side panel) ──
		if (missionTargetId != null && "earth_orbit".equals(shortId(missionTargetId))) {
			renderFloatingStationCard(ctx, sw, sh, mouseX, mouseY);
		} else {
			renderFloatingMissionCard(ctx, sw, sh, mouseX, mouseY);
		}

		// ── Map HUD frame & top status bar ──
		renderMapHud(ctx, sw, sh, mouseX, mouseY);

		// ── Tooltips ──
		renderTooltips(ctx, mouseX, mouseY);
	}

	private void renderMapHud(DrawContext ctx, int sw, int sh, int mouseX, int mouseY) {
		// Subtle top bar over map
		ctx.fill(SIDE_PANEL_W, 0, sw, 20, 0x99030712);
		ctx.fill(SIDE_PANEL_W, 20, sw, 21, 0x3300AAFF);

		// Map title (centered in map area)
		Text mapTitle = Text.literal("\u2500\u2500 ")
				.append(Text.translatable("gui.galacticube.map.title"))
				.append(" \u2500\u2500");
		int hw = this.textRenderer.getWidth(mapTitle);
		int headerX = (sw + SIDE_PANEL_W - hw) / 2;
		ctx.drawText(this.textRenderer, mapTitle, headerX, 6, ACCENT, false);

		// Rocket tier badge (top-left of map)
		int tier = getRocketLevel();
		Text rocketBadge = Text.translatable("gui.galacticube.map.req_rocket", romanTier(tier));
		ctx.drawText(this.textRenderer, rocketBadge, SIDE_PANEL_W + 8, 6, 0xFF88DDFF, false);

		// Current location badge (top-right of map)
		String curId = getCurrentBodyId();
		if (curId != null) {
			Text hereText = Text.translatable("gui.galacticube.you_are_here",
					Text.translatable(getTranslationKey(curId)));
			int hereW = this.textRenderer.getWidth(hereText);
			if (sw - hereW - 8 > headerX + hw + 10) {
				ctx.drawText(this.textRenderer, hereText, sw - hereW - 8, 6, COLOR_HERE, false);
			}
		}

		// HUD frame lines & corner ticks
		ctx.fill(sw - 1, 0, sw, sh, 0x22005588);
		ctx.fill(SIDE_PANEL_W, sh - 1, sw, sh, 0x22005588);
		int tm = 16;
		ctx.fill(SIDE_PANEL_W, 0, SIDE_PANEL_W + tm, 1, ACCENT_DIM);
		ctx.fill(sw - tm, 0, sw, 1, ACCENT_DIM);
		ctx.fill(SIDE_PANEL_W, sh - 1, SIDE_PANEL_W + tm, sh, ACCENT_DIM);
		ctx.fill(sw - tm, sh - 1, sw, sh, ACCENT_DIM);

		// Bottom-left: last route + zoom readout
		int infoY = sh - 14;
		String zoomStr = Math.round(camZoom * 100) + "%";
		ctx.drawText(this.textRenderer, zoomStr, SIDE_PANEL_W + 8, infoY, 0x8888AACC, false);
		if (lastRouteId != null) {
			Text route = Text.translatable("gui.galacticube.last_route",
					Text.translatable(getTranslationKey(lastRouteId)));
			ctx.drawText(this.textRenderer, route, SIDE_PANEL_W + 46, infoY, 0xAA9988CC, false);
		}

		// Bottom-right: compact HUD action buttons [Aa] [⏸/▶] [⌂] [-] [+]
		int btnSize = 18;
		int gap = 3;
		int by = sh - btnSize - 6;
		int bx = sw - btnSize - 8;

		drawHudButton(ctx, bx, by, btnSize, "+", mouseX, mouseY, false, "gui.galacticube.map.zoom_in",
				() -> targetZoom = clamp(targetZoom * 1.22, 0.18, 3.5));
		bx -= (btnSize + gap);
		drawHudButton(ctx, bx, by, btnSize, "-", mouseX, mouseY, false, "gui.galacticube.map.zoom_out",
				() -> targetZoom = clamp(targetZoom * 0.80, 0.18, 3.5));
		bx -= (btnSize + gap);
		drawHudButton(ctx, bx, by, btnSize, "\u2302", mouseX, mouseY, false, "gui.galacticube.destination.reset_view",
				this::resetCameraView);
		bx -= (btnSize + gap);
		drawHudButton(ctx, bx, by, btnSize, orbitsPaused ? "\u25B6" : "\u23F8", mouseX, mouseY, orbitsPaused,
				orbitsPaused ? "gui.galacticube.map.resume" : "gui.galacticube.map.pause",
				() -> orbitsPaused = !orbitsPaused);
		bx -= (btnSize + gap);
		drawHudButton(ctx, bx, by, btnSize, "Aa", mouseX, mouseY, showLabels, "gui.galacticube.map.labels",
				() -> showLabels = !showLabels);
	}

	private void drawHudButton(DrawContext ctx, int x, int y, int size, String label,
							   int mouseX, int mouseY, boolean active, String tooltipKey, Runnable action) {
		boolean hov = mouseX >= x && mouseX <= x + size && mouseY >= y && mouseY <= y + size;
		int bg = hov ? 0xCC113355 : (active ? 0xAA0C2844 : 0xAA070E1A);
		int border = hov ? ACCENT : (active ? ACCENT_DIM : 0x44446688);
		ctx.fill(x, y, x + size, y + size, bg);
		ctx.drawBorder(x, y, size, size, border);
		int tw = this.textRenderer.getWidth(label);
		ctx.drawText(this.textRenderer, label, x + (size - tw) / 2, y + 5,
				hov || active ? TEXT_BRIGHT : TEXT_DIM, false);
		if (hov) hoveredHudTooltipKey = tooltipKey;
		clickRegions.add(new ClickRegion(x, y, size, size, action));
	}

	private void renderTooltips(DrawContext ctx, int mouseX, int mouseY) {
		if (hoveredHudTooltipKey != null) {
			ctx.drawTooltip(this.textRenderer, List.of(Text.translatable(hoveredHudTooltipKey)), mouseX, mouseY);
			return;
		}
		if (hoveredMoon != null) {
			List<Text> tt = buildDestinationTooltip(hoveredMoon.id, hoveredMoon.translationKey,
					hoveredMoon.selectable, false, true);
			ctx.drawTooltip(this.textRenderer, tt, mouseX, mouseY);
		} else if (hoveredBody != null) {
			boolean isGas = hoveredBody.type == BodyType.GAS_GIANT;
			boolean isFocused = hoveredBody.id.equals(focusedBodyId);
			List<Text> tt = buildDestinationTooltip(hoveredBody.id, hoveredBody.translationKey,
					hoveredBody.accessible, isGas, isFocused);
			ctx.drawTooltip(this.textRenderer, tt, mouseX, mouseY);
		} else if (hoveredStarKey != null) {
			ctx.drawTooltip(this.textRenderer, List.of(Text.translatable(hoveredStarKey)), mouseX, mouseY);
		}
	}

	private List<Text> buildDestinationTooltip(String id, String transKey, boolean accessible,
											   boolean isGasGiant, boolean readyToLaunch) {
		List<Text> tt = new ArrayList<>();
		tt.add(Text.translatable(transKey).formatted(Formatting.WHITE, Formatting.BOLD));

		int req = requiredRocketLevel(id);
		boolean reachable = getRocketLevel() >= req;

		if (isGasGiant) {
			tt.add(Text.translatable("gui.galacticube.gas_giant.title").formatted(Formatting.GOLD));
			tt.add(Text.translatable("gui.galacticube.map.hint_gas_giant").formatted(Formatting.AQUA));
			return tt;
		}

		if (!accessible) {
			tt.add(Text.translatable("gui.galacticube.unavailable").formatted(Formatting.DARK_GRAY));
			return tt;
		}

		tt.add(Text.translatable("gui.galacticube.map.req_rocket", romanTier(req))
				.formatted(reachable ? Formatting.GREEN : Formatting.RED));

		Optional<Destination> destOpt = findDestination(id);
		if (destOpt.isPresent()) {
			Destination d = destOpt.get();
			Double grav = d.gravityFactor();
			if (grav == null) grav = PlanetGravity.factorFor(d.worldKey());
			if (grav == null) grav = 1.0;
			tt.add(Text.translatable("gui.galacticube.map.gravity", String.format(Locale.ROOT, "%.2f", grav))
					.formatted(Formatting.GRAY));
			tt.add(Text.translatable(d.breathable()
							? "gui.galacticube.map.atmo_breathable"
							: "gui.galacticube.map.atmo_vacuum")
					.formatted(d.breathable() ? Formatting.AQUA : Formatting.YELLOW));
			addHazardTooltipLines(tt, d.environment());
		}

		if (!reachable) {
			tt.add(Text.translatable("message.galacticube.rocket_insufficient_level").formatted(Formatting.RED));
		} else {
			tt.add(Text.translatable(readyToLaunch
							? "gui.galacticube.map.hint_launch"
							: "gui.galacticube.map.hint_focus")
					.formatted(Formatting.DARK_AQUA));
		}
		return tt;
	}

	private void addHazardTooltipLines(List<Text> tt, PlanetEnvironment env) {
		if (env == null) return;
		if (env.extremeHeat()) tt.add(Text.translatable("gui.galacticube.map.hazard_heat").formatted(Formatting.GOLD));
		if (env.extremeCold()) tt.add(Text.translatable("gui.galacticube.map.hazard_cold").formatted(Formatting.BLUE));
		if (env.mildNightCold()) tt.add(Text.translatable("gui.galacticube.map.hazard_night_cold").formatted(Formatting.AQUA));
		if (env.acid()) tt.add(Text.translatable("gui.galacticube.map.hazard_acid").formatted(Formatting.GREEN));
		if (env.oceanWorld()) tt.add(Text.translatable("gui.galacticube.map.hazard_ocean").formatted(Formatting.DARK_AQUA));
	}

	// ══════════════════════════════════════════════════════════════════════
	//  RENDERING — System Map
	// ══════════════════════════════════════════════════════════════════════
	private void renderSystemMap(DrawContext ctx, int mouseX, int mouseY, float delta) {
		camX += (targetCamX - camX) * 0.14;
		camY += (targetCamY - camY) * 0.14;
		camZoom += (targetZoom - camZoom) * 0.12;

		int sunCx = (int) Math.round(centerX - camX);
		int sunCy = (int) Math.round(centerY - camY);
		int sunR = Math.max(8, Math.round(22 * mapScale * (float) camZoom));
		int sunSize = Math.max(28, Math.round(52 * mapScale * (float) camZoom));

		int starColor = 0xFFFFD700;
		String starShortKey = "gui.galacticube.system.sol_short";
		float starSize = 1.0f;
		boolean isAlphaCentauriSystem = false;
		Identifier companionSystemId = null;
		try {
			var reg = Galacticube.api().galaxy();
			var sysId = Identifier.tryParse(activeSystemId);
			if (sysId != null) {
				var system = reg.getSystem(sysId);
				if (system.isPresent()) {
					var sys = system.get();
					starColor = sys.starColorArgb();
					starSize = sys.starSize();
					starShortKey = sys.resolvedShortKey();
					sunR = Math.max(8, Math.round(22 * starSize * mapScale * (float) camZoom));
					sunSize = Math.max(28, Math.round(52 * starSize * mapScale * (float) camZoom));
					if (sys.companionSystemId() != null) {
						isAlphaCentauriSystem = true;
						companionSystemId = sys.companionSystemId();
					}
				}
			}
		} catch (Throwable ignored) {}

		boolean cluster = isAlphaCentauriCluster(activeSystemId);
		ClusterLayout layout = cluster ? clusterLayout() : null;

		// ── Draw orbits first (under stars & planets) ──
		if (cluster && layout != null) {
			for (Body b : BODIES) {
				if (b.type == BodyType.BELT || b.parentId != null || b.hostSystemId == null) continue;
				int hx = (int) Math.round(centerX + (layout.hostX(b.hostSystemId) - camX));
				int hy = (int) Math.round(centerY + (layout.hostY(b.hostSystemId) - camY));
				int r = Math.round(b.orbitIndex * layout.localStep);
				boolean hi = b.id.equals(focusedBodyId);
				drawOrbitCircle(ctx, hx, hy, r, hi ? 0x6600AAFF : 0x2088BBFF);
			}
		} else {
			// Only draw orbits that actually have a planet (avoids 92 empty rings for DeeDee)
			Set<Integer> drawnOrbits = new HashSet<>();
			for (Body b : BODIES) {
				if (b.type == BodyType.BELT || b.parentId != null) continue;
				boolean hi = b.id.equals(focusedBodyId);
				if (drawnOrbits.add(b.orbitIndex) || hi) {
					int r = Math.round(b.orbitIndex * baseOrbitStep * mapScale * (float) camZoom);
					drawOrbitCircle(ctx, sunCx, sunCy, r, hi ? 0x7700AAFF : 0x2288BBFF);
				}
			}
		}

		// ── Asteroid belt (Sol) ──
		Body beltBody = null;
		for (Body b : BODIES) {
			if (b.type == BodyType.BELT) { beltBody = b; break; }
		}
		int beltInner = 0, beltOuter = 0;
		if (beltBody != null) {
			float beltOrbit = beltBody.orbitIndex;
			beltInner = Math.round((beltOrbit - 0.45f) * baseOrbitStep * mapScale * (float) camZoom);
			beltOuter = Math.round((beltOrbit + 0.45f) * baseOrbitStep * mapScale * (float) camZoom);
			renderAsteroidBelt(ctx, mouseX, mouseY, beltInner, beltOuter, sunCx, sunCy);
		}

		// ── Draw star(s) ──
		if (cluster && isAlphaCentauriSystem && companionSystemId != null && layout != null) {
			int aCx = (int) Math.round(centerX + (0 - camX));
			int aCy = (int) Math.round(centerY + (0 - camY));
			int bCx = (int) Math.round(centerX + (layout.binarySep - camX));
			int bCy = (int) Math.round(centerY + (0 - camY));
			int pCx = (int) Math.round(centerX + (layout.binarySep * 0.5 - camX));
			int pCy = (int) Math.round(centerY + (layout.proximaY - camY));

			int companionColor = 0xFFFFA500;
			float companionStarSize = 0.9f;
			String companionShortKey = "gui.galacticube.system.alpha_centauri_b_short";
			try {
				var cs = Galacticube.api().galaxy().getSystem(companionSystemId);
				if (cs.isPresent()) {
					companionColor = cs.get().starColorArgb();
					companionStarSize = cs.get().starSize();
					companionShortKey = cs.get().resolvedShortKey();
				}
			} catch (Throwable ignored) {}
			int compR = Math.max(4, Math.round(10 * companionStarSize * mapScale * (float) camZoom));
			int aR = Math.max(4, Math.round(10 * starSize * mapScale * (float) camZoom));

			int proxColor = 0xFFFF3A2A;
			float proxSize = 0.45f;
			String proxShort = "gui.galacticube.system.proxima_short";
			try {
				var ps = Galacticube.api().galaxy().getSystem(GalacticubeMod.id("proxima"));
				if (ps.isPresent()) {
					proxColor = ps.get().starColorArgb();
					proxSize = ps.get().starSize();
					proxShort = ps.get().resolvedShortKey();
				}
			} catch (Throwable ignored) {}
			int proxR = Math.max(3, Math.round(8 * proxSize * mapScale * (float) camZoom));

			// Subtle dashed links between binary & Proxima
			drawDashedLine(ctx, aCx + aR, aCy, bCx - compR, bCy, 0x33FFFFFF, 4, 4);
			drawDashedLine(ctx, (aCx + bCx) / 2, aCy + Math.max(aR, compR), pCx, pCy - proxR, 0x26FFFFFF, 4, 4);

			drawStarSphere(ctx, aCx, aCy, aR, starColor);
			hitTestStar(mouseX, mouseY, aCx, aCy, aR + 3, "gui.galacticube.system.alpha_centauri_a_short");
			drawStarSphere(ctx, bCx, bCy, compR, companionColor);
			hitTestStar(mouseX, mouseY, bCx, bCy, compR + 3, companionShortKey);
			drawStarSphere(ctx, pCx, pCy, proxR, proxColor);
			hitTestStar(mouseX, mouseY, pCx, pCy, proxR + 3, proxShort);
		} else if (activeSystemId.equals(ID_SYSTEM_SOL)) {
			int half = sunSize / 2;
			try {
				ctx.drawTexture(SOL_TEX, sunCx - half, sunCy - half, sunSize, sunSize,
						10f, 10f, 12, 12, 32, 32);
			} catch (Exception ignored) {
				drawStarSphere(ctx, sunCx, sunCy, sunR, starColor);
			}
			hitTestStar(mouseX, mouseY, sunCx, sunCy, Math.max(half, sunR) + 2, starShortKey);
		} else {
			drawStarSphere(ctx, sunCx, sunCy, sunR, starColor);
			hitTestStar(mouseX, mouseY, sunCx, sunCy, sunR + 3, starShortKey);
		}

		// ── Compute body screen positions & route vector ──
		String currentId = getCurrentBodyId();
		Map<String, int[]> screenPos = new HashMap<>();
		double focusedWorldX = 0, focusedWorldY = 0;
		boolean hasFocusedWorld = false;
		int[] currentScreenPos = null;

		for (Body b : BODIES) {
			if (b.type == BodyType.BELT || b.parentId != null) continue;
			double[] wp = bodyWorldPos(b, layout, beltInner, beltOuter, cluster);
			if (b.id.equals(focusedBodyId)) {
				focusedWorldX = wp[0];
				focusedWorldY = wp[1];
				hasFocusedWorld = true;
			}
			int px = (int) Math.round(centerX + (wp[0] - camX));
			int py = (int) Math.round(centerY + (wp[1] - camY));
			screenPos.put(b.id, new int[]{px, py});
			if (currentId != null && sameBodyId(currentId, b.id)) {
				currentScreenPos = new int[]{px, py};
			}
		}

		// Route trajectory line from current body to focused body
		if (currentScreenPos != null && focusedBodyId != null && screenPos.containsKey(focusedBodyId)) {
			int[] fp = screenPos.get(focusedBodyId);
			if (fp[0] != currentScreenPos[0] || fp[1] != currentScreenPos[1]) {
				drawDashedLine(ctx, currentScreenPos[0], currentScreenPos[1], fp[0], fp[1], 0x8800DDFF, 5, 4);
			}
		}

		// ── Draw planets ──
		for (Body b : BODIES) {
			if (b.type == BodyType.BELT || b.parentId != null) continue;
			int[] pos = screenPos.get(b.id);
			if (pos != null) {
				renderBodyIcon(ctx, b, pos[0], pos[1], mouseX, mouseY, currentId);
			}
		}

		// Camera tracking (only while user isn't manually panning)
		if (focusedBodyId != null && hasFocusedWorld && !draggingMap && !manualPan) {
			targetCamX = focusedWorldX;
			targetCamY = focusedWorldY;
		}

		// ── Moons around focused body ──
		if (focusedBodyId != null) {
			Body fb = BODY_BY_ID.get(focusedBodyId);
			if (fb != null && fb.type != BodyType.BELT) {
				int[] fpos = screenPos.get(fb.id);
				if (fpos != null) {
					List<MoonEntry> moons = getMoonsForFocused(shortId(fb.id));
					if (!moons.isEmpty()) {
						double baseR = (fb.size * mapScale * camZoom * 0.5) + (24 * mapScale * camZoom);
						for (int i = 0; i < moons.size(); i++) {
							MoonEntry m = moons.get(i);
							double r = baseR + i * (11 * mapScale * camZoom);
							drawOrbitCircle(ctx, fpos[0], fpos[1], (int) Math.round(r), 0x2A88CCFF);
							double ang = animTick * (0.014 + i * 0.0025) + i * 1.9;
							int mx = (int) Math.round(fpos[0] + Math.cos(ang) * r);
							int my = (int) Math.round(fpos[1] + Math.sin(ang) * r);
							renderMoonIcon(ctx, m, mx, my, mouseX, mouseY, currentId);
						}
					}
				}
			}
		}

		// ── Earth's Moon is always drawn next to Earth ──
		boolean earthFocused = focusedBodyId != null && sameBodyId(focusedBodyId, "earth");
		if (!earthFocused) {
			for (Body b : BODIES) {
				if (sameBodyId(b.id, "earth")) {
					int[] epos = screenPos.get(b.id);
					if (epos != null) {
						double baseR = (b.size * mapScale * camZoom * 0.5) + (20 * mapScale * camZoom);
						drawOrbitCircle(ctx, epos[0], epos[1], (int) Math.round(baseR), 0x1E88CCFF);
						double ang = animTick * 0.018 + 0.4;
						List<MoonEntry> earthMoons = getMoonsForFocused("earth");
						if (earthMoons.isEmpty()) {
							earthMoons = List.of(new MoonEntry("moon", "gui.galacticube.destination.moon",
									"textures/gui/planet_moon.png", true));
						}
						for (int i = 0; i < earthMoons.size(); i++) {
							MoonEntry m = earthMoons.get(i);
							double a = ang + i * 1.7;
							renderMoonIcon(ctx, m,
									(int) Math.round(epos[0] + Math.cos(a) * baseR),
									(int) Math.round(epos[1] + Math.sin(a) * baseR),
									mouseX, mouseY, currentId);
						}
					}
					break;
				}
			}
		}
	}

	// ══════════════════════════════════════════════════════════════════════
	//  RENDERING — Side Panel
	// ══════════════════════════════════════════════════════════════════════
	private void renderSidePanel(DrawContext ctx, int mouseX, int mouseY) {
		int h = this.client.getWindow().getScaledHeight();

		// Panel background
		ctx.fill(0, 0, SIDE_PANEL_W, h, 0xF0040814);
		ctx.fill(0, 0, SIDE_PANEL_W, h / 3, 0x10081E3C);
		ctx.fill(SIDE_PANEL_W - 1, 0, SIDE_PANEL_W, h, 0x660088CC);
		ctx.fill(SIDE_PANEL_W, 0, SIDE_PANEL_W + 1, h, 0x22004477);

		int px = SIDE_PANEL_PAD;
		int py = SIDE_PANEL_PAD;
		int itemW = SIDE_PANEL_W - SIDE_PANEL_PAD * 2;

		// ── Header ──
		Text navLabel = Text.literal("\u2B22 ").append(Text.translatable("gui.galacticube.map.nav"));
		ctx.drawText(this.textRenderer, navLabel, px + 2, py + 1, ACCENT, false);
		py += 13;
		ctx.fill(px, py, px + itemW, py + 1, ACCENT_DIM);
		py += 5;

		// ── System selector ──
		String headerKey = "gui.galacticube.system.sol_header";
		try {
			var sysId = Identifier.tryParse(activeSystemId);
			if (sysId != null) {
				var system = Galacticube.api().galaxy().getSystem(sysId);
				if (system.isPresent()) headerKey = system.get().resolvedHeaderKey();
			}
		} catch (Throwable ignored) {}
		Text header = Text.translatable(headerKey);

		int sysH = 17;
		boolean hoverSys = mouseX >= px && mouseX <= px + itemW && mouseY >= py && mouseY <= py + sysH;
		ctx.fill(px, py, px + itemW, py + sysH, hoverSys ? 0x3300AAFF : 0x1AFFFFFF);
		ctx.drawBorder(px, py, itemW, sysH, hoverSys ? ACCENT : 0x3300AAFF);
		ctx.drawText(this.textRenderer, trimToWidth(header.getString(), itemW - 20), px + 6, py + 4, TEXT_BRIGHT, false);
		String arrow = showingSystems ? "\u25B3" : "\u25BD";
		int aw = this.textRenderer.getWidth(arrow);
		ctx.drawText(this.textRenderer, arrow, px + itemW - aw - 5, py + 4, ACCENT, false);
		clickRegions.add(new ClickRegion(px, py, itemW, sysH, () -> {
			showingSystems = !showingSystems;
			panelScroll = 0.0;
			panelScrollMax = 0;
		}));

		// Space reserved for searchBox (rendered right after renderSidePanel)
		py = SEARCH_Y + SEARCH_H + 6;
		ctx.fill(px, py - 2, px + itemW, py - 1, 0x1CFFFFFF);

		// ── Systems list (when expanded) ──
		if (showingSystems) {
			renderSystemsList(ctx, px, py, itemW, h - SIDE_PANEL_PAD, mouseX, mouseY);
			return;
		}

		Body focusedBody = focusedBodyId != null ? BODY_BY_ID.get(focusedBodyId) : null;

		// Focused body name strip (mission card itself lives on the map)
		if (focusedBody != null) {
			boolean hovFocus = mouseX >= px && mouseX <= px + itemW && mouseY >= py && mouseY <= py + 16;
			ctx.fill(px, py, px + itemW, py + 16, hovFocus ? 0x2200AAFF : 0x14000000);
			ctx.drawText(this.textRenderer, Text.translatable(focusedBody.translationKey),
					px + 4, py + 4, ACCENT, false);
			clickRegions.add(new ClickRegion(px, py, itemW, 16, () -> focusOnBody(focusedBody.id)));
			py += 18;
			ctx.fill(px, py, px + itemW, py + 1, 0x1CFFFFFF);
			py += 5;
		}

		// Reserve space for Back button at bottom when focused
		int backBtnH = focusedBody != null ? (LIST_ITEM_H + 6) : 0;
		int listTop = py;
		int listBottom = Math.max(listTop, h - SIDE_PANEL_PAD - backBtnH);
		int listH = Math.max(0, listBottom - listTop);

		// ── Planet / Moon list (scissored) ──
		String currentLoc = getCurrentBodyId();
		int rocketLevel = getRocketLevel();
		int contentY = listTop - (int) panelScroll;
		int items = 0;

		ctx.enableScissor(px, listTop, px + itemW, listBottom);
		if (focusedBody != null) {
			List<MoonEntry> moons = getMoonsForFocused(shortId(focusedBody.id));
			for (MoonEntry m : moons) {
				if (!searchQuery.isEmpty()) {
					String name = Text.translatable(m.translationKey).getString().toLowerCase(Locale.ROOT);
					if (!name.contains(searchQuery) && !m.id.toLowerCase(Locale.ROOT).contains(searchQuery)) continue;
				}
				items++;
				if (contentY + LIST_ITEM_H >= listTop && contentY <= listBottom) {
					boolean hov = mouseX >= px && mouseX <= px + itemW
							&& mouseY >= Math.max(contentY, listTop)
							&& mouseY <= Math.min(contentY + LIST_ITEM_H, listBottom);
					boolean isHere = currentLoc != null && sameBodyId(m.id, currentLoc);
					boolean isMission = missionTargetId != null && sameBodyId(m.id, missionTargetId);
					int req = requiredRocketLevel(m.id);
					boolean reachable = rocketLevel >= req;

					ctx.fill(px, contentY, px + itemW, contentY + LIST_ITEM_H,
							hov || isMission ? 0x3300AAFF : (isHere ? 0x1A00FF88 : 0x12000000));
					if (isHere) ctx.fill(px, contentY, px + 2, contentY + LIST_ITEM_H, COLOR_HERE);
					else if (isMission) ctx.fill(px, contentY, px + 2, contentY + LIST_ITEM_H, ACCENT);

					drawMiniIcon(ctx, m.icon, px + 4, contentY + 4, 11, m.selectable ? 0xFF66CCFF : 0xFF555555);
					int textCol = !m.selectable ? TEXT_DIM : (reachable ? TEXT_BRIGHT : 0xFFCC7777);
					String label = trimToWidth(Text.translatable(m.translationKey).getString(), itemW - 44);
					ctx.drawText(this.textRenderer, label, px + 19, contentY + 5, textCol, false);

					if (m.selectable && !reachable) {
						String badge = "Mk" + romanTier(req);
						int bw = this.textRenderer.getWidth(badge);
						ctx.drawText(this.textRenderer, badge, px + itemW - bw - 4, contentY + 5, COLOR_LOCKED, false);
					}

					int cy0 = Math.max(contentY, listTop);
					int cy1 = Math.min(contentY + LIST_ITEM_H, listBottom);
					if (cy1 > cy0) {
						clickRegions.add(new ClickRegion(px, cy0, itemW, cy1 - cy0, () -> setMissionTargetMoon(m)));
					}
				}
				contentY += LIST_ITEM_H + LIST_GAP;
			}
		} else {
			for (Body b : BODIES) {
				if (b.parentId != null) continue;
				if (!searchQuery.isEmpty()) {
					String name = Text.translatable(b.translationKey).getString().toLowerCase(Locale.ROOT);
					if (!name.contains(searchQuery) && !b.id.toLowerCase(Locale.ROOT).contains(searchQuery)) continue;
				}
				items++;
				if (contentY + LIST_ITEM_H >= listTop && contentY <= listBottom) {
					boolean hov = mouseX >= px && mouseX <= px + itemW
							&& mouseY >= Math.max(contentY, listTop)
							&& mouseY <= Math.min(contentY + LIST_ITEM_H, listBottom);
					boolean isHere = currentLoc != null && sameBodyId(b.id, currentLoc);
					int req = requiredRocketLevel(b.id);
					boolean reachable = b.type == BodyType.GAS_GIANT || rocketLevel >= req;

					ctx.fill(px, contentY, px + itemW, contentY + LIST_ITEM_H,
							hov ? 0x3300AAFF : (isHere ? 0x1A00FF88 : 0x12000000));
					if (isHere) ctx.fill(px, contentY, px + 2, contentY + LIST_ITEM_H, COLOR_HERE);

					drawMiniIcon(ctx, b.iconTexture, px + 4, contentY + 4, 11, getBodyDotColor(b));
					int textCol = reachable ? TEXT_BRIGHT : 0xFFCC8888;
					String label = trimToWidth(Text.translatable(b.translationKey).getString(), itemW - 48);
					ctx.drawText(this.textRenderer, label, px + 19, contentY + 5, textCol, false);

					// Right-side badge: rocket tier if locked, or moon chevron
					if (!reachable) {
						String badge = "Mk" + romanTier(req);
						int bw = this.textRenderer.getWidth(badge);
						ctx.drawText(this.textRenderer, badge, px + itemW - bw - 4, contentY + 5, COLOR_LOCKED, false);
					} else {
						int moonCount = getMoonsForFocused(shortId(b.id)).size();
						if (moonCount > 0) {
							String tag = moonCount + "\u25B8";
							int tw = this.textRenderer.getWidth(tag);
							ctx.drawText(this.textRenderer, tag, px + itemW - tw - 4, contentY + 5, TEXT_DIM, false);
						}
					}

					int cy0 = Math.max(contentY, listTop);
					int cy1 = Math.min(contentY + LIST_ITEM_H, listBottom);
					if (cy1 > cy0) {
						clickRegions.add(new ClickRegion(px, cy0, itemW, cy1 - cy0, () -> focusOnBody(b.id)));
					}
				}
				contentY += LIST_ITEM_H + LIST_GAP;
			}
		}
		ctx.disableScissor();

		int contentHeight = items * (LIST_ITEM_H + LIST_GAP);
		panelScrollMax = Math.max(0, contentHeight - listH);
		panelScroll = clamp(panelScroll, 0.0, panelScrollMax);

		if (panelScrollMax > 0 && listH > 20) {
			int sbX = SIDE_PANEL_W - 4;
			int sbH = Math.max(12, (int) ((double) listH * listH / contentHeight));
			int sbY = listTop + (int) ((double) panelScroll / panelScrollMax * (listH - sbH));
			ctx.fill(sbX, sbY, sbX + 2, sbY + sbH, 0x6600AAFF);
		}

		// Back button when focused
		if (focusedBody != null) {
			int backY = h - SIDE_PANEL_PAD - LIST_ITEM_H;
			boolean hovBack = mouseX >= px && mouseX <= px + itemW && mouseY >= backY && mouseY <= backY + LIST_ITEM_H;
			ctx.fill(px, backY, px + itemW, backY + LIST_ITEM_H, hovBack ? 0x3300AAFF : 0x18FFFFFF);
			ctx.drawBorder(px, backY, itemW, LIST_ITEM_H, hovBack ? ACCENT : 0x33FFFFFF);
			Text backText = Text.literal("\u2190 ").append(Text.translatable("gui.galacticube.back"));
			ctx.drawText(this.textRenderer, backText, px + 6, backY + 5, TEXT_BRIGHT, false);
			clickRegions.add(new ClickRegion(px, backY, itemW, LIST_ITEM_H, this::resetCameraView));
		}
	}

	/**
	 * Compact mission card over the map viewport (top-right): icon, name, tier, Launch.
	 */
	private void renderFloatingMissionCard(DrawContext ctx, int sw, int sh, int mouseX, int mouseY) {
		if (missionTargetId == null || missionTargetKey == null) return;

		int cardW = 128;
		int cardH = missionTargetIsGas ? 42 : 54;
		int x = sw - cardW - 10;
		int y = 26;

		int rocketLevel = getRocketLevel();
		int req = requiredRocketLevel(missionTargetId);
		boolean reachable = rocketLevel >= req;
		boolean canLaunch = !missionTargetIsGas && missionTargetAccessible && reachable;

		ctx.fill(x + 2, y + 2, x + cardW + 2, y + cardH + 2, 0x55000000);
		ctx.fill(x, y, x + cardW, y + cardH, 0xEE061018);
		ctx.fill(x, y, x + cardW, y + 1, ACCENT_DIM);
		ctx.drawBorder(x, y, cardW, cardH, ACCENT);

		int fallback = 0xFF66AACC;
		Body body = BODY_BY_ID.get(missionTargetId);
		if (body != null) fallback = getBodyDotColor(body);
		drawMiniIcon(ctx, missionTargetIcon, x + 6, y + 6, 14, fallback);
		String name = trimToWidth(Text.translatable(missionTargetKey).getString(), cardW - 28);
		ctx.drawText(this.textRenderer, name, x + 24, y + 6, TEXT_BRIGHT, false);

		if (missionTargetIsGas) {
			Text sub = Text.translatable("gui.galacticube.gas_giant.title");
			ctx.drawText(this.textRenderer, trimToWidth(sub.getString(), cardW - 28),
					x + 24, y + 17, 0xFFFFCC66, false);
			Text hint = Text.translatable("gui.galacticube.map.hint_gas_giant");
			ctx.drawText(this.textRenderer, trimToWidth(hint.getString(), cardW - 12),
					x + 6, y + 30, ACCENT, false);
			return;
		}

		Text reqText = Text.translatable("gui.galacticube.map.req_rocket", romanTier(req));
		ctx.drawText(this.textRenderer, reqText, x + 24, y + 17, reachable ? 0xFF66EE99 : COLOR_LOCKED, false);

		int btnX = x + 6;
		int btnY = y + 32;
		int btnW = cardW - 12;
		int btnH = 16;
		boolean hovBtn = mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH;

		int bg = canLaunch ? (hovBtn ? COLOR_LAUNCH_HOV : COLOR_LAUNCH) : 0x55442228;
		int border = canLaunch ? (hovBtn ? 0xFF66FFAA : 0xFF33BB66) : 0x77AA4455;
		ctx.fill(btnX, btnY, btnX + btnW, btnY + btnH, bg);
		ctx.drawBorder(btnX, btnY, btnW, btnH, border);

		Text btnText = canLaunch
				? Text.literal("\u25B6 ").append(Text.translatable("gui.galacticube.map.launch"))
				: (missionTargetAccessible
						? Text.translatable("gui.galacticube.map.locked", romanTier(req))
						: Text.translatable("gui.galacticube.unavailable"));
		int bw = this.textRenderer.getWidth(btnText);
		ctx.drawText(this.textRenderer, btnText, btnX + Math.max(2, (btnW - bw) / 2), btnY + 4,
				canLaunch ? 0xFFFFFFFF : 0xFFFF9999, false);

		if (canLaunch) {
			final String dest = missionTargetId;
			clickRegions.add(new ClickRegion(btnX, btnY, btnW, btnH, () -> selectDestination(dest)));
		}
	}

	/**
	 * Dedicated orbital-station card: create habitat (Station Core) + fly to Earth Orbit.
	 */
	private void renderFloatingStationCard(DrawContext ctx, int sw, int sh, int mouseX, int mouseY) {
		if (missionTargetId == null || missionTargetKey == null) return;

		final int STATION_ACCENT = 0xFF40C8E0;
		final int STATION_ACCENT_DIM = 0x8840C8E0;
		final int CREATE_BG = 0xFF0A4050;
		final int CREATE_HOV = 0xFF0E5A70;

		int cardW = 136;
		int cardH = 78;
		int x = sw - cardW - 10;
		int y = 26;

		int rocketLevel = getRocketLevel();
		int req = requiredRocketLevel(missionTargetId);
		boolean reachable = rocketLevel >= req;
		boolean canLaunch = missionTargetAccessible && reachable;

		ctx.fill(x + 2, y + 2, x + cardW + 2, y + cardH + 2, 0x55000000);
		ctx.fill(x, y, x + cardW, y + cardH, 0xEE06101A);
		ctx.fill(x, y, x + cardW, y + 1, STATION_ACCENT_DIM);
		ctx.drawBorder(x, y, cardW, cardH, STATION_ACCENT);

		drawMiniIcon(ctx, missionTargetIcon, x + 6, y + 6, 14, 0xFF40C8E0);
		String name = trimToWidth(Text.translatable(missionTargetKey).getString(), cardW - 28);
		ctx.drawText(this.textRenderer, name, x + 24, y + 5, TEXT_BRIGHT, false);
		Text hint = Text.translatable("gui.galacticube.station.card_hint");
		ctx.drawText(this.textRenderer, trimToWidth(hint.getString(), cardW - 12),
				x + 6, y + 20, 0xFF88CCD8, false);

		int btnW = cardW - 12;
		int btnH = 16;
		int btnX = x + 6;

		// Create station
		int createY = y + 34;
		boolean hovCreate = mouseX >= btnX && mouseX <= btnX + btnW
				&& mouseY >= createY && mouseY <= createY + btnH;
		ctx.fill(btnX, createY, btnX + btnW, createY + btnH, hovCreate ? CREATE_HOV : CREATE_BG);
		ctx.drawBorder(btnX, createY, btnW, btnH, hovCreate ? 0xFF66E8FF : STATION_ACCENT);
		Text createText = Text.translatable("gui.galacticube.station.create");
		int cw = this.textRenderer.getWidth(createText);
		ctx.drawText(this.textRenderer, createText, btnX + Math.max(2, (btnW - cw) / 2), createY + 4,
				0xFFE8FFFF, false);
		clickRegions.add(new ClickRegion(btnX, createY, btnW, btnH, this::requestCreateStation));

		// Fly
		int flyY = y + 54;
		boolean hovFly = mouseX >= btnX && mouseX <= btnX + btnW
				&& mouseY >= flyY && mouseY <= flyY + btnH;
		int bg = canLaunch ? (hovFly ? COLOR_LAUNCH_HOV : COLOR_LAUNCH) : 0x55442228;
		int border = canLaunch ? (hovFly ? 0xFF66FFAA : 0xFF33BB66) : 0x77AA4455;
		ctx.fill(btnX, flyY, btnX + btnW, flyY + btnH, bg);
		ctx.drawBorder(btnX, flyY, btnW, btnH, border);
		Text flyText = canLaunch
				? Text.literal("\u25B6 ").append(Text.translatable("gui.galacticube.map.launch"))
				: Text.translatable("gui.galacticube.map.locked", romanTier(req));
		int fw = this.textRenderer.getWidth(flyText);
		ctx.drawText(this.textRenderer, flyText, btnX + Math.max(2, (btnW - fw) / 2), flyY + 4,
				canLaunch ? 0xFFFFFFFF : 0xFFFF9999, false);
		if (canLaunch) {
			final String dest = missionTargetId;
			clickRegions.add(new ClickRegion(btnX, flyY, btnW, btnH, () -> selectDestination(dest)));
		}
	}

	private void requestCreateStation() {
		net.minecraft.network.PacketByteBuf buf = PacketByteBufs.create();
		ClientPlayNetworking.send(ru.galacticube.content.station.StationNetworking.CREATE_STATION, buf);
	}

	private void renderSystemsList(DrawContext ctx, int px, int listTop, int itemW, int listBottom,
								   int mouseX, int mouseY) {
		int listH = Math.max(0, listBottom - listTop);
		int contentY = listTop - (int) panelScroll;
		int items = 0;

		ctx.enableScissor(px, listTop, px + itemW, listBottom);
		try {
			var reg = Galacticube.api().galaxy();
			for (var system : reg.getSystems()) {
				if (!system.listedInNavigator()) continue;
				Text sysName = Text.translatable(system.resolvedNameKey());
				if (!searchQuery.isEmpty()
						&& !sysName.getString().toLowerCase(Locale.ROOT).contains(searchQuery)
						&& !system.id().toString().toLowerCase(Locale.ROOT).contains(searchQuery)) {
					continue;
				}
				items++;
				if (contentY + LIST_ITEM_H >= listTop && contentY <= listBottom) {
					boolean hov = mouseX >= px && mouseX <= px + itemW
							&& mouseY >= Math.max(contentY, listTop)
							&& mouseY <= Math.min(contentY + LIST_ITEM_H, listBottom);
					boolean isActive = activeSystemId.equals(system.id().toString())
							|| (isAlphaCentauriCluster(activeSystemId)
							&& system.id().toString().equals("galacticube:alpha_centauri_a"));

					ctx.fill(px, contentY, px + itemW, contentY + LIST_ITEM_H,
							hov ? 0x3300AAFF : (isActive ? 0x260088CC : 0x12000000));
					if (isActive) ctx.fill(px, contentY, px + 2, contentY + LIST_ITEM_H, ACCENT);

					// Star color indicator
					int sc = system.starColorArgb();
					ctx.fill(px + 6, contentY + 6, px + 12, contentY + 12, sc);
					ctx.drawBorder(px + 6, contentY + 6, 6, 6, 0x44FFFFFF);

					String label = trimToWidth(sysName.getString(), itemW - 24);
					ctx.drawText(this.textRenderer, label, px + 17, contentY + 5,
							isActive ? 0xFFFFD700 : TEXT_BRIGHT, false);

					int cy0 = Math.max(contentY, listTop);
					int cy1 = Math.min(contentY + LIST_ITEM_H, listBottom);
					if (cy1 > cy0) {
						final String sysIdStr = system.id().toString();
						clickRegions.add(new ClickRegion(px, cy0, itemW, cy1 - cy0, () -> {
							activeSystemId = sysIdStr;
							focusedBodyId = null;
							clearMissionTarget();
							rebuildBodiesForActiveSystem();
							showingSystems = false;
							panelScroll = 0.0;
						}));
					}
				}
				contentY += LIST_ITEM_H + LIST_GAP;
			}
		} catch (Throwable ignored) {}
		ctx.disableScissor();

		int contentHeight = items * (LIST_ITEM_H + LIST_GAP);
		panelScrollMax = Math.max(0, contentHeight - listH);
		panelScroll = clamp(panelScroll, 0.0, panelScrollMax);
		if (panelScrollMax > 0 && listH > 20) {
			int sbX = SIDE_PANEL_W - 4;
			int sbH = Math.max(12, (int) ((double) listH * listH / contentHeight));
			int sbY = listTop + (int) ((double) panelScroll / panelScrollMax * (listH - sbH));
			ctx.fill(sbX, sbY, sbX + 2, sbY + sbH, 0x6600AAFF);
		}
	}

	private String trimToWidth(String text, int maxWidth) {
		if (this.textRenderer.getWidth(text) <= maxWidth) return text;
		String ellipsis = "…";
		int ew = this.textRenderer.getWidth(ellipsis);
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < text.length(); i++) {
			sb.append(text.charAt(i));
			if (this.textRenderer.getWidth(sb.toString()) + ew > maxWidth) {
				sb.setLength(Math.max(0, sb.length() - 1));
				break;
			}
		}
		return sb.append(ellipsis).toString();
	}

	private int getBodyDotColor(Body b) {
		if (b.type == BodyType.GAS_GIANT) return 0xFFDDAA66;
		if (b.type == BodyType.BELT) return 0xFF888888;
		if (b.id.contains("mars")) return 0xFFCC5555;
		if (b.id.contains("earth")) return 0xFF4488DD;
		if (b.id.contains("venus")) return 0xFFCCBB55;
		if (b.id.contains("mercury")) return 0xFF999999;
		if (b.id.contains("pluto")) return 0xFFAABBCC;
		return 0xFF66AACC;
	}

	// ══════════════════════════════════════════════════════════════════════
	//  RENDERING — Map Elements
	// ══════════════════════════════════════════════════════════════════════
	private void drawOrbitCircle(DrawContext ctx, int cx, int cy, int r, int color) {
		if (r <= 2) return;
		// Adaptive step so large orbits stay continuous instead of sparse dots
		int steps = Math.max(48, Math.min(360, (int) (r * 1.4)));
		double inc = (Math.PI * 2.0) / steps;
		for (int i = 0; i < steps; i++) {
			double rad = i * inc;
			int x = cx + (int) Math.round(Math.cos(rad) * r);
			int y = cy + (int) Math.round(Math.sin(rad) * r);
			ctx.fill(x, y, x + 1, y + 1, color);
		}
	}

	private void drawDashedLine(DrawContext ctx, int x0, int y0, int x1, int y1, int color, int dashLen, int gapLen) {
		double dx = x1 - x0;
		double dy = y1 - y0;
		double dist = Math.hypot(dx, dy);
		if (dist < 1.0) return;
		int period = dashLen + gapLen;
		int total = (int) dist;
		for (int i = 0; i < total; i++) {
			if ((i % period) >= dashLen) continue;
			int px = (int) Math.round(x0 + dx * i / dist);
			int py = (int) Math.round(y0 + dy * i / dist);
			ctx.fill(px, py, px + 1, py + 1, color);
		}
	}

	private void hitTestStar(int mouseX, int mouseY, int cx, int cy, int hitR, String translationKey) {
		if (hoveredStarKey != null || hoveredBody != null || hoveredMoon != null) return;
		int dx = mouseX - cx;
		int dy = mouseY - cy;
		if (dx * dx + dy * dy <= hitR * hitR) {
			hoveredStarKey = translationKey;
		}
	}

	private void drawStarSphere(DrawContext ctx, int cx, int cy, int radius, int color) {
		int r = (color >> 16) & 0xFF;
		int g = (color >> 8) & 0xFF;
		int b = color & 0xFF;
		int outer = Math.max(radius, 3);
		int glowR = Math.round(outer * 1.45f);

		// Soft circular glow layers
		int layers = 5;
		for (int i = layers; i >= 1; i--) {
			float t = (float) i / layers;
			int lr = Math.max(2, Math.round(glowR * t));
			int alpha = (int) (95 * (1.0f - t * 0.78f));
			drawFilledCircle(ctx, cx, cy, lr, (alpha << 24) | (r << 16) | (g << 8) | b);
		}
		// Solid star body
		drawFilledCircle(ctx, cx, cy, outer, 0xFF000000 | (r << 16) | (g << 8) | b);
		// Bright inner core
		int coreR = Math.max(1, outer / 2);
		int wr = Math.min(255, r + 60);
		int wg = Math.min(255, g + 60);
		int wb = Math.min(255, b + 60);
		drawFilledCircle(ctx, cx, cy, coreR, 0xFF000000 | (wr << 16) | (wg << 8) | wb);
	}

	private void drawFilledCircle(DrawContext ctx, int cx, int cy, int r, int color) {
		int r2 = r * r;
		for (int dy = -r; dy <= r; dy++) {
			int dx = (int) Math.sqrt(r2 - dy * dy);
			ctx.fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
		}
	}

	private void renderAsteroidBelt(DrawContext ctx, int mouseX, int mouseY,
									int innerR, int outerR, int sunCx, int sunCy) {
		drawOrbitCircle(ctx, sunCx, sunCy, innerR, 0x16FFFFFF);
		drawOrbitCircle(ctx, sunCx, sunCy, outerR, 0x16FFFFFF);

		BELT_RANDOM.setSeed(1337L);
		double drift = animTick * 0.0007;
		for (int i = 0; i < 280; i++) {
			double theta = BELT_RANDOM.nextDouble() * Math.PI * 2.0 + drift;
			double rr = innerR + BELT_RANDOM.nextDouble() * (outerR - innerR);
			int ax = (int) (sunCx + Math.cos(theta) * rr);
			int ay = (int) (sunCy + Math.sin(theta) * rr);
			int bri = 0x65 + BELT_RANDOM.nextInt(0x55);
			int c = 0xCC000000 | (bri << 16) | (bri << 8) | bri;
			ctx.fill(ax, ay, ax + 1, ay + 1, c);
			if (BELT_RANDOM.nextDouble() < 0.06) ctx.fill(ax, ay, ax + 2, ay + 2, 0xCC7A7A7A);
		}

		if (showLabels) {
			Text label = Text.translatable("gui.galacticube.destination.asteroid_belt");
			int lw = this.textRenderer.getWidth(label);
			ctx.drawText(this.textRenderer, label, sunCx - lw / 2, sunCy - outerR - 12, 0x998899AA, false);
		}

		int dx = mouseX - sunCx, dy = mouseY - sunCy;
		double dist = Math.sqrt(dx * (double) dx + dy * (double) dy);
		if (dist >= innerR - 3 && dist <= outerR + 3) {
			for (Body b : BODIES) {
				if (b.type == BodyType.BELT) { hoveredBody = b; break; }
			}
		}
	}

	private static Identifier resolveGuiIcon(String iconPath) {
		if (iconPath == null || iconPath.isBlank()) return null;
		if (iconPath.indexOf(':') >= 0) {
			Identifier parsed = Identifier.tryParse(iconPath);
			return parsed != null ? parsed : GalacticubeMod.id(iconPath);
		}
		return GalacticubeMod.id(iconPath);
	}

	private boolean hasResource(Identifier tex) {
		if (tex == null || this.client == null) return false;
		return resourceExistsCache.computeIfAbsent(tex, id -> {
			try {
				return this.client.getResourceManager().getResource(id).isPresent();
			} catch (Exception e) {
				return false;
			}
		});
	}

	/** Scale a GUI planet/moon cube texture to {@code size}. Mars is 32×32; others are 16×16. */
	private static void drawGuiPlanetTexture(DrawContext ctx, Identifier tex, int x, int y, int size) {
		int dim = (tex != null && tex.getPath().endsWith("planet_mars.png")) ? 32 : 16;
		ctx.drawTexture(tex, x, y, size, size, 0f, 0f, dim, dim, dim, dim);
	}

	private void drawMiniIcon(DrawContext ctx, Identifier tex, int x, int y, int size, int fallbackColor) {
		if (hasResource(tex)) {
			drawGuiPlanetTexture(ctx, tex, x, y, size);
		} else {
			drawFallbackSquare(ctx, x, y, size, fallbackColor, 0xFF303846);
		}
	}

	private static void drawFallbackSquare(DrawContext ctx, int x, int y, int size, int base, int accent) {
		ctx.fill(x, y, x + size, y + size, base);
		int inset = Math.max(1, size / 4);
		ctx.fill(x + inset, y + inset, x + size - inset, y + size - inset, accent);
	}

	private void renderBodyIcon(DrawContext ctx, Body body, int x, int y, int mouseX, int mouseY, String currentId) {
		int size = Math.max(10, Math.round(body.size * mapScale * (float) camZoom));
		int half = size / 2;
		boolean hovered = mouseX >= x - half - 2 && mouseX <= x + half + 2
				&& mouseY >= y - half - 2 && mouseY <= y + half + 2;
		boolean isFocused = body.id.equals(focusedBodyId);
		boolean isHere = currentId != null && sameBodyId(currentId, body.id);
		boolean isLast = lastRouteId != null && sameBodyId(lastRouteId, body.id);
		boolean locked = body.type != BodyType.GAS_GIANT && !canReachDestination(body.id, getRocketLevel());

		if (isHere) {
			int pulse = (int) (Math.sin(uiTick * 0.14) * 1.5);
			int pad = 4 + Math.max(0, pulse);
			ctx.drawBorder(x - half - pad, y - half - pad, size + pad * 2, size + pad * 2, COLOR_HERE);
		}
		if (isLast && !isHere) {
			ctx.drawBorder(x - half - 5, y - half - 5, size + 10, size + 10, COLOR_ROUTE);
		}
		if (isFocused) {
			ctx.drawBorder(x - half - 3, y - half - 3, size + 6, size + 6, ACCENT);
		}
		if (hovered) {
			int glowR = half + 5;
			ctx.drawBorder(x - glowR, y - glowR, glowR * 2, glowR * 2, ACCENT_GLOW);
		}

		boolean rings = GasGiantRings.hasRings(body.id);
		if (rings) GasGiantRings.drawBehind(ctx, body.id, x, y, size);

		if (hasResource(body.iconTexture)) {
			drawGuiPlanetTexture(ctx, body.iconTexture, x - half, y - half, size);
		} else {
			drawFallbackSquare(ctx, x - half, y - half, size, 0xFF808080, 0xFF505050);
		}

		if (rings) GasGiantRings.drawFront(ctx, body.id, x, y, size);

		if (locked) {
			ctx.fill(x + half - 4, y - half, x + half + 1, y - half + 5, 0xDDAA2233);
		}

		if (hovered) {
			ctx.drawBorder(x - half - 2, y - half - 2, size + 4, size + 4, 0xFFFFFFFF);
			hoveredBody = body;
		}

		// Clean pill label under planet
		if (showLabels && (camZoom >= 0.55 || hovered || isFocused || isHere)) {
			Text name = Text.translatable(body.translationKey);
			int lw = this.textRenderer.getWidth(name);
			int lx = x - lw / 2;
			int ly = y + half + 4;
			int bgAlpha = (hovered || isFocused) ? 0xCC060C18 : 0x88040812;
			ctx.fill(lx - 2, ly - 1, lx + lw + 2, ly + 9, bgAlpha);
			int col = isHere ? COLOR_HERE : (hovered || isFocused ? 0xFFFFFFFF : (locked ? 0xFFBB7788 : 0xFFCCD8E8));
			ctx.drawText(this.textRenderer, name, lx, ly, col, false);
		}
	}

	private void renderMoonIcon(DrawContext ctx, MoonEntry moon, int x, int y, int mouseX, int mouseY, String currentId) {
		int size = Math.max(8, Math.round(12 * mapScale * (float) camZoom));
		int half = size / 2;
		boolean hovered = mouseX >= x - half - 2 && mouseX <= x + half + 2
				&& mouseY >= y - half - 2 && mouseY <= y + half + 2;
		boolean isHere = currentId != null && sameBodyId(currentId, moon.id);

		if (isHere) {
			ctx.drawBorder(x - half - 3, y - half - 3, size + 6, size + 6, COLOR_HERE);
		}
		if (hovered) {
			int glowR = half + 3;
			ctx.drawBorder(x - glowR, y - glowR, glowR * 2, glowR * 2, ACCENT_GLOW);
		}

		if (hasResource(moon.icon)) {
			drawGuiPlanetTexture(ctx, moon.icon, x - half, y - half, size);
		} else {
			drawFallbackSquare(ctx, x - half, y - half, size, 0xFFA0A0A0, 0xFF707070);
		}

		if (!moon.selectable) ctx.drawBorder(x - half, y - half, size, size, 0xAA555555);

		if (hovered) {
			ctx.drawBorder(x - half - 2, y - half - 2, size + 4, size + 4,
					moon.selectable ? 0xFFFFFFFF : 0xFF777777);
			hoveredMoon = moon;
		}

		if (showLabels && (camZoom >= 1.1 || hovered || isHere)) {
			Text name = Text.translatable(moon.translationKey);
			int lw = this.textRenderer.getWidth(name);
			int lx = x - lw / 2;
			int ly = y + half + 3;
			ctx.fill(lx - 2, ly - 1, lx + lw + 2, ly + 9, 0xAA040812);
			ctx.drawText(this.textRenderer, name, lx, ly, isHere ? COLOR_HERE : 0xFFB8CCE0, false);
		}
	}
}

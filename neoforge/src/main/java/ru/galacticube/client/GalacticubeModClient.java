package ru.galacticube.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import ru.galacticube.client.compat.IrisCompat;
import ru.galacticube.client.render.GCMoonRendering;
import ru.galacticube.client.render.sky.GalacticSkyRenderer;
import ru.galacticube.client.render.sky.MarsMoonSkyRenderer;
import ru.galacticube.client.render.sky.MarsVacuumSkyRenderer;
import ru.galacticube.client.render.weather.MarsDustStormClientState;
import ru.galacticube.client.render.weather.MercurySolarStormClientState;
import ru.galacticube.client.render.weather.ProximaFlareClientState;
import ru.galacticube.client.render.weather.VenusAcidRainClientState;
import ru.galacticube.content.GCBlockEntities;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.content.GCEntities;
import ru.galacticube.content.GCFluids;
import ru.galacticube.content.GCScreenHandlers;
import ru.galacticube.content.blocks.client.PlanetGlobeBlockEntityRenderer;
import ru.galacticube.content.energy.client.ChargerScreen;
import ru.galacticube.content.energy.client.CoalGeneratorScreen;
import ru.galacticube.content.energy.client.SolarPanelScreen;
import ru.galacticube.content.entities.client.AshWandererRenderer;
import ru.galacticube.content.entities.client.InferniumRenderer;
import ru.galacticube.content.entities.client.LunarBossRenderer;
import ru.galacticube.content.entities.client.LunarGuardianRenderer;
import ru.galacticube.content.entities.client.MummyRenderer;
import ru.galacticube.content.entities.client.PlumeCrawlerRenderer;
import ru.galacticube.content.entities.client.SandGolemRenderer;
import ru.galacticube.content.entities.client.SpaceWorkerRenderer;
import ru.galacticube.content.entities.client.dungeon.DungeonBossRenderer;
import ru.galacticube.content.entities.client.dungeon.DungeonGuardRenderer;
import ru.galacticube.content.oil.OilRefineryScreen;
import ru.galacticube.content.oxygen.client.OxygenDistributorScreen;
import ru.galacticube.content.oxygen.client.OxygenDomeBlockEntityRenderer;
import ru.galacticube.content.oxygen.client.OxygenDomeScreen;
import ru.galacticube.content.rocket.DestinationScreenHandler;
import ru.galacticube.content.rocket.LunarRocketLaunchNetworking;
import ru.galacticube.content.rocket.client.DestinationScreen;
import ru.galacticube.content.rocket.client.FlyingRocketRenderer;
import ru.galacticube.content.rocket.client.GalacticubeRocketModel;
import ru.galacticube.content.rocket.client.LandingModuleModel;
import ru.galacticube.content.rocket.client.LandingModuleRenderer;
import ru.galacticube.content.rocket.client.LunarRocketBlockEntityRenderer;
import ru.galacticube.content.rocket.client.LunarRocketKeyHandler;
import ru.galacticube.content.rocket.client.LunarRocketScreen;
import ru.galacticube.content.rocket.client.ParachuteCargoRenderer;
import ru.galacticube.content.rocket.client.ParachuteModel;
import ru.galacticube.content.rocket.client.ParachuteRenderer;
import ru.galacticube.content.rocket.client.RocketAscentSky;
import ru.galacticube.content.rocket.client.RocketFuelScreen;
import ru.galacticube.content.ship.client.ShipConstructorScreen;
import ru.galacticube.content.vehicle.client.PlanetaryRoverModel;
import ru.galacticube.content.vehicle.client.PlanetaryRoverRenderer;
import ru.galacticube.forge.ForgeNetwork;
import ru.galacticube.forge.client.ForgeDimensionRendering;
import ru.galacticube.gameplay.weather.MarsDustStormManager;
import ru.galacticube.gameplay.weather.MercurySolarStormManager;
import ru.galacticube.gameplay.weather.ProximaFlareManager;
import ru.galacticube.gameplay.weather.VenusAcidRainManager;

public class GalacticubeModClient {
	public static void initForge(IEventBus modBus) {
		GCMoonRendering.register();

		modBus.addListener(GalacticubeModClient::onClientSetup);
		modBus.addListener(GalacticubeModClient::onRegisterLayers);
		modBus.addListener(GalacticubeModClient::onRegisterRenderers);
		modBus.addListener((RegisterDimensionSpecialEffectsEvent e) -> ForgeDimensionRendering.onRegisterDimensionEffects(e));

		LunarRocketKeyHandler.register();
		VehicleCameraHandler.register();

		// S2C packet receivers
		ForgeNetwork.registerS2C(LunarRocketLaunchNetworking.FLIGHT_SYNC, (client, buf) -> {
			BlockPos pos = buf.readBlockPos();
			int flightTicks = buf.readInt();
			FlyingRocketRenderer.setFlightState(pos, flightTicks);
		});
		ForgeNetwork.registerS2C(LunarRocketLaunchNetworking.OPEN_DESTINATION_SCREEN, (client, buf) -> {
			BlockPos pos = buf.readBlockPos();
			int rocketLevel = buf.readInt();
			if (client.player == null) return;
			HandledScreen<?> screen = new DestinationScreen(
					new DestinationScreenHandler(0, client.player.getInventory(), pos, rocketLevel),
					client.player.getInventory(),
					Text.translatable("gui.galacticube.destination.title")
			);
			client.setScreen(screen);
		});
		ForgeNetwork.registerS2C(ProximaFlareManager.FLARE_SYNC, (client, buf) -> {
			float intensity = buf.readFloat();
			boolean warning = buf.readBoolean();
			float warnProg = buf.readFloat();
			float visual = buf.readFloat();
			ProximaFlareClientState.set(intensity, warning, warnProg, visual);
		});
		ForgeNetwork.registerS2C(MarsDustStormManager.STORM_SYNC, (client, buf) -> {
			float intensity = buf.readFloat();
			MarsDustStormClientState.setIntensity(intensity);
		});
		ForgeNetwork.registerS2C(MercurySolarStormManager.STORM_SYNC, (client, buf) -> {
			float intensity = buf.readFloat();
			boolean warning = buf.readBoolean();
			float warnProg = buf.readFloat();
			float visual = buf.readFloat();
			MercurySolarStormClientState.set(intensity, warning, warnProg, visual);
		});
		ForgeNetwork.registerS2C(VenusAcidRainManager.RAIN_SYNC, (client, buf) -> {
			float intensity = buf.readFloat();
			VenusAcidRainClientState.setIntensity(intensity);
		});

		// HUD overlay
		MinecraftForge.EVENT_BUS.addListener((RenderGuiOverlayEvent.Post event) -> {
			if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()) return;
			var context = event.getGuiGraphics();
			float tickDelta = event.getPartialTick();
			RocketAscentSky.renderShaderBypassOverlay(context, tickDelta);
			OxygenEnergyHud.render(context, tickDelta);
			RocketCountdownHud.render(context, tickDelta);
			EnceladusEasterEggHud.render(context, tickDelta);
			MercurySolarStormHud.render(context, tickDelta);
			MarsDustStormHud.render(context, tickDelta);
			ProximaFlareHud.render(context, tickDelta);
		});

		// Client tick
		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
			if (event.phase != TickEvent.Phase.END) return;
			MinecraftClient client = MinecraftClient.getInstance();
			if (client == null) return;
			FlyingRocketRenderer.tick();
			EnceladusEasterEggHud.tick();
			SpaceBackgroundRenderer.tick();
			ClientPlanetGravity.tick(client);
			GalacticubeAmbientSounds.tick(client);
			if (client.world != null && !client.isPaused()
					&& client.world.getRegistryKey().equals(GCDimensions.PROXIMA_D_WORLD)) {
				client.world.setTimeOfDay(client.world.getTimeOfDay() + 3);
			}
			if (client.currentScreen instanceof TitleScreen && !(client.currentScreen instanceof CustomTitleScreen)) {
				client.setScreen(new CustomTitleScreen());
			}
		});

		// Screen background & TitleScreen replacement
		MinecraftForge.EVENT_BUS.addListener((ScreenEvent.Render.Pre event) -> {
			MinecraftClient client = MinecraftClient.getInstance();
			if (client != null && client.world != null) return;
			Screen screen = event.getScreen();
			boolean bright = screen instanceof CustomTitleScreen || screen instanceof GalacticubeSplashScreen;
			SpaceBackgroundRenderer.render(event.getGuiGraphics(), screen.width, screen.height, !bright);
		});
		MinecraftForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event) -> {
			if (event.getScreen() instanceof TitleScreen && !(event.getScreen() instanceof CustomTitleScreen)) {
				MinecraftClient client = MinecraftClient.getInstance();
				if (client != null) client.setScreen(new CustomTitleScreen());
			}
		});

		// World render stages (flying rocket + Oculus/Iris celestials)
		MinecraftForge.EVENT_BUS.addListener((RenderLevelStageEvent event) -> {
			MinecraftClient client = MinecraftClient.getInstance();
			if (client == null) return;
			if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
				MatrixStack matrices = event.getPoseStack();
				var consumers = client.getBufferBuilders().getEntityVertexConsumers();
				matrices.push();
				FlyingRocketRenderer.render(matrices, consumers, event.getPartialTick());
				matrices.pop();
			} else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
				RocketAscentSky.renderIrisAscentSky3D(
						event.getCamera(), event.getProjectionMatrix(), event.getPartialTick());
				if (IrisCompat.isShaderPackInUse() && FlyingRocketRenderer.isFlying()) {
					var immediate = client.getBufferBuilders().getEntityVertexConsumers();
					FlyingRocketRenderer.render(event.getPoseStack(), immediate, event.getPartialTick());
					immediate.draw();
				}
				GalacticSkyRenderer.renderIrisCelestials(
						event.getCamera(), event.getProjectionMatrix(), event.getPartialTick());
				MarsVacuumSkyRenderer.renderIrisMoons(
						event.getCamera(), event.getProjectionMatrix(), event.getPartialTick());
				MarsMoonSkyRenderer.renderIrisSibling(
						event.getCamera(), event.getProjectionMatrix(), event.getPartialTick());
			}
		});
	}

	@SuppressWarnings("deprecation")
	private static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			RenderLayers.setRenderLayer(GCBlocks.MARTIAN_SHRUB, RenderLayer.getCutout());
			RenderLayers.setRenderLayer(GCBlocks.SPACE_GLASS, RenderLayer.getTranslucent());
			RenderLayers.setRenderLayer(GCBlocks.SPACE_GLASS_PANE, RenderLayer.getTranslucent());
			RenderLayers.setRenderLayer(GCBlocks.ENCELADUS_PLUME, RenderLayer.getTranslucent());
			RenderLayers.setRenderLayer(GCBlocks.SOLAR_PANEL, RenderLayer.getCutout());
			RenderLayers.setRenderLayer(GCBlocks.ENERGY_CABLE, RenderLayer.getCutout());
			RenderLayers.setRenderLayer(GCBlocks.OXYGEN_DOME, RenderLayer.getTranslucent());
			RenderLayers.setRenderLayer(GCFluids.STILL_METHANE, RenderLayer.getTranslucent());
			RenderLayers.setRenderLayer(GCFluids.FLOWING_METHANE, RenderLayer.getTranslucent());
			RenderLayers.setRenderLayer(GCFluids.STILL_CRUDE_OIL, RenderLayer.getSolid());
			RenderLayers.setRenderLayer(GCFluids.FLOWING_CRUDE_OIL, RenderLayer.getSolid());

			HandledScreens.register(GCScreenHandlers.LUNAR_ROCKET, LunarRocketScreen::new);
			HandledScreens.register(GCScreenHandlers.DESTINATION_SELECT, DestinationScreen::new);
			HandledScreens.register(GCScreenHandlers.SHIP_CONSTRUCTOR, ShipConstructorScreen::new);
			HandledScreens.register(GCScreenHandlers.OIL_REFINERY, OilRefineryScreen::new);
			HandledScreens.register(GCScreenHandlers.ROCKET_FUEL, RocketFuelScreen::new);
			HandledScreens.register(GCScreenHandlers.COAL_GENERATOR, CoalGeneratorScreen::new);
			HandledScreens.register(GCScreenHandlers.CHARGER, ChargerScreen::new);
			HandledScreens.register(GCScreenHandlers.SOLAR_PANEL, SolarPanelScreen::new);
			HandledScreens.register(GCScreenHandlers.OXYGEN_DISTRIBUTOR, OxygenDistributorScreen::new);
			HandledScreens.register(GCScreenHandlers.OXYGEN_DOME, OxygenDomeScreen::new);
			ru.galacticube.content.items.MissionLogItem.CLIENT_OPEN = ru.galacticube.client.MissionLogClient::open;
		});
	}

	private static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(GalacticubeRocketModel.TIER_1, GalacticubeRocketModel::getTier1TexturedModelData);
		event.registerLayerDefinition(GalacticubeRocketModel.TIER_2, GalacticubeRocketModel::getTier2TexturedModelData);
		event.registerLayerDefinition(GalacticubeRocketModel.TIER_3, GalacticubeRocketModel::getTier3TexturedModelData);
		event.registerLayerDefinition(GalacticubeRocketModel.TIER_4, GalacticubeRocketModel::getTier4TexturedModelData);
		event.registerLayerDefinition(LandingModuleModel.LAYER, LandingModuleModel::getTexturedModelData);
		event.registerLayerDefinition(ParachuteModel.LAYER, ParachuteModel::getTexturedModelData);
		event.registerLayerDefinition(PlanetaryRoverModel.LAYER, PlanetaryRoverModel::getTexturedModelData);
		event.registerLayerDefinition(
				ru.galacticube.content.vehicle.client.RoverCargoTrailerModel.LAYER,
				ru.galacticube.content.vehicle.client.RoverCargoTrailerModel::getTexturedModelData);
	}

	private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(GCBlockEntities.LUNAR_ROCKET, LunarRocketBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(GCBlockEntities.OXYGEN_DOME, OxygenDomeBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(GCBlockEntities.PLANET_GLOBE, PlanetGlobeBlockEntityRenderer::new);

		event.registerEntityRenderer(GCEntities.LUNAR_GUARDIAN, LunarGuardianRenderer::new);
		event.registerEntityRenderer(GCEntities.LUNAR_BOSS, LunarBossRenderer::new);
		event.registerEntityRenderer(GCEntities.SPACE_WORKER, SpaceWorkerRenderer::new);
		event.registerEntityRenderer(GCEntities.SAND_GOLEM, SandGolemRenderer::new);
		event.registerEntityRenderer(GCEntities.MUMMY, MummyRenderer::new);
		event.registerEntityRenderer(GCEntities.INFERNIUM, InferniumRenderer::new);
		event.registerEntityRenderer(GCEntities.ASH_WANDERER, AshWandererRenderer::new);
		event.registerEntityRenderer(GCEntities.CRATER_WIGHT, ru.galacticube.content.entities.client.CraterWightRenderer::new);
		event.registerEntityRenderer(GCEntities.DUST_STALKER, ru.galacticube.content.entities.client.DustStalkerRenderer::new);
		event.registerEntityRenderer(GCEntities.LUNAR_HOPPER, ru.galacticube.content.entities.client.LunarHopperRenderer::new);
		event.registerEntityRenderer(GCEntities.SELENITE_BEETLE, ru.galacticube.content.entities.client.SeleniteBeetleRenderer::new);
		event.registerEntityRenderer(GCEntities.DUST_HARE, ru.galacticube.content.entities.client.DustHareRenderer::new);
		event.registerEntityRenderer(GCEntities.OCHRE_SKINK, ru.galacticube.content.entities.client.OchreSkinkRenderer::new);
		event.registerEntityRenderer(GCEntities.LUNAR_GRAZER, ru.galacticube.content.entities.client.LunarGrazerRenderer::new);
		event.registerEntityRenderer(GCEntities.MARS_GRAZER, ru.galacticube.content.entities.client.MarsGrazerRenderer::new);

		event.registerEntityRenderer(GCEntities.SOLAR_WARDEN, ctx -> new DungeonBossRenderer(ctx, "solar_warden", 1.5f));
		event.registerEntityRenderer(GCEntities.SULFUR_COLOSSUS, ctx -> new DungeonBossRenderer(ctx, "sulfur_colossus", 1.6f));
		event.registerEntityRenderer(GCEntities.CRYOMANCER, ctx -> new DungeonBossRenderer(ctx, "cryomancer", 1.4f));
		event.registerEntityRenderer(GCEntities.MAGNETAR, ctx -> new DungeonBossRenderer(ctx, "magnetar", 1.5f));
		event.registerEntityRenderer(GCEntities.ANCIENT_KEEPER, ctx -> new DungeonBossRenderer(ctx, "ancient_keeper", 1.4f));
		event.registerEntityRenderer(GCEntities.GEYSER_ELEMENTAL, ctx -> new DungeonBossRenderer(ctx, "geyser_elemental", 1.4f));
		event.registerEntityRenderer(GCEntities.METHANE_LEVIATHAN, ctx -> new DungeonBossRenderer(ctx, "methane_leviathan", 1.7f));

		event.registerEntityRenderer(GCEntities.CRYSTAL_DRONE, ctx -> new DungeonGuardRenderer(ctx, "crystal_drone"));
		event.registerEntityRenderer(GCEntities.SULFUR_SLIME, ctx -> new DungeonGuardRenderer(ctx, "sulfur_slime"));
		event.registerEntityRenderer(GCEntities.ICE_PHANTOM, ctx -> new DungeonGuardRenderer(ctx, "ice_phantom"));
		event.registerEntityRenderer(GCEntities.MAGNETIC_GOLEM, ctx -> new DungeonGuardRenderer(ctx, "magnetic_golem"));
		event.registerEntityRenderer(GCEntities.BONE_GUARD, ctx -> new DungeonGuardRenderer(ctx, "bone_guard"));
		event.registerEntityRenderer(GCEntities.ICE_PARASITE, ctx -> new DungeonGuardRenderer(ctx, "ice_parasite"));
		event.registerEntityRenderer(GCEntities.PLUME_CRAWLER, PlumeCrawlerRenderer::new);
		event.registerEntityRenderer(GCEntities.FOG_WANDERER, ctx -> new DungeonGuardRenderer(ctx, "fog_wanderer"));

		event.registerEntityRenderer(GCEntities.TECTONIC_TITAN, ctx -> new DungeonBossRenderer(ctx, "tectonic_titan", 1.5f));
		event.registerEntityRenderer(GCEntities.LUMINESCENT, ctx -> new DungeonBossRenderer(ctx, "luminescent", 1.4f));
		event.registerEntityRenderer(GCEntities.CRYOGEN, ctx -> new DungeonBossRenderer(ctx, "cryogen", 1.6f));
		event.registerEntityRenderer(GCEntities.HEART_KEEPER, ctx -> new DungeonBossRenderer(ctx, "heart_keeper", 1.5f));
		event.registerEntityRenderer(GCEntities.ETERNAL_GLOOM, ctx -> new DungeonBossRenderer(ctx, "eternal_gloom", 1.8f));

		event.registerEntityRenderer(GCEntities.SHARD_WRAITH, ctx -> new DungeonGuardRenderer(ctx, "shard_wraith"));
		event.registerEntityRenderer(GCEntities.FROST_SENTINEL, ctx -> new DungeonGuardRenderer(ctx, "frost_sentinel"));
		event.registerEntityRenderer(GCEntities.NITROGEN_PHANTOM, ctx -> new DungeonGuardRenderer(ctx, "nitrogen_phantom"));
		event.registerEntityRenderer(GCEntities.SHADOW_DRIFTER, ctx -> new DungeonGuardRenderer(ctx, "shadow_drifter"));
		event.registerEntityRenderer(GCEntities.VOID_PARASITE, ctx -> new DungeonGuardRenderer(ctx, "void_parasite"));

		event.registerEntityRenderer(GCEntities.DUST_TITAN, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/dust_titan", 1.6f));
		event.registerEntityRenderer(GCEntities.ACID_LEVIATHAN, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/acid_leviathan", 1.8f));
		event.registerEntityRenderer(GCEntities.DUST_DRONE, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/dust_drone"));
		event.registerEntityRenderer(GCEntities.PRESSURE_WARDEN, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/pressure_warden"));

		event.registerEntityRenderer(GCEntities.ICE_COLOSSUS, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/ice_colossus", 1.5f));
		event.registerEntityRenderer(GCEntities.PRIMORDIAL_WARDEN, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/primordial_warden", 1.6f));
		event.registerEntityRenderer(GCEntities.ATMOSPHERIC_LEVIATHAN, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/atmospheric_leviathan", 1.5f));
		event.registerEntityRenderer(GCEntities.ABYSSAL_HORROR, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/abyssal_horror", 1.6f));
		event.registerEntityRenderer(GCEntities.SNOW_WRAITH, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/snow_wraith"));
		event.registerEntityRenderer(GCEntities.STONE_SENTINEL, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/stone_sentinel"));
		event.registerEntityRenderer(GCEntities.GAS_SPIRIT, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/gas_spirit"));
		event.registerEntityRenderer(GCEntities.VOID_WARDEN, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/void_warden"));

		event.registerEntityRenderer(GCEntities.ASTEROID_GOLEM, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/asteroid_golem", 1.5f));
		event.registerEntityRenderer(GCEntities.METEORITE_LEVIATHAN, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/meteorite_leviathan", 2.0f));
		event.registerEntityRenderer(GCEntities.ROCK_DRONE, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/rock_drone"));
		event.registerEntityRenderer(GCEntities.SPACE_PIRATE, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/space_pirate"));

		event.registerEntityRenderer(GCEntities.STELLAR_DEVASTATOR, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/stellar_devastator", 1.7f));
		event.registerEntityRenderer(GCEntities.ABYSSAL_KRAKEN, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/abyssal_kraken", 1.9f));
		event.registerEntityRenderer(GCEntities.ALIEN_DRONE, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/alien_drone"));
		event.registerEntityRenderer(GCEntities.WATER_SPIRIT, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/water_spirit"));

		event.registerEntityRenderer(GCEntities.ROCKET_HITBOX, EmptyEntityRenderer::new);
		event.registerEntityRenderer(GCEntities.LANDING_MODULE, LandingModuleRenderer::new);
		event.registerEntityRenderer(GCEntities.PARACHUTE, ParachuteRenderer::new);
		event.registerEntityRenderer(GCEntities.PARACHUTE_CARGO, ParachuteCargoRenderer::new);
		event.registerEntityRenderer(GCEntities.PLANETARY_ROVER, PlanetaryRoverRenderer::new);
		event.registerEntityRenderer(GCEntities.ROVER_CARGO_TRAILER,
				ru.galacticube.content.vehicle.client.RoverCargoTrailerRenderer::new);
	}
}

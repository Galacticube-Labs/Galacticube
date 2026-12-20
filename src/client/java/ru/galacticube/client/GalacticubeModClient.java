package ru.galacticube.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.block.Block;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import ru.galacticube.content.GCBlockEntities;
import ru.galacticube.content.GCBlocks;
import ru.galacticube.content.GCEntities;
import ru.galacticube.content.GCScreenHandlers;
import ru.galacticube.content.rocket.client.GalacticubeRocketModel;
import ru.galacticube.content.rocket.client.RocketRenderHelper;
import ru.galacticube.content.entities.client.LunarBossRenderer;
import ru.galacticube.content.entities.client.LunarGuardianRenderer;
import ru.galacticube.content.entities.client.AshWandererRenderer;
import ru.galacticube.content.entities.client.InferniumRenderer;
import ru.galacticube.content.entities.client.MummyRenderer;
import ru.galacticube.content.entities.client.SandGolemRenderer;
import ru.galacticube.content.entities.client.SpaceWorkerRenderer;
import ru.galacticube.content.entities.client.dungeon.DungeonBossRenderer;
import ru.galacticube.content.entities.client.dungeon.DungeonGuardRenderer;
import ru.galacticube.content.rocket.client.LunarRocketBlockEntityRenderer;
import ru.galacticube.content.rocket.client.LunarRocketScreen;
import ru.galacticube.content.rocket.client.LunarRocketKeyHandler;
import ru.galacticube.client.render.GCMoonRendering;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import ru.galacticube.content.ship.client.ShipConstructorScreen;
import ru.galacticube.gameplay.weather.MarsDustStormManager;
import ru.galacticube.gameplay.weather.MercurySolarStormManager;
import ru.galacticube.gameplay.weather.VenusAcidRainManager;
import ru.galacticube.client.render.weather.MarsDustStormClientState;
import ru.galacticube.client.render.weather.MercurySolarStormClientState;
import ru.galacticube.client.render.weather.VenusAcidRainClientState;

public class GalacticubeModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.MARTIAN_SHRUB, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.SPACE_GLASS, RenderLayer.getTranslucent());
		BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.SPACE_GLASS_PANE, RenderLayer.getTranslucent());
		BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.ENCELADUS_PLUME, RenderLayer.getTranslucent());
		BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.SOLAR_PANEL, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.ENERGY_CABLE, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(GCBlocks.OXYGEN_DOME, RenderLayer.getTranslucent());
		// Liquid methane — reuse water sprites, yellow hydrocarbon tint
		net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry.INSTANCE.register(
				ru.galacticube.content.GCFluids.STILL_METHANE,
				ru.galacticube.content.GCFluids.FLOWING_METHANE,
				new net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler(
						new net.minecraft.util.Identifier("minecraft", "block/water_still"),
						new net.minecraft.util.Identifier("minecraft", "block/water_flow"),
						0xE6C83A));
		BlockRenderLayerMap.INSTANCE.putFluids(RenderLayer.getTranslucent(),
				ru.galacticube.content.GCFluids.STILL_METHANE,
				ru.galacticube.content.GCFluids.FLOWING_METHANE);
		// Crude oil — fully opaque custom sprites (solid layer, no see-through)
		net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry.INSTANCE.register(
				ru.galacticube.content.GCFluids.STILL_CRUDE_OIL,
				ru.galacticube.content.GCFluids.FLOWING_CRUDE_OIL,
				new net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler(
						new net.minecraft.util.Identifier("galacticube", "block/crude_oil_still"),
						new net.minecraft.util.Identifier("galacticube", "block/crude_oil_flow"),
						0xFFFFFF));
		BlockRenderLayerMap.INSTANCE.putFluids(RenderLayer.getSolid(),
				ru.galacticube.content.GCFluids.STILL_CRUDE_OIL,
				ru.galacticube.content.GCFluids.FLOWING_CRUDE_OIL);

		HandledScreens.register(GCScreenHandlers.LUNAR_ROCKET, LunarRocketScreen::new);
		HandledScreens.register(GCScreenHandlers.DESTINATION_SELECT, ru.galacticube.content.rocket.client.DestinationScreen::new);
		HandledScreens.register(GCScreenHandlers.SHIP_CONSTRUCTOR, ShipConstructorScreen::new);
		HandledScreens.register(GCScreenHandlers.OIL_REFINERY, ru.galacticube.content.oil.OilRefineryScreen::new);
		HandledScreens.register(GCScreenHandlers.ROCKET_FUEL, ru.galacticube.content.rocket.client.RocketFuelScreen::new);
		HandledScreens.register(GCScreenHandlers.COAL_GENERATOR, ru.galacticube.content.energy.client.CoalGeneratorScreen::new);
		HandledScreens.register(GCScreenHandlers.CHARGER, ru.galacticube.content.energy.client.ChargerScreen::new);
		HandledScreens.register(GCScreenHandlers.SOLAR_PANEL, ru.galacticube.content.energy.client.SolarPanelScreen::new);
		HandledScreens.register(GCScreenHandlers.OXYGEN_DISTRIBUTOR, ru.galacticube.content.oxygen.client.OxygenDistributorScreen::new);
		HandledScreens.register(GCScreenHandlers.OXYGEN_DOME, ru.galacticube.content.oxygen.client.OxygenDomeScreen::new);
		BlockEntityRendererFactories.register(GCBlockEntities.LUNAR_ROCKET, LunarRocketBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(GCBlockEntities.OXYGEN_DOME, ru.galacticube.content.oxygen.client.OxygenDomeBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(GCBlockEntities.PLANET_GLOBE,
				ru.galacticube.content.blocks.client.PlanetGlobeBlockEntityRenderer::new);
		registerGlobeItemRenderers();

		EntityModelLayerRegistry.registerModelLayer(GalacticubeRocketModel.TIER_1, GalacticubeRocketModel::getTier1TexturedModelData);
		EntityModelLayerRegistry.registerModelLayer(GalacticubeRocketModel.TIER_2, GalacticubeRocketModel::getTier2TexturedModelData);
		EntityModelLayerRegistry.registerModelLayer(GalacticubeRocketModel.TIER_3, GalacticubeRocketModel::getTier3TexturedModelData);
		EntityModelLayerRegistry.registerModelLayer(GalacticubeRocketModel.TIER_4, GalacticubeRocketModel::getTier4TexturedModelData);

		BuiltinItemRendererRegistry.INSTANCE.register(GCBlocks.LUNAR_ROCKET.asItem(),
				(stack, mode, matrices, vertices, light, overlay) -> RocketRenderHelper.renderItem(1, matrices, vertices, light, overlay));
		BuiltinItemRendererRegistry.INSTANCE.register(GCBlocks.LUNAR_ROCKET_LEVEL_2.asItem(),
				(stack, mode, matrices, vertices, light, overlay) -> RocketRenderHelper.renderItem(2, matrices, vertices, light, overlay));
		BuiltinItemRendererRegistry.INSTANCE.register(GCBlocks.LUNAR_ROCKET_LEVEL_3.asItem(),
				(stack, mode, matrices, vertices, light, overlay) -> RocketRenderHelper.renderItem(3, matrices, vertices, light, overlay));
		BuiltinItemRendererRegistry.INSTANCE.register(GCBlocks.LUNAR_ROCKET_LEVEL_4.asItem(),
				(stack, mode, matrices, vertices, light, overlay) -> RocketRenderHelper.renderItem(4, matrices, vertices, light, overlay));

		// Register entity renderers
		EntityRendererRegistry.register(GCEntities.LUNAR_GUARDIAN, LunarGuardianRenderer::new);
		EntityRendererRegistry.register(GCEntities.LUNAR_BOSS, LunarBossRenderer::new);
		EntityRendererRegistry.register(GCEntities.SPACE_WORKER, SpaceWorkerRenderer::new);
		EntityRendererRegistry.register(GCEntities.SAND_GOLEM, SandGolemRenderer::new);
		EntityRendererRegistry.register(GCEntities.MUMMY, MummyRenderer::new);
		EntityRendererRegistry.register(GCEntities.INFERNIUM, InferniumRenderer::new);
		EntityRendererRegistry.register(GCEntities.ASH_WANDERER, AshWandererRenderer::new);
		EntityRendererRegistry.register(GCEntities.CRATER_WIGHT, ru.galacticube.content.entities.client.CraterWightRenderer::new);
		EntityRendererRegistry.register(GCEntities.DUST_STALKER, ru.galacticube.content.entities.client.DustStalkerRenderer::new);
		EntityRendererRegistry.register(GCEntities.LUNAR_HOPPER, ru.galacticube.content.entities.client.LunarHopperRenderer::new);
		EntityRendererRegistry.register(GCEntities.SELENITE_BEETLE, ru.galacticube.content.entities.client.SeleniteBeetleRenderer::new);
		EntityRendererRegistry.register(GCEntities.DUST_HARE, ru.galacticube.content.entities.client.DustHareRenderer::new);
		EntityRendererRegistry.register(GCEntities.OCHRE_SKINK, ru.galacticube.content.entities.client.OchreSkinkRenderer::new);
		EntityRendererRegistry.register(GCEntities.LUNAR_GRAZER, ru.galacticube.content.entities.client.LunarGrazerRenderer::new);
		EntityRendererRegistry.register(GCEntities.MARS_GRAZER, ru.galacticube.content.entities.client.MarsGrazerRenderer::new);
		ru.galacticube.content.items.MissionLogItem.CLIENT_OPEN = ru.galacticube.client.MissionLogClient::open;
		// Dungeon bosses (use raw type cast since all use InferniumModel)
		EntityRendererRegistry.register(GCEntities.SOLAR_WARDEN, ctx -> new DungeonBossRenderer(ctx, "solar_warden", 1.5f));
		EntityRendererRegistry.register(GCEntities.SULFUR_COLOSSUS, ctx -> new DungeonBossRenderer(ctx, "sulfur_colossus", 1.6f));
		EntityRendererRegistry.register(GCEntities.CRYOMANCER, ctx -> new DungeonBossRenderer(ctx, "cryomancer", 1.4f));
		EntityRendererRegistry.register(GCEntities.MAGNETAR, ctx -> new DungeonBossRenderer(ctx, "magnetar", 1.5f));
		EntityRendererRegistry.register(GCEntities.ANCIENT_KEEPER, ctx -> new DungeonBossRenderer(ctx, "ancient_keeper", 1.4f));
		EntityRendererRegistry.register(GCEntities.GEYSER_ELEMENTAL, ctx -> new DungeonBossRenderer(ctx, "geyser_elemental", 1.4f));
		EntityRendererRegistry.register(GCEntities.METHANE_LEVIATHAN, ctx -> new DungeonBossRenderer(ctx, "methane_leviathan", 1.7f));
		// Dungeon guards (use zombie model)
		EntityRendererRegistry.register(GCEntities.CRYSTAL_DRONE, ctx -> new DungeonGuardRenderer(ctx, "crystal_drone"));
		EntityRendererRegistry.register(GCEntities.SULFUR_SLIME, ctx -> new DungeonGuardRenderer(ctx, "sulfur_slime"));
		EntityRendererRegistry.register(GCEntities.ICE_PHANTOM, ctx -> new DungeonGuardRenderer(ctx, "ice_phantom"));
		EntityRendererRegistry.register(GCEntities.MAGNETIC_GOLEM, ctx -> new DungeonGuardRenderer(ctx, "magnetic_golem"));
		EntityRendererRegistry.register(GCEntities.BONE_GUARD, ctx -> new DungeonGuardRenderer(ctx, "bone_guard"));
		EntityRendererRegistry.register(GCEntities.ICE_PARASITE, ctx -> new DungeonGuardRenderer(ctx, "ice_parasite"));
		EntityRendererRegistry.register(GCEntities.PLUME_CRAWLER, ru.galacticube.content.entities.client.PlumeCrawlerRenderer::new);
		EntityRendererRegistry.register(GCEntities.FOG_WANDERER, ctx -> new DungeonGuardRenderer(ctx, "fog_wanderer"));
		// Wave 2 dungeon bosses
		EntityRendererRegistry.register(GCEntities.TECTONIC_TITAN, ctx -> new DungeonBossRenderer(ctx, "tectonic_titan", 1.5f));
		EntityRendererRegistry.register(GCEntities.LUMINESCENT, ctx -> new DungeonBossRenderer(ctx, "luminescent", 1.4f));
		EntityRendererRegistry.register(GCEntities.CRYOGEN, ctx -> new DungeonBossRenderer(ctx, "cryogen", 1.6f));
		EntityRendererRegistry.register(GCEntities.HEART_KEEPER, ctx -> new DungeonBossRenderer(ctx, "heart_keeper", 1.5f));
		EntityRendererRegistry.register(GCEntities.ETERNAL_GLOOM, ctx -> new DungeonBossRenderer(ctx, "eternal_gloom", 1.8f));
		// Wave 2 dungeon guards
		EntityRendererRegistry.register(GCEntities.SHARD_WRAITH, ctx -> new DungeonGuardRenderer(ctx, "shard_wraith"));
		EntityRendererRegistry.register(GCEntities.FROST_SENTINEL, ctx -> new DungeonGuardRenderer(ctx, "frost_sentinel"));
		EntityRendererRegistry.register(GCEntities.NITROGEN_PHANTOM, ctx -> new DungeonGuardRenderer(ctx, "nitrogen_phantom"));
		EntityRendererRegistry.register(GCEntities.SHADOW_DRIFTER, ctx -> new DungeonGuardRenderer(ctx, "shadow_drifter"));
		EntityRendererRegistry.register(GCEntities.VOID_PARASITE, ctx -> new DungeonGuardRenderer(ctx, "void_parasite"));
		// Wave 3 - Mars & Venus bosses
		EntityRendererRegistry.register(GCEntities.DUST_TITAN, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/dust_titan", 1.6f));
		EntityRendererRegistry.register(GCEntities.ACID_LEVIATHAN, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/acid_leviathan", 1.8f));
		// Wave 3 - Mars & Venus guards
		EntityRendererRegistry.register(GCEntities.DUST_DRONE, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/dust_drone"));
		EntityRendererRegistry.register(GCEntities.PRESSURE_WARDEN, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/pressure_warden"));
		// Wave 4 - More moons bosses
		EntityRendererRegistry.register(GCEntities.ICE_COLOSSUS, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/ice_colossus", 1.5f));
		EntityRendererRegistry.register(GCEntities.PRIMORDIAL_WARDEN, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/primordial_warden", 1.6f));
		EntityRendererRegistry.register(GCEntities.ATMOSPHERIC_LEVIATHAN, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/atmospheric_leviathan", 1.5f));
		EntityRendererRegistry.register(GCEntities.ABYSSAL_HORROR, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/abyssal_horror", 1.6f));
		// Wave 4 - More moons guards
		EntityRendererRegistry.register(GCEntities.SNOW_WRAITH, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/snow_wraith"));
		EntityRendererRegistry.register(GCEntities.STONE_SENTINEL, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/stone_sentinel"));
		EntityRendererRegistry.register(GCEntities.GAS_SPIRIT, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/gas_spirit"));
		EntityRendererRegistry.register(GCEntities.VOID_WARDEN, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/void_warden"));
		// Wave 5 - Dwarf planets & asteroid belt bosses
		EntityRendererRegistry.register(GCEntities.ASTEROID_GOLEM, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/asteroid_golem", 1.5f));
		EntityRendererRegistry.register(GCEntities.METEORITE_LEVIATHAN, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/meteorite_leviathan", 2.0f));
		// Wave 5 - Dwarf planets & asteroid belt guards
		EntityRendererRegistry.register(GCEntities.ROCK_DRONE, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/rock_drone"));
		EntityRendererRegistry.register(GCEntities.SPACE_PIRATE, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/space_pirate"));
		// Wave 6 - Interstellar bosses
		EntityRendererRegistry.register(GCEntities.STELLAR_DEVASTATOR, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/stellar_devastator", 1.7f));
		EntityRendererRegistry.register(GCEntities.ABYSSAL_KRAKEN, ctx -> new DungeonBossRenderer(ctx, "dungeon/boss/abyssal_kraken", 1.9f));
		// Wave 6 - Interstellar guards
		EntityRendererRegistry.register(GCEntities.ALIEN_DRONE, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/alien_drone"));
		EntityRendererRegistry.register(GCEntities.WATER_SPIRIT, ctx -> new DungeonGuardRenderer(ctx, "dungeon/guard/water_spirit"));
		EntityRendererRegistry.register(GCEntities.ROCKET_HITBOX, EmptyEntityRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(
				ru.galacticube.content.rocket.client.LandingModuleModel.LAYER,
				ru.galacticube.content.rocket.client.LandingModuleModel::getTexturedModelData);
		EntityRendererRegistry.register(GCEntities.LANDING_MODULE,
				ru.galacticube.content.rocket.client.LandingModuleRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(
				ru.galacticube.content.rocket.client.ParachuteModel.LAYER,
				ru.galacticube.content.rocket.client.ParachuteModel::getTexturedModelData);
		EntityRendererRegistry.register(GCEntities.PARACHUTE,
				ru.galacticube.content.rocket.client.ParachuteRenderer::new);
		EntityRendererRegistry.register(GCEntities.PARACHUTE_CARGO,
				ru.galacticube.content.rocket.client.ParachuteCargoRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(
				ru.galacticube.content.vehicle.client.PlanetaryRoverModel.LAYER,
				ru.galacticube.content.vehicle.client.PlanetaryRoverModel::getTexturedModelData);
		EntityModelLayerRegistry.registerModelLayer(
				ru.galacticube.content.vehicle.client.RoverCargoTrailerModel.LAYER,
				ru.galacticube.content.vehicle.client.RoverCargoTrailerModel::getTexturedModelData);
		EntityRendererRegistry.register(GCEntities.PLANETARY_ROVER,
				ru.galacticube.content.vehicle.client.PlanetaryRoverRenderer::new);
		EntityRendererRegistry.register(GCEntities.ROVER_CARGO_TRAILER,
				ru.galacticube.content.vehicle.client.RoverCargoTrailerRenderer::new);
		GCMoonRendering.register();
		
		// Register key handler for rocket launch
		LunarRocketKeyHandler.register();
		VehicleCameraHandler.register();
		
		// Register HUD for oxygen/energy display, countdown, and Enceladus easter egg
		HudRenderCallback.EVENT.register((context, tickDelta) -> {
			// Iris bypass: ascent sky after deferred composite (vanilla renderSky is ignored)
			ru.galacticube.content.rocket.client.RocketAscentSky.renderShaderBypassOverlay(context, tickDelta);
			OxygenEnergyHud.render(context, tickDelta);
			RocketCountdownHud.render(context, tickDelta);
			/*
			 * LEGACY ARTIFACT — RETIRED
			 *
			 * This planet was part of Galacticube's early development
			 * and remained in the project for approximately 9 months.
			 *
			 * It has been disabled because it is no longer needed
			 * and renders incorrectly outside the Solar System,
			 * appearing as a black-purple square.
			 *
			 * Rest in peace, old planet.
			 * Thank you for being part of Galacticube's history.
			 */
			// PlanetHud.render(context, tickDelta);
			EnceladusEasterEggHud.render(context, tickDelta);
			MercurySolarStormHud.render(context, tickDelta);
			MarsDustStormHud.render(context, tickDelta);
			ProximaFlareHud.render(context, tickDelta);
		});
		
		// Register flight sync packet receiver
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
			ru.galacticube.content.rocket.LunarRocketLaunchNetworking.FLIGHT_SYNC,
			(client, handler, buf, responseSender) -> {
				net.minecraft.util.math.BlockPos pos = buf.readBlockPos();
				int flightTicks = buf.readInt();
				ru.galacticube.content.rocket.client.FlyingRocketRenderer.setFlightState(pos, flightTicks);
			}
		);
		
		// Register destination screen opener
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
			ru.galacticube.content.rocket.LunarRocketLaunchNetworking.OPEN_DESTINATION_SCREEN,
			(client, handler, buf, responseSender) -> {
				net.minecraft.util.math.BlockPos pos = buf.readBlockPos();
				int rocketLevel = buf.readInt();
				client.execute(() -> {
					net.minecraft.client.gui.screen.ingame.HandledScreen<?> screen = new ru.galacticube.content.rocket.client.DestinationScreen(
						new ru.galacticube.content.rocket.DestinationScreenHandler(0, client.player.getInventory(), pos, rocketLevel),
						client.player.getInventory(),
						net.minecraft.text.Text.translatable("gui.galacticube.destination.title")
					);
					client.setScreen(screen);
				});
			}
		);
		
		// Tick flying rocket renderer, Enceladus easter egg, space BG stars, planetary gravity
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
			ru.galacticube.content.rocket.client.FlyingRocketRenderer.tick();
			EnceladusEasterEggHud.tick();
			SpaceBackgroundRenderer.tick();
			ClientPlanetGravity.tick(client);
			GalacticubeAmbientSounds.tick(client);
			// Proxima d: short day — mirror the server's +4 ticks/tick (vanilla already adds 1)
			if (client.world != null && !client.isPaused()
					&& client.world.getRegistryKey().equals(ru.galacticube.content.GCDimensions.PROXIMA_D_WORLD)) {
				client.world.setTimeOfDay(client.world.getTimeOfDay() + 3);
			}
		});
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
				ru.galacticube.gameplay.weather.ProximaFlareManager.FLARE_SYNC,
				(client, handler, buf, responseSender) -> {
					float intensity = buf.readFloat();
					boolean warning = buf.readBoolean();
					float warnProg = buf.readFloat();
					float visual = buf.readFloat();
					client.execute(() -> ru.galacticube.client.render.weather.ProximaFlareClientState.set(intensity, warning, warnProg, visual));
				}
		);

		// Draw space background BEFORE every menu screen — title/splash stay bright, others dimmed
		net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.beforeRender(screen).register((screen2, ctx, mouseX, mouseY, tickDelta) -> {
				if (client.world != null) return;
				boolean bright = screen2 instanceof CustomTitleScreen
						|| screen2 instanceof GalacticubeSplashScreen;
				SpaceBackgroundRenderer.render(ctx, screen2.width, screen2.height, !bright);
			});
		});

		// Mars dust storm sync (custom weather)
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
				MarsDustStormManager.STORM_SYNC,
				(client, handler, buf, responseSender) -> {
					float intensity = buf.readFloat();
					client.execute(() -> MarsDustStormClientState.setIntensity(intensity));
				}
		);
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
				MercurySolarStormManager.STORM_SYNC,
				(client, handler, buf, responseSender) -> {
					float intensity = buf.readFloat();
					boolean warning = buf.readBoolean();
					float warnProg = buf.readFloat();
					float visual = buf.readFloat();
					client.execute(() -> MercurySolarStormClientState.set(intensity, warning, warnProg, visual));
				}
		);
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
				VenusAcidRainManager.RAIN_SYNC,
				(client, handler, buf, responseSender) -> {
					float intensity = buf.readFloat();
					client.execute(() -> VenusAcidRainClientState.setIntensity(intensity));
				}
		);
		
		// Register world render event to render flying rocket
		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register((context) -> {
			net.minecraft.client.util.math.MatrixStack matrices = context.matrixStack();
			net.minecraft.client.render.VertexConsumerProvider vertexConsumers = context.consumers();
			float tickDelta = context.tickDelta();
			
			matrices.push();
			ru.galacticube.content.rocket.client.FlyingRocketRenderer.render(matrices, vertexConsumers, tickDelta);
			matrices.pop();
		});

		// Iris: same 3D ascent sky after world (vanilla renderSky is ignored by shaders)
		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.LAST.register((context) -> {
			ru.galacticube.content.rocket.client.RocketAscentSky.renderIrisAscentSky3D(
					context.camera(), context.projectionMatrix(), context.tickDelta());
			// Iris sky is drawn with depthTest off and paints over the ascent rocket —
			// redraw the rocket on top so it is not "transparent"/missing with shaders.
			if (ru.galacticube.client.compat.IrisCompat.isShaderPackInUse()
					&& ru.galacticube.content.rocket.client.FlyingRocketRenderer.isFlying()) {
				var immediate = net.minecraft.client.MinecraftClient.getInstance()
						.getBufferBuilders().getEntityVertexConsumers();
				ru.galacticube.content.rocket.client.FlyingRocketRenderer.render(
						context.matrixStack(), immediate, context.tickDelta());
				immediate.draw();
			}
			// Iris: sun + parent/companions after deferred composite (sky-pass textures go black)
			ru.galacticube.client.render.sky.GalacticSkyRenderer.renderIrisCelestials(
					context.camera(), context.projectionMatrix(), context.tickDelta());
			// Iris: Phobos/Deimos after deferred composite (sky-pass textures go black)
			ru.galacticube.client.render.sky.MarsVacuumSkyRenderer.renderIrisMoons(
					context.camera(), context.projectionMatrix(), context.tickDelta());
			// Iris: sibling moon on Phobos/Deimos (Deimos from Phobos and vice versa)
			ru.galacticube.client.render.sky.MarsMoonSkyRenderer.renderIrisSibling(
					context.camera(), context.projectionMatrix(), context.tickDelta());
		});
		
		// Replace vanilla TitleScreen immediately on init (avoids one-frame dirt/menu flash)
		net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof net.minecraft.client.gui.screen.TitleScreen
					&& !(screen instanceof CustomTitleScreen)) {
				client.setScreen(new CustomTitleScreen());
			}
		});
		// Backup: catch any TitleScreen that slips past AFTER_INIT
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.currentScreen instanceof net.minecraft.client.gui.screen.TitleScreen
					&& !(client.currentScreen instanceof CustomTitleScreen)) {
				client.setScreen(new CustomTitleScreen());
			}
		});
	}

	private static void registerGlobeItemRenderers() {
		for (Block block : GCBlocks.ALL_GLOBES) {
			if (!(block instanceof ru.galacticube.content.blocks.PlanetGlobeBlock globe)) continue;
			BuiltinItemRendererRegistry.INSTANCE.register(block.asItem(),
					(stack, mode, matrices, vertices, light, overlay) ->
							ru.galacticube.content.blocks.client.PlanetGlobeBlockEntityRenderer.renderGlobeItem(
									globe.getPlanetTexture(), matrices, vertices, light, overlay, mode));
		}
	}
}



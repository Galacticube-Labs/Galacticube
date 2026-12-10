package ru.galacticube.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import ru.galacticube.content.GCDimensions;
import ru.galacticube.gameplay.weather.MarsDustStormManager;

public final class GCCommands {
	private GCCommands() {}

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> {
			event.getDispatcher().register(CommandManager.literal("gcstorm")
					.requires(src -> src.hasPermissionLevel(2))
					.then(CommandManager.literal("start")
							.executes(ctx -> startStorm(ctx.getSource(), 60))
							.then(CommandManager.argument("seconds", IntegerArgumentType.integer(5, 600))
									.executes(ctx -> startStorm(ctx.getSource(),
											IntegerArgumentType.getInteger(ctx, "seconds")))))
					.then(CommandManager.literal("stop")
							.executes(ctx -> stopStorm(ctx.getSource()))));
		});
	}

	private static int startStorm(ServerCommandSource source, int seconds) {
		ServerWorld mars = source.getServer().getWorld(GCDimensions.MARS_WORLD);
		if (mars == null) {
			source.sendError(Text.literal("Mars dimension is not loaded."));
			return 0;
		}
		MarsDustStormManager.forceStart(mars, seconds);
		source.sendFeedback(() -> Text.literal("Mars dust storm started (" + seconds + "s)."), true);
		return 1;
	}

	private static int stopStorm(ServerCommandSource source) {
		ServerWorld mars = source.getServer().getWorld(GCDimensions.MARS_WORLD);
		if (mars == null) {
			source.sendError(Text.literal("Mars dimension is not loaded."));
			return 0;
		}
		MarsDustStormManager.forceStop(mars);
		source.sendFeedback(() -> Text.literal("Mars dust storm stopped."), true);
		return 1;
	}
}

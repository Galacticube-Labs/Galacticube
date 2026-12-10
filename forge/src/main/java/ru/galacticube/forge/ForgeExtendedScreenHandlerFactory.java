package ru.galacticube.forge;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Forge counterpart of Fabric's {@code ExtendedScreenHandlerFactory}.
 * Intercepted by {@code ForgeServerPlayerScreenMixin} so existing
 * {@code player.openHandledScreen(factory)} calls route through {@code NetworkHooks.openScreen}.
 */
public interface ForgeExtendedScreenHandlerFactory extends NamedScreenHandlerFactory {
	void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf);
}

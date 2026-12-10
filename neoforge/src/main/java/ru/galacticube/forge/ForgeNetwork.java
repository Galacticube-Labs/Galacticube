package ru.galacticube.forge;

import io.netty.buffer.Unpooled;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.galacticube.GalacticubeMod;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/**
 * Single Forge {@link SimpleChannel} multiplexing Galacticube's C2S and S2C packets
 * by {@link Identifier}, preserving exact wire layouts from the Fabric version.
 */
public final class ForgeNetwork {
	private ForgeNetwork() {}

	private static final String PROTOCOL = "1";
	private static SimpleChannel channel;
	private static boolean initialized = false;

	private static final Map<Identifier, BiConsumer<ServerPlayerEntity, PacketByteBuf>> C2S = new ConcurrentHashMap<>();
	private static final Map<Identifier, BiConsumer<MinecraftClient, PacketByteBuf>> S2C = new ConcurrentHashMap<>();

	public record RawPacket(Identifier id, byte[] data) {
		public void encode(PacketByteBuf buf) {
			buf.writeIdentifier(id);
			buf.writeByteArray(data);
		}

		public static RawPacket decode(PacketByteBuf buf) {
			Identifier id = buf.readIdentifier();
			byte[] data = buf.readByteArray();
			return new RawPacket(id, data);
		}
	}

	public static synchronized void init() {
		if (initialized) return;
		initialized = true;
		channel = NetworkRegistry.newSimpleChannel(
				GalacticubeMod.id("main"),
				() -> PROTOCOL,
				PROTOCOL::equals,
				PROTOCOL::equals
		);
		channel.registerMessage(0, RawPacket.class, RawPacket::encode, RawPacket::decode, ForgeNetwork::handle);
	}

	public static PacketByteBuf createBuf() {
		return new PacketByteBuf(Unpooled.buffer());
	}

	public static void registerC2S(Identifier id, BiConsumer<ServerPlayerEntity, PacketByteBuf> handler) {
		C2S.put(id, handler);
	}

	public static void registerS2C(Identifier id, BiConsumer<MinecraftClient, PacketByteBuf> handler) {
		S2C.put(id, handler);
	}

	public static void sendToServer(Identifier id, PacketByteBuf buf) {
		init();
		byte[] bytes = toBytes(buf);
		channel.sendToServer(new RawPacket(id, bytes));
	}

	public static void sendToPlayer(ServerPlayerEntity player, Identifier id, PacketByteBuf buf) {
		init();
		byte[] bytes = toBytes(buf);
		channel.send(PacketDistributor.PLAYER.with(() -> player), new RawPacket(id, bytes));
	}

	private static byte[] toBytes(PacketByteBuf buf) {
		byte[] bytes = new byte[buf.readableBytes()];
		buf.getBytes(buf.readerIndex(), bytes);
		return bytes;
	}

	private static void handle(RawPacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
		NetworkEvent.Context ctx = ctxSupplier.get();
		if (ctx.getDirection() == NetworkDirection.PLAY_TO_SERVER) {
			BiConsumer<ServerPlayerEntity, PacketByteBuf> handler = C2S.get(pkt.id());
			ServerPlayerEntity sender = ctx.getSender();
			if (handler != null && sender != null) {
				PacketByteBuf copy = new PacketByteBuf(Unpooled.wrappedBuffer(pkt.data()));
				ctx.enqueueWork(() -> handler.accept(sender, copy));
			}
		} else if (ctx.getDirection() == NetworkDirection.PLAY_TO_CLIENT) {
			BiConsumer<MinecraftClient, PacketByteBuf> handler = S2C.get(pkt.id());
			if (handler != null) {
				PacketByteBuf copy = new PacketByteBuf(Unpooled.wrappedBuffer(pkt.data()));
				ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
						() -> () -> handler.accept(MinecraftClient.getInstance(), copy)));
			}
		}
		ctx.setPacketHandled(true);
	}
}

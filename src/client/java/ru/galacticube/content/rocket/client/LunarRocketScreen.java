package ru.galacticube.content.rocket.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import ru.galacticube.content.rocket.LunarRocketLaunchNetworking;
import ru.galacticube.content.rocket.LunarRocketScreenHandler;

public class LunarRocketScreen extends HandledScreen<LunarRocketScreenHandler> {
	public LunarRocketScreen(LunarRocketScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.backgroundWidth = 176;
		this.backgroundHeight = 80;
	}

	@Override
	protected void init() {
		super.init();

		int x = this.x + (this.backgroundWidth - 90) / 2;
		int y = this.y + 35;
		this.addDrawableChild(ButtonWidget.builder(Text.literal("Launch"), btn -> sendLaunch()).dimensions(x, y, 90, 20).build());
	}

	private void sendLaunch() {
		BlockPos pos = this.handler.getRocketPos();
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeBlockPos(pos);
		ClientPlayNetworking.send(LunarRocketLaunchNetworking.LAUNCH, buf);
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		// No texture yet (v0.1). We just draw the title text.
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		this.renderBackground(context);
		super.render(context, mouseX, mouseY, delta);
		context.drawText(this.textRenderer, this.title, this.x + 8, this.y + 10, 0xFFFFFF, false);
		this.drawMouseoverTooltip(context, mouseX, mouseY);
	}
}




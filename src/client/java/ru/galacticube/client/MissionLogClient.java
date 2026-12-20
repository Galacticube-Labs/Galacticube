package ru.galacticube.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.BookScreen;
import net.minecraft.text.Text;

/** Client book UI for the mission log. */
public final class MissionLogClient {
	private MissionLogClient() {}

	public static final int PAGE_COUNT = 12;

	public static void open() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client == null) return;
		client.setScreen(new BookScreen(new BookScreen.Contents() {
			@Override
			public int getPageCount() {
				return PAGE_COUNT;
			}

			@Override
			public Text getPageUnchecked(int index) {
				int page = Math.max(0, Math.min(PAGE_COUNT - 1, index)) + 1;
				return Text.translatable("book.galacticube.mission.p" + page);
			}
		}));
	}
}

package com.example.netheritetracker;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class ScrapHud {
	static final Identifier SCRAP_TEXTURE = Identifier.withDefaultNamespace("textures/item/netherite_scrap.png");

	private static final int X = 6;
	private static final int Y = 6;
	private static final int BAR_WIDTH = 100;
	private static final int BAR_HEIGHT = 5;

	private ScrapHud() {
	}

	static void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		TrackerConfig config = TrackerConfig.get();
		if (mc.player == null || !config.showHud) {
			return;
		}

		int scraps = ScrapCounter.get();
		int max = ScrapCounter.MAX_SCRAPS;
		boolean full = scraps >= max;

		int textX = X;
		if (config.showIcon) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, SCRAP_TEXTURE, X, Y, 0, 0, 16, 16, 16, 16);
			textX += 20;
		}

		Component text = config.showLabel
				? Component.translatable("netheritetracker.hud.label").append(Component.literal(": " + scraps + "/" + max))
				: Component.literal(scraps + "/" + max);
		graphics.text(mc.font, text, textX, Y + 4, full ? 0xFFFFAA00 : 0xFFFFFFFF, true);

		if (config.showBar) {
			int barY = Y + 19;
			int filled = (int) ((long) BAR_WIDTH * Math.min(scraps, max) / max);
			graphics.fill(X, barY, X + BAR_WIDTH, barY + BAR_HEIGHT, 0xFF202020);
			if (filled > 0) {
				graphics.fill(X, barY, X + filled, barY + BAR_HEIGHT, full ? 0xFFFFAA00 : 0xFF7A5C4B);
			}
		}
	}
}

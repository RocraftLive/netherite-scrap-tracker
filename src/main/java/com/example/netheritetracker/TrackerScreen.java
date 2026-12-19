package com.example.netheritetracker;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class TrackerScreen extends Screen {
	private static final Identifier SHARD_TEXTURE = Identifier.withDefaultNamespace("textures/item/prismarine_shard.png");

	private int shardX;
	private int shardY;

	public TrackerScreen() {
		super(Component.translatable("netheritetracker.screen.title"));
	}

	@Override
	protected void init() {
		TrackerConfig config = TrackerConfig.get();
		int cx = this.width / 2;
		int y = this.height / 2 - 70;

		addToggle(cx - 80, y, "netheritetracker.option.show_hud", () -> config.showHud, v -> config.showHud = v);
		addToggle(cx - 80, y + 24, "netheritetracker.option.show_icon", () -> config.showIcon, v -> config.showIcon = v);
		addToggle(cx - 80, y + 48, "netheritetracker.option.show_label", () -> config.showLabel, v -> config.showLabel = v);
		addToggle(cx - 80, y + 72, "netheritetracker.option.show_bar", () -> config.showBar, v -> config.showBar = v);

		// Reset button: a 20x20 button with the prismarine shard drawn on top of it.
		shardX = cx - 10;
		shardY = y + 112;
		this.addRenderableWidget(Button.builder(Component.empty(), button -> ScrapCounter.reset())
				.bounds(shardX, shardY, 20, 20)
				.tooltip(Tooltip.create(Component.translatable("netheritetracker.screen.reset_tooltip")))
				.build());

		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
				.bounds(cx - 50, shardY + 48, 100, 20)
				.build());
	}

	private void addToggle(int x, int y, String key, BooleanSupplier getter, Consumer<Boolean> setter) {
		this.addRenderableWidget(Button.builder(toggleLabel(key, getter.getAsBoolean()), button -> {
			boolean newValue = !getter.getAsBoolean();
			setter.accept(newValue);
			TrackerConfig.save();
			button.setMessage(toggleLabel(key, newValue));
		}).bounds(x, y, 160, 20).build());
	}

	private static Component toggleLabel(String key, boolean on) {
		return Component.translatable(key).append(Component.literal(": " + (on ? "ON" : "OFF")));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		int cx = this.width / 2;
		String title = this.title.getString();
		graphics.text(this.font, title, cx - this.font.width(title) / 2, this.height / 2 - 95, 0xFFFFFFFF, true);

		graphics.blit(RenderPipelines.GUI_TEXTURED, SHARD_TEXTURE, shardX + 2, shardY + 2, 0, 0, 16, 16, 16, 16);

		String count = "Netherite Scraps: " + ScrapCounter.get() + "/" + ScrapCounter.MAX_SCRAPS;
		graphics.text(this.font, count, cx - this.font.width(count) / 2, shardY - 12, 0xFFFFFFFF, true);

		String hint = Component.translatable("netheritetracker.screen.reset_hint").getString();
		graphics.text(this.font, hint, cx - this.font.width(hint) / 2, shardY + 24, 0xFFAAAAAA, true);
	}
}

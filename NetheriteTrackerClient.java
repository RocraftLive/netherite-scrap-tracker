package com.example.netheritetracker;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Fully client-side. Works on any server (or singleplayer) with nothing installed server-side.
 *
 * Kill detection is done on the client: when you hit a wither skeleton or blaze, we remember it;
 * if that mob is dead or dying within 1 second of your last hit on it, you get credit.
 */
public class NetheriteTrackerClient implements ClientModInitializer {
	public static final String MOD_ID = "netheritetracker";

	/** How long after your last hit a death still counts as your kill (20 ticks = 1 second). */
	private static final long KILL_CREDIT_TICKS = 20;

	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(id("main"));

	private static final KeyMapping OPEN_SCREEN = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.netheritetracker.open_screen", InputConstants.Type.KEYSYM, InputConstants.KEY_K, CATEGORY));

	private static final KeyMapping TOGGLE_HUD = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.netheritetracker.toggle_hud", InputConstants.Type.KEYSYM, InputConstants.KEY_H, CATEGORY));

	/** entity id -> game time of our last hit on it */
	private final Map<Integer, Long> recentHits = new HashMap<>();

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitializeClient() {
		TrackerConfig.load();

		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("scrap_hud"), ScrapHud::extractRenderState);

		// Remember mobs we hit.
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (level.isClientSide() && isTrackedMob(entity.getType())) {
				recentHits.put(entity.getId(), level.getGameTime());
			}
			return InteractionResult.PASS;
		});

		// Mining ancient debris.
		ClientPlayerBlockBreakEvents.AFTER.register((level, player, pos, state) -> {
			if (state.is(Blocks.ANCIENT_DEBRIS)) {
				ScrapCounter.add(ScrapCounter.ANCIENT_DEBRIS_REWARD);
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.level == null) {
				recentHits.clear();
			} else {
				checkKills(client.level);
			}

			while (TOGGLE_HUD.consumeClick()) {
				TrackerConfig.get().showHud = !TrackerConfig.get().showHud;
				TrackerConfig.save();
			}
			while (OPEN_SCREEN.consumeClick()) {
				if (client.player != null && client.gui.screen() == null) {
					client.gui.setScreen(new TrackerScreen());
				}
			}
		});
	}

	/** Called every tick: credit mobs that died within the window, drop ones that expired or vanished. */
	private void checkKills(ClientLevel level) {
		long now = level.getGameTime();
		Iterator<Map.Entry<Integer, Long>> it = recentHits.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<Integer, Long> entry = it.next();
			Entity entity = level.getEntity(entry.getKey());
			boolean expired = now - entry.getValue() > KILL_CREDIT_TICKS;

			if (entity instanceof LivingEntity living && living.isDeadOrDying()) {
				if (!expired) {
					if (entity.getType() == EntityType.WITHER_SKELETON) {
						ScrapCounter.add(ScrapCounter.WITHER_SKELETON_REWARD);
					} else if (entity.getType() == EntityType.BLAZE) {
						ScrapCounter.add(ScrapCounter.BLAZE_REWARD);
					}
				}
				it.remove();
			} else if (entity == null || expired) {
				it.remove();
			}
		}
	}

	private static boolean isTrackedMob(EntityType<?> type) {
		return type == EntityType.WITHER_SKELETON || type == EntityType.BLAZE;
	}
}

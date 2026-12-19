package com.example.netheritetracker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Display toggles and the scrap count, saved to config/netheritetracker.json. */
public class TrackerConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("netheritetracker.json");

	public boolean showHud = true;
	public boolean showIcon = true;
	public boolean showLabel = true;
	public boolean showBar = true;
	public int scraps = 0;

	private static TrackerConfig instance = new TrackerConfig();

	public static TrackerConfig get() {
		return instance;
	}

	public static void load() {
		if (Files.exists(FILE)) {
			try {
				TrackerConfig loaded = GSON.fromJson(Files.readString(FILE), TrackerConfig.class);
				if (loaded != null) {
					instance = loaded;
					instance.scraps = Math.max(0, Math.min(ScrapCounter.MAX_SCRAPS, instance.scraps));
				}
			} catch (Exception ignored) {
				// Corrupt file: fall back to defaults.
			}
		}
	}

	public static void save() {
		try {
			Files.writeString(FILE, GSON.toJson(instance));
		} catch (IOException ignored) {
		}
	}
}

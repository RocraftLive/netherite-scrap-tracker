package com.example.netheritetracker;

public final class ScrapCounter {
	/** Hard cap: the counter never goes above this. */
	public static final int MAX_SCRAPS = 150;

	public static final int WITHER_SKELETON_REWARD = 3;
	public static final int BLAZE_REWARD = 2;
	public static final int ANCIENT_DEBRIS_REWARD = 1;

	private ScrapCounter() {
	}

	public static int get() {
		return TrackerConfig.get().scraps;
	}

	/** Adds scraps, clamped so the total can never exceed {@link #MAX_SCRAPS}. */
	public static void add(int amount) {
		TrackerConfig config = TrackerConfig.get();
		int updated = Math.min(MAX_SCRAPS, config.scraps + amount);
		if (updated != config.scraps) {
			config.scraps = updated;
			TrackerConfig.save();
		}
	}

	public static void reset() {
		TrackerConfig config = TrackerConfig.get();
		config.scraps = 0;
		TrackerConfig.save();
	}
}

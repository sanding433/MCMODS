package com.roguelikepvp.match;

import com.roguelikepvp.config.ModConfig;

public record MatchConfig(int targetScore, int teamCount) {
	public static MatchConfig fromModConfig() {
		ModConfig config = ModConfig.get();
		return new MatchConfig(config.targetScore, config.teamCount);
	}
}

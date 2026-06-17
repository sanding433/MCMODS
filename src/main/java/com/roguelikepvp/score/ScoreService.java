package com.roguelikepvp.score;

import com.roguelikepvp.team.TeamColor;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public final class ScoreService {
	private final Map<TeamColor, Integer> scores = new EnumMap<>(TeamColor.class);

	public ScoreService(int teamCount) {
		reset(teamCount);
	}

	public void reset(int teamCount) {
		scores.clear();
		int effectiveTeamCount = Math.max(1, Math.min(teamCount, TeamColor.values().length));
		for (int i = 0; i < effectiveTeamCount; i++) {
			scores.put(TeamColor.byIndex(i), 0);
		}
	}

	public int getScore(TeamColor team) {
		return scores.getOrDefault(team, 0);
	}

	public Map<TeamColor, Integer> snapshot() {
		return Map.copyOf(scores);
	}

	public int addScore(TeamColor team, int amount) {
		int updated = getScore(team) + amount;
		scores.put(team, updated);
		return updated;
	}

	public Optional<TeamColor> findWinner(int targetScore) {
		TeamColor winner = null;
		for (Map.Entry<TeamColor, Integer> entry : scores.entrySet()) {
			if (entry.getValue() >= targetScore) {
				if (winner == null || entry.getValue() > scores.get(winner)) {
					winner = entry.getKey();
				}
			}
		}
		return Optional.ofNullable(winner);
	}
}

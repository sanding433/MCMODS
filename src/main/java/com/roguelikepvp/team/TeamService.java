package com.roguelikepvp.team;

import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class TeamService {
	private final Map<UUID, TeamColor> playerTeams = new HashMap<>();

	public void assignTeams(List<ServerPlayer> players, int teamCount) {
		playerTeams.clear();
		if (players.isEmpty()) {
			return;
		}

		int effectiveTeamCount = Math.max(1, Math.min(teamCount, TeamColor.values().length));
		List<ServerPlayer> shuffled = new ArrayList<>(players);
		Collections.shuffle(shuffled);

		for (int i = 0; i < shuffled.size(); i++) {
			TeamColor team = TeamColor.byIndex(i % effectiveTeamCount);
			playerTeams.put(shuffled.get(i).getUUID(), team);
		}
	}

	public Optional<TeamColor> getTeam(ServerPlayer player) {
		return Optional.ofNullable(playerTeams.get(player.getUUID()));
	}

	public Optional<TeamColor> getTeam(UUID playerId) {
		return Optional.ofNullable(playerTeams.get(playerId));
	}

	public Map<UUID, TeamColor> getAllAssignments() {
		return Collections.unmodifiableMap(playerTeams);
	}

	public void clear() {
		playerTeams.clear();
	}
}

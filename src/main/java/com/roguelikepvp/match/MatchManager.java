package com.roguelikepvp.match;

import com.roguelikepvp.RoguelikePvpMod;
import com.roguelikepvp.score.ScoreService;
import com.roguelikepvp.team.TeamColor;
import com.roguelikepvp.team.TeamService;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
public final class MatchManager {
	private static final String OBJECTIVE_ID = "rl_score";

	private static MatchManager instance;

	private MatchState state = MatchState.WAITING;
	private MatchConfig config = MatchConfig.fromModConfig();
	private final TeamService teamService = new TeamService();
	private ScoreService scoreService = new ScoreService(config.teamCount());
	private MinecraftServer server;

	public static MatchManager get() {
		if (instance == null) {
			instance = new MatchManager();
		}
		return instance;
	}

	public static void register() {
		ServerLifecycleEvents.SERVER_STARTED.register(server -> get().bindServer(server));
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> get().resetToWaiting());
	}

	private void bindServer(MinecraftServer server) {
		this.server = server;
		resetToWaiting();
	}

	public MatchState getState() {
		return state;
	}

	public boolean isActive() {
		return state == MatchState.ACTIVE;
	}

	public boolean isArenaJoinAllowed() {
		return state == MatchState.ACTIVE;
	}

	public TeamService teams() {
		return teamService;
	}

	public ScoreService scores() {
		return scoreService;
	}

	public MatchConfig config() {
		return config;
	}

	public Optional<TeamColor> getTeam(ServerPlayer player) {
		return teamService.getTeam(player);
	}

	public boolean startMatch() {
		if (server == null) {
			return false;
		}

		clearScoreboardTeams();
		teamService.clear();

		config = MatchConfig.fromModConfig();
		scoreService = new ScoreService(config.teamCount());
		state = MatchState.ACTIVE;

		List<ServerPlayer> players = new ArrayList<>(server.getPlayerList().getPlayers());
		teamService.assignTeams(players, config.teamCount());
		setupScoreboard();
		applyTeamVisuals(players);

		for (ServerPlayer player : players) {
			teamService.getTeam(player).ifPresent(team ->
					player.sendSystemMessage(Component.translatable("match.roguelikepvp.team_assigned", team.displayName()), false)
			);
		}

		server.getPlayerList().broadcastSystemMessage(
				Component.translatable("match.roguelikepvp.started", config.targetScore()),
				false
		);
		RoguelikePvpMod.LOGGER.info("Match started: {} teams, target score {}", config.teamCount(), config.targetScore());
		return true;
	}

	public boolean addScore(TeamColor team, int amount) {
		if (state != MatchState.ACTIVE || amount <= 0) {
			return false;
		}

		if (team.index() >= config.teamCount()) {
			return false;
		}

		int updated = scoreService.addScore(team, amount);
		refreshScoreboard();

		Optional<TeamColor> winner = scoreService.findWinner(config.targetScore());
		if (winner.isPresent()) {
			endMatch(winner.get());
		} else {
			RoguelikePvpMod.LOGGER.debug("Team {} score now {}", team.id(), updated);
		}
		return true;
	}

	private void endMatch(TeamColor winner) {
		state = MatchState.ENDED;
		Map<TeamColor, Integer> finalScores = scoreService.snapshot();

		Component winMessage = buildWinMessage(winner, finalScores);
		server.getPlayerList().broadcastSystemMessage(winMessage, false);

		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
			player.connection.send(new ClientboundSetTitleTextPacket(
					Component.translatable("match.roguelikepvp.win_title", winner.displayName())
			));
			player.connection.send(new ClientboundSetSubtitleTextPacket(buildScoreSummary(finalScores)));
		}

		RoguelikePvpMod.LOGGER.info("Match ended: {} wins with scores {}", winner.id(), finalScores);
	}

	private Component buildWinMessage(TeamColor winner, Map<TeamColor, Integer> finalScores) {
		return Component.translatable("match.roguelikepvp.win", winner.displayName(), buildScoreSummary(finalScores));
	}

	private Component buildScoreSummary(Map<TeamColor, Integer> finalScores) {
		MutableComponent summary = Component.empty();
		boolean first = true;
		for (Map.Entry<TeamColor, Integer> entry : finalScores.entrySet()) {
			if (!first) {
				summary.append(Component.literal(" : "));
			}
			summary.append(entry.getKey().displayName()).append(Component.literal(" " + entry.getValue()));
			first = false;
		}
		return summary;
	}

	private void resetToWaiting() {
		state = MatchState.WAITING;
		teamService.clear();
		config = MatchConfig.fromModConfig();
		scoreService = new ScoreService(config.teamCount());
		if (server != null) {
			clearScoreboardTeams();
			removeScoreboardObjective();
		}
	}

	private void setupScoreboard() {
		Scoreboard scoreboard = server.getScoreboard();
		Objective objective = scoreboard.getObjective(OBJECTIVE_ID);
		if (objective != null) {
			scoreboard.removeObjective(objective);
		}

		objective = scoreboard.addObjective(
				OBJECTIVE_ID,
				ObjectiveCriteria.DUMMY,
				Component.translatable("match.roguelikepvp.scoreboard_title"),
				ObjectiveCriteria.RenderType.INTEGER
		);
		scoreboard.setDisplayObjective(Scoreboard.DISPLAY_SLOT_SIDEBAR, objective);

		for (int i = 0; i < config.teamCount(); i++) {
			TeamColor team = TeamColor.byIndex(i);
			PlayerTeam sbTeam = scoreboard.addPlayerTeam(team.scoreboardId());
			sbTeam.setDisplayName(team.displayName());
			sbTeam.setColor(team.formatting());
			scoreboard.addPlayerToTeam(team.scoreboardId(), sbTeam);
		}

		refreshScoreboard();
	}

	private void refreshScoreboard() {
		if (server == null) {
			return;
		}

		Scoreboard scoreboard = server.getScoreboard();
		Objective objective = scoreboard.getObjective(OBJECTIVE_ID);
		if (objective == null) {
			return;
		}

		for (int i = 0; i < config.teamCount(); i++) {
			TeamColor team = TeamColor.byIndex(i);
			String entryId = team.scoreboardId();
			Score score = scoreboard.getOrCreatePlayerScore(entryId, objective);
			score.setScore(scoreService.getScore(team));
		}
	}

	private void applyTeamVisuals(List<ServerPlayer> players) {
		Scoreboard scoreboard = server.getScoreboard();
		for (ServerPlayer player : players) {
			removePlayerFromAllTeams(scoreboard, player);
			teamService.getTeam(player).ifPresent(team ->
					scoreboard.addPlayerToTeam(player.getScoreboardName(), scoreboard.getPlayerTeam(team.scoreboardId()))
			);
		}
	}

	private void clearScoreboardTeams() {
		if (server == null) {
			return;
		}

		Scoreboard scoreboard = server.getScoreboard();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			removePlayerFromAllTeams(scoreboard, player);
		}

		for (TeamColor team : TeamColor.values()) {
			PlayerTeam sbTeam = scoreboard.getPlayerTeam(team.scoreboardId());
			if (sbTeam != null) {
				scoreboard.removePlayerTeam(sbTeam);
			}
		}
	}

	private void removeScoreboardObjective() {
		Scoreboard scoreboard = server.getScoreboard();
		Objective objective = scoreboard.getObjective(OBJECTIVE_ID);
		if (objective != null) {
			scoreboard.setDisplayObjective(Scoreboard.DISPLAY_SLOT_SIDEBAR, null);
			scoreboard.removeObjective(objective);
		}
	}

	private static void removePlayerFromAllTeams(Scoreboard scoreboard, ServerPlayer player) {
		PlayerTeam currentTeam = scoreboard.getPlayersTeam(player.getScoreboardName());
		if (currentTeam != null) {
			scoreboard.removePlayerFromTeam(player.getScoreboardName(), currentTeam);
		}
	}
}

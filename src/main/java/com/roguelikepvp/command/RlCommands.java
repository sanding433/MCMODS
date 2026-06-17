package com.roguelikepvp.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.roguelikepvp.RoguelikePvpMod;
import com.roguelikepvp.item.ModItems;
import com.roguelikepvp.lobby.LobbyHandler;
import com.roguelikepvp.match.MatchManager;
import com.roguelikepvp.match.MatchState;
import com.roguelikepvp.team.TeamColor;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class RlCommands {
	private static final int OP_PERMISSION = 2;

	public static void register() {
		CommandRegistrationCallback.EVENT.register(RlCommands::registerCommands);
	}

	private static void registerCommands(
			CommandDispatcher<CommandSourceStack> dispatcher,
			CommandBuildContext registryAccess,
			Commands.CommandSelection environment
	) {
		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("rl")
				.executes(context -> showHelp(context.getSource()))
				.then(Commands.literal("help").executes(context -> showHelp(context.getSource())))
				.then(Commands.literal("version")
						.executes(context -> {
							context.getSource().sendSuccess(
									() -> Component.translatable("command.roguelikepvp.version", RoguelikePvpMod.getModVersion()),
									false
							);
							return 1;
						}))
				.then(Commands.literal("start").executes(context -> startMatch(context.getSource())))
				.then(Commands.literal("join").executes(context -> joinArena(context.getSource())))
				.then(Commands.literal("leave").executes(context -> leaveLobby(context.getSource())))
				.then(Commands.literal("give")
						.then(Commands.literal("token")
								.executes(context -> giveToken(context.getSource(), 1))
								.then(Commands.argument("count", IntegerArgumentType.integer(1, 64))
										.executes(context -> giveToken(
												context.getSource(),
												IntegerArgumentType.getInteger(context, "count")
										)))))
				.then(buildScoreCommand("score"))
				.then(Commands.literal("debug").then(buildScoreCommand("score")));

		dispatcher.register(root);
	}

	private static LiteralArgumentBuilder<CommandSourceStack> buildScoreCommand(String name) {
		return Commands.literal(name)
				.then(Commands.argument("team", StringArgumentType.word())
						.then(Commands.argument("amount", IntegerArgumentType.integer(1))
								.executes(context -> debugScore(
										context.getSource(),
										StringArgumentType.getString(context, "team"),
										IntegerArgumentType.getInteger(context, "amount")
								))));
	}

	private static int showHelp(CommandSourceStack source) {
		source.sendSuccess(() -> Component.translatable("command.roguelikepvp.help.header"), false);
		source.sendSuccess(() -> Component.translatable("command.roguelikepvp.help.help"), false);
		source.sendSuccess(() -> Component.translatable("command.roguelikepvp.help.version"), false);
		source.sendSuccess(() -> Component.translatable("command.roguelikepvp.help.start"), false);
		source.sendSuccess(() -> Component.translatable("command.roguelikepvp.help.join"), false);
		source.sendSuccess(() -> Component.translatable("command.roguelikepvp.help.leave"), false);
		source.sendSuccess(() -> Component.translatable("command.roguelikepvp.help.give"), false);
		source.sendSuccess(() -> Component.translatable("command.roguelikepvp.help.score"), false);
		return 1;
	}

	private static boolean requireOp(CommandSourceStack source) {
		if (source.hasPermission(OP_PERMISSION)) {
			return true;
		}
		source.sendFailure(Component.translatable("command.roguelikepvp.requires_op"));
		return false;
	}

	private static int startMatch(CommandSourceStack source) {
		MatchManager match = MatchManager.get();
		if (match.startMatch()) {
			source.sendSuccess(() -> Component.translatable("command.roguelikepvp.start.success"), true);
			return 1;
		}
		source.sendFailure(Component.translatable("command.roguelikepvp.start.failed"));
		return 0;
	}

	private static int debugScore(CommandSourceStack source, String teamRaw, int amount) {
		if (!requireOp(source)) {
			return 0;
		}

		MatchManager match = MatchManager.get();
		if (match.getState() != MatchState.ACTIVE) {
			source.sendFailure(Component.translatable("command.roguelikepvp.debug_score.not_active"));
			return 0;
		}

		TeamColor team = TeamColor.parse(teamRaw).orElse(null);
		if (team == null || team.index() >= match.config().teamCount()) {
			source.sendFailure(Component.translatable("command.roguelikepvp.debug_score.invalid_team"));
			return 0;
		}

		if (!match.addScore(team, amount)) {
			source.sendFailure(Component.translatable("command.roguelikepvp.debug_score.failed"));
			return 0;
		}

		int updated = match.scores().getScore(team);
		source.sendSuccess(() -> Component.translatable(
				"command.roguelikepvp.debug_score.success",
				team.displayName(),
				amount,
				updated
		), true);

		if (match.getState() == MatchState.ENDED) {
			source.sendSuccess(() -> Component.translatable("command.roguelikepvp.debug_score.match_ended"), true);
		}
		return 1;
	}

	private static int joinArena(CommandSourceStack source) {
		if (!(source.getEntity() instanceof ServerPlayer player)) {
			source.sendFailure(Component.translatable("command.roguelikepvp.player_only"));
			return 0;
		}

		if (LobbyHandler.enterArena(player)) {
			source.sendSuccess(() -> Component.translatable("command.roguelikepvp.join.success"), true);
			return 1;
		}
		return 0;
	}

	private static int leaveLobby(CommandSourceStack source) {
		if (!(source.getEntity() instanceof ServerPlayer player)) {
			source.sendFailure(Component.translatable("command.roguelikepvp.player_only"));
			return 0;
		}

		if (LobbyHandler.isInLobby(player)) {
			source.sendSuccess(() -> Component.translatable("command.roguelikepvp.leave.already"), false);
			return 1;
		}

		if (LobbyHandler.returnToLobby(player)) {
			source.sendSuccess(() -> Component.translatable("command.roguelikepvp.leave.success"), true);
			return 1;
		}
		return 0;
	}

	private static int giveToken(CommandSourceStack source, int count) {
		if (!requireOp(source)) {
			return 0;
		}

		if (!(source.getEntity() instanceof ServerPlayer player)) {
			source.sendFailure(Component.translatable("command.roguelikepvp.player_only"));
			return 0;
		}

		ItemStack stack = new ItemStack(ModItems.SCORE_TOKEN, count);
		if (!player.addItem(stack)) {
			player.drop(stack, false);
		}

		source.sendSuccess(() -> Component.translatable("command.roguelikepvp.give.success", count), true);
		return 1;
	}
}

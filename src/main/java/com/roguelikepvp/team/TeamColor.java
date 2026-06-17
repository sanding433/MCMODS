package com.roguelikepvp.team;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.Optional;

public enum TeamColor {
	RED(0, "red", ChatFormatting.RED, "team.roguelikepvp.red"),
	BLUE(1, "blue", ChatFormatting.BLUE, "team.roguelikepvp.blue"),
	GREEN(2, "green", ChatFormatting.GREEN, "team.roguelikepvp.green"),
	YELLOW(3, "yellow", ChatFormatting.YELLOW, "team.roguelikepvp.yellow");

	private final int index;
	private final String id;
	private final ChatFormatting formatting;
	private final String translationKey;

	TeamColor(int index, String id, ChatFormatting formatting, String translationKey) {
		this.index = index;
		this.id = id;
		this.formatting = formatting;
		this.translationKey = translationKey;
	}

	public int index() {
		return index;
	}

	public String id() {
		return id;
	}

	public ChatFormatting formatting() {
		return formatting;
	}

	public String scoreboardId() {
		return "rl_" + id;
	}

	public Component displayName() {
		return Component.translatable(translationKey).withStyle(formatting);
	}

	public static TeamColor byIndex(int index) {
		for (TeamColor team : values()) {
			if (team.index == index) {
				return team;
			}
		}
		throw new IllegalArgumentException("Invalid team index: " + index);
	}

	public static Optional<TeamColor> parse(String raw) {
		if (raw == null || raw.isBlank()) {
			return Optional.empty();
		}

		String normalized = raw.trim().toLowerCase(Locale.ROOT);
		for (TeamColor team : values()) {
			if (team.id.equals(normalized)) {
				return Optional.of(team);
			}
		}

		try {
			int index = Integer.parseInt(normalized) - 1;
			if (index >= 0 && index < values().length) {
				return Optional.of(byIndex(index));
			}
		} catch (NumberFormatException ignored) {
			// fall through
		}

		return Optional.empty();
	}
}

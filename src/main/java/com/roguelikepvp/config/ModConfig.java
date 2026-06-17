package com.roguelikepvp.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;
import com.roguelikepvp.RoguelikePvpMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static ModConfig instance;

	@SerializedName("target_score")
	public int targetScore = 100;

	@SerializedName("team_count")
	public int teamCount = 2;

	@SerializedName("respawn_seconds")
	public int respawnSeconds = 8;

	@SerializedName("mob_token_value")
	public int mobTokenValue = 2;

	@SerializedName("boss_token_value")
	public int bossTokenValue = 15;

	@SerializedName("match_duration_minutes")
	public int matchDurationMinutes = 0;

	@SerializedName("spawn_in_lobby")
	public boolean spawnInLobby = true;

	@SerializedName("arena_join_open")
	public boolean arenaJoinOpen = true;

	@SerializedName("lobby_spawn_x")
	public int lobbySpawnX = 0;

	@SerializedName("lobby_spawn_y")
	public int lobbySpawnY = -59;

	@SerializedName("lobby_spawn_z")
	public int lobbySpawnZ = 0;

	@SerializedName("lobby_flat_radius")
	public int lobbyFlatRadius = 64;

	@SerializedName("arena_spawn_x")
	public int arenaSpawnX = 512;

	@SerializedName("arena_spawn_y")
	public int arenaSpawnY = -60;

	@SerializedName("arena_spawn_z")
	public int arenaSpawnZ = 512;

	public static ModConfig get() {
		return instance;
	}

	public static void load() {
		Path path = configPath();
		instance = new ModConfig();
		if (Files.exists(path)) {
			try {
				String json = Files.readString(path);
				JsonObject root = JsonParser.parseString(json).getAsJsonObject();
				ModConfig loaded = GSON.fromJson(json, ModConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
				applyMissingDefaults(root, instance);
			} catch (IOException e) {
				RoguelikePvpMod.LOGGER.error("Failed to load config, using defaults", e);
				instance = new ModConfig();
			}
		}
		save();
	}

	private static void applyMissingDefaults(JsonObject root, ModConfig config) {
		ModConfig defaults = new ModConfig();
		if (!root.has("spawn_in_lobby")) {
			config.spawnInLobby = defaults.spawnInLobby;
		}
		if (!root.has("arena_join_open")) {
			config.arenaJoinOpen = defaults.arenaJoinOpen;
		}
	}

	public static void save() {
		Path path = configPath();
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			RoguelikePvpMod.LOGGER.error("Failed to save config", e);
		}
	}

	private static Path configPath() {
		return FabricLoader.getInstance().getConfigDir().resolve("roguelikepvp.json");
	}
}

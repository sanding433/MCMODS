package com.roguelikepvp.lobby;

import com.roguelikepvp.RoguelikePvpMod;
import com.roguelikepvp.config.ModConfig;
import com.roguelikepvp.match.MatchManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

public final class LobbyHandler {
	private static final int NORMAL_TERRAIN_SURFACE_Y = 32;

	public static void register() {
		ServerLifecycleEvents.SERVER_STARTED.register(LobbyHandler::configureWorldSpawn);

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			if (!ModConfig.get().spawnInLobby) {
				return;
			}

			applyLobbySpawnSettings(handler.player);
			ensurePlayerInLobby(handler.player);
		});
	}

	public static void configureWorldSpawn(MinecraftServer server) {
		ServerLevel world = server.overworld();
		ModConfig config = ModConfig.get();
		warnIfNotSuperflat(world, config.lobbySpawnX, config.lobbySpawnZ);

		LobbyStructureBuilder.buildIfNeeded(world, config.lobbySpawnX, config.lobbySpawnZ);
		ArenaStructureBuilder.buildIfNeeded(world, config.arenaSpawnX, config.arenaSpawnZ);

		if (config.spawnInLobby) {
			BlockPos spawn = getLobbySpawnPos(world);
			world.setDefaultSpawnPos(spawn, 0.0f);
			RoguelikePvpMod.LOGGER.info("Lobby spawn set at {} in overworld", spawn);
		}
	}

	public static void applyLobbySpawnSettings(ServerPlayer player) {
		ServerLevel world = player.server.overworld();
		BlockPos spawn = getLobbySpawnPos(world);
		player.setRespawnPosition(Level.OVERWORLD, spawn, 0.0f, true, false);
	}

	public static void ensurePlayerInLobby(ServerPlayer player) {
		if (isInLobby(player)) {
			return;
		}

		moveToLobby(player);
	}

	public static boolean returnToLobby(ServerPlayer player) {
		if (isInLobby(player)) {
			return false;
		}

		return moveToLobby(player);
	}

	public static boolean enterArena(ServerPlayer player) {
		if (!canEnterArena(player)) {
			player.sendSystemMessage(Component.translatable("command.roguelikepvp.join.denied"));
			return false;
		}

		ModConfig config = ModConfig.get();
		return moveToArena(player, config.arenaSpawnX, config.arenaSpawnZ);
	}

	public static boolean isInLobby(ServerPlayer player) {
		if (!player.level().dimension().equals(Level.OVERWORLD)) {
			return false;
		}

		ModConfig config = ModConfig.get();
		return LobbyStructureBuilder.contains(player.blockPosition(), config.lobbySpawnX, config.lobbySpawnZ, player.server.overworld());
	}

	public static boolean isInArena(ServerPlayer player) {
		if (!player.level().dimension().equals(Level.OVERWORLD)) {
			return false;
		}

		ModConfig config = ModConfig.get();
		ServerLevel world = player.server.overworld();
		return ArenaStructureBuilder.contains(world, config.arenaSpawnX, config.arenaSpawnZ, player.blockPosition());
	}

	public static boolean canEnterArena(ServerPlayer player) {
		ModConfig config = ModConfig.get();
		return MatchManager.get().isArenaJoinAllowed() || config.arenaJoinOpen || player.hasPermissions(2);
	}

	public static BlockPos getLobbySpawnPos(ServerLevel world) {
		ModConfig config = ModConfig.get();
		return LobbyStructureBuilder.getSpawnPos(world, config.lobbySpawnX, config.lobbySpawnZ);
	}

	public static BlockPos getArenaSpawnPos(ServerLevel world) {
		ModConfig config = ModConfig.get();
		return ArenaStructureBuilder.getSpawnPos(world, config.arenaSpawnX, config.arenaSpawnZ);
	}

	private static void warnIfNotSuperflat(ServerLevel world, int x, int z) {
		world.getChunk(x >> 4, z >> 4);
		int surfaceY = world.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, new BlockPos(x, 0, z)).getY();
		if (surfaceY > NORMAL_TERRAIN_SURFACE_Y) {
			RoguelikePvpMod.LOGGER.warn(
					"Overworld at {}, {} looks like normal terrain (surface Y={}). "
							+ "Create a NEW world — the create-world screen should default to Roguelike PVP superflat.",
					x,
					z,
					surfaceY
			);
		}
	}

	private static boolean moveToLobby(ServerPlayer player) {
		ServerLevel world = player.server.overworld();
		BlockPos spawn = getLobbySpawnPos(world);
		return teleportTo(player, world, spawn);
	}

	private static boolean moveToArena(ServerPlayer player, int centerX, int centerZ) {
		ServerLevel world = player.server.overworld();
		BlockPos spawn = ArenaStructureBuilder.getSpawnPos(world, centerX, centerZ);
		return teleportTo(player, world, spawn);
	}

	private static boolean teleportTo(ServerPlayer player, ServerLevel world, BlockPos spawn) {
		player.teleportTo(
				world,
				spawn.getX() + 0.5,
				spawn.getY(),
				spawn.getZ() + 0.5,
				player.getYRot(),
				player.getXRot()
		);
		return true;
	}
}

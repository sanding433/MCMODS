package com.roguelikepvp.lobby;

import com.roguelikepvp.RoguelikePvpMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkStatus;

public final class ArenaStructureBuilder {
	public static final int HALF_SIZE = 48;

	private ArenaStructureBuilder() {
	}

	public static void buildIfNeeded(ServerLevel level, int centerX, int centerZ) {
		int surfaceY = LobbyWorldHeight.floorY(level);
		if (isPlatformBuilt(level, centerX, surfaceY, centerZ)) {
			return;
		}

		int radius = HALF_SIZE + 2;
		preloadChunksForRadius(level, centerX, centerZ, radius);
		for (int x = centerX - radius; x <= centerX + radius; x++) {
			for (int z = centerZ - radius; z <= centerZ + radius; z++) {
				resetColumnToArena(level, x, z, surfaceY);
			}
		}
		RoguelikePvpMod.LOGGER.info("Built arena platform at {}, {}, surface Y {}", centerX, centerZ, surfaceY);
	}

	public static BlockPos getSpawnPos(ServerLevel level, int centerX, int centerZ) {
		buildIfNeeded(level, centerX, centerZ);
		int surfaceY = LobbyWorldHeight.floorY(level);
		return new BlockPos(centerX, surfaceY + 1, centerZ);
	}

	public static boolean contains(ServerLevel level, int centerX, int centerZ, BlockPos pos) {
		int surfaceY = LobbyWorldHeight.floorY(level);
		return Math.abs(pos.getX() - centerX) <= HALF_SIZE
				&& Math.abs(pos.getZ() - centerZ) <= HALF_SIZE
				&& pos.getY() >= surfaceY
				&& pos.getY() <= surfaceY + 4;
	}

	private static boolean isPlatformBuilt(ServerLevel level, int centerX, int surfaceY, int centerZ) {
		BlockPos center = new BlockPos(centerX, surfaceY, centerZ);
		BlockPos edge = new BlockPos(centerX + HALF_SIZE, surfaceY, centerZ);
		return level.getBlockState(center).is(Blocks.RED_CONCRETE)
				&& level.getBlockState(edge).is(Blocks.RED_CONCRETE);
	}

	private static void resetColumnToArena(ServerLevel level, int x, int z, int surfaceY) {
		int bedrockY = surfaceY - 2;
		int minY = level.getMinBuildHeight();
		int maxY = level.getMaxBuildHeight() - 1;

		for (int y = minY; y < bedrockY; y++) {
			level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
		level.setBlock(new BlockPos(x, bedrockY, z), Blocks.BEDROCK.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(new BlockPos(x, surfaceY - 1, z), Blocks.RED_CONCRETE.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(new BlockPos(x, surfaceY, z), Blocks.RED_CONCRETE.defaultBlockState(), Block.UPDATE_ALL);
		for (int y = surfaceY + 1; y <= maxY; y++) {
			level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
	}

	private static void preloadChunksForRadius(ServerLevel level, int centerX, int centerZ, int radius) {
		int minChunkX = (centerX - radius) >> 4;
		int maxChunkX = (centerX + radius) >> 4;
		int minChunkZ = (centerZ - radius) >> 4;
		int maxChunkZ = (centerZ + radius) >> 4;
		for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
			for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
				level.getChunk(chunkX, chunkZ, ChunkStatus.FULL, true);
			}
		}
	}
}

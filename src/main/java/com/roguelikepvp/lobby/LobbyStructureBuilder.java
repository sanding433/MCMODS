package com.roguelikepvp.lobby;

import com.roguelikepvp.RoguelikePvpMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkStatus;

public final class LobbyStructureBuilder {
	public static final int HALF_SIZE = 15;
	private static final int SHELL_PADDING = 1;
	private static final int INTERIOR_HEIGHT = 9;

	private LobbyStructureBuilder() {
	}

	public static void buildIfNeeded(ServerLevel level, int centerX, int centerZ) {
		int floorY = floorY(level);
		if (isSealedRoomBuilt(level, centerX, floorY, centerZ)) {
			return;
		}

		int outerRadius = HALF_SIZE + SHELL_PADDING + 2;
		preloadChunksForRadius(level, centerX, centerZ, outerRadius);
		clearLobbyVolume(level, centerX, centerZ, floorY);
		buildSealedRoom(level, centerX, centerZ, floorY);
		buildExteriorShell(level, centerX, centerZ, floorY);
		carveBeaconShaft(level, centerX, centerZ, floorY);
		RoguelikePvpMod.LOGGER.info("Built golden lobby room at {}, {}, floor Y {}", centerX, centerZ, floorY);
	}

	public static int floorY(ServerLevel level) {
		return LobbyWorldHeight.floorY(level);
	}

	public static BlockPos getSpawnPos(ServerLevel level, int centerX, int centerZ) {
		buildIfNeeded(level, centerX, centerZ);
		int y = floorY(level) + 1;
		return new BlockPos(centerX + 4, y, centerZ + 4);
	}

	public static boolean contains(BlockPos pos, int centerX, int centerZ, ServerLevel level) {
		int floor = floorY(level);
		return Math.abs(pos.getX() - centerX) <= HALF_SIZE
				&& Math.abs(pos.getZ() - centerZ) <= HALF_SIZE
				&& pos.getY() >= floor + 1
				&& pos.getY() <= floor + INTERIOR_HEIGHT + 1;
	}

	private static boolean isSealedRoomBuilt(ServerLevel level, int centerX, int floorY, int centerZ) {
		BlockPos beacon = new BlockPos(centerX, floorY + 3, centerZ);
		BlockPos shell = new BlockPos(centerX + HALF_SIZE + SHELL_PADDING, floorY, centerZ);
		BlockPos versionMarker = new BlockPos(centerX - HALF_SIZE + 1, floorY, centerZ - HALF_SIZE + 1);
		BlockPos floorProbe = new BlockPos(centerX + 2, floorY, centerZ);
		return level.getBlockState(beacon).is(Blocks.BEACON)
				&& level.getBlockState(shell).is(Blocks.SMOOTH_QUARTZ)
				&& level.getBlockState(versionMarker).is(Blocks.GOLD_BLOCK)
				&& level.getBlockState(new BlockPos(centerX + HALF_SIZE, floorY, centerZ)).is(Blocks.GILDED_BLACKSTONE)
				&& !level.getBlockState(floorProbe).isAir();
	}

	private static void clearLobbyVolume(ServerLevel level, int centerX, int centerZ, int floorY) {
		int minX = centerX - HALF_SIZE - SHELL_PADDING - 1;
		int maxX = centerX + HALF_SIZE + SHELL_PADDING + 1;
		int minZ = centerZ - HALF_SIZE - SHELL_PADDING - 1;
		int maxZ = centerZ + HALF_SIZE + SHELL_PADDING + 1;
		int minY = floorY - 2;
		int maxY = floorY + INTERIOR_HEIGHT + 12;

		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				for (int y = minY; y <= maxY; y++) {
					level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		}
	}

	private static void buildSealedRoom(ServerLevel level, int centerX, int centerZ, int floorY) {
		int minX = centerX - HALF_SIZE;
		int maxX = centerX + HALF_SIZE;
		int minZ = centerZ - HALF_SIZE;
		int maxZ = centerZ + HALF_SIZE;
		int ceilingY = floorY + INTERIOR_HEIGHT + 1;

		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				boolean perimeter = x == minX || x == maxX || z == minZ || z == maxZ;
				for (int y = floorY + 1; y <= ceilingY; y++) {
					level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
				}
				if (perimeter) {
					for (int y = floorY; y < ceilingY; y++) {
						level.setBlock(new BlockPos(x, y, z), pickWallBlock(x, z, centerX, centerZ, y, floorY, minX, maxX, minZ, maxZ), Block.UPDATE_ALL);
					}
				}
			}
		}

		buildFloor(level, centerX, centerZ, floorY, minX, maxX, minZ, maxZ);
		buildCeiling(level, centerX, centerZ, ceilingY);
		buildWallWindows(level, centerX, centerZ, floorY, minX, maxX, minZ, maxZ);
		buildBeacon(level, centerX, centerZ, floorY);
		buildChandelier(level, centerX, centerZ, ceilingY);
		buildCornerDecor(level, centerX, centerZ, floorY, minX, maxX, minZ, maxZ);
		buildJoinCorner(level, centerX, centerZ, maxZ, floorY);
		level.setBlock(new BlockPos(centerX - HALF_SIZE + 1, floorY, centerZ - HALF_SIZE + 1), Blocks.GOLD_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
	}

	private static void buildFloor(ServerLevel level, int centerX, int centerZ, int floorY, int minX, int maxX, int minZ, int maxZ) {
		for (int x = minX + 1; x <= maxX - 1; x++) {
			for (int z = minZ + 1; z <= maxZ - 1; z++) {
				BlockPos pos = new BlockPos(x, floorY, z);
				int dx = Math.abs(x - centerX);
				int dz = Math.abs(z - centerZ);
				boolean onCross = dx == 0 || dz == 0;
				boolean glowTile = onCross && (dx == 6 || dz == 6);

				if (glowTile) {
					level.setBlock(new BlockPos(x, floorY - 1, z), Blocks.GLOWSTONE.defaultBlockState(), Block.UPDATE_ALL);
					level.setBlock(pos, Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), Block.UPDATE_ALL);
				} else if (onCross) {
					level.setBlock(pos, Blocks.GOLD_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
				} else if (dx >= HALF_SIZE - 3 || dz >= HALF_SIZE - 3) {
					level.setBlock(pos, Blocks.GILDED_BLACKSTONE.defaultBlockState(), Block.UPDATE_ALL);
				} else {
					level.setBlock(pos, Blocks.SMOOTH_SANDSTONE.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		}
	}

	private static BlockState pickWallBlock(
			int x,
			int z,
			int centerX,
			int centerZ,
			int y,
			int floorY,
			int minX,
			int maxX,
			int minZ,
			int maxZ
	) {
		int relY = y - floorY;
		if (isWallPillar(x, z, centerX, centerZ, minX, maxX, minZ, maxZ)) {
			return Blocks.STRIPPED_ACACIA_LOG.defaultBlockState();
		}
		if (relY == 0) {
			return Blocks.GILDED_BLACKSTONE.defaultBlockState();
		}
		if (relY == 1) {
			return Blocks.BONE_BLOCK.defaultBlockState();
		}
		if (relY == 2) {
			return Blocks.GOLD_BLOCK.defaultBlockState();
		}
		if (isWindowCell(x, z, y, centerX, centerZ, floorY, minX, maxX, minZ, maxZ)) {
			return alternatingGlass(x, z);
		}
		return Blocks.SMOOTH_QUARTZ.defaultBlockState();
	}

	private static void buildWallWindows(ServerLevel level, int centerX, int centerZ, int floorY, int minX, int maxX, int minZ, int maxZ) {
		int y0 = floorY + 4;
		int y1 = floorY + 6;

		backlightWindowRow(level, centerX, y0, y1, minZ, Direction.SOUTH);
		backlightWindowRow(level, centerX, y0, y1, maxZ, Direction.NORTH);
		backlightWindowColumn(level, minX, y0, y1, centerZ, Direction.EAST);
		backlightWindowColumn(level, maxX, y0, y1, centerZ, Direction.WEST);
	}

	private static void backlightWindowRow(ServerLevel level, int x, int y0, int y1, int wallZ, Direction inward) {
		for (int y = y0; y <= y1; y++) {
			BlockPos glass = new BlockPos(x, y, wallZ);
			BlockPos glow = glass.relative(inward);
			level.setBlock(glass, alternatingGlass(x, y), Block.UPDATE_ALL);
			level.setBlock(glow, Blocks.GLOWSTONE.defaultBlockState(), Block.UPDATE_ALL);
		}
	}

	private static void backlightWindowColumn(ServerLevel level, int wallX, int y0, int y1, int z, Direction inward) {
		for (int y = y0; y <= y1; y++) {
			BlockPos glass = new BlockPos(wallX, y, z);
			BlockPos glow = glass.relative(inward);
			level.setBlock(glass, alternatingGlass(z, y), Block.UPDATE_ALL);
			level.setBlock(glow, Blocks.GLOWSTONE.defaultBlockState(), Block.UPDATE_ALL);
		}
	}

	private static void buildCeiling(ServerLevel level, int centerX, int centerZ, int ceilingY) {
		int minX = centerX - HALF_SIZE;
		int maxX = centerX + HALF_SIZE;
		int minZ = centerZ - HALF_SIZE;
		int maxZ = centerZ + HALF_SIZE;

		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				int dx = x - centerX;
				int dz = z - centerZ;
				if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
					level.setBlock(new BlockPos(x, ceilingY, z), Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), Block.UPDATE_ALL);
					continue;
				}
				boolean gold = ((x + z) / 2) % 2 == 0;
				level.setBlock(new BlockPos(x, ceilingY, z), gold ? Blocks.GOLD_BLOCK.defaultBlockState() : Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), Block.UPDATE_ALL);
				if ((Math.abs(dx) + Math.abs(dz)) % 4 == 0) {
					level.setBlock(new BlockPos(x, ceilingY - 1, z), Blocks.SEA_LANTERN.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		}
	}

	private static void buildBeacon(ServerLevel level, int centerX, int centerZ, int floorY) {
		Block[][] layer1 = {
				{Blocks.IRON_BLOCK, Blocks.GOLD_BLOCK, Blocks.IRON_BLOCK},
				{Blocks.EMERALD_BLOCK, Blocks.DIAMOND_BLOCK, Blocks.EMERALD_BLOCK},
				{Blocks.IRON_BLOCK, Blocks.GOLD_BLOCK, Blocks.IRON_BLOCK},
		};
		Block[][] layer2 = {
				{Blocks.GOLD_BLOCK, Blocks.EMERALD_BLOCK, Blocks.GOLD_BLOCK},
				{Blocks.DIAMOND_BLOCK, Blocks.GOLD_BLOCK, Blocks.DIAMOND_BLOCK},
				{Blocks.GOLD_BLOCK, Blocks.EMERALD_BLOCK, Blocks.GOLD_BLOCK},
		};

		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				level.setBlock(new BlockPos(centerX + dx, floorY + 1, centerZ + dz), layer1[dx + 1][dz + 1].defaultBlockState(), Block.UPDATE_ALL);
				level.setBlock(new BlockPos(centerX + dx, floorY + 2, centerZ + dz), layer2[dx + 1][dz + 1].defaultBlockState(), Block.UPDATE_ALL);
			}
		}
		level.setBlock(new BlockPos(centerX, floorY + 3, centerZ), Blocks.BEACON.defaultBlockState(), Block.UPDATE_ALL);
	}

	private static void buildChandelier(ServerLevel level, int centerX, int centerZ, int ceilingY) {
		int y = ceilingY - 1;
		level.setBlock(new BlockPos(centerX, y, centerZ), Blocks.END_ROD.defaultBlockState(), Block.UPDATE_ALL);
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) {
					continue;
				}
				level.setBlock(new BlockPos(centerX + dx, y, centerZ + dz), Blocks.ACACIA_FENCE.defaultBlockState(), Block.UPDATE_ALL);
				level.setBlock(new BlockPos(centerX + dx, y - 1, centerZ + dz), Blocks.YELLOW_STAINED_GLASS_PANE.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
	}

	private static void buildCornerDecor(ServerLevel level, int centerX, int centerZ, int floorY, int minX, int maxX, int minZ, int maxZ) {
		int[][] corners = {
				{minX + 3, minZ + 3},
				{maxX - 3, minZ + 3},
				{minX + 3, maxZ - 3},
				{maxX - 3, maxZ - 3},
		};
		for (int[] corner : corners) {
			int x = corner[0];
			int z = corner[1];
			level.setBlock(new BlockPos(x, floorY + 1, z), Blocks.ENCHANTING_TABLE.defaultBlockState(), Block.UPDATE_ALL);
			level.setBlock(new BlockPos(x + 1, floorY + 1, z), Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, 3).setValue(BlockStateProperties.LIT, true), Block.UPDATE_ALL);
			level.setBlock(new BlockPos(x, floorY + 3, z), Blocks.END_ROD.defaultBlockState(), Block.UPDATE_ALL);
		}
	}

	private static void buildJoinCorner(ServerLevel level, int centerX, int centerZ, int maxZ, int floorY) {
		int x = centerX + 8;
		int z = maxZ - 3;
		for (int dx = 0; dx < 3; dx++) {
			for (int dz = 0; dz < 2; dz++) {
				level.setBlock(new BlockPos(x + dx, floorY + 1, z + dz), Blocks.YELLOW_CARPET.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
		level.setBlock(new BlockPos(x + 1, floorY + 2, z), Blocks.LANTERN.defaultBlockState(), Block.UPDATE_ALL);
	}

	private static void buildExteriorShell(ServerLevel level, int centerX, int centerZ, int floorY) {
		int minX = centerX - HALF_SIZE - SHELL_PADDING;
		int maxX = centerX + HALF_SIZE + SHELL_PADDING;
		int minZ = centerZ - HALF_SIZE - SHELL_PADDING;
		int maxZ = centerZ + HALF_SIZE + SHELL_PADDING;
		int ceilingY = floorY + INTERIOR_HEIGHT + 1;
		int shellTop = ceilingY + 1;

		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				boolean outsideRoom = x < centerX - HALF_SIZE || x > centerX + HALF_SIZE
						|| z < centerZ - HALF_SIZE || z > centerZ + HALF_SIZE;
				if (!outsideRoom) {
					continue;
				}
				for (int y = floorY; y <= shellTop; y++) {
					Block block = y == shellTop ? Blocks.GOLD_BLOCK : Blocks.SMOOTH_QUARTZ;
					level.setBlock(new BlockPos(x, y, z), block.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		}

		for (int x = centerX - HALF_SIZE; x <= centerX + HALF_SIZE; x++) {
			for (int z = centerZ - HALF_SIZE; z <= centerZ + HALF_SIZE; z++) {
				if (Math.abs(x - centerX) <= 1 && Math.abs(z - centerZ) <= 1) {
					level.setBlock(new BlockPos(x, shellTop, z), Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), Block.UPDATE_ALL);
				} else {
					level.setBlock(new BlockPos(x, shellTop, z), Blocks.GOLD_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		}
	}

	private static void carveBeaconShaft(ServerLevel level, int centerX, int centerZ, int floorY) {
		int ceilingY = floorY + INTERIOR_HEIGHT + 1;
		int top = ceilingY + 6;
		for (int y = ceilingY + 1; y <= top; y++) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					level.setBlock(new BlockPos(centerX + dx, y, centerZ + dz), Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		}
	}

	private static boolean isWallPillar(int x, int z, int centerX, int centerZ, int minX, int maxX, int minZ, int maxZ) {
		if (x == minX || x == maxX) {
			return Math.abs(z - centerZ) % 6 == 0;
		}
		return Math.abs(x - centerX) % 6 == 0;
	}

	private static boolean isWindowCell(int x, int z, int y, int centerX, int centerZ, int floorY, int minX, int maxX, int minZ, int maxZ) {
		if (y < floorY + 4 || y > floorY + 6) {
			return false;
		}
		if ((z == minZ || z == maxZ) && x == centerX) {
			return true;
		}
		return (x == minX || x == maxX) && z == centerZ;
	}

	private static BlockState alternatingGlass(int x, int z) {
		Block block = ((x + z) & 1) == 0 ? Blocks.YELLOW_STAINED_GLASS : Blocks.ORANGE_STAINED_GLASS;
		return block.defaultBlockState();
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

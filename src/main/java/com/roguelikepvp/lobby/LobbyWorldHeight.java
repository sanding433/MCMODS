package com.roguelikepvp.lobby;

import net.minecraft.server.level.ServerLevel;

/** Fixed vertical placement for lobby/arena on the mod's superflat preset. */
public final class LobbyWorldHeight {
	private static final int GRASS_LAYER_OFFSET = 4;

	private LobbyWorldHeight() {
	}

	public static int floorY(ServerLevel level) {
		return level.getMinBuildHeight() + GRASS_LAYER_OFFSET;
	}
}

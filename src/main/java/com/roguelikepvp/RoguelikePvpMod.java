package com.roguelikepvp;

import com.roguelikepvp.command.RlCommands;
import com.roguelikepvp.config.ModConfig;
import com.roguelikepvp.item.ModItems;
import com.roguelikepvp.lobby.LobbyHandler;
import com.roguelikepvp.match.MatchManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RoguelikePvpMod implements ModInitializer {
	public static final String MOD_ID = "roguelikepvp";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModConfig.load();
		ModItems.register();
		LobbyHandler.register();
		MatchManager.register();
		RlCommands.register();
		LOGGER.info("Roguelike PVP loaded (v{})", getModVersion());
	}

	public static String getModVersion() {
		return FabricLoader.getInstance().getModContainer(MOD_ID)
				.map(container -> container.getMetadata().getVersion().getFriendlyString())
				.orElse("unknown");
	}
}

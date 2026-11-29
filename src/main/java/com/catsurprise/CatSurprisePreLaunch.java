package com.catsurprise;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/**
 * Runs before Minecraft's {@code Main} class sets {@code java.awt.headless=true}.
 * Spawning javaw here makes the desktop cat appear while the game is still loading.
 */
public class CatSurprisePreLaunch implements PreLaunchEntrypoint {
	@Override
	public void onPreLaunch() {
		if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT) {
			return;
		}

		System.setProperty("java.awt.headless", "false");
		CatLauncher.LOGGER.info("Cat Surprise preLaunch: starting the desktop cat window.");
		CatLauncher.spawnOsWindow();
	}
}

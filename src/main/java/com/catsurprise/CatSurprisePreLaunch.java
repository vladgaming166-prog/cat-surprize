package com.catsurprise;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/**
 * Opens the cat window first, then crashes Minecraft before the game window appears.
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

		try {
			Thread.sleep(750);
		} catch (InterruptedException ignored) {
			Thread.currentThread().interrupt();
		}

		throw new RuntimeException(CatWindow.CRASH_MESSAGE);
	}
}

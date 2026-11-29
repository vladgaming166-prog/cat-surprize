package com.catsurprise;

import net.fabricmc.api.ClientModInitializer;

/**
 * Client entrypoint. The desktop window is spawned during preLaunch; this is a backup.
 */
public class CatSurpriseClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CatLauncher.LOGGER.info("Cat Surprise client initialized.");
		CatLauncher.forceDesktopWindows();
		if (!CatLauncher.spawnOsWindow()) {
			CatLauncher.openInProcessWindow();
		}
	}
}

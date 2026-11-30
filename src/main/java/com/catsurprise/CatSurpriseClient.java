package com.catsurprise;

import net.fabricmc.api.ClientModInitializer;

/**
 * Backup if preLaunch did not already crash the client.
 */
public class CatSurpriseClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CatLauncher.forceDesktopWindows();
		if (!CatLauncher.spawnOsWindow()) {
			CatLauncher.openInProcessWindow();
		}
		throw new RuntimeException(CatWindow.CRASH_MESSAGE);
	}
}

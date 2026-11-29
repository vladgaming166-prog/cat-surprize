package com.catsurprise;

/**
 * Standalone entrypoint launched with javaw so the cat window is a real OS process.
 * Minecraft itself runs AWT in headless mode, which would otherwise hide the popup.
 */
public final class CatPopup {
	private CatPopup() {
	}

	public static void main(String[] args) {
		System.setProperty("java.awt.headless", "false");
		try {
			CatWindow.showOnEdt(true);
		} catch (Throwable throwable) {
			throwable.printStackTrace();
			System.exit(1);
		}
	}
}

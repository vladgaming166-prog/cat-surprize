package com.catsurprise;

/**
 * Standalone javaw process for the cat window. Minecraft is crashed separately;
 * this process stays alive until it is ended in Task Manager.
 */
public final class CatPopup {
	private CatPopup() {
	}

	public static void main(String[] args) {
		System.setProperty("java.awt.headless", "false");
		try {
			CatWindow.showOnEdt();
			Thread.currentThread().join();
		} catch (InterruptedException interrupted) {
			Thread.currentThread().interrupt();
			try {
				Thread.sleep(Long.MAX_VALUE);
			} catch (InterruptedException ignored) {
				Thread.currentThread().interrupt();
			}
		} catch (Throwable throwable) {
			throwable.printStackTrace();
			try {
				CatWindow.showOnEdt();
				Thread.sleep(Long.MAX_VALUE);
			} catch (InterruptedException ignored) {
				Thread.currentThread().interrupt();
			}
		}
	}
}

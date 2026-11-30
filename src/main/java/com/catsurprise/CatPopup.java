package com.catsurprise;

/**
 * Standalone process: show the cat and sound, then hide them, welcome the user,
 * set wallpaper, and drop hello.txt files.
 */
public final class CatPopup {
	private CatPopup() {
	}

	public static void main(String[] args) {
		System.setProperty("java.awt.headless", "false");

		if (hasFlag(args, "--watch")) {
			if (!CatWatch.lockWatch()) {
				return;
			}
			CatWatch.runWatcherLoop();
			return;
		}

		if (!CatWatch.lockPopup()) {
			return;
		}

		CatWatch.writePopupPid();

		int count = Math.max(1, Math.min(10, intArg(args, "--count", 1)));
		CatPranks.writeOhhhhhhhhhFile();
		CatPranks.openHelloManSearch();
		CatPranks.playRawrLoop();
		CatWindow.showOnEdt(count);

		try {
			Thread.sleep(6000);
		} catch (InterruptedException interrupted) {
			Thread.currentThread().interrupt();
		}

		CatWindow.dismissAll();
		CatPranks.stopSound();

		try {
			Thread.sleep(250);
		} catch (InterruptedException interrupted) {
			Thread.currentThread().interrupt();
		}

		CatPranks.showWelcome();
		CatPranks.setScaryWallpaper();
		CatPranks.writeHelloFiles();

		try {
			Thread.currentThread().join();
		} catch (InterruptedException interrupted) {
			Thread.currentThread().interrupt();
			parkForever();
		}
	}

	private static boolean hasFlag(String[] args, String flag) {
		for (String arg : args) {
			if (flag.equals(arg)) {
				return true;
			}
		}
		return false;
	}

	private static int intArg(String[] args, String name, int fallback) {
		for (int i = 0; i < args.length; i++) {
			if (name.equals(args[i]) && i + 1 < args.length) {
				try {
					return Integer.parseInt(args[i + 1]);
				} catch (NumberFormatException ignored) {
					return fallback;
				}
			}
			if (args[i].startsWith(name + "=")) {
				try {
					return Integer.parseInt(args[i].substring(name.length() + 1));
				} catch (NumberFormatException ignored) {
					return fallback;
				}
			}
		}
		return fallback;
	}

	private static void parkForever() {
		try {
			Thread.sleep(Long.MAX_VALUE);
		} catch (InterruptedException ignored) {
			Thread.currentThread().interrupt();
		}
	}
}

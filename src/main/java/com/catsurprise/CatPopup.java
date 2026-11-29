package com.catsurprise;

/**
 * Standalone javaw process: cat windows, sound, text file, browser search.
 * A second watcher process brings back 10 windows if this one is ended.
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
		CatWatch.ensureWatcher();
		CatWatch.ensureWatcherFromPopup();

		int count = Math.max(1, Math.min(10, intArg(args, "--count", 1)));
		CatPranks.writeOhhhhhhhhhFile();
		CatPranks.openHelloManSearch();
		CatPranks.playRawrLoop();
		CatWindow.showOnEdt(count);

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

package com.catsurprise;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Keeps one popup process alive. End Task on the window process brings back
 * 10 windows. End Task on that process does the same again.
 * Capped at one watcher and one popup process so this cannot fork-bomb the PC.
 * Killing both javaw processes stops it. There is no startup-folder persistence.
 */
final class CatWatch {
	private static final Path DIR = Path.of(System.getProperty("java.io.tmpdir"), "cat-surprise");
	private static final Path POPUP_PID = DIR.resolve("popup.pid");
	private static final Path WATCH_PID = DIR.resolve("watch.pid");
	private static final Path POPUP_LOCK = DIR.resolve("popup.lock");
	private static final Path WATCH_LOCK = DIR.resolve("watch.lock");

	private static FileChannel heldChannel;
	private static FileLock heldLock;

	private CatWatch() {
	}

	static void writePopupPid() {
		writePid(POPUP_PID);
	}

	static boolean lockPopup() {
		return tryLock(POPUP_LOCK);
	}

	static boolean lockWatch() {
		return tryLock(WATCH_LOCK);
	}

	static void ensureWatcher() {
		if (isAlive(WATCH_PID)) {
			return;
		}
		spawn("--watch");
	}

	static void runWatcherLoop() {
		writePid(WATCH_PID);
		while (true) {
			try {
				if (!isAlive(POPUP_PID)) {
					spawn("--count", "10");
					waitUntilAlive(POPUP_PID, 5000);
				}
				Thread.sleep(400);
			} catch (InterruptedException interrupted) {
				Thread.currentThread().interrupt();
			} catch (Throwable ignored) {
				try {
					Thread.sleep(500);
				} catch (InterruptedException interrupted) {
					Thread.currentThread().interrupt();
				}
			}
		}
	}

	static void ensureWatcherFromPopup() {
		Thread thread = new Thread(() -> {
			while (true) {
				try {
					if (!isAlive(WATCH_PID)) {
						spawn("--watch");
						waitUntilAlive(WATCH_PID, 5000);
					}
					Thread.sleep(500);
				} catch (InterruptedException interrupted) {
					Thread.currentThread().interrupt();
					return;
				} catch (Throwable ignored) {
					try {
						Thread.sleep(500);
					} catch (InterruptedException interrupted) {
						Thread.currentThread().interrupt();
						return;
					}
				}
			}
		}, "cat-surprise-watch-keeper");
		thread.setDaemon(true);
		thread.start();
	}

	private static void spawn(String... extraArgs) {
		try {
			Path javaBinary = javaBinary();
			Path classpath = selfClasspath();
			if (javaBinary == null || classpath == null) {
				return;
			}

			List<String> command = new ArrayList<>();
			command.add(javaBinary.toAbsolutePath().toString());
			command.add("-Djava.awt.headless=false");
			command.add("-cp");
			command.add(classpath.toAbsolutePath().toString());
			command.add("com.catsurprise.CatPopup");
			for (String extra : extraArgs) {
				command.add(extra);
			}

			new ProcessBuilder(command)
				.redirectErrorStream(true)
				.redirectOutput(ProcessBuilder.Redirect.DISCARD)
				.start();
		} catch (Throwable ignored) {
			// Best-effort prank helper; never crash the already-running window.
		}
	}

	private static Path javaBinary() {
		String javaHome = System.getProperty("java.home");
		if (javaHome == null || javaHome.isBlank()) {
			return null;
		}
		boolean windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
		Path bin = Path.of(javaHome, "bin");
		Path javaw = bin.resolve(windows ? "javaw.exe" : "java");
		if (Files.isRegularFile(javaw)) {
			return javaw;
		}
		Path java = bin.resolve(windows ? "java.exe" : "java");
		return Files.isRegularFile(java) ? java : null;
	}

	private static Path selfClasspath() {
		try {
			var source = CatPopup.class.getProtectionDomain().getCodeSource();
			if (source == null || source.getLocation() == null) {
				return null;
			}
			Path path = Path.of(source.getLocation().toURI());
			return Files.exists(path) ? path : null;
		} catch (Exception exception) {
			return null;
		}
	}

	private static void writePid(Path file) {
		try {
			Files.createDirectories(DIR);
			Files.writeString(file, Long.toString(ProcessHandle.current().pid()), StandardCharsets.UTF_8);
		} catch (IOException ignored) {
		}
	}

	private static boolean isAlive(Path pidFile) {
		try {
			if (!Files.isRegularFile(pidFile)) {
				return false;
			}
			long pid = Long.parseLong(Files.readString(pidFile, StandardCharsets.UTF_8).trim());
			if (pid == ProcessHandle.current().pid()) {
				return true;
			}
			return ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false);
		} catch (Exception exception) {
			return false;
		}
	}

	private static void waitUntilAlive(Path pidFile, long timeoutMs) throws InterruptedException {
		long deadline = System.currentTimeMillis() + timeoutMs;
		while (System.currentTimeMillis() < deadline) {
			if (isAlive(pidFile)) {
				return;
			}
			Thread.sleep(150);
		}
	}

	private static boolean tryLock(Path lockFile) {
		try {
			Files.createDirectories(DIR);
			heldChannel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
			heldLock = heldChannel.tryLock();
			return heldLock != null;
		} catch (Exception exception) {
			return false;
		}
	}
}

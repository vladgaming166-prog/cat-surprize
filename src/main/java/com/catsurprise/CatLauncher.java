package com.catsurprise;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.GraphicsEnvironment;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Minecraft sets {@code java.awt.headless=true} in {@code Main}'s static initializer,
 * so a JFrame created inside the game process is skipped or throws HeadlessException.
 * The reliable fix is a separate javaw process plus an in-game title-screen overlay.
 */
public final class CatLauncher {
	public static final Logger LOGGER = LoggerFactory.getLogger("extraabilitiesv4");
	private static final AtomicBoolean SPAWNED = new AtomicBoolean(false);

	private CatLauncher() {
	}

	public static void forceDesktopWindows() {
		System.setProperty("java.awt.headless", "false");
		try {
			setStaticBoolean(GraphicsEnvironment.class, "headless", Boolean.FALSE);
			setStaticBoolean(GraphicsEnvironment.class, "defaultHeadless", Boolean.FALSE);
		} catch (Throwable ignored) {
			// Java 21 may hide these fields; the subprocess still works.
		}
	}

	public static boolean spawnOsWindow() {
		if (!SPAWNED.compareAndSet(false, true)) {
			return true;
		}

		try {
			Path javaBinary = findJavaBinary();
			Path classpath = findModClasspath();
			if (javaBinary == null || classpath == null) {
				LOGGER.warn("Could not locate javaw or the Cat Surprise JAR; will try an in-process window.");
				SPAWNED.set(false);
				return false;
			}

			List<String> command = new ArrayList<>();
			command.add(javaBinary.toAbsolutePath().toString());
			command.add("-Djava.awt.headless=false");
			command.add("-cp");
			command.add(classpath.toAbsolutePath().toString());
			command.add("com.catsurprise.CatPopup");

			LOGGER.info("Opening cat window with: {}", command);
			Process process = new ProcessBuilder(command)
				.redirectErrorStream(true)
				.redirectOutput(ProcessBuilder.Redirect.DISCARD)
				.start();

			Thread watch = new Thread(() -> {
				try {
					int code = process.waitFor();
					if (code != 0) {
						LOGGER.warn("Cat popup process exited with code {}", code);
					}
				} catch (InterruptedException ignored) {
					Thread.currentThread().interrupt();
				}
			}, "cat-surprise-process-watch");
			watch.setDaemon(true);
			watch.start();
			return true;
		} catch (Throwable throwable) {
			LOGGER.warn("Failed to spawn the cat popup process.", throwable);
			SPAWNED.set(false);
			return false;
		}
	}

	public static void openInProcessWindow() {
		Thread thread = new Thread(() -> {
			try {
				forceDesktopWindows();
				CatWindow.showOnEdt();
			} catch (Throwable throwable) {
				LOGGER.warn("In-process cat window failed (Minecraft is often headless). The title-screen cat should still appear.", throwable);
			}
		}, "cat-surprise-window");
		thread.setDaemon(false);
		thread.start();
	}

	private static Path findJavaBinary() {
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

	private static Path findModClasspath() {
		ModContainer container = FabricLoader.getInstance().getModContainer("extraabilitiesv4").orElse(null);
		if (container == null) {
			return null;
		}

		for (Path path : container.getOrigin().getPaths()) {
			if (path != null && Files.exists(path)) {
				return path;
			}
		}

		return null;
	}

	private static void setStaticBoolean(Class<?> type, String fieldName, Boolean value) throws Exception {
		Field field = type.getDeclaredField(fieldName);
		field.setAccessible(true);
		field.set(null, value);
	}
}

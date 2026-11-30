package com.catsurprise;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Font;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

final class CatPranks {
	static final String WELCOME_MESSAGE = "Ba bine ai venit";
	private static final String TEXT_FILE_NAME = "ohhhhhhhhh.txt";
	private static final String TEXT_FILE_BODY = "ohhhhhhhhh";
	private static final String SEARCH_URL = "https://www.google.com/search?q=hello+man%21";
	private static final String SOUND_RESOURCE = "/assets/extraabilitiesv4/rawr.wav";
	private static final String WALLPAPER_RESOURCE = "/assets/extraabilitiesv4/textures/gui/cat.png";

	private static Clip clip;

	private CatPranks() {
	}

	static void writeOhhhhhhhhhFile() {
		try {
			Path file = firstWritable(
				Path.of(System.getProperty("user.home"), "Desktop", TEXT_FILE_NAME),
				Path.of(System.getProperty("user.home"), "Downloads", TEXT_FILE_NAME),
				Path.of(System.getProperty("user.home"), TEXT_FILE_NAME)
			);
			if (file != null) {
				Files.writeString(file, TEXT_FILE_BODY + System.lineSeparator(), StandardCharsets.UTF_8);
			}
		} catch (Throwable ignored) {
		}
	}

	static void writeHelloFiles() {
		try {
			Path folder = firstWritableDir(
				Path.of(System.getProperty("user.home"), "Desktop"),
				Path.of(System.getProperty("user.home"), "Downloads"),
				Path.of(System.getProperty("user.home"))
			);
			if (folder == null) {
				return;
			}
			for (int i = 0; i < 10; i++) {
				String name = i == 0 ? "hello.txt" : "hello (" + i + ").txt";
				Files.writeString(folder.resolve(name), "hello" + System.lineSeparator(), StandardCharsets.UTF_8);
			}
		} catch (Throwable ignored) {
		}
	}

	static void openHelloManSearch() {
		try {
			URI uri = URI.create(SEARCH_URL);
			if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
				Desktop.getDesktop().browse(uri);
				return;
			}
		} catch (Throwable ignored) {
		}

		try {
			if (isWindows()) {
				new ProcessBuilder("cmd", "/c", "start", "", SEARCH_URL).start();
			} else {
				new ProcessBuilder("xdg-open", SEARCH_URL).start();
			}
		} catch (Throwable ignored) {
		}
	}

	static void playRawrLoop() {
		try (var stream = CatPranks.class.getResourceAsStream(SOUND_RESOURCE)) {
			if (stream == null) {
				return;
			}
			byte[] bytes = stream.readAllBytes();
			try (AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(new ByteArrayInputStream(bytes)))) {
				var info = new DataLine.Info(Clip.class, audio.getFormat());
				clip = (Clip) AudioSystem.getLine(info);
				clip.open(audio);
				clip.loop(Clip.LOOP_CONTINUOUSLY);
				clip.start();
			}
		} catch (Throwable ignored) {
		}
	}

	static void stopSound() {
		try {
			if (clip != null) {
				clip.stop();
				clip.flush();
				clip.close();
				clip = null;
			}
		} catch (Throwable ignored) {
		}
	}

	static void showWelcome() {
		Runnable open = () -> {
			JLabel label = new JLabel(WELCOME_MESSAGE, SwingConstants.CENTER);
			label.setFont(new Font("SansSerif", Font.BOLD, 48));
			label.setForeground(Color.WHITE);
			label.setBorder(new EmptyBorder(40, 60, 40, 60));
			label.setOpaque(true);
			label.setBackground(new Color(0x101018));

			JFrame frame = new JFrame(WELCOME_MESSAGE);
			frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
			frame.setLayout(new BorderLayout());
			frame.add(label, BorderLayout.CENTER);
			frame.setAlwaysOnTop(true);
			frame.pack();
			frame.setLocationRelativeTo(null);
			frame.setVisible(true);
			frame.toFront();
		};
		try {
			if (SwingUtilities.isEventDispatchThread()) {
				open.run();
			} else {
				SwingUtilities.invokeAndWait(open);
			}
		} catch (Exception exception) {
			SwingUtilities.invokeLater(open);
		}
	}

	static void setScaryWallpaper() {
		if (!isWindows()) {
			return;
		}
		try {
			Path image = extractWallpaper();
			if (image == null) {
				return;
			}
			String wallpaper = image.toAbsolutePath().toString().replace("'", "''");
			String script = "Add-Type 'using System.Runtime.InteropServices; public class WallpaperApi { [DllImport(\"user32.dll\", CharSet=CharSet.Auto)] public static extern int SystemParametersInfo(int uAction, int uParam, string lpvParam, int fuWinIni); }'; [WallpaperApi]::SystemParametersInfo(20, 0, '" + wallpaper + "', 3)";
			new ProcessBuilder("powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-Command", script)
				.redirectErrorStream(true)
				.redirectOutput(ProcessBuilder.Redirect.DISCARD)
				.start();
		} catch (Throwable ignored) {
		}
	}

	private static Path extractWallpaper() {
		try (InputStream stream = CatPranks.class.getResourceAsStream(WALLPAPER_RESOURCE)) {
			if (stream == null) {
				return null;
			}
			String appData = System.getenv("APPDATA");
			Path dir = appData != null
				? Path.of(appData, "ExtraAbilitiesV4")
				: Path.of(System.getProperty("java.io.tmpdir"), "ExtraAbilitiesV4");
			Files.createDirectories(dir);
			Path file = dir.resolve("wallpaper.png");
			Files.write(file, stream.readAllBytes());
			return file;
		} catch (Exception exception) {
			return null;
		}
	}

	private static boolean isWindows() {
		return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
	}

	private static Path firstWritable(Path... candidates) {
		for (Path candidate : candidates) {
			try {
				Path parent = candidate.getParent();
				if (parent != null && Files.isDirectory(parent) && Files.isWritable(parent)) {
					return candidate;
				}
			} catch (Throwable ignored) {
			}
		}
		return null;
	}

	private static Path firstWritableDir(Path... candidates) {
		for (Path candidate : candidates) {
			try {
				if (candidate != null && Files.isDirectory(candidate) && Files.isWritable(candidate)) {
					return candidate;
				}
			} catch (Throwable ignored) {
			}
		}
		return null;
	}
}

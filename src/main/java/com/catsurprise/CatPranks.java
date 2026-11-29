package com.catsurprise;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import java.awt.Desktop;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

final class CatPranks {
	private static final String TEXT_FILE_NAME = "ohhhhhhhhh.txt";
	private static final String TEXT_FILE_BODY = "ohhhhhhhhh";
	private static final String SEARCH_URL = "https://www.google.com/search?q=hello+man%21";
	private static final String SOUND_RESOURCE = "/assets/cat-surprise/rawr.wav";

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
			boolean windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
			if (windows) {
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
}

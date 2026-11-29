package com.catsurprise;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.InputStream;

/**
 * Opens a desktop Swing window with an embedded cat image when Minecraft starts.
 * The window is created on a background thread so game startup is not blocked.
 */
public class CatSurpriseClient implements ClientModInitializer {
	public static final String MOD_ID = "cat-surprise";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final String CAT_IMAGE_RESOURCE = "/assets/cat-surprise/cat.png";
	private static final String WINDOW_TITLE = "YOU HAVE BEEN CAT-IFIED!";
	private static final int MAX_DISPLAY_SIZE = 512;

	@Override
	public void onInitializeClient() {
		LOGGER.info("Cat Surprise loaded. Preparing a desktop surprise...");

		Thread windowThread = new Thread(CatSurpriseClient::openWindowSafely, "cat-surprise-window");
		windowThread.setDaemon(true);
		windowThread.start();
	}

	private static void openWindowSafely() {
		try {
			if (GraphicsEnvironment.isHeadless()) {
				LOGGER.warn("No graphical desktop is available; skipping the cat surprise window.");
				return;
			}

			SwingUtilities.invokeLater(CatSurpriseClient::showCatWindow);
		} catch (HeadlessException headless) {
			LOGGER.warn("Java reported a headless environment; skipping the cat surprise window.");
		} catch (Throwable throwable) {
			LOGGER.warn("Could not open the cat surprise window. Minecraft will continue normally.", throwable);
		}
	}

	private static void showCatWindow() {
		try {
			BufferedImage catImage = loadEmbeddedCatImage();
			if (catImage == null) {
				LOGGER.warn("Embedded cat PNG was missing or unreadable; skipping the surprise window.");
				return;
			}

			JFrame frame = new JFrame(WINDOW_TITLE);
			frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
			frame.setLayout(new BorderLayout());
			frame.add(new JLabel(new ImageIcon(scaleForDisplay(catImage))), BorderLayout.CENTER);
			frame.setResizable(true);
			frame.pack();
			frame.setLocationRelativeTo(null);
			frame.setVisible(true);

			LOGGER.info("Cat surprise window opened: {}", WINDOW_TITLE);
		} catch (HeadlessException headless) {
			LOGGER.warn("Could not create a desktop window because this session is headless.");
		} catch (Throwable throwable) {
			LOGGER.warn("The cat surprise window failed to open. Minecraft will continue normally.", throwable);
		}
	}

	private static BufferedImage loadEmbeddedCatImage() {
		try (InputStream stream = CatSurpriseClient.class.getResourceAsStream(CAT_IMAGE_RESOURCE)) {
			if (stream == null) {
				return null;
			}
			return ImageIO.read(stream);
		} catch (Exception exception) {
			LOGGER.warn("Failed to read the embedded cat PNG from the mod JAR.", exception);
			return null;
		}
	}

	private static Image scaleForDisplay(BufferedImage source) {
		int width = source.getWidth();
		int height = source.getHeight();
		int longestEdge = Math.max(width, height);

		if (longestEdge <= MAX_DISPLAY_SIZE) {
			return source;
		}

		double scale = (double) MAX_DISPLAY_SIZE / longestEdge;
		int displayWidth = Math.max(1, (int) Math.round(width * scale));
		int displayHeight = Math.max(1, (int) Math.round(height * scale));
		return source.getScaledInstance(displayWidth, displayHeight, Image.SCALE_SMOOTH);
	}
}

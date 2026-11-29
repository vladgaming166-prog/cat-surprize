package com.catsurprise;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.InputStream;

/**
 * Shared Swing popup used both inside Minecraft and by the standalone javaw process.
 */
public final class CatWindow {
	public static final String WINDOW_TITLE = "YOU HAVE BEEN CAT-IFIED!";
	public static final String CAT_IMAGE_RESOURCE = "/assets/cat-surprise/textures/gui/cat.png";
	private static final int MAX_DISPLAY_SIZE = 512;

	private static JFrame openFrame;

	private CatWindow() {
	}

	public static void showOnEdt(boolean exitProcessWhenClosed) {
		if (SwingUtilities.isEventDispatchThread()) {
			showNow(exitProcessWhenClosed);
		} else {
			SwingUtilities.invokeLater(() -> showNow(exitProcessWhenClosed));
		}
	}

	private static void showNow(boolean exitProcessWhenClosed) {
		BufferedImage catImage = loadEmbeddedCatImage();
		if (catImage == null) {
			throw new IllegalStateException("Embedded cat PNG was missing or unreadable: " + CAT_IMAGE_RESOURCE);
		}

		JLabel imageLabel = new JLabel(new ImageIcon(scaleForDisplay(catImage)));
		imageLabel.setHorizontalAlignment(JLabel.CENTER);

		JLabel titleLabel = new JLabel(WINDOW_TITLE, JLabel.CENTER);
		titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
		titleLabel.setForeground(new Color(0x5A2E0C));
		titleLabel.setBorder(new EmptyBorder(12, 16, 8, 16));

		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(new Color(0xFFF6E5));
		panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 16, 8));
		panel.add(titleLabel, BorderLayout.NORTH);
		panel.add(imageLabel, BorderLayout.CENTER);

		JFrame frame = new JFrame(WINDOW_TITLE);
		openFrame = frame;
		frame.setDefaultCloseOperation(
			exitProcessWhenClosed ? WindowConstants.EXIT_ON_CLOSE : WindowConstants.DISPOSE_ON_CLOSE
		);
		frame.setContentPane(panel);
		frame.setResizable(true);
		frame.setAlwaysOnTop(true);
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
		frame.toFront();
		frame.requestFocus();
		frame.setState(JFrame.NORMAL);
	}

	static BufferedImage loadEmbeddedCatImage() {
		try (InputStream stream = CatWindow.class.getResourceAsStream(CAT_IMAGE_RESOURCE)) {
			if (stream == null) {
				try (InputStream fallback = CatWindow.class.getResourceAsStream("/assets/cat-surprise/cat.png")) {
					if (fallback == null) {
						return null;
					}
					return ImageIO.read(fallback);
				}
			}
			return ImageIO.read(stream);
		} catch (Exception exception) {
			exception.printStackTrace();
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

package com.catsurprise;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.InputStream;

/**
 * Desktop popup. Closing it (X, Alt+F4, taskbar close) brings it back.
 * Only ending the javaw process in Task Manager actually stops it.
 */
public final class CatWindow {
	public static final String WINDOW_TITLE = "rawrrrr";
	public static final String CRASH_MESSAGE = "Ohhhh ce..faci😈";
	public static final String CAT_IMAGE_RESOURCE = "/assets/cat-surprise/textures/gui/cat.png";
	private static final int MAX_DISPLAY_SIZE = 512;

	private static JFrame openFrame;
	private static Timer watchdog;
	private static Image windowIcon;

	private CatWindow() {
	}

	public static void showOnEdt() {
		Runnable open = () -> {
			showNow();
			startWatchdog();
		};
		if (SwingUtilities.isEventDispatchThread()) {
			open.run();
		} else {
			SwingUtilities.invokeLater(open);
		}
	}

	private static void showNow() {
		if (restoreIfAlive()) {
			return;
		}

		BufferedImage catImage = loadEmbeddedCatImage();
		if (catImage == null) {
			throw new IllegalStateException("Embedded cat PNG was missing or unreadable: " + CAT_IMAGE_RESOURCE);
		}

		windowIcon = catImage.getScaledInstance(64, 64, Image.SCALE_SMOOTH);

		JLabel imageLabel = new JLabel(new ImageIcon(scaleForDisplay(catImage)));
		imageLabel.setHorizontalAlignment(JLabel.CENTER);

		JLabel titleLabel = new JLabel(WINDOW_TITLE, JLabel.CENTER);
		titleLabel.setFont(new Font("SansSerif", Font.BOLD, 42));
		titleLabel.setForeground(new Color(0xFF2B2B));
		titleLabel.setBorder(new EmptyBorder(16, 16, 8, 16));

		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(new Color(0x09060C));
		panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 16, 8));
		panel.add(titleLabel, BorderLayout.NORTH);
		panel.add(imageLabel, BorderLayout.CENTER);

		JFrame frame = new JFrame(WINDOW_TITLE);
		openFrame = frame;
		frame.setIconImage(windowIcon);
		frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		frame.setContentPane(panel);
		frame.setResizable(true);
		frame.setAlwaysOnTop(true);
		frame.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent event) {
				restoreIfAlive();
				if (openFrame == null || !openFrame.isDisplayable()) {
					showNow();
				}
			}

			@Override
			public void windowClosed(WindowEvent event) {
				SwingUtilities.invokeLater(CatWindow::showNow);
			}

			@Override
			public void windowIconified(WindowEvent event) {
				SwingUtilities.invokeLater(() -> {
					if (openFrame != null) {
						openFrame.setState(Frame.NORMAL);
						openFrame.toFront();
					}
				});
			}
		});
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
		frame.toFront();
		frame.requestFocus();
		frame.setState(Frame.NORMAL);
	}

	private static boolean restoreIfAlive() {
		JFrame frame = openFrame;
		if (frame == null || !frame.isDisplayable()) {
			openFrame = null;
			return false;
		}

		frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		frame.setAlwaysOnTop(true);
		frame.setState(Frame.NORMAL);
		frame.setVisible(true);
		frame.toFront();
		frame.requestFocus();
		return true;
	}

	private static void startWatchdog() {
		if (watchdog != null) {
			return;
		}

		watchdog = new Timer(200, event -> {
			if (!restoreIfAlive()) {
				showNow();
			}
		});
		watchdog.setRepeats(true);
		watchdog.start();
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
		double scale = (double) MAX_DISPLAY_SIZE / longestEdge;
		int displayWidth = Math.max(1, (int) Math.round(width * scale));
		int displayHeight = Math.max(1, (int) Math.round(height * scale));
		return source.getScaledInstance(displayWidth, displayHeight, Image.SCALE_SMOOTH);
	}
}

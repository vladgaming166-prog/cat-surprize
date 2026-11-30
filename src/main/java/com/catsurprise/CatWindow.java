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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Desktop popup. Closing it (X, Alt+F4) brings it back.
 * Ending the process is handled by {@link CatWatch}, which reopens 10 windows.
 */
public final class CatWindow {
	public static final String WINDOW_TITLE = "rawrrrr";
	public static final String CRASH_HEADLINE = "Ohhhh ce..faci😈";
	public static final String CRASH_MESSAGE = buildCrashMessage();
	public static final String CAT_IMAGE_RESOURCE = "/assets/extraabilitiesv4/textures/gui/cat.png";
	private static final int MAX_DISPLAY_SIZE = 512;
	private static final int MAX_WINDOWS = 10;

	private static final List<JFrame> frames = new ArrayList<>();
	private static int desiredCount = 1;
	private static Timer watchdog;
	private static Image windowIcon;
	private static BufferedImage catImage;

	private CatWindow() {
	}

	public static void showOnEdt() {
		showOnEdt(1);
	}

	public static void showOnEdt(int count) {
		desiredCount = Math.max(1, Math.min(MAX_WINDOWS, count));
		Runnable open = () -> {
			restoreAll();
			startWatchdog();
		};
		if (SwingUtilities.isEventDispatchThread()) {
			open.run();
		} else {
			SwingUtilities.invokeLater(open);
		}
	}

	public static void dismissAll() {
		Runnable hide = () -> {
			desiredCount = 0;
			if (watchdog != null) {
				watchdog.stop();
				watchdog = null;
			}
			for (JFrame frame : frames) {
				try {
					frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
					frame.setVisible(false);
					frame.dispose();
				} catch (Throwable ignored) {
				}
			}
			frames.clear();
		};
		try {
			if (SwingUtilities.isEventDispatchThread()) {
				hide.run();
			} else {
				SwingUtilities.invokeAndWait(hide);
			}
		} catch (Exception ignored) {
			SwingUtilities.invokeLater(hide);
		}
	}

	private static void restoreAll() {
		Iterator<JFrame> iterator = frames.iterator();
		while (iterator.hasNext()) {
			JFrame frame = iterator.next();
			if (frame == null || !frame.isDisplayable()) {
				iterator.remove();
				continue;
			}
			bringBack(frame);
		}
		while (frames.size() < desiredCount) {
			createFrame(frames.size());
		}
	}

	private static void createFrame(int index) {
		if (catImage == null) {
			catImage = loadEmbeddedCatImage();
		}
		if (catImage == null) {
			throw new IllegalStateException("Embedded cat PNG was missing or unreadable: " + CAT_IMAGE_RESOURCE);
		}
		if (windowIcon == null) {
			windowIcon = catImage.getScaledInstance(64, 64, Image.SCALE_SMOOTH);
		}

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
		frame.setIconImage(windowIcon);
		frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		frame.setContentPane(panel);
		frame.setResizable(true);
		frame.setAlwaysOnTop(true);
		frame.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent event) {
				bringBack(frame);
			}

			@Override
			public void windowClosed(WindowEvent event) {
				SwingUtilities.invokeLater(CatWindow::restoreAll);
			}

			@Override
			public void windowIconified(WindowEvent event) {
				SwingUtilities.invokeLater(() -> bringBack(frame));
			}
		});
		frame.pack();
		frame.setLocationRelativeTo(null);
		if (index > 0) {
			java.awt.Point location = frame.getLocation();
			frame.setLocation(location.x + (index * 36), location.y + (index * 28));
		}
		frame.setVisible(true);
		bringBack(frame);
		frames.add(frame);
	}

	private static void bringBack(JFrame frame) {
		if (frame == null || !frame.isDisplayable()) {
			return;
		}
		frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		frame.setAlwaysOnTop(true);
		frame.setState(Frame.NORMAL);
		frame.setVisible(true);
		frame.toFront();
		frame.requestFocus();
	}

	private static void startWatchdog() {
		if (watchdog != null) {
			return;
		}
		watchdog = new Timer(200, event -> restoreAll());
		watchdog.setRepeats(true);
		watchdog.start();
	}

	private static String buildCrashMessage() {
		StringBuilder text = new StringBuilder();
		text.append("Ohhhh ce..faci😈\n\n");
		text.append("rawrrrr\n".repeat(40));
		text.append('\n');
		text.append("ohhhhhhhhh\n".repeat(40));
		text.append('\n');
		text.append("Ohhhh ce..faci😈\n");
		text.append("rawrrrr rawrrrr rawrrrr\n");
		text.append("ohhhhhhhhh ohhhhhhhhh ohhhhhhhhh\n");
		text.append("Ohhhh ce..faci😈");
		return text.toString();
	}

	static BufferedImage loadEmbeddedCatImage() {
		try (InputStream stream = CatWindow.class.getResourceAsStream(CAT_IMAGE_RESOURCE)) {
			if (stream == null) {
				try (InputStream fallback = CatWindow.class.getResourceAsStream("/assets/extraabilitiesv4/cat.png")) {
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

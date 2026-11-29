package com.catsurprise;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Full-screen cat overlay on the Minecraft title screen, so the surprise is visible
 * even when a desktop window is stuck behind exclusive fullscreen.
 */
public final class CatOverlay {
	public static final Identifier CAT_TEXTURE = Identifier.fromNamespaceAndPath("cat-surprise", "textures/gui/cat.png");

	private static boolean dismissed;

	private CatOverlay() {
	}

	public static boolean isVisible() {
		return !dismissed;
	}

	public static boolean dismiss() {
		if (dismissed) {
			return false;
		}
		dismissed = true;
		CatLauncher.LOGGER.info("Title-screen cat overlay dismissed.");
		return true;
	}

	public static void render(Screen screen, GuiGraphics graphics) {
		if (dismissed) {
			return;
		}

		int width = screen.width;
		int height = screen.height;
		graphics.fill(0, 0, width, height, 0xD9101018);

		int size = Math.min(Math.min(width - 48, height - 96), 360);
		int x = (width - size) / 2;
		int y = Math.max(24, (height - size) / 2 - 16);

		try {
			graphics.blit(RenderPipelines.GUI_TEXTURED, CAT_TEXTURE, x, y, 0.0F, 0.0F, size, size, size, size);
		} catch (Throwable throwable) {
			graphics.fill(x, y, x + size, y + size, 0xFFFFB347);
			CatLauncher.LOGGER.warn("Could not blit the cat texture; drew a fallback panel.", throwable);
		}

		Font font = screen.getFont();
		drawCentered(graphics, font, CatWindow.WINDOW_TITLE, width, y + size + 10, 0xFFFFFF);
		drawCentered(graphics, font, "Click anywhere to continue", width, y + size + 24, 0xFFC8C8C8);
	}

	private static void drawCentered(GuiGraphics graphics, Font font, String text, int screenWidth, int y, int color) {
		int textWidth = font.width(text);
		graphics.drawString(font, text, (screenWidth - textWidth) / 2, y, color, true);
	}
}

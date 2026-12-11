package com.remindme;

import java.awt.Color;
import java.awt.Graphics2D;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The mark drawn over a reminder's icon, with a black outline so it reads on any background.
 * Sized from the graphics' current font, so it scales with it.
 */
@RequiredArgsConstructor
public enum ReminderMark
{
	/** Yellow "!": something to do now. */
	READY(Color.YELLOW),
	/** Red "!": something is missing. */
	MISSING(Color.RED);

	static final int OUTLINE = 1;
	private static final String EXCLAMATION = "!";

	@Getter
	private final Color color;

	/**
	 * Draws the mark with its bottom-left corner (outline included) at {@code x}, {@code bottom},
	 * using the graphics' current font.
	 */
	void drawBottomLeft(Graphics2D graphics, int x, int bottom)
	{
		int textX = x + OUTLINE;
		int baseline = bottom - OUTLINE;
		graphics.setColor(Color.BLACK);
		graphics.drawString(EXCLAMATION, textX - OUTLINE, baseline);
		graphics.drawString(EXCLAMATION, textX + OUTLINE, baseline);
		graphics.drawString(EXCLAMATION, textX, baseline - OUTLINE);
		graphics.drawString(EXCLAMATION, textX, baseline + OUTLINE);
		graphics.setColor(color);
		graphics.drawString(EXCLAMATION, textX, baseline);
	}
}

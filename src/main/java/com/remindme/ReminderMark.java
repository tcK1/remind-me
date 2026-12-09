package com.remindme;

import java.awt.Color;
import java.awt.FontMetrics;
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
	READY(Color.YELLOW, false),
	/** Red "!": something is missing. */
	MISSING(Color.RED, false),
	/** Light blue "!": a status effect to cure. */
	CURE(new Color(90, 200, 255), false),
	/** Orange "!": jewellery to put on. */
	EQUIP(new Color(255, 140, 0), false),
	/** Green "^": a boost to use. */
	BOOST(Color.GREEN, true),
	/** Orange swap arrows: equipment to switch for another. */
	SWAP(EQUIP.color, false, new String[]{
		"..########",
		"..#.......",
		"#####..#..",
		".###..###.",
		"..#..#####",
		".......#..",
		"########..",
	});

	static final int OUTLINE = 1;
	private static final String EXCLAMATION = "!";

	@Getter
	private final Color color;
	private final boolean arrow;
	// Pixel art drawn in units like the "^", one string per row with "#" filled, or null for none.
	private final String[] pixels;

	ReminderMark(Color color, boolean arrow)
	{
		this(color, arrow, null);
	}

	/**
	 * Draws the mark with its bottom-left corner (outline included) at {@code x}, {@code bottom},
	 * using the graphics' current font.
	 */
	void drawBottomLeft(Graphics2D graphics, int x, int bottom)
	{
		if (arrow)
		{
			drawArrow(graphics, x, bottom);
			return;
		}
		if (pixels != null)
		{
			drawPixels(graphics, x, bottom);
			return;
		}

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

	// The "^" is pixel art: a chevron ARROW_HALF units each side of its tip, ARROW_THICKNESS units thick.
	// A unit is a block of pixels that grows with the font, so it stays crisp at any size.
	private static final int ARROW_HALF = 2;
	private static final int ARROW_THICKNESS = 2;
	// Font ascent per unit: at RuneLite's usual font size a unit is one pixel.
	private static final int ASCENT_PER_UNIT = 11;

	private static int unit(FontMetrics metrics)
	{
		return Math.max(1, Math.round(metrics.getAscent() / (float) ASCENT_PER_UNIT));
	}

	private void drawArrow(Graphics2D graphics, int x, int bottom)
	{
		FontMetrics metrics = graphics.getFontMetrics();
		int unit = unit(metrics);
		int height = (ARROW_HALF + ARROW_THICKNESS) * unit;
		int left = x + OUTLINE;
		int top = bottom - OUTLINE - height;

		// Outline first, like the "!": the shape shifted one pixel each way, in black.
		graphics.setColor(Color.BLACK);
		fillChevron(graphics, left - OUTLINE, top, unit);
		fillChevron(graphics, left + OUTLINE, top, unit);
		fillChevron(graphics, left, top - OUTLINE, unit);
		fillChevron(graphics, left, top + OUTLINE, unit);
		graphics.setColor(color);
		fillChevron(graphics, left, top, unit);
	}

	private void drawPixels(Graphics2D graphics, int x, int bottom)
	{
		int unit = unit(graphics.getFontMetrics());
		int left = x + OUTLINE;
		int top = bottom - OUTLINE - pixels.length * unit;

		// Outlined like the "!": the shape shifted one pixel each way, in black, then the shape in colour.
		graphics.setColor(Color.BLACK);
		fillPixels(graphics, left - OUTLINE, top, unit);
		fillPixels(graphics, left + OUTLINE, top, unit);
		fillPixels(graphics, left, top - OUTLINE, unit);
		fillPixels(graphics, left, top + OUTLINE, unit);
		graphics.setColor(color);
		fillPixels(graphics, left, top, unit);
	}

	private void fillPixels(Graphics2D graphics, int left, int top, int unit)
	{
		for (int row = 0; row < pixels.length; row++)
		{
			String line = pixels[row];
			for (int column = 0; column < line.length(); column++)
			{
				if (line.charAt(column) == '#')
				{
					graphics.fillRect(left + column * unit, top + row * unit, unit, unit);
				}
			}
		}
	}

	private static void fillChevron(Graphics2D graphics, int left, int top, int unit)
	{
		for (int column = 0; column <= 2 * ARROW_HALF; column++)
		{
			int drop = Math.abs(column - ARROW_HALF);
			graphics.fillRect(left + column * unit, top + drop * unit, unit, ARROW_THICKNESS * unit);
		}
	}
}

package com.remindme;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import lombok.Setter;
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

/**
 * A movable overlay showing a reminder's icon with its mark over the bottom-left corner, at a size set in the plugin config
 * (unlike infoboxes, which all share RuneLite's infobox size).
 */
public class ReminderOverlay extends Overlay
{
	// The RuneScape bold font's size relative to the icon, so the "!" scales with it.
	private static final float MARK_SIZE_RATIO = 0.75f;

	private final String name;
	private final Client client;
	private final TooltipManager tooltipManager;
	private final RemindMeConfig config;
	private final FlashAnimation flashAnimation;

	// The mark's font at the size it was last drawn, so it's only derived again when the size changes.
	private Font markFont;

	@Setter
	private BufferedImage icon;
	@Setter
	private ReminderMark mark = ReminderMark.READY;
	@Setter
	private String tooltip;
	@Setter
	private boolean flash;
	@Setter
	private boolean visible;
	// Drawn by the group overlay instead of on its own.
	@Setter
	private boolean grouped;
	// Drawn beside the bank by the bank overlay instead, which wins over grouped.
	@Setter
	private boolean besideBank;

	/**
	 * @param name unique per reminder, it's where RuneLite saves the overlay's position
	 */
	public ReminderOverlay(Plugin plugin, String name, Client client, TooltipManager tooltipManager,
		RemindMeConfig config, FlashAnimation flashAnimation)
	{
		super(plugin);
		this.name = name;
		this.client = client;
		this.tooltipManager = tooltipManager;
		this.config = config;
		this.flashAnimation = flashAnimation;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public String getName()
	{
		return name;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (grouped || besideBank || !isShowing())
		{
			return null;
		}

		Dimension size = paint(graphics);
		Point mouse = client.getMouseCanvasPosition();
		if (tooltip != null && mouse != null && getBounds().contains(mouse.getX(), mouse.getY()))
		{
			tooltipManager.add(new Tooltip(tooltip));
		}
		return size;
	}

	boolean isShowing()
	{
		return visible && icon != null;
	}

	boolean isShowingInGroup()
	{
		return grouped && !besideBank && isShowing();
	}

	boolean isShowingBesideBank()
	{
		return besideBank && isShowing();
	}

	String getTooltip()
	{
		return tooltip;
	}

	/**
	 * Draws the icon and "!" with the top-left corner at the origin, and returns the size drawn.
	 */
	Dimension paint(Graphics2D graphics)
	{
		int size = config.overlayIconSize();
		double scale = size / (double) Math.max(icon.getWidth(), icon.getHeight());
		int iconWidth = (int) Math.round(icon.getWidth() * scale);
		int iconHeight = (int) Math.round(icon.getHeight() * scale);

		float fontSize = size * MARK_SIZE_RATIO;
		if (markFont == null || markFont.getSize2D() != fontSize)
		{
			markFont = FontManager.getRunescapeBoldFont().deriveFont(fontSize);
		}
		graphics.setFont(markFont);

		Composite originalComposite = graphics.getComposite();
		Object originalInterpolation = graphics.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
		float opacity = flash ? flashAnimation.currentOpacity() : 1f;
		graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
		// Keep the game's pixel art crisp when scaling it up.
		graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

		graphics.drawImage(icon, 0, 0, iconWidth, iconHeight, null);
		mark.drawBottomLeft(graphics, 0, iconHeight);

		graphics.setComposite(originalComposite);
		if (originalInterpolation != null)
		{
			graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, originalInterpolation);
		}

		return new Dimension(iconWidth, iconHeight);
	}
}

package com.remindme;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.infobox.InfoBox;
import net.runelite.client.util.ImageUtil;

/**
 * An infobox showing an icon with a mark ("!" or "^") over it, telling what kind of reminder it is.
 * The mark is drawn into the image, over the icon's bottom-left corner.
 * <p>
 * RuneLite shrinks infobox images bigger than its infobox size, which would shrink the mark with them, and by a
 * different amount per icon: item pictures are bigger than spell icons. So the icon is shrunk here first and the
 * mark drawn on top, at its real size, the same for every reminder.
 */
public class ReminderInfoBox extends InfoBox
{
	/** Fade step for a fully opaque image. Step 0 is fully transparent. */
	public static final int OPAQUE = 20;

	// Per mark, indexed by fade step from fully transparent to OPAQUE. Built when a mark is first shown, as a
	// reminder only ever shows one or two of them.
	private final Map<ReminderMark, BufferedImage[]> images = new EnumMap<>(ReminderMark.class);
	// The icon shrunk to fit, which the images are drawn from.
	private BufferedImage fitted;
	private ReminderMark mark = ReminderMark.READY;
	private int fadeStep = OPAQUE;

	private final String name;

	private BufferedImage icon;
	private int maxSize;

	/**
	 * @param name unique per reminder: RuneLite keeps which infobox group each infobox is in by its name
	 */
	public ReminderInfoBox(Plugin plugin, String name)
	{
		super(null, plugin);
		this.name = name;
	}

	/**
	 * Sets the icon the mark is drawn over, shrunk to fit {@code maxSize}, RuneLite's infobox size.
	 * Returns whether the image changed.
	 */
	public boolean setIcon(BufferedImage icon, int maxSize)
	{
		this.icon = icon;
		this.maxSize = maxSize;
		fitted = fit(icon, maxSize);
		images.clear();
		return applyImage();
	}

	/**
	 * Redraws the image when RuneLite's infobox size has changed. Returns whether the image changed.
	 */
	public boolean setMaxSize(int maxSize)
	{
		return icon != null && maxSize != this.maxSize && setIcon(icon, maxSize);
	}

	/**
	 * Sets the mark drawn over the icon. Returns whether the image changed.
	 */
	public boolean setMark(ReminderMark mark)
	{
		if (this.mark == mark)
		{
			return false;
		}
		this.mark = mark;
		return applyImage();
	}

	/**
	 * Sets how faded the infobox is, from 0 (invisible) to {@link #OPAQUE}. Returns whether the image changed.
	 */
	public boolean setFadeStep(int fadeStep)
	{
		fadeStep = Math.max(0, Math.min(OPAQUE, fadeStep));
		if (this.fadeStep == fadeStep)
		{
			return false;
		}
		this.fadeStep = fadeStep;
		return applyImage();
	}

	@Override
	public String getName()
	{
		return name;
	}

	@Override
	public String getText()
	{
		return null;
	}

	@Override
	public Color getTextColor()
	{
		return mark.getColor();
	}

	private boolean applyImage()
	{
		if (fitted == null)
		{
			return false;
		}
		BufferedImage[] steps = images.computeIfAbsent(mark, each -> fadeSteps(withMark(fitted, each)));
		BufferedImage image = steps[fadeStep];
		if (image == getImage())
		{
			return false;
		}
		setImage(image);
		return true;
	}

	private static BufferedImage[] fadeSteps(BufferedImage image)
	{
		BufferedImage[] steps = new BufferedImage[OPAQUE + 1];
		for (int step = 0; step < OPAQUE; step++)
		{
			float alpha = step / (float) OPAQUE;
			BufferedImage faded = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
			Graphics2D graphics = faded.createGraphics();
			graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			graphics.drawImage(image, 0, 0, null);
			graphics.dispose();
			steps[step] = faded;
		}
		steps[OPAQUE] = image;
		return steps;
	}

	/**
	 * Shrinks {@code icon} to fit in a {@code maxSize} square, keeping its proportions, as RuneLite would.
	 */
	private static BufferedImage fit(BufferedImage icon, int maxSize)
	{
		maxSize = Math.max(2, maxSize);
		if (icon.getWidth() <= maxSize && icon.getHeight() <= maxSize)
		{
			return icon;
		}
		double scale = Math.min(maxSize / (double) icon.getWidth(), maxSize / (double) icon.getHeight());
		return ImageUtil.resizeImage(icon, Math.max(1, (int) (icon.getWidth() * scale)),
			Math.max(1, (int) (icon.getHeight() * scale)));
	}

	private static BufferedImage withMark(BufferedImage icon, ReminderMark mark)
	{
		BufferedImage image = new BufferedImage(icon.getWidth(), icon.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		graphics.drawImage(icon, 0, 0, null);
		graphics.setFont(FontManager.getRunescapeBoldFont());
		mark.drawBottomLeft(graphics, 0, icon.getHeight());
		graphics.dispose();
		return image;
	}
}

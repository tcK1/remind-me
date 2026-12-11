package com.remindme;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.ComponentOrientation;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

/**
 * One movable overlay that draws every grouped reminder showing right now in rows or columns,
 * like the infobox bar, wrapping to a new line after the configured number. Each reminder keeps its own tooltip.
 */
public class ReminderGroupOverlay extends Overlay
{
	private final Client client;
	private final TooltipManager tooltipManager;
	private final RemindMeConfig config;
	// In creation order, which is the order they're drawn in. Changed on start/stop, read while rendering.
	private final List<ReminderOverlay> members = new CopyOnWriteArrayList<>();

	ReminderGroupOverlay(Plugin plugin, Client client, TooltipManager tooltipManager, RemindMeConfig config)
	{
		super(plugin);
		this.client = client;
		this.tooltipManager = tooltipManager;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public String getName()
	{
		return "remindMeGroup";
	}

	void addMember(ReminderOverlay member)
	{
		members.add(member);
	}

	void removeMember(ReminderOverlay member)
	{
		members.remove(member);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		boolean horizontal = config.overlayGroupOrientation() == ComponentOrientation.HORIZONTAL;
		int gap = config.overlayGroupGap();
		int perLine = Math.max(1, config.overlayGroupWrap());
		Point mouse = client.getMouseCanvasPosition();
		Rectangle bounds = getBounds();

		// Reminders run along a line (a row, or a column when vertical), starting a new line after perLine.
		int along = 0;
		int lineStart = 0;
		int lineThickness = 0;
		int inLine = 0;
		int length = 0;
		for (ReminderOverlay member : members)
		{
			if (!member.isShowingInGroup())
			{
				continue;
			}
			if (inLine == perLine)
			{
				lineStart += lineThickness + gap;
				lineThickness = 0;
				along = 0;
				inLine = 0;
			}
			if (inLine > 0)
			{
				along += gap;
			}
			int x = horizontal ? along : lineStart;
			int y = horizontal ? lineStart : along;

			graphics.translate(x, y);
			Dimension size = member.paint(graphics);
			graphics.translate(-x, -y);

			String tooltip = member.getTooltip();
			if (tooltip != null && mouse != null
				&& new Rectangle(bounds.x + x, bounds.y + y, size.width, size.height).contains(mouse.getX(), mouse.getY()))
			{
				tooltipManager.add(new Tooltip(tooltip));
			}

			along += horizontal ? size.width : size.height;
			length = Math.max(length, along);
			lineThickness = Math.max(lineThickness, horizontal ? size.height : size.width);
			inLine++;
		}

		if (length == 0)
		{
			return null;
		}
		int thickness = lineStart + lineThickness;
		return horizontal ? new Dimension(length, thickness) : new Dimension(thickness, length);
	}
}

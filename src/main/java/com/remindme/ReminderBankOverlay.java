package com.remindme;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

/**
 * Draws the reminders placed beside the bank in a column just right of the bank interface, only while it's
 * open. The column wraps into another after the grouped overlay's per-line count, with its gap. Each reminder
 * keeps its own tooltip.
 */
public class ReminderBankOverlay extends Overlay
{
	private final Client client;
	private final TooltipManager tooltipManager;
	private final RemindMeConfig config;
	// In creation order, which is the order they're drawn in. Changed on start/stop, read while rendering.
	private final List<ReminderOverlay> members = new CopyOnWriteArrayList<>();

	ReminderBankOverlay(Plugin plugin, Client client, TooltipManager tooltipManager, RemindMeConfig config)
	{
		super(plugin);
		this.client = client;
		this.tooltipManager = tooltipManager;
		this.config = config;
		// Placed from the bank's position each frame, so it can't be dragged.
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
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
		Widget bank = client.getWidget(InterfaceID.Bankmain.UNIVERSE);
		if (bank == null || bank.isHidden())
		{
			return null;
		}
		Rectangle bankBounds = bank.getBounds();
		int gap = config.overlayGroupGap();
		int perColumn = Math.max(1, config.overlayGroupWrap());
		Point mouse = client.getMouseCanvasPosition();

		int left = bankBounds.x + bankBounds.width + gap;
		int top = bankBounds.y;
		int y = top;
		int columnWidth = 0;
		int inColumn = 0;
		for (ReminderOverlay member : members)
		{
			if (!member.isShowingBesideBank())
			{
				continue;
			}
			if (inColumn == perColumn)
			{
				left += columnWidth + gap;
				y = top;
				columnWidth = 0;
				inColumn = 0;
			}

			graphics.translate(left, y);
			Dimension size = member.paint(graphics);
			graphics.translate(-left, -y);

			String tooltip = member.getTooltip();
			if (tooltip != null && mouse != null
				&& new Rectangle(left, y, size.width, size.height).contains(mouse.getX(), mouse.getY()))
			{
				tooltipManager.add(new Tooltip(tooltip));
			}

			y += size.height + gap;
			columnWidth = Math.max(columnWidth, size.width);
			inColumn++;
		}
		return null;
	}
}

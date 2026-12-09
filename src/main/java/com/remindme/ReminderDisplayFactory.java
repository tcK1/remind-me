package com.remindme;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.client.config.RuneLiteConfig;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

/**
 * Creates {@link ReminderDisplay}s with everything they need injected.
 */
@Singleton
public class ReminderDisplayFactory
{
	@Inject
	private Client client;
	@Inject
	private RemindMeConfig config;
	@Inject
	private RuneLiteConfig runeLiteConfig;
	@Inject
	private InfoBoxManager infoBoxManager;

	@Inject
	private OverlayManager overlayManager;
	@Inject
	private TooltipManager tooltipManager;
	@Inject
	private FlashAnimation flashAnimation;

	private ReminderGroupOverlay groupOverlay;

	/**
	 * Adds the overlay that draws grouped reminders together. Call before creating any display.
	 */
	public void startUp(Plugin plugin)
	{
		groupOverlay = new ReminderGroupOverlay(plugin, client, tooltipManager, config);
		overlayManager.add(groupOverlay);
	}

	public void shutDown()
	{
		overlayManager.remove(groupOverlay);
		groupOverlay = null;
	}

	/**
	 * @param overlayName unique per reminder, it's where RuneLite saves the overlay's position
	 */
	public ReminderDisplay create(Plugin plugin, String overlayName)
	{
		return new ReminderDisplay(plugin, overlayName, client, config, runeLiteConfig, infoBoxManager, overlayManager,
			tooltipManager, flashAnimation, groupOverlay);
	}
}

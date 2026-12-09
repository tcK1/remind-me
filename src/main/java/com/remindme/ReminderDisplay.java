package com.remindme;

import java.awt.image.BufferedImage;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.client.config.RuneLiteConfig;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

/**
 * One reminder's infobox and overlay. Each tick the reminder says what, if anything, each of them shows.
 */
public class ReminderDisplay
{
	private final InfoBoxManager infoBoxManager;
	private final OverlayManager overlayManager;
	private final FlashAnimation flashAnimation;
	private final RemindMeConfig config;
	private final RuneLiteConfig runeLiteConfig;
	private final ReminderInfoBox infoBox;
	private final ReminderOverlay overlay;
	private final ReminderGroupOverlay groupOverlay;
	private final ReminderBankOverlay bankOverlay;

	private boolean infoBoxFlash;

	private boolean infoBoxShown;

	/**
	 * @param overlayName unique per reminder, it's where RuneLite saves the overlay's position
	 */
	public ReminderDisplay(Plugin plugin, String overlayName, Client client, RemindMeConfig config,
		RuneLiteConfig runeLiteConfig, InfoBoxManager infoBoxManager, OverlayManager overlayManager, TooltipManager tooltipManager,
		FlashAnimation flashAnimation, ReminderGroupOverlay groupOverlay, ReminderBankOverlay bankOverlay)
	{
		this.infoBoxManager = infoBoxManager;
		this.overlayManager = overlayManager;
		this.flashAnimation = flashAnimation;
		this.config = config;
		this.runeLiteConfig = runeLiteConfig;
		// Its own name per reminder, so right-click Detach moves just this one.
		this.infoBox = new ReminderInfoBox(plugin, overlayName);
		this.overlay = new ReminderOverlay(plugin, overlayName, client, tooltipManager, config, flashAnimation);
		overlayManager.add(overlay);
		this.groupOverlay = groupOverlay;
		groupOverlay.addMember(overlay);
		this.bankOverlay = bankOverlay;
		bankOverlay.addMember(overlay);
	}

	public void shutDown()
	{
		hide();
		overlayManager.remove(overlay);
		groupOverlay.removeMember(overlay);
		bankOverlay.removeMember(overlay);
	}

	public void setIcon(BufferedImage icon)
	{
		overlay.setIcon(icon);
		if (infoBox.setIcon(icon, runeLiteConfig.infoBoxSize()))
		{
			infoBoxManager.updateInfoBoxImage(infoBox);
		}
	}

	public boolean hasIcon()
	{
		return infoBox.getImage() != null;
	}

	/**
	 * Shows {@code shown} (or nothing, when null) as the configured display mode says, and hides the other display.
	 */
	public void show(Shown shown)
	{
		DisplayMode mode = config.displayMode();
		boolean asInfoBox = mode == DisplayMode.INFOBOX;
		showInInfoBox(asInfoBox ? shown : null);
		overlay.setBesideBank(false);
		overlay.setGrouped(mode == DisplayMode.GROUPED_OVERLAY);
		showInOverlay(asInfoBox ? null : shown);
	}

	/**
	 * Shows {@code shown} (or nothing, when null) beside the bank interface, while it's open, whatever the
	 * configured display mode.
	 */
	public void showBesideBank(Shown shown)
	{
		showInInfoBox(null);
		overlay.setBesideBank(true);
		showInOverlay(shown);
	}


	private void showInInfoBox(Shown shown)
	{
		if (shown == null || !hasIcon())
		{
			if (infoBoxShown)
			{
				infoBoxManager.removeInfoBox(infoBox);
				infoBoxShown = false;
			}
			return;
		}

		// Picks up a change to RuneLite's infobox size.
		boolean changed = infoBox.setMaxSize(runeLiteConfig.infoBoxSize());
		if (infoBox.setMark(shown.mark) || changed)
		{
			infoBoxManager.updateInfoBoxImage(infoBox);
		}
		infoBoxFlash = shown.flash;
		infoBox.setTooltip(shown.tooltip);
		if (!infoBoxShown)
		{
			infoBoxManager.addInfoBox(infoBox);
			infoBoxShown = true;
		}
	}

	private void showInOverlay(Shown shown)
	{
		overlay.setVisible(shown != null);
		if (shown != null)
		{
			overlay.setMark(shown.mark);
			overlay.setTooltip(shown.tooltip);
			overlay.setFlash(shown.flash);
		}
	}

	public void hide()
	{
		showInInfoBox(null);
		showInOverlay(null);
	}

	/**
	 * Fades the infobox for the flash animation. The overlay fades itself as it renders.
	 * Call on the client thread, every client tick.
	 */
	public void animate()
	{
		if (!infoBoxShown)
		{
			return;
		}
		int fadeStep = infoBoxFlash ? flashAnimation.currentFadeStep() : ReminderInfoBox.OPAQUE;
		if (infoBox.setFadeStep(fadeStep))
		{
			infoBoxManager.updateInfoBoxImage(infoBox);
		}
	}

	/**
	 * A reminder to show: the mark over its icon, its tooltip, and whether it flashes.
	 * {@code details} carries extra lines for the notification text.
	 */
	@AllArgsConstructor
	@Getter
	public static class Shown
	{
		final ReminderMark mark;
		final String tooltip;
		final boolean flash;
		public final List<String> details;

		public Shown(ReminderMark mark, String tooltip, boolean flash)
		{
			this(mark, tooltip, flash, List.of());
		}
	}
}

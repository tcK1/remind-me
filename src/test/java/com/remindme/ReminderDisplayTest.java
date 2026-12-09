package com.remindme;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.remindme.ReminderDisplay.Shown;
import java.awt.image.BufferedImage;
import net.runelite.api.Client;
import net.runelite.client.config.RuneLiteConfig;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class ReminderDisplayTest
{
	private static final Shown SHOWN = new Shown(ReminderMark.READY, "Cast it", true);

	private RemindMeConfig config;
	private InfoBoxManager infoBoxManager;
	private OverlayManager overlayManager;
	private ReminderGroupOverlay groupOverlay;
	private ReminderBankOverlay bankOverlay;
	private FlashAnimation flashAnimation;
	private ReminderDisplay display;
	private ReminderOverlay overlay;

	@Before
	public void setUp()
	{
		config = Fakes.config();
		RuneLiteConfig runeLiteConfig = mock(RuneLiteConfig.class);
		when(runeLiteConfig.infoBoxSize()).thenReturn(35);
		infoBoxManager = mock(InfoBoxManager.class);
		overlayManager = mock(OverlayManager.class);
		groupOverlay = mock(ReminderGroupOverlay.class);
		bankOverlay = mock(ReminderBankOverlay.class);
		flashAnimation = mock(FlashAnimation.class);
		display = new ReminderDisplay(mock(Plugin.class), "remindMeTest", mock(Client.class), config, runeLiteConfig,
			infoBoxManager, overlayManager, mock(TooltipManager.class), flashAnimation, groupOverlay, bankOverlay);
		ArgumentCaptor<ReminderOverlay> added = ArgumentCaptor.forClass(ReminderOverlay.class);
		verify(overlayManager).add(added.capture());
		overlay = added.getValue();
		verify(groupOverlay).addMember(overlay);
		verify(bankOverlay).addMember(overlay);
	}

	@Test
	public void besideTheBankWhateverTheMode()
	{
		mode(DisplayMode.INFOBOX);
		display.setIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB));
		display.showBesideBank(SHOWN);
		verify(infoBoxManager, never()).addInfoBox(any());
		assertTrue(overlay.isShowingBesideBank());
		assertFalse(overlay.isShowingInGroup());

		// Back to where the mode says.
		mode(DisplayMode.GROUPED_OVERLAY);
		display.show(SHOWN);
		assertFalse(overlay.isShowingBesideBank());
		assertTrue(overlay.isShowingInGroup());
	}

	@Test
	public void shutDownLeavesTheBankOverlay()
	{
		display.shutDown();
		verify(bankOverlay).removeMember(overlay);
	}

	private void mode(DisplayMode mode)
	{
		doReturn(mode).when(config).displayMode();
	}

	@Test
	public void overlayIsNamedAfterReminder()
	{
		assertEquals("remindMeTest", overlay.getName());
	}

	@Test
	public void infoBoxModeNeedsAnIcon()
	{
		mode(DisplayMode.INFOBOX);
		display.show(SHOWN);
		verify(infoBoxManager, never()).addInfoBox(any());
		display.setIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB));
		assertTrue(display.hasIcon());
		display.show(SHOWN);
		display.show(SHOWN);
		verify(infoBoxManager, times(1)).addInfoBox(any());
		assertFalse(overlay.isShowing());
	}

	@Test
	public void hidingInfoBoxRemovesIt()
	{
		mode(DisplayMode.INFOBOX);
		display.setIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB));
		display.show(SHOWN);
		display.show(null);
		verify(infoBoxManager).removeInfoBox(any());
	}

	@Test
	public void overlayModeShowsOverlayWithTooltip()
	{
		mode(DisplayMode.OVERLAY);
		display.setIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB));
		display.show(SHOWN);
		assertTrue(overlay.isShowing());
		assertFalse(overlay.isShowingInGroup());
		assertEquals("Cast it", overlay.getTooltip());
		verify(infoBoxManager, never()).addInfoBox(any());
	}

	@Test
	public void groupedModeShowsInGroup()
	{
		mode(DisplayMode.GROUPED_OVERLAY);
		display.setIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB));
		display.show(SHOWN);
		assertTrue(overlay.isShowingInGroup());
	}

	@Test
	public void switchingToOverlayRemovesInfoBox()
	{
		display.setIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB));
		mode(DisplayMode.INFOBOX);
		display.show(SHOWN);
		mode(DisplayMode.OVERLAY);
		display.show(SHOWN);
		verify(infoBoxManager).removeInfoBox(any());
		assertTrue(overlay.isShowing());
	}

	@Test
	public void hideHidesBoth()
	{
		mode(DisplayMode.OVERLAY);
		display.setIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB));
		display.show(SHOWN);
		display.hide();
		assertFalse(overlay.isShowing());
	}

	@Test
	public void animateFadesFlashingInfoBoxOnly()
	{
		mode(DisplayMode.INFOBOX);
		display.setIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB));
		display.animate();
		verify(flashAnimation, never()).currentFadeStep();

		when(flashAnimation.currentFadeStep()).thenReturn(5);
		display.show(SHOWN);
		display.animate();
		verify(infoBoxManager, atLeastOnce()).updateInfoBoxImage(any());

		display.show(new Shown(ReminderMark.READY, "Steady", false));
		display.animate();
		verify(flashAnimation, times(1)).currentFadeStep();
	}

	@Test
	public void shutDownRemovesOverlays()
	{
		display.shutDown();
		verify(overlayManager).remove(overlay);
		verify(groupOverlay).removeMember(overlay);
	}

	@Test
	public void shownWithoutDetailsHasNone()
	{
		assertNotNull(SHOWN.getDetails());
		assertTrue(SHOWN.getDetails().isEmpty());
		assertNull(new Shown(ReminderMark.READY, null, false).getTooltip());
	}
}

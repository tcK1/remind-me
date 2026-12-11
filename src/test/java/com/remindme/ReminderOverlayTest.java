package com.remindme;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import net.runelite.api.Client;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.components.ComponentOrientation;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;
import org.junit.Before;
import org.junit.Test;

public class ReminderOverlayTest
{
	private RemindMeConfig config;
	private Graphics2D graphics;

	@Before
	public void setUp()
	{
		config = Fakes.config();
		doReturn(32).when(config).overlayIconSize();
		graphics = new BufferedImage(400, 400, BufferedImage.TYPE_INT_ARGB).createGraphics();
	}

	private ReminderOverlay overlay(int width, int height, boolean visible, boolean grouped)
	{
		ReminderOverlay overlay = new ReminderOverlay(mock(Plugin.class), "remindMeTest", mock(Client.class),
			mock(TooltipManager.class), config, new FlashAnimation(config));
		overlay.setIcon(new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB));
		overlay.setVisible(visible);
		overlay.setGrouped(grouped);
		overlay.setFlash(true);
		return overlay;
	}

	@Test
	public void scalesIconToConfiguredSizeKeepingProportions()
	{
		Dimension size = overlay(16, 8, true, false).render(graphics);
		assertEquals(new Dimension(32, 16), size);
	}

	@Test
	public void drawsNothingWhenHiddenOrGrouped()
	{
		assertNull(overlay(16, 16, false, false).render(graphics));
		assertNull(overlay(16, 16, true, true).render(graphics));
	}

	@Test
	public void drawsNothingWithoutIcon()
	{
		ReminderOverlay overlay = overlay(16, 16, true, false);
		overlay.setIcon(null);
		assertNull(overlay.render(graphics));
	}

	@Test
	public void markScalesWithIconSize()
	{
		ReminderOverlay overlay = overlay(16, 16, true, false);
		assertNotNull(overlay.render(graphics));
		doReturn(64).when(config).overlayIconSize();
		assertEquals(new Dimension(64, 64), overlay.render(graphics));
	}

	@Test
	public void groupLaysOutRowsAndWraps()
	{
		doReturn(ComponentOrientation.HORIZONTAL).when(config).overlayGroupOrientation();
		doReturn(2).when(config).overlayGroupGap();
		doReturn(2).when(config).overlayGroupWrap();
		ReminderGroupOverlay group = new ReminderGroupOverlay(mock(Plugin.class), mock(Client.class),
			mock(TooltipManager.class), config);
		for (int i = 0; i < 3; i++)
		{
			group.addMember(overlay(16, 16, true, true));
		}
		group.addMember(overlay(16, 16, false, true));
		// Two per row: 32 + 2 + 32 wide, two rows of 32 with a gap.
		assertEquals(new Dimension(66, 66), group.render(graphics));
	}

	@Test
	public void groupLaysOutColumns()
	{
		doReturn(ComponentOrientation.VERTICAL).when(config).overlayGroupOrientation();
		doReturn(0).when(config).overlayGroupGap();
		doReturn(5).when(config).overlayGroupWrap();
		ReminderGroupOverlay group = new ReminderGroupOverlay(mock(Plugin.class), mock(Client.class),
			mock(TooltipManager.class), config);
		group.addMember(overlay(16, 16, true, true));
		group.addMember(overlay(16, 16, true, true));
		assertEquals(new Dimension(32, 64), group.render(graphics));
	}

	@Test
	public void emptyGroupDrawsNothing()
	{
		ReminderGroupOverlay group = new ReminderGroupOverlay(mock(Plugin.class), mock(Client.class),
			mock(TooltipManager.class), config);
		ReminderOverlay member = overlay(16, 16, true, true);
		group.addMember(member);
		group.removeMember(member);
		assertNull(group.render(graphics));
		assertEquals("remindMeGroup", group.getName());
	}

	private ReminderBankOverlay bankOverlay(Client client)
	{
		return new ReminderBankOverlay(mock(Plugin.class), client, mock(TooltipManager.class), config);
	}

	private ReminderOverlay besideBank(boolean visible)
	{
		ReminderOverlay overlay = overlay(16, 16, visible, true);
		overlay.setBesideBank(true);
		return overlay;
	}

	@Test
	public void besideBankOnlyDrawnByTheBankOverlay()
	{
		ReminderOverlay overlay = besideBank(true);
		assertNull(overlay.render(graphics));
		assertEquals(false, overlay.isShowingInGroup());
		assertEquals(true, overlay.isShowingBesideBank());
	}

	@Test
	public void bankOverlayDrawsNothingWithTheBankClosed()
	{
		Client client = mock(Client.class);
		ReminderBankOverlay bank = bankOverlay(client);
		bank.addMember(besideBank(true));
		assertNull(bank.render(graphics));

		net.runelite.api.widgets.Widget widget = mock(net.runelite.api.widgets.Widget.class);
		when(widget.isHidden()).thenReturn(true);
		when(client.getWidget(net.runelite.api.gameval.InterfaceID.Bankmain.UNIVERSE)).thenReturn(widget);
		assertNull(bank.render(graphics));
	}

	@Test
	public void bankOverlayDrawsAColumnRightOfTheBank()
	{
		doReturn(2).when(config).overlayGroupGap();
		doReturn(2).when(config).overlayGroupWrap();
		Client client = mock(Client.class);
		net.runelite.api.widgets.Widget widget = mock(net.runelite.api.widgets.Widget.class);
		when(widget.getBounds()).thenReturn(new java.awt.Rectangle(10, 20, 100, 200));
		when(client.getWidget(net.runelite.api.gameval.InterfaceID.Bankmain.UNIVERSE)).thenReturn(widget);
		ReminderBankOverlay bank = bankOverlay(client);
		for (int i = 0; i < 3; i++)
		{
			bank.addMember(besideBank(true));
		}
		bank.addMember(besideBank(false));
		// Not beside the bank, so not drawn here.
		bank.addMember(overlay(16, 16, true, true));

		Graphics2D spy = org.mockito.Mockito.spy(graphics);
		bank.render(spy);
		// Two per column: the first two down the bank's right edge, the third starting the next column.
		org.mockito.Mockito.verify(spy).translate(112, 20);
		org.mockito.Mockito.verify(spy).translate(112, 54);
		org.mockito.Mockito.verify(spy).translate(146, 20);
		org.mockito.Mockito.verify(spy, org.mockito.Mockito.times(3)).drawImage(
			org.mockito.ArgumentMatchers.any(java.awt.Image.class), org.mockito.ArgumentMatchers.eq(0),
			org.mockito.ArgumentMatchers.eq(0), org.mockito.ArgumentMatchers.eq(32), org.mockito.ArgumentMatchers.eq(32),
			org.mockito.ArgumentMatchers.isNull());
	}

	@Test
	public void everyMarkDraws()
	{
		graphics.setFont(net.runelite.client.ui.FontManager.getRunescapeBoldFont());
		for (ReminderMark mark : ReminderMark.values())
		{
			mark.drawBottomLeft(graphics, 0, 32);
			assertNotNull(mark.getColor());
		}
	}
}

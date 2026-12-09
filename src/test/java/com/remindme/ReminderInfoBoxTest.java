package com.remindme;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import java.awt.image.BufferedImage;
import net.runelite.client.plugins.Plugin;
import org.junit.Before;
import org.junit.Test;

public class ReminderInfoBoxTest
{
	private ReminderInfoBox infoBox;

	@Before
	public void setUp()
	{
		infoBox = new ReminderInfoBox(mock(Plugin.class), "remindMeTest");
	}

	private static BufferedImage icon(int width, int height)
	{
		return new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
	}

	@Test
	public void keepsItsOwnName()
	{
		assertEquals("remindMeTest", infoBox.getName());
		assertNull(infoBox.getText());
	}

	@Test
	public void noImageUntilIconSet()
	{
		assertNull(infoBox.getImage());
		assertFalse(infoBox.setMark(ReminderMark.MISSING));
		assertFalse(infoBox.setFadeStep(3));
	}

	@Test
	public void shrinksBigIconsToFit()
	{
		assertTrue(infoBox.setIcon(icon(64, 32), 32));
		assertEquals(32, infoBox.getImage().getWidth());
		assertEquals(16, infoBox.getImage().getHeight());
	}

	@Test
	public void keepsSmallIconsAtTheirSize()
	{
		infoBox.setIcon(icon(20, 30), 32);
		assertEquals(20, infoBox.getImage().getWidth());
		assertEquals(30, infoBox.getImage().getHeight());
	}

	@Test
	public void markChangesImageAndTextColour()
	{
		infoBox.setIcon(icon(32, 32), 32);
		BufferedImage ready = infoBox.getImage();
		assertTrue(infoBox.setMark(ReminderMark.MISSING));
		assertNotSame(ready, infoBox.getImage());
		assertEquals(ReminderMark.MISSING.getColor(), infoBox.getTextColor());
		assertFalse(infoBox.setMark(ReminderMark.MISSING));
		assertTrue(infoBox.setMark(ReminderMark.READY));
		assertSame(ready, infoBox.getImage());
	}

	@Test
	public void fadeStepsAreClampedAndCached()
	{
		infoBox.setIcon(icon(32, 32), 32);
		BufferedImage opaque = infoBox.getImage();
		assertFalse(infoBox.setFadeStep(ReminderInfoBox.OPAQUE + 5));
		assertTrue(infoBox.setFadeStep(-1));
		BufferedImage clear = infoBox.getImage();
		assertTrue(infoBox.setFadeStep(ReminderInfoBox.OPAQUE));
		assertSame(opaque, infoBox.getImage());
		infoBox.setFadeStep(0);
		assertSame(clear, infoBox.getImage());
	}

	@Test
	public void maxSizeChangeRedrawsOnlyWhenDifferent()
	{
		infoBox.setIcon(icon(64, 64), 32);
		assertFalse(infoBox.setMaxSize(32));
		assertTrue(infoBox.setMaxSize(24));
		assertEquals(24, infoBox.getImage().getWidth());
	}

	@Test
	public void maxSizeWithoutIconDoesNothing()
	{
		assertFalse(infoBox.setMaxSize(24));
	}
}

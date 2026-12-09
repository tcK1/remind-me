package com.remindme;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import net.runelite.client.config.Notification;
import org.junit.Test;

public class ReminderOverrideTest
{
	@Test
	public void defaultFollowsGlobalSetting()
	{
		assertTrue(ReminderOverride.DEFAULT.resolve(true));
		assertFalse(ReminderOverride.DEFAULT.resolve(false));
	}

	@Test
	public void onAndOffForceSetting()
	{
		assertTrue(ReminderOverride.ON.resolve(false));
		assertFalse(ReminderOverride.OFF.resolve(true));
	}

	@Test
	public void defaultKeepsGlobalNotification()
	{
		Notification global = Notification.ON;
		assertSame(global, ReminderOverride.DEFAULT.resolve(global));
	}

	@Test
	public void onEnablesGlobalNotificationKeepingItsSettings()
	{
		Notification global = Notification.OFF.withRequestFocus(net.runelite.client.config.RequestFocusType.TASKBAR);
		Notification resolved = ReminderOverride.ON.resolve(global);
		assertTrue(resolved.isEnabled());
		assertEquals(global.getRequestFocus(), resolved.getRequestFocus());
	}

	@Test
	public void offDisablesNotification()
	{
		assertFalse(ReminderOverride.OFF.resolve(Notification.ON).isEnabled());
	}

	@Test
	public void showsReadableNames()
	{
		assertEquals("Default", ReminderOverride.DEFAULT.toString());
	}
}

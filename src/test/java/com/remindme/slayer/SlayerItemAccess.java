package com.remindme.slayer;

/**
 * Lets tests in other packages count the Slayer reminders.
 */
public final class SlayerItemAccess
{
	private SlayerItemAccess()
	{
	}

	public static int count()
	{
		return SlayerItem.values().length;
	}
}

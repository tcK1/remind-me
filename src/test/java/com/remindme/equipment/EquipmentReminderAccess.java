package com.remindme.equipment;

/**
 * Lets tests in other packages count the equipment reminders.
 */
public final class EquipmentReminderAccess
{
	private EquipmentReminderAccess()
	{
	}

	public static int count()
	{
		return ChargedItem.values().length;
	}
}

package com.remindme;

import lombok.RequiredArgsConstructor;
import net.runelite.client.config.Notification;

/**
 * A reminder's own choice for a setting that also has a global value: follow the global one, or force it.
 */
@RequiredArgsConstructor
public enum ReminderOverride
{
	DEFAULT("Default"),
	ON("On"),
	OFF("Off");

	private final String displayName;

	@Override
	public String toString()
	{
		return displayName;
	}

	public boolean resolve(boolean global)
	{
		switch (this)
		{
			case ON:
				return true;
			case OFF:
				return false;
			default:
				return global;
		}
	}

	/**
	 * Forcing a notification on keeps the global one's sound, tray and other settings.
	 */
	public Notification resolve(Notification global)
	{
		switch (this)
		{
			case ON:
				return global.withEnabled(true);
			case OFF:
				return Notification.OFF;
			default:
				return global;
		}
	}
}

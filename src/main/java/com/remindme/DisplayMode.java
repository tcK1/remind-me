package com.remindme;

import lombok.RequiredArgsConstructor;

/**
 * Where reminders are shown.
 */
@RequiredArgsConstructor
public enum DisplayMode
{
	INFOBOX("Infobox"),
	GROUPED_OVERLAY("Overlay (grouped)"),
	// Saved as OVERLAY from before grouping existed, so the name stays.
	OVERLAY("Overlay (separate)");

	private final String displayName;

	@Override
	public String toString()
	{
		return displayName;
	}
}

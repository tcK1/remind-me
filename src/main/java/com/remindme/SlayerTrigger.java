package com.remindme;

import lombok.RequiredArgsConstructor;

/**
 * What makes a Slayer reminder show.
 */
@RequiredArgsConstructor
public enum SlayerTrigger
{
	NEARBY("Nearby"),
	NEARBY_AND_TASK("Nearby and task"),
	NEARBY_OR_TASK("Nearby or task"),
	TASK("Task");

	private final String name;

	@Override
	public String toString()
	{
		return name;
	}
}

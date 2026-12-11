package com.remindme;

import lombok.RequiredArgsConstructor;

/**
 * A Slayer reminder's own choice for what makes it show: follow the global Show when setting, or force one.
 */
@RequiredArgsConstructor
public enum SlayerTriggerOverride
{
	DEFAULT("Default", null),
	NEARBY("Nearby", SlayerTrigger.NEARBY),
	NEARBY_AND_TASK("Nearby and task", SlayerTrigger.NEARBY_AND_TASK),
	NEARBY_OR_TASK("Nearby or task", SlayerTrigger.NEARBY_OR_TASK),
	TASK("Task", SlayerTrigger.TASK);

	private final String displayName;
	private final SlayerTrigger trigger;

	@Override
	public String toString()
	{
		return displayName;
	}

	public SlayerTrigger resolve(SlayerTrigger global)
	{
		return trigger == null ? global : trigger;
	}
}

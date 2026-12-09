package com.remindme;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * The fade-out, fade-in cycle shared by every flashing reminder, so they all flash in sync.
 */
@Singleton
public class FlashAnimation
{
	private final RemindMeConfig config;

	@Inject
	FlashAnimation(RemindMeConfig config)
	{
		this.config = config;
	}

	/**
	 * The opacity for right now, from the minimum opacity to 1.
	 * Starts opaque, fades down to the minimum opacity, then back up.
	 */
	public float currentOpacity()
	{
		int cycle = Math.max(1, config.flashCycle());
		double phase = (System.currentTimeMillis() % cycle) / (double) cycle;
		double wave = 0.5 + 0.5 * Math.cos(2 * Math.PI * phase);
		double minOpacity = config.flashMinOpacity() / 100.0;
		return (float) (minOpacity + (1 - minOpacity) * wave);
	}

	/**
	 * {@link #currentOpacity()} as a fade step, for {@link ReminderInfoBox#setFadeStep}.
	 */
	public int currentFadeStep()
	{
		return Math.round(currentOpacity() * ReminderInfoBox.OPAQUE);
	}
}

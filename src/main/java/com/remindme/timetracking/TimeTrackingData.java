package com.remindme.timetracking;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.plugins.timetracking.SummaryState;
import net.runelite.client.plugins.timetracking.Tab;
import net.runelite.client.plugins.timetracking.TimeTrackingConfig;
import net.runelite.client.plugins.timetracking.TimeTrackingPlugin;
import net.runelite.client.plugins.timetracking.farming.FarmingTracker;
import net.runelite.client.plugins.timetracking.hunter.BirdHouseTracker;

/**
 * What the Time Tracking plugin knows about the player's bird houses and farming patches. It saves what it sees
 * in the RuneScape profile's settings; this reads those settings back with Time Tracking's own trackers, so the
 * results match its panel. They're only read, never written, so Time Tracking stays the one recording them.
 * <p>
 * Reloaded when Time Tracking saves something or the profile changes, and every so often so a crop that's
 * finished growing counts as ready without the player going back to the patch.
 * <p>
 * While Time Tracking is off nothing's recorded, so what's saved goes stale: a harvested patch would still look
 * ready. Nothing counts as ready then.
 */
@Singleton
public class TimeTrackingData
{
	// About a minute. Crops grow in 5 minute steps, so it's soon enough.
	static final int RELOAD_TICKS = 100;

	private final FarmingTracker farmingTracker;
	private final BirdHouseTracker birdHouseTracker;
	private final PluginManager pluginManager;

	// Time Tracking itself, found among the loaded plugins.
	private Plugin timeTracking;
	private boolean timeTrackingOn;
	private boolean stale = true;
	private int ticksSinceReload;

	@Inject
	TimeTrackingData(FarmingTracker farmingTracker, BirdHouseTracker birdHouseTracker, PluginManager pluginManager)
	{
		this.farmingTracker = farmingTracker;
		this.birdHouseTracker = birdHouseTracker;
		this.pluginManager = pluginManager;
	}

	/**
	 * Checks whether Time Tracking is on and reloads what it saved, when it's changed or it's time to. Call once
	 * per game tick.
	 */
	public void tick()
	{
		boolean wasOn = timeTrackingOn;
		timeTrackingOn = isTimeTrackingOn();
		if (!timeTrackingOn)
		{
			return;
		}
		// It may have recorded things before it was turned off, or since it came back on.
		if (!wasOn)
		{
			stale = true;
		}
		if (!stale && ++ticksSinceReload < RELOAD_TICKS)
		{
			return;
		}
		stale = false;
		ticksSinceReload = 0;
		farmingTracker.loadCompletionTimes();
		birdHouseTracker.loadFromConfig();
	}

	/**
	 * Whether everything in {@code tab} is ready, as Time Tracking's overview shows it. With its "Prefer soonest
	 * completion" setting on, whether the first one is.
	 */
	boolean isReady(Tab tab)
	{
		if (!timeTrackingOn)
		{
			return false;
		}
		SummaryState state = tab == Tab.BIRD_HOUSE ? birdHouseTracker.getSummary() : farmingTracker.getSummary(tab);
		return state == SummaryState.COMPLETED;
	}

	private boolean isTimeTrackingOn()
	{
		if (timeTracking == null)
		{
			timeTracking = pluginManager.getPlugins().stream()
				.filter(plugin -> plugin instanceof TimeTrackingPlugin)
				.findFirst()
				.orElse(null);
		}
		return timeTracking != null && pluginManager.isPluginActive(timeTracking);
	}

	/**
	 * Forget what was loaded, so it's read again next tick.
	 */
	public void reset()
	{
		stale = true;
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (TimeTrackingConfig.CONFIG_GROUP.equals(event.getGroup()))
		{
			stale = true;
		}
	}

	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		stale = true;
	}
}

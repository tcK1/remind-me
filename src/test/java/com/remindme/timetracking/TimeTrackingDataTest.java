package com.remindme.timetracking;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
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
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class TimeTrackingDataTest
{
	private final FarmingTracker farming = mock(FarmingTracker.class);
	private final BirdHouseTracker birdHouses = mock(BirdHouseTracker.class);
	private final PluginManager pluginManager = mock(PluginManager.class);
	private final TimeTrackingPlugin timeTracking = mock(TimeTrackingPlugin.class);
	private TimeTrackingData data;

	@Before
	public void setUp()
	{
		when(pluginManager.getPlugins()).thenReturn(List.<Plugin>of(mock(Plugin.class), timeTracking));
		timeTrackingOn(true);
		data = new TimeTrackingData(farming, birdHouses, pluginManager);
	}

	private void timeTrackingOn(boolean on)
	{
		when(pluginManager.isPluginActive(timeTracking)).thenReturn(on);
	}

	private void ticks(int count)
	{
		for (int i = 0; i < count; i++)
		{
			data.tick();
		}
	}

	@Test
	public void loadsOnFirstTickThenEveryReloadInterval()
	{
		ticks(1);
		verify(farming, times(1)).loadCompletionTimes();
		verify(birdHouses, times(1)).loadFromConfig();
		ticks(TimeTrackingData.RELOAD_TICKS - 1);
		verify(farming, times(1)).loadCompletionTimes();
		ticks(1);
		verify(farming, times(2)).loadCompletionTimes();
	}

	@Test
	public void reloadsWhenTimeTrackingSavesSomething()
	{
		ticks(1);
		ConfigChanged changed = new ConfigChanged();
		changed.setGroup(TimeTrackingConfig.CONFIG_GROUP);
		data.onConfigChanged(changed);
		ticks(1);
		verify(farming, times(2)).loadCompletionTimes();
	}

	@Test
	public void ignoresOtherPluginsSettings()
	{
		ticks(1);
		ConfigChanged changed = new ConfigChanged();
		changed.setGroup("remindme");
		data.onConfigChanged(changed);
		ticks(1);
		verify(farming, times(1)).loadCompletionTimes();
	}

	@Test
	public void reloadsWhenTheProfileChanges()
	{
		ticks(1);
		data.onRuneScapeProfileChanged(new RuneScapeProfileChanged("old", "new"));
		ticks(1);
		verify(birdHouses, times(2)).loadFromConfig();
	}

	@Test
	public void nothingReadyWhileTimeTrackingIsOff()
	{
		when(farming.getSummary(Tab.HERB)).thenReturn(SummaryState.COMPLETED);
		when(birdHouses.getSummary()).thenReturn(SummaryState.COMPLETED);
		timeTrackingOn(false);
		ticks(1);
		assertFalse(data.isReady(Tab.HERB));
		assertFalse(data.isReady(Tab.BIRD_HOUSE));
		verify(farming, never()).loadCompletionTimes();
	}

	@Test
	public void nothingReadyWithoutTimeTrackingLoaded()
	{
		when(pluginManager.getPlugins()).thenReturn(List.of());
		when(farming.getSummary(Tab.HERB)).thenReturn(SummaryState.COMPLETED);
		ticks(1);
		assertFalse(data.isReady(Tab.HERB));
	}

	@Test
	public void reloadsWhenTimeTrackingComesBackOn()
	{
		ticks(1);
		timeTrackingOn(false);
		ticks(1);
		timeTrackingOn(true);
		ticks(1);
		verify(farming, times(2)).loadCompletionTimes();
	}

	@Test
	public void readyOnlyWhenCompleted()
	{
		ticks(1);
		when(farming.getSummary(Tab.HERB)).thenReturn(SummaryState.COMPLETED);
		when(farming.getSummary(Tab.TREE)).thenReturn(SummaryState.IN_PROGRESS);
		when(birdHouses.getSummary()).thenReturn(SummaryState.COMPLETED);
		assertTrue(data.isReady(Tab.HERB));
		assertFalse(data.isReady(Tab.TREE));
		assertFalse(data.isReady(Tab.HOPS));
		assertTrue(data.isReady(Tab.BIRD_HOUSE));
		verify(farming, never()).getSummary(Tab.BIRD_HOUSE);
	}
}

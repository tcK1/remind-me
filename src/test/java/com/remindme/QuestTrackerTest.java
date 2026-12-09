package com.remindme;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import net.runelite.api.Client;
import net.runelite.api.Quest;
import org.junit.Before;
import org.junit.Test;

public class QuestTrackerTest
{
	// The quest status script's results.
	private static final int[] FINISHED = {2};
	private static final int[] IN_PROGRESS = {1};

	private Client client;
	private Fakes.Ticks ticks;
	private QuestTracker tracker;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		ticks = new Fakes.Ticks(client);
		tracker = new QuestTracker(client);
	}

	@Test
	public void readsQuestState()
	{
		when(client.getIntStack()).thenReturn(FINISHED);
		assertTrue(tracker.isFinished(Quest.LUNAR_DIPLOMACY));
	}

	@Test
	public void keepsResultForFiftyTicks()
	{
		when(client.getIntStack()).thenReturn(IN_PROGRESS);
		assertFalse(tracker.isFinished(Quest.LUNAR_DIPLOMACY));
		when(client.getIntStack()).thenReturn(FINISHED);
		ticks.advance(49);
		assertFalse(tracker.isFinished(Quest.LUNAR_DIPLOMACY));
		ticks.advance(1);
		assertTrue(tracker.isFinished(Quest.LUNAR_DIPLOMACY));
		verify(client, times(2)).runScript(any(Object[].class));
	}

	@Test
	public void resetForcesNewRead()
	{
		when(client.getIntStack()).thenReturn(IN_PROGRESS);
		tracker.isFinished(Quest.LUNAR_DIPLOMACY);
		tracker.reset();
		when(client.getIntStack()).thenReturn(FINISHED);
		assertTrue(tracker.isFinished(Quest.LUNAR_DIPLOMACY));
	}
}

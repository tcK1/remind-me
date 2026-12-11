package com.remindme;

import java.util.HashMap;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;

/**
 * Whether quests are finished. Reading a quest's state runs a game script, so results are kept for a while.
 */
@Singleton
public class QuestTracker
{
	// About 30 seconds: quests are rarely finished mid-session, so this only delays noticing that.
	private static final int REFRESH_TICKS = 50;

	private final Client client;
	private final Map<Quest, Boolean> finished = new HashMap<>();
	private final Map<Quest, Integer> checkedTick = new HashMap<>();

	@Inject
	QuestTracker(Client client)
	{
		this.client = client;
	}

	/**
	 * Must be called on the client thread.
	 */
	public boolean isFinished(Quest quest)
	{
		Integer checked = checkedTick.get(quest);
		int now = client.getTickCount();
		if (checked == null || now - checked >= REFRESH_TICKS || now < checked)
		{
			finished.put(quest, quest.getState(client) == QuestState.FINISHED);
			checkedTick.put(quest, now);
		}
		return finished.get(quest);
	}

	public void reset()
	{
		finished.clear();
		checkedTick.clear();
	}
}

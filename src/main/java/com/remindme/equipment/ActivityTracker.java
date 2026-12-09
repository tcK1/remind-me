package com.remindme.equipment;

import java.util.EnumMap;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Skill;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.StatChanged;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.util.Text;

/**
 * Which skilling activities the player is doing, from what they click. Each counts for a few ticks after the
 * click, and while the activity keeps giving experience, so repeated actions (smelting a whole inventory)
 * still count after the click that started them.
 */
@Singleton
public class ActivityTracker
{
	// About 6 seconds.
	private static final int TIMEOUT_TICKS = 10;

	enum Activity
	{
		PICKPOCKETING(null),
		MINING_CLAY(Skill.MINING),
		SMELTING(Skill.SMITHING),
		MAKING_POTIONS(Skill.HERBLORE),
		FARMING_ALLOTMENT(Skill.FARMING),
		REPAIRING(null),
		CLEANING_HERBS(null);

		// Experience in this skill keeps the activity going.
		private final Skill skill;

		Activity(Skill skill)
		{
			this.skill = skill;
		}
	}

	private final Client client;
	private final Map<Activity, Integer> lastTicks = new EnumMap<>(Activity.class);
	private final Map<Skill, Integer> lastXp = new EnumMap<>(Skill.class);

	@Inject
	ActivityTracker(Client client)
	{
		this.client = client;
	}

	boolean isDoing(Activity activity)
	{
		Integer last = lastTicks.get(activity);
		return last != null && client.getTickCount() - last <= TIMEOUT_TICKS;
	}

	public void reset()
	{
		lastTicks.clear();
		lastXp.clear();
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		String option = event.getMenuOption();
		// e.g. "Clay rocks", or "Guam potion (unf) -> Eye of newt" for Use.
		String target = Text.removeTags(event.getMenuTarget());
		if ("Pickpocket".equals(option))
		{
			mark(Activity.PICKPOCKETING);
		}
		else if ("Mine".equals(option) && target.toLowerCase().contains("clay rocks"))
		{
			mark(Activity.MINING_CLAY);
		}
		else if ("Smelt".equals(option))
		{
			mark(Activity.SMELTING);
		}
		else if ("Use".equals(option) && target.contains("(unf)"))
		{
			mark(Activity.MAKING_POTIONS);
		}
		else if ("Clean".equals(option))
		{
			mark(Activity.CLEANING_HERBS);
		}
		else if ("Repair".equals(option))
		{
			mark(Activity.REPAIRING);
		}

		if (target.endsWith("Allotment"))
		{
			mark(Activity.FARMING_ALLOTMENT);
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		Skill skill = event.getSkill();
		Integer previous = lastXp.put(skill, event.getXp());
		// The first value after login isn't a gain.
		if (previous == null || event.getXp() <= previous)
		{
			return;
		}
		for (Activity activity : Activity.values())
		{
			if (activity.skill == skill && isDoing(activity))
			{
				mark(activity);
			}
		}
		// Herblore experience means mixing potions, unless it's from cleaning herbs. This also catches potions
		// made without an unfinished potion, e.g. anti-venom from antidote++ and Zulrah's scales.
		if (skill == Skill.HERBLORE && !isDoing(Activity.CLEANING_HERBS))
		{
			mark(Activity.MAKING_POTIONS);
		}
	}

	private void mark(Activity activity)
	{
		lastTicks.put(activity, client.getTickCount());
	}
}

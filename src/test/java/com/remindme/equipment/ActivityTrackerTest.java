package com.remindme.equipment;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import com.remindme.Fakes;
import com.remindme.equipment.ActivityTracker.Activity;
import net.runelite.api.Client;
import net.runelite.api.MenuAction;
import net.runelite.api.Skill;
import net.runelite.api.events.StatChanged;
import org.junit.Before;
import org.junit.Test;

public class ActivityTrackerTest
{
	private Fakes.Ticks ticks;
	private ActivityTracker tracker;

	@Before
	public void setUp()
	{
		Client client = mock(Client.class);
		ticks = new Fakes.Ticks(client);
		tracker = new ActivityTracker(client);
	}

	private void click(String option, String target)
	{
		tracker.onMenuOptionClicked(Fakes.menuClick(option, target, MenuAction.GAME_OBJECT_FIRST_OPTION));
	}

	private void xp(Skill skill, int xp)
	{
		tracker.onStatChanged(new StatChanged(skill, xp, 1, 1));
	}

	@Test
	public void clicksStartActivities()
	{
		click("Pickpocket", "<col=ffff00>Master Farmer");
		click("Mine", "<col=ffff>Clay rocks");
		click("Smelt", "Furnace");
		click("Use", "Guam potion (unf) -> Eye of newt");
		click("Repair", "Fractured roof");
		click("Rake", "<col=ffff>Allotment");
		for (Activity activity : new Activity[]{Activity.PICKPOCKETING, Activity.MINING_CLAY, Activity.SMELTING,
			Activity.MAKING_POTIONS, Activity.REPAIRING, Activity.FARMING_ALLOTMENT})
		{
			assertTrue(activity.name(), tracker.isDoing(activity));
		}
	}

	@Test
	public void otherRocksAreNotClay()
	{
		click("Mine", "Iron rocks");
		assertFalse(tracker.isDoing(Activity.MINING_CLAY));
	}

	@Test
	public void activityEndsAfterTenTicks()
	{
		click("Smelt", "Furnace");
		ticks.advance(10);
		assertTrue(tracker.isDoing(Activity.SMELTING));
		ticks.advance(1);
		assertFalse(tracker.isDoing(Activity.SMELTING));
	}

	@Test
	public void experienceKeepsActivityGoing()
	{
		xp(Skill.SMITHING, 100);
		click("Smelt", "Furnace");
		ticks.advance(8);
		xp(Skill.SMITHING, 120);
		ticks.advance(8);
		assertTrue(tracker.isDoing(Activity.SMELTING));
	}

	@Test
	public void experienceAloneDoesNotStartActivity()
	{
		xp(Skill.SMITHING, 100);
		xp(Skill.SMITHING, 120);
		assertFalse(tracker.isDoing(Activity.SMELTING));
	}

	@Test
	public void firstExperienceReadingIsNotGain()
	{
		click("Smelt", "Furnace");
		ticks.advance(8);
		xp(Skill.SMITHING, 100);
		ticks.advance(8);
		assertFalse(tracker.isDoing(Activity.SMELTING));
	}

	@Test
	public void herbloreExperienceMeansMixingUnlessCleaning()
	{
		xp(Skill.HERBLORE, 100);
		xp(Skill.HERBLORE, 110);
		assertTrue(tracker.isDoing(Activity.MAKING_POTIONS));

		tracker.reset();
		click("Clean", "Grimy guam leaf");
		xp(Skill.HERBLORE, 100);
		xp(Skill.HERBLORE, 110);
		assertFalse(tracker.isDoing(Activity.MAKING_POTIONS));
	}

	@Test
	public void resetForgetsEverything()
	{
		click("Pickpocket", "Man");
		tracker.reset();
		assertFalse(tracker.isDoing(Activity.PICKPOCKETING));
	}
}

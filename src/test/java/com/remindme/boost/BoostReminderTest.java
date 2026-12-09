package com.remindme.boost;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.remindme.CombatStyle;
import com.remindme.CombatStyleTracker;
import com.remindme.CombatTracker;
import com.remindme.Fakes;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderFixture;
import com.remindme.ReminderMark;
import java.util.List;
import net.runelite.api.Skill;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;
import org.junit.Before;
import org.junit.Test;

public class BoostReminderTest
{
	private static final String MELEE = "remindMeMeleeBoost";
	private static final String RANGED = "remindMeRangedBoost";
	private static final String MAGIC = "remindMeMagicBoost";
	private static final int SUPER_COMBAT = 1;
	private static final int RANGING = 2;
	private static final int HEART = 3;
	private static final int SHARK = 4;
	private static final int SUPER_DEFENCE = 5;

	private ReminderFixture fixture;
	private CombatTracker combatTracker;
	private CombatStyleTracker combatStyleTracker;
	private BoostReminder reminder;

	@Before
	public void setUp()
	{
		fixture = new ReminderFixture();
		combatTracker = mock(CombatTracker.class);
		combatStyleTracker = mock(CombatStyleTracker.class);
		Fakes.name(fixture.itemManager, null, SUPER_COMBAT, "Super combat potion(4)", RANGING, "Ranging potion(2)",
			HEART, "Imbued heart", SHARK, "Shark", SUPER_DEFENCE, "Super defence(1)");
		for (Skill skill : Skill.values())
		{
			level(skill, 99, 99);
		}
		reminder = new BoostReminder(fixture.services, combatTracker, combatStyleTracker);
		reminder.startUp(fixture.plugin);
	}

	private void level(Skill skill, int real, int boosted)
	{
		when(fixture.client.getRealSkillLevel(skill)).thenReturn(real);
		when(fixture.client.getBoostedSkillLevel(skill)).thenReturn(boosted);
	}

	private void fight(CombatStyle style)
	{
		when(combatTracker.isInCombat()).thenReturn(true);
		when(combatStyleTracker.current()).thenReturn(style);
	}

	private void carry(int... ids)
	{
		Fakes.put(fixture.client, InventoryID.INV, Fakes.container(ids));
	}

	@Test
	public void startsWithEditModeIcons()
	{
		assertEquals(Integer.valueOf(BoostStyle.MELEE.getEditModeItemId()), fixture.icons.get(MELEE));
	}

	@Test
	public void remindsToDrinkWhenUnboostedInCombat()
	{
		fight(CombatStyle.MELEE);
		carry(SHARK, SUPER_COMBAT);
		reminder.update();
		Shown shown = fixture.shown(MELEE);
		assertEquals(ReminderMark.BOOST, shown.getMark());
		assertEquals("Drink Super combat potion(4)</br>Attack: +0</br>Strength: +0", shown.getTooltip());
		assertEquals(List.of("Drink Super combat potion(4) to boost Attack, Strength."), fixture.notifications);
		assertEquals(Integer.valueOf(SUPER_COMBAT), fixture.icons.get(MELEE));
	}

	@Test
	public void nothingOutOfCombat()
	{
		when(combatStyleTracker.current()).thenReturn(CombatStyle.MELEE);
		carry(SUPER_COMBAT);
		reminder.update();
		assertNull(fixture.shown(MELEE));
	}

	@Test
	public void onlyTheStyleBeingUsed()
	{
		fight(CombatStyle.RANGED);
		carry(SUPER_COMBAT, RANGING);
		reminder.update();
		assertNull(fixture.shown(MELEE));
		assertEquals("Drink Ranging potion(2)</br>Ranged: +0", fixture.shown(RANGED).getTooltip());
	}

	@Test
	public void boostAboveThresholdNeedsNothing()
	{
		fight(CombatStyle.MELEE);
		carry(SUPER_COMBAT);
		level(Skill.ATTACK, 99, 105);
		level(Skill.STRENGTH, 99, 105);
		reminder.update();
		assertNull(fixture.shown(MELEE));

		fixture.set("meleeBoostThreshold", 6);
		reminder.update();
		assertEquals("Drink Super combat potion(4)</br>Attack: +6</br>Strength: +6", fixture.shown(MELEE).getTooltip());
	}

	@Test
	public void drainedLevelShowsNegativeBoost()
	{
		fight(CombatStyle.RANGED);
		carry(RANGING);
		level(Skill.RANGED, 99, 90);
		reminder.update();
		assertEquals("Drink Ranging potion(2)</br>Ranged: -9", fixture.shown(RANGED).getTooltip());
	}

	@Test
	public void defenceIsWatchedOnlyWhenTurnedOn()
	{
		fight(CombatStyle.MELEE);
		carry(SUPER_DEFENCE);
		reminder.update();
		assertNull(fixture.shown(MELEE));
		doReturn(true).when(fixture.config).meleeBoostDefence();
		reminder.update();
		assertEquals("Drink Super defence(1)</br>Defence: +0", fixture.shown(MELEE).getTooltip());
	}

	@Test
	public void noWatchedSkillsNoReminder()
	{
		doReturn(false).when(fixture.config).meleeBoostAttack();
		doReturn(false).when(fixture.config).meleeBoostStrength();
		fight(CombatStyle.MELEE);
		carry(SUPER_COMBAT);
		reminder.update();
		assertNull(fixture.shown(MELEE));
	}

	@Test
	public void heartIsUsedOnlyOffCooldown()
	{
		fight(CombatStyle.MAGIC);
		carry(HEART);
		when(fixture.client.getVarbitValue(VarbitID.IMBUED_HEART_TIMER)).thenReturn(5);
		reminder.update();
		assertNull(fixture.shown(MAGIC));
		when(fixture.client.getVarbitValue(VarbitID.IMBUED_HEART_TIMER)).thenReturn(0);
		reminder.update();
		assertEquals("Use Imbued heart</br>Magic: +0", fixture.shown(MAGIC).getTooltip());
	}

	@Test
	public void noInventoryNoReminder()
	{
		fight(CombatStyle.MELEE);
		reminder.update();
		assertNull(fixture.shown(MELEE));
	}
}

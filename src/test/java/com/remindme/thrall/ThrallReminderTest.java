package com.remindme.thrall;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;
import com.remindme.Fakes;
import com.remindme.ReminderMark;
import com.remindme.Rune;
import com.remindme.spell.SpellFixture;
import com.remindme.spell.Spellbook;
import java.util.List;
import net.runelite.api.Skill;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;
import org.junit.Before;
import org.junit.Test;

public class ThrallReminderTest
{
	private static final String OVERLAY = "remindMeThrall";

	private SpellFixture fixture;
	private ThrallReminder reminder;

	@Before
	public void setUp()
	{
		fixture = new SpellFixture();
		fixture.spellbook(Spellbook.ARCEUUS);
		Fakes.put(fixture.client, InventoryID.INV, Fakes.container(ItemID.BOOK_OF_THE_DEAD));
		reminder = new ThrallReminder(fixture.spellServices);
		reminder.startUp(fixture.plugin);
	}

	@Test
	public void castInCombatWithoutThrall()
	{
		fixture.inCombat(true);
		reminder.update();
		assertEquals("Cast a greater thrall", fixture.tooltip(OVERLAY));
		assertEquals(List.of("Cast a thrall!"), fixture.notifications);
	}

	@Test
	public void notWithThrallUpOrOnCooldown()
	{
		fixture.inCombat(true);
		fixture.set(VarbitID.ARCEUUS_RESURRECTION_ACTIVE, 1);
		reminder.update();
		assertNull(fixture.tooltip(OVERLAY));
		fixture.set(VarbitID.ARCEUUS_RESURRECTION_ACTIVE, 0);
		fixture.set(VarbitID.ARCEUUS_RESURRECTION_COOLDOWN, 1);
		reminder.update();
		assertNull(fixture.tooltip(OVERLAY));
	}

	@Test
	public void bookOfTheDeadCanBeWorn()
	{
		fixture.inCombat(true);
		Fakes.put(fixture.client, InventoryID.INV, Fakes.empty());
		reminder.update();
		assertNull(fixture.tooltip(OVERLAY));
		Fakes.put(fixture.client, InventoryID.WORN, Fakes.container(ItemID.BOOK_OF_THE_DEAD));
		reminder.update();
		assertEquals("Cast a greater thrall", fixture.tooltip(OVERLAY));
	}

	@Test
	public void tierSetsLevelRunesAndName()
	{
		fixture.inCombat(true);
		when(fixture.client.getBoostedSkillLevel(Skill.MAGIC)).thenReturn(60);
		reminder.update();
		assertNull(fixture.tooltip(OVERLAY));
		doReturn(ThrallTier.SUPERIOR).when(fixture.config).thrallTier();
		reminder.update();
		assertEquals("Cast a superior thrall", fixture.tooltip(OVERLAY));
		assertEquals(Rune.EARTH, ThrallTier.SUPERIOR.getCost().getRunes()[0]);
		assertEquals("Superior", ThrallTier.SUPERIOR.toString());
	}

	@Test
	public void requirementsNearBankListWhatIsMissing()
	{
		when(fixture.bankTracker.isNearBank()).thenReturn(true);
		fixture.runes(Rune.BLOOD, 2);
		reminder.update();
		assertEquals(ReminderMark.MISSING, fixture.shown(OVERLAY).getMark());
		assertEquals("Can't cast a greater thrall, missing:</br>Blood rune (2/5)", fixture.tooltip(OVERLAY));
	}

	@Test
	public void requirementsNeedTwoOfThreeReady()
	{
		when(fixture.bankTracker.isNearBank()).thenReturn(true);
		fixture.spellbook(Spellbook.STANDARD);
		Fakes.put(fixture.client, InventoryID.INV, Fakes.empty());
		reminder.update();
		assertNull(fixture.shown(OVERLAY));

		Fakes.put(fixture.client, InventoryID.INV, Fakes.container(ItemID.BOOK_OF_THE_DEAD));
		reminder.update();
		assertEquals("Can't cast a greater thrall, missing:</br>Arceuus spellbook", fixture.tooltip(OVERLAY));
	}

	@Test
	public void nothingMissingNothingShown()
	{
		when(fixture.bankTracker.isNearBank()).thenReturn(true);
		reminder.update();
		assertNull(fixture.shown(OVERLAY));
	}

	@Test
	public void requirementsCanBeTurnedOff()
	{
		doReturn(false).when(fixture.config).thrallRequirementsEnabled();
		when(fixture.bankTracker.isNearBank()).thenReturn(true);
		fixture.runes(Rune.BLOOD, 2);
		reminder.update();
		assertNull(fixture.shown(OVERLAY));
	}
}

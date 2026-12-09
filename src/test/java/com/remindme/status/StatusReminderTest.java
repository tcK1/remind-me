package com.remindme.status;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.remindme.Fakes;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderFixture;
import com.remindme.ReminderMark;
import java.util.List;
import net.runelite.api.gameval.InventoryID;
import org.junit.Before;
import org.junit.Test;

public class StatusReminderTest
{
	private static final int ANTIPOISON = 1;
	private static final int ANTIDOTE = 2;
	private static final int SHARK = 3;
	private static final int SANFEW = 4;
	private static final int DRESSING = 5;

	private ReminderFixture fixture;
	private StatusTracker statusTracker;
	private StatusReminder reminder;

	@Before
	public void setUp()
	{
		fixture = new ReminderFixture();
		statusTracker = mock(StatusTracker.class);
		item(ANTIPOISON, "Antipoison(3)", "Drink");
		item(ANTIDOTE, "Antidote++(4)", "Drink");
		item(SHARK, "Shark", "Eat");
		item(SANFEW, "Sanfew serum(2)", "Drink");
		item(DRESSING, "Haemostatic dressing(4)", "Apply");
		reminder = new StatusReminder(fixture.services, statusTracker);
		reminder.startUp(fixture.plugin);
	}

	private void item(int id, String name, String... actions)
	{
		net.runelite.api.ItemComposition composition = Fakes.composition(name, actions);
		when(fixture.itemManager.getItemComposition(id)).thenReturn(composition);
	}

	private void carry(int... ids)
	{
		Fakes.put(fixture.client, InventoryID.INV, Fakes.container(ids));
	}

	@Test
	public void overlaysAreNamedPerEffect()
	{
		assertEquals(4, fixture.displays.size());
		assertEquals(true, fixture.displays.containsKey("remindMePoisonCure"));
		assertEquals(true, fixture.displays.containsKey("remindMeBleedCure"));
	}

	@Test
	public void nothingWithoutTheEffect()
	{
		carry(ANTIPOISON);
		reminder.update();
		assertNull(fixture.shown("remindMePoisonCure"));
	}

	@Test
	public void nothingWithoutACure()
	{
		when(statusTracker.has(StatusEffect.POISON)).thenReturn(true);
		carry(SHARK);
		reminder.update();
		assertNull(fixture.shown("remindMePoisonCure"));
	}

	@Test
	public void showsBestCureInInventory()
	{
		when(statusTracker.has(StatusEffect.POISON)).thenReturn(true);
		carry(SHARK, ANTIPOISON, ANTIDOTE);
		reminder.update();
		Shown shown = fixture.shown("remindMePoisonCure");
		assertEquals(ReminderMark.CURE, shown.getMark());
		assertEquals("Poisoned: drink Antidote++(4)", shown.getTooltip());
		assertEquals(Integer.valueOf(ANTIDOTE), fixture.icons.get("remindMePoisonCure"));
		assertEquals(List.of("Poisoned! Drink Antidote++(4)."), fixture.notifications);
	}

	@Test
	public void eachEffectHasItsOwnCures()
	{
		when(statusTracker.has(StatusEffect.DISEASE)).thenReturn(true);
		when(statusTracker.has(StatusEffect.BLEED)).thenReturn(true);
		carry(SANFEW, DRESSING, ANTIPOISON);
		reminder.update();
		assertEquals("Diseased: drink Sanfew serum(2)", fixture.shown("remindMeDiseaseCure").getTooltip());
		assertEquals("Bleeding: apply Haemostatic dressing(4)", fixture.shown("remindMeBleedCure").getTooltip());
	}

	@Test
	public void venomCanBeEasedWithPoisonCures()
	{
		when(statusTracker.has(StatusEffect.VENOM)).thenReturn(true);
		carry(ANTIPOISON);
		reminder.update();
		assertEquals("Envenomed: drink Antipoison(3)", fixture.shown("remindMeVenomCure").getTooltip());
	}

	@Test
	public void itemWithoutActionsIsUsed()
	{
		item(ANTIPOISON, "Antipoison(3)");
		when(statusTracker.has(StatusEffect.POISON)).thenReturn(true);
		carry(ANTIPOISON);
		reminder.update();
		assertEquals("Poisoned: use Antipoison(3)", fixture.shown("remindMePoisonCure").getTooltip());
	}

	@Test
	public void disabledEffectIsSkipped()
	{
		fixture.set("poisonCureEnabled", false);
		when(statusTracker.has(StatusEffect.POISON)).thenReturn(true);
		carry(ANTIPOISON);
		reminder.update();
		assertNull(fixture.shown("remindMePoisonCure"));
	}

	@Test
	public void noInventoryNoReminder()
	{
		when(statusTracker.has(StatusEffect.POISON)).thenReturn(true);
		reminder.update();
		assertNull(fixture.shown("remindMePoisonCure"));
	}
}

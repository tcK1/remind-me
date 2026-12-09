package com.remindme.timetracking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderFixture;
import com.remindme.ReminderMark;
import java.util.List;
import net.runelite.client.plugins.timetracking.Tab;
import org.junit.Before;
import org.junit.Test;

public class TimeTrackingReminderTest
{
	private ReminderFixture fixture;
	private TimeTrackingData data;
	private TimeTrackingReminder reminder;

	@Before
	public void setUp()
	{
		fixture = new ReminderFixture();
		data = mock(TimeTrackingData.class);
		reminder = new TimeTrackingReminder(fixture.services, data);
		reminder.startUp(fixture.plugin);
	}

	@Test
	public void overlaysAreNamedPerTab()
	{
		assertEquals(Timeable.values().length, fixture.displays.size());
		assertEquals(true, fixture.displays.containsKey("remindMeHerbReady"));
		assertEquals(true, fixture.displays.containsKey("remindMeBirdHouseReady"));
		assertEquals(true, fixture.displays.containsKey("remindMeFruitTreeReady"));
	}

	@Test
	public void iconsAreTheTabsIcons()
	{
		assertEquals(Tab.HERB.getItemID(), (int) fixture.icons.get("remindMeHerbReady"));
	}

	@Test
	public void nothingWhileGrowing()
	{
		reminder.update();
		assertNull(fixture.shown("remindMeHerbReady"));
		assertEquals(List.of(), fixture.notifications);
	}

	@Test
	public void showsAndNotifiesOnceWhenReady()
	{
		when(data.isReady(Tab.HERB)).thenReturn(true);
		reminder.update();
		reminder.update();

		Shown shown = fixture.shown("remindMeHerbReady");
		assertEquals(ReminderMark.READY, shown.getMark());
		assertEquals("Herb patches: ready to harvest", shown.getTooltip());
		assertEquals(List.of("Herb patches are ready to harvest."), fixture.notifications);
		assertNull(fixture.shown("remindMeTreeReady"));
	}

	@Test
	public void birdHouses()
	{
		when(data.isReady(Tab.BIRD_HOUSE)).thenReturn(true);
		reminder.update();
		assertEquals("Bird houses: ready to collect", fixture.shown("remindMeBirdHouseReady").getTooltip());
	}

	@Test
	public void hidesOnceHarvested()
	{
		when(data.isReady(Tab.HERB)).thenReturn(true);
		reminder.update();
		when(data.isReady(Tab.HERB)).thenReturn(false);
		reminder.update();
		assertNull(fixture.shown("remindMeHerbReady"));
	}

	@Test
	public void showsWhereTheStyleSaysWithBankOnlyOff()
	{
		doReturn(false).when(fixture.config).timeTrackingBankOnly();
		when(data.isReady(Tab.HERB)).thenReturn(true);
		reminder.update();
		verify(fixture.displays.get("remindMeHerbReady")).show(org.mockito.ArgumentMatchers.any());
		verify(fixture.displays.get("remindMeHerbReady"), never()).showBesideBank(org.mockito.ArgumentMatchers.any());
	}

	@Test
	public void besideTheBankByDefaultAndStillNotifies()
	{
		when(data.isReady(Tab.HERB)).thenReturn(true);
		reminder.update();
		com.remindme.ReminderDisplay herb = fixture.displays.get("remindMeHerbReady");
		org.mockito.ArgumentCaptor<Shown> shown = org.mockito.ArgumentCaptor.forClass(Shown.class);
		verify(herb).showBesideBank(shown.capture());
		assertEquals("Herb patches: ready to harvest", shown.getValue().getTooltip());
		verify(herb, never()).show(org.mockito.ArgumentMatchers.any());
		assertEquals(List.of("Herb patches are ready to harvest."), fixture.notifications);
	}

	@Test
	public void editModeShowsBesideTheBankToo()
	{
		doReturn(true).when(fixture.config).timeTrackingBankOnly();
		doReturn(true).when(fixture.config).editMode();
		reminder.update();
		verify(fixture.displays.get("remindMeTreeReady")).showBesideBank(org.mockito.ArgumentMatchers.notNull());
	}

	@Test
	public void canBeTurnedOff()
	{
		fixture.set("herbReadyEnabled", false);
		when(data.isReady(Tab.HERB)).thenReturn(true);
		reminder.update();
		assertNull(fixture.shown("remindMeHerbReady"));
	}

	@Test
	public void reloadsEachTickAndForgetsOnLogout()
	{
		reminder.update();
		verify(data).tick();
		reminder.hide();
		// Once on start up, once on hiding.
		verify(data, org.mockito.Mockito.times(2)).reset();
	}
}

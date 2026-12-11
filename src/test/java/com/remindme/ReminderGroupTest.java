package com.remindme;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import com.remindme.ReminderDisplay.Shown;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.runelite.client.config.Notification;
import org.junit.Before;
import org.junit.Test;

public class ReminderGroupTest
{
	enum Thing
	{
		RED_THING, BLUE_THING
	}

	/**
	 * Shows what the test says each thing should show.
	 */
	static class TestGroup extends ReminderGroup<Thing>
	{
		final Map<Thing, String> due = new EnumMap<>(Thing.class);
		int checks;
		int beforeChecks;
		int resets;

		TestGroup(ReminderServices services)
		{
			super(services, Thing.class);
		}

		@Override
		protected String settingsKey(Thing thing)
		{
			return ConfigKeys.camelCase(thing.name()) + "Test";
		}

		@Override
		protected int defaultIconItemId(Thing thing)
		{
			return thing.ordinal() + 100;
		}

		@Override
		protected ReminderMark editModeMark()
		{
			return ReminderMark.MISSING;
		}

		@Override
		protected String editModeName(Thing thing)
		{
			return thing.name() + " reminder";
		}

		@Override
		protected Shown check(Thing thing)
		{
			checks++;
			String tooltip = due.get(thing);
			if (tooltip == null)
			{
				return null;
			}
			setIcon(thing, 500);
			return new Shown(ReminderMark.READY, tooltip, flash(thing), List.of(tooltip + "!"));
		}

		@Override
		protected void beforeCheck()
		{
			beforeChecks++;
		}

		@Override
		protected void reset()
		{
			resets++;
		}

		int threshold(Thing thing)
		{
			return setting(thing, "Threshold", Integer.class, 7);
		}
	}

	private static final String RED = "remindMeRedThingTest";
	private static final String BLUE = "remindMeBlueThingTest";

	private ReminderFixture fixture;
	private TestGroup group;

	@Before
	public void setUp()
	{
		fixture = new ReminderFixture();
		group = new TestGroup(fixture.services);
		group.startUp(fixture.plugin);
	}

	@Test
	public void createsOneDisplayPerThingNamedAfterItsSettings()
	{
		assertEquals(2, fixture.displays.size());
		assertTrue(fixture.displays.containsKey(RED));
		assertTrue(fixture.displays.containsKey(BLUE));
	}

	@Test
	public void startsWithDefaultIcons()
	{
		assertEquals(Integer.valueOf(100), fixture.icons.get(RED));
		assertEquals(Integer.valueOf(101), fixture.icons.get(BLUE));
	}

	@Test
	public void showsWhatIsDueAndHidesTheRest()
	{
		group.due.put(Thing.RED_THING, "Do red");
		group.update();
		assertEquals("Do red", fixture.shown(RED).getTooltip());
		assertNull(fixture.shown(BLUE));
		assertEquals(Integer.valueOf(500), fixture.icons.get(RED));
	}

	@Test
	public void notifiesOnlyWhenReminderAppears()
	{
		group.due.put(Thing.RED_THING, "Do red");
		group.update();
		group.update();
		assertEquals(List.of("Do red!"), fixture.notifications);

		group.due.clear();
		group.update();
		group.due.put(Thing.RED_THING, "Do red");
		group.update();
		assertEquals(List.of("Do red!", "Do red!"), fixture.notifications);
	}

	@Test
	public void disabledReminderIsHiddenAndNotChecked()
	{
		fixture.set("redThingTestEnabled", false);
		group.due.put(Thing.RED_THING, "Do red");
		group.update();
		assertNull(fixture.shown(RED));
		assertEquals(1, group.checks);
		assertTrue(fixture.notifications.isEmpty());
	}

	@Test
	public void editModeShowsEveryEnabledReminderWithoutChecking()
	{
		doReturn(true).when(fixture.config).editMode();
		fixture.set("blueThingTestEnabled", false);
		group.update();
		Shown red = fixture.shown(RED);
		assertNotNull(red);
		assertEquals(ReminderMark.MISSING, red.getMark());
		assertEquals("RED_THING reminder (edit mode)", red.getTooltip());
		assertNull(fixture.shown(BLUE));
		assertEquals(0, group.checks);
		assertEquals(0, group.beforeChecks);
		assertTrue(fixture.notifications.isEmpty());
	}

	@Test
	public void leavingEditModeNotifiesReminderStillDue()
	{
		group.due.put(Thing.RED_THING, "Do red");
		group.update();
		doReturn(true).when(fixture.config).editMode();
		group.update();
		doReturn(false).when(fixture.config).editMode();
		group.update();
		assertEquals(2, fixture.notifications.size());
	}

	@Test
	public void beforeCheckRunsOncePerTick()
	{
		group.update();
		assertEquals(1, group.beforeChecks);
		assertEquals(2, group.checks);
	}

	@Test
	public void flashFollowsGlobalUnlessOverridden()
	{
		group.due.put(Thing.RED_THING, "Do red");
		doReturn(true).when(fixture.config).flash();
		group.update();
		assertTrue(fixture.shown(RED).isFlash());

		fixture.set("redThingTestFlashOverride", ReminderOverride.OFF);
		group.update();
		assertFalse(fixture.shown(RED).isFlash());

		doReturn(false).when(fixture.config).flash();
		fixture.set("redThingTestFlashOverride", ReminderOverride.ON);
		group.update();
		assertTrue(fixture.shown(RED).isFlash());
	}

	@Test
	public void notifyOverrideOffSendsDisabledNotification()
	{
		fixture.set("redThingTestNotify", ReminderOverride.OFF);
		group.due.put(Thing.RED_THING, "Do red");
		group.update();
		verify(fixture.notifier).notify(eq(Notification.OFF), anyString());
	}

	@Test
	public void settingFallsBackWhenUnset()
	{
		assertEquals(7, group.threshold(Thing.RED_THING));
		fixture.set("redThingTestThreshold", 2);
		assertEquals(2, group.threshold(Thing.RED_THING));
	}

	@Test
	public void hideClearsDisplaysAndState()
	{
		group.due.put(Thing.RED_THING, "Do red");
		group.update();
		int resets = group.resets;
		group.hide();
		assertNull(fixture.shown(RED));
		assertEquals(resets + 1, group.resets);
		group.update();
		assertEquals(2, fixture.notifications.size());
	}

	@Test
	public void shutDownRemovesDisplaysAndStopsUpdating()
	{
		group.shutDown();
		verify(fixture.displays.get(RED)).shutDown();
		int checks = group.checks;
		group.update();
		assertEquals(checks, group.checks);
	}

	@Test
	public void sameIconIsNotLoadedAgain()
	{
		group.due.put(Thing.RED_THING, "Do red");
		group.update();
		group.update();
		verify(fixture.itemManager, org.mockito.Mockito.times(1)).getImage(500);
		verify(fixture.displays.get(BLUE), never()).show(any(Shown.class));
	}
}

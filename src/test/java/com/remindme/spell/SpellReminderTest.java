package com.remindme.spell;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.remindme.ReminderDisplay;
import com.remindme.ReminderMark;
import com.remindme.Rune;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.SpritePixels;
import net.runelite.api.gameval.SpriteID;
import org.junit.Before;
import org.junit.Test;

/**
 * What every spell reminder shares, through Death Charge, which only needs combat and low special attack.
 */
public class SpellReminderTest
{
	private static final String OVERLAY = "remindMeDeathCharge";

	private SpellFixture fixture;
	private DeathChargeReminder reminder;

	@Before
	public void setUp()
	{
		fixture = new SpellFixture();
		fixture.spellbook(Spellbook.ARCEUUS);
		fixture.inCombat(true);
		reminder = new DeathChargeReminder(fixture.spellServices);
		reminder.startUp(fixture.plugin);
	}

	@Test
	public void castReminderShowsAndNotifiesOnce()
	{
		reminder.update();
		reminder.update();
		assertEquals(ReminderMark.READY, fixture.shown(OVERLAY).getMark());
		assertEquals(List.of("Cast Death Charge!"), fixture.notifications);
	}

	@Test
	public void needsMagicLevelAndQuest()
	{
		when(fixture.client.getBoostedSkillLevel(Skill.MAGIC)).thenReturn(79);
		reminder.update();
		assertNull(fixture.shown(OVERLAY));
		when(fixture.client.getBoostedSkillLevel(Skill.MAGIC)).thenReturn(80);
		when(fixture.questTracker.isFinished(Quest.A_KINGDOM_DIVIDED)).thenReturn(false);
		reminder.update();
		assertNull(fixture.shown(OVERLAY));
	}

	@Test
	public void needsSpellbookAndRunes()
	{
		fixture.spellbook(Spellbook.STANDARD);
		reminder.update();
		assertNull(fixture.shown(OVERLAY));
		fixture.spellbook(Spellbook.ARCEUUS);
		fixture.runes(Rune.SOUL, 0);
		reminder.update();
		assertNull(fixture.shown(OVERLAY));
	}

	@Test
	public void disabledShowsNothing()
	{
		doReturn(false).when(fixture.config).deathChargeCastEnabled();
		reminder.update();
		assertNull(fixture.shown(OVERLAY));
	}

	@Test
	public void editModeShowsWithoutNotifying()
	{
		doReturn(true).when(fixture.config).editMode();
		fixture.inCombat(false);
		reminder.update();
		assertEquals("Death Charge cast reminder (edit mode)", fixture.tooltip(OVERLAY));
		assertEquals(List.of(), fixture.notifications);
	}

	@Test
	public void flashOverride()
	{
		doReturn(true).when(fixture.config).flash();
		reminder.update();
		assertEquals(true, fixture.shown(OVERLAY).isFlash());
		doReturn(com.remindme.ReminderOverride.OFF).when(fixture.config).deathChargeCastFlash();
		reminder.update();
		assertEquals(false, fixture.shown(OVERLAY).isFlash());
	}

	@Test
	public void hideNotifiesAgainNextTime()
	{
		reminder.update();
		reminder.hide();
		assertNull(fixture.shown(OVERLAY));
		reminder.update();
		assertEquals(2, fixture.notifications.size());
	}

	@Test
	public void resourcePackIconReplacesGameIcon()
	{
		SpritePixels override = mock(SpritePixels.class);
		BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		when(override.toBufferedImage()).thenReturn(image);
		when(fixture.client.getSpriteOverrides()).thenReturn(Map.of(SpriteID.MagicNecroOn.DEATH_CHARGE, override));
		reminder.update();
		ReminderDisplay display = fixture.displays.get(OVERLAY);
		verify(display).setIcon(image);
	}

	@Test
	public void gameIconIsCentredOnASpellSlotSizedPicture()
	{
		BufferedImage sprite = new BufferedImage(16, 18, BufferedImage.TYPE_INT_ARGB);
		sprite.setRGB(0, 0, 0xFFFF0000);
		BufferedImage padded = SpellReminder.padToSpellSlot(sprite);
		assertEquals(24, padded.getWidth());
		assertEquals(24, padded.getHeight());
		assertEquals(0xFFFF0000, padded.getRGB(4, 3));
		assertEquals(0, padded.getRGB(0, 0));
	}

	@Test
	public void bigGameIconIsNotCropped()
	{
		BufferedImage padded = SpellReminder.padToSpellSlot(new BufferedImage(30, 20, BufferedImage.TYPE_INT_ARGB));
		assertEquals(30, padded.getWidth());
		assertEquals(24, padded.getHeight());
	}

	@Test
	public void shutDownStopsUpdating()
	{
		reminder.shutDown();
		reminder.update();
		reminder.animate();
		reminder.hide();
		verify(fixture.displays.get(OVERLAY)).shutDown();
		assertNull(fixture.shown(OVERLAY));
	}

	@Test
	public void missingRunesAreListedWithCounts()
	{
		fixture.runes(Rune.SOUL, 0);
		fixture.runes(Rune.BLOOD, 3);
		assertEquals(List.of("Soul rune (0/1)"), reminder.missingRunes(SpellCost.of(Rune.SOUL, 1, Rune.BLOOD, 1)));
	}

	@Test
	public void spellCostPairsRunesWithAmounts()
	{
		SpellCost cost = SpellCost.of(Rune.AIR, 3, Rune.FIRE, 5);
		org.junit.Assert.assertArrayEquals(new Rune[]{Rune.AIR, Rune.FIRE}, cost.getRunes());
		org.junit.Assert.assertArrayEquals(new int[]{3, 5}, cost.getAmounts());
	}

	@Test
	public void displayIsCreatedAtStartUp()
	{
		verify(fixture.displayFactory).create(any(), org.mockito.ArgumentMatchers.eq(OVERLAY));
	}
}

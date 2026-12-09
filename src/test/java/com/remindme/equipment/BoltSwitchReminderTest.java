package com.remindme.equipment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.remindme.CombatStyle;
import com.remindme.CombatStyleTracker;
import com.remindme.CombatTracker;
import com.remindme.Fakes;
import com.remindme.ReminderDisplay;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderFixture;
import com.remindme.ReminderMark;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.HitsplatID;
import net.runelite.api.NPC;
import net.runelite.api.Prayer;
import net.runelite.api.Skill;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.game.ItemEquipmentStats;
import net.runelite.client.game.ItemStats;
import net.runelite.client.game.NPCManager;
import org.junit.Before;
import org.junit.Test;

/**
 * With 99 Ranged, Rapid, no prayer and 100 ranged strength from the bolts the max hit is 27, so before any
 * shots (70% accuracy) a ruby bolt averages 6 + 0.94 * 0.7 * 13.5 = 14.9 against 500 HP, and a diamond bolt
 * 0.1 * 31 / 2 + 0.9 * 0.7 * 13.5 = 10.1.
 */
public class BoltSwitchReminderTest
{
	private static final String OVERLAY = "remindMeEquipRubyDiamondBolts";
	private static final int RUNE_CROSSBOW = 90001;
	private static final int ARMADYL_CROSSBOW = 90002;
	private static final int ASCENSION_CROSSBOW = 90003;
	private static final int MAGIC_SHORTBOW = 90004;
	private static final int RUBY = ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_RUBY_ENCHANTED;
	private static final int DIAMOND = ItemID.XBOWS_CROSSBOW_BOLTS_ADAMANTITE_TIPPED_DIAMOND_ENCHANTED;
	private static final int DRAGON_RUBY = ItemID.DRAGON_BOLTS_ENCHANTED_RUBY;
	private static final int TARGET_ID = 7;

	private ReminderFixture fixture;
	private CombatTracker combatTracker;
	private CombatStyleTracker combatStyleTracker;
	private NPCManager npcManager;
	private NPC target;
	private BoltSwitchReminder reminder;
	private Shown shown;

	@Before
	public void setUp()
	{
		fixture = new ReminderFixture();
		combatTracker = mock(CombatTracker.class);
		combatStyleTracker = mock(CombatStyleTracker.class);
		npcManager = mock(NPCManager.class);
		when(combatTracker.isInCombat()).thenReturn(true);
		when(combatStyleTracker.current()).thenReturn(CombatStyle.RANGED);
		Fakes.name(fixture.itemManager, null, RUNE_CROSSBOW, "Rune crossbow", ARMADYL_CROSSBOW, "Armadyl crossbow",
			ASCENSION_CROSSBOW, "Ascension crossbows", MAGIC_SHORTBOW, "Magic shortbow", RUBY, "Ruby bolts (e)",
			DIAMOND, "Diamond bolts (e)", DRAGON_RUBY, "Ruby dragon bolts (e)");
		for (int bolts : new int[]{RUBY, DIAMOND, DRAGON_RUBY, ItemID.DRAGON_BOLTS_ENCHANTED_DIAMOND})
		{
			ItemStats stats = new ItemStats(true, 0, 0, ItemEquipmentStats.builder().rstr(100).build());
			when(fixture.itemManager.getItemStats(bolts)).thenReturn(stats);
		}
		when(fixture.client.getBoostedSkillLevel(Skill.RANGED)).thenReturn(99);
		when(fixture.client.getBoostedSkillLevel(Skill.HITPOINTS)).thenReturn(99);
		when(fixture.client.getVarpValue(VarPlayerID.COM_MODE)).thenReturn(1);
		target = mock(NPC.class);
		when(target.getId()).thenReturn(TARGET_ID);
		when(target.getHealthRatio()).thenReturn(-1);
		when(combatTracker.target()).thenReturn(target);
		targetHealth(500);

		ReminderDisplay display = mock(ReminderDisplay.class);
		org.mockito.Mockito.doAnswer(call -> shown = call.getArgument(0)).when(display).show(any());
		when(fixture.displayFactory.create(any(), org.mockito.ArgumentMatchers.eq(OVERLAY))).thenReturn(display);
		reminder = new BoltSwitchReminder(fixture.client, fixture.config, combatTracker, combatStyleTracker,
			fixture.displayFactory, fixture.itemManager, npcManager, fixture.notifier);
		reminder.startUp(fixture.plugin);
	}

	private void targetHealth(int maxHp)
	{
		when(npcManager.getHealth(TARGET_ID)).thenReturn(maxHp);
	}

	private void equip(int weapon, int ammo, int... inventory)
	{
		Map<EquipmentInventorySlot, Integer> slots = new HashMap<>();
		slots.put(EquipmentInventorySlot.WEAPON, weapon);
		slots.put(EquipmentInventorySlot.AMMO, ammo);
		Fakes.put(fixture.client, InventoryID.WORN, Fakes.worn(slots));
		Fakes.put(fixture.client, InventoryID.INV, Fakes.container(inventory));
	}

	@Test
	public void switchToRubyAgainstHealthyTarget()
	{
		equip(RUNE_CROSSBOW, DIAMOND, RUBY);
		reminder.update();
		assertEquals(ReminderMark.EQUIP, shown.getMark());
		assertEquals("Switch to Ruby bolts (e)</br>Target HP: about 500</br>Damage per shot: ruby 14.9, diamond 10.1",
			shown.getTooltip());
		assertEquals(List.of("Switch to Ruby bolts (e)."), fixture.notifications);
	}

	@Test
	public void switchToDiamondOnceTargetIsLow()
	{
		targetHealth(100);
		when(target.getHealthRatio()).thenReturn(10);
		when(target.getHealthScale()).thenReturn(30);
		equip(RUNE_CROSSBOW, RUBY, DIAMOND);
		reminder.update();
		assertTrue(shown.getTooltip().startsWith("Switch to Diamond bolts (e)</br>Target HP: about 33"));
	}

	@Test
	public void noSwitchNearTheCrossover()
	{
		targetHealth(75);
		equip(RUNE_CROSSBOW, RUBY, DIAMOND);
		reminder.update();
		assertNull(shown);
		equip(RUNE_CROSSBOW, DIAMOND, RUBY);
		reminder.update();
		assertNull(shown);
	}

	@Test
	public void rubyNeedsTenHitpoints()
	{
		when(fixture.client.getBoostedSkillLevel(Skill.HITPOINTS)).thenReturn(9);
		equip(RUNE_CROSSBOW, DIAMOND, RUBY);
		reminder.update();
		assertNull(shown);
	}

	@Test
	public void kandarinHardDiaryRaisesEffectChance()
	{
		when(fixture.client.getVarbitValue(VarbitID.KANDARIN_DIARY_HARD_COMPLETE)).thenReturn(1);
		equip(RUNE_CROSSBOW, DIAMOND, RUBY);
		reminder.update();
		assertTrue(shown.getTooltip().endsWith("ruby 15.4, diamond 10.1"));
	}

	@Test
	public void prayerAndAccurateStyleRaiseMaxHit()
	{
		when(fixture.client.isPrayerActive(Prayer.RIGOUR)).thenReturn(true);
		equip(RUNE_CROSSBOW, DIAMOND, RUBY);
		reminder.update();
		assertTrue(shown.getTooltip(), shown.getTooltip().contains("ruby 16.9"));

		when(fixture.client.isPrayerActive(Prayer.RIGOUR)).thenReturn(false);
		when(fixture.client.getVarpValue(VarPlayerID.COM_MODE)).thenReturn(0);
		reminder.update();
		assertTrue(shown.getTooltip(), shown.getTooltip().contains("ruby 15.2"));
	}

	@Test
	public void missesFavourDiamondsWhichAlwaysHit()
	{
		targetHealth(75);
		equip(RUNE_CROSSBOW, RUBY, DIAMOND);
		for (int i = 0; i < 20; i++)
		{
			reminder.onHitsplatApplied(Fakes.hitsplatApplied(target, HitsplatID.BLOCK_ME, 0));
		}
		reminder.update();
		assertTrue(shown.getTooltip().startsWith("Switch to Diamond bolts (e)"));
	}

	@Test
	public void newTargetStartsAccuracyAgain()
	{
		targetHealth(75);
		equip(RUNE_CROSSBOW, RUBY, DIAMOND);
		NPC other = mock(NPC.class);
		for (int i = 0; i < 20; i++)
		{
			reminder.onHitsplatApplied(Fakes.hitsplatApplied(other, HitsplatID.BLOCK_ME, 0));
		}
		reminder.update();
		assertNull(shown);
	}

	@Test
	public void othersHitsplatsAreIgnored()
	{
		targetHealth(75);
		equip(RUNE_CROSSBOW, RUBY, DIAMOND);
		for (int i = 0; i < 20; i++)
		{
			reminder.onHitsplatApplied(Fakes.hitsplatApplied(target, HitsplatID.BLOCK_OTHER, 0));
		}
		reminder.update();
		assertNull(shown);
	}

	@Test
	public void prefersDragonBoltsWhenCrossbowFiresThem()
	{
		equip(ARMADYL_CROSSBOW, DIAMOND, RUBY, DRAGON_RUBY);
		reminder.update();
		assertTrue(shown.getTooltip().startsWith("Switch to Ruby dragon bolts (e)"));
	}

	@Test
	public void dragonBoltsNeedADragonCrossbow()
	{
		equip(RUNE_CROSSBOW, DIAMOND, DRAGON_RUBY);
		reminder.update();
		assertNull(shown);
	}

	@Test
	public void nothingWithoutCrossbowOrOtherBolts()
	{
		equip(MAGIC_SHORTBOW, DIAMOND, RUBY);
		reminder.update();
		assertNull(shown);
		equip(ASCENSION_CROSSBOW, DIAMOND, RUBY);
		reminder.update();
		assertNull(shown);
		equip(RUNE_CROSSBOW, DIAMOND);
		reminder.update();
		assertNull(shown);
		equip(RUNE_CROSSBOW, ItemID.BOLT, RUBY);
		reminder.update();
		assertNull(shown);
	}

	@Test
	public void nothingOutOfRangedCombat()
	{
		equip(RUNE_CROSSBOW, DIAMOND, RUBY);
		when(combatStyleTracker.current()).thenReturn(CombatStyle.MELEE);
		reminder.update();
		assertNull(shown);
		when(combatStyleTracker.current()).thenReturn(CombatStyle.RANGED);
		when(combatTracker.isInCombat()).thenReturn(false);
		reminder.update();
		assertNull(shown);
	}

	@Test
	public void nothingWhenTargetHealthUnknown()
	{
		when(npcManager.getHealth(TARGET_ID)).thenReturn(null);
		equip(RUNE_CROSSBOW, DIAMOND, RUBY);
		reminder.update();
		assertNull(shown);
	}

	@Test
	public void editModeAndDisabled()
	{
		doReturn(true).when(fixture.config).editMode();
		reminder.update();
		assertEquals("Ruby/Diamond bolts switch reminder (edit mode)", shown.getTooltip());

		doReturn(false).when(fixture.config).rubyDiamondBoltsEquipEnabled();
		reminder.update();
		assertTrue(fixture.notifications.isEmpty());
	}

	@Test
	public void notifiesOncePerAppearance()
	{
		equip(RUNE_CROSSBOW, DIAMOND, RUBY);
		reminder.update();
		reminder.update();
		assertEquals(1, fixture.notifications.size());
		reminder.hide();
		reminder.update();
		assertEquals(2, fixture.notifications.size());
	}
}

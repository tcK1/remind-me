package com.remindme;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.EnumID;
import net.runelite.api.MenuAction;
import net.runelite.api.ParamID;
import net.runelite.api.StructComposition;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import org.junit.Before;
import org.junit.Test;

public class CombatStyleTrackerTest
{
	private static final int SWORD = 9;
	private static final int STAFF = 18;
	private static final int BOW = 3;
	private static final int UNARMED_NO_STYLES = 99;

	private Client client;
	private Fakes.Ticks ticks;
	private CombatStyleTracker tracker;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		ticks = new Fakes.Ticks(client);
		EnumComposition categories = mock(EnumComposition.class);
		when(client.getEnum(EnumID.WEAPON_STYLES)).thenReturn(categories);
		when(categories.getIntValue(anyInt())).thenReturn(-1);
		category(categories, SWORD, 100, "Accurate", "Aggressive", "Controlled", "Defensive");
		category(categories, STAFF, 200, "Accurate", "Aggressive", "Defensive", null, "Casting", "Defensive");
		category(categories, BOW, 300, "Ranging", "Ranging", "Longrange");
		tracker = new CombatStyleTracker(client);
	}

	private void category(EnumComposition categories, int category, int enumId, String... styles)
	{
		when(categories.getIntValue(category)).thenReturn(enumId);
		EnumComposition stylesEnum = mock(EnumComposition.class);
		int[] structIds = new int[styles.length];
		for (int i = 0; i < styles.length; i++)
		{
			structIds[i] = enumId * 10 + i;
			StructComposition struct = mock(StructComposition.class);
			when(struct.getStringValue(ParamID.ATTACK_STYLE_NAME)).thenReturn(styles[i]);
			when(client.getStructComposition(structIds[i])).thenReturn(struct);
		}
		when(stylesEnum.getIntVals()).thenReturn(structIds);
		when(client.getEnum(enumId)).thenReturn(stylesEnum);
	}

	private void wield(int category, int styleIndex)
	{
		when(client.getVarbitValue(VarbitID.COMBAT_WEAPON_CATEGORY)).thenReturn(category);
		when(client.getVarpValue(VarPlayerID.COM_MODE)).thenReturn(styleIndex);
	}

	@Test
	public void meleeStyles()
	{
		for (int index = 0; index < 4; index++)
		{
			wield(SWORD, index);
			assertEquals(CombatStyle.MELEE, tracker.current());
		}
	}

	@Test
	public void rangedStyles()
	{
		wield(BOW, 0);
		assertEquals(CombatStyle.RANGED, tracker.current());
		wield(BOW, 2);
		assertEquals(CombatStyle.RANGED, tracker.current());
	}

	@Test
	public void autocastingIsMagic()
	{
		wield(STAFF, 4);
		assertEquals(CombatStyle.MAGIC, tracker.current());
	}

	@Test
	public void staffMeleeStyleIsMelee()
	{
		wield(STAFF, 0);
		assertEquals(CombatStyle.MELEE, tracker.current());
	}

	@Test
	public void unknownWhenIndexOutOfRangeOrUnnamed()
	{
		wield(SWORD, 7);
		assertEquals(CombatStyle.UNKNOWN, tracker.current());
		wield(STAFF, 3);
		assertEquals(CombatStyle.UNKNOWN, tracker.current());
		wield(UNARMED_NO_STYLES, 0);
		assertEquals(CombatStyle.UNKNOWN, tracker.current());
	}

	@Test
	public void manualCastCountsAsMagicUntilTimeout()
	{
		wield(SWORD, 0);
		tracker.onMenuOptionClicked(Fakes.menuClick("Cast", "Ice Barrage -> Goblin", MenuAction.WIDGET_TARGET_ON_NPC));
		ticks.advance(10);
		assertEquals(CombatStyle.MAGIC, tracker.current());
		ticks.advance(1);
		assertEquals(CombatStyle.MELEE, tracker.current());
	}

	@Test
	public void otherClicksAreNotManualCasts()
	{
		wield(SWORD, 0);
		tracker.onMenuOptionClicked(Fakes.menuClick("Attack", "Goblin", MenuAction.NPC_SECOND_OPTION));
		tracker.onMenuOptionClicked(Fakes.menuClick("Cast", "Bones to Bananas", MenuAction.CC_OP));
		assertEquals(CombatStyle.MELEE, tracker.current());
	}

	@Test
	public void resetForgetsManualCast()
	{
		wield(SWORD, 0);
		tracker.onMenuOptionClicked(Fakes.menuClick("Cast", "Ice Barrage -> Goblin", MenuAction.WIDGET_TARGET_ON_NPC));
		tracker.reset();
		assertEquals(CombatStyle.MELEE, tracker.current());
	}

	@Test
	public void stylesAreReadFromCacheOncePerCategory()
	{
		wield(SWORD, 0);
		tracker.current();
		tracker.current();
		verify(client, times(1)).getEnum(100);
	}
}

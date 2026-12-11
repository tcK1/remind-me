package com.remindme;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.ItemComposition;
import net.runelite.api.MenuAction;
import net.runelite.api.ParamID;
import net.runelite.api.gameval.VarbitID;
import org.junit.Before;
import org.junit.Test;

public class SpellCastTrackerTest
{
	private static final Set<String> GOD_SPELLS = Set.of("Saradomin Strike", "Flames of Zamorak");

	private Client client;
	private CombatStyleTracker combatStyleTracker;
	private Fakes.Ticks ticks;
	private SpellCastTracker tracker;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		combatStyleTracker = mock(CombatStyleTracker.class);
		ticks = new Fakes.Ticks(client);
		tracker = new SpellCastTracker(client, combatStyleTracker);
	}

	private void autocast(int autocastId, int spellObject, String name)
	{
		when(client.getVarbitValue(VarbitID.AUTOCAST_SPELL)).thenReturn(autocastId);
		EnumComposition spells = mock(EnumComposition.class);
		when(spells.getIntValue(autocastId)).thenReturn(spellObject);
		when(client.getEnum(1986)).thenReturn(spells);
		ItemComposition spell = mock(ItemComposition.class);
		when(spell.getStringValue(ParamID.SPELL_NAME)).thenReturn(name);
		when(client.getItemDefinition(spellObject)).thenReturn(spell);
	}

	@Test
	public void manualCastOnNpcCountsUntilTimeout()
	{
		tracker.onMenuOptionClicked(Fakes.menuClick("Cast",
			"<col=00ff00>Saradomin Strike</col><col=ffffff> -> <col=ffff00>Goblin", MenuAction.WIDGET_TARGET_ON_NPC));
		ticks.advance(10);
		assertTrue(tracker.isUsing(GOD_SPELLS));
		ticks.advance(1);
		assertFalse(tracker.isUsing(GOD_SPELLS));
	}

	@Test
	public void manualCastOnPlayerCounts()
	{
		tracker.onMenuOptionClicked(Fakes.menuClick("Cast", "Flames of Zamorak -> Zezima",
			MenuAction.WIDGET_TARGET_ON_PLAYER));
		assertTrue(tracker.isUsing(GOD_SPELLS));
	}

	@Test
	public void otherSpellDoesNotCount()
	{
		tracker.onMenuOptionClicked(Fakes.menuClick("Cast", "Ice Barrage -> Goblin", MenuAction.WIDGET_TARGET_ON_NPC));
		assertFalse(tracker.isUsing(GOD_SPELLS));
	}

	@Test
	public void autocastCountsOnlyWithMagicStyle()
	{
		autocast(5, 1234, "Saradomin Strike");
		when(combatStyleTracker.current()).thenReturn(CombatStyle.MAGIC);
		assertTrue(tracker.isUsing(GOD_SPELLS));
		when(combatStyleTracker.current()).thenReturn(CombatStyle.MELEE);
		assertFalse(tracker.isUsing(GOD_SPELLS));
	}

	@Test
	public void noAutocastSelected()
	{
		when(client.getVarbitValue(VarbitID.AUTOCAST_SPELL)).thenReturn(0);
		when(combatStyleTracker.current()).thenReturn(CombatStyle.MAGIC);
		assertFalse(tracker.isUsing(GOD_SPELLS));
	}

	@Test
	public void unknownAutocastId()
	{
		autocast(5, -1, null);
		when(combatStyleTracker.current()).thenReturn(CombatStyle.MAGIC);
		assertFalse(tracker.isUsing(GOD_SPELLS));
	}

	@Test
	public void resetForgetsManualCast()
	{
		tracker.onMenuOptionClicked(Fakes.menuClick("Cast", "Saradomin Strike -> Goblin", MenuAction.WIDGET_TARGET_ON_NPC));
		tracker.reset();
		assertFalse(tracker.isUsing(GOD_SPELLS));
	}
}

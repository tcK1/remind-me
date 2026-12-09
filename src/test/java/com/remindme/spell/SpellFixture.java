package com.remindme.spell;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.remindme.BankTracker;
import com.remindme.CombatTracker;
import com.remindme.QuestTracker;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderFixture;
import com.remindme.Rune;
import com.remindme.RuneSupply;
import com.remindme.SpellCastTracker;
import java.util.HashMap;
import net.runelite.api.Skill;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.game.SpriteManager;

/**
 * A player who can cast every spell: 99 Magic, every quest done, plenty of every rune, out of combat. Tests take
 * away what they need to.
 */
public class SpellFixture extends ReminderFixture
{
	public final SpellServices spellServices = mock(SpellServices.class);
	public final CombatTracker combatTracker = mock(CombatTracker.class);
	public final BankTracker bankTracker = mock(BankTracker.class);
	public final RuneSupply runeSupply = mock(RuneSupply.class);
	public final QuestTracker questTracker = mock(QuestTracker.class);
	public final SpellCastTracker spellCastTracker = mock(SpellCastTracker.class);

	public SpellFixture()
	{
		when(spellServices.getClient()).thenReturn(client);
		when(spellServices.getConfig()).thenReturn(config);
		when(spellServices.getCombatTracker()).thenReturn(combatTracker);
		when(spellServices.getBankTracker()).thenReturn(bankTracker);
		when(spellServices.getRuneSupply()).thenReturn(runeSupply);
		when(spellServices.getQuestTracker()).thenReturn(questTracker);
		when(spellServices.getSpellCastTracker()).thenReturn(spellCastTracker);
		when(spellServices.getDisplayFactory()).thenReturn(displayFactory);
		when(spellServices.getSpriteManager()).thenReturn(mock(SpriteManager.class));
		when(spellServices.getNotifier()).thenReturn(notifier);
		when(client.getSpriteOverrides()).thenReturn(new HashMap<>());
		when(client.getBoostedSkillLevel(Skill.MAGIC)).thenReturn(99);
		when(client.getRealSkillLevel(Skill.MAGIC)).thenReturn(99);
		when(questTracker.isFinished(any())).thenReturn(true);
		when(runeSupply.count(any())).thenReturn(1000);
	}

	public void spellbook(Spellbook spellbook)
	{
		when(client.getVarbitValue(VarbitID.SPELLBOOK)).thenReturn(spellbook.getVarbitValue());
	}

	public void inCombat(boolean inCombat)
	{
		when(combatTracker.isInCombat()).thenReturn(inCombat);
	}

	public void runes(Rune rune, int count)
	{
		when(runeSupply.count(rune)).thenReturn(count);
	}

	public void set(int varbit, int value)
	{
		when(client.getVarbitValue(varbit)).thenReturn(value);
	}

	public String tooltip(String overlayName)
	{
		Shown shown = shown(overlayName);
		return shown == null ? null : shown.getTooltip();
	}
}

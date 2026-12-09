package com.remindme;

import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.MenuAction;
import net.runelite.api.ParamID;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.util.Text;

/**
 * Which combat spell the player is using: the one they autocast, or one they cast by hand recently.
 */
@Singleton
public class SpellCastTracker
{
	// The game's table from autocast ID (the AUTOCAST_SPELL varbit) to the spell, which is an object
	// with its name in a param. gameval has no name for this enum.
	private static final int AUTOCAST_SPELLS_ENUM = 1986;
	// Same as CombatTracker's timeout, so a manual cast keeps counting while the fight lasts.
	private static final int MANUAL_CAST_TIMEOUT_TICKS = 10;
	private static final String CAST_OPTION = "Cast";
	private static final String TARGET_SEPARATOR = " -> ";

	private final Client client;
	private final CombatStyleTracker combatStyleTracker;

	private String lastManualSpell;
	private int lastManualCastTick = Integer.MIN_VALUE / 2;

	@Inject
	SpellCastTracker(Client client, CombatStyleTracker combatStyleTracker)
	{
		this.client = client;
		this.combatStyleTracker = combatStyleTracker;
	}

	public void reset()
	{
		lastManualSpell = null;
		lastManualCastTick = Integer.MIN_VALUE / 2;
	}

	/**
	 * Whether the player is casting one of {@code spellNames}: autocasting it (with a casting attack style),
	 * or cast it on a target by hand recently. Must be called on the client thread.
	 */
	public boolean isUsing(Set<String> spellNames)
	{
		if (lastManualSpell != null && client.getTickCount() - lastManualCastTick <= MANUAL_CAST_TIMEOUT_TICKS
			&& spellNames.contains(lastManualSpell))
		{
			return true;
		}
		String autocast = autocastSpell();
		return autocast != null && spellNames.contains(autocast) && combatStyleTracker.current() == CombatStyle.MAGIC;
	}

	private String autocastSpell()
	{
		int autocastId = client.getVarbitValue(VarbitID.AUTOCAST_SPELL);
		if (autocastId == 0)
		{
			return null;
		}
		EnumComposition spells = client.getEnum(AUTOCAST_SPELLS_ENUM);
		int spellObject = spells.getIntValue(autocastId);
		if (spellObject <= 0)
		{
			return null;
		}
		return client.getItemDefinition(spellObject).getStringValue(ParamID.SPELL_NAME);
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		MenuAction action = event.getMenuAction();
		if ((action == MenuAction.WIDGET_TARGET_ON_NPC || action == MenuAction.WIDGET_TARGET_ON_PLAYER)
			&& CAST_OPTION.equals(event.getMenuOption()))
		{
			// e.g. "<col=00ff00>Inferior Demonbane</col><col=ffffff> -> <col=ffff00>Lesser demon..."
			String target = Text.removeTags(event.getMenuTarget());
			int separator = target.indexOf(TARGET_SEPARATOR);
			lastManualSpell = (separator >= 0 ? target.substring(0, separator) : target).trim();
			lastManualCastTick = client.getTickCount();
		}
	}
}

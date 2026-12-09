package com.remindme.spell;

import com.remindme.ReminderOverride;
import com.remindme.Rune;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.WorldType;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.gameval.VarbitID;

/**
 * Vengeance: in combat, when it's neither active nor on cooldown. By default only in PvP: in the Wilderness
 * or on a PvP world, fighting a player, with HP above a threshold.
 */
@Singleton
public class VengeanceReminder extends SpellReminder
{
	private static final int LEVEL = 94;
	private static final SpellCost COST = SpellCost.of(Rune.ASTRAL, 4, Rune.DEATH, 2, Rune.EARTH, 10);

	@Inject
	VengeanceReminder(SpellServices services)
	{
		super(services, "Vengeance", "remindMeVengeance", SpriteID.LunarMagicOn.VENGEANCE);
	}

	@Override
	protected boolean canEverCast()
	{
		return hasMagicLevel(LEVEL) && questFinished(Quest.LUNAR_DIPLOMACY);
	}

	@Override
	protected String castTooltip()
	{
		boolean situation = config.vengeancePvpOnly() ? inPvpFight() : inCombat();
		if (situation && !isSet(VarbitID.VENGEANCE_REBOUND) && !isSet(VarbitID.VENGEANCE_TIMELIMIT)
			&& canCastNow(Spellbook.LUNAR, COST))
		{
			return "Cast Vengeance";
		}
		return null;
	}

	private boolean inPvpFight()
	{
		boolean pvpArea = isSet(VarbitID.INSIDE_WILDERNESS) || WorldType.isPvpWorld(client.getWorldType());
		int maxHp = client.getRealSkillLevel(Skill.HITPOINTS);
		int hpPercent = maxHp > 0 ? client.getBoostedSkillLevel(Skill.HITPOINTS) * 100 / maxHp : 0;
		return pvpArea && services.getCombatTracker().isFightingPlayer() && hpPercent > config.vengeanceHpThreshold();
	}

	@Override
	protected boolean castEnabled()
	{
		return config.vengeanceCastEnabled();
	}

	@Override
	protected ReminderOverride castFlash()
	{
		return config.vengeanceCastFlash();
	}

	@Override
	protected ReminderOverride castNotify()
	{
		return config.vengeanceCastNotify();
	}
}

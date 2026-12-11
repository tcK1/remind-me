package com.remindme.spell;

import com.remindme.ReminderOverride;
import com.remindme.Rune;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Quest;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;

/**
 * Death Charge: in combat, with special attack energy at or below the threshold, so the 15% it gives back
 * on the next kill isn't wasted.
 */
@Singleton
public class DeathChargeReminder extends SpellReminder
{
	private static final int LEVEL = 80;
	private static final SpellCost COST = SpellCost.of(Rune.DEATH, 1, Rune.BLOOD, 1, Rune.SOUL, 1);

	@Inject
	DeathChargeReminder(SpellServices services)
	{
		super(services, "Death Charge", "remindMeDeathCharge", SpriteID.MagicNecroOn.DEATH_CHARGE);
	}

	@Override
	protected boolean canEverCast()
	{
		return hasMagicLevel(LEVEL) && questFinished(Quest.A_KINGDOM_DIVIDED);
	}

	@Override
	protected String castTooltip()
	{
		// The game stores special attack energy in tenths of a percent.
		int specialAttack = client.getVarpValue(VarPlayerID.SA_ENERGY) / 10;
		if (inCombat() && specialAttack <= config.deathChargeSpecThreshold()
			&& !isSet(VarbitID.ARCEUUS_DEATH_CHARGE_ACTIVE) && !isSet(VarbitID.ARCEUUS_DEATH_CHARGE_COOLDOWN)
			&& canCastNow(Spellbook.ARCEUUS, COST))
		{
			return "Cast Death Charge</br>Special attack: " + specialAttack + "%";
		}
		return null;
	}

	@Override
	protected boolean castEnabled()
	{
		return config.deathChargeCastEnabled();
	}

	@Override
	protected ReminderOverride castFlash()
	{
		return config.deathChargeCastFlash();
	}

	@Override
	protected ReminderOverride castNotify()
	{
		return config.deathChargeCastNotify();
	}
}

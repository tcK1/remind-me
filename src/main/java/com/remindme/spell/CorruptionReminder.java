package com.remindme.spell;

import com.remindme.ReminderMark;
import com.remindme.ReminderOverride;
import com.remindme.status.StatusTracker;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Quest;
import net.runelite.api.gameval.SpriteID;

/**
 * Corruption's cure is Ward of Arceuus, a spell rather than an item: while corrupted, when the Ward can be cast
 * now (Arceuus spellbook, runes, the Ward neither up nor on cooldown). Uses the Ward reminder's tracking of
 * whether the Ward is up, which runs even when that reminder is off. Listed with the status reminders in the config.
 */
@Singleton
public class CorruptionReminder extends SpellReminder
{
	private final StatusTracker statusTracker;
	private final WardOfArceuusReminder ward;

	@Inject
	CorruptionReminder(SpellServices services, StatusTracker statusTracker, WardOfArceuusReminder ward)
	{
		super(services, "Corruption", "remindMeStatusCorruption", SpriteID.MagicNecroOn.WARD_OF_ARCEUUS);
		this.statusTracker = statusTracker;
		this.ward = ward;
	}

	@Override
	protected boolean canEverCast()
	{
		return hasMagicLevel(WardOfArceuusReminder.LEVEL) && questFinished(Quest.A_KINGDOM_DIVIDED);
	}

	@Override
	protected String castTooltip()
	{
		if (statusTracker.isCorrupted() && !ward.isUpOrOnCooldown()
			&& canCastNow(Spellbook.ARCEUUS, WardOfArceuusReminder.COST))
		{
			return "Corrupted: cast Ward of Arceuus";
		}
		return null;
	}

	@Override
	protected String castSubject()
	{
		return "Ward of Arceuus";
	}

	@Override
	protected ReminderMark castMark()
	{
		// A status cure, marked like the other status reminders.
		return ReminderMark.CURE;
	}

	@Override
	protected String castNotification()
	{
		return "Corrupted! Cast Ward of Arceuus.";
	}

	@Override
	protected boolean castEnabled()
	{
		return config.corruptionCureEnabled();
	}

	@Override
	protected ReminderOverride castFlash()
	{
		return config.corruptionCureFlash();
	}

	@Override
	protected ReminderOverride castNotify()
	{
		return config.corruptionCureNotify();
	}
}

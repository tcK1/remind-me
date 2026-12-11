package com.remindme.spell;

import com.remindme.ReminderOverride;
import com.remindme.Rune;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.gameval.VarbitID;

/**
 * Ward of Arceuus: in combat with demonbane gear (a demonbane weapon, or casting a Demonbane spell), when the
 * Ward isn't up or on cooldown. The game only exposes the cooldown, which starts when the Ward is cast; the
 * Ward itself lasts one tick per Magic level at the time of casting, which outlasts the cooldown.
 */
@Singleton
public class WardOfArceuusReminder extends SpellReminder
{
	static final int LEVEL = 73;
	static final SpellCost COST = SpellCost.of(Rune.COSMIC, 1, Rune.NATURE, 2, Rune.SOUL, 4);

	private boolean wasOnCooldown;
	private int activeUntilTick = Integer.MIN_VALUE / 2;

	@Inject
	WardOfArceuusReminder(SpellServices services)
	{
		super(services, "Ward of Arceuus", "remindMeWardOfArceuus", SpriteID.MagicNecroOn.WARD_OF_ARCEUUS);
	}

	@Override
	protected void track()
	{
		boolean onCooldown = isSet(VarbitID.ARCEUUS_WARD_COOLDOWN);
		if (onCooldown && !wasOnCooldown)
		{
			activeUntilTick = client.getTickCount() + client.getBoostedSkillLevel(Skill.MAGIC);
		}
		wasOnCooldown = onCooldown;
	}

	@Override
	protected void reset()
	{
		wasOnCooldown = false;
		activeUntilTick = Integer.MIN_VALUE / 2;
	}

	@Override
	protected boolean canEverCast()
	{
		return hasMagicLevel(LEVEL) && questFinished(Quest.A_KINGDOM_DIVIDED);
	}

	@Override
	protected String castTooltip()
	{
		boolean demonbane = DemonbaneGear.isWeaponEquipped(client)
			|| services.getSpellCastTracker().isUsing(DemonbaneGear.SPELLS);
		if (inCombat() && !isUpOrOnCooldown() && demonbane && canCastNow(Spellbook.ARCEUUS, COST))
		{
			return "Cast Ward of Arceuus";
		}
		return null;
	}

	/**
	 * Whether the Ward is up or on cooldown, i.e. casting it now isn't possible or isn't needed. Tracked every
	 * tick even when this reminder is off, so the corruption reminder can rely on it.
	 */
	boolean isUpOrOnCooldown()
	{
		return client.getTickCount() < activeUntilTick || wasOnCooldown;
	}

	@Override
	protected boolean castEnabled()
	{
		return config.wardOfArceuusCastEnabled();
	}

	@Override
	protected ReminderOverride castFlash()
	{
		return config.wardOfArceuusCastFlash();
	}

	@Override
	protected ReminderOverride castNotify()
	{
		return config.wardOfArceuusCastNotify();
	}
}

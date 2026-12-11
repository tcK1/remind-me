package com.remindme.spell;

import com.remindme.ReminderOverride;
import com.remindme.Rune;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Quest;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.eventbus.Subscribe;

/**
 * Shadow Veil: while pickpocketing, when it's neither active nor on cooldown.
 */
@Singleton
public class ShadowVeilReminder extends SpellReminder
{
	private static final int LEVEL = 47;
	private static final SpellCost COST = SpellCost.of(Rune.EARTH, 5, Rune.FIRE, 5, Rune.COSMIC, 5);
	private static final String PICKPOCKET_OPTION = "Pickpocket";
	// About 6 seconds: pickpocketing clicks come every few ticks, so this bridges stuns and walking.
	private static final int PICKPOCKET_TIMEOUT_TICKS = 10;

	private int lastPickpocketTick = Integer.MIN_VALUE / 2;

	@Inject
	ShadowVeilReminder(SpellServices services)
	{
		super(services, "Shadow Veil", "remindMeShadowVeil", SpriteID.MagicNecroOn.SHADOW_VEIL);
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		if (PICKPOCKET_OPTION.equals(event.getMenuOption()))
		{
			lastPickpocketTick = client.getTickCount();
		}
	}

	@Override
	protected void reset()
	{
		lastPickpocketTick = Integer.MIN_VALUE / 2;
	}

	@Override
	protected boolean canEverCast()
	{
		return hasMagicLevel(LEVEL) && questFinished(Quest.A_KINGDOM_DIVIDED);
	}

	@Override
	protected String castTooltip()
	{
		boolean pickpocketing = client.getTickCount() - lastPickpocketTick <= PICKPOCKET_TIMEOUT_TICKS;
		if (pickpocketing && !isSet(VarbitID.ARCEUUS_SHADOW_VEIL_ACTIVE) && !isSet(VarbitID.ARCEUUS_SHADOW_VEIL_COOLDOWN)
			&& canCastNow(Spellbook.ARCEUUS, COST))
		{
			return "Cast Shadow Veil";
		}
		return null;
	}

	@Override
	protected boolean castEnabled()
	{
		return config.shadowVeilCastEnabled();
	}

	@Override
	protected ReminderOverride castFlash()
	{
		return config.shadowVeilCastFlash();
	}

	@Override
	protected ReminderOverride castNotify()
	{
		return config.shadowVeilCastNotify();
	}
}

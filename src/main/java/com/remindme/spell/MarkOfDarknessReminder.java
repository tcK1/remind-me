package com.remindme.spell;

import com.remindme.ReminderOverride;
import com.remindme.Rune;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.gameval.SpriteID;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.util.Text;

/**
 * Mark of Darkness: in combat while casting a Demonbane spell, when the Mark isn't up. The game doesn't
 * expose whether the Mark is up, so it's tracked from the chat messages when it's placed and when it fades.
 */
@Singleton
public class MarkOfDarknessReminder extends SpellReminder
{
	private static final int LEVEL = 59;
	private static final SpellCost COST = SpellCost.of(Rune.COSMIC, 1, Rune.SOUL, 1);
	private static final String PLACED_MESSAGE = "You have placed a Mark of Darkness upon yourself";
	private static final String FADED_MESSAGE = "Your Mark of Darkness has faded away";
	// The Mark lasts 3 ticks per Magic level, 5 times longer with a purging staff. If the fade message is
	// somehow missed, stop assuming it's up after the longest it could last.
	private static final int MAX_TICKS_PER_LEVEL = 3 * 5;

	private int activeUntilTick = Integer.MIN_VALUE / 2;

	@Inject
	MarkOfDarknessReminder(SpellServices services)
	{
		super(services, "Mark of Darkness", "remindMeMarkOfDarkness", SpriteID.MagicNecroOn.MARK_OF_DARKNESS);
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}
		String message = Text.removeTags(event.getMessage());
		if (message.startsWith(PLACED_MESSAGE))
		{
			activeUntilTick = client.getTickCount() + client.getRealSkillLevel(Skill.MAGIC) * MAX_TICKS_PER_LEVEL;
		}
		else if (message.startsWith(FADED_MESSAGE))
		{
			activeUntilTick = Integer.MIN_VALUE / 2;
		}
	}

	@Override
	protected void reset()
	{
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
		boolean active = client.getTickCount() < activeUntilTick;
		if (inCombat() && !active && services.getSpellCastTracker().isUsing(DemonbaneGear.SPELLS)
			&& canCastNow(Spellbook.ARCEUUS, COST))
		{
			return "Cast Mark of Darkness";
		}
		return null;
	}

	@Override
	protected boolean castEnabled()
	{
		return config.markOfDarknessCastEnabled();
	}

	@Override
	protected ReminderOverride castFlash()
	{
		return config.markOfDarknessCastFlash();
	}

	@Override
	protected ReminderOverride castNotify()
	{
		return config.markOfDarknessCastNotify();
	}
}

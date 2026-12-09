package com.remindme.thrall;

import com.remindme.ReminderOverride;
import com.remindme.spell.SpellReminder;
import com.remindme.spell.SpellServices;
import com.remindme.spell.Spellbook;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Quest;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.gameval.VarbitID;

/**
 * Reminds the player to cast a thrall.
 * <ul>
 *     <li>In combat, with everything needed and no thrall up: yellow "!".</li>
 *     <li>Out of combat near a bank, with at least 2 of spellbook, Book of the Dead and runes but missing
 *     something needed: red "!", with what's missing in the tooltip.</li>
 * </ul>
 */
@Singleton
public class ThrallReminder extends SpellReminder
{
	// Only warn about missing requirements once the player is clearly preparing to use thralls,
	// so e.g. just being on the Arceuus spellbook doesn't trigger the warning.
	private static final int MAIN_REQUIREMENTS_TO_WARN = 2;
	// Resurrect Greater Ghost: gameval has no name for it, the ID matches the Resource Packs plugin's sprite list.
	private static final int ICON_SPRITE_ID = SpriteID.MagicNecroOn._45;

	@Inject
	ThrallReminder(SpellServices services)
	{
		super(services, "Thrall", "remindMeThrall", ICON_SPRITE_ID);
	}

	@Override
	protected boolean canEverCast()
	{
		// Players who can't cast this tier don't use thralls, so don't remind them at all.
		return hasMagicLevel(config.thrallTier().getMagicLevel()) && questFinished(Quest.A_KINGDOM_DIVIDED);
	}

	@Override
	protected String castTooltip()
	{
		ThrallTier tier = config.thrallTier();
		if (inCombat() && canCastNow(Spellbook.ARCEUUS, tier.getCost()) && hasItem(ItemID.BOOK_OF_THE_DEAD)
			&& !isThrallUp())
		{
			return "Cast " + castSubject();
		}
		return null;
	}

	@Override
	protected List<String> missingRequirements()
	{
		if (inCombat() || !services.getBankTracker().isNearBank())
		{
			return null;
		}

		List<String> missing = new ArrayList<>();
		int met = 0;
		if (onSpellbook(Spellbook.ARCEUUS))
		{
			met++;
		}
		else
		{
			missing.add(Spellbook.ARCEUUS.getDisplayName());
		}
		if (hasItem(ItemID.BOOK_OF_THE_DEAD))
		{
			met++;
		}
		else
		{
			missing.add("Book of the Dead");
		}
		List<String> runes = missingRunes(config.thrallTier().getCost());
		if (runes.isEmpty())
		{
			met++;
		}
		missing.addAll(runes);

		return met >= MAIN_REQUIREMENTS_TO_WARN ? missing : null;
	}

	@Override
	protected String castSubject()
	{
		return "a " + config.thrallTier().getDisplayName().toLowerCase() + " thrall";
	}

	@Override
	protected String castNotification()
	{
		return "Cast a thrall!";
	}

	private boolean isThrallUp()
	{
		return isSet(VarbitID.ARCEUUS_RESURRECTION_ACTIVE) || isSet(VarbitID.ARCEUUS_RESURRECTION_COOLDOWN);
	}

	@Override
	protected boolean castEnabled()
	{
		return config.thrallCastEnabled();
	}

	@Override
	protected ReminderOverride castFlash()
	{
		return config.thrallCastFlash();
	}

	@Override
	protected ReminderOverride castNotify()
	{
		return config.thrallCastNotify();
	}

	@Override
	protected boolean requirementsEnabled()
	{
		return config.thrallRequirementsEnabled();
	}

	@Override
	protected ReminderOverride requirementsFlash()
	{
		return config.thrallRequirementsFlash();
	}

	@Override
	protected ReminderOverride requirementsNotify()
	{
		return config.thrallRequirementsNotify();
	}
}

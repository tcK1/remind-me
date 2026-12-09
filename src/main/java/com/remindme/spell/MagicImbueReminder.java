package com.remindme.spell;

import com.remindme.ReminderOverride;
import com.remindme.Rune;
import com.remindme.RunecraftAltar;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Quest;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.gameval.VarbitID;

/**
 * Magic Imbue, for crafting combination runes without a talisman:
 * <ul>
 *     <li>Cast reminder: at an elemental altar, carrying essence and runes of another element (which combine
 *     with this altar) but not that element's talisman, with Imbue not up.</li>
 *     <li>Requirements reminder: out of combat near a bank, with at least 2 of spellbook, runes and essence,
 *     and something missing.</li>
 * </ul>
 */
@Singleton
public class MagicImbueReminder extends SpellReminder
{
	private static final int LEVEL = 82;
	private static final SpellCost COST = SpellCost.of(Rune.ASTRAL, 2, Rune.FIRE, 7, Rune.WATER, 7);
	private static final int MAIN_REQUIREMENTS_TO_WARN = 2;

	@Inject
	MagicImbueReminder(SpellServices services)
	{
		super(services, "Magic Imbue", "remindMeMagicImbue", SpriteID.LunarMagicOn.MAGIC_IMBUE);
	}

	@Override
	protected boolean canEverCast()
	{
		return hasMagicLevel(LEVEL) && questFinished(Quest.LUNAR_DIPLOMACY);
	}

	@Override
	protected String castTooltip()
	{
		RunecraftAltar altar = RunecraftAltar.current(client);
		if (altar == null || isSet(VarbitID.MAGIC_IMBUE_ACTIVE) || !hasEssence() || !canCastNow(Spellbook.LUNAR, COST))
		{
			return null;
		}
		for (RunecraftAltar other : RunecraftAltar.values())
		{
			if (other != altar && contains(InventoryID.INV, other.getRuneId()) && !contains(InventoryID.INV, other.getTalismanId()))
			{
				return "Cast Magic Imbue";
			}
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
		if (onSpellbook(Spellbook.LUNAR))
		{
			met++;
		}
		else
		{
			missing.add(Spellbook.LUNAR.getDisplayName());
		}
		if (hasEssence())
		{
			met++;
		}
		else
		{
			missing.add("Pure or daeyalt essence");
		}
		List<String> runes = missingRunes(COST);
		if (runes.isEmpty())
		{
			met++;
		}
		missing.addAll(runes);

		return met >= MAIN_REQUIREMENTS_TO_WARN ? missing : null;
	}

	private boolean hasEssence()
	{
		return RunecraftAltar.hasEssence(client);
	}

	@Override
	protected boolean castEnabled()
	{
		return config.magicImbueCastEnabled();
	}

	@Override
	protected ReminderOverride castFlash()
	{
		return config.magicImbueCastFlash();
	}

	@Override
	protected ReminderOverride castNotify()
	{
		return config.magicImbueCastNotify();
	}

	@Override
	protected boolean requirementsEnabled()
	{
		return config.magicImbueRequirementsEnabled();
	}

	@Override
	protected ReminderOverride requirementsFlash()
	{
		return config.magicImbueRequirementsFlash();
	}

	@Override
	protected ReminderOverride requirementsNotify()
	{
		return config.magicImbueRequirementsNotify();
	}
}

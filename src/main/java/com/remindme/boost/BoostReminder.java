package com.remindme.boost;

import com.remindme.CombatStyleTracker;
import com.remindme.CombatTracker;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderGroup;
import com.remindme.ReminderMark;
import com.remindme.ReminderServices;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Skill;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;

/**
 * Reminds the player to boost a combat skill: in combat, fighting with the matching style, with a skill's
 * boost at or below the threshold, and an item in the inventory that boosts it. One reminder per style.
 */
@Singleton
public class BoostReminder extends ReminderGroup<BoostStyle>
{
	private final CombatTracker combatTracker;
	private final CombatStyleTracker combatStyleTracker;

	// Item ID -> name without the dose suffix.
	private final Map<Integer, String> baseNames = new HashMap<>();

	@Inject
	BoostReminder(ReminderServices services, CombatTracker combatTracker, CombatStyleTracker combatStyleTracker)
	{
		super(services, BoostStyle.class);
		this.combatTracker = combatTracker;
		this.combatStyleTracker = combatStyleTracker;
	}

	@Override
	protected String settingsKey(BoostStyle style)
	{
		return style.getDisplayName().toLowerCase() + "Boost";
	}

	@Override
	protected int defaultIconItemId(BoostStyle style)
	{
		return style.getEditModeItemId();
	}

	@Override
	protected ReminderMark editModeMark()
	{
		return ReminderMark.BOOST;
	}

	@Override
	protected String editModeName(BoostStyle style)
	{
		return style.getDisplayName() + " boost reminder";
	}

	/**
	 * The reminder to show for {@code style}, or null when the player isn't fighting with it, no watched skill
	 * needs a boost, or nothing in the inventory can boost one that does.
	 */
	@Override
	protected Shown check(BoostStyle style)
	{
		if (!combatTracker.isInCombat() || combatStyleTracker.current() != style.getCombatStyle())
		{
			return null;
		}
		int threshold = setting(style, "Threshold", Integer.class, 0);
		List<Skill> low = new ArrayList<>();
		for (Skill skill : watchedSkills(style))
		{
			if (boost(skill) <= threshold)
			{
				low.add(skill);
			}
		}
		if (low.isEmpty())
		{
			return null;
		}

		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory == null)
		{
			return null;
		}
		for (Item item : inventory.getItems())
		{
			if (item.getId() <= 0)
			{
				continue;
			}
			String baseName = baseName(item.getId());
			List<Skill> boosted = new ArrayList<>();
			for (Skill skill : low)
			{
				if (BoostItems.boosts(baseName, skill))
				{
					boosted.add(skill);
				}
			}
			if (boosted.isEmpty() || !isUsable(baseName))
			{
				continue;
			}

			setIcon(style, item.getId());
			String name = itemManager.getItemComposition(item.getId()).getName();
			String action = isHeart(baseName) ? "Use " : "Drink ";
			StringBuilder tooltip = new StringBuilder(action + name);
			List<String> skillNames = new ArrayList<>();
			for (Skill skill : boosted)
			{
				int boost = boost(skill);
				tooltip.append("</br>").append(skill.getName()).append(": ")
					.append(boost >= 0 ? "+" : "").append(boost);
				skillNames.add(skill.getName());
			}
			String notification = action + name + " to boost " + String.join(", ", skillNames) + ".";
			return new Shown(ReminderMark.BOOST, tooltip.toString(), flash(style), List.of(notification));
		}
		return null;
	}

	private int boost(Skill skill)
	{
		return client.getBoostedSkillLevel(skill) - client.getRealSkillLevel(skill);
	}

	private boolean isUsable(String baseName)
	{
		// The hearts can be used again only after their cooldown.
		return !isHeart(baseName) || client.getVarbitValue(VarbitID.IMBUED_HEART_TIMER) == 0;
	}

	private static boolean isHeart(String baseName)
	{
		return BoostItems.IMBUED_HEART.equals(baseName) || BoostItems.SATURATED_HEART.equals(baseName);
	}

	private String baseName(int itemId)
	{
		return baseNames.computeIfAbsent(itemId,
			id -> BoostItems.baseName(itemManager.getItemComposition(id).getName()));
	}

	private List<Skill> watchedSkills(BoostStyle style)
	{
		switch (style)
		{
			case MELEE:
				List<Skill> skills = new ArrayList<>();
				if (config.meleeBoostAttack())
				{
					skills.add(Skill.ATTACK);
				}
				if (config.meleeBoostStrength())
				{
					skills.add(Skill.STRENGTH);
				}
				if (config.meleeBoostDefence())
				{
					skills.add(Skill.DEFENCE);
				}
				return skills;
			case RANGED:
				return List.of(Skill.RANGED);
			default:
				return List.of(Skill.MAGIC);
		}
	}
}

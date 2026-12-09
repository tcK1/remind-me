package com.remindme.boost;

import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderGroup;
import com.remindme.ReminderMark;
import com.remindme.ReminderServices;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Skill;
import net.runelite.api.events.StatChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.eventbus.Subscribe;

/**
 * Reminds the player to boost a gathering skill with their tool's special attack: while training the skill,
 * with its boost at or below the threshold, full special attack energy, and a tool with the special attack
 * worn, or in the inventory with the levels to wield it. One reminder per skill.
 */
@Singleton
public class SkillingBoostReminder extends ReminderGroup<SkillingTool>
{
	// How long after the last experience drop the player still counts as training the skill. Some catches
	// and rocks take a while, so it's generous.
	private static final int TRAINING_TICKS = 50;
	// The special attacks use all the energy, stored as tenths of a percent.
	private static final int FULL_ENERGY = 1000;

	private final Map<Skill, Integer> lastXp = new EnumMap<>(Skill.class);
	// Tick of each skill's last experience drop.
	private final Map<Skill, Integer> lastGain = new EnumMap<>(Skill.class);

	@Inject
	SkillingBoostReminder(ReminderServices services)
	{
		super(services, SkillingTool.class);
	}

	@Override
	protected String settingsKey(SkillingTool tool)
	{
		return tool.getConfigKey() + "Boost";
	}

	@Override
	protected int defaultIconItemId(SkillingTool tool)
	{
		return tool.getEditModeItemId();
	}

	@Override
	protected ReminderMark editModeMark()
	{
		return ReminderMark.BOOST;
	}

	@Override
	protected String editModeName(SkillingTool tool)
	{
		return tool.getDisplayName() + " boost reminder";
	}

	@Override
	protected void reset()
	{
		lastXp.clear();
		lastGain.clear();
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		Integer previous = lastXp.put(event.getSkill(), event.getXp());
		// The first value after logging in isn't a gain.
		if (previous != null && event.getXp() > previous)
		{
			lastGain.put(event.getSkill(), client.getTickCount());
		}
	}

	/**
	 * The reminder to show, or null when the player isn't training the skill, doesn't need a boost, lacks the
	 * energy, or has no tool with the special attack, worn or in the inventory.
	 */
	@Override
	protected Shown check(SkillingTool tool)
	{
		Skill skill = tool.getSkill();
		int boost = client.getBoostedSkillLevel(skill) - client.getRealSkillLevel(skill);
		if (!isTraining(skill) || boost > setting(tool, "Threshold", Integer.class, 0)
			|| client.getVarpValue(VarPlayerID.SA_ENERGY) < FULL_ENERGY)
		{
			return null;
		}
		Item worn = find(InventoryID.WORN, tool);
		Item item = worn != null ? worn : find(InventoryID.INV, tool);
		if (item == null)
		{
			return null;
		}
		setIcon(tool, item.getId());
		String name = itemManager.getItemComposition(item.getId()).getName();
		String action = worn != null
			? "Use the " + name + "'s special attack"
			: "Wield the " + name + " and use its special attack";
		String tooltip = action + "</br>" + tool.getDisplayName() + ": " + (boost >= 0 ? "+" : "") + boost;
		return new Shown(ReminderMark.BOOST, tooltip, flash(tool),
			List.of(action + " to boost " + tool.getDisplayName() + "."));
	}

	private boolean isTraining(Skill skill)
	{
		Integer tick = lastGain.get(skill);
		return tick != null && client.getTickCount() - tick <= TRAINING_TICKS;
	}

	private Item find(int containerId, SkillingTool tool)
	{
		ItemContainer container = client.getItemContainer(containerId);
		if (container == null)
		{
			return null;
		}
		for (Item each : container.getItems())
		{
			if (each.getId() <= 0)
			{
				continue;
			}
			String name = lowerCaseName(each.getId());
			// A worn tool is already wielded; one in the inventory has to be wieldable.
			if (tool.getToolNames().contains(name) && (containerId == InventoryID.WORN || canWield(name)))
			{
				return each;
			}
		}
		return null;
	}

	/**
	 * Whether the player's levels (boosts included, as for any wield requirement) are enough to wield the
	 * tool, which its special attack needs: 60 Attack for dragon and infernal tools, 65 for 3rd Age, and 70
	 * Attack and 50 Agility for crystal.
	 */
	private boolean canWield(String toolName)
	{
		int attack = client.getBoostedSkillLevel(Skill.ATTACK);
		if (toolName.startsWith("crystal"))
		{
			return attack >= 70 && client.getBoostedSkillLevel(Skill.AGILITY) >= 50;
		}
		if (toolName.startsWith("3rd age"))
		{
			return attack >= 65;
		}
		return attack >= 60;
	}
}

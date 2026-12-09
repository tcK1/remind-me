package com.remindme.boost;

import com.remindme.RemindMeConfig;
import com.remindme.RemindMePlugin;
import com.remindme.ReminderDisplay;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderDisplayFactory;
import com.remindme.ReminderMark;
import com.remindme.ReminderOverride;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Skill;
import net.runelite.api.events.StatChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.Notifier;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.util.AsyncBufferedImage;

/**
 * Reminds the player to boost a gathering skill with their tool's special attack: while training the skill,
 * with its boost at or below the threshold, full special attack energy, and a tool with the special attack
 * worn, or in the inventory with the levels to wield it. One reminder per skill.
 */
@Singleton
public class SkillingBoostReminder
{
	// How long after the last experience drop the player still counts as training the skill. Some catches
	// and rocks take a while, so it's generous.
	private static final int TRAINING_TICKS = 50;
	// The special attacks use all the energy, stored as tenths of a percent.
	private static final int FULL_ENERGY = 1000;

	private final Client client;
	private final RemindMeConfig config;
	private final ConfigManager configManager;
	private final ReminderDisplayFactory displayFactory;
	private final ItemManager itemManager;
	private final Notifier notifier;

	private final Map<SkillingTool, ReminderDisplay> displays = new EnumMap<>(SkillingTool.class);
	private final Map<SkillingTool, Integer> iconItemIds = new EnumMap<>(SkillingTool.class);
	private final Map<SkillingTool, Boolean> active = new EnumMap<>(SkillingTool.class);
	private final Map<Skill, Integer> lastXp = new EnumMap<>(Skill.class);
	// Tick of each skill's last experience drop.
	private final Map<Skill, Integer> lastGain = new EnumMap<>(Skill.class);
	private final Map<Integer, String> itemNames = new HashMap<>();

	@Inject
	SkillingBoostReminder(Client client, RemindMeConfig config, ConfigManager configManager,
		ReminderDisplayFactory displayFactory, ItemManager itemManager, Notifier notifier)
	{
		this.client = client;
		this.config = config;
		this.configManager = configManager;
		this.displayFactory = displayFactory;
		this.itemManager = itemManager;
		this.notifier = notifier;
	}

	public void startUp(RemindMePlugin plugin)
	{
		for (SkillingTool tool : SkillingTool.values())
		{
			displays.put(tool, displayFactory.create(plugin, "remindMeBoost" + tool.getDisplayName()));
		}
		iconItemIds.clear();
		active.clear();
		reset();
	}

	public void shutDown()
	{
		displays.values().forEach(ReminderDisplay::shutDown);
		displays.clear();
	}

	public void reset()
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
	 * Re-evaluates the reminders. Call on the client thread, once per tick.
	 */
	public void update()
	{
		if (displays.isEmpty())
		{
			return;
		}
		for (SkillingTool tool : SkillingTool.values())
		{
			ReminderDisplay display = displays.get(tool);
			if (!enabled(tool))
			{
				display.hide();
				active.put(tool, false);
				continue;
			}

			if (config.editMode())
			{
				setIcon(tool, tool.getEditModeItemId());
				display.show(new Shown(ReminderMark.BOOST,
					tool.getDisplayName() + " boost reminder (edit mode)", flash(tool)));
				continue;
			}

			Shown shown = isTraining(tool.getSkill()) && needsBoost(tool)
				&& client.getVarpValue(VarPlayerID.SA_ENERGY) >= FULL_ENERGY ? check(tool) : null;
			boolean now = shown != null;
			if (now && !active.getOrDefault(tool, false))
			{
				notifier.notify(notify(tool).resolve(config.notification()), shown.details.get(0));
			}
			active.put(tool, now);
			display.show(shown);
		}
	}

	public void animate()
	{
		displays.values().forEach(ReminderDisplay::animate);
	}

	public void hide()
	{
		displays.values().forEach(ReminderDisplay::hide);
		active.clear();
	}

	private boolean isTraining(Skill skill)
	{
		Integer tick = lastGain.get(skill);
		return tick != null && client.getTickCount() - tick <= TRAINING_TICKS;
	}

	private boolean needsBoost(SkillingTool tool)
	{
		Skill skill = tool.getSkill();
		return client.getBoostedSkillLevel(skill) - client.getRealSkillLevel(skill) <= threshold(tool);
	}

	/**
	 * The reminder to show, or null when there's no tool with the special attack, worn or in the inventory.
	 */
	private Shown check(SkillingTool tool)
	{
		Item worn = find(InventoryID.WORN, tool);
		Item carried = worn == null ? find(InventoryID.INV, tool) : null;
		Item item = worn != null ? worn : carried;
		if (item == null)
		{
			return null;
		}
		setIcon(tool, item.getId());
		String name = itemManager.getItemComposition(item.getId()).getName();
		int boost = client.getBoostedSkillLevel(tool.getSkill()) - client.getRealSkillLevel(tool.getSkill());
		String action = worn != null
			? "Use the " + name + "'s special attack"
			: "Wield the " + name + " and use its special attack";
		String tooltip = action + "</br>" + tool.getDisplayName() + ": " + (boost >= 0 ? "+" : "") + boost;
		return new Shown(ReminderMark.BOOST, tooltip, flash(tool),
			List.of(action + " to boost " + tool.getDisplayName() + "."));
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
			String name = name(each.getId());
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

	private String name(int itemId)
	{
		return itemNames.computeIfAbsent(itemId,
			id -> itemManager.getItemComposition(id).getName().toLowerCase());
	}

	private void setIcon(SkillingTool tool, int itemId)
	{
		Integer current = iconItemIds.get(tool);
		if (current != null && current == itemId)
		{
			return;
		}
		iconItemIds.put(tool, itemId);
		ReminderDisplay display = displays.get(tool);
		AsyncBufferedImage image = itemManager.getImage(itemId);
		image.onLoaded(() ->
		{
			// Skip if the icon changed to another item while this one loaded.
			Integer latest = iconItemIds.get(tool);
			if (latest != null && latest == itemId)
			{
				display.setIcon(image);
			}
		});
	}

	// Each skill's settings are keyed by its config key, e.g. "miningBoostEnabled".

	private boolean enabled(SkillingTool tool)
	{
		Boolean value = configManager.getConfiguration(RemindMeConfig.GROUP,
			tool.getConfigKey() + "BoostEnabled", Boolean.class);
		return value == null || value;
	}

	private int threshold(SkillingTool tool)
	{
		Integer value = configManager.getConfiguration(RemindMeConfig.GROUP,
			tool.getConfigKey() + "BoostThreshold", Integer.class);
		return value == null ? 0 : value;
	}

	private boolean flash(SkillingTool tool)
	{
		return override(tool, "BoostFlashOverride").resolve(config.flash());
	}

	private ReminderOverride notify(SkillingTool tool)
	{
		return override(tool, "BoostNotify");
	}

	private ReminderOverride override(SkillingTool tool, String suffix)
	{
		ReminderOverride value = configManager.getConfiguration(RemindMeConfig.GROUP,
			tool.getConfigKey() + suffix, ReminderOverride.class);
		return value == null ? ReminderOverride.DEFAULT : value;
	}
}

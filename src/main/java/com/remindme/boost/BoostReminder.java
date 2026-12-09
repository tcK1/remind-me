package com.remindme.boost;

import com.remindme.RemindMeConfig;
import com.remindme.RemindMePlugin;
import com.remindme.CombatStyle;
import com.remindme.CombatStyleTracker;
import com.remindme.CombatTracker;
import com.remindme.ReminderDisplay;
import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderDisplayFactory;
import com.remindme.ReminderMark;
import java.util.ArrayList;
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
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.Notifier;
import net.runelite.client.config.Notification;
import net.runelite.client.game.ItemManager;
import net.runelite.client.util.AsyncBufferedImage;

/**
 * Reminds the player to boost a combat skill: in combat, fighting with the matching style, with a skill's
 * boost at or below the threshold, and an item in the inventory that boosts it. One reminder per style.
 */
@Singleton
public class BoostReminder
{
	private static final Skill[] RANGED_SKILLS = {Skill.RANGED};
	private static final Skill[] MAGIC_SKILLS = {Skill.MAGIC};

	private final Client client;
	private final RemindMeConfig config;
	private final CombatTracker combatTracker;
	private final CombatStyleTracker combatStyleTracker;
	private final ReminderDisplayFactory displayFactory;
	private final ItemManager itemManager;
	private final Notifier notifier;

	private final Map<BoostStyle, ReminderDisplay> displays = new EnumMap<>(BoostStyle.class);
	// The item each display's icon shows, so it's only reloaded when that changes.
	private final Map<BoostStyle, Integer> iconItemIds = new EnumMap<>(BoostStyle.class);
	// Whether each reminder was showing last tick, to notify only when it appears.
	private final Map<BoostStyle, Boolean> active = new EnumMap<>(BoostStyle.class);
	// Item ID -> name without the dose suffix.
	private final Map<Integer, String> baseNames = new HashMap<>();

	@Inject
	BoostReminder(Client client, RemindMeConfig config, CombatTracker combatTracker,
		CombatStyleTracker combatStyleTracker, ReminderDisplayFactory displayFactory, ItemManager itemManager,
		Notifier notifier)
	{
		this.client = client;
		this.config = config;
		this.combatTracker = combatTracker;
		this.combatStyleTracker = combatStyleTracker;
		this.displayFactory = displayFactory;
		this.itemManager = itemManager;
		this.notifier = notifier;
	}

	public void startUp(RemindMePlugin plugin)
	{
		for (BoostStyle style : BoostStyle.values())
		{
			displays.put(style, displayFactory.create(plugin, "remindMeBoost" + style.getDisplayName()));
		}
		iconItemIds.clear();
		active.clear();
	}

	public void shutDown()
	{
		displays.values().forEach(ReminderDisplay::shutDown);
		displays.clear();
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
		CombatStyle fighting = combatTracker.isInCombat() ? combatStyleTracker.current() : null;

		for (BoostStyle style : BoostStyle.values())
		{
			ReminderDisplay display = displays.get(style);
			if (!enabled(style))
			{
				display.hide();
				active.put(style, false);
				continue;
			}

			if (config.editMode())
			{
				setIcon(style, style.getEditModeItemId());
				display.show(new Shown(ReminderMark.BOOST,
					style.getDisplayName() + " boost reminder (edit mode)", flash(style)));
				continue;
			}

			Shown shown = null;
			if (fighting == style.getCombatStyle())
			{
				shown = check(style);
			}

			boolean now = shown != null;
			if (now && !active.getOrDefault(style, false))
			{
				notifier.notify(notification(style), String.join(" ", shown.details));
			}
			active.put(style, now);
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

	/**
	 * The reminder to show for {@code style}, or null when no watched skill needs a boost
	 * or nothing in the inventory can boost one that does.
	 */
	private Shown check(BoostStyle style)
	{
		int threshold = threshold(style);
		List<Skill> low = new ArrayList<>();
		for (Skill skill : watchedSkills(style))
		{
			if (client.getBoostedSkillLevel(skill) - client.getRealSkillLevel(skill) <= threshold)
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
				int boost = client.getBoostedSkillLevel(skill) - client.getRealSkillLevel(skill);
				tooltip.append("</br>").append(skill.getName()).append(": ")
					.append(boost >= 0 ? "+" : "").append(boost);
				skillNames.add(skill.getName());
			}
			String notification = action + name + " to boost " + String.join(", ", skillNames) + ".";
			return new Shown(ReminderMark.BOOST, tooltip.toString(), flash(style), List.of(notification));
		}
		return null;
	}

	private boolean isUsable(String baseName)
	{
		// The hearts can be used again only after their cooldown.
		if (isHeart(baseName))
		{
			return client.getVarbitValue(VarbitID.IMBUED_HEART_TIMER) == 0;
		}
		return true;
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

	private void setIcon(BoostStyle style, int itemId)
	{
		Integer current = iconItemIds.get(style);
		if (current != null && current == itemId)
		{
			return;
		}
		iconItemIds.put(style, itemId);
		ReminderDisplay display = displays.get(style);
		AsyncBufferedImage image = itemManager.getImage(itemId);
		image.onLoaded(() ->
		{
			// Skip if the icon changed to another item while this one loaded.
			Integer latest = iconItemIds.get(style);
			if (latest != null && latest == itemId)
			{
				display.setIcon(image);
			}
		});
	}

	private Skill[] watchedSkills(BoostStyle style)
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
				return skills.toArray(new Skill[0]);
			case RANGED:
				return RANGED_SKILLS;
			default:
				return MAGIC_SKILLS;
		}
	}

	private boolean enabled(BoostStyle style)
	{
		switch (style)
		{
			case MELEE:
				return config.meleeBoostEnabled();
			case RANGED:
				return config.rangedBoostEnabled();
			default:
				return config.magicBoostEnabled();
		}
	}

	private Notification notification(BoostStyle style)
	{
		switch (style)
		{
			case MELEE:
				return config.meleeBoostNotify().resolve(config.notification());
			case RANGED:
				return config.rangedBoostNotify().resolve(config.notification());
			default:
				return config.magicBoostNotify().resolve(config.notification());
		}
	}

	private boolean flash(BoostStyle style)
	{
		switch (style)
		{
			case MELEE:
				return config.meleeBoostFlash().resolve(config.flash());
			case RANGED:
				return config.rangedBoostFlash().resolve(config.flash());
			default:
				return config.magicBoostFlash().resolve(config.flash());
		}
	}

	private int threshold(BoostStyle style)
	{
		switch (style)
		{
			case MELEE:
				return config.meleeBoostThreshold();
			case RANGED:
				return config.rangedBoostThreshold();
			default:
				return config.magicBoostThreshold();
		}
	}
}

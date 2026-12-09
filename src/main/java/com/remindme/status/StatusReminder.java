package com.remindme.status;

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
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.Notifier;
import net.runelite.client.game.ItemManager;
import net.runelite.client.util.AsyncBufferedImage;

/**
 * Reminds the player to cure a status effect: while they have it and a cure is in the inventory, shows the
 * cure with a light blue "!". One reminder per effect.
 */
@Singleton
public class StatusReminder
{
	private final Client client;
	private final RemindMeConfig config;
	private final StatusTracker statusTracker;
	private final ReminderDisplayFactory displayFactory;
	private final ItemManager itemManager;
	private final Notifier notifier;

	private final Map<StatusEffect, ReminderDisplay> displays = new EnumMap<>(StatusEffect.class);
	// The item each display's icon shows, so it's only reloaded when that changes.
	private final Map<StatusEffect, Integer> iconItemIds = new EnumMap<>(StatusEffect.class);
	// Whether each reminder was showing last tick, to notify only when it appears.
	private final Map<StatusEffect, Boolean> active = new EnumMap<>(StatusEffect.class);
	// Item ID -> name without the dose suffix.
	private final Map<Integer, String> baseNames = new HashMap<>();

	@Inject
	StatusReminder(Client client, RemindMeConfig config, StatusTracker statusTracker,
		ReminderDisplayFactory displayFactory, ItemManager itemManager, Notifier notifier)
	{
		this.client = client;
		this.config = config;
		this.statusTracker = statusTracker;
		this.displayFactory = displayFactory;
		this.itemManager = itemManager;
		this.notifier = notifier;
	}

	public void startUp(RemindMePlugin plugin)
	{
		for (StatusEffect effect : StatusEffect.values())
		{
			displays.put(effect, displayFactory.create(plugin, "remindMeStatus" + effect.getDisplayName()));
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
		for (StatusEffect effect : StatusEffect.values())
		{
			ReminderDisplay display = displays.get(effect);
			if (!enabled(effect))
			{
				display.hide();
				active.put(effect, false);
				continue;
			}

			if (config.editMode())
			{
				setIcon(effect, effect.getEditModeItemId());
				display.show(new Shown(ReminderMark.CURE,
					effect.getDisplayName() + " cure reminder (edit mode)", flash(effect)));
				continue;
			}

			Shown shown = statusTracker.has(effect) ? check(effect) : null;
			boolean now = shown != null;
			if (now && !active.getOrDefault(effect, false))
			{
				notifier.notify(notify(effect).resolve(config.notification()), String.join(" ", shown.details));
			}
			active.put(effect, now);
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
	 * The reminder for {@code effect}, which the player has, or null when there's no cure in the inventory.
	 */
	private Shown check(StatusEffect effect)
	{
		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory == null)
		{
			return null;
		}
		Item cure = null;
		int rank = Integer.MAX_VALUE;
		for (Item item : inventory.getItems())
		{
			if (item.getId() <= 0)
			{
				continue;
			}
			int itemRank = effect.getCures().indexOf(baseName(item.getId()));
			if (itemRank >= 0 && itemRank < rank)
			{
				cure = item;
				rank = itemRank;
			}
		}
		if (cure == null)
		{
			return null;
		}

		setIcon(effect, cure.getId());
		ItemComposition composition = itemManager.getItemComposition(cure.getId());
		String use = action(composition) + " " + composition.getName();
		return new Shown(ReminderMark.CURE, effect.getCondition() + ": " + use.toLowerCase().charAt(0)
			+ use.substring(1), flash(effect), List.of(effect.getCondition() + "! " + use + "."));
	}

	/**
	 * The item's first inventory option, e.g. "Drink", "Eat" or "Apply".
	 */
	private static String action(ItemComposition composition)
	{
		String[] actions = composition.getInventoryActions();
		return actions != null && actions.length > 0 && actions[0] != null ? actions[0] : "Use";
	}

	private String baseName(int itemId)
	{
		return baseNames.computeIfAbsent(itemId,
			id -> itemManager.getItemComposition(id).getName().replaceFirst("\\s*\\(\\d\\)$", ""));
	}

	private void setIcon(StatusEffect effect, int itemId)
	{
		Integer current = iconItemIds.get(effect);
		if (current != null && current == itemId)
		{
			return;
		}
		iconItemIds.put(effect, itemId);
		ReminderDisplay display = displays.get(effect);
		AsyncBufferedImage image = itemManager.getImage(itemId);
		image.onLoaded(() ->
		{
			// Skip if the icon changed to another item while this one loaded.
			Integer latest = iconItemIds.get(effect);
			if (latest != null && latest == itemId)
			{
				display.setIcon(image);
			}
		});
	}

	private boolean enabled(StatusEffect effect)
	{
		switch (effect)
		{
			case POISON:
				return config.poisonCureEnabled();
			case VENOM:
				return config.venomCureEnabled();
			case DISEASE:
				return config.diseaseCureEnabled();
			default:
				return config.bleedCureEnabled();
		}
	}

	private boolean flash(StatusEffect effect)
	{
		ReminderOverride override;
		switch (effect)
		{
			case POISON:
				override = config.poisonCureFlash();
				break;
			case VENOM:
				override = config.venomCureFlash();
				break;
			case DISEASE:
				override = config.diseaseCureFlash();
				break;
			default:
				override = config.bleedCureFlash();
		}
		return override.resolve(config.flash());
	}

	private ReminderOverride notify(StatusEffect effect)
	{
		switch (effect)
		{
			case POISON:
				return config.poisonCureNotify();
			case VENOM:
				return config.venomCureNotify();
			case DISEASE:
				return config.diseaseCureNotify();
			default:
				return config.bleedCureNotify();
		}
	}
}

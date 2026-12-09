package com.remindme.status;

import com.remindme.ReminderDisplay.Shown;
import com.remindme.ReminderGroup;
import com.remindme.ReminderMark;
import com.remindme.ReminderServices;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;

/**
 * Reminds the player to cure a status effect: while they have it and a cure is in the inventory, shows the
 * cure with a light blue "!". One reminder per effect.
 */
@Singleton
public class StatusReminder extends ReminderGroup<StatusEffect>
{
	private final StatusTracker statusTracker;

	// Item ID -> name without the dose suffix.
	private final Map<Integer, String> baseNames = new HashMap<>();

	@Inject
	StatusReminder(ReminderServices services, StatusTracker statusTracker)
	{
		super(services, StatusEffect.class);
		this.statusTracker = statusTracker;
	}

	@Override
	protected String settingsKey(StatusEffect effect)
	{
		return effect.getDisplayName().toLowerCase() + "Cure";
	}

	@Override
	protected int defaultIconItemId(StatusEffect effect)
	{
		return effect.getEditModeItemId();
	}

	@Override
	protected ReminderMark editModeMark()
	{
		return ReminderMark.CURE;
	}

	@Override
	protected String editModeName(StatusEffect effect)
	{
		return effect.getDisplayName() + " cure reminder";
	}

	/**
	 * The reminder for {@code effect}, or null when the player doesn't have it or there's no cure in the
	 * inventory.
	 */
	@Override
	protected Shown check(StatusEffect effect)
	{
		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory == null || !statusTracker.has(effect))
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
}

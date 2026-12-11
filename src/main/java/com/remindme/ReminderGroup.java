package com.remindme;

import com.remindme.ReminderDisplay.Shown;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.ItemContainer;
import net.runelite.client.Notifier;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.util.AsyncBufferedImage;

/**
 * A set of item-based reminders, one per constant of {@code K}, each with its own display and settings. Every
 * tick each reminder that's on is checked, notifying when it appears; in edit mode they all show.
 * <p>
 * Each reminder's settings are keyed by its {@link #settingsKey settings key}, e.g. "ringOfRecoilEquip" for
 * "ringOfRecoilEquipEnabled", "ringOfRecoilEquipFlashOverride" and "ringOfRecoilEquipNotify". Reading them by
 * key saves a switch over every reminder for each setting. Unset values fall back to the config's defaults.
 */
public abstract class ReminderGroup<K extends Enum<K>> implements Reminder
{
	protected final Client client;
	protected final RemindMeConfig config;
	protected final ItemManager itemManager;
	private final ConfigManager configManager;
	private final ReminderDisplayFactory displayFactory;
	private final Notifier notifier;

	private final K[] keys;
	private final Map<K, ReminderDisplay> displays;
	// The item each display's icon shows, so it's only reloaded when that changes.
	private final Map<K, Integer> iconItemIds;
	// The reminders showing last tick, to notify only when one appears.
	private final Set<K> showing;
	// Item ID -> name in lower case.
	private final Map<Integer, String> lowerCaseNames = new HashMap<>();

	protected ReminderGroup(ReminderServices services, Class<K> type)
	{
		this.client = services.getClient();
		this.config = services.getConfig();
		this.itemManager = services.getItemManager();
		this.configManager = services.getConfigManager();
		this.displayFactory = services.getDisplayFactory();
		this.notifier = services.getNotifier();
		this.keys = type.getEnumConstants();
		this.displays = new EnumMap<>(type);
		this.iconItemIds = new EnumMap<>(type);
		this.showing = EnumSet.noneOf(type);
	}

	// --- What each group defines ---

	/** Prefix of the reminder's setting keys, e.g. "ringOfRecoilEquip". Also names its overlay. */
	protected abstract String settingsKey(K key);

	/** The item the reminder's icon shows until it picks one, and in edit mode. */
	protected abstract int defaultIconItemId(K key);

	/** The mark and name shown in edit mode, e.g. "Ring of recoil equip reminder". */
	protected abstract ReminderMark editModeMark();

	protected abstract String editModeName(K key);

	/** The reminder to show, or null. Only called when it's on and not in edit mode. */
	protected abstract Shown check(K key);

	/** Called each tick before the reminders are checked, e.g. to work out what they share. */
	protected void beforeCheck()
	{
	}

	/** Forget tracked state, e.g. on logout. */
	protected void reset()
	{
	}

	// --- Lifecycle ---

	@Override
	public void startUp(Plugin plugin)
	{
		for (K key : keys)
		{
			displays.put(key, displayFactory.create(plugin, "remindMe" + ConfigKeys.capitalize(settingsKey(key))));
			setIcon(key, defaultIconItemId(key));
		}
		showing.clear();
		reset();
	}

	@Override
	public void shutDown()
	{
		displays.values().forEach(ReminderDisplay::shutDown);
		displays.clear();
		iconItemIds.clear();
		reset();
	}

	@Override
	public void update()
	{
		if (displays.isEmpty())
		{
			return;
		}
		boolean editMode = config.editMode();
		if (!editMode)
		{
			beforeCheck();
		}
		for (K key : keys)
		{
			ReminderDisplay display = displays.get(key);
			if (!setting(key, "Enabled", Boolean.class, true))
			{
				showing.remove(key);
				display.hide();
				continue;
			}
			if (editMode)
			{
				showing.remove(key);
				setIcon(key, defaultIconItemId(key));
				show(key, display, new Shown(editModeMark(), editModeName(key) + " (edit mode)", flash(key)));
				continue;
			}

			Shown shown = check(key);
			if (shown == null)
			{
				showing.remove(key);
			}
			else if (showing.add(key))
			{
				ReminderOverride notify = setting(key, "Notify", ReminderOverride.class, ReminderOverride.DEFAULT);
				notifier.notify(notify.resolve(config.notification()), String.join(" ", shown.details));
			}
			show(key, display, shown);
		}
	}

	/**
	 * Shows the reminder (or nothing, when null) where the display mode says. Groups can place theirs elsewhere.
	 */
	protected void show(K key, ReminderDisplay display, Shown shown)
	{
		display.show(shown);
	}

	@Override
	public void animate()
	{
		displays.values().forEach(ReminderDisplay::animate);
	}

	@Override
	public void hide()
	{
		displays.values().forEach(ReminderDisplay::hide);
		showing.clear();
		reset();
	}

	// --- Helpers for groups ---

	/**
	 * The reminder's {@code suffix} setting, e.g. "Threshold", or {@code fallback} when it's unset.
	 */
	protected <T> T setting(K key, String suffix, Class<T> type, T fallback)
	{
		T value = configManager.getConfiguration(RemindMeConfig.GROUP, settingsKey(key) + suffix, type);
		return value == null ? fallback : value;
	}

	/**
	 * Whether the reminder flashes: its own choice, or the global one.
	 */
	protected boolean flash(K key)
	{
		return setting(key, "FlashOverride", ReminderOverride.class, ReminderOverride.DEFAULT).resolve(config.flash());
	}

	/**
	 * Shows {@code itemId}'s picture as the reminder's icon, once it's loaded, unless another item replaced it
	 * in the meantime.
	 */
	protected void setIcon(K key, int itemId)
	{
		ReminderDisplay display = displays.get(key);
		if (display == null)
		{
			return;
		}
		Integer current = iconItemIds.put(key, itemId);
		if (current != null && current == itemId)
		{
			return;
		}
		AsyncBufferedImage image = itemManager.getImage(itemId);
		image.onLoaded(() ->
		{
			Integer latest = iconItemIds.get(key);
			if (latest != null && latest == itemId)
			{
				display.setIcon(image);
			}
		});
	}

	protected boolean contains(int containerId, int itemId)
	{
		ItemContainer container = client.getItemContainer(containerId);
		return container != null && container.contains(itemId);
	}

	protected String lowerCaseName(int itemId)
	{
		return lowerCaseNames.computeIfAbsent(itemId, id -> itemManager.getItemComposition(id).getName().toLowerCase());
	}
}

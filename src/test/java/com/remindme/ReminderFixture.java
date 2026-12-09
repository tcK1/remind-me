package com.remindme;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.remindme.ReminderDisplay.Shown;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.client.Notifier;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.config.Notification;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.util.AsyncBufferedImage;

/**
 * Mocks for testing reminders: the client and local player, settings, item manager, notifier, and a display per
 * overlay name that records what it's told to show. Item pictures load at once.
 */
public class ReminderFixture
{
	public static final int LUMBRIDGE = 12850;

	public final Client client = mock(Client.class);
	public final Player player = mock(Player.class);
	public final RemindMeConfig config = Fakes.config();
	public final ConfigManager configManager = mock(ConfigManager.class);
	public final Map<String, Object> settings = Fakes.settings(configManager);
	public final ItemManager itemManager = mock(ItemManager.class);
	public final Notifier notifier = mock(Notifier.class);
	public final ReminderDisplayFactory displayFactory = mock(ReminderDisplayFactory.class);
	public final ReminderServices services = mock(ReminderServices.class);
	public final Plugin plugin = mock(Plugin.class);
	public final Fakes.Ticks ticks = new Fakes.Ticks(client);

	// Overlay name -> its display, what it shows now (null when hidden), and the item its icon shows.
	public final Map<String, ReminderDisplay> displays = new HashMap<>();
	public final Map<String, Shown> shown = new HashMap<>();
	public final Map<String, Integer> icons = new HashMap<>();
	// Text of every notification sent.
	public final List<String> notifications = new ArrayList<>();

	public ReminderFixture()
	{
		when(client.getLocalPlayer()).thenReturn(player);
		// Lumbridge, away from anything a reminder looks for.
		Fakes.standIn(client, player, LUMBRIDGE);
		when(services.getClient()).thenReturn(client);
		when(services.getConfig()).thenReturn(config);
		when(services.getConfigManager()).thenReturn(configManager);
		when(services.getItemManager()).thenReturn(itemManager);
		when(services.getNotifier()).thenReturn(notifier);
		when(services.getDisplayFactory()).thenReturn(displayFactory);
		when(displayFactory.create(any(), anyString())).thenAnswer(call -> display(call.getArgument(1)));
		when(itemManager.getImage(anyInt())).thenAnswer(call -> image(call.getArgument(0)));
		doAnswer(call -> notifications.add(call.getArgument(1)))
			.when(notifier).notify(any(Notification.class), anyString());
	}

	private ReminderDisplay display(String name)
	{
		ReminderDisplay display = mock(ReminderDisplay.class);
		doAnswer(call -> shown.put(name, call.getArgument(0))).when(display).show(any());
		doAnswer(call -> shown.put(name, call.getArgument(0))).when(display).showBesideBank(any());
		doAnswer(call -> shown.put(name, null)).when(display).hide();
		doAnswer(call ->
		{
			Object image = call.getArgument(0);
			// Spell icons aren't item pictures.
			icons.put(name, image instanceof ItemImage ? ((ItemImage) image).itemId : -1);
			return null;
		}).when(display).setIcon(any());
		displays.put(name, display);
		return display;
	}

	private static AsyncBufferedImage image(int itemId)
	{
		ItemImage image = new ItemImage(itemId);
		return image;
	}

	/**
	 * An item picture that's loaded straight away and remembers which item it is.
	 */
	static class ItemImage extends AsyncBufferedImage
	{
		final int itemId;

		ItemImage(int itemId)
		{
			super(null, 1, 1, BufferedImage.TYPE_INT_ARGB);
			this.itemId = itemId;
		}

		@Override
		public void onLoaded(Runnable callback)
		{
			callback.run();
		}
	}

	/**
	 * Sets a reminder's setting, e.g. {@code set("ringOfRecoilEquipEnabled", false)}.
	 */
	public void set(String key, Object value)
	{
		settings.put(key, value);
	}

	public Shown shown(String overlayName)
	{
		return shown.get(overlayName);
	}
}

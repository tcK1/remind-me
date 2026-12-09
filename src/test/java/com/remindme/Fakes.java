package com.remindme;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;

/**
 * Hand-rolled game state for tests: item containers, item names and saved settings.
 */
public final class Fakes
{
	private Fakes()
	{
	}

	/**
	 * The plugin config, answering with its declared defaults unless a test stubs a method.
	 */
	public static RemindMeConfig config()
	{
		return mock(RemindMeConfig.class, CALLS_REAL_METHODS);
	}

	/**
	 * A container holding one of each item, in that order. Slot i holds the i-th ID; -1 leaves it empty.
	 */
	public static ItemContainer container(int... itemIds)
	{
		Item[] items = Arrays.stream(itemIds).mapToObj(id -> new Item(id, 1)).toArray(Item[]::new);
		return container(items);
	}

	public static ItemContainer empty()
	{
		return container(new Item[0]);
	}

	public static ItemContainer container(Item... items)
	{
		ItemContainer container = mock(ItemContainer.class);
		when(container.getItems()).thenReturn(items);
		when(container.size()).thenReturn(items.length);
		when(container.contains(anyInt())).thenAnswer(call ->
		{
			int id = call.getArgument(0);
			return Arrays.stream(items).anyMatch(item -> item.getId() == id);
		});
		when(container.count(anyInt())).thenAnswer(call ->
		{
			int id = call.getArgument(0);
			return Arrays.stream(items).filter(item -> item.getId() == id).mapToInt(Item::getQuantity).sum();
		});
		when(container.getItem(anyInt())).thenAnswer(call ->
		{
			int slot = call.getArgument(0);
			return slot >= 0 && slot < items.length && items[slot].getId() > 0 ? items[slot] : null;
		});
		return container;
	}

	/**
	 * A worn-equipment container with the given items in their slots.
	 */
	public static ItemContainer worn(Map<net.runelite.api.EquipmentInventorySlot, Integer> slots)
	{
		Item[] items = new Item[14];
		Arrays.fill(items, new Item(-1, 0));
		slots.forEach((slot, id) -> items[slot.getSlotIdx()] = new Item(id, 1));
		return container(items);
	}

	/**
	 * Makes {@code container} the client's container {@code containerId}, e.g. the inventory.
	 */
	public static void put(Client client, int containerId, ItemContainer container)
	{
		when(client.getItemContainer(containerId)).thenReturn(container);
	}

	public static ItemComposition composition(String name, String... inventoryActions)
	{
		ItemComposition composition = mock(ItemComposition.class);
		when(composition.getName()).thenReturn(name);
		when(composition.getInventoryActions()).thenReturn(inventoryActions);
		return composition;
	}

	/**
	 * Names items, as both the item manager and the client look them up.
	 *
	 * @param idsAndNames pairs of an item ID and its name
	 */
	public static void name(ItemManager itemManager, Client client, Object... idsAndNames)
	{
		for (int i = 0; i < idsAndNames.length; i += 2)
		{
			int id = (Integer) idsAndNames[i];
			ItemComposition composition = composition((String) idsAndNames[i + 1]);
			if (itemManager != null)
			{
				when(itemManager.getItemComposition(id)).thenReturn(composition);
			}
			if (client != null)
			{
				when(client.getItemDefinition(id)).thenReturn(composition);
			}
		}
	}

	/**
	 * Backs the config manager's plugin and per-account settings with maps, keyed by setting name.
	 */
	public static Map<String, Object> settings(ConfigManager configManager)
	{
		Map<String, Object> settings = new HashMap<>();
		when(configManager.getConfiguration(eq(RemindMeConfig.GROUP), anyString(), (Class<?>) org.mockito.ArgumentMatchers.any(Class.class)))
			.thenAnswer(call -> settings.get(call.getArgument(1)));
		when(configManager.getRSProfileConfiguration(eq(RemindMeConfig.GROUP), anyString(), (Class<?>) org.mockito.ArgumentMatchers.any(Class.class)))
			.thenAnswer(call -> settings.get("profile." + call.getArgument(1)));
		doAnswer(call -> settings.put("profile." + call.getArgument(1), call.getArgument(2)))
			.when(configManager).setRSProfileConfiguration(eq(RemindMeConfig.GROUP), anyString(), org.mockito.ArgumentMatchers.any(Object.class));
		return settings;
	}

	/**
	 * A hitsplat of {@code type}, e.g. {@link net.runelite.api.HitsplatID#DAMAGE_ME}.
	 */
	public static net.runelite.api.Hitsplat hitsplat(int type, int amount)
	{
		net.runelite.api.Hitsplat hitsplat = mock(net.runelite.api.Hitsplat.class, CALLS_REAL_METHODS);
		doAnswer(call -> type).when(hitsplat).getHitsplatType();
		doAnswer(call -> amount).when(hitsplat).getAmount();
		return hitsplat;
	}

	public static net.runelite.api.events.HitsplatApplied hitsplatApplied(net.runelite.api.Actor actor, int type, int amount)
	{
		net.runelite.api.events.HitsplatApplied event = new net.runelite.api.events.HitsplatApplied();
		event.setActor(actor);
		event.setHitsplat(hitsplat(type, amount));
		return event;
	}

	public static net.runelite.api.events.MenuOptionClicked menuClick(String option, String target,
		net.runelite.api.MenuAction action)
	{
		net.runelite.api.events.MenuOptionClicked event = mock(net.runelite.api.events.MenuOptionClicked.class);
		when(event.getMenuOption()).thenReturn(option);
		when(event.getMenuTarget()).thenReturn(target);
		when(event.getMenuAction()).thenReturn(action);
		return event;
	}

	public static net.runelite.api.events.ChatMessage gameMessage(String message)
	{
		net.runelite.api.events.ChatMessage event = mock(net.runelite.api.events.ChatMessage.class);
		when(event.getType()).thenReturn(net.runelite.api.ChatMessageType.GAMEMESSAGE);
		when(event.getMessage()).thenReturn(message);
		return event;
	}

	/**
	 * The game's tick counter, which tests move forward by hand.
	 */
	public static final class Ticks
	{
		private int now = 1000;

		public Ticks(Client client)
		{
			when(client.getTickCount()).thenAnswer(call -> now);
		}

		public void advance(int ticks)
		{
			now += ticks;
		}

		public int now()
		{
			return now;
		}
	}

	/**
	 * Puts the local player in map region {@code regionId}, outside any instance.
	 */
	public static void standIn(Client client, net.runelite.api.Player player, int regionId)
	{
		int baseX = (regionId >> 8) * 64;
		int baseY = (regionId & 0xFF) * 64;
		net.runelite.api.WorldView worldView = mock(net.runelite.api.WorldView.class);
		when(worldView.getBaseX()).thenReturn(baseX);
		when(worldView.getBaseY()).thenReturn(baseY);
		when(client.getWorldView(0)).thenReturn(worldView);
		when(client.getTopLevelWorldView()).thenReturn(worldView);
		when(player.getLocalLocation()).thenReturn(new net.runelite.api.coords.LocalPoint(64, 64, 0));
		when(player.getWorldLocation()).thenReturn(new net.runelite.api.coords.WorldPoint(baseX, baseY, 0));
	}
}

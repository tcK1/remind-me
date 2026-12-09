package com.remindme;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import java.util.HashMap;
import java.util.List;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.Notifier;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.config.RuneLiteConfig;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.NPCManager;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

/**
 * Starts the whole plugin against a client with nothing in it, as when logged out, and runs it through ticks,
 * a logout and shutting down.
 */
public class RemindMePluginWiringTest
{
	// 8 spells, 3 combat and 3 skilling boosts, 4 statuses, corruption, the equipment items, bolts and the
	// Slayer items, the Time Tracking tabs, plus the group and bank overlays.
	private static final int OVERLAYS = 8 + 3 + 3 + 4 + 1
		+ com.remindme.equipment.EquipmentReminderAccess.count() + 1
		+ com.remindme.slayer.SlayerItemAccess.count() + 10 + 2;

	private final Client client = mock(Client.class);
	private final EventBus eventBus = mock(EventBus.class);
	private final OverlayManager overlayManager = mock(OverlayManager.class);
	private final RemindMeConfig config = Fakes.config();
	private RemindMePlugin plugin;

	@Before
	public void setUp()
	{
		ClientThread clientThread = mock(ClientThread.class);
		doAnswer(call ->
		{
			((Runnable) call.getArgument(0)).run();
			return null;
		}).when(clientThread).invoke(any(Runnable.class));
		WorldView worldView = mock(WorldView.class);
		when(client.getTopLevelWorldView()).thenReturn(worldView);
		@SuppressWarnings("unchecked")
		IndexedObjectSet<NPC> npcs = mock(IndexedObjectSet.class);
		when(npcs.iterator()).thenAnswer(call -> List.<NPC>of().iterator());
		when(worldView.npcs()).thenAnswer(call -> npcs);
		@SuppressWarnings("unchecked")
		IndexedObjectSet<Player> players = mock(IndexedObjectSet.class);
		when(players.iterator()).thenAnswer(call -> List.<Player>of().iterator());
		when(worldView.players()).thenAnswer(call -> players);
		when(client.getSpriteOverrides()).thenReturn(new HashMap<>());
		when(client.getGameState()).thenReturn(GameState.LOGIN_SCREEN);
		ConfigManager configManager = mock(ConfigManager.class);
		Fakes.settings(configManager);
		Injector injector = Guice.createInjector(new AbstractModule()
		{
			@Override
			protected void configure()
			{
				bind(Client.class).toInstance(client);
				bind(ClientThread.class).toInstance(clientThread);
				bind(EventBus.class).toInstance(eventBus);
				bind(ConfigManager.class).toInstance(configManager);
				bind(RemindMeConfig.class).toInstance(config);
				bind(RuneLiteConfig.class).toInstance(mock(RuneLiteConfig.class));
				bind(ItemManager.class).toInstance(mock(ItemManager.class, org.mockito.Answers.RETURNS_MOCKS));
				bind(SpriteManager.class).toInstance(mock(SpriteManager.class));
				bind(NPCManager.class).toInstance(mock(NPCManager.class));
				bind(Notifier.class).toInstance(mock(Notifier.class));
				bind(OverlayManager.class).toInstance(overlayManager);
				bind(InfoBoxManager.class).toInstance(mock(InfoBoxManager.class));
				bind(TooltipManager.class).toInstance(mock(TooltipManager.class));
				bind(net.runelite.client.plugins.PluginManager.class)
					.toInstance(mock(net.runelite.client.plugins.PluginManager.class));
				bind(net.runelite.client.plugins.timetracking.TimeTrackingConfig.class)
					.toInstance(mock(net.runelite.client.plugins.timetracking.TimeTrackingConfig.class));
			}
		});
		plugin = injector.getInstance(RemindMePlugin.class);
	}

	@Test
	public void startsTicksLogsOutAndStopsCleanly()
	{
		plugin.startUp();
		ArgumentCaptor<Overlay> added = ArgumentCaptor.forClass(Overlay.class);
		verify(overlayManager, times(OVERLAYS)).add(added.capture());
		// 7 trackers and 16 reminders.
		verify(eventBus, times(23)).register(any(Object.class));

		for (int i = 0; i < 3; i++)
		{
			plugin.onGameTick(new GameTick());
			plugin.onClientTick(new ClientTick());
		}
		GameStateChanged loggedOut = new GameStateChanged();
		loggedOut.setGameState(GameState.LOGIN_SCREEN);
		plugin.onGameStateChanged(loggedOut);
		plugin.onGameTick(new GameTick());

		plugin.shutDown();
		verify(eventBus, times(23)).unregister(any(Object.class));
		verify(overlayManager, times(OVERLAYS)).remove(any(Overlay.class));
		for (Overlay overlay : added.getAllValues())
		{
			verify(overlayManager, atLeastOnce()).remove(overlay);
		}
	}

	@Test
	public void editModeTicksWithEverythingShowing()
	{
		org.mockito.Mockito.doReturn(true).when(config).editMode();
		org.mockito.Mockito.doReturn(DisplayMode.OVERLAY).when(config).displayMode();
		plugin.startUp();
		plugin.onGameTick(new GameTick());
		plugin.onClientTick(new ClientTick());
		plugin.shutDown();
	}

	@Test
	public void canStartAgainAfterStopping()
	{
		plugin.startUp();
		plugin.shutDown();
		plugin.startUp();
		plugin.onGameTick(new GameTick());
		plugin.shutDown();
		verify(overlayManager, times(2 * OVERLAYS)).add(any(Overlay.class));
	}
}

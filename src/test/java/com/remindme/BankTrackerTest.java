package com.remindme;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.List;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.ObjectComposition;
import net.runelite.api.Player;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import org.junit.Before;
import org.junit.Test;

public class BankTrackerTest
{
	private static final int BOOTH = 1;
	private static final int CHEST = 2;
	private static final int TREE = 3;
	private static final int DISGUISED = 4;

	private Client client;
	private BankTracker tracker;
	private WorldView worldView;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		Player player = mock(Player.class);
		when(client.getLocalPlayer()).thenReturn(player);
		when(player.getWorldLocation()).thenReturn(new WorldPoint(3200, 3200, 0));
		worldView = mock(WorldView.class);
		when(client.getTopLevelWorldView()).thenReturn(worldView);
		object(BOOTH, "Bank booth", "Bank");
		object(CHEST, "Bank chest");
		object(TREE, "Tree", "Chop down");
		ObjectComposition disguised = object(DISGUISED, "null");
		when(disguised.getImpostorIds()).thenReturn(new int[]{BOOTH});
		ObjectComposition booth = client.getObjectDefinition(BOOTH);
		when(disguised.getImpostor()).thenReturn(booth);
		tracker = new BankTracker(client);
	}

	private ObjectComposition object(int id, String name, String... actions)
	{
		ObjectComposition composition = mock(ObjectComposition.class);
		when(composition.getName()).thenReturn(name);
		when(composition.getActions()).thenReturn(actions);
		when(client.getObjectDefinition(id)).thenReturn(composition);
		return composition;
	}

	private static GameObject gameObject(int id, int x)
	{
		GameObject object = mock(GameObject.class);
		when(object.getId()).thenReturn(id);
		when(object.getWorldLocation()).thenReturn(new WorldPoint(x, 3200, 0));
		return object;
	}

	private static NPC npc(int x, String... actions)
	{
		NPC npc = mock(NPC.class);
		NPCComposition composition = mock(NPCComposition.class);
		when(composition.getActions()).thenReturn(actions);
		when(npc.getTransformedComposition()).thenReturn(composition);
		when(npc.getWorldLocation()).thenReturn(new WorldPoint(x, 3200, 0));
		return npc;
	}

	private static GameObjectSpawned spawned(GameObject object)
	{
		GameObjectSpawned event = new GameObjectSpawned();
		event.setGameObject(object);
		return event;
	}

	@Test
	public void boothWithinTenTilesIsNear()
	{
		tracker.onGameObjectSpawned(spawned(gameObject(BOOTH, 3210)));
		assertTrue(tracker.isNearBank());
	}

	@Test
	public void boothFurtherAwayIsNotNear()
	{
		tracker.onGameObjectSpawned(spawned(gameObject(BOOTH, 3211)));
		assertFalse(tracker.isNearBank());
	}

	@Test
	public void bankChestByNameAndDisguisedBoothCount()
	{
		tracker.onGameObjectSpawned(spawned(gameObject(CHEST, 3201)));
		assertTrue(tracker.isNearBank());
		tracker.clear();
		tracker.onGameObjectSpawned(spawned(gameObject(DISGUISED, 3201)));
		assertTrue(tracker.isNearBank());
	}

	@Test
	public void otherObjectsAreIgnored()
	{
		tracker.onGameObjectSpawned(spawned(gameObject(TREE, 3201)));
		assertFalse(tracker.isNearBank());
	}

	@Test
	public void despawnedBoothIsForgotten()
	{
		GameObject booth = gameObject(BOOTH, 3201);
		tracker.onGameObjectSpawned(spawned(booth));
		GameObjectDespawned despawned = new GameObjectDespawned();
		despawned.setGameObject(booth);
		tracker.onGameObjectDespawned(despawned);
		assertFalse(tracker.isNearBank());
	}

	@Test
	public void bankersCount()
	{
		NPC banker = npc(3205, "Talk-to", "Bank");
		tracker.onNpcSpawned(new NpcSpawned(banker));
		assertTrue(tracker.isNearBank());
		tracker.onNpcDespawned(new NpcDespawned(banker));
		assertFalse(tracker.isNearBank());
		tracker.onNpcSpawned(new NpcSpawned(npc(3205, "Talk-to")));
		assertFalse(tracker.isNearBank());
	}

	@Test
	public void loadingClearsEverything()
	{
		tracker.onGameObjectSpawned(spawned(gameObject(BOOTH, 3201)));
		GameStateChanged loading = new GameStateChanged();
		loading.setGameState(GameState.LOADING);
		tracker.onGameStateChanged(loading);
		assertFalse(tracker.isNearBank());
	}

	@Test
	public void notNearWhenLoggedOut()
	{
		tracker.onGameObjectSpawned(spawned(gameObject(BOOTH, 3201)));
		when(client.getLocalPlayer()).thenReturn(null);
		assertFalse(tracker.isNearBank());
	}

	@Test
	public void scanFindsBanksAlreadyInScene()
	{
		when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
		Scene scene = mock(Scene.class);
		when(worldView.getScene()).thenReturn(scene);
		Tile tile = mock(Tile.class);
		GameObject booth = gameObject(BOOTH, 3201);
		when(tile.getGameObjects()).thenReturn(new GameObject[]{null, booth});
		when(scene.getTiles()).thenReturn(new Tile[][][]{{{tile, null}}});
		@SuppressWarnings("unchecked")
		IndexedObjectSet<NPC> npcs = mock(IndexedObjectSet.class);
		when(npcs.iterator()).thenAnswer(call -> List.<NPC>of().iterator());
		when(worldView.npcs()).thenAnswer(call -> npcs);
		tracker.scanScene();
		assertTrue(tracker.isNearBank());
	}

	@Test
	public void scanDoesNothingWhenLoggedOut()
	{
		when(client.getGameState()).thenReturn(GameState.LOGIN_SCREEN);
		tracker.scanScene();
		assertFalse(tracker.isNearBank());
	}
}

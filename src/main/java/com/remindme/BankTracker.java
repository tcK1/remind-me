package com.remindme;

import java.util.HashSet;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.ObjectComposition;
import net.runelite.api.Player;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.client.eventbus.Subscribe;

/**
 * Tracks bank booths, bank chests and bankers in the scene, to tell whether the player is near a bank.
 */
@Singleton
public class BankTracker
{
	private static final int NEAR_DISTANCE_TILES = 10;
	private static final String BANK_ACTION = "Bank";
	private static final String BANK_CHEST_NAME = "Bank chest";

	private final Client client;
	private final Set<GameObject> bankObjects = new HashSet<>();
	private final Set<NPC> bankers = new HashSet<>();

	@Inject
	BankTracker(Client client)
	{
		this.client = client;
	}

	/**
	 * Picks up banks already in the scene, for when the plugin starts while logged in.
	 * Must be called on the client thread.
	 */
	public void scanScene()
	{
		clear();
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		Scene scene = client.getTopLevelWorldView().getScene();
		for (Tile[][] plane : scene.getTiles())
		{
			for (Tile[] column : plane)
			{
				for (Tile tile : column)
				{
					if (tile == null)
					{
						continue;
					}
					for (GameObject object : tile.getGameObjects())
					{
						if (object != null && isBankObject(object.getId()))
						{
							bankObjects.add(object);
						}
					}
				}
			}
		}
		for (NPC npc : client.getTopLevelWorldView().npcs())
		{
			if (isBanker(npc))
			{
				bankers.add(npc);
			}
		}
	}

	public void clear()
	{
		bankObjects.clear();
		bankers.clear();
	}

	public boolean isNearBank()
	{
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return false;
		}
		WorldPoint location = player.getWorldLocation();
		for (GameObject object : bankObjects)
		{
			if (object.getWorldLocation().distanceTo(location) <= NEAR_DISTANCE_TILES)
			{
				return true;
			}
		}
		for (NPC npc : bankers)
		{
			if (npc.getWorldLocation().distanceTo(location) <= NEAR_DISTANCE_TILES)
			{
				return true;
			}
		}
		return false;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		// The scene is rebuilt on load, which spawns every object again.
		if (event.getGameState() == GameState.LOADING || event.getGameState() == GameState.LOGIN_SCREEN)
		{
			clear();
		}
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		if (isBankObject(event.getGameObject().getId()))
		{
			bankObjects.add(event.getGameObject());
		}
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		bankObjects.remove(event.getGameObject());
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		if (isBanker(event.getNpc()))
		{
			bankers.add(event.getNpc());
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		bankers.remove(event.getNpc());
	}

	private boolean isBankObject(int objectId)
	{
		ObjectComposition composition = client.getObjectDefinition(objectId);
		if (composition == null)
		{
			return false;
		}
		if (composition.getImpostorIds() != null)
		{
			ObjectComposition impostor = composition.getImpostor();
			if (impostor != null)
			{
				composition = impostor;
			}
		}
		return BANK_CHEST_NAME.equals(composition.getName()) || hasAction(composition.getActions());
	}

	private static boolean isBanker(NPC npc)
	{
		NPCComposition composition = npc.getTransformedComposition();
		return composition != null && hasAction(composition.getActions());
	}

	private static boolean hasAction(String[] actions)
	{
		if (actions == null)
		{
			return false;
		}
		for (String action : actions)
		{
			if (BANK_ACTION.equals(action))
			{
				return true;
			}
		}
		return false;
	}
}

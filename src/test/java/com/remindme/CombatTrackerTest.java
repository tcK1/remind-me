package com.remindme;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.util.List;
import net.runelite.api.Client;
import net.runelite.api.HitsplatID;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.events.GameTick;
import org.junit.Before;
import org.junit.Test;

public class CombatTrackerTest
{
	private Client client;
	private Player player;
	private Fakes.Ticks ticks;
	private CombatTracker tracker;
	private List<Player> players;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		player = mock(Player.class);
		when(client.getLocalPlayer()).thenReturn(player);
		ticks = new Fakes.Ticks(client);
		WorldView worldView = mock(WorldView.class);
		when(client.getTopLevelWorldView()).thenReturn(worldView);
		players = new java.util.ArrayList<>(List.of(player));
		@SuppressWarnings("unchecked")
		IndexedObjectSet<Player> set = mock(IndexedObjectSet.class);
		when(set.iterator()).thenAnswer(call -> players.iterator());
		when(worldView.players()).thenAnswer(call -> set);
		tracker = new CombatTracker(client);
	}

	@Test
	public void notInCombatAtStart()
	{
		assertFalse(tracker.isInCombat());
		assertFalse(tracker.isFightingPlayer());
	}

	@Test
	public void attackingMonsterIsCombatUntilTimeout()
	{
		NPC goblin = mock(NPC.class);
		when(goblin.getCombatLevel()).thenReturn(2);
		when(player.getInteracting()).thenReturn(goblin);
		tracker.onGameTick(new GameTick());
		when(player.getInteracting()).thenReturn(null);

		ticks.advance(10);
		assertTrue(tracker.isInCombat());
		ticks.advance(1);
		assertFalse(tracker.isInCombat());
	}

	@Test
	public void talkingToNpcWithoutCombatLevelIsNotCombat()
	{
		NPC banker = mock(NPC.class);
		when(banker.getCombatLevel()).thenReturn(0);
		when(player.getInteracting()).thenReturn(banker);
		tracker.onGameTick(new GameTick());
		assertFalse(tracker.isInCombat());
	}

	@Test
	public void attackingPlayerIsPlayerFight()
	{
		Player other = mock(Player.class);
		when(player.getInteracting()).thenReturn(other);
		tracker.onGameTick(new GameTick());
		assertTrue(tracker.isInCombat());
		assertTrue(tracker.isFightingPlayer());
	}

	@Test
	public void beingAttackedByPlayerIsPlayerFight()
	{
		Player attacker = mock(Player.class);
		when(attacker.getInteracting()).thenReturn(player);
		players.add(attacker);
		tracker.onGameTick(new GameTick());
		assertTrue(tracker.isFightingPlayer());
	}

	@Test
	public void takingOrDealingDamageIsCombat()
	{
		tracker.onHitsplatApplied(Fakes.hitsplatApplied(player, HitsplatID.DAMAGE_OTHER, 3));
		assertTrue(tracker.isInCombat());

		tracker.reset();
		NPC target = mock(NPC.class);
		tracker.onHitsplatApplied(Fakes.hitsplatApplied(target, HitsplatID.DAMAGE_ME, 5));
		assertTrue(tracker.isInCombat());
	}

	@Test
	public void othersDamagingOthersIsNotCombat()
	{
		tracker.onHitsplatApplied(Fakes.hitsplatApplied(mock(NPC.class), HitsplatID.DAMAGE_OTHER, 5));
		assertFalse(tracker.isInCombat());
	}

	@Test
	public void resetEndsCombat()
	{
		tracker.onHitsplatApplied(Fakes.hitsplatApplied(player, HitsplatID.DAMAGE_OTHER, 1));
		tracker.reset();
		assertFalse(tracker.isInCombat());
	}

	@Test
	public void targetIsInteractingNpcOnly()
	{
		NPC npc = mock(NPC.class);
		when(player.getInteracting()).thenReturn(npc);
		assertEquals(npc, tracker.target());
		when(player.getInteracting()).thenReturn(mock(Player.class));
		assertNull(tracker.target());
		when(client.getLocalPlayer()).thenReturn(null);
		assertNull(tracker.target());
	}
}

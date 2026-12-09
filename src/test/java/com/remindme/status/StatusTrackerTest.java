package com.remindme.status;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import com.remindme.Fakes;
import net.runelite.api.Client;
import net.runelite.api.HitsplatID;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.gameval.VarPlayerID;
import org.junit.Before;
import org.junit.Test;

public class StatusTrackerTest
{
	private Client client;
	private Player player;
	private Fakes.Ticks ticks;
	private StatusTracker tracker;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		player = mock(Player.class);
		when(client.getLocalPlayer()).thenReturn(player);
		ticks = new Fakes.Ticks(client);
		tracker = new StatusTracker(client);
	}

	private void poison(int value)
	{
		when(client.getVarpValue(VarPlayerID.POISON)).thenReturn(value);
	}

	@Test
	public void poisonedBelowVenomThreshold()
	{
		poison(20);
		assertTrue(tracker.has(StatusEffect.POISON));
		assertFalse(tracker.has(StatusEffect.VENOM));
	}

	@Test
	public void envenomedAtVenomThreshold()
	{
		poison(1_000_000);
		assertTrue(tracker.has(StatusEffect.VENOM));
		assertFalse(tracker.has(StatusEffect.POISON));
	}

	@Test
	public void immunityIsNeither()
	{
		poison(-50);
		assertFalse(tracker.has(StatusEffect.POISON));
		assertFalse(tracker.has(StatusEffect.VENOM));
	}

	@Test
	public void disease()
	{
		assertFalse(tracker.has(StatusEffect.DISEASE));
		when(client.getVarpValue(VarPlayerID.DISEASE)).thenReturn(3);
		assertTrue(tracker.has(StatusEffect.DISEASE));
	}

	@Test
	public void bleedLastsFourTicksAfterHitsplat()
	{
		tracker.onHitsplatApplied(Fakes.hitsplatApplied(player, HitsplatID.BLEED, 2));
		ticks.advance(4);
		assertTrue(tracker.has(StatusEffect.BLEED));
		ticks.advance(1);
		assertFalse(tracker.has(StatusEffect.BLEED));
	}

	@Test
	public void corruptionLastsElevenTicks()
	{
		tracker.onHitsplatApplied(Fakes.hitsplatApplied(player, HitsplatID.CORRUPTION, 2));
		ticks.advance(11);
		assertTrue(tracker.isCorrupted());
		ticks.advance(1);
		assertFalse(tracker.isCorrupted());
	}

	@Test
	public void othersHitsplatsAndDamageDoNotCount()
	{
		tracker.onHitsplatApplied(Fakes.hitsplatApplied(mock(NPC.class), HitsplatID.BLEED, 2));
		tracker.onHitsplatApplied(Fakes.hitsplatApplied(player, HitsplatID.DAMAGE_OTHER, 2));
		assertFalse(tracker.has(StatusEffect.BLEED));
		assertFalse(tracker.isCorrupted());
	}

	@Test
	public void resetClearsBleedAndCorruption()
	{
		tracker.onHitsplatApplied(Fakes.hitsplatApplied(player, HitsplatID.BLEED, 2));
		tracker.onHitsplatApplied(Fakes.hitsplatApplied(player, HitsplatID.CORRUPTION, 2));
		tracker.reset();
		assertFalse(tracker.has(StatusEffect.BLEED));
		assertFalse(tracker.isCorrupted());
	}
}

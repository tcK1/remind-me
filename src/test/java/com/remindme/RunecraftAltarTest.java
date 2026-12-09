package com.remindme;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import org.junit.Before;
import org.junit.Test;

public class RunecraftAltarTest
{
	private Client client;
	private Player player;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		player = mock(Player.class);
		when(client.getLocalPlayer()).thenReturn(player);
	}

	@Test
	public void findsAltarByRegion()
	{
		for (RunecraftAltar altar : RunecraftAltar.values())
		{
			Fakes.standIn(client, player, altar.getRegionId());
			assertEquals(altar, RunecraftAltar.current(client));
		}
	}

	@Test
	public void noAltarElsewhereOrLoggedOut()
	{
		Fakes.standIn(client, player, 12850);
		assertNull(RunecraftAltar.current(client));
		when(client.getLocalPlayer()).thenReturn(null);
		assertNull(RunecraftAltar.current(client));
	}

	@Test
	public void pureAndDaeyaltEssenceCount()
	{
		assertFalse(RunecraftAltar.hasEssence(client));
		Fakes.put(client, InventoryID.INV, Fakes.container(ItemID.BLANKRUNE));
		assertFalse(RunecraftAltar.hasEssence(client));
		Fakes.put(client, InventoryID.INV, Fakes.container(ItemID.BLANKRUNE_HIGH));
		assertTrue(RunecraftAltar.hasEssence(client));
		Fakes.put(client, InventoryID.INV, Fakes.container(ItemID.BLANKRUNE_DAEYALT));
		assertTrue(RunecraftAltar.hasEssence(client));
	}

	@Test
	public void combiningRunesAreOtherElements()
	{
		Fakes.put(client, InventoryID.INV, Fakes.container(ItemID.FIRERUNE));
		assertFalse(RunecraftAltar.FIRE.hasCombiningRunes(client));
		assertTrue(RunecraftAltar.AIR.hasCombiningRunes(client));
		Fakes.put(client, InventoryID.INV, null);
		assertFalse(RunecraftAltar.AIR.hasCombiningRunes(client));
	}
}

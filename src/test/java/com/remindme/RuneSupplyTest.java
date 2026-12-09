package com.remindme;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.EnumID;
import net.runelite.api.Item;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;
import org.junit.Before;
import org.junit.Test;

public class RuneSupplyTest
{
	private Client client;
	private RuneSupply supply;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		supply = new RuneSupply(client);
		EnumComposition pouchRunes = mock(EnumComposition.class);
		when(pouchRunes.getIntValue(anyInt())).thenReturn(-1);
		when(pouchRunes.getIntValue(1)).thenReturn(ItemID.AIRRUNE);
		when(pouchRunes.getIntValue(2)).thenReturn(ItemID.DEATHRUNE);
		when(client.getEnum(EnumID.RUNEPOUCH_RUNE)).thenReturn(pouchRunes);
	}

	private void inventory(Item... items)
	{
		Fakes.put(client, InventoryID.INV, Fakes.container(items));
	}

	@Test
	public void nothingWithoutInventory()
	{
		assertEquals(0, supply.count(Rune.AIR));
	}

	@Test
	public void countsRunesAndCombinationRunes()
	{
		inventory(new Item(ItemID.AIRRUNE, 100), new Item(ItemID.DUSTRUNE, 20), new Item(ItemID.FIRERUNE, 5));
		assertEquals(120, supply.count(Rune.AIR));
		assertEquals(20, supply.count(Rune.EARTH));
		assertEquals(5, supply.count(Rune.FIRE));
	}

	@Test
	public void wornStaffGivesUnlimited()
	{
		Fakes.put(client, InventoryID.WORN, Fakes.container(ItemID.STAFF_OF_AIR));
		assertEquals(RuneSupply.UNLIMITED, supply.count(Rune.AIR));
		assertEquals(0, supply.count(Rune.FIRE));
	}

	@Test
	public void countsRunePouchOnlyWhenCarried()
	{
		when(client.getVarbitValue(VarbitID.RUNE_POUCH_TYPE_1)).thenReturn(1);
		when(client.getVarbitValue(VarbitID.RUNE_POUCH_QUANTITY_1)).thenReturn(500);
		when(client.getVarbitValue(VarbitID.RUNE_POUCH_TYPE_2)).thenReturn(2);
		when(client.getVarbitValue(VarbitID.RUNE_POUCH_QUANTITY_2)).thenReturn(40);

		inventory(new Item(ItemID.AIRRUNE, 10));
		assertEquals(10, supply.count(Rune.AIR));

		inventory(new Item(ItemID.AIRRUNE, 10), new Item(ItemID.DIVINE_RUNE_POUCH, 1));
		assertEquals(510, supply.count(Rune.AIR));
		assertEquals(40, supply.count(Rune.DEATH));
	}

	@Test
	public void hugeStacksDoNotOverflow()
	{
		inventory(new Item(ItemID.AIRRUNE, Integer.MAX_VALUE), new Item(ItemID.DUSTRUNE, Integer.MAX_VALUE));
		assertEquals(RuneSupply.UNLIMITED - 1, supply.count(Rune.AIR));
	}
}

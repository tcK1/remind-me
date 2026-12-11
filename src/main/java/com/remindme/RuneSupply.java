package com.remindme;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.EnumID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;

/**
 * Counts how many of a rune the player can spend right now, from the inventory,
 * a rune pouch in the inventory, and worn staves or tomes.
 */
@Singleton
public class RuneSupply
{
	public static final int UNLIMITED = Integer.MAX_VALUE;

	private static final int[] POUCH_IDS = {
		ItemID.BH_RUNE_POUCH, ItemID.BH_RUNE_POUCH_TROUVER,
		ItemID.DIVINE_RUNE_POUCH, ItemID.DIVINE_RUNE_POUCH_TROUVER,
	};

	private static final int[][] POUCH_SLOTS = {
		{VarbitID.RUNE_POUCH_TYPE_1, VarbitID.RUNE_POUCH_QUANTITY_1},
		{VarbitID.RUNE_POUCH_TYPE_2, VarbitID.RUNE_POUCH_QUANTITY_2},
		{VarbitID.RUNE_POUCH_TYPE_3, VarbitID.RUNE_POUCH_QUANTITY_3},
		{VarbitID.RUNE_POUCH_TYPE_4, VarbitID.RUNE_POUCH_QUANTITY_4},
		{VarbitID.RUNE_POUCH_TYPE_5, VarbitID.RUNE_POUCH_QUANTITY_5},
		{VarbitID.RUNE_POUCH_TYPE_6, VarbitID.RUNE_POUCH_QUANTITY_6},
	};

	private final Client client;

	@Inject
	RuneSupply(Client client)
	{
		this.client = client;
	}

	/**
	 * How many of {@code rune} are available, or {@link #UNLIMITED}. Must be called on the client thread.
	 */
	public int count(Rune rune)
	{
		ItemContainer worn = client.getItemContainer(InventoryID.WORN);
		if (worn != null)
		{
			for (Item item : worn.getItems())
			{
				if (rune.isInfinitelySuppliedBy(item.getId()))
				{
					return UNLIMITED;
				}
			}
		}

		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory == null)
		{
			return 0;
		}

		long total = 0;
		boolean hasPouch = false;
		for (Item item : inventory.getItems())
		{
			if (rune.isPaidBy(item.getId()))
			{
				total += item.getQuantity();
			}
			hasPouch |= isPouch(item.getId());
		}

		if (hasPouch)
		{
			EnumComposition pouchRunes = client.getEnum(EnumID.RUNEPOUCH_RUNE);
			for (int[] slot : POUCH_SLOTS)
			{
				int type = client.getVarbitValue(slot[0]);
				if (type != 0 && rune.isPaidBy(pouchRunes.getIntValue(type)))
				{
					total += client.getVarbitValue(slot[1]);
				}
			}
		}

		return (int) Math.min(total, UNLIMITED - 1);
	}

	private static boolean isPouch(int itemId)
	{
		for (int id : POUCH_IDS)
		{
			if (id == itemId)
			{
				return true;
			}
		}
		return false;
	}
}

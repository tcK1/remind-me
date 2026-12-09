package com.remindme;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.Client;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;

/**
 * The four elemental altars that make combination runes, with the map region of the altar room,
 * the rune that combines there, and its talisman. Every pair of different elements makes a combination rune.
 */
@Getter
@RequiredArgsConstructor
public enum RunecraftAltar
{
	// gameval has no names for map regions.
	AIR(11339, ItemID.AIRRUNE, ItemID.AIR_TALISMAN),
	WATER(10827, ItemID.WATERRUNE, ItemID.WATER_TALISMAN),
	EARTH(10571, ItemID.EARTHRUNE, ItemID.EARTH_TALISMAN),
	FIRE(10315, ItemID.FIRERUNE, ItemID.FIRE_TALISMAN);

	private static final int[] ESSENCE_IDS = {ItemID.BLANKRUNE_HIGH, ItemID.BLANKRUNE_DAEYALT};

	private final int regionId;
	private final int runeId;
	private final int talismanId;

	/**
	 * The altar whose room the player is in, or null.
	 */
	public static RunecraftAltar current(Client client)
	{
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return null;
		}
		int region = WorldPoint.fromLocalInstance(client, player.getLocalLocation()).getRegionID();
		for (RunecraftAltar altar : values())
		{
			if (altar.regionId == region)
			{
				return altar;
			}
		}
		return null;
	}

	/**
	 * Pure or daeyalt essence, the essence combination runes are made from, in the inventory.
	 */
	public static boolean hasEssence(Client client)
	{
		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory == null)
		{
			return false;
		}
		for (int id : ESSENCE_IDS)
		{
			if (inventory.contains(id))
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * Runes of another element, which combine at this altar, in the inventory.
	 */
	public boolean hasCombiningRunes(Client client)
	{
		ItemContainer inventory = client.getItemContainer(InventoryID.INV);
		if (inventory == null)
		{
			return false;
		}
		for (RunecraftAltar other : values())
		{
			if (other != this && inventory.contains(other.runeId))
			{
				return true;
			}
		}
		return false;
	}
}

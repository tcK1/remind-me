package com.remindme;

import lombok.Getter;
import net.runelite.api.gameval.ItemID;

/**
 * Runes a reminder can require, with every item that can pay for them:
 * the rune itself, combination runes, and equipment that gives an unlimited supply.
 */
public enum Rune
{
	AIR("Air rune", ItemID.AIRRUNE,
		new int[]{ItemID.DUSTRUNE, ItemID.MISTRUNE, ItemID.SMOKERUNE},
		new int[]{
			ItemID.STAFF_OF_AIR, ItemID.AIR_BATTLESTAFF, ItemID.MYSTIC_AIR_STAFF,
			ItemID.DUST_BATTLESTAFF, ItemID.MYSTIC_DUST_BATTLESTAFF,
			ItemID.MIST_BATTLESTAFF, ItemID.MYSTIC_MIST_BATTLESTAFF,
			ItemID.SMOKE_BATTLESTAFF, ItemID.MYSTIC_SMOKE_BATTLESTAFF,
		}),
	EARTH("Earth rune", ItemID.EARTHRUNE,
		new int[]{ItemID.DUSTRUNE, ItemID.MUDRUNE, ItemID.LAVARUNE},
		new int[]{
			ItemID.STAFF_OF_EARTH, ItemID.EARTH_BATTLESTAFF, ItemID.MYSTIC_EARTH_STAFF,
			ItemID.DUST_BATTLESTAFF, ItemID.MYSTIC_DUST_BATTLESTAFF,
			ItemID.MUD_BATTLESTAFF, ItemID.MYSTIC_MUD_STAFF,
			ItemID.LAVA_BATTLESTAFF, ItemID.MYSTIC_LAVA_STAFF,
			ItemID.LAVA_BATTLESTAFF_PRETTY, ItemID.MYSTIC_LAVA_STAFF_PRETTY,
			ItemID.TOME_OF_EARTH,
		}),
	FIRE("Fire rune", ItemID.FIRERUNE,
		new int[]{ItemID.SMOKERUNE, ItemID.LAVARUNE, ItemID.STEAMRUNE},
		new int[]{
			ItemID.STAFF_OF_FIRE, ItemID.FIRE_BATTLESTAFF, ItemID.MYSTIC_FIRE_STAFF,
			ItemID.SMOKE_BATTLESTAFF, ItemID.MYSTIC_SMOKE_BATTLESTAFF,
			ItemID.LAVA_BATTLESTAFF, ItemID.MYSTIC_LAVA_STAFF,
			ItemID.LAVA_BATTLESTAFF_PRETTY, ItemID.MYSTIC_LAVA_STAFF_PRETTY,
			ItemID.STEAM_BATTLESTAFF, ItemID.MYSTIC_STEAM_BATTLESTAFF,
			ItemID.STEAM_BATTLESTAFF_PRETTY, ItemID.MYSTIC_STEAM_BATTLESTAFF_PRETTY,
			ItemID.TWINFLAME_STAFF, ItemID.TOME_OF_FIRE,
		}),
	WATER("Water rune", ItemID.WATERRUNE,
		new int[]{ItemID.MISTRUNE, ItemID.MUDRUNE, ItemID.STEAMRUNE},
		new int[]{
			ItemID.STAFF_OF_WATER, ItemID.WATER_BATTLESTAFF, ItemID.MYSTIC_WATER_STAFF,
			ItemID.MIST_BATTLESTAFF, ItemID.MYSTIC_MIST_BATTLESTAFF,
			ItemID.MUD_BATTLESTAFF, ItemID.MYSTIC_MUD_STAFF,
			ItemID.STEAM_BATTLESTAFF, ItemID.MYSTIC_STEAM_BATTLESTAFF,
			ItemID.STEAM_BATTLESTAFF_PRETTY, ItemID.MYSTIC_STEAM_BATTLESTAFF_PRETTY,
			ItemID.KODAI_WAND, ItemID.SOTD, ItemID.TOXIC_SOTD_CHARGED, ItemID.STAFF_OF_LIGHT,
			ItemID.TOME_OF_WATER,
		}),
	MIND("Mind rune", ItemID.MINDRUNE),
	NATURE("Nature rune", ItemID.NATURERUNE),
	ASTRAL("Astral rune", ItemID.ASTRALRUNE),
	SOUL("Soul rune", ItemID.SOULRUNE),
	DEATH("Death rune", ItemID.DEATHRUNE),
	BLOOD("Blood rune", ItemID.BLOODRUNE),
	COSMIC("Cosmic rune", ItemID.COSMICRUNE);

	@Getter
	private final String displayName;
	@Getter
	private final int itemId;
	private final int[] comboRuneIds;
	private final int[] infiniteSourceIds;

	Rune(String displayName, int itemId)
	{
		this(displayName, itemId, new int[0], new int[0]);
	}

	Rune(String displayName, int itemId, int[] comboRuneIds, int[] infiniteSourceIds)
	{
		this.displayName = displayName;
		this.itemId = itemId;
		this.comboRuneIds = comboRuneIds;
		this.infiniteSourceIds = infiniteSourceIds;
	}

	/**
	 * Whether {@code itemId} counts as one of this rune (the rune itself or a combination rune).
	 */
	boolean isPaidBy(int itemId)
	{
		if (itemId == this.itemId)
		{
			return true;
		}
		for (int id : comboRuneIds)
		{
			if (id == itemId)
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * Whether wearing {@code itemId} gives an unlimited supply of this rune.
	 */
	boolean isInfinitelySuppliedBy(int itemId)
	{
		for (int id : infiniteSourceIds)
		{
			if (id == itemId)
			{
				return true;
			}
		}
		return false;
	}
}

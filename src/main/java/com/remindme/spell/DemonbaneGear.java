package com.remindme.spell;

import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;

/**
 * Demonbane weapons and spells, used to tell when the player is fighting demons.
 */
final class DemonbaneGear
{
	static final Set<String> SPELLS = Set.of("Inferior Demonbane", "Superior Demonbane", "Dark Demonbane");

	// By name, so dyed and ornamented versions count too. Holy water is thrown from the inventory and the
	// purging staff only strengthens Mark of Darkness, so neither is here.
	static final Set<String> WEAPONS = Set.of(
		"Silverlight", "Darklight", "Arclight", "Emberlight", "Burning claws", "Scorching bow");

	private DemonbaneGear()
	{
	}

	static boolean isWeaponEquipped(Client client)
	{
		ItemContainer worn = client.getItemContainer(InventoryID.WORN);
		if (worn == null)
		{
			return false;
		}
		Item weapon = worn.getItem(EquipmentInventorySlot.WEAPON.getSlotIdx());
		return weapon != null && weapon.getId() > 0 && WEAPONS.contains(client.getItemDefinition(weapon.getId()).getName());
	}
}

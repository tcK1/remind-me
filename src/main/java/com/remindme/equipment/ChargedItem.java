package com.remindme.equipment;

import lombok.Getter;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.gameval.ItemID;

/**
 * Equipment worn for an activity: jewellery with charges that the activity uses up, crumbling when they run
 * out (from https://oldschool.runescape.wiki/w/Enchant_jewellery), the salve amulet and the prescription goggles. Each has one
 * reminder: while doing its activity without it on, with one in the inventory (or, for some, the bank),
 * equip it.
 */
@Getter
enum ChargedItem
{
	// Combat
	// Every enchanted and imbued form, best first: (ei) +20% for all styles, (e) +20% melee, (i) +16.67% (15%
	// magic) for all styles, plain +16.67% melee. Which of them work depends on the combat style, see
	// EquipmentReminder. The (e) and plain amulets' game IDs carry old names.
	SALVE_AMULET("Salve amulet", new int[]{
		ItemID.NZONE_SALVE_AMULET_E, ItemID.SW_SALVE_AMULET_E, ItemID.PVPA_SALVE_AMULET_E,
		ItemID.LOTR_CRYSTALSHARD_NECKLACE_UPGRADE,
		ItemID.NZONE_SALVE_AMULET, ItemID.SW_SALVE_AMULET, ItemID.PVPA_SALVE_AMULET,
		ItemID.CRYSTALSHARD_NECKLACE},
		EquipmentInventorySlot.AMULET, false),
	// The other way round: its charges are spent on melee hits, wasted while at full health, so the reminder
	// is to take it off, see EquipmentReminder.
	AMULET_OF_BLOOD_FURY("Amulet of blood fury", ItemID.BLOOD_AMULET, EquipmentInventorySlot.AMULET),
	RING_OF_RECOIL("Ring of recoil", ItemID.RING_OF_RECOIL, EquipmentInventorySlot.RING,
		// A ring of suffering charged with recoil does the same job.
		ItemID.ZENYTE_RING_ENCHANTED_RECOIL, ItemID.NZONE_ZENYTE_RING_ENCHANTED_RECOIL,
		ItemID.SW_ZENYTE_RING_ENCHANTED_RECOIL, ItemID.PVPA_ZENYTE_RING_ENCHANTED_RECOIL),
	PHOENIX_NECKLACE("Phoenix necklace", ItemID.JEWL_NECKLACE_OF_PHOENIX, EquipmentInventorySlot.AMULET),
	NECKLACE_OF_FAITH("Necklace of faith", ItemID.NECKLACE_OF_FAITH, EquipmentInventorySlot.AMULET),
	RING_OF_LIFE("Ring of life", ItemID.RING_OF_LIFE, EquipmentInventorySlot.RING),
	EFARITAYS_AID("Efaritay's aid", ItemID.VAMPYRE_RING, EquipmentInventorySlot.RING),
	// Both bracelets change how Slayer kills count, so either one on means the player chose that one.
	BRACELET_OF_SLAUGHTER("Bracelet of slaughter", ItemID.BRACELET_OF_SLAUGHTER, EquipmentInventorySlot.GLOVES,
		ItemID.EXPEDITIOUS_BRACELET),
	EXPEDITIOUS_BRACELET("Expeditious bracelet", ItemID.EXPEDITIOUS_BRACELET, EquipmentInventorySlot.GLOVES,
		ItemID.BRACELET_OF_SLAUGHTER),
	INOCULATION_BRACELET("Inoculation bracelet", ItemID.JEWL_BRACELET_OF_INNOCULATION,
		EquipmentInventorySlot.GLOVES),
	// Skilling
	DODGY_NECKLACE("Dodgy necklace", ItemID.DODGY_NECKLACE, EquipmentInventorySlot.AMULET),
	BRACELET_OF_CLAY("Bracelet of clay", ItemID.JEWL_BRACELET_OF_CLAY, EquipmentInventorySlot.GLOVES),
	BINDING_NECKLACE("Binding necklace", ItemID.MAGIC_EMERALD_NECKLACE, EquipmentInventorySlot.AMULET),
	RING_OF_FORGING("Ring of forging", ItemID.RING_OF_FORGING, EquipmentInventorySlot.RING),
	// Not charged: a 10% chance to save a secondary when mixing potions. Kept with the amulet of chemistry,
	// as both are for Herblore, and looked for in the bank too, since it's easy to leave there.
	PRESCRIPTION_GOGGLES("Prescription goggles", new int[]{ItemID.MM_ALCHEMIST_HAT, ItemID.MM_ALCHEMIST_HAT_ALT},
		EquipmentInventorySlot.HEAD, true),
	AMULET_OF_CHEMISTRY("Amulet of chemistry", ItemID.AMULET_OF_CHEMISTRY, EquipmentInventorySlot.AMULET),
	AMULET_OF_BOUNTY("Amulet of bounty", ItemID.AMULET_OF_BOUNTY, EquipmentInventorySlot.AMULET),
	RING_OF_PURSUIT("Ring of pursuit", ItemID.RING_OF_PURSUIT, EquipmentInventorySlot.RING),
	FLAMTAER_BRACELET("Flamtaer bracelet", ItemID.FLAMTAER_BRACELET, EquipmentInventorySlot.GLOVES);

	private final String displayName;
	// The item shown in the reminder.
	private final int itemId;
	// Every form of the item, e.g. the goggles' focused and unfocused looks.
	private final int[] variants;
	// Whether having it in the bank counts, not just the inventory.
	private final boolean checkBank;
	private final EquipmentInventorySlot slot;
	// Other items that, worn in the slot, mean there's nothing to remind about.
	private final int[] alternatives;
	// Prefix of the item's setting keys, e.g. "ringOfRecoil".
	private final String configKey;

	ChargedItem(String displayName, int itemId, EquipmentInventorySlot slot, int... alternatives)
	{
		this(displayName, new int[]{itemId}, slot, false, alternatives);
	}

	ChargedItem(String displayName, int[] variants, EquipmentInventorySlot slot, boolean checkBank,
		int... alternatives)
	{
		this.displayName = displayName;
		this.itemId = variants[0];
		this.variants = variants;
		this.checkBank = checkBank;
		this.slot = slot;
		this.alternatives = alternatives;
		this.configKey = camelCase(name());
	}

	private static String camelCase(String constant)
	{
		StringBuilder key = new StringBuilder();
		for (String word : constant.toLowerCase().split("_"))
		{
			key.append(key.length() == 0 ? word : Character.toUpperCase(word.charAt(0)) + word.substring(1));
		}
		return key.toString();
	}

	/**
	 * Whether {@code wornId}, the item in this one's slot, is this item or one that does its job.
	 */
	boolean isSatisfiedBy(int wornId)
	{
		if (isVariant(wornId))
		{
			return true;
		}
		for (int alternative : alternatives)
		{
			if (wornId == alternative)
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * Whether {@code id} is one of this item's forms.
	 */
	boolean isVariant(int id)
	{
		for (int variant : variants)
		{
			if (id == variant)
			{
				return true;
			}
		}
		return false;
	}
}

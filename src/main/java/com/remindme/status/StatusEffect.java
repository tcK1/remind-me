package com.remindme.status;

import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.ItemID;

/**
 * Hitsplat status effects with a cure the player can carry, from
 * https://oldschool.runescape.wiki/w/Status_effect#Hitsplat_effects. Burn has no cure, so it's left out, and
 * Corruption is cured by a spell, so it's a spell reminder instead.
 * <p>
 * Cures are in-game item names without the dose suffix, matched by name so every dose and variant counts.
 * They're in order of preference: the first one in the inventory is the one shown.
 */
@Getter
@RequiredArgsConstructor
enum StatusEffect
{
	POISON("Poison", "Poisoned", ItemID._4DOSE2ANTIPOISON, List.of(
		"Extended anti-venom+", "Anti-venom+", "Anti-venom", "Antidote++", "Antidote+", "Antidote+ mix",
		"Superantipoison", "Anti-poison supermix", "Sanfew serum", "Antipoison", "Antipoison mix",
		// Chambers of Xeric
		"Antipoison (+)", "Antipoison potion", "Antipoison (-)",
		"Araxyte venom sac")),
	// Anti-venoms and strange fruit cure venom outright. Anything that cures poison turns venom into poison
	// first, which still stops the damage from climbing, so those count too, after the full cures.
	VENOM("Venom", "Envenomed", ItemID.EXTENDED_ANTIVENOM_4, List.of(
		"Extended anti-venom+", "Anti-venom+", "Anti-venom", "Strange fruit",
		"Antidote++", "Antidote+", "Antidote+ mix", "Superantipoison", "Anti-poison supermix", "Sanfew serum",
		"Antipoison", "Antipoison mix", "Antipoison (+)", "Antipoison potion", "Antipoison (-)",
		"Araxyte venom sac", "Guthix rest")),
	DISEASE("Disease", "Diseased", ItemID.SANFEW_SALVE_4_DOSE, List.of(
		"Sanfew serum", "Relicym's balm", "Relicym's mix")),
	BLEED("Bleed", "Bleeding", ItemID._4DOSEHAEMOSTATICDRESSING, List.of(
		"Haemostatic dressing"));

	private final String displayName;
	// How the player is described while they have it, e.g. "Poisoned".
	private final String condition;
	// Icon used in edit mode, when there may be no cure in the inventory.
	private final int editModeItemId;
	private final List<String> cures;
}
